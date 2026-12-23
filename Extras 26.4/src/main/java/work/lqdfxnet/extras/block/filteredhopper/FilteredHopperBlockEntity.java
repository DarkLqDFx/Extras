package work.lqdfxnet.extras.block.filteredhopper;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.block.ModBlockEntities;
import work.lqdfxnet.extras.menu.custom.FilteredHopperMenu;
import work.lqdfxnet.extras.tag.ModTags;

/**
 * <p>Inventory of the Filtered Hopper: one ghost filter (not a real slot, nothing is stored in it)
 * and one real item slot.</p>
 *
 * <p>Every 8 ticks it first pushes one item out through its facing, then pulls one matching item
 * from the block above (only blocks in {@link ModTags.Blocks#FILTER_PULL_SOURCES}). Same order a hopper uses.</p>
 *
 * <p>Right-click opens {@link FilteredHopperMenu}: the filter is edited through {@link #filterContainer()},
 * the item slot is this block entity itself.</p>
 *
 * <p>It is a plain vanilla {@link WorldlyContainer}, so hoppers and ducts can push into it. Every insert
 * path (vanilla hoppers, ducts, the item capability) goes through {@link #canPlaceItem}, which only
 * allows items that match the filter.</p>
 */
public class FilteredHopperBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider {
    public static final int TRANSFER_COOLDOWN = 8;

    private static final int[] SLOTS = {0};

    private final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

    // The ghost filter: a count-1 copy of whatever the player clicked with. EMPTY = filter off.
    private ItemStack filter = ItemStack.EMPTY;

    // Ticks until the next transfer is allowed.
    private int cooldownTime = -1;

