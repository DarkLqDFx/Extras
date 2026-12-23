package work.lqdfxnet.lqdfxsextras.tweaks.tools;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.DataMapHooks;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import java.util.List;

@EventBusSubscriber(modid = lqdfxsextras.MODID)
public class ToolUtilities {

    /* -----------------------------------------------------------
     *  Check for Correct Tool based on Config
     * ----------------------------------------------------------- */
    public static boolean isConfiguredTool(ItemStack tool, List<? extends String> allowedTools) {
        Identifier toolId = tool.get(DataComponents.ITEM_MODEL);
        //debugInfo("Tool in hand: {}", toolId);
        if (toolId == null) return  false;
        String toolKey = toolId.toString();
        return allowedTools.contains(toolKey);
    }

    /* -----------------------------------------------------------
     * Check for Efficiency (return level)
     * ----------------------------------------------------------- */
    private static Holder<Enchantment> EFFICIENCY_HOLDER;

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        EFFICIENCY_HOLDER = null;
    }

    public static int checkEfficiency(ItemStack tool, LevelAccessor world) {
        if (EFFICIENCY_HOLDER == null) {
            EFFICIENCY_HOLDER = world.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.EFFICIENCY);
        }
        return tool.getEnchantmentLevel(EFFICIENCY_HOLDER);
    }

    /* -----------------------------------------------------------
     *  Crop Age
     * ----------------------------------------------------------- */
    public static IntegerProperty getAgeProperty(Block block) {
        if (block instanceof BeetrootBlock) return BeetrootBlock.AGE;
        if (block instanceof CocoaBlock) return CocoaBlock.AGE;
        if (block instanceof NetherWartBlock) return NetherWartBlock.AGE;
        if (block instanceof CropBlock) return CropBlock.AGE;
        return null;
    }

    public static int getMaxAge(Block block) {
        if (block instanceof BeetrootBlock beetroot) return beetroot.getMaxAge();
        if (block instanceof CocoaBlock) return CocoaBlock.MAX_AGE;
        if (block instanceof NetherWartBlock) return NetherWartBlock.MAX_AGE;
        if (block instanceof CropBlock crop) return crop.getMaxAge();
        return -1;
    }

    /* -----------------------------------------------------------
     *  Consume Seed
     * ----------------------------------------------------------- */
    public static void consumeOneSeed(Player player, Item seedItem) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && stack.getItem() == seedItem) {
                stack.shrink(1);
                return;
            }
        }
    }

    /* -----------------------------------------------------------
     *  Get Seed for Crop
     * ----------------------------------------------------------- */
    public static Item getSeedFromCrop(ServerLevel level, BlockState state, BlockPos pos) {
        Block block = state.getBlock();
        if (!(block instanceof CropBlock)) return null;

        // Build loot context
        LootParams.Builder builder = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, state)
                .withParameter(LootContextParams.TOOL, ItemStack.EMPTY);

        List<ItemStack> drops = state.getDrops(builder);

        // Find the seed item in the drops
        for (ItemStack drop : drops) {
            Item item = drop.getItem();
            ItemStack itemStack = new ItemStack(item);
            if (itemStack.is(ItemTags.VILLAGER_PLANTABLE_SEEDS)) { return item; }
            // Carrots & potatoes drop themselves as seeds
            if (item instanceof Item) {
                if (block instanceof CropBlock crop) {
                    if (item == crop.asItem()) return item;
                }
            }
        }
        return null;
    }

    /* -----------------------------------------------------------
     *  TIER RADIUS MAPPING
     * ----------------------------------------------------------- */
    public static int getTierRadius(String toolKey) {
        if (toolKey == null) return 0;

        if (toolKey.contains("copper")) return 1;        // Low Tier 1 (3x3)
        if (toolKey.contains("gold")) return 1;          // Low Tier 1 (3x3)
        if (toolKey.contains("iron")) return 1;          // Low Tier 1 (3x3)
        if (toolKey.contains("diamond")) return 2;       // High Tier 2 (5x5)
        if (toolKey.contains("netherite")) return 2;     // High Tier 2 (5x5)

        return 0; // default No Tier 0 (1x1)
    }

    /* -----------------------------------------------------------
     *  UN-TILL FARMLAND: Converts farmland back to dirt.
     * ----------------------------------------------------------- */
    public static void unTill(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof FarmlandBlock)) return;
        BlockState dirt = BuiltInRegistries.BLOCK.getValue(Identifier.parse("minecraft:dirt")).defaultBlockState();
        level.setBlock(pos, dirt, Block.UPDATE_ALL);
    }

    /* -----------------------------------------------------------
     *  Checks block if it can be Tilled to farmland
     * ----------------------------------------------------------- */
    public static boolean canBeFarmland(Level level, ItemStack tool, BlockPos pos, Direction clickedFace) {
        Holder<BlockTransformer> transformer = tool.get(DataComponents.BLOCK_TRANSFORMER);
        if (transformer == null) return false;
        for (BlockTransformer.BlockTransformData data : DataMapHooks.getAllTransformers(transformer)) {
            if (data.disallowedFaces().contains(clickedFace)) continue;
            BlockState result = data.blockStateProvider().value().getOptionalState(level, level.getRandom(), pos);
            if (result != null) {
                return result.getBlock() instanceof FarmlandBlock;
            }
        }
        return false;
    }

    /* -----------------------------------------------------------
     * Custom Speed Calculation for BreakSpeed event
     * ----------------------------------------------------------- */
    public static float getBreakSpeed(MobEffectInstance haste, float base, float hardness) {
        int hasteLevel = haste != null ? haste.getAmplifier() + 1 : 0;
        float speed = base;
        if (hasteLevel > 0) {
            float hardnessScale = 1f + (float)(Math.log(1 + hardness) / Math.log(2));
            float hasteMultiplier = 1.0f + (0.25f * hasteLevel * hardnessScale);
            speed *= hasteMultiplier;
        }
        return speed;
    }
}