package work.lqdfxnet.extras.block;

import net.blay09.mods.balm.world.level.block.entity.BalmBlockEntityTypeRegistrar;
import net.blay09.mods.balm.world.level.block.entity.BalmBlockEntityTypeRegistration;
import work.lqdfxnet.extras.block.backpack.BackpackBlockEntity;
import work.lqdfxnet.extras.block.duct.DuctBlockEntity;
import work.lqdfxnet.extras.block.filteredhopper.FilteredHopperBlockEntity;
import work.lqdfxnet.extras.block.stonecrusher.StoneCrusherBlockEntity;

public class ModBlockEntities {

    public static BalmBlockEntityTypeRegistration<DuctBlockEntity> DUCTBLOCK_BE;
    public static BalmBlockEntityTypeRegistration<FilteredHopperBlockEntity> FILTERED_HOPPER_BE;
    public static BalmBlockEntityTypeRegistration<StoneCrusherBlockEntity> STONE_CRUSHER_BE;
    public static BalmBlockEntityTypeRegistration<BackpackBlockEntity> BACKPACK_BE;

    public static void initialize(BalmBlockEntityTypeRegistrar blockEntities) {
        DUCTBLOCK_BE = blockEntities.register("ductblock_be", DuctBlockEntity::new, ModBlocks.DUCT_BLOCK);
        FILTERED_HOPPER_BE = blockEntities.register("filtered_hopper_be", FilteredHopperBlockEntity::new, ModBlocks.FILTERED_HOPPER);
        STONE_CRUSHER_BE = blockEntities.register("stone_crusher_be", StoneCrusherBlockEntity::new, ModBlocks.STONE_CRUSHER_BLOCK);
        BACKPACK_BE = blockEntities.register("backpack_be", BackpackBlockEntity::new, ModBlocks.BACKPACK, ModBlocks.UPGRADED_BACKPACK);
    }
}
