package work.lqdfxnet.extras.item.buckets;

import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.blay09.mods.balm.platform.event.callback.PlayerCallback;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class VillagerBucketEvent {

    public static void initialize() {
        PlayerCallback.InteractWithEntity.Before.EVENT.register(VillagerBucketEvent::bucketPickup);
    }

    // Sneak + right-click a villager with an empty bucket
    public static InteractionEventResult bucketPickup(Player player, Level level, InteractionHand hand, Entity target) {
        if (!(target instanceof Villager villager)) return InteractionEventResult.DEFAULT;
        if (level.isClientSide() || player.isSpectator()) return InteractionEventResult.DEFAULT;

        ItemStack held = player.getItemInHand(hand);    // the hand this event is for
        if (!held.is(Items.BUCKET) || !player.isCrouching()) return InteractionEventResult.DEFAULT;

        ItemStack filled = VillagerBucketData.bucketVillager(villager);
        if (filled == null) return InteractionEventResult.DEFAULT;   // trading, or no bucket for this villager type

        level.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.0F);

        // Empty bucket -> filled bucket in the same hand (extra empties go to the inventory / drop if full)
        player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, filled));

        return InteractionEventResult.SUCCESS;
    }
}
