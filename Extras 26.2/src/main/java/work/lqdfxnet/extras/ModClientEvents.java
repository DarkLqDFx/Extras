package work.lqdfxnet.extras;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import work.lqdfxnet.extras.menu.ModMenuTypes;
import work.lqdfxnet.extras.menu.custom.StoneCrusherScreen;

@EventBusSubscriber(modid = lqdfxsextras.MODID, value = Dist.CLIENT)
public class ModClientEvents {
    @SubscribeEvent
    public static void onRegisterMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.STONE_CRUSHER_MENU.get(), StoneCrusherScreen::new);
    }
}
