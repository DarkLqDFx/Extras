package work.lqdfxnet.lqdfxsextras.block.stonecrusher;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import work.lqdfxnet.lqdfxsextras.block.ModBlockEntities;

/**
 * Exposes the crusher's slots to hoppers / ducts, furnace style:
 *   top    -> ingredient slot (insert only)
 *   sides  -> fuel slot (insert only, fuel items only)
 *   bottom -> the 12 output slots (extract only)
 */
@EventBusSubscriber
public class StoneCrusherCapabilities {

    @SubscribeEvent
    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.Item.BLOCK,
                ModBlockEntities.STONE_CRUSHER_BE.get(),
                (crusher, side) -> crusher.getItemHandler(side));
    }
}
