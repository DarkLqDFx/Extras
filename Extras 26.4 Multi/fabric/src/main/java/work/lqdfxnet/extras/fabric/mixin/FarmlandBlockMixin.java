package work.lqdfxnet.extras.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.FarmlandBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import work.lqdfxnet.extras.tweaks.misc.MobGriefing;

/** Mobs trample farmland only if the config allows it. Players are not affected. */
@Mixin(FarmlandBlock.class)
public abstract class FarmlandBlockMixin {

    @ModifyExpressionValue(method = "fallOn", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/gamerules/GameRules;get(Lnet/minecraft/world/level/gamerules/GameRule;)Ljava/lang/Object;"))
    private Object lqdfxsextras$applyConfig(Object mobGriefing, @Local(argsOnly = true) Entity entity) {
        return (Boolean) mobGriefing && MobGriefing.canTrample(entity) && !MobGriefing.isDisabledFor(entity);
    }
}
