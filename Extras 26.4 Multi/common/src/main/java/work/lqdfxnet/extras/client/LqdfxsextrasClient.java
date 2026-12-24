package work.lqdfxnet.extras.client;

import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.block.ModBlockEntities;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperRenderer;
import work.lqdfxnet.extras.menu.ModMenuTypes;
import work.lqdfxnet.extras.menu.custom.DuctScreen;
import work.lqdfxnet.extras.menu.custom.FilteredHopperScreen;
import work.lqdfxnet.extras.menu.custom.MagnetFilterScreen;
import work.lqdfxnet.extras.menu.custom.SawmillScreen;
import work.lqdfxnet.extras.menu.custom.StoneCrusherScreen;

import java.util.List;

/** Shared client start-up: screens, block entity renderers and block colours. */
public class LqdfxsextrasClient {

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.menuScreens(screens -> {
            screens.register("stone_crusher_menu", ModMenuTypes.STONE_CRUSHER_MENU::get, StoneCrusherScreen::new);
            screens.register("sawmill_menu", ModMenuTypes.SAWMILL_MENU::get, SawmillScreen::new);
            screens.register("filtered_hopper_menu", ModMenuTypes.FILTERED_HOPPER_MENU::get, FilteredHopperScreen::new);
            screens.register("duct_menu", ModMenuTypes.DUCT_MENU::get, DuctScreen::new);
            screens.register("magnet_filter_menu", ModMenuTypes.MAGNET_FILTER_MENU::get, MagnetFilterScreen::new);
        });

        // Draws the filter item spinning inside the Filtered Hopper's glass box
        registrars.blockEntityRenderers(renderers ->
                renderers.register(ModBlockEntities.FILTERED_HOPPER_BE.asHolder(), FilteredHopperRenderer::new));

        registrars.blockColors(colors -> colors.register(List.of(new BlockTintSource() {
            @Override
            public int colorInWorld(@NonNull BlockState state, @NonNull BlockAndTintGetter level, @NonNull BlockPos pos) {
                return BiomeColors.getAverageGrassColor(level, pos); // biome-aware, same as grass blocks
            }

            @Override
            public int color(@NonNull BlockState state) {
                return GrassColor.getDefaultColor(); // fallback when there's no world context
            }
        }), ModBlocks.GRASS_CARPET));

        MagnetKey.initialize(registrars);
        NameTagRenameClient.initialize();
        DustTooltips.initialize();
    }
}
