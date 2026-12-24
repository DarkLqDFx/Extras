package work.lqdfxnet.extras;

import com.mojang.logging.LogUtils;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import work.lqdfxnet.extras.block.ModBlockEntities;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.creativetab.ModCreativeModeTabs;
import work.lqdfxnet.extras.dust.DustData;
import work.lqdfxnet.extras.item.ModItems;
import work.lqdfxnet.extras.item.buckets.VillagerBucketData;
import work.lqdfxnet.extras.item.magnet.MagnetData;
import work.lqdfxnet.extras.item.trowel.TrowelItemData;
import work.lqdfxnet.extras.menu.ModMenuTypes;
import work.lqdfxnet.extras.recipe.ModCustomRecipes;
import work.lqdfxnet.extras.tweaks.ModTweaks;
import work.lqdfxnet.extras.tweaks.dispenser.ModDispenseBehaviors;

/**
 * Shared start-up code. Both loaders end up in {@link #initialize}: NeoForge through NeoForgeLqdfxsextras,
 * Fabric through FabricLqdfxsextras.
 */
public class Lqdfxsextras {
    public static final String MOD_ID = "lqdfxsextras";

    /* -----------------------------------------------------------
     * Register Debug Logger Method
     * ----------------------------------------------------------- */
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void debugInfo(String msg, Object... args) { LOGGER.info(msg, args); }
    public static boolean debugDev() { return false; }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void initialize(BalmRegistrars registrars) {
        Config.register();

        /* -----------------------------------------------------------
         * Register Stuff and Things
         * ----------------------------------------------------------- */
        registrars.dataComponentTypes(VillagerBucketData::initialize);
        registrars.dataComponentTypes(TrowelItemData::initialize);
        registrars.dataComponentTypes(DustData::initialize);
        registrars.dataComponentTypes(MagnetData::initialize);
        registrars.blocks(ModBlocks::initialize);
        registrars.items(ModItems::initialize);
        registrars.blockEntityTypes(ModBlockEntities::initialize);
        registrars.creativeModeTabs(ModCreativeModeTabs::initialize);
        registrars.registrar(Registries.MENU, ModMenuTypes::initialize);
        registrars.recipeTypes(ModCustomRecipes::initialize);
        registrars.registrar(Registries.DISPENSE_BEHAVIOR_TYPE, ModDispenseBehaviors::initialize);

        ServerWorkQueue.initialize();
        ModTweaks.initialize();
    }

    /** Runs the action on the server after the given number of ticks. Does nothing when called off the server thread. */
    public static void queueServerWork(int ticks, Runnable action) {
        ServerWorkQueue.queue(ticks, action);
    }
}
