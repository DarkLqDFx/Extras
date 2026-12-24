package work.lqdfxnet.extras.block.stonecrusher;

import com.mojang.serialization.Codec;
import net.blay09.mods.balm.Balm;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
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
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.block.ModBlockEntities;
import work.lqdfxnet.extras.menu.custom.StoneCrusherMenu;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;
import work.lqdfxnet.extras.recipe.custom.CrushingFortune;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipe;
import work.lqdfxnet.extras.recipe.custom.StoneCrushingRecipeInput;
import work.lqdfxnet.extras.tag.ModTags;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * <p>Inventory of the Stone Crusher, one plain vanilla {@link WorldlyContainer}: slot 0 is the ingredient, slot 1 the
 * fuel, slots 2-13 the results.</p>
 *
 * <p>Hoppers, ducts and pipes see it furnace style:
 * <ul>
 *  <li>top: ingredient slot (insert only, items with a crushing recipe)</li>
 *  <li>sides: fuel slot (insert only, fuel items only)</li>
 *  <li>bottom: the 12 result slots (extract only), plus an empty bucket left in the fuel slot</li>
 * </ul></p>
 */
public class StoneCrusherBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {

    public static final int INPUT_SLOTS = 2;
    public static final int OUTPUT_SLOTS = 12;

    public static final int SLOT_CRUSH = 0;
    public static final int SLOT_FUEL = 1;
    public static final int FIRST_OUTPUT_SLOT = INPUT_SLOTS;
    public static final int SLOTS = INPUT_SLOTS + OUTPUT_SLOTS;

    /** Progress per tick: 1 with normal fuel, this much while lava burns. Lava lasts as long as it always did. */
    public static final int LAVA_SPEED = 2;

    private static final Codec<List<ItemStack>> STACKS_CODEC = ItemStack.OPTIONAL_CODEC.listOf();

    private static final int[] TOP_SLOTS = {SLOT_CRUSH};
    private static final int[] SIDE_SLOTS = {SLOT_FUEL};
    private static final int[] BOTTOM_SLOTS = {2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, SLOT_FUEL};

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    /* Container */

    @Override
    public int getContainerSize() {
        return SLOTS;
    }

