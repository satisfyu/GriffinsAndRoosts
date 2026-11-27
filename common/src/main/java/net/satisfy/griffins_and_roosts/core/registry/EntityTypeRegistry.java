package net.satisfy.griffins_and_roosts.core.registry;

import dev.architectury.registry.level.entity.EntityAttributeRegistry;
import dev.architectury.registry.level.entity.SpawnPlacementsRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.satisfy.griffins_and_roosts.core.block.GriffinRoostBlockEntity;
import net.satisfy.griffins_and_roosts.core.block.GriffinEggBlockEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.entity.GriffinFlare;

public class EntityTypeRegistry {
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.BLOCK_ENTITY_TYPE);
    private static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.ENTITY_TYPE);

    public static final RegistrySupplier<EntityType<Griffin>> GRIFFIN = ENTITY_TYPES.register("griffin", () -> EntityType.Builder.of(Griffin::new, MobCategory.CREATURE)
            .sized(1.6F, 2.6F)
            .eyeHeight(2.4F)
            .passengerAttachments(2.15F)
            .clientTrackingRange(10)
            .updateInterval(1)
            .build(GriffinRoosts.identifier("griffin").toString()));

    public static final RegistrySupplier<EntityType<GriffinFlare>> GRIFFIN_FLARE = ENTITY_TYPES.register("griffin_flare", () -> EntityType.Builder.<GriffinFlare>of(GriffinFlare::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(16).updateInterval(2).build(GriffinRoosts.identifier("griffin_flare").toString()));
    public static final RegistrySupplier<BlockEntityType<GriffinRoostBlockEntity>> GRIFFIN_ROOST = BLOCK_ENTITY_TYPES.register("griffin_roost", () -> BlockEntityType.Builder.of(GriffinRoostBlockEntity::new, ObjectRegistry.GRIFFIN_ROOST.get()).build(null));

    public static final RegistrySupplier<BlockEntityType<GriffinEggBlockEntity>> GRIFFIN_EGG = BLOCK_ENTITY_TYPES.register("griffin_egg", () -> BlockEntityType.Builder.of(GriffinEggBlockEntity::new, ObjectRegistry.GRIFFIN_EGG.get()).build(null));


    public static void init() {
        ENTITY_TYPES.register();
        BLOCK_ENTITY_TYPES.register();
        EntityAttributeRegistry.register(GRIFFIN, Griffin::createAttributes);
        SpawnPlacementsRegistry.register(GRIFFIN, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Griffin::checkGriffinSpawnRules);
    }
}
