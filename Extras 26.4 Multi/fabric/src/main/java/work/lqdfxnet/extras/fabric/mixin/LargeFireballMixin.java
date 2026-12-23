package work.lqdfxnet.extras.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import work.lqdfxnet.extras.Config;

/** Ghast fireballs start fires only if the config allows it. The block damage is in ServerLevelMixin. */
@Mixin(LargeFireball.class)
public abstract class LargeFireballMixin {

    @ModifyExpressionValue(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object lqdfxsextras$applyConfig(Object mobGriefing) {
        return (Boolean) mobGriefing && Config.mrGhastGriefing.get();
    }
}
