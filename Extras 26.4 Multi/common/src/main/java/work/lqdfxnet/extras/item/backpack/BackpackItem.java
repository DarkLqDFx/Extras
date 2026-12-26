package work.lqdfxnet.extras.item.backpack;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.block.backpack.AbstractBackpackBlock;
import work.lqdfxnet.extras.menu.custom.BackpackMenu;
import work.lqdfxnet.extras.platform.PlatformHooks;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * Right-click opens the backpack in the hand, sneak + right-click on a block places it. It can also be worn in the chest
 * slot or in a back slot from Curios or Trinkets, see BackpackOpening for the key that opens it there. The contents are in the vanilla
 * container component, the colour in the vanilla dyed colour component.
 */
public class BackpackItem extends BlockItem {

    /** White leaves the cloth texture as it is. */
    public static final int UNDYED = 0xFFFFFFFF;
    /** Fits the chest slot. Not swappable: right-click has to open it, not put it on. */
    public static final Equippable WORN_ON_BACK = Equippable.builder(EquipmentSlot.CHEST)
            .setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
            .setSwappable(false)
            .setDamageOnHurt(false)
            .build();

    public BackpackItem(Block block, Properties properties) {
        super(block, properties);
    }

    public BackpackType getType() {
        return ((AbstractBackpackBlock) this.getBlock()).getType();
    }

    /** An empty backpack in this dye's colour. */
    public static ItemStack dyed(DyeColor color) {
        return DyedItemColor.applyDyes(ModBlocks.BACKPACK.createStack(), List.of(color));
    }

    /** The backpack in the back slot that Curios or Trinkets adds, or an empty stack. */
    public static ItemStack getWornInBackSlot(Player player) {
        for (WornItem worn : PlatformHooks.INSTANCE.getWornAccessories(player)) {
            if (worn.stack().getItem() instanceof BackpackItem) return worn.stack();
        }
        return ItemStack.EMPTY;
    }

    /** The backpack to draw on this player or mob, or an empty stack. The back slot goes before the chest slot. */
    public static ItemStack getShown(LivingEntity entity) {
        for (ItemStack accessory : PlatformHooks.INSTANCE.getVisibleAccessories(entity)) {
            if (accessory.getItem() instanceof BackpackItem) return accessory;
        }
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        return stack.getItem() instanceof BackpackItem ? stack : ItemStack.EMPTY;
    }

    // Same rule the other way: keeps backpacks out of shulker boxes, bundles and other backpacks. An Ender Pack is always empty
    @Override
    public boolean canFitInsideContainerItems() {
        return this.getType() == BackpackType.ENDER;
    }

    // Not sneaking: skip placing, so the game goes on to use() and opens it
    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        return player != null && !player.isSecondaryUseActive() ? InteractionResult.PASS : super.useOn(context);
    }

    @Override
    public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
        if (!level.isClientSide()) {
            open(player, hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : Inventory.SLOT_OFFHAND);
        }
        return InteractionResult.SUCCESS;
    }

    /** Opens the backpack in this slot of the player's inventory. */
    public static void open(Player player, int inventorySlot) {
        ItemStack backpack = player.getInventory().getItem(inventorySlot);
        if (!(backpack.getItem() instanceof BackpackItem)) return;
        open(player, backpack, () -> player.getInventory().getItem(inventorySlot) == backpack, inventorySlot);
    }

    /** Opens the backpack the player wears in a Curios or Trinkets slot. */
    public static void openFromBackSlot(Player player) {
        ItemStack backpack = getWornInBackSlot(player);
        if (backpack.isEmpty()) return;
        open(player, backpack, () -> getWornInBackSlot(player) == backpack, BackpackMenu.NO_LOCKED_SLOT);
    }

    private static void open(Player player, ItemStack backpack, BooleanSupplier stillThere, int lockedInventorySlot) {
        BackpackType type = ((BackpackItem) backpack.getItem()).getType();
        if (type == BackpackType.ENDER) {
            EnderPackContainer.open(player, backpack.getHoverName(), lockedInventorySlot, () -> !backpack.isEmpty() && stillThere.getAsBoolean());
            return;
        }
        player.openMenu(new SimpleMenuProvider((containerId, inventory, menuPlayer) -> new BackpackMenu(type, containerId, inventory,
                new BackpackItemContainer(type, backpack, stillThere), lockedInventorySlot), backpack.getHoverName()));
    }

    @Override
    public void appendHoverText(@NonNull ItemStack stack, @NonNull TooltipContext context, @NonNull TooltipDisplay display,
                                @NonNull Consumer<Component> builder, @NonNull TooltipFlag flag) {
        super.appendHoverText(stack, context, display, builder, flag);
        switch (this.getType()) {
            case UPGRADED -> builder.accept(hint("tooltip.lqdfxsextras.backpack.upgraded"));
            case ENDER -> builder.accept(hint("tooltip.lqdfxsextras.backpack.ender"));
            default -> {}
        }
        builder.accept(hint("tooltip.lqdfxsextras.backpack.hint"));
        builder.accept(hint("tooltip.lqdfxsextras.backpack.worn", Component.keybind(BackpackOpening.KEY_NAME)));
    }

    private static Component hint(String key, Object... args) {
        return Component.translatable(key, args).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
    }
}
