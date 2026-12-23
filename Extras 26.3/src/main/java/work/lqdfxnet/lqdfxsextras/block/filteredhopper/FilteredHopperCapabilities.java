package work.lqdfxnet.lqdfxsextras.block.filteredhopper;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;

/**
 * Exposes the filter's single slot to pipes / storage mods, same as the duct.
 * The wrapper goes through Container#canPlaceItem, so capability inserts are filtered too.
 */
@EventBusSubscriber
public class FilteredHopperCapabilities {

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.FILTERED_HOPPER_BE.get(),
                (filter, side) -> VanillaContainerWrapper.of(filter));
    }
}
