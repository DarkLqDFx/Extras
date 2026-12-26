package work.lqdfxnet.extras;

import com.mojang.serialization.DataResult;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.schema.BalmConfigSchema;
import net.blay09.mods.balm.platform.config.schema.ConfigValidator;
import net.blay09.mods.balm.platform.config.schema.ConfiguredProperty;
import net.blay09.mods.balm.platform.config.schema.builder.ConfigCategoryBuilder;
import net.blay09.mods.balm.platform.config.schema.builder.ConfigPropertyBuilder;
import net.minecraft.resources.Identifier;

import java.util.List;

/**
 * All config options. Balm reads and writes the file on both loaders: config/lqdfxsextras-local.toml,
 * the same file, sections and keys the NeoForge-only version of the mod used.
 */
public class Config {

    /** One option. get() returns the current value, or the default while the config isn't loaded yet. */
    public record Value<T>(ConfiguredProperty<T> property) {
        public T get() {
            var active = Balm.config().getActiveConfig(SCHEMA);
            return active != null ? active.getRaw(property) : property.defaultValue();
        }
    }

    private static final BalmConfigSchema SCHEMA;

    // Mob Rules
    public static final Value<Boolean> mrCreepersBurn;
    public static final Value<Boolean> mrVexSpawn;
    public static final Value<Boolean> mrNetherSkeleton;

    public static final Value<Boolean> mrPigLitters;


    // Mob Griefing
    public static final Value<Boolean> mrCreeperGriefing;
    public static final Value<Boolean> mrEndermanGriefing;
    public static final Value<Boolean> mrFarmLand;
    public static final Value<Boolean> mrGhastGriefing;
    public static final Value<Boolean> mrSilverfishGriefing;


    // Mining Tweaks
    public static final Value<Boolean> imsEnable;
    public static final Value<List<String>> imsTools;
    public static final Value<Boolean> imsTNTBreaksEnable;
    public static final Value<Integer> imsTNTBreakRadius;
    public static final Value<Boolean> excavatorPaths;

    // Harvesting Tweaks
    public static final Value<Boolean> ihuReplantEnabled;
    public static final Value<Boolean> ihuTillEnabled;
    public static final Value<List<String>> ihuTools;

    // Stone Crusher
    public static final Value<Boolean> crusherHigherOreRates;

    // Dust Tweaks
    public static final Value<Boolean> dustInfusing;
    public static final Value<Boolean> dustRepairs;
    public static final Value<Boolean> toolCoatings;
    public static final Value<Integer> coatingUses;

    // Backpacks (chances in percent)
    public static final Value<Double> backpackChestChance;
    public static final Value<Double> backpackMobChance;
    public static final Value<Double> backpackMobLootChance;

    // Minecart Tweaks
    public static final Value<Boolean> mmWoolEnabled;
    public static final Value<Double> mmWoolVolume;

