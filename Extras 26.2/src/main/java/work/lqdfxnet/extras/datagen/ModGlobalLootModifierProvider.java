package work.lqdfxnet.extras.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;
import net.neoforged.neoforge.common.loot.LootTableIdCondition;
import work.lqdfxnet.extras.loot.WitherFragmentModifier;
import work.lqdfxnet.extras.lqdfxsextras;

import java.util.concurrent.CompletableFuture;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, lqdfxsextras.MODID);
    }

    @Override
    protected void start() {
        /*
        add("fragment_to_wither_skeleton",
                new AddItemStackModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(Identifier.withDefaultNamespace("entities/wither_skeleton")).build(),
                        LootItemRandomChanceCondition.randomChance(0.2f).build() },
                        new ItemStackTemplate(ModItems.WITHER_SKELETON_FRAGMENTED_SKULL.get())));

         */

        add("fragment_to_wither_skeleton",
                new WitherFragmentModifier(new LootItemCondition[]{
                        new LootTableIdCondition.Builder(Identifier.withDefaultNamespace("entities/wither_skeleton")).build(),
                        LootItemKilledByPlayerCondition.killedByPlayer().build()
                }));

    }
}
