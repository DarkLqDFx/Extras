package work.lqdfxnet.extras.platform;

import net.blay09.mods.balm.Balm;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** The few things shared code needs that each loader does differently and Balm doesn't cover. */
public interface PlatformHooks {

    PlatformHooks INSTANCE = Balm.<PlatformHooks>platformProxy()
            .withNeoForge("work.lqdfxnet.extras.neoforge.NeoForgePlatformHooks")
            .withFabric("work.lqdfxnet.extras.fabric.FabricPlatformHooks")
            .build();

    /** What a tool turns blocks into, including anything other mods add through the loader. */
    Iterable<BlockTransformer.BlockTransformData> getTransformers(Holder<BlockTransformer> transformer);

    /** Items worn in accessory slots that another mod adds (Curios on NeoForge, Trinkets on Fabric). Empty without such a mod. */
    default List<WornItem> getWornAccessories(Player player) {
        return List.of();
    }

    /** What those accessory slots should show on the body, which leaves out slots the player has hidden. */
    default List<ItemStack> getVisibleAccessories(LivingEntity entity) {
        return List.of();
    }
}
