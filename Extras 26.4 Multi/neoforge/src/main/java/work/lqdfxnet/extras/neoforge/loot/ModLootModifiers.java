package work.lqdfxnet.extras.neoforge.loot;

import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import work.lqdfxnet.extras.Lqdfxsextras;

import java.util.function.Supplier;

public class ModLootModifiers {

    public static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, Lqdfxsextras.MOD_ID);

    public static final Supplier<MapCodec<AddItemStackModifier>> ADD_ITEMSTACK =
            LOOT_MODIFIERS.register("add_itemstack", () -> AddItemStackModifier.CODEC);

    public static final Supplier<MapCodec<WitherFragmentModifier>> WITHER_FRAGMENT =
            LOOT_MODIFIERS.register("wither_fragment", () -> WitherFragmentModifier.CODEC);

    public static final Supplier<MapCodec<BackpackChestModifier>> BACKPACK_CHEST =
            LOOT_MODIFIERS.register("backpack_chest", () -> BackpackChestModifier.CODEC);

    public static void register(IEventBus eventBus) {
        LOOT_MODIFIERS.register(eventBus);
    }
}
