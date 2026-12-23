package work.lqdfxnet.lqdfxsextras.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import work.lqdfxnet.lqdfxsextras.item.ModItems;

public class WitherFragmentModifier extends LootModifier {

    public static final MapCodec<WitherFragmentModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            codecStart(inst).apply(inst, WitherFragmentModifier::new));

    public WitherFragmentModifier(LootItemCondition[] conditions, int priority) {
        super(conditions, priority);
    }

    public WitherFragmentModifier(LootItemCondition[] conditions) {
        this(conditions, 1000);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        boolean hasSkull = loot.stream().anyMatch(s -> s.is(Items.WITHER_SKELETON_SKULL));
        if (!hasSkull) {
            loot.add(new ItemStack(ModItems.WITHER_SKELETON_FRAGMENTED_SKULL.get()));
        }
        return loot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
