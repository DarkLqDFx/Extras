package work.lqdfxnet.lqdfxsextras.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import work.lqdfxnet.lqdfxsextras.block.ModBlocks;
import work.lqdfxnet.lqdfxsextras.lqdfxsextras;

import java.util.Optional;

/**
 * All ore models: base block texture + overlay from textures/block/ore_overlay/.
 * Not a provider itself - ModModelProvider.registerModels() calls {@link #register}.
 */
public final class ModOreModels {

    /* -----------------------------------------------------------
     * Template: assets/lqdfxsextras/models/block/template_ores.json
     *  Generated models are just { "parent": ores_template, "textures": { "all": base, "ore": overlay } }
     * ----------------------------------------------------------- */
    private static final TextureSlot ORE = TextureSlot.create("ore");
    private static final ModelTemplate ORE_TEMPLATE = new ModelTemplate(
            Optional.of(modLocation("block/template_ores")),
            Optional.empty(),
            TextureSlot.ALL, ORE);
    private static final ModelTemplate ORE_COLUMN_TEMPLATE = new ModelTemplate(
            Optional.of(modLocation("block/template_ores_column")),
            Optional.empty(),
            TextureSlot.END, TextureSlot.SIDE, ORE);

    private ModOreModels() {
    }

    public static void register(BlockModelGenerators blockModels) {
        customOres(blockModels);
        vanillaOres(blockModels);
    }


    private static void customOres(BlockModelGenerators blockModels) {
        /* -----------------------------------------------------------
         * Nether Ores
         * ----------------------------------------------------------- */
        Block netherrack = Blocks.NETHERRACK;
        Material basaltSide = TextureMapping.getBlockTexture(Blocks.BASALT, "_side");
        Material basaltTop = TextureMapping.getBlockTexture(Blocks.BASALT, "_top");

        modOreBlock(blockModels, ModBlocks.NETHER_COAL_ORE.get(), ORE_TEMPLATE, baseOreTextures(netherrack, "coal_ore"));
        modOreBlock(blockModels, ModBlocks.NETHER_COPPER_ORE.get(), ORE_TEMPLATE, baseOreTextures(netherrack, "copper_ore"));
        modOreBlock(blockModels, ModBlocks.NETHER_DIAMOND_ORE.get(), ORE_COLUMN_TEMPLATE, oreColumnTextures(basaltSide, basaltTop, "diamond_ore"));
        modOreBlock(blockModels, ModBlocks.NETHER_EMERALD_ORE.get(), ORE_TEMPLATE, baseOreTextures(netherrack, "emerald_ore"));
        modOreBlock(blockModels, ModBlocks.NETHER_IRON_ORE.get(), ORE_TEMPLATE, baseOreTextures(netherrack, "iron_ore"));
        modOreBlock(blockModels, ModBlocks.NETHER_LAPIS_ORE.get(), ORE_TEMPLATE, baseOreTextures(netherrack, "lapis_ore"));
        redstoneOreBlock(blockModels, ModBlocks.NETHER_REDSTONE_ORE.get(), netherrack);

        /* -----------------------------------------------------------
         * Overworld ores - Stone
         * ----------------------------------------------------------- */
        modOreBlock(blockModels, ModBlocks.STONE_QUARTZ_ORE.get(), ORE_TEMPLATE, baseOreTextures(Blocks.STONE, "quartz_ore"));

        /* -----------------------------------------------------------
         * Overworld ores - Deepslate
         * ----------------------------------------------------------- */
        modOreBlock(blockModels, ModBlocks.DEEPSLATE_QUARTZ_ORE.get(), ORE_COLUMN_TEMPLATE, oreColumnTextures(TextureMapping.getBlockTexture(Blocks.DEEPSLATE), TextureMapping.getBlockTexture(Blocks.DEEPSLATE, "_top"), "quartz_ore"));
    }

