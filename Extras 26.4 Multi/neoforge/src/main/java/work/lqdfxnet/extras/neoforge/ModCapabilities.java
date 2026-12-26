package work.lqdfxnet.extras.neoforge;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.block.ModBlockEntities;

/**
 * Exposes our inventories to pipes and storage mods. The wrappers go through the vanilla container rules, so the
 * Filtered Hopper's filter and the Stone Crusher's sides apply here too. Fabric does this by itself.
 */
@EventBusSubscriber(modid = Lqdfxsextras.MOD_ID)
public class ModCapabilities {

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.DUCTBLOCK_BE.asSupplier().get(),
                (duct, side) -> VanillaContainerWrapper.of(duct));

        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.FILTERED_HOPPER_BE.asSupplier().get(),
                (filter, side) -> VanillaContainerWrapper.of(filter));

        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.STONE_CRUSHER_BE.asSupplier().get(),
                (crusher, side) -> side == null ? null : new WorldlyContainerWrapper(crusher, side));

        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.BACKPACK_BE.asSupplier().get(),
                (backpack, side) -> side == null ? null : new WorldlyContainerWrapper(backpack, side));
    }
}