    @Override
    public boolean isEmpty() {
        return this.items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public @NonNull ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public @NonNull ItemStack removeItem(int slot, int count) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, count);
        if (!result.isEmpty()) {
            this.setChanged();
        }
        return result;
    }

    @Override
    public @NonNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, @NonNull ItemStack stack) {
        // A different ingredient starts from zero. An emptied slot is handled in tick()
        if (slot == SLOT_CRUSH && !ItemStack.isSameItemSameComponents(this.items.get(slot), stack)) {
            this.progress = 0;
        }
        this.items.set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        this.setChanged();
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
        this.setChanged();
    }

    /* Automation access. The menu's slots have their own, looser rules */

    @Override
    public int @NonNull [] getSlotsForFace(@NonNull Direction side) {
        return switch (side) {
            case UP -> TOP_SLOTS;
            case DOWN -> BOTTOM_SLOTS;
            default -> SIDE_SLOTS;  // NORTH, SOUTH, EAST, WEST
        };
    }

    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        return switch (slot) {
            case SLOT_CRUSH -> this.hasCrushingRecipe(stack);
            case SLOT_FUEL -> isFuel(stack);
            default -> false;
        };
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && this.canPlaceItem(slot, stack);
    }

    // Bottom: all 12 result slots, plus empty buckets (anything that isn't fuel)
    // left in the fuel slot after a lava bucket burns - same as the vanilla furnace.
    @Override
    public boolean canTakeItemThroughFace(int slot, @NonNull ItemStack stack, @NonNull Direction side) {
        return side == Direction.DOWN && (slot >= FIRST_OUTPUT_SLOT || slot == SLOT_FUEL && !isFuel(stack));
    }

    private boolean hasCrushingRecipe(ItemStack stack) {
        return level instanceof ServerLevel serverLevel
                && quickCheck.getRecipeFor(new StoneCrushingRecipeInput(stack), serverLevel).isPresent();
    }

    // 26.3: FuelValues / level.fuelValues() were removed. An item is furnace fuel if it has the COOKING_FUEL component.
    public static boolean isFuel(ItemStack stack) {
        return stack.has(DataComponents.COOKING_FUEL);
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
                        .withParameter(LootContextParams.CONTAINER, this)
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
    private boolean lavaFueled = false;   // the fuel item that is currently burning is lava

    public StoneCrusherBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.STONE_CRUSHER_BE.asSupplier().get(), worldPosition, blockState);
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
        return new StoneCrusherMenu(containerId, inventory, this, this.data);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        // Same layout as the NeoForge-only version of the mod, so existing crushers keep their contents
        saveSlots(output.child("InputSlots"), 0, INPUT_SLOTS);
        saveSlots(output.child("OutputSlots"), FIRST_OUTPUT_SLOT, OUTPUT_SLOTS);
        output.putInt("stonecrusher.progress", progress);
        output.putInt("stonecrusher.max_progress", maxProgress);
        output.putInt("stonecrusher.lit_time", litTime);
        output.putInt("stonecrusher.lit_duration", litDuration);
        output.putBoolean("stonecrusher.lava_fueled", lavaFueled);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.items.clear();
        input.child("InputSlots").ifPresent(slots -> loadSlots(slots, 0, INPUT_SLOTS));
        input.child("OutputSlots").ifPresent(slots -> loadSlots(slots, FIRST_OUTPUT_SLOT, OUTPUT_SLOTS));

        progress = input.getIntOr("stonecrusher.progress", 0);
        maxProgress = input.getIntOr("stonecrusher.max_progress", StoneCrushingRecipe.DEFAULT_PROCESSING_TIME);
        litTime = input.getIntOr("stonecrusher.lit_time", 0);
        litDuration = input.getIntOr("stonecrusher.lit_duration", 0);
        lavaFueled = input.getBooleanOr("stonecrusher.lava_fueled", false);
    }

    private void saveSlots(ValueOutput output, int firstSlot, int count) {
        output.store("stacks", STACKS_CODEC, List.copyOf(this.items.subList(firstSlot, firstSlot + count)));
    }

    private void loadSlots(ValueInput input, int firstSlot, int count) {
        List<ItemStack> stacks = input.read("stacks", STACKS_CODEC).orElse(List.of());
        for (int i = 0; i < Math.min(count, stacks.size()); i++) {
            this.items.set(firstSlot + i, stacks.get(i));
        }
    }

    /*
     * Modeled on AbstractFurnaceBlockEntity.serverTick:
     *  1. Burning fuel always ticks down, even if nothing is being crushed.
     *  2. A NEW piece of fuel is only lit when there is something to crush
     *     and room for the results.
     *  3. Progress only advances while lit. If the fuel runs out (and there is
     *     none to replace it) or the input is removed, progress resets.
     *  4. Lava as the fuel crushes LAVA_SPEED times as fast, in any dimension.
     */
    public void tick(Level level, BlockPos pos, BlockState state) {
        boolean wasLit = isLit();
        boolean changed = false;

        if (isLit()) {
            litTime--;
        }

        Optional<RecipeHolder<StoneCrushingRecipe>> recipeHolder = getCurrentRecipe(level);
        StoneCrushingRecipe recipe = recipeHolder.map(RecipeHolder::value).orElse(null);

        boolean canCrush = recipe != null && hasRoomForResults(level, recipe);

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
        ItemStack fuel = this.items.get(SLOT_FUEL);
        if (fuel.isEmpty() || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }

        int burnTime = getBurnDuration(serverLevel, fuel);  // same values the furnace uses
        if (burnTime <= 0) {
            return false;
        }

        boolean isLava = fuel.is(ModTags.Items.LAVA_BUCKETS);

        // Lava bucket -> empty bucket, etc. Grab it before the stack is gone.
        ItemStackTemplate remainder = Balm.hooks().getCraftingRemainingItem(fuel);

        fuel.shrink(1);
        if (fuel.isEmpty()) {
            this.items.set(SLOT_FUEL, remainder != null ? remainder.create() : ItemStack.EMPTY);
        }

        lavaFueled = isLava;
        litTime = burnTime;
        litDuration = burnTime;
        return true;
    }

    // Finds the crushing recipe for whatever is in the top slot. Server side only.
    private Optional<RecipeHolder<StoneCrushingRecipe>> getCurrentRecipe(Level level) {
        ItemStack inputStack = this.items.get(SLOT_CRUSH);
        if (inputStack.isEmpty() || !(level instanceof ServerLevel serverLevel)) {
            return Optional.empty();
        }
        return quickCheck.getRecipeFor(new StoneCrushingRecipeInput(inputStack), serverLevel);
    }

    /*
     * Stall rule: only crush if EVERY result at its MAX count (bonuses included)
     * would fit in the output slots, Fortune included. That way a lucky roll can never overflow.
     *
     * Tried out on a copy of the output slots, so nothing actually changes - it's a dry run.
     */
    private boolean hasRoomForResults(Level level, StoneCrushingRecipe recipe) {
        List<ItemStack> outputs = new ArrayList<>(OUTPUT_SLOTS);
        for (ItemStack stack : outputSlots()) {
            outputs.add(stack.copy());
        }
        for (ItemStack stack : recipe.worstCaseResults(CrushingFortune.levelIn(level.dimension()))) {
            if (insertInto(outputs, stack) < stack.getCount()) {
                return false;
            }
        }
        return true;
    }

    // Crushing finished: take 1 input, roll the results, put them in the output slots.
    private void crushItem(Level level, StoneCrushingRecipe recipe) {
        List<ItemStack> results = recipe.rollResults(level.getRandom(), CrushingFortune.levelIn(level.dimension()));

        this.items.get(SLOT_CRUSH).shrink(1);
        for (ItemStack stack : results) {
            insertInto(outputSlots(), stack);  // always fits - hasRoomForResults checked the worst case
        }
    }

    // The 12 output slots as a list. Writing to it writes to the inventory
    private List<ItemStack> outputSlots() {
        return this.items.subList(FIRST_OUTPUT_SLOT, SLOTS);
    }

    /**
     * Inserts a stack across all 12 output slots.
     * Pass 1: tops up slots that already hold the same item.
     * Pass 2: Uses empty slots, so results stack together instead of scattering across the grid.
     * Returns how many items were inserted.
     */
    private static int insertInto(List<ItemStack> slots, ItemStack stack) {
        int remaining = stack.getCount();
        int maxSize = stack.getMaxStackSize();

        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            ItemStack existing = slots.get(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack)) {
                int moved = Math.clamp(maxSize - existing.getCount(), 0, remaining);
                existing.grow(moved);
                remaining -= moved;
            }
        }
        for (int i = 0; i < slots.size() && remaining > 0; i++) {
            if (slots.get(i).isEmpty()) {
                int moved = Math.min(maxSize, remaining);
                slots.set(i, stack.copyWithCount(moved));
                remaining -= moved;
            }
        }
        return stack.getCount() - remaining;
    }

    private void increaseProgress() {
        this.progress += lavaFueled ? LAVA_SPEED : 1;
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
