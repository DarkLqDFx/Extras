package work.lqdfxnet.extras.tweaks.armorstand;

import net.blay09.mods.balm.platform.event.callback.ServerTickCallback;
import com.mojang.serialization.DataResult;
import net.minecraft.core.Holder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ResolvableProfile;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.Locale;
import java.util.UUID;

/**
 * <p>A player head with Curse of Binding on an armor stand turns the stand into a mannequin wearing
 * that player's skin. Permanent: the head is used up, the mannequin takes the stand's place,
 * rotation, chestplate/leggings/boots and hand items.<p>
 *
 * <p>Implemented with /summon + /item so it only relies on the mannequin's data format, not on its
 * Java setters (which have changed between versions). Unknown NBT keys are ignored by /summon,
 * so a renamed key degrades gracefully instead of crashing.<p>
 **/
public class ArmorStandMannequin {

    private static final int CHECK_INTERVAL_TICKS = 10;

    // [command slot name, equipment slot] - the head is intentionally not copied
    private static final String[][] COPIED_SLOTS = {
            {"armor.chest"}, {"armor.legs"}, {"armor.feet"}, {"weapon.mainhand"}, {"weapon.offhand"}
    };

    public static void initialize() {
        ServerTickCallback.ServerEntityTick.AFTER.register(ArmorStandMannequin::onEntityTick);
    }

    private static void onEntityTick(Entity entity) {
        if (!(entity instanceof ArmorStand stand)) return;
        if (!(stand.level() instanceof ServerLevel level)) return;
        if (stand.tickCount % CHECK_INTERVAL_TICKS != 0) return;

        ItemStack head = stand.getItemBySlot(EquipmentSlot.HEAD);
        if (!head.is(Items.PLAYER_HEAD)) return;

        ResolvableProfile profile = head.get(DataComponents.PROFILE);
        if (profile == null) return;

        Holder<Enchantment> binding = level.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.BINDING_CURSE);
        if (EnchantmentHelper.getItemEnchantmentLevel(binding, head) <= 0) return;

        replaceWithMannequin(level, stand, profile);
    }

    private static void replaceWithMannequin(ServerLevel level, ArmorStand stand, ResolvableProfile profile) {
        DataResult<Tag> encoded = ResolvableProfile.CODEC.encodeStart(NbtOps.INSTANCE, profile);
        Tag profileTag = encoded.result().orElse(null);
        if (profileTag == null) return;

        MinecraftServer server = level.getServer();
        CommandSourceStack source = server.createCommandSourceStack()
                .withLevel(level)
                .withSuppressedOutput();

        UUID newId = UUID.randomUUID();
        int[] u = UUIDUtil.uuidToIntArray(newId);
        String summon = String.format(Locale.ROOT,
                "summon minecraft:mannequin %.4f %.4f %.4f {UUID:[I;%d,%d,%d,%d],Rotation:[%.2ff,0.0f],"
                        + "profile:%s,immovable:1b,hide_description:1b}",
                stand.getX(), stand.getY(), stand.getZ(), u[0], u[1], u[2], u[3],
                stand.getYRot(), profileTag);

        server.getCommands().performPrefixedCommand(source, summon);

        // Only continue if the mannequin really exists, otherwise leave the stand alone
        if (level.getEntity(newId) == null) return;

        for (String[] slot : COPIED_SLOTS) {
            server.getCommands().performPrefixedCommand(source, String.format(Locale.ROOT,
                    "item replace entity %s %s from entity %s %s", newId, slot[0], stand.getUUID(), slot[0]));
        }

        stand.discard(); // no drops: the head is consumed, the gear now sits on the mannequin
    }
}
