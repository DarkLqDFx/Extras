package work.lqdfxnet.lqdfxsextras;

import com.mojang.logging.LogUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.enchantment.Enchantable;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.util.thread.SidedThreadGroups;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.block.mini.MiniBlocks;
import work.lqdfxnet.lqdfxsextras.creativetab.ModCreativeModeTabs;
import work.lqdfxnet.lqdfxsextras.item.ModItems;
import work.lqdfxnet.lqdfxsextras.item.buckets.VillagerBucketData;
import work.lqdfxnet.lqdfxsextras.item.buckets.VillagerBucketDispenserBehavior;
import work.lqdfxnet.lqdfxsextras.item.trowel.TrowelItemData;
import work.lqdfxnet.lqdfxsextras.loot.ModLootModifiers;
import work.lqdfxnet.lqdfxsextras.menu.ModMenuTypes;
import work.lqdfxnet.lqdfxsextras.recipe.ModCustomRecipes;
import work.lqdfxnet.lqdfxsextras.tweaks.dispenser.AxeItemDispenserBehavior;
import work.lqdfxnet.lqdfxsextras.tweaks.dispenser.CauldronDispenserBehavior;
import work.lqdfxnet.lqdfxsextras.tweaks.dispenser.SaplingDispenserBehavior;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;

@Mod(lqdfxsextras.MODID)
public class lqdfxsextras {

    public static final String MODID = "lqdfxsextras";

    /* -----------------------------------------------------------
     * Register Debug Logger Method
     * ----------------------------------------------------------- */
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void debugInfo(String msg, Object... args) { LOGGER.info(msg, args); }

    public static boolean debugDev() { return false; }

    /* -----------------------------------------------------------
     * Deferred Registers
     * ----------------------------------------------------------- */
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public lqdfxsextras(IEventBus modEventBus, ModContainer modContainer) {

        modEventBus.addListener(this::commonSetup);
        NeoForge.EVENT_BUS.register(this);

        /* -----------------------------------------------------------
         * Register Stuff and Things
         * ----------------------------------------------------------- */
        ModCreativeModeTabs.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModItems.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModCustomRecipes.register(modEventBus);
        ModLootModifiers.register(modEventBus);
        MiniBlocks.register(modEventBus);

        VillagerBucketData.DATA_COMPONENTS.register(modEventBus);
        TrowelItemData.DATA_COMPONENTS.register(modEventBus);

        CREATIVE_MODE_TABS.register(modEventBus);

        /* -----------------------------------------------------------
         * Register config and config screen
         * ----------------------------------------------------------- */
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::modifyDefaultComponents);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        /* -----------------------------------------------------------
         * RegisterDispenser Behaviors
         *  - Cauldron Buckets (Water,Lava, Powered Snow)
         *  - AxeItem (Strip, Scrape, Wax Off)
         *  - Saplings (planted in front of the dispenser)
         * ----------------------------------------------------------- */
        event.enqueueWork(CauldronDispenserBehavior::register);
        event.enqueueWork(AxeItemDispenserBehavior::register);
        event.enqueueWork(SaplingDispenserBehavior::register);
        event.enqueueWork(VillagerBucketDispenserBehavior::register);

    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.REDSTONE_BLOCKS) {
            event.accept(ModBlocks.DUCT_BLOCK.get());
            event.accept(ModBlocks.FILTERED_HOPPER.get());
        }
    }

    private void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modifyMatching(
                (item, components) -> {
                    Identifier id = BuiltInRegistries.ITEM.getKey(item);
                    return id.getNamespace().equals("minecraft") && id.getPath().endsWith("_harness");
                },
                (builder, context, item) ->
                        builder.set(DataComponents.ENCHANTABLE, new Enchantable(15)));
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {

    }

    /* -----------------------------------------------------------
     * Tick Scheduler
     *  - MCreator Code made to work with mod
     * ----------------------------------------------------------- */
    private static final class ScheduledWork {
        private final Runnable action;
        private int ticksLeft;

        private ScheduledWork(Runnable action, int ticksLeft) {
            this.action = action;
            this.ticksLeft = ticksLeft;
        }
    }

    private static final Collection<ScheduledWork> workQueue = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int ticks, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) {
            workQueue.add(new ScheduledWork(action, ticks));
        }
    }

    @SubscribeEvent
    public void tick(ServerTickEvent.Post event) {

        List<ScheduledWork> ready = new ArrayList<>();

        workQueue.forEach(work -> {
            work.ticksLeft--;
            if (work.ticksLeft <= 0) {
                ready.add(work);
            }
        });

        // Remove first, then run: anything a task queues while running waits for the next tick
        workQueue.removeAll(ready);
        ready.forEach(work -> work.action.run());
    }
}