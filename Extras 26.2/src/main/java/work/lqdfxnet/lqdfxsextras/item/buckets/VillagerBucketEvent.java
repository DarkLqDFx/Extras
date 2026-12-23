package work.lqdfxnet.lqdfxsextras.item.buckets;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber
public class VillagerBucketEvent {

    /** Sneak + right-click a villager with an empty bucket. */
    @SubscribeEvent
    public static void bucketPickup(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Villager villager)) return;

        Player player = event.getEntity();
        if (player.level().isClientSide()) return;

        ItemStack held = event.getItemStack();          // the hand this event is for
        if (!held.is(Items.BUCKET) || !player.isCrouching()) return;

        ItemStack filled = VillagerBucketData.bucketVillager(villager);
        if (filled == null) return;                     // trading, or no bucket for this villager type

        player.level().playSound(null, villager.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);

        // Empty bucket -> filled bucket in the same hand (extra empties go to the inventory / drop if full)
        player.setItemInHand(event.getHand(), ItemUtils.createFilledResult(held, player, filled));

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}
