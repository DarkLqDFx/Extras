package work.lqdfxnet.lqdfxsextras;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;


public class Config {

    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // Mob Rules
    public static ModConfigSpec.BooleanValue mrCreepersBurn;
    public static ModConfigSpec.BooleanValue mrVexSpawn;
    public static ModConfigSpec.BooleanValue mrEvokerDeath;
    public static ModConfigSpec.BooleanValue mrNetherSkeleton;

    public static ModConfigSpec.BooleanValue mrPigLitters;


    // Mob Griefing
    public static ModConfigSpec.BooleanValue mrCreeperGriefing;
    public static ModConfigSpec.BooleanValue mrEndermanGriefing;
    public static ModConfigSpec.BooleanValue mrFarmLand;
    public static ModConfigSpec.BooleanValue mrGhastGriefing;
    public static ModConfigSpec.BooleanValue mrSilverfishGriefing;


    // Mining Tweaks
    public static ModConfigSpec.BooleanValue imsEnable;
    public static ModConfigSpec.ConfigValue<List<? extends String>> imsTools;
    public static ModConfigSpec.BooleanValue imsTNTBreaksEnable;
    public static ModConfigSpec.IntValue imsTNTBreakRadius;

    // Harvesting Tweaks
    public static ModConfigSpec.BooleanValue ihuReplantEnabled;
    public static ModConfigSpec.BooleanValue ihuRadiusTillEnabled;
    public static ModConfigSpec.BooleanValue ihuUnTillEnabled;
    public static ModConfigSpec.IntValue ihuEfficiencyLvl;
    public static ModConfigSpec.ConfigValue<List<? extends String>> ihuTools;

    // Minecart Tweaks
    public static ModConfigSpec.BooleanValue mmWoolEnabled;
    public static ModConfigSpec.DoubleValue mmWoolVolume;

    static {

        /* -----------------------------------------------------------
         * Mob Rules
         * ----------------------------------------------------------- */
        BUILDER.comment("Mob behavior rules").push("Mob Rules");

        mrCreepersBurn = BUILDER.comment("Creepers burn in daylight").define("creepersBurn", true);
        mrVexSpawn = BUILDER.comment("Allow vexes to spawn (TRUE Vanilla behaviour)").define("vexSpawning", true);
        mrEvokerDeath = BUILDER.comment("Evoker death despawns Vex (TRUE Vanilla behaviour)").define("evokerDeath", false);
        mrNetherSkeleton = BUILDER.comment("Replace Skeletons in Nether with Wither Skeletons").define("allWitherSkeletons", false);

        mrPigLitters = BUILDER.comment("When breeding Pigs, there is a chance of up to 3 offspring").define("pigLitters", true);

        mrCreeperGriefing = BUILDER.comment("Creeper explosions damage blocks (TRUE Vanilla behaviour)").define("creeperGriefing", true);
        mrEndermanGriefing = BUILDER.comment("Endermen pick up blocks (TRUE Vanilla behaviour)").define("endermanGriefing", true);
        mrFarmLand = BUILDER.comment("Mobs trample farmland (TRUE Vanilla behaviour)").define("farm_land_griefing", true);
        mrGhastGriefing = BUILDER.comment("Ghast fireballs damage terrain (TRUE Vanilla behaviour)").define("ghastGriefing", true);
        mrSilverfishGriefing = BUILDER.comment("Silverfish infest blocks (TRUE Vanilla behaviour)").define("silverfishGriefing", true);

        BUILDER.pop();

        /* -----------------------------------------------------------
         * Mining Tweaks
         * ----------------------------------------------------------- */
        BUILDER.comment("Mining Tweaks").push("Mining Tweaks");

        imsEnable = BUILDER.comment("Enable Mining Speed Tweak?").define("miningSpeedEnabled", true);

        imsTools = BUILDER
                .comment("Tools that should get a speed bump:")
                .defineListAllowEmpty("mining_speed_tools", List.of("minecraft:diamond_pickaxe", "minecraft:netherite_pickaxe"), () -> "", Config::validateItem);

        imsTNTBreaksEnable = BUILDER.comment("Enable TNT breaks Bedrock").define("tntBreaksBedrock", true);

        imsTNTBreakRadius = BUILDER
                .comment("Radius of Bedrock affected by blast.\nNote: TNT must be on Bedrock to be effective!")
                .defineInRange("tntBreakRadius",1,1,3);

        BUILDER.pop();

        /* -----------------------------------------------------------
         * Harvesting Tweaks
         * ----------------------------------------------------------- */
        BUILDER.comment("Harvesting Tweaks").push("Harvesting Tweaks");

        ihuReplantEnabled = BUILDER.comment("Enable Crop replanting").define("cropReplanting", true);

        ihuRadiusTillEnabled =BUILDER.comment("Enable Hoe Tools to Till farmland in a radius?").define("unTilling", true);

        ihuUnTillEnabled = BUILDER.comment("Enable Hoe Tools to unTilling farmland?").define("unTilling", true);

        ihuTools = BUILDER
                .comment("List of Hoe Tools")
                .defineListAllowEmpty("hoeTools",
                        List.of("minecraft:wooden_hoe","minecraft:stone_hoe","minecraft:copper_hoe","minecraft:iron_hoe","minecraft:golden_hoe","minecraft:diamond_hoe", "minecraft:netherite_hoe"),
                        () -> "",
                        Config::validateItem);

        ihuEfficiencyLvl = BUILDER
                .comment("Extra efficiency level applied to tilling")
                .defineInRange("ihu_efficiency_lvl", 1, 0, 5);

        BUILDER.pop();

        /* -----------------------------------------------------------
         * Minecart Tweaks
         * ----------------------------------------------------------- */
        BUILDER.comment("Minecart Tweaks").push("Minecart Tweaks");

        mmWoolEnabled = BUILDER.comment("Minecarts on rails placed on wool are quieter (client side)").define("woolMuffleEnabled", true);

        mmWoolVolume = BUILDER
                .comment("Volume multiplier for minecarts on rails placed on wool.\n0.0 = silent, 1.0 = vanilla volume")
                .defineInRange("woolMuffleVolume", 0.0, 0.0, 1.0);

        BUILDER.pop();

    }

    private static boolean validateItem(final Object obj) {
        return obj instanceof String toolName && BuiltInRegistries.ITEM.containsKey(Identifier.parse(toolName));
    }

    public static final ModConfigSpec SPEC = BUILDER.build();
}
