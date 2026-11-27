package net.satisfy.griffins_and_roosts.platform.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import net.satisfy.griffins_and_roosts.fabric.config.GriffinRoostsFabricConfig;

public class PlatformHelperImpl {
    private static GriffinRoostsFabricConfig config() {
        return AutoConfig.getConfigHolder(GriffinRoostsFabricConfig.class).getConfig();
    }

    public static int griffinTameChance() {
        return config().griffins.griffinTameChance;
    }

    public static int griffinRareColorChance() {
        return config().griffins.griffinRareColorChance;
    }

    public static int griffinDarkColorChance() {
        return config().griffins.griffinDarkColorChance;
    }

    public static double griffinFlightSpeedMultiplier() {
        return config().griffins.griffinFlightSpeedMultiplier;
    }

    public static boolean enableAerobatics() {
        return config().misc.enableAerobatics;
    }

    public static boolean showRoostInfo() {
        return config().infoTooltips.showRoostInfo;
    }

    public static boolean enableSpeedEffects() {
        return config().misc.enableSpeedEffects;
    }

    public static boolean showMomentumBar() {
        return config().infoTooltips.showMomentumBar;
    }

    public static boolean enableFlightTutorial() {
        return config().misc.enableFlightTutorial;
    }

    public static boolean enableTntDrops() {
        return config().griffins.enableTntDrops;
    }

    public static boolean showGadgetInfo() {
        return config().infoTooltips.showGadgetInfo;
    }

    public static boolean showSetBonusTooltips() {
        return config().infoTooltips.showSetBonusTooltips;
    }

    public static boolean showGriffinInfo() {
        return config().infoTooltips.showGriffinInfo;
    }

    public static int eggHatchDuration() {
        return config().eggs.eggHatchDuration;
    }

    public static int eggCareRange() {
        return config().eggs.eggCareRange;
    }

    public static boolean showEggInfo() {
        return config().infoTooltips.showEggInfo;
    }

    public static boolean enableStormWinds() {
        return config().griffins.enableStormWinds;
    }
}