    /* -----------------------------------------------------------
     * Vanilla ores Retexture.
     * ----------------------------------------------------------- */
    private static void vanillaOres(BlockModelGenerators blockModels) {
        Block stone = Blocks.STONE;
        vanillaOreModel(blockModels, "coal_ore", stone, "coal_ore");
        vanillaOreModel(blockModels, "copper_ore", stone, "copper_ore");
        vanillaOreModel(blockModels, "iron_ore", stone, "iron_ore");
        vanillaOreModel(blockModels, "gold_ore", stone, "gold_ore");
        vanillaOreModel(blockModels, "diamond_ore", stone, "diamond_ore");
        vanillaOreModel(blockModels, "emerald_ore", stone, "emerald_ore");
        vanillaOreModel(blockModels, "lapis_ore", stone, "lapis_ore");
        vanillaOreModel(blockModels, "redstone_ore", stone, "redstone_ore_off");
        vanillaOreModel(blockModels, "redstone_ore_on", stone, "redstone_ore_on");

        Block deepslate = Blocks.DEEPSLATE;
        vanillaOreModel(blockModels, "deepslate_coal_ore", deepslate, "coal_ore");
        vanillaOreModel(blockModels, "deepslate_copper_ore", deepslate, "copper_ore");
        vanillaOreModel(blockModels, "deepslate_iron_ore", deepslate, "iron_ore");
        vanillaOreModel(blockModels, "deepslate_gold_ore", deepslate, "gold_ore");
        vanillaOreModel(blockModels, "deepslate_diamond_ore", deepslate, "diamond_ore");
        vanillaOreModel(blockModels, "deepslate_emerald_ore", deepslate, "emerald_ore");
        vanillaOreModel(blockModels, "deepslate_lapis_ore", deepslate, "lapis_ore");
        vanillaOreModel(blockModels, "deepslate_redstone_ore", deepslate, "redstone_ore_off");
        vanillaOreModel(blockModels, "deepslate_redstone_ore_on", deepslate, "redstone_ore_on");

        vanillaOreModel(blockModels, "nether_gold_ore", Blocks.NETHERRACK, "gold_ore");
        vanillaOreModel(blockModels, "nether_quartz_ore", Blocks.NETHERRACK, "quartz_ore");

    }

    /* -----------------------------------------------------------
     * Helpers
     * ----------------------------------------------------------- */

    /**
     * Base block's texture under "all", overlay under "ore".
     */
    private static TextureMapping baseOreTextures(Block base, String overlay) {
        return new TextureMapping()
                .put(TextureSlot.ALL, TextureMapping.getBlockTexture(base))
                .put(ORE, new Material(modLocation("block/ore_overlay/" + overlay)));
    }

    /**
     * MOD block: model at lqdfxsextras:block/<name> + single-variant blockstate.
     */
    private static void modOreBlock(BlockModelGenerators blockModels, Block block, ModelTemplate template, TextureMapping textures) {
        Identifier model = template.create(block, textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(
                BlockModelGenerators.createSimpleBlock(block, BlockModelGenerators.plainVariant(model)));
    }

    /**
     * MOD redstone ore: off + _on models, blockstate switches on LIT.
     */
    private static void redstoneOreBlock(BlockModelGenerators blockModels, Block block, Block base) {
        Identifier off = ORE_TEMPLATE.create(block, baseOreTextures(base, "redstone_ore_off"), blockModels.modelOutput);
        Identifier on = ORE_TEMPLATE.createWithSuffix(block, "_on", baseOreTextures(base, "redstone_ore_on"), blockModels.modelOutput);

        MultiVariant offVariant = BlockModelGenerators.plainVariant(off);
        MultiVariant onVariant = BlockModelGenerators.plainVariant(on);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block)
                .with(BlockModelGenerators.createBooleanModelDispatch(BlockStateProperties.LIT, onVariant, offVariant)));
    }

    /**
     * MOD basalt ore: top/sides are different
     **/
    private static TextureMapping oreColumnTextures(Material side, Material end, String overlay) {
        return new TextureMapping()
                .put(TextureSlot.SIDE, side)
                .put(TextureSlot.END, end)
                .put(ORE, new Material(modLocation("block/ore_overlay/" + overlay)));
    }

    /**
     * Vanilla block: only the model, written to minecraft:block/<vanillaModel>.
     */
    private static void vanillaOreModel(BlockModelGenerators blockModels, String vanillaModel, Block base, String overlay) {
        ORE_TEMPLATE.create(
                Identifier.withDefaultNamespace("block/" + vanillaModel),
                baseOreTextures(base, overlay),
                blockModels.modelOutput);
    }

    private static Identifier modLocation(String path) {
        return Identifier.fromNamespaceAndPath(lqdfxsextras.MODID, path);
    }
}
