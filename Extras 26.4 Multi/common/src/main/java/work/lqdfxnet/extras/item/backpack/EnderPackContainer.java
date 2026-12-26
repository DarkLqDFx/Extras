package work.lqdfxnet.extras.item.backpack;

import net.blay09.mods.balm.world.DelegateContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.ContainerUser;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.menu.custom.BackpackMenu;

import java.util.function.BooleanSupplier;

/** The player's own ender chest, opened through an Ender Pack. Closes once the pack is no longer where it was opened. */
public class EnderPackContainer extends DelegateContainer {

    private final BooleanSupplier stillThere;

    private EnderPackContainer(Player player, BooleanSupplier stillThere) {
        super(player.getEnderChestInventory());
        this.stillThere = stillThere;
    }

    public static void open(Player player, Component title, int lockedInventorySlot, BooleanSupplier stillThere) {
        player.openMenu(new SimpleMenuProvider((containerId, inventory, menuPlayer) -> new BackpackMenu(BackpackType.ENDER, containerId, inventory,
                new EnderPackContainer(menuPlayer, stillThere), lockedInventorySlot), title));
        player.awardStat(Stats.OPEN_ENDERCHEST);
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return this.stillThere.getAsBoolean();
    }

    // Not passed on: the ender chest inventory would play the lid of the last ender chest block
    @Override
    public void startOpen(ContainerUser user) {
        playSound(user, SoundEvents.ENDER_CHEST_OPEN);
    }

    @Override
    public void stopOpen(ContainerUser user) {
        playSound(user, SoundEvents.ENDER_CHEST_CLOSE);
    }

    private static void playSound(ContainerUser user, SoundEvent sound) {
        LivingEntity entity = user.getLivingEntity();
        if (entity.isSpectator()) return;
        entity.level().playSound(null, entity, sound, SoundSource.PLAYERS, 0.5F, entity.getRandom().nextFloat() * 0.1F + 0.9F);
    }
}
