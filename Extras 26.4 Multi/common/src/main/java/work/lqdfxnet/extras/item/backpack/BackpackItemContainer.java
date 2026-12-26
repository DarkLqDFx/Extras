package work.lqdfxnet.extras.item.backpack;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import org.jspecify.annotations.NonNull;

import java.util.function.BooleanSupplier;

/**
 * The inside of a backpack that's still an item. Every change is saved on the item right away.
 * It stops being valid, which closes the screen, once that exact backpack is no longer where it was opened.
 */
public class BackpackItemContainer extends SimpleContainer {

    private final BackpackType type;
    private final ItemStack backpack;
    private final BooleanSupplier stillThere;

    /** @param stillThere whether this exact backpack (not a copy) is still where it was opened */
    public BackpackItemContainer(BackpackType type, ItemStack backpack, BooleanSupplier stillThere) {
        super(readItems(type, backpack));
        this.type = type;
        this.backpack = backpack;
        this.stillThere = stillThere;
    }

    private static ItemStack[] readItems(BackpackType type, ItemStack backpack) {
        NonNullList<ItemStack> items = NonNullList.withSize(type.slots(), ItemStack.EMPTY);
        backpack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        return items.toArray(ItemStack[]::new);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(this.getItems()));
    }

    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        return this.type.canHold(slot, stack);
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return !this.backpack.isEmpty() && this.stillThere.getAsBoolean();
    }

    @Override
    public void startOpen(ContainerUser user) {
        playSound(user, 1.0F);
    }

    @Override
    public void stopOpen(ContainerUser user) {
        playSound(user, 0.8F);
    }

    private static void playSound(ContainerUser user, float pitch) {
        LivingEntity entity = user.getLivingEntity();
        entity.level().playSound(null, entity, SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.5F, pitch);
    }
}
