package work.lqdfxnet.extras.tweaks.misc;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.Fireball;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.Config;

/**
 * The per mob griefing settings. NeoForge asks through its events (MobGriefingEvents), Fabric has no such
 * events, so there the mixins in work.lqdfxnet.extras.fabric.mixin ask at each spot.
 */
public class MobGriefing {

    /** May this entity trample farmland? Only non-player entities can be stopped. */
    public static boolean canTrample(Entity entity) {
        return entity instanceof Player || Config.mrFarmLand.get();   // true in Config is Vanilla Default
    }

    /** Is griefing switched off in the config for this kind of mob? */
    public static boolean isDisabledFor(@Nullable Entity entity) {
        return switch (entity) {
            case Enderman _ -> !Config.mrEndermanGriefing.get();
            case Creeper _ -> !Config.mrCreeperGriefing.get();
            case Silverfish _ -> !Config.mrSilverfishGriefing.get();
            case Fireball _ -> !Config.mrGhastGriefing.get();
            case Ghast _ -> !Config.mrGhastGriefing.get();       // NeoForge asks for the ghast that shot the fireball
            case null, default -> false;
        };
    }
}
