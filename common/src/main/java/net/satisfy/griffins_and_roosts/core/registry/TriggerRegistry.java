package net.satisfy.griffins_and_roosts.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.advancement.GriffinTrigger;

public class TriggerRegistry {
    private static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.TRIGGER_TYPE);

    public static final RegistrySupplier<GriffinTrigger> GRIFFIN = TRIGGERS.register("griffin", GriffinTrigger::new);

    public static void trigger(Entity entity, String action) {
        if (entity instanceof ServerPlayer player) {
            GRIFFIN.get().trigger(player, action);
        }
    }

    public static void init() {
        TRIGGERS.register();
    }
}
