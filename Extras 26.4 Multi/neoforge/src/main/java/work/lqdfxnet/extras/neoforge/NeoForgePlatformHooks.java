package work.lqdfxnet.extras.neoforge;

import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.DataMapHooks;
import work.lqdfxnet.extras.neoforge.compat.CuriosCompat;
import work.lqdfxnet.extras.platform.PlatformHooks;
import work.lqdfxnet.extras.platform.WornItem;

import java.util.List;

public class NeoForgePlatformHooks implements PlatformHooks {
    @Override
    public Iterable<BlockTransformer.BlockTransformData> getTransformers(Holder<BlockTransformer> transformer) {
        return DataMapHooks.getAllTransformers(transformer);
    }

    @Override
    public List<WornItem> getWornAccessories(Player player) {
        return CuriosCompat.getWornItems(player);
    }

    @Override
    public List<ItemStack> getVisibleAccessories(LivingEntity entity) {
        return CuriosCompat.getVisibleItems(entity);
    }
}
