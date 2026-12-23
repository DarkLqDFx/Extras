package work.lqdfxnet.extras.item.buckets;

import net.blay09.mods.balm.Balm;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class VillagerBucketItem extends Item {
    public VillagerBucketItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NonNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();

        if (player == null || !player.isCrouching()) return InteractionResult.PASS;
        if (!stack.has(VillagerBucketData.VILLAGER_DATA.get())) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        // Same rule as placing a block: into the clicked block if it's replaceable (grass, snow…), else beside it
        BlockPos clicked = context.getClickedPos();
        BlockPos spawnPos = level.getBlockState(clicked).canBeReplaced()
                ? clicked
                : clicked.relative(context.getClickedFace());

        if (!VillagerBucketData.releaseVillager((ServerLevel) level, stack, spawnPos, player.getYRot())) {
            return InteractionResult.FAIL;
        }

        // Filled bucket -> empty bucket in the same hand (creative keeps the filled one, like vanilla buckets)
        player.setItemInHand(context.getHand(), ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
        return InteractionResult.SUCCESS;
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, @NonNull TooltipDisplay display, @NonNull Consumer<Component> builder, @NonNull TooltipFlag flag) {
        CompoundTag villagerData = itemStack.get(VillagerBucketData.VILLAGER_DATA.get());

        // No villager inside (e.g. from the creative search tab or /give), or no world loaded: nothing to show
        Player viewer = Balm.safeClientAccess().getClientPlayer();
        if (villagerData == null || context.registries() == null || viewer == null) {
            super.appendHoverText(itemStack, context, display, builder, flag);
            return;
        }

        // Build a throwaway Villager purely to read its fields — never added to a level
        Villager villager = VillagerBucketData.loadVillager(villagerData, context.registries(), viewer.level());

        if (villager.hasCustomName()) {
            builder.accept(villager.getCustomName().copy().withStyle(ChatFormatting.BLUE));
        }

        builder.accept(villagerTypeTooltip(villager));

        if (villager.isBaby()) {
            builder.accept(Component.translatable("tooltip.lqdfxsextras.baby"));
        } else {
            builder.accept(villagerProfessionTooltip(villager));
        }

        super.appendHoverText(itemStack, context, display, builder, flag);
    }

    private static Component villagerTypeTooltip(Villager villager) {
        //VillagerType type = villager.getVillagerData().type().value();
        Identifier typeId = VillagerBucketData.typeId(villager);
        String biomeName = capitalize(typeId.getPath());
        return Component.translatable("tooltip.lqdfxsextras.villager_type", biomeName)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC);
    }

    private static Component villagerProfessionTooltip(Villager villager) {
        Holder<VillagerProfession> profession = villager.getVillagerData().profession();
        Identifier professionId = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession.value());
        Component professionName = Component.translatable("entity.minecraft.villager." + professionId.getPath());

        boolean showsLevel = !professionId.getPath().equals("none") && !professionId.getPath().equals("nitwit");
        if (showsLevel) {
            return Component.translatable("tooltip.lqdfxsextras.villager_profession_level",
                    professionName, villager.getVillagerData().level()).withStyle(ChatFormatting.AQUA);
        } else if (professionId.getPath().equals("nitwit")) {
            return Component.translatable("entity.minecraft.villager.nitwit").withStyle(ChatFormatting.DARK_GREEN);
        } else {
            return Component.translatable("tooltip.lqdfxsextras.unemployed").withStyle(ChatFormatting.DARK_GRAY);
        }
    }

    private static String capitalize(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

}
