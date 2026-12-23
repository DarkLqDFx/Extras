package work.lqdfxnet.extras.neoforge;

import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.neoforge.platform.runtime.NeoForgeLoadContext;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.creativetab.ModCreativeModeTabs;
import work.lqdfxnet.extras.neoforge.loot.ModLootModifiers;
import work.lqdfxnet.extras.tweaks.DefaultComponentTweaks;

@Mod(Lqdfxsextras.MOD_ID)
public class NeoForgeLqdfxsextras {

    public NeoForgeLqdfxsextras(ModContainer modContainer, IEventBus modEventBus) {
        final var context = new NeoForgeLoadContext(modContainer, modEventBus);
        Balm.initializeMod(Lqdfxsextras.MOD_ID, context, Lqdfxsextras::initialize);

        ModLootModifiers.register(modEventBus);
        modEventBus.addListener(NeoForgeLqdfxsextras::modifyDefaultComponents);
        modEventBus.addListener(NeoForgeLqdfxsextras::addCreative);
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (ModCreativeModeTabs.isRedstoneTab(event.getTabKey())) {
            ModCreativeModeTabs.addToRedstoneTab(event);
        }
    }

    private static void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
        event.modifyMatching((item, components) -> DefaultComponentTweaks.appliesTo(item), DefaultComponentTweaks::apply);
    }
}
