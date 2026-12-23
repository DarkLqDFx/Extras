package work.lqdfxnet.extras.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import work.lqdfxnet.extras.Config;

/** Silverfish break the infested blocks around them only if the config allows it. */
@Mixin(targets = "net.minecraft.world.entity.monster.Silverfish$SilverfishWakeUpFriendsGoal")
public abstract class SilverfishWakeUpGoalMixin {

    @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object lqdfxsextras$applyConfig(Object mobGriefing) {
        return (Boolean) mobGriefing && Config.mrSilverfishGriefing.get();
    }
}
