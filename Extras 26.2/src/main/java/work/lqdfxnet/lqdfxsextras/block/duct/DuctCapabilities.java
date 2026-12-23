package work.lqdfxnet.lqdfxsextras.block.duct;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;

@EventBusSubscriber
public class DuctCapabilities {

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.DUCTBLOCK_BE.get(),
                (duct, side) -> VanillaContainerWrapper.of(duct));
    }
}