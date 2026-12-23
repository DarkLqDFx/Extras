package work.lqdfxnet.extras.tweaks.waxedpoi;

import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.blay09.mods.balm.platform.event.callback.InteractionEventResult;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Objects;
import java.util.Set;

public class WaxedPoi {

    public static void initialize() {
        BlockCallback.Use.EVENT.register(WaxedPoi::onRightClickBlock);
    }

    private static InteractionEventResult onRightClickBlock(Player player, Level level, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide() || player.isSpectator()) return InteractionEventResult.DEFAULT;
        if (!player.isCrouching()) return InteractionEventResult.DEFAULT;

        ItemStack heldItem = player.getMainHandItem();
        // Get out early if heldItem is not what we are using here
        if (heldItem.isEmpty() || !(heldItem.getItem() instanceof HoneycombItem) && !heldItem.is(ItemTags.AXES))
            return InteractionEventResult.DEFAULT;

        BlockPos blockPos = hit.getBlockPos();
        BlockState blockState = level.getBlockState(blockPos);
        ServerLevel serverLevel = (ServerLevel) level;

        if (PoiTypes.forState(blockState).isEmpty()) return InteractionEventResult.DEFAULT;

        PoiManager poiManager = serverLevel.getPoiManager();
        Holder<PoiType> poiType = PoiTypes.forState(blockState).get();
        ResourceKey<PoiType> poiKey = poiType.unwrapKey().orElse(null);
        boolean poiExists = poiManager.existsAtPosition(Objects.requireNonNull(poiKey), blockPos);

        final Set<Holder<PoiType>> poiBlocked = Set.of(
                PoiTypes.BEEHIVE,           // Bees...
                PoiTypes.BEE_NEST,          // Bees...
                PoiTypes.NETHER_PORTAL,     // Due to Chunk loading and Portal linking issues
                PoiTypes.LODESTONE,         // Interferes with Compass mechanics
                PoiTypes.LIGHTNING_ROD,     // Lightning will not be attracted
                PoiTypes.HOME               // Can't be claimed or slept in by Villagers, May remove in future or Config option
        );

        if (poiBlocked.contains(Objects.requireNonNull(poiType))) return InteractionEventResult.DEFAULT;  // Clicked Poi is Blocked

        // Remove POI from PoiManager
        if (heldItem.getItem() instanceof HoneycombItem && poiExists) {
            poiManager.remove(blockPos);
            serverLevel.playSound(null, blockPos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
            serverLevel.sendParticles(ParticleTypes.WAX_ON, blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5, 8, 0.2, 0.5, 0.2, 0.0);
            player.sendOverlayMessage(Component.translatable("message.lqdfxsextras.poi_wax_on").withStyle(ChatFormatting.GOLD));
            if (!player.getAbilities().instabuild) heldItem.shrink(1);
            return InteractionEventResult.SUCCESS;
        }

        // Add POI to PoiManager
        if (heldItem.is(ItemTags.AXES)) {   // 26.3: AxeItem class was removed, use item tag instead
            if (PoiTypes.forState(blockState).isPresent() && !poiExists) {
                poiManager.add(blockPos, poiType);
                serverLevel.playSound(null, blockPos, SoundEvents.AXE_WAX_OFF.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
                serverLevel.sendParticles(ParticleTypes.WAX_OFF, blockPos.getX() + 0.5, blockPos.getY() + 1.0, blockPos.getZ() + 0.5, 8, 0.2, 0.5, 0.2, 0.0);
                player.sendOverlayMessage(Component.translatable("message.lqdfxsextras.poi_wax_off").withStyle(ChatFormatting.GREEN));
            }
            return InteractionEventResult.SUCCESS;
        }

        return InteractionEventResult.DEFAULT;
    }
}
