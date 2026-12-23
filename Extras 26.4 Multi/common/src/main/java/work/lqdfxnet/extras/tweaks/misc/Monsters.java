package work.lqdfxnet.extras.tweaks.misc;

import net.blay09.mods.balm.platform.event.callback.LivingEntityCallback;
import net.blay09.mods.balm.platform.event.callback.ServerTickCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Vex;
import net.minecraft.world.entity.monster.illager.Evoker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;

import static work.lqdfxnet.extras.Lqdfxsextras.debugInfo;
import static work.lqdfxnet.extras.Lqdfxsextras.queueServerWork;


public class Monsters {

    public static void initialize() {
        ServerTickCallback.ServerEntityTick.BEFORE.register(Monsters::burnMonster);
        LivingEntityCallback.Death.Before.EVENT.register((entity, damageSource, damage) -> {
            onEvokerDied(entity);
            return true;
        });
    }

    /* -----------------------------------------------------------
     * Creepers Burn
     *  They should burn in the daylight like the rest, right?
     * ----------------------------------------------------------- */
    public static void burnMonster(Entity entity) {

        if (!(entity instanceof Creeper creeper)) return;
        if (!creepersBurnEnabled()) return;

        BlockPos pos = creeper.blockPosition();
        LevelAccessor world = creeper.level();

        if (!canSunBurn(world, pos, creeper)) return;
        queueServerWork(20, () -> creeper.igniteForSeconds(8F));

    }


    /* -----------------------------------------------------------
     * onEvokerDeath
     *  When an Evoker dies, the Vex in a 16 block radius
     *  will also be despawned
     * ----------------------------------------------------------- */
    public static void onEvokerDied(LivingEntity entity) {

        // Server side event only
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof Evoker evoker)) return;
        if (!vexDespawnOnEvokerDeathEnabled()) return;

        LevelAccessor world = evoker.level();
        Vec3 center = evoker.position();

        // Search only for Vex entities within radius
        for (Vex vex : world.getEntitiesOfClass(
                Vex.class,
                new AABB(center, center).inflate(16),
                EntitySelector.NO_SPECTATORS
        )) {
            if (vex.getOwner() == evoker) {
                vex.discard();
            }
        }
    }

    /* -----------------------------------------------------------
     * canSunBurn - Helper Method
     *  Checks to make sure environment entity is in will allow
     *  them to burn in daylight
     * ----------------------------------------------------------- */
    private static boolean canSunBurn(LevelAccessor world, BlockPos pos, Entity entity) {

        boolean worldDim = world.getBiome(pos).is(TagKey.create(Registries.BIOME, Identifier.parse("minecraft:is_overworld")));
        boolean worldBio = world.getBiome(pos).is(TagKey.create(Registries.BIOME, Identifier.parse("c:is_dry")));
        boolean worldDay = world instanceof Level level && level.isBrightOutside();
        boolean blockSeeSky = world.canSeeSky(pos);
        boolean skyBrightness = world.getBrightness(LightLayer.SKY, pos) == 15;
        boolean waterLikeBlock = entity.isInWaterOrRain() || entity.isInPowderSnow || entity.wasInPowderSnow;
        if (Lqdfxsextras.debugDev()) {
            debugInfo("Overworld: {}", worldDim);
            debugInfo("Biome: {}", worldBio);
            debugInfo("Day: {}", worldDay);
            debugInfo("BlockSeeSky: {}", blockSeeSky);
            debugInfo("Brightness: {}", skyBrightness);
            debugInfo("WaterLikeBlock: {}", waterLikeBlock);
        }

        if (worldDim && worldDay && blockSeeSky && skyBrightness) {
            return !entity.isOnFire() && (worldBio || !waterLikeBlock);
        }
        return false;
    }

    /* -----------------------------------------------------------
     * ModConfig Helper shortcuts
     * ----------------------------------------------------------- */
    private static boolean vexDespawnOnEvokerDeathEnabled() {
        return Config.mrEvokerDeath.get();
    }
    private static boolean creepersBurnEnabled() {
        return Config.mrCreepersBurn.get();
    }
}
