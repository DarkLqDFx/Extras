package work.lqdfxnet.extras.block.backpack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.block.ModBlockEntities;
import work.lqdfxnet.extras.item.backpack.BackpackItem;
import work.lqdfxnet.extras.item.backpack.BackpackType;
import work.lqdfxnet.extras.menu.custom.BackpackMenu;

import java.util.stream.IntStream;

/**
 * Storage of a placed backpack. Contents, colour and name move between the item and the block as data components.
 * Automation inserts through the top and sides and extracts through the bottom.
 */
public class BackpackBlockEntity extends RandomizableContainerBlockEntity implements WorldlyContainer {

    private static final String COLOR_KEY = "color";

    private final BackpackType type;
    private final int[] allSlots;
    private NonNullList<ItemStack> items;
    private @Nullable DyedItemColor color;

    public BackpackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BACKPACK_BE.asSupplier().get(), pos, state);
        this.type = state.getBlock() instanceof BackpackBlock block ? block.getType() : BackpackType.BASIC;
        this.allSlots = IntStream.range(0, this.type.slots()).toArray();
        this.items = NonNullList.withSize(this.type.slots(), ItemStack.EMPTY);
    }

    /** The dye colour as ARGB, or white (which leaves the texture as it is) for an undyed backpack. */
    public int getTint() {
        return this.color == null ? BackpackItem.UNDYED : 0xFF000000 | this.color.rgb();
    }

    /** The backpack as an item, with everything in it. */
    public ItemStack toItem(Player player) {
        this.unpackLootTable(player);
        ItemStack stack = new ItemStack(this.getBlockState().getBlock());
        stack.applyComponents(this.collectComponents());
        return stack;
    }

    public void copyColorTo(ItemStack stack) {
        if (this.color != null) stack.set(DataComponents.DYED_COLOR, this.color);
    }

    /* Saving and syncing */

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.type.slots(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(input)) ContainerHelper.loadAllItems(input, this.items);
        this.color = input.read(COLOR_KEY, DyedItemColor.CODEC).orElse(null);

        // The colour is part of the chunk's mesh, so draw it again when the server sends a new one
        if (this.level != null && this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        if (!this.trySaveLootTable(output)) ContainerHelper.saveAllItems(output, this.items, false);
        output.storeNullable(COLOR_KEY, DyedItemColor.CODEC, this.color);
    }

    // Clients only need the colour. What's inside stays on the server until someone opens it
    @Override
    public @NonNull CompoundTag getUpdateTag(HolderGetter.@NonNull Provider registries) {
        CompoundTag tag = new CompoundTag();
        if (this.color != null) tag.putInt(COLOR_KEY, this.color.rgb());
        return tag;
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void applyImplicitComponents(@NonNull DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.color = components.get(DataComponents.DYED_COLOR);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NonNull Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.DYED_COLOR, this.color);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(@NonNull ValueOutput output) {
        super.removeComponentsFromTag(output);
        output.discard(COLOR_KEY);
    }

    // The contents stay in the dropped backpack instead of spilling out
    @Override
    public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
    }

    /* Container */

    @Override
    protected @NonNull NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(@NonNull NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        return this.type.canHold(slot, stack);
    }

    @Override
    public int @NonNull [] getSlotsForFace(@NonNull Direction side) {
        return this.allSlots;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack stack, @Nullable Direction side) {
        return side != Direction.DOWN && this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NonNull ItemStack stack, @NonNull Direction side) {
        return side == Direction.DOWN;
    }

    /* Menu */

    @Override
    protected @NonNull Component getDefaultName() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    protected @NonNull AbstractContainerMenu createMenu(int containerId, @NonNull Inventory inventory) {
        return new BackpackMenu(this.type, containerId, inventory, this, BackpackMenu.NO_LOCKED_SLOT);
    }

    @Override
    public void startOpen(ContainerUser user) {
        this.playSound(user, 1.0F);
    }

    @Override
    public void stopOpen(ContainerUser user) {
        this.playSound(user, 0.8F);
    }

    private void playSound(ContainerUser user, float pitch) {
        if (this.remove || this.level == null || user.getLivingEntity().isSpectator()) return;
        this.level.playSound(null, this.worldPosition, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.BLOCKS, 0.5F, pitch);
    }
}
