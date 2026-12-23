package work.lqdfxnet.extras;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import work.lqdfxnet.extras.block.ModBlockEntities;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperRenderer;
import work.lqdfxnet.extras.menu.ModMenuTypes;
import work.lqdfxnet.extras.menu.custom.DuctScreen;
import work.lqdfxnet.extras.menu.custom.FilteredHopperScreen;
import work.lqdfxnet.extras.menu.custom.SawmillScreen;
import work.lqdfxnet.extras.menu.custom.StoneCrusherScreen;

/**
 * Client-only registries. 26.4 turned menu screens and block entity renderers into real
 * (client side) registries, replacing RegisterMenuScreensEvent and RegisterRenderers.
 */
@Mod(value = lqdfxsextras.MODID, dist = Dist.CLIENT)
public class ModClientRegistration {

    private static final DependentDeferredRegister.MenuScreen SCREENS =
            DependentDeferredRegister.createMenuScreens(lqdfxsextras.MODID);
    private static final DependentDeferredRegister.BlockEntityRenderers RENDERERS =
            DependentDeferredRegister.createBlockEntityRenderers(lqdfxsextras.MODID);

    static {
        SCREENS.registerScreen(ModMenuTypes.STONE_CRUSHER_MENU, StoneCrusherScreen::new);
        SCREENS.registerScreen(ModMenuTypes.SAWMILL_MENU, SawmillScreen::new);
        SCREENS.registerScreen(ModMenuTypes.FILTERED_HOPPER_MENU, FilteredHopperScreen::new);
        SCREENS.registerScreen(ModMenuTypes.DUCT_MENU, DuctScreen::new);

        // Draws the filter item spinning inside the Filtered Hopper's glass box
        RENDERERS.registerRenderer(ModBlockEntities.FILTERED_HOPPER_BE, FilteredHopperRenderer::new);
    }

    public ModClientRegistration(IEventBus modEventBus) {
        SCREENS.register(modEventBus);
        RENDERERS.register(modEventBus);
    }
}
