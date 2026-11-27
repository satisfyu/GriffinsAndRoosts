package net.satisfy.griffins_and_roosts.core.event;

import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.PlayerEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.registry.level.biome.BiomeModifications;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.satisfy.griffins_and_roosts.core.registry.FeatureRegistry;
import net.minecraft.world.level.levelgen.GenerationStep;

public class CommonEvents {
    public static final TagKey<Biome> SPAWNS_GRIFFIN = TagKey.create(Registries.BIOME, GriffinRoosts.identifier("spawns_griffin"));

    private static final String MID_FLIGHT = "griffins_and_roosts.mid_flight";
    private static final int MID_FLIGHT_SLOW_FALL = 400;

    public static void init() {
        BiomeModifications.addProperties(context -> context.hasTag(SPAWNS_GRIFFIN), (context, properties) ->
                properties.getSpawnProperties().addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityTypeRegistry.GRIFFIN.get(), 3, 1, 2)));
        BiomeModifications.addProperties(context -> context.hasTag(SPAWNS_GRIFFIN), (context, properties) ->
                properties.getGenerationProperties().addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, FeatureRegistry.GRIFFIN_NEST_PLACED));
        EntityEvent.LIVING_HURT.register((entity, source, amount) ->
                entity.getVehicle() instanceof Griffin griffin && griffin.isRolling() && source.is(DamageTypeTags.IS_PROJECTILE) ? EventResult.interruptFalse() : EventResult.pass());
        PlayerEvent.PLAYER_QUIT.register(player -> {
            if (player.getVehicle() instanceof Griffin griffin) {
                if (griffin.getState() == Griffin.FREE && griffin.isFlying()) {
                    player.addTag(MID_FLIGHT);
                }
                griffin.riderLeaving(player);
            }
        });
        PlayerEvent.PLAYER_JOIN.register(player -> {
            Griffin.rejoinRoute(player);
            if (player.getTags().contains(MID_FLIGHT)) {
                player.removeTag(MID_FLIGHT);
                if (!player.onGround()) {
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, MID_FLIGHT_SLOW_FALL));
                }
            }
        });
        TickEvent.PLAYER_POST.register(player -> {
            if (player instanceof ServerPlayer serverPlayer && serverPlayer.getRootVehicle() instanceof Griffin) {
                serverPlayer.connection.aboveGroundVehicleTickCount = 0;
            }
        });
    }
}
