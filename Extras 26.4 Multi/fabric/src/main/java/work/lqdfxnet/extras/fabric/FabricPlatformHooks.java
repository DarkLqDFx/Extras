package work.lqdfxnet.extras.fabric;

import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import work.lqdfxnet.extras.fabric.compat.TrinketsCompat;
import work.lqdfxnet.extras.platform.PlatformHooks;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.List;

public class FabricPlatformHooks implements PlatformHooks {
    @Override
    public Iterable<BlockTransformer.BlockTransformData> getTransformers(Holder<BlockTransformer> transformer) {
        return transformer.value().transforms();
    }

    @Override
    public List<WornItem> getWornAccessories(Player player) {
        return TrinketsCompat.getWornItems(player);
    }

    @Override
    public List<ItemStack> getVisibleAccessories(LivingEntity entity) {
        return TrinketsCompat.getVisibleItems(entity);
    }
}
