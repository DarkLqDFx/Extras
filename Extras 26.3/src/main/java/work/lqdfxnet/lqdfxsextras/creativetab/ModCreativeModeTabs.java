package work.lqdfxnet.lqdfxsextras.creativetab;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.item.ModItems;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import java.util.function.Supplier;

public class ModCreativeModeTabs {

    public static final DeferredRegister<CreativeModeTab> Creative_Mode_Tabs =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, lqdfxsextras.MODID);

    public static final Supplier<CreativeModeTab> LQDFXS_EXTRAS_TAB = Creative_Mode_Tabs.register(
            "lqdfxs_extras_tab", () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.VILLAGER_BUCKET_PLAINS.get()))
                    .title(Component.translatable("creativetab.lqdfxs_extras_tab.title"))
                    .displayItems(((itemDisplayParameters, output) -> {
                        // Blocks
                       output.accept(ModBlocks.DUCT_BLOCK.get());
                       output.accept(ModBlocks.FILTERED_HOPPER.get());
                       output.accept(ModBlocks.STONE_CRUSHER_BLOCK.get());
                       output.accept(ModBlocks.SAWMILL.get());
                       output.accept(ModBlocks.GRASS_CARPET.get());
                       ModBlocks.SLEEPING_BAGS.values().forEach(bag -> output.accept(bag.get()));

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
                    })).build());

    public static void register(IEventBus eventBus) { Creative_Mode_Tabs.register(eventBus); }
}
