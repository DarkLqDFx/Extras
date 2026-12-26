package work.lqdfxnet.extras.mixin;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import work.lqdfxnet.extras.item.backpack.FoundBackpacks;

/** Lets some mobs spawn with a backpack. Zombies and skeletons pick their armor after this and leave a filled slot alone. */
@Mixin(Mob.class)
public class MobMixin {

    @Inject(method = "finalizeSpawn", at = @At("TAIL"))
    private void lqdfxsextras$giveBackpack(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason spawnReason,
                                           SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> cir) {
        FoundBackpacks.giveToMob((Mob) (Object) this, level);
    }
}
