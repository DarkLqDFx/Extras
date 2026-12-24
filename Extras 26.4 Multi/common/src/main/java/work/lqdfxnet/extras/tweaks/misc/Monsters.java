package work.lqdfxnet.extras.tweaks.misc;

import net.blay09.mods.balm.platform.event.callback.ServerTickCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;

import static work.lqdfxnet.extras.Lqdfxsextras.debugInfo;
import static work.lqdfxnet.extras.Lqdfxsextras.queueServerWork;


public class Monsters {

    public static void initialize() {
        ServerTickCallback.ServerEntityTick.BEFORE.register(Monsters::burnMonster);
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
    private static boolean creepersBurnEnabled() {
        return Config.mrCreepersBurn.get();
    }
}
