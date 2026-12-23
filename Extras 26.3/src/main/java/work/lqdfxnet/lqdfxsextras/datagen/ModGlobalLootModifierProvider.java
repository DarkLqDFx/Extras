package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.predicates.AllOfCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import work.lqdfxnet.lqdfxsextras.loot.WitherFragmentModifier;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {

    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, lqdfxsextras.MODID);
    }

    @Override
    protected void start() {

        // 26.3: a GLM takes ONE optional Holder<LootItemCondition>; several conditions are combined with AllOfCondition
        add("fragment_to_wither_skeleton",
                new WitherFragmentModifier(Optional.of(Holder.direct(AllOfCondition.allOf(
                        LootTableIdCondition.builder(Identifier.withDefaultNamespace("entities/wither_skeleton")),
                        LootItemKilledByPlayerCondition.killedByPlayer()
                ).build()))));
    }
}
