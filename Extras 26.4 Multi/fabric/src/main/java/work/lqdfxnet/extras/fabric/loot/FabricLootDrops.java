package work.lqdfxnet.extras.fabric.loot;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import work.lqdfxnet.extras.item.ModItems;
import work.lqdfxnet.extras.item.backpack.FoundBackpacks;

/**
 * Fabric version of the NeoForge loot modifiers. A wither skeleton killed by a player drops a skull fragment when it didn't
 * drop a skull, and some loot chests hold a backpack.
 */
public class FabricLootDrops {

    private static final ResourceKey<LootTable> WITHER_SKELETON =
            ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("entities/wither_skeleton"));

    public static void initialize() {
        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> {
            if (!table.is(WITHER_SKELETON) || !context.hasParameter(LootContextParams.LAST_DAMAGE_PLAYER)) return;
            if (drops.stream().noneMatch(stack -> stack.is(Items.WITHER_SKELETON_SKULL))) {
                drops.add(ModItems.WITHER_SKELETON_FRAGMENTED_SKULL.createStack());
            }
        });

        LootTableEvents.MODIFY_DROPS.register((table, context, drops) -> table.unwrapKey().ifPresent(key ->
                FoundBackpacks.addToChest(key.identifier(), context.getRandom(), drops::add)));
    }
}
