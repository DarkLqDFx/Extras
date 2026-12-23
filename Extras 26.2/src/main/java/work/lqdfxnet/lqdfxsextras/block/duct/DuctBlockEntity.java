package work.lqdfxnet.lqdfxsextras.block.duct;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;

/**
 * Inventory of a Duct: 5 slots, moves one item every 8 ticks toward the block it faces.
 *
 * It is a plain vanilla Container, so vanilla hoppers, droppers and dispensers can insert
 * into it, and other ducts can be chained into it. For pushing OUT, it tries the vanilla
 * Container path first (matches hopper stacking/merge behavior exactly), then falls back
 * to the standard Item transfer capability (ResourceHandler&lt;ItemResource&gt;) for storage
 * mods that don't implement Container.
 */
public class DuctBlockEntity extends BaseContainerBlockEntity {
    public static final int SLOTS = 5;               // same as a hopper
    public static final int TRANSFER_COOLDOWN = 8;   // ticks, same as a hopper

    private NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);

    /** Ticks until the next transfer is allowed. */
    private int cooldownTime = -1;

    public DuctBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DUCTBLOCK_BE.get(), pos, state);
    }

    /* -----------------------------------------------------------
     * Saving / loading
     * ----------------------------------------------------------- */

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.cooldownTime = input.getIntOr("TransferCooldown", -1);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putInt("TransferCooldown", this.cooldownTime);
    }

    /* -----------------------------------------------------------
     * Container plumbing
     * ----------------------------------------------------------- */

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.lqdfxsextras.duct_block");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new HopperMenu(containerId, inventory, this);   // vanilla 5 slot hopper screen
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    /**
     * Anything inserted into an empty duct (hopper, dropper, another duct...) starts the
     * transfer cooldown, so an item takes 8 ticks per duct instead of racing through a whole
     * chain in a single tick.
     */
    @Override
    public void setItem(int slot, ItemStack stack) {
        boolean wasEmpty = this.isEmpty();
        super.setItem(slot, stack);
        if (wasEmpty && !stack.isEmpty() && this.cooldownTime <= 0) {
            this.cooldownTime = TRANSFER_COOLDOWN;
        }
    }

    /* -----------------------------------------------------------
     * Ticking: push one item toward the facing container
     * ----------------------------------------------------------- */

    public static void serverTick(Level level, BlockPos pos, BlockState state, DuctBlockEntity duct) {
        duct.cooldownTime--;
        if (duct.cooldownTime > 0) return;

        duct.cooldownTime = 0;
        if (duct.isEmpty()) return;

        if (duct.pushOneItem(level, pos, state)) {
            duct.cooldownTime = TRANSFER_COOLDOWN;
            setChanged(level, pos, state);
        }
    }

    private boolean pushOneItem(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(BlockStateProperties.FACING);
        BlockPos targetPos = pos.relative(facing);
        Direction insertFace = facing.getOpposite();   // the side of the target the item enters from

        // Prefer the vanilla path - finds chests (incl. double), barrels, hoppers, droppers,
        // furnaces, ducts, storage minecarts... and matches hopper stacking/merge behaviour exactly.
        Container target = HopperBlockEntity.getContainerAt(level, targetPos);

        // Not a vanilla Container - fall back to the standard Item transfer capability, which
        // is how most storage mods that use their own inventory expose insertion.
        ResourceHandler<ItemResource> handler = target == null
                ? level.getCapability(Capabilities.Item.BLOCK, targetPos, insertFace)
                : null;

        if (target == null && handler == null) return false;   // nothing to push into

        for (int slot = 0; slot < this.items.size(); slot++) {
            ItemStack stack = this.items.get(slot);
            if (stack.isEmpty()) continue;

            int count = stack.getCount();
            ItemStack extracted = this.removeItem(slot, 1);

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

            // Target refused it (fully or partially) - put the item back exactly as it was
            // (skips setItem's cooldown logic). Partial acceptance by a capability handler is
            // treated the same as a full refusal here, same as the old IItemHandler path did.
            stack.setCount(count);
            this.items.set(slot, stack);
        }

        return false;
    }
}