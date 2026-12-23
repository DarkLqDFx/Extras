package work.lqdfxnet.extras.neoforge.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class AddItemStackModifier extends LootModifier {

    public static final MapCodec<AddItemStackModifier> CODEC = RecordCodecBuilder.mapCodec(instance ->
            LootModifier.codecStart(instance).and(
                    ItemStackTemplate.CODEC.fieldOf("stack").forGetter(inst -> inst.itemStack)).apply(instance,
                    (condition, priority, itemStackTemplate) -> new AddItemStackModifier(condition, itemStackTemplate)));
    private final ItemStackTemplate itemStack;

    // 26.3: conditions are now a single optional Holder<LootItemCondition> (combine several with AllOfCondition)
    public AddItemStackModifier(Optional<Holder<LootItemCondition>> condition, ItemStackTemplate itemStackTemplate) {
        super(condition, 1000);
        this.itemStack = itemStackTemplate;
    }

    @Override
    protected @NonNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, @NonNull LootContext context) {
        generatedLoot.add(itemStack.create());
        return generatedLoot;
    }

    @Override
    public @NonNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}