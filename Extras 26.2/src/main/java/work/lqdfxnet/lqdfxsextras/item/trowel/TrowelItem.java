package work.lqdfxnet.lqdfxsextras.item.trowel;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import work.lqdfxnet.lqdfxsextras.tag.ModTags;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class TrowelItem extends Item {

    /** A hotbar block plus its position among the hotbar blocks (0 = first block from the left). */
    private record Candidate(ItemStack stack, int rank) {}

    public TrowelItem(Properties properties) {
        super(properties);
    }

    public static TrowelItemMode getMode(ItemStack trowel) {
        return trowel.getOrDefault(TrowelItemData.MODE.get(), TrowelItemMode.RANDOM);
    }

    /* -----------------------------------------------------------
     * Sneak + right-click in the air: cycle mode
     *  (Sneak + right-click on a block still places, so you can build against chests etc.)
     * ----------------------------------------------------------- */
    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (!player.isSecondaryUseActive()) return InteractionResult.PASS;

        ItemStack trowel = player.getItemInHand(hand);
        if (!level.isClientSide()) {
            TrowelItemMode next = getMode(trowel).next();
            trowel.set(TrowelItemData.MODE.get(), next);
            player.sendOverlayMessage(Component.translatable("item.lqdfxsextras.iron_trowel.mode", next.displayName()));
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.5F, 1.2F);
        }
        return InteractionResult.SUCCESS;
    }

    /* -----------------------------------------------------------
     * Right-click on a block: place a weighted-random hotbar block
     * ----------------------------------------------------------- */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack trowel = context.getItemInHand();
        Player player = context.getPlayer();
        Level level = context.getLevel();

        if (!(trowel.getItem() instanceof TrowelItem)) { return InteractionResult.PASS; }
        if (player == null) return InteractionResult.PASS;

        List<Candidate> candidates = getHotBarBlocks(player);
        if (candidates.isEmpty()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        ItemStack placeableBlock = pickWeighted(candidates, getMode(trowel), level.getRandom());
        BlockItem blockItem = (BlockItem) placeableBlock.getItem();

        BlockHitResult hitResult = new BlockHitResult(context.getClickLocation(), context.getClickedFace(),
                context.getClickedPos(), context.isInside());
        BlockPlaceContext placeContext = new BlockPlaceContext(level, player, context.getHand(), placeableBlock, hitResult);

        InteractionResult result = blockItem.place(placeContext);
        if (result.consumesAction()) {
            level.playSound(null, placeContext.getClickedPos(), SoundEvents.COPPER_HIT, SoundSource.PLAYERS);
            trowel.hurtAndBreak(1, player, context.getHand());
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }


    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> builder, TooltipFlag flag) {
        builder.accept(Component.translatable("item.lqdfxsextras.iron_trowel.mode", getMode(stack).displayName())
                .withStyle(ChatFormatting.GRAY));
        builder.accept(Component.translatable("item.lqdfxsextras.iron_trowel.hint")
                .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
        super.appendHoverText(stack, context, display, builder, flag);
    }

    /* -----------------------------------------------------------
     * Weighted pick
     * ----------------------------------------------------------- */
    private static List<Candidate> getHotBarBlocks(Player player) {
        List<Candidate> blocks = new ArrayList<>();
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem && !stack.is(ModTags.Items.TROWEL_BLACKLIST)) {
                blocks.add(new Candidate(stack, blocks.size()));
            }
        }
        return blocks;
    }

    private static int weight(Candidate c, int total, TrowelItemMode mode) {
        int orderWeight = total - c.rank();          // first block = total, last block = 1
        int countWeight = c.stack().getCount();
        return switch (mode) {
            case RANDOM -> 1;
            case HOTBAR_ORDER -> orderWeight;
            case STACK_SIZE -> countWeight;
            case BOTH -> orderWeight * countWeight;
        };
    }

    private static ItemStack pickWeighted(List<Candidate> candidates, TrowelItemMode mode, RandomSource random) {
        int n = candidates.size();
        int totalWeight = 0;
        for (Candidate c : candidates) totalWeight += weight(c, n, mode);

        int roll = random.nextInt(totalWeight);
        for (Candidate c : candidates) {
            roll -= weight(c, n, mode);
            if (roll < 0) return c.stack();
        }
        return candidates.getLast().stack();
    }
}
