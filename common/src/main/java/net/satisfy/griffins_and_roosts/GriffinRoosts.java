package net.satisfy.griffins_and_roosts;

import net.minecraft.resources.ResourceLocation;
import net.satisfy.griffins_and_roosts.core.event.CommonEvents;
import net.satisfy.griffins_and_roosts.core.network.GriffinRoostsNetworking;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;
import net.satisfy.griffins_and_roosts.core.registry.SoundEventRegistry;
import net.satisfy.griffins_and_roosts.core.registry.ArmorSetRegistry;
import net.satisfy.griffins_and_roosts.core.registry.MenuTypeRegistry;
import net.satisfy.griffins_and_roosts.core.registry.TabRegistry;
import net.satisfy.griffins_and_roosts.core.registry.TriggerRegistry;
import net.satisfy.griffins_and_roosts.core.registry.DataComponentRegistry;
import net.satisfy.griffins_and_roosts.core.registry.FeatureRegistry;

public class GriffinRoosts {
    public static final String MOD_ID = "griffins_and_roosts";

    public static ResourceLocation identifier(String name) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, name);
    }

    public static void init() {
        SoundEventRegistry.init();
        DataComponentRegistry.init();
        ObjectRegistry.init();
        EntityTypeRegistry.init();
        MenuTypeRegistry.init();
        TabRegistry.init();
        ArmorSetRegistry.init();
        TriggerRegistry.init();
        FeatureRegistry.init();
        CommonEvents.init();
        GriffinRoostsNetworking.init();
    }
}
