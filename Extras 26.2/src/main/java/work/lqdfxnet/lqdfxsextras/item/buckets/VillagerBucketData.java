package work.lqdfxnet.lqdfxsextras.item.buckets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.lqdfxsextras.item.ModItems;

import java.util.function.Supplier;

public class VillagerBucketData {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, "lqdfxsextras");

    public static final Supplier<DataComponentType<CompoundTag>> VILLAGER_DATA =
            DATA_COMPONENTS.registerComponentType(
                    "villager_data",
                    builder -> builder
                            .persistent(CompoundTag.CODEC)                      // how it's saved to disk (world save, item NBT on disk)
                            .networkSynchronized(ByteBufCodecs.COMPOUND_TAG)    // how it's sent client<->server
            );

    /** Deserializes a Villager entity from persisted bucket data. Not added to any level. */
    public static Villager loadVillager(CompoundTag villagerData, HolderLookup.Provider registries, Level level) {
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, registries, villagerData);
        Villager villager = new Villager(EntityType.VILLAGER, level);
        villager.load(input);
        return villager;
    }

    /** Serializes a live villager into bucket-storable data, stripped of POI/identity state. */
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

    /** Clears the loaded villager's job/home/meeting-point memories so it re-searches on placement. */
    public static void resetMemoriesForPlacement(Villager villager) {
        villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
        villager.getBrain().eraseMemory(MemoryModuleType.HOME);
        villager.getBrain().eraseMemory(MemoryModuleType.MEETING_POINT);
    }

    /* -----------------------------------------------------------
     * Shared by the player (event / item) and the dispenser
     * ----------------------------------------------------------- */

    /**
     * Puts the villager in a bucket: returns the filled bucket and removes the villager from the world.
     * Returns null (and touches nothing) if it can't be bucketed: trading, dead, or a villager type
     * without a bucket variant.
     */
    public static @Nullable ItemStack bucketVillager(Villager villager) {
        if (!villager.isAlive() || villager.getTradingPlayer() != null) return null;

        DeferredItem<Item> filledItem = ModItems.VILLAGER_BUCKET_BY_TYPE.get(typeId(villager));
        if (filledItem == null) return null;

        ItemStack filled = new ItemStack(filledItem.get());
        filled.set(VILLAGER_DATA.get(), captureVillager(villager));
        villager.discard();
        return filled;
    }

    /**
     * Spawns the villager stored in the bucket, centred on spawnPos and facing yRot.
     * Returns false (nothing spawned) if the bucket has no villager or the spot is blocked.
     * The caller swaps the filled bucket for an empty one.
     */
    public static boolean releaseVillager(ServerLevel level, ItemStack bucket, BlockPos spawnPos, float yRot) {
        CompoundTag data = bucket.get(VILLAGER_DATA.get());
        if (data == null) return false;
        if (!level.getBlockState(spawnPos).canBeReplaced()) return false;

        Villager villager = loadVillager(data, level.registryAccess(), level);
        resetMemoriesForPlacement(villager);

        villager.setPos(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5);
        villager.setYRot(yRot);
        villager.setXRot(0.0F);
        villager.yHeadRot = yRot;
        villager.yBodyRot = yRot;

        level.addFreshEntity(villager);
        level.playSound(null, spawnPos, SoundEvents.VILLAGER_NO, SoundSource.NEUTRAL, 1.0F, 1.0F);
        return true;
    }

    public static Identifier typeId(Villager villager) {
        return BuiltInRegistries.VILLAGER_TYPE.getKey(villager.getVillagerData().type().value());
    }

}