package work.lqdfxnet.lqdfxsextras.block;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import work.lqdfxnet.lqdfxsextras.block.stonecrusher.StoneCrusherBlockEntity;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;
import work.lqdfxnet.lqdfxsextras.block.duct.DuctBlockEntity;
import work.lqdfxnet.lqdfxsextras.block.filteredhopper.FilteredHopperBlockEntity;

import java.util.function.Supplier;

import static work.lqdfxnet.lqdfxsextras.block.ModBlocks.DUCT_BLOCK;
import static work.lqdfxnet.lqdfxsextras.block.ModBlocks.FILTERED_HOPPER;
import static work.lqdfxnet.lqdfxsextras.block.ModBlocks.STONE_CRUSHER_BLOCK;


public class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, lqdfxsextras.MODID);

    public static final Supplier<BlockEntityType<DuctBlockEntity>> DUCTBLOCK_BE =
            BLOCK_ENTITIES.register("ductblock_be", () -> new BlockEntityType<>(
                    DuctBlockEntity::new, DUCT_BLOCK.get()));

    public static final Supplier<BlockEntityType<FilteredHopperBlockEntity>> FILTERED_HOPPER_BE =
            BLOCK_ENTITIES.register("filtered_hopper_be", () -> new BlockEntityType<>(
                    FilteredHopperBlockEntity::new, FILTERED_HOPPER.get()));

    public static final Supplier<BlockEntityType<StoneCrusherBlockEntity>> STONE_CRUSHER_BE =
            BLOCK_ENTITIES.register("stone_crusher_be", () -> new BlockEntityType<>(
                    StoneCrusherBlockEntity::new, STONE_CRUSHER_BLOCK.get()));


    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
