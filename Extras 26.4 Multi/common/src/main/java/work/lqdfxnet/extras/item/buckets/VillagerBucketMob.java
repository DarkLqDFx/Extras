package work.lqdfxnet.extras.item.buckets;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import org.jspecify.annotations.Nullable;

/** The mobs an empty bucket can scoop up, and the sounds they make. */
public enum VillagerBucketMob {
    VILLAGER(EntityTypes.VILLAGER, SoundEvents.VILLAGER_NO, SoundEvents.VILLAGER_CELEBRATE),
    ZOMBIE_VILLAGER(EntityTypes.ZOMBIE_VILLAGER, SoundEvents.ZOMBIE_VILLAGER_HURT, SoundEvents.ZOMBIE_VILLAGER_AMBIENT),
    WANDERING_TRADER(EntityTypes.WANDERING_TRADER, SoundEvents.WANDERING_TRADER_NO, SoundEvents.WANDERING_TRADER_YES);

    private final EntityType<? extends Mob> entityType;
    private final SoundEvent scoopSound;
    private final SoundEvent releaseSound;

    VillagerBucketMob(EntityType<? extends Mob> entityType, SoundEvent scoopSound, SoundEvent releaseSound) {
        this.entityType = entityType;
        this.scoopSound = scoopSound;
        this.releaseSound = releaseSound;
    }

    public EntityType<? extends Mob> entityType() {
        return entityType;
    }

    public SoundEvent scoopSound() {
        return scoopSound;
    }

    public SoundEvent releaseSound() {
        return releaseSound;
    }

    /** Which of these the entity is, or null if it doesn't go in a bucket. */
    public static @Nullable VillagerBucketMob of(Entity entity) {
        for (VillagerBucketMob mob : values()) {
            if (entity.getType() == mob.entityType) return mob;
        }
        return null;
    }
}
