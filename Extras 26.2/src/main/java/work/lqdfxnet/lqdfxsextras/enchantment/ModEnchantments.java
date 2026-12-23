package work.lqdfxnet.lqdfxsextras.enchantment;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

public class ModEnchantments {
    public static final ResourceKey<Enchantment> LUMBER_JACK =
            ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, "lumber_jack"));
}
