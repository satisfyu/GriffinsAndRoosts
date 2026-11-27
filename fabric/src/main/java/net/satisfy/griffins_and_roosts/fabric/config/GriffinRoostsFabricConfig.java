package net.satisfy.griffins_and_roosts.fabric.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import net.minecraft.util.Mth;

@Config(name = "griffins_and_roosts")
@Config.Gui.Background("minecraft:textures/block/stripped_spruce_log.png")
public class GriffinRoostsFabricConfig implements ConfigData {
    @ConfigEntry.Gui.CollapsibleObject
    public GriffinSettings griffins = new GriffinSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public EggSettings eggs = new EggSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public InfoTooltipSettings infoTooltips = new InfoTooltipSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public MiscSettings misc = new MiscSettings();

    public static class GriffinSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int griffinTameChance = 33;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int griffinRareColorChance = 5;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100)
        public int griffinDarkColorChance = 5;

        @ConfigEntry.Gui.Tooltip
        public double griffinFlightSpeedMultiplier = 1.0;

        @ConfigEntry.Gui.Tooltip
        public boolean enableTntDrops = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableStormWinds = true;
    }

    public static class EggSettings {
        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1200, max = 720000)
        public int eggHatchDuration = 168000;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 32)
        public int eggCareRange = 8;
    }

    public static class InfoTooltipSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean showEggInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showRoostInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showGriffinInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showMomentumBar = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showGadgetInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showSetBonusTooltips = true;
    }

    public static class MiscSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableSpeedEffects = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableAerobatics = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableFlightTutorial = true;
    }

    @Override
    public void validatePostLoad() {
        griffins.griffinFlightSpeedMultiplier = Mth.clamp(griffins.griffinFlightSpeedMultiplier, 0.1, 3.0);
    }
}
