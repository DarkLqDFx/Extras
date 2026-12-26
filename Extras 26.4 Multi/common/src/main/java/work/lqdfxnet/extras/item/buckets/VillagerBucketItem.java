package work.lqdfxnet.extras.item.buckets;

import net.blay09.mods.balm.Balm;
import net.minecraft.ChatFormatting;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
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
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class VillagerBucketItem extends Item {
    private final VillagerBucketMob mob;

    public VillagerBucketItem(VillagerBucketMob mob, Properties properties) {
        super(properties);
        this.mob = mob;
    }

    public VillagerBucketMob mob() {
        return mob;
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

        if (!VillagerBucketData.releaseMob((ServerLevel) level, stack, spawnPos, player.getYRot())) {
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

        switch (mob) {
            case VILLAGER -> villagerTooltip(villagerData, context, viewer, builder);
            case ZOMBIE_VILLAGER -> zombieVillagerTooltip(villagerData, context.registries(), builder);
            case WANDERING_TRADER -> wanderingTraderTooltip(villagerData, context.registries(), builder);
        }

        super.appendHoverText(itemStack, context, display, builder, flag);
    }

    private static void villagerTooltip(CompoundTag villagerData, TooltipContext context, Player viewer, Consumer<Component> builder) {
        // Build a throwaway Villager purely to read its fields — never added to a level
        Villager villager = VillagerBucketData.loadVillager(villagerData, context.registries(), viewer.level());

        if (villager.hasCustomName()) {
            builder.accept(villager.getCustomName().copy().withStyle(ChatFormatting.BLUE));
        }

        builder.accept(villagerTypeTooltip(villager.getVillagerData()));

        if (villager.isBaby()) {
            builder.accept(Component.translatable("tooltip.lqdfxsextras.baby"));
        } else {
            builder.accept(villagerProfessionTooltip(villager.getVillagerData()));
        }
    }

    // Read straight from the saved data: a zombie villager that is being cured does things to the level when it loads
    private static void zombieVillagerTooltip(CompoundTag data, HolderLookup.Provider registries, Consumer<Component> builder) {
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, registries, data);
        customNameTooltip(input, builder);

        VillagerData villagerData = input.read("VillagerData", VillagerData.CODEC).orElse(null);
        if (villagerData == null) return;

        builder.accept(villagerTypeTooltip(villagerData));
        if (input.getBooleanOr("IsBaby", false)) {
            builder.accept(Component.translatable("tooltip.lqdfxsextras.baby"));
        } else {
            builder.accept(villagerProfessionTooltip(villagerData));
        }
    }

    private static void wanderingTraderTooltip(CompoundTag data, HolderLookup.Provider registries, Consumer<Component> builder) {
        ValueInput input = TagValueInput.create(ProblemReporter.DISCARDING, registries, data);
        customNameTooltip(input, builder);

        int ticksLeft = input.getIntOr("DespawnDelay", 0);   // 0: never leaves (from a spawn egg)
        if (ticksLeft > 0) {
            int minutes = Mth.positiveCeilDiv(ticksLeft, SharedConstants.TICKS_PER_MINUTE);
            builder.accept(Component.translatable("tooltip.lqdfxsextras.trader_time_left", minutes).withStyle(ChatFormatting.GOLD));
        }
    }

    private static void customNameTooltip(ValueInput input, Consumer<Component> builder) {
        input.read("CustomName", ComponentSerialization.CODEC)
                .ifPresent(name -> builder.accept(name.copy().withStyle(ChatFormatting.BLUE)));
    }

    private static Component villagerTypeTooltip(VillagerData villagerData) {
        Identifier typeId = BuiltInRegistries.VILLAGER_TYPE.getKey(villagerData.type().value());
        String biomeName = capitalize(typeId.getPath());
        return Component.translatable("tooltip.lqdfxsextras.villager_type", biomeName)
                .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC);
    }

    private static Component villagerProfessionTooltip(VillagerData villagerData) {
        Holder<VillagerProfession> profession = villagerData.profession();
        Identifier professionId = BuiltInRegistries.VILLAGER_PROFESSION.getKey(profession.value());
        Component professionName = Component.translatable("entity.minecraft.villager." + professionId.getPath());

        boolean showsLevel = !professionId.getPath().equals("none") && !professionId.getPath().equals("nitwit");
        if (showsLevel) {
            return Component.translatable("tooltip.lqdfxsextras.villager_profession_level",
                    professionName, villagerData.level()).withStyle(ChatFormatting.AQUA);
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
