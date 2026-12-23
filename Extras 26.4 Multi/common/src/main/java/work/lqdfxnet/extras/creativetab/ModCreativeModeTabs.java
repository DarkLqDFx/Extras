package work.lqdfxnet.extras.creativetab;

import net.blay09.mods.balm.world.item.BalmCreativeModeTabRegistrar;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import work.lqdfxnet.extras.block.ModBlocks;
import work.lqdfxnet.extras.item.ModItems;

public class ModCreativeModeTabs {

    public static void initialize(BalmCreativeModeTabRegistrar tabs) {
        tabs.register("lqdfxs_extras_tab", builder -> builder
                    .icon(ModItems.VILLAGER_BUCKET_PLAINS::createStack)
                    .title(Component.translatable("creativetab.lqdfxs_extras_tab.title"))
                    .displayItems(((itemDisplayParameters, output) -> {
                        // Blocks
                       output.accept(ModBlocks.DUCT_BLOCK);
                       output.accept(ModBlocks.FILTERED_HOPPER);
                       output.accept(ModBlocks.STONE_CRUSHER_BLOCK);
                       output.accept(ModBlocks.SAWMILL);
                       output.accept(ModBlocks.GRASS_CARPET);
                       ModBlocks.SLEEPING_BAGS.values().forEach(output::accept);

                       // Items
                       output.accept(ModItems.COPPER_DUST);
                       output.accept(ModItems.DIAMOND_DUST);
                       output.accept(ModItems.EMERALD_DUST);
                       output.accept(ModItems.GOLD_DUST);
                       output.accept(ModItems.IRON_DUST);
                       output.accept(ModItems.LAPIS_LAZULI_DUST);
                       output.accept(ModItems.QUARTZ_DUST);
                       output.accept(ModItems.WITHER_SKELETON_FRAGMENTED_SKULL);
                       output.accept(ModItems.TROWEL_ITEM);
                       output.accept(ModItems.CHISEL_ITEM);

                       /* Overworld Ores */
                        output.accept(ModBlocks.GRANITE_QUARTZ_ORE);
                        output.accept(ModBlocks.DEEPSLATE_QUARTZ_ORE);

                       /* Nether Ores */
                        output.accept(ModBlocks.NETHER_COAL_ORE);
                        output.accept(ModBlocks.NETHER_COPPER_ORE);
                        output.accept(ModBlocks.NETHER_DIAMOND_ORE);
                        output.accept(ModBlocks.NETHER_EMERALD_ORE);
                        output.accept(ModBlocks.NETHER_IRON_ORE);
                        output.accept(ModBlocks.NETHER_LAPIS_ORE);
                        output.accept(ModBlocks.NETHER_REDSTONE_ORE);
                    })));
    }

    /**
     * Also list the ducts in the vanilla Redstone tab. Each loader calls this from its own event: Balm's shared
     * BuildContents event crashes NeoForge on start-up in Balm 26.4.0.3 (it listens on the wrong event bus).
     */
    public static boolean isRedstoneTab(ResourceKey<CreativeModeTab> tab) {
        return tab.identifier().equals(Identifier.withDefaultNamespace("redstone_blocks"));
    }

    public static void addToRedstoneTab(CreativeModeTab.Output output) {
        output.accept(ModBlocks.DUCT_BLOCK);
        output.accept(ModBlocks.FILTERED_HOPPER);
    }
}