    static {
        var schema = BalmConfigSchema.create(Lqdfxsextras.id("local"));

        /* -----------------------------------------------------------
         * Mob Rules
         * ----------------------------------------------------------- */
        var mobRules = schema.category("Mob Rules").comment("Mob behavior rules");

        mrCreepersBurn = bool(mobRules, "creepersBurn", true, "Creepers burn in daylight");
        mrVexSpawn = bool(mobRules, "vexSpawning", true, "Allow vexes to spawn (TRUE Vanilla behaviour)");
        mrNetherSkeleton = bool(mobRules, "allWitherSkeletons", false, "Replace Skeletons in Nether with Wither Skeletons");

        mrPigLitters = bool(mobRules, "pigLitters", true, "When breeding Pigs, there is a chance of up to 3 offspring");

        mrCreeperGriefing = bool(mobRules, "creeperGriefing", true, "Creeper explosions damage blocks (TRUE Vanilla behaviour)");
        mrEndermanGriefing = bool(mobRules, "endermanGriefing", true, "Endermen pick up blocks (TRUE Vanilla behaviour)");
        mrFarmLand = bool(mobRules, "farm_land_griefing", true, "Mobs trample farmland (TRUE Vanilla behaviour)");
        mrGhastGriefing = bool(mobRules, "ghastGriefing", true, "Ghast fireballs damage terrain (TRUE Vanilla behaviour)");
        mrSilverfishGriefing = bool(mobRules, "silverfishGriefing", true, "Silverfish infest blocks (TRUE Vanilla behaviour)");

        /* -----------------------------------------------------------
         * Mining Tweaks
         * ----------------------------------------------------------- */
        var mining = schema.category("Mining Tweaks").comment("Mining Tweaks");

        // Synced: the client works out mining speed too, so it has to use the server's settings
        imsEnable = new Value<>(mining.property("miningSpeedEnabled").synced()
                .comment("Enable Mining Speed Tweak?").boolOf(true));

        imsTools = items(mining.property("mining_speed_tools").synced(), "Tools that should get a speed bump:",
                "minecraft:diamond_pickaxe", "minecraft:netherite_pickaxe");

        imsTNTBreaksEnable = bool(mining, "tntBreaksBedrock", true, "Enable TNT breaks Bedrock");

        // Keep comments on one line: Balm's Fabric config writer doesn't put a # in front of a second line
        imsTNTBreakRadius = new Value<>(mining.property("tntBreakRadius")
                .comment("Radius of Bedrock affected by blast. Note: TNT must be on Bedrock to be effective!")
                .intOf(1, 1, 3));

        // Synced: the client has to know if a right-click does anything
        excavatorPaths = new Value<>(mining.property("excavatorPaths").synced()
                .comment("Excavators make 3x3 paths on right-click, or a single block while sneaking").boolOf(false));

        /* -----------------------------------------------------------
         * Harvesting Tweaks
         * ----------------------------------------------------------- */
        var harvesting = schema.category("Harvesting Tweaks").comment("Harvesting Tweaks");

        ihuReplantEnabled = bool(harvesting, "cropReplanting", true, "Enable Crop replanting");

        // One switch for both. The NeoForge-only version declared radius tilling and un-tilling as two options,
        // but both used the key "unTilling", so they were always the same setting.
        ihuTillEnabled = bool(harvesting, "unTilling", true, "Enable Hoe Tools to Till farmland in a radius, and to unTill farmland?");

        ihuTools = items(harvesting.property("hoeTools"), "List of Hoe Tools",
                "minecraft:wooden_hoe", "minecraft:stone_hoe", "minecraft:copper_hoe", "minecraft:iron_hoe",
                "minecraft:golden_hoe", "minecraft:diamond_hoe", "minecraft:netherite_hoe");

        /* -----------------------------------------------------------
         * Stone Crusher (the Fortune levels are in CrushingFortune)
         * ----------------------------------------------------------- */
        var crusher = schema.category("Stone Crusher").comment("Stone Crusher");

        // Synced: JEI shows the rates on the client
        crusherHigherOreRates = new Value<>(crusher.property("higherOreRates").synced()
                .comment("Crush ores at Fortune III rates (Nether: Fortune IV) instead of Fortune I (Nether: Fortune II)")
                .boolOf(false));

        /* -----------------------------------------------------------
         * Dust Tweaks (the costs and effects are in DustType and ToolCoating)
         * ----------------------------------------------------------- */
        var dusts = schema.category("Dust Tweaks").comment("Uses for the Stone Crusher's dusts");

        // Synced: the client shows the anvil result, the mining speed and the tooltips
        dustInfusing = new Value<>(dusts.property("dustInfusing").synced()
                .comment("Raise enchantments with dust in the anvil").boolOf(true));

        dustRepairs = new Value<>(dusts.property("dustRepairs").synced()
                .comment("Repair gear in the anvil with dust of its own material").boolOf(true));

        toolCoatings = new Value<>(dusts.property("toolCoatings").synced()
                .comment("Craft a tool with dust to coat it for a number of uses").boolOf(true));

        coatingUses = new Value<>(dusts.property("coatingUses").synced()
                .comment("Uses each dust adds to a coating. A tool holds up to 8 dust").intOf(50, 1, 1000));

        /* -----------------------------------------------------------
         * Backpacks (which chests and mobs is in FoundBackpacks)
         * ----------------------------------------------------------- */
        var backpacks = schema.category("Backpacks").comment("Backpacks found in the world");

        backpackChestChance = percent(backpacks, "chestChance", 5, "Chance in percent that a dungeon, mineshaft or village chest holds a backpack. 0 = never");
        backpackMobChance = percent(backpacks, "mobChance", 1, "Chance in percent that a zombie, skeleton or piglin spawns wearing a backpack. 0 = never");
        backpackMobLootChance = percent(backpacks, "mobLootChance", 33, "Chance in percent that a backpack worn by a mob has some loot in it");

        /* -----------------------------------------------------------
         * Minecart Tweaks
         * ----------------------------------------------------------- */
        var minecarts = schema.category("Minecart Tweaks").comment("Minecart Tweaks");

        mmWoolEnabled = bool(minecarts, "woolMuffleEnabled", true, "Minecarts on rails placed on wool are quieter (client side)");

        mmWoolVolume = new Value<>(minecarts.property("woolMuffleVolume")
                .comment("Volume multiplier for minecarts on rails placed on wool. 0.0 = silent, 1.0 = vanilla volume")
                .doubleOf(0.0, 0.0, 1.0));

        SCHEMA = schema;
    }

    private static Value<Boolean> bool(ConfigCategoryBuilder category, String name, boolean defaultValue, String comment) {
        return new Value<>(category.property(name).comment(comment).boolOf(defaultValue));
    }

    private static Value<Double> percent(ConfigCategoryBuilder category, String name, double defaultValue, String comment) {
        return new Value<>(category.property(name).comment(comment).doubleOf(defaultValue, 0.0, 100.0));
    }

    // A list of item ids. Only the format is checked: on Fabric other mods may not have registered their items yet
    private static Value<List<String>> items(ConfigPropertyBuilder property, String comment, String... defaults) {
        ConfigValidator<String> validItemId = value -> Identifier.tryParse(value) != null
                ? DataResult.success(value)
                : DataResult.error(() -> "Not a valid item id: " + value);
        return new Value<>(property.comment(comment).validateWith(validItemId).listOf(String.class, List.of(defaults)));
    }

    public static void register() {
        Balm.config().registerConfig(SCHEMA);
    }
}
