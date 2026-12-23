package work.lqdfxnet.extras.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import work.lqdfxnet.extras.tweaks.misc.MobGriefing;

/** Creeper and ghast fireball explosions damage blocks only if the config allows it. */
@Mixin(ServerLevel.class)
public abstract class ServerLevelMixin {

    @ModifyExpressionValue(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object lqdfxsextras$applyConfig(Object mobGriefing, @Local(argsOnly = true) @Nullable Entity source) {
        return (Boolean) mobGriefing && !MobGriefing.isDisabledFor(source);
    }
}
