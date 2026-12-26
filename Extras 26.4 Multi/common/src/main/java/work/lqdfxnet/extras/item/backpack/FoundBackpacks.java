package work.lqdfxnet.extras.item.backpack;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.Lqdfxsextras;
import work.lqdfxnet.extras.tag.ModTags;

import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;

/**
 * Backpacks you come across in the world: in loot chests, and worn by mobs. The chances are in the config. Which mobs
 * wear one is in the entity tag wears_backpacks, and what they carry is in the loot table backpacks/mob.
 */
public class FoundBackpacks {

    /** Loot tables that can hold a backpack. One that ends in / covers every table in that folder. */
    private static final List<String> CHESTS = List.of(
            "minecraft:chests/simple_dungeon",
            "minecraft:chests/abandoned_mineshaft",
            "minecraft:chests/village/");

    private static final ResourceKey<LootTable> MOB_LOOT = ResourceKey.create(Registries.LOOT_TABLE, Lqdfxsextras.id("backpacks/mob"));

    /** Called with everything a loot table is about to give. Sometimes adds an empty backpack in a random colour. */
    public static void addToChest(Identifier lootTable, RandomSource random, Consumer<ItemStack> loot) {
        if (isBackpackChest(lootTable.toString()) && roll(random, Config.backpackChestChance)) {
            loot.accept(randomColor(random));
        }
    }

    /** Called when a mob spawns, before it gets its armor. It drops the backpack when a player kills it. */
    public static void giveToMob(Mob mob, ServerLevelAccessor level) {
        if (!mob.is(ModTags.EntityTypes.WEARS_BACKPACKS) || !mob.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) return;

        RandomSource random = level.getRandom();
        if (!roll(random, Config.backpackMobChance)) return;

        ItemStack backpack = randomColor(random);
        if (roll(random, Config.backpackMobLootChance)) fill(backpack, level.getLevel(), random);
        mob.setItemSlot(EquipmentSlot.CHEST, backpack);
        mob.setDropChance(EquipmentSlot.CHEST, 1.0F);
    }

    private static boolean isBackpackChest(String lootTable) {
        return CHESTS.stream().anyMatch(chest -> chest.endsWith("/") ? lootTable.startsWith(chest) : lootTable.equals(chest));
    }

    private static boolean roll(RandomSource random, Config.Value<Double> percent) {
        return random.nextDouble() * 100 < percent.get();
    }

    private static ItemStack randomColor(RandomSource random) {
        return BackpackItem.dyed(Util.getRandom(DyeColor.values(), random));
    }

    // Puts each stack of loot in a random slot
    private static void fill(ItemStack backpack, ServerLevel level, RandomSource random) {
        LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        // With a seed of its own, because structures spawn their mobs off the server thread
        List<ItemStack> loot = level.getServer().reloadableRegistries().getLootTable(MOB_LOOT).getRandomItems(params, random.nextLong());

        NonNullList<ItemStack> slots = NonNullList.withSize(BackpackType.BASIC.slots(), ItemStack.EMPTY);
        List<Integer> order = Util.toShuffledList(IntStream.range(0, BackpackType.BASIC.slots()).boxed(), random);
        int used = 0;
        for (ItemStack stack : loot) {
            if (used < BackpackType.BASIC.slots() && BackpackType.BASIC.canHold(order.get(used), stack)) slots.set(order.get(used++), stack);
        }
        backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(slots));
    }
}
