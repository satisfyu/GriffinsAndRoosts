package net.satisfy.griffins_and_roosts.core.registry;

import net.satisfy.foundation.armor.ArmorSet;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;

public final class ArmorSetRegistry {
    private ArmorSetRegistry() {
    }

    public static void init() {
        ArmorSet.builder("tooltip.griffins_and_roosts.set.griffin_rider")
                .piece(ObjectRegistry.GRIFFIN_RIDER_CAP)
                .piece(ObjectRegistry.GRIFFIN_RIDER_JACKET)
                .piece(ObjectRegistry.GRIFFIN_RIDER_TROUSERS)
                .piece(ObjectRegistry.GRIFFIN_RIDER_BOOTS)
                .bonus("tooltip.griffins_and_roosts.set.griffin_rider.bonus")
                .tooltipVisible(PlatformHelper::showSetBonusTooltips)
                .register();
    }
}
