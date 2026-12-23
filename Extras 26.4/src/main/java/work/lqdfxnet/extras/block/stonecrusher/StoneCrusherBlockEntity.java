package work.lqdfxnet.extras.block.stonecrusher;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.block.ModBlockEntities;
import work.lqdfxnet.extras.menu.custom.StoneCrusherMenu;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipe;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipeInput;

import java.util.List;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public class StoneCrusherBlockEntity extends BlockEntity implements MenuProvider {

    public static final int INPUT_SLOTS = 2;
    public static final int OUTPUT_SLOTS = 12;

    public static final int SLOT_CRUSH = 0;
    public static final int SLOT_FUEL = 1;


    public final ItemStacksResourceHandler inputSlots = new ItemStacksResourceHandler(INPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int index, @NonNull ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            if (index == SLOT_CRUSH
                    && !ItemStack.isSameItemSameComponents(previousContents, getResource(index).toStack())) {
                StoneCrusherBlockEntity.this.progress = 0;
            }
            StoneCrusherBlockEntity.this.setChanged();
        }
    };

    public final ItemStacksResourceHandler outputSlots = new ItemStacksResourceHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int index, @NonNull ItemStack previousContents) {
            super.onContentsChanged(index, previousContents);
            StoneCrusherBlockEntity.this.setChanged();
        }
    };


    /* Automation access (see StoneCrusherCapabilities) */

    // Top: ingredient slot. Only accepts items that have a crushing recipe.
    private final ResourceHandler<ItemResource> topHandler = SlotAccessHandler.builder()
            .insert(inputSlots, this::hasCrushingRecipe, SLOT_CRUSH)
            .build();

    // Sides: fuel slot. Only accepts furnace fuels.
    private final ResourceHandler<ItemResource> sideHandler = SlotAccessHandler.builder()
            .insert(inputSlots, this::isFuel, SLOT_FUEL)
            .build();

    // Bottom: pull from all 12 output slots, plus empty buckets (anything that isn't fuel)
    // left in the fuel slot after a lava bucket burns - same as the vanilla.
    private final ResourceHandler<ItemResource> bottomHandler = SlotAccessHandler.builder()
            .extract(outputSlots, 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11)
            .extract(inputSlots, resource -> !isFuel(resource), SLOT_FUEL)
            .build();

    // Called by the capability for each face that a hopper/duct asks about.
    public @Nullable ResourceHandler<ItemResource> getItemHandler(@Nullable Direction side) {
        if (side == null) {
            return null;
        }
        return switch (side) {
            case UP -> topHandler;
            case DOWN -> bottomHandler;
            default -> sideHandler;  // NORTH, SOUTH, EAST, WEST
        };
    }

    private boolean hasCrushingRecipe(ItemResource resource) {
        return level instanceof ServerLevel serverLevel
                && quickCheck.getRecipeFor(new StoneCrushingRecipeInput(resource.toStack()), serverLevel).isPresent();
    }

    // 26.3: FuelValues / level.fuelValues() were removed. An item is furnace fuel if it has the COOKING_FUEL component.
    private boolean isFuel(ItemResource resource) {
        return resource.toStack().has(DataComponents.COOKING_FUEL);
    }

    /**
     * 26.3: burn time comes from the item's COOKING_FUEL component. Its value may be a datapack "int provider"
     * that needs a loot context (vanilla uses it to burn faster in blast furnaces / smokers), so we build the same
     * CONTAINER_PROCESS context a furnace does - see AbstractFurnaceBlockEntity#getBurnDuration.
     */
    private int getBurnDuration(ServerLevel level, ItemStack fuel) {
        LootContext context = new LootContext.Builder(
                new LootParams.Builder(level)
                        .withParameter(LootContextParams.BLOCK_STATE, this.getBlockState())
                        .withParameter(LootContextParams.BLOCK_ENTITY, this)
                        .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.getBlockPos()))
                        // CONTAINER is required by this param set; the crusher isn't a vanilla Container, so hand it the fuel
                        .withParameter(LootContextParams.CONTAINER, new SimpleContainer(fuel))
                        .create(LootContextParamSets.CONTAINER_PROCESS))
                .create(Optional.empty());
        return ResolvableInt.getFromItem(fuel, DataComponents.COOKING_FUEL, CookingFuel::burnTime, context, 0);
    }

    // Caches the last matched recipe so we are not searching every recipe every tick
    private final RecipeManager.CachedCheck<StoneCrushingRecipeInput, StoneCrushingRecipe> quickCheck =
            RecipeManager.createCheck(ModCustomRecipes.STONE_CRUSHING_TYPE.get());

    private final ContainerData data;
    private int progress = 0;
    // Uses the recipe's processing_time.
    private int maxProgress = StoneCrushingRecipe.DEFAULT_PROCESSING_TIME;

    private int litTime = 0;       // ticks left on the fuel item that is currently burning
    private int litDuration = 0;   // full burn time of that fuel item (used to scale the flame)

    public StoneCrusherBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.STONE_CRUSHER_BE.get(), worldPosition, blockState);
        this.data = new ContainerData() {
            @Override
            public int get(int dataID) {
                return switch (dataID) {
                    case 0 -> StoneCrusherBlockEntity.this.progress;
                    case 1 -> StoneCrusherBlockEntity.this.maxProgress;
                    case 2 -> StoneCrusherBlockEntity.this.litTime;
                    case 3 -> StoneCrusherBlockEntity.this.litDuration;
                    default -> 0;
                };
            }

            @Override
            public void set(int dataID, int value) {
                switch (dataID) {
                    case 0 -> StoneCrusherBlockEntity.this.progress = value;
                    case 1 -> StoneCrusherBlockEntity.this.maxProgress = value;
                    case 2 -> StoneCrusherBlockEntity.this.litTime = value;
                    case 3 -> StoneCrusherBlockEntity.this.litDuration = value;
                }

            }

            @Override
            public int getCount() {
                return 4;
            }
        };
    }

    @Override
    public @NonNull Component getDisplayName() {
        return Component.translatable("block.lqdfxsextras.stone_crusher_block");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
        return new StoneCrusherMenu(containerId, inventory, this, inputSlots, outputSlots, this.data);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.putChild("InputSlots", this.inputSlots);
        output.putChild("OutputSlots", this.outputSlots);
        output.putInt("stonecrusher.progress", progress);
        output.putInt("stonecrusher.max_progress", maxProgress);
        output.putInt("stonecrusher.lit_time", litTime);
        output.putInt("stonecrusher.lit_duration", litDuration);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        // Inventories first, so the "input changed" check can't wipe the progress we load next
        input.child("InputSlots").ifPresent(inputSlots::deserialize);
        input.child("OutputSlots").ifPresent(outputSlots::deserialize);

        progress = input.getIntOr("stonecrusher.progress", 0);
        maxProgress = input.getIntOr("stonecrusher.max_progress", StoneCrushingRecipe.DEFAULT_PROCESSING_TIME);
        litTime = input.getIntOr("stonecrusher.lit_time", 0);
        litDuration = input.getIntOr("stonecrusher.lit_duration", 0);
    }

    public void drops() {
        SimpleContainer inputDrop = new SimpleContainer(inputSlots.size());
        for (int i = 0; i < inputSlots.size(); i++) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(inputSlots, i);
            inputDrop.setItem(i, new ItemStack(itemAccess.getResource().getItem(), itemAccess.getAmount()));
        }
        assert this.level != null;
        Containers.dropContents(this.level, this.worldPosition, inputDrop);

        SimpleContainer outputDrop = new SimpleContainer(outputSlots.size());
        for (int i = 0; i < outputSlots.size(); i++) {
            ItemAccess itemAccess = ItemAccess.forHandlerIndex(outputSlots, i);
            outputDrop.setItem(i, new ItemStack(itemAccess.getResource().getItem(), itemAccess.getAmount()));
        }
        Containers.dropContents(this.level, this.worldPosition, outputDrop);
    }

    /*
     * Modeled on AbstractFurnaceBlockEntity.serverTick:
     *  1. Burning fuel always ticks down, even if nothing is being crushed.
     *  2. A NEW piece of fuel is only lit when there is something to crush
     *     and room for the results.
     *  3. Progress only advances while lit. If the fuel runs out (and there is
     *     none to replace it) or the input is removed, progress resets.
     */
    public void tick(Level level, BlockPos pos, BlockState state) {
        boolean wasLit = isLit();
        boolean changed = false;

        if (isLit()) {
            litTime--;
        }

        Optional<RecipeHolder<StoneCrushingRecipe>> recipeHolder = getCurrentRecipe(level);
        StoneCrushingRecipe recipe = recipeHolder.map(RecipeHolder::value).orElse(null);

        boolean canCrush = recipe != null && hasRoomForResults(recipe);

        if (!isLit() && canCrush) {
            changed = tryConsumeFuel(level);
        }

        if (isLit() && canCrush) {
            maxProgress = recipe.processingTime();
            increaseProgress();
            changed = true;

            if (hasCrushingFinished()) {
                crushItem(level, recipe);
                resetProgress();
            }
        } else if (progress > 0) {
            // Out of fuel or input removed: item is unchanged, process must restart.
            // (The vanilla furnace instead "cools down" by 2 per tick)
            resetProgress();
            changed = true;
        }

        // Swap the block between the normal and "on" model
        if (wasLit != isLit()) {
            state = state.setValue(StoneCrusherBlock.LIT, isLit());
            level.setBlock(pos, state, Block.UPDATE_ALL);
            changed = true;
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }

    public boolean isLit() {
        return litTime > 0;
    }

    // Takes one item from the fuel slot and starts it burning.
    // Returns true if fuel was lit.
    private boolean tryConsumeFuel(Level level) {
        ItemResource fuel = inputSlots.getResource(SLOT_FUEL);
        if (fuel.isEmpty()) {
            return false;
        }

        ItemStack fuelStack = fuel.toStack();
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        int burnTime = getBurnDuration(serverLevel, fuelStack);  // same values the furnace uses
        if (burnTime <= 0) {
            return false;
        }

        // Lava bucket -> empty bucket, etc. Grab it before the stack is gone.
        ItemStackTemplate remainder = fuelStack.getCraftingRemainder();

        try (Transaction tx = Transaction.openRoot()) {
            if (inputSlots.extract(SLOT_FUEL, fuel, 1, tx) != 1) {
                return false;
            }
            tx.commit();
        }

        if (remainder != null && inputSlots.getResource(SLOT_FUEL).isEmpty()) {
            inputSlots.set(SLOT_FUEL, ItemResource.of(remainder), remainder.count());
        }

        litTime = burnTime;
        litDuration = burnTime;
        return true;
    }

    // Finds the crushing recipe for whatever is in the top slot. Server side only.
    private Optional<RecipeHolder<StoneCrushingRecipe>> getCurrentRecipe(Level level) {
        ItemStack inputStack = inputSlots.getResource(SLOT_CRUSH).toStack();
        if (inputStack.isEmpty() || !(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }
        return quickCheck.getRecipeFor(new StoneCrushingRecipeInput(inputStack), serverLevel);
    }

    /*
     * Stall rule: only crush if EVERY result at its MAX count (bonuses included)
     * would fit in the output slots. That way a lucky roll can never overflow.
     *
     * This does a real insert inside a transaction and then throws it away
     * (no tx.commit()), so nothing actually changes - it's a dry run.
     */
    private boolean hasRoomForResults(StoneCrushingRecipe recipe) {
        try (Transaction tx = Transaction.openRoot()) {
            for (ItemStack stack : recipe.worstCaseResults()) {
                if (insertIntoOutputs(stack, tx) < stack.getCount()) {
                    return false;
                }
            }
            return true;
        }
    }

    // Crushing finished: take 1 input, roll the results, put them in the output slots.
    private void crushItem(Level level, StoneCrushingRecipe recipe) {
        List<ItemStack> results = recipe.rollResults(level.getRandom());

        try (Transaction tx = Transaction.openRoot()) {
            ItemResource input = inputSlots.getResource(SLOT_CRUSH);
            if (inputSlots.extract(SLOT_CRUSH, input, 1, tx) != 1) {
                return;
            }
            for (ItemStack stack : results) {
                insertIntoOutputs(stack, tx);  // always fits - hasRoomForResults checked the worst case
            }
            tx.commit();
        }
    }

    /**
     * Inserts a stack across all 12 output slots.
     * Pass 1: tops up slots that already hold the same item.
     * Pass 2: Uses empty slots, so results stack together instead of scattering across the grid.
     * Returns how many items were inserted.
     */
    private int insertIntoOutputs(ItemStack stack, TransactionContext tx) {
        ItemResource resource = ItemResource.of(stack);
        int remaining = stack.getCount();

        for (int i = 0; i < outputSlots.size() && remaining > 0; i++) {
            if (outputSlots.getResource(i).equals(resource)) {
                remaining -= outputSlots.insert(i, resource, remaining, tx);
            }
        }
        for (int i = 0; i < outputSlots.size() && remaining > 0; i++) {
            if (outputSlots.getResource(i).isEmpty()) {
                remaining -= outputSlots.insert(i, resource, remaining, tx);
            }
        }
        return stack.getCount() - remaining;
    }

    private void increaseProgress() {
        this.progress++;
    }


    private boolean hasCrushingFinished() {
        return this.progress >= this.maxProgress;
    }

    private void resetProgress() {
        this.progress = 0;
    }

    /* Block Entity Sync Stuff */
    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderGetter.@NonNull Provider registries) {
        return saveWithoutMetadata(registries);
    }
}
