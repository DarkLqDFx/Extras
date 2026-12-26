package work.lqdfxnet.extras.neoforge.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.item.backpack.FoundBackpacks;

import java.util.Optional;

/** Sometimes adds a backpack to loot chests. Which chests and how often is in FoundBackpacks, shared with Fabric. */
public class BackpackChestModifier extends LootModifier {

    public static final MapCodec<BackpackChestModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            codecStart(inst).apply(inst, BackpackChestModifier::new));

    public BackpackChestModifier(Optional<Holder<LootItemCondition>> condition, int priority) {
        super(condition, priority);
    }

    @Override
    protected @NonNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, @NonNull LootContext context) {
        FoundBackpacks.addToChest(context.getQueriedLootTableId(), context.getRandom(), loot::add);
        return loot;
    }

    @Override
    public @NonNull MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
