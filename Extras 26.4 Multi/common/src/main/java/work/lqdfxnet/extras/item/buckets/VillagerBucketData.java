package work.lqdfxnet.extras.item.buckets;

import net.blay09.mods.balm.core.component.BalmDataComponentTypeRegistrar;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.item.ModItems;

import java.util.function.Supplier;

public class VillagerBucketData {
    private static final int TRADER_HOME_RADIUS = 16;   // same as vanilla

    public static Supplier<DataComponentType<CompoundTag>> VILLAGER_DATA;

    public static void initialize(BalmDataComponentTypeRegistrar components) {
        VILLAGER_DATA = components.register(
                "villager_data",
                CompoundTag.CODEC,              // how it's saved to disk (world save, item NBT on disk)
                ByteBufCodecs.COMPOUND_TAG      // how it's sent client<->server
        ).asSupplier();
    }

    // Deserializes a Villager entity from persisted bucket data. Not added to any level
    public static Villager loadVillager(CompoundTag villagerData, HolderLookup.Provider registries, Level level) {
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, registries, villagerData);
        Villager villager = new Villager(EntityTypes.VILLAGER, level);
        villager.load(input);
        return villager;
    }

    // Serializes a live villager into bucket-storable data, stripped of POI/identity state
    public static CompoundTag captureVillager(Villager villager) {
        villager.releasePoi(MemoryModuleType.HOME);
        villager.releasePoi(MemoryModuleType.JOB_SITE);
        villager.releasePoi(MemoryModuleType.POTENTIAL_JOB_SITE);
        villager.releasePoi(MemoryModuleType.MEETING_POINT);

        TagValueOutput output = TagValueOutput.createWithContext(
                ProblemReporter.DISCARDING, villager.level().registryAccess());
        villager.saveWithoutId(output);
        CompoundTag data = output.buildResult();

        data.remove("Brain");
        data.remove("UUID");
        return data;
    }

    // Clears the loaded villager's job/home/meeting-point memories so it re-searches on placement
    public static void resetMemoriesForPlacement(Villager villager) {
        villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        villager.getBrain().eraseMemory(MemoryModuleType.HOME);
        villager.getBrain().eraseMemory(MemoryModuleType.MEETING_POINT);
    }

    // Serializes a live zombie villager or wandering trader. A running cure and the trader's leaving timer are part
    // of the data, so both are paused in the bucket
    private static CompoundTag captureMob(Mob mob) {
        TagValueOutput output = TagValueOutput.createWithContext(
                ProblemReporter.DISCARDING, mob.level().registryAccess());
        mob.saveWithoutId(output);
        CompoundTag data = output.buildResult();

        data.remove("UUID");
        data.remove("Passengers");
        data.remove("Fire");            // the bucket puts out a zombie villager that is burning in the sun
        // Where the trader was heading: it would walk back there from wherever it is let out
        data.remove("wander_target");
        data.remove("home_pos");
        data.remove("home_radius");
        return data;
    }

    /* -----------------------------------------------------------
     * Shared by the player (event / item) and the dispenser
     * ----------------------------------------------------------- */

    /**
     * Puts a villager, zombie villager or wandering trader in a bucket: returns the filled bucket and removes the
     * mob from the world. Returns null (and touches nothing) if it can't be bucketed: another kind of mob, trading,
     * dead, or a villager type without a bucket variant.
     */
    public static @Nullable ItemStack bucketMob(Entity target) {
        VillagerBucketMob kind = VillagerBucketMob.of(target);
        if (kind == null || !(target instanceof Mob mob) || !mob.isAlive()) return null;
        if (mob instanceof AbstractVillager trader && trader.getTradingPlayer() != null) return null;

        DeferredItem filledItem = switch (kind) {
            case VILLAGER -> ModItems.VILLAGER_BUCKET_BY_TYPE.get(typeId((Villager) mob));
            case ZOMBIE_VILLAGER -> ModItems.VILLAGER_BUCKET_ZOMBIE;
            case WANDERING_TRADER -> ModItems.VILLAGER_BUCKET_WANDERING_TRADER;
        };
        if (filledItem == null) return null;

        ItemStack filled = filledItem.createStack();
        filled.set(VILLAGER_DATA.get(), mob instanceof Villager villager ? captureVillager(villager) : captureMob(mob));
        // A wandering trader's llamas stay behind: their leads drop, and they leave when its time would have run out
        mob.discard();
        return filled;
    }

    /**
     * Spawns the mob stored in the bucket, centred on spawnPos and facing yRot.
     * Returns false (nothing spawned) if the bucket is empty, the spot is blocked, or the mob would vanish at once
     * (zombie villagers in Peaceful).
     * The caller swaps the filled bucket for an empty one.
     */
    public static boolean releaseMob(ServerLevel level, ItemStack bucket, BlockPos spawnPos, float yRot) {
        CompoundTag data = bucket.get(VILLAGER_DATA.get());
        if (data == null || !(bucket.getItem() instanceof VillagerBucketItem item)) return false;
        if (!level.getBlockState(spawnPos).canBeReplaced()) return false;

        VillagerBucketMob kind = item.mob();
        if (level.getDifficulty() == Difficulty.PEACEFUL && !kind.entityType().isAllowedInPeaceful()) return false;

        Mob mob;
        if (kind == VillagerBucketMob.VILLAGER) {
            Villager villager = loadVillager(data, level.registryAccess(), level);
            resetMemoriesForPlacement(villager);
            mob = villager;
        } else {
            mob = kind.entityType().create(level, EntitySpawnReason.BUCKET);
            if (mob == null) return false;
            mob.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data));
        }

        // Someone carried it here, so it shouldn't despawn when they walk away for a golden apple
        if (mob instanceof ZombieVillager) mob.setPersistenceRequired();
        // Stay around here, like a trader that just arrived
        if (mob instanceof WanderingTrader) mob.setHomeTo(spawnPos, TRADER_HOME_RADIUS);

        mob.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
        mob.setYRot(yRot);
        mob.setXRot(0.0F);
        mob.yHeadRot = yRot;
        mob.yBodyRot = yRot;

        level.addFreshEntity(mob);
        level.playSound(null, spawnPos, kind.releaseSound(), SoundSource.NEUTRAL, 1.0F, 1.0F);
        return true;
    }

    public static Identifier typeId(Villager villager) {
        return BuiltInRegistries.VILLAGER_TYPE.getKey(villager.getVillagerData().type().value());
    }

}
