package work.lqdfxnet.extras.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lqdfxnet.extras.item.areatool.AreaMining;

import java.util.List;

/** Remembers which face the player is mining, and breaks the rest of the 3x3 area after the block itself. */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin implements AreaMining.FaceTracker {

    @Shadow
    @Final
    protected ServerPlayer player;

    @Unique
    private @Nullable BlockPos lqdfxsextras$minedPos;
    @Unique
    private @Nullable Direction lqdfxsextras$minedFace;
    @Unique
    private boolean lqdfxsextras$breakingArea;

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"))
    private void lqdfxsextras$rememberFace(BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction direction, int maxY, int sequence, CallbackInfo ci) {
        // Aborting always sends "down" instead of the real face
        if (action == ServerboundPlayerActionPacket.Action.ABORT_DESTROY_BLOCK) return;
        this.lqdfxsextras$minedPos = pos.immutable();
        this.lqdfxsextras$minedFace = direction;
    }

    @Override
    public @Nullable Direction lqdfxsextras$getMinedFace(BlockPos pos) {
        return pos.equals(this.lqdfxsextras$minedPos) ? this.lqdfxsextras$minedFace : null;
    }

    @WrapMethod(method = "destroyBlock")
    private boolean lqdfxsextras$breakArea(BlockPos pos, Operation<Boolean> original) {
        if (this.lqdfxsextras$breakingArea) return original.call(pos);

        // Work out the area while the block is still there
        List<BlockPos> extras = AreaMining.getExtras(this.player, pos, this.lqdfxsextras$getMinedFace(pos));
        boolean broken = original.call(pos);
        if (broken && !extras.isEmpty()) {
            this.lqdfxsextras$breakingArea = true;
            try {
                AreaMining.breakExtras(this.player, extras);
            } finally {
                this.lqdfxsextras$breakingArea = false;
            }
        }
        return broken;
    }
}
