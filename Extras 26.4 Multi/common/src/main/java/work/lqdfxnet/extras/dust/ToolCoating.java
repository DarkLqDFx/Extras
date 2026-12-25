package work.lqdfxnet.extras.dust;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.blay09.mods.balm.platform.event.callback.BlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import work.lqdfxnet.extras.Config;
import work.lqdfxnet.extras.tweaks.tools.MiningSpeed;

/** The coating on a tool and how many uses it has left. Mining speed is here, the rest is called from EnchantmentHelperMixin. */
public record ToolCoating(CoatingType type, int uses) {

    /** A tool holds at most this many dusts' worth of uses. */
    public static final int MAX_DUST = 8;

    private static final float QUARTZ_MINING_SPEED = 1.25F;
    private static final float GOLD_BONUS_XP = 0.5F;
    private static final float DIAMOND_BONUS_DAMAGE = 2.0F;

    public static final Codec<ToolCoating> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            CoatingType.CODEC.fieldOf("type").forGetter(ToolCoating::type),
            ExtraCodecs.POSITIVE_INT.fieldOf("uses").forGetter(ToolCoating::uses)
    ).apply(instance, ToolCoating::new));

    public static final StreamCodec<ByteBuf, ToolCoating> STREAM_CODEC = StreamCodec.composite(
            CoatingType.STREAM_CODEC, ToolCoating::type,
            ByteBufCodecs.VAR_INT, ToolCoating::uses,
            ToolCoating::new);

    public static void initialize() {
        // Runs on the client and the server, like MiningSpeed. Only multiply: on Fabric this is progress, not speed
        BlockCallback.DigSpeed.EVENT.register(ToolCoating::onMiningSpeed);
    }

    public static @Nullable ToolCoating get(ItemStack stack) {
        return Config.toolCoatings.get() ? stack.get(DustData.COATING.get()) : null;
    }

    private static boolean has(ItemStack stack, CoatingType type) {
        ToolCoating coating = get(stack);
        return coating != null && coating.type() == type;
    }

    // Doesn't add to the mod's Haste mining boost, or Deepslate ores would become instant mine
    private static float onMiningSpeed(BlockGetter level, BlockPos pos, BlockState state, Player player, float speed) {
        ItemStack tool = player.getMainHandItem();
        if (!has(tool, CoatingType.QUARTZ) || tool.getDestroySpeed(state) <= 1.0F) return speed;
        if (MiningSpeed.isBoosted(level, pos, state, player)) return speed;
        return speed * QUARTZ_MINING_SPEED;
    }

    /** Called each time a tool is about to lose durability: uses up the coating, and returns the durability to take. */
    public static int onDurabilityLoss(ItemStack stack, int amount, RandomSource random) {
        ToolCoating coating = get(stack);
        if (coating == null) return amount;

        if (coating.uses() > 1) {
            stack.set(DustData.COATING.get(), new ToolCoating(coating.type(), coating.uses() - 1));
        } else {
            stack.remove(DustData.COATING.get());
        }
        return coating.type() == CoatingType.IRON && random.nextBoolean() ? 0 : amount;
    }

    public static int bonusExperience(ItemStack stack, int amount, RandomSource random) {
        if (amount <= 0 || !has(stack, CoatingType.GOLD)) return amount;
        // The random part keeps the average right for small amounts
        return amount + (int) (amount * GOLD_BONUS_XP + random.nextFloat());
    }

    public static float bonusMeleeDamage(ItemStack stack, float damage) {
        return has(stack, CoatingType.DIAMOND) ? damage + DIAMOND_BONUS_DAMAGE : damage;
    }
}