    public FilteredHopperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FILTERED_HOPPER_BE.get(), pos, state);
    }

    // Filter
    public ItemStack getFilter() {
        return this.filter;
    }

    public void setFilter(ItemStack stack) {
        this.filter = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        this.setChanged();
        // Send the new filter to clients so the renderer shows it
        if (this.level != null) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    public boolean matchesFilter(ItemStack stack) {
        return matches(this.filter, stack);
    }

    /**
     * Hopper stacking rules (same item + same components), except wear is ignored:
     * DAMAGE (durability) and REPAIR_COST (anvil uses) don't count.
     * So a diamond pickaxe filter takes every diamond pickaxe however worn, but a
     * Swiftness potion filter still only takes Swiftness potions.
     */
    public static boolean matches(ItemStack filter, ItemStack stack) {
        if (filter.isEmpty() || stack.isEmpty()) return false;
        if (!ItemStack.isSameItem(filter, stack)) return false;
        if (ItemStack.isSameItemSameComponents(filter, stack)) return true;   // fast path: would stack

        ItemStack a = filter.copyWithCount(1);
        ItemStack b = stack.copyWithCount(1);
        a.remove(DataComponents.DAMAGE);
        a.remove(DataComponents.REPAIR_COST);
        b.remove(DataComponents.DAMAGE);
        b.remove(DataComponents.REPAIR_COST);
        return ItemStack.isSameItemSameComponents(a, b);
    }

    /**
     * The filter seen as a one-slot Container, for the menu's ghost slot. Reading it shows the
     * filter, writing it sets the filter. It never hands out real items.
     */
    public Container filterContainer() {
        return this.filterContainer;
    }

    private final Container filterContainer = new Container() {
        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return filter.isEmpty(); }
        @Override public @NonNull ItemStack getItem(int slot) { return filter; }
        @Override public @NonNull ItemStack removeItem(int slot, int count) { return ItemStack.EMPTY; }      // ghost: nothing to take
        @Override public @NonNull ItemStack removeItemNoUpdate(int slot) { return ItemStack.EMPTY; }
        @Override public void setItem(int slot, @NonNull ItemStack stack) { setFilter(stack); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public void setChanged() { FilteredHopperBlockEntity.this.setChanged(); }
        @Override public boolean stillValid(@NonNull Player player) { return FilteredHopperBlockEntity.this.stillValid(player); }
        @Override public void clearContent() { setFilter(ItemStack.EMPTY); }
    };

    // Menu (right-click screen)
    @Override
    public @NonNull Component getDisplayName() {
        return Component.translatable("container.lqdfxsextras.filtered_hopper");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory, @NonNull Player player) {
        return new FilteredHopperMenu(containerId, inventory, this.filterContainer, this);
    }

    // Saving / loading + client sync (the renderer needs the filter)
    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.items.set(0, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.filter = input.read("Filter", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        this.cooldownTime = input.getIntOr("TransferCooldown", -1);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        if (!this.filter.isEmpty()) {
            output.store("Filter", ItemStack.CODEC, this.filter);
        }
        output.putInt("TransferCooldown", this.cooldownTime);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderGetter.@NonNull Provider registries) {
        return this.saveCustomOnly(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    // Container (one slot)
    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return this.items.getFirst().isEmpty();
    }

    private boolean isFull() {
        ItemStack stack = this.items.getFirst();
        return !stack.isEmpty() && stack.getCount() >= this.getMaxStackSize(stack);
    }

    @Override
    public @NonNull ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public @NonNull ItemStack removeItem(int slot, int count) {
        ItemStack result = ContainerHelper.removeItem(this.items, slot, count);
        if (!result.isEmpty()) this.setChanged();
        return result;
    }

    @Override
    public @NonNull ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.items, slot);
    }

    /**
     * Anything arriving in an empty filter starts the transfer cooldown, so an item takes
     * 8 ticks to pass through (same as the duct).
     */
    @Override
    public void setItem(int slot, @NonNull ItemStack stack) {
        boolean wasEmpty = this.isEmpty();
        this.items.set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        if (wasEmpty && !stack.isEmpty() && this.cooldownTime <= 0) {
            this.cooldownTime = TRANSFER_COOLDOWN;
        }
        this.setChanged();
    }

    // The one rule every insert path goes through: only items matching the filter. No filter = nothing.
    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        return this.matchesFilter(stack);
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.set(0, ItemStack.EMPTY);
        this.setChanged();
    }

    /* WorldlyContainer: every face sees the one slot. Insert is filtered, extract is allowed
     * (a hopper under a downward-facing filter can still pull from it, like a hopper chain). */

    @Override
    public int @NonNull [] getSlotsForFace(@NonNull Direction direction) {
        return SLOTS;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack stack, @Nullable Direction direction) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NonNull ItemStack stack, @NonNull Direction direction) {
        return true;
    }

    // Ticking
    public static void serverTick(Level level, BlockPos pos, BlockState state, FilteredHopperBlockEntity be) {
        be.cooldownTime--;
        if (be.cooldownTime > 0) return;
        be.cooldownTime = 0;

        boolean moved = false;
        if (!be.isEmpty()) {
            moved = be.pushOneItem(level, pos, state);
        }
        if (!be.isFull() && !be.filter.isEmpty()) {
            moved |= be.pullOneItem(level, pos);
        }

        if (moved) {
            be.cooldownTime = TRANSFER_COOLDOWN;
            setChanged(level, pos, state);
        }
    }

    // Push one item into whatever the output faces. Same approach as DuctBlockEntity#pushOneItem
    private boolean pushOneItem(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FilteredHopperBlock.FACING);
        BlockPos targetPos = pos.relative(facing);
        Direction insertFace = facing.getOpposite();   // the side of the target the item enters from

        // Vanilla path first: chests, barrels, hoppers, ducts... with exact hopper merge behavior
        Container target = HopperBlockEntity.getContainerOrHandlerAt(level, targetPos, insertFace).container();

        // Otherwise the standard Item transfer capability (storage mods without a vanilla Container)
        ResourceHandler<ItemResource> handler = target == null
                ? level.getCapability(Capabilities.Item.BLOCK, targetPos, insertFace)
                : null;

        if (target == null && handler == null) return false;

        ItemStack stack = this.items.getFirst();
        int count = stack.getCount();
        ItemStack extracted = this.removeItem(0, 1);

        ItemStack remainder;
        if (target != null) {
            remainder = HopperBlockEntity.addItem(this, target, extracted, insertFace);
        } else {
            ItemResource resource = ItemResource.of(extracted);
            int toInsert = extracted.getCount();
            int inserted;
            try (Transaction tx = Transaction.openRoot()) {
                inserted = handler.insert(resource, toInsert, tx);
                tx.commit();
            }
            remainder = inserted >= toInsert ? ItemStack.EMPTY : resource.toStack(toInsert - inserted);
        }

        if (remainder.isEmpty()) {
            if (target != null) target.setChanged();
            return true;
        }

        // Refused - put it back exactly as it was (skips setItem's cooldown logic)
        stack.setCount(count);
        this.items.set(0, stack);
        return false;
    }

    /**
     * Pull one matching item from the block above, if that block is a tagged pull source.
     * Mirrors vanilla HopperBlockEntity#suckInItems / tryTakeInItemFromSlot, but only takes
     * items that match the filter. Uses the vanilla Container path only (hoppers are Containers).
     * If you later tag a modded block that only exposes the item capability, add a capability
     * fallback here.
     */
    private boolean pullOneItem(Level level, BlockPos pos) {
        BlockPos sourcePos = pos.above();
        if (!level.getBlockState(sourcePos).is(ModTags.Blocks.FILTER_PULL_SOURCES)) return false;

        Container source = HopperBlockEntity.getContainerOrHandlerAt(level, sourcePos, Direction.DOWN).container();
        if (source == null) return false;

        int[] slots;
        if (source instanceof WorldlyContainer worldly) {
            slots = worldly.getSlotsForFace(Direction.DOWN);
        } else {
            slots = new int[source.getContainerSize()];
            for (int i = 0; i < slots.length; i++) slots[i] = i;
        }

        for (int slot : slots) {
            ItemStack stack = source.getItem(slot);
            if (stack.isEmpty() || !this.matchesFilter(stack)) continue;
            if (!source.canTakeItem(this, slot, stack)) continue;
            if (source instanceof WorldlyContainer worldly && !worldly.canTakeItemThroughFace(slot, stack, Direction.DOWN)) continue;

            int originalCount = stack.getCount();
            ItemStack remainder = HopperBlockEntity.addItem(source, this, source.removeItem(slot, 1), Direction.UP);
            if (remainder.isEmpty()) {
                source.setChanged();
                return true;
            }

            // Didn't fit (slot full of something else) - put it back like vanilla does
            stack.setCount(originalCount);
            if (originalCount == 1) {
                source.setItem(slot, stack);
            }
        }
        return false;
    }
}
