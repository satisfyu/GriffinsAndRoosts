package net.satisfy.griffins_and_roosts.neoforge.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class GriffinRoostsNeoForgeConfig {
    public static final ModConfigSpec COMMON;
    private static final ModConfigSpec.IntValue GRIFFIN_TAME_CHANCE;
    private static final ModConfigSpec.IntValue GRIFFIN_RARE_COLOR_CHANCE;
    private static final ModConfigSpec.IntValue GRIFFIN_DARK_COLOR_CHANCE;
    private static final ModConfigSpec.DoubleValue GRIFFIN_FLIGHT_SPEED_MULTIPLIER;
    private static final ModConfigSpec.BooleanValue ENABLE_AEROBATICS;
    private static final ModConfigSpec.BooleanValue ENABLE_TNT_DROPS;
    private static final ModConfigSpec.BooleanValue ENABLE_STORM_WINDS;
    private static final ModConfigSpec.IntValue EGG_HATCH_DURATION;
    private static final ModConfigSpec.IntValue EGG_CARE_RANGE;
    private static final ModConfigSpec.BooleanValue SHOW_EGG_INFO;
    private static final ModConfigSpec.BooleanValue SHOW_ROOST_INFO;
    private static final ModConfigSpec.BooleanValue SHOW_GRIFFIN_INFO;
    private static final ModConfigSpec.BooleanValue SHOW_MOMENTUM_BAR;
    private static final ModConfigSpec.BooleanValue SHOW_GADGET_INFO;
    private static final ModConfigSpec.BooleanValue ENABLE_FLIGHT_TUTORIAL;
    private static final ModConfigSpec.BooleanValue SHOW_SET_BONUS_TOOLTIPS;
    private static final ModConfigSpec.BooleanValue ENABLE_SPEED_EFFECTS;

    public static int griffinTameChance = 33;
    public static int griffinRareColorChance = 5;
    public static int griffinDarkColorChance = 5;
    public static double griffinFlightSpeedMultiplier = 1.0;
    public static boolean enableAerobatics = true;
    public static boolean enableTntDrops = true;
    public static boolean enableStormWinds = true;
    public static int eggHatchDuration = 168000;
    public static int eggCareRange = 8;
    public static boolean showEggInfo = true;
    public static boolean showRoostInfo = true;
    public static boolean showGriffinInfo = true;
    public static boolean showMomentumBar = true;
    public static boolean showGadgetInfo = true;
    public static boolean enableFlightTutorial = true;
    public static boolean showSetBonusTooltips = true;
    public static boolean enableSpeedEffects = true;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.comment("Taming and riding Griffins.").push("Griffins");
        GRIFFIN_TAME_CHANCE = builder.comment("Chance in percent that a wild Griffin is tamed each time you feed it Griffin Feed. Other food does not tame it.").defineInRange("griffinTameChance", 33, 0, 100);
        GRIFFIN_RARE_COLOR_CHANCE = builder.comment("Chance in percent that a wild Griffin has gray or white feathers instead of brown ones.").defineInRange("griffinRareColorChance", 5, 0, 100);
        GRIFFIN_DARK_COLOR_CHANCE = builder.comment("Chance in percent that a Griffin chick hatches with dark feathers. Dark Griffins only come from breeding.").defineInRange("griffinDarkColorChance", 5, 0, 100);
        GRIFFIN_FLIGHT_SPEED_MULTIPLIER = builder.comment("How fast a Griffin flies while you ride it. 1.0 = a bit slower than an Elytra.").defineInRange("griffinFlightSpeedMultiplier", 1.0, 0.1, 3.0);
        ENABLE_TNT_DROPS = builder.comment("A Griffin with a Dispenser can drop lit TNT. Never works while the mobGriefing game rule is off.").define("enableTntDrops", true);
        ENABLE_STORM_WINDS = builder.comment("Gusts push your Griffin around while you fly in a thunderstorm. Tailwind gives you extra momentum, and lightning can startle your Griffin.").define("enableStormWinds", true);
        builder.pop();

        builder.comment("Hatching Griffin Eggs.").push("Eggs");
        EGG_HATCH_DURATION = builder.comment("How long a Griffin Egg needs to hatch, in ticks. 24000 ticks = 1 day.").defineInRange("eggHatchDuration", 168000, 1200, 720000);
        EGG_CARE_RANGE = builder.comment("Radius in blocks around a Griffin Egg. An adult Griffin within it takes care of the egg for you.").defineInRange("eggCareRange", 8, 1, 32);
        builder.pop();

        builder.comment("Info panels shown when you look at a block or a Griffin. Only affects your own screen.").push("Info Tooltips");
        SHOW_EGG_INFO = builder.comment("Shows how a Griffin Egg is doing and what it needs.").define("showEggInfo", true);
        SHOW_ROOST_INFO = builder.comment("Shows the name and destinations of a Griffin Roost.").define("showRoostInfo", true);
        SHOW_GRIFFIN_INFO = builder.comment("Shows the bond, gear and controls of a Griffin.").define("showGriffinInfo", true);
        SHOW_MOMENTUM_BAR = builder.comment("Shows the momentum of your Griffin in place of the experience bar while you fly it.").define("showMomentumBar", true);
        SHOW_GADGET_INFO = builder.comment("Shows what the gadget of your Griffin holds while you ride it.").define("showGadgetInfo", true);
        SHOW_SET_BONUS_TOOLTIPS = builder.comment("Griffin Rider's clothing shows its set pieces and bonus in the item tooltip.").define("showSetBonusTooltips", true);
        builder.pop();

        builder.comment("Everything else.").push("Misc");
        ENABLE_SPEED_EFFECTS = builder.comment("Wind, a wider view and rushing air while you dive fast on a Griffin. Only affects your own screen.").define("enableSpeedEffects", true);
        ENABLE_AEROBATICS = builder.comment("Steer a flying Griffin with rolls and loops instead of turning level. Only affects your own controls.").define("enableAerobatics", true);
        ENABLE_FLIGHT_TUTORIAL = builder.comment("Explains flying step by step the first time you ride a Griffin. Every step is shown only once.").define("enableFlightTutorial", true);
        builder.pop();
        COMMON = builder.build();
    }

    private GriffinRoostsNeoForgeConfig() {
    }

    public static void sync() {
        griffinTameChance = GRIFFIN_TAME_CHANCE.get();
        griffinRareColorChance = GRIFFIN_RARE_COLOR_CHANCE.get();
        griffinDarkColorChance = GRIFFIN_DARK_COLOR_CHANCE.get();
        griffinFlightSpeedMultiplier = GRIFFIN_FLIGHT_SPEED_MULTIPLIER.get();
        enableAerobatics = ENABLE_AEROBATICS.get();
        enableTntDrops = ENABLE_TNT_DROPS.get();
        enableStormWinds = ENABLE_STORM_WINDS.get();
        eggHatchDuration = EGG_HATCH_DURATION.get();
        eggCareRange = EGG_CARE_RANGE.get();
        showEggInfo = SHOW_EGG_INFO.get();
        showRoostInfo = SHOW_ROOST_INFO.get();
        showGriffinInfo = SHOW_GRIFFIN_INFO.get();
        showMomentumBar = SHOW_MOMENTUM_BAR.get();
        showGadgetInfo = SHOW_GADGET_INFO.get();
        enableFlightTutorial = ENABLE_FLIGHT_TUTORIAL.get();
        showSetBonusTooltips = SHOW_SET_BONUS_TOOLTIPS.get();
        enableSpeedEffects = ENABLE_SPEED_EFFECTS.get();
    }
}
