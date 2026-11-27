package net.satisfy.griffins_and_roosts.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.world.feature.GriffinNestFeature;

public class FeatureRegistry {
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.FEATURE);

    public static final RegistrySupplier<Feature<NoneFeatureConfiguration>> GRIFFIN_NEST = FEATURES.register("griffin_nest", () -> new GriffinNestFeature(NoneFeatureConfiguration.CODEC));
    public static final ResourceKey<PlacedFeature> GRIFFIN_NEST_PLACED = ResourceKey.create(Registries.PLACED_FEATURE, GriffinRoosts.identifier("griffin_nest"));

    public static void init() {
        FEATURES.register();
    }
}
