package work.lqdfxnet.extras;

import com.mojang.serialization.DataResult;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.platform.config.schema.BalmConfigSchema;
import net.blay09.mods.balm.platform.config.schema.ConfigValidator;
import net.blay09.mods.balm.platform.config.schema.ConfiguredProperty;
import net.blay09.mods.balm.platform.config.schema.builder.ConfigCategoryBuilder;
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
    public static final Value<Boolean> mrEvokerDeath;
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

    // Harvesting Tweaks
    public static final Value<Boolean> ihuReplantEnabled;
    public static final Value<Boolean> ihuTillEnabled;
    public static final Value<Integer> ihuEfficiencyLvl;
    public static final Value<List<String>> ihuTools;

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
        mrEvokerDeath = bool(mobRules, "evokerDeath", false, "Evoker death despawns Vex (TRUE Vanilla behaviour)");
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

        imsEnable = bool(mining, "miningSpeedEnabled", true, "Enable Mining Speed Tweak?");

        imsTools = items(mining, "mining_speed_tools", "Tools that should get a speed bump:",
                "minecraft:diamond_pickaxe", "minecraft:netherite_pickaxe");

        imsTNTBreaksEnable = bool(mining, "tntBreaksBedrock", true, "Enable TNT breaks Bedrock");

        // Keep comments on one line: Balm's Fabric config writer doesn't put a # in front of a second line
        imsTNTBreakRadius = new Value<>(mining.property("tntBreakRadius")
                .comment("Radius of Bedrock affected by blast. Note: TNT must be on Bedrock to be effective!")
                .intOf(1, 1, 3));

        /* -----------------------------------------------------------
         * Harvesting Tweaks
         * ----------------------------------------------------------- */
        var harvesting = schema.category("Harvesting Tweaks").comment("Harvesting Tweaks");

        ihuReplantEnabled = bool(harvesting, "cropReplanting", true, "Enable Crop replanting");

        // One switch for both. The NeoForge-only version declared radius tilling and un-tilling as two options,
        // but both used the key "unTilling", so they were always the same setting.
        ihuTillEnabled = bool(harvesting, "unTilling", true, "Enable Hoe Tools to Till farmland in a radius, and to unTill farmland?");

        ihuTools = items(harvesting, "hoeTools", "List of Hoe Tools",
                "minecraft:wooden_hoe", "minecraft:stone_hoe", "minecraft:copper_hoe", "minecraft:iron_hoe",
                "minecraft:golden_hoe", "minecraft:diamond_hoe", "minecraft:netherite_hoe");

        ihuEfficiencyLvl = new Value<>(harvesting.property("ihu_efficiency_lvl")
                .comment("Extra efficiency level applied to tilling")
                .intOf(1, 0, 5));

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

    // A list of item ids. Only the format is checked: on Fabric other mods may not have registered their items yet
    private static Value<List<String>> items(ConfigCategoryBuilder category, String name, String comment, String... defaults) {
        ConfigValidator<String> validItemId = value -> Identifier.tryParse(value) != null
                ? DataResult.success(value)
                : DataResult.error(() -> "Not a valid item id: " + value);
        return new Value<>(category.property(name).comment(comment).validateWith(validItemId).listOf(String.class, List.of(defaults)));
    }

    public static void register() {
        Balm.config().registerConfig(SCHEMA);
    }
}
