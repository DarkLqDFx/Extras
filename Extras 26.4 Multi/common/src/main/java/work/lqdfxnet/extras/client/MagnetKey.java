package work.lqdfxnet.extras.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.blay09.mods.balm.client.platform.event.callback.ClientTickCallback;
import net.minecraft.client.KeyMapping;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.item.magnet.MagnetToggle;

/** The key that turns magnets on and off, M unless the player changes it in the vanilla Controls screen. */
public class MagnetKey {

    private static KeyMapping toggleMagnet;

    public static void initialize(BalmClientRegistrars registrars) {
        registrars.keyMappings(keys -> toggleMagnet = keys.register(MagnetToggle.KEY_NAME,
                InputConstants.KEY_M, KeyMapping.Category.register(Lqdfxsextras.id("keys"))));

        ClientTickCallback.AFTER.register(client -> {
            while (toggleMagnet.consumeClick()) {
                if (client.player != null) Balm.networking().sendToServer(new MagnetToggle.TogglePayload());
            }
        });
    }
}
