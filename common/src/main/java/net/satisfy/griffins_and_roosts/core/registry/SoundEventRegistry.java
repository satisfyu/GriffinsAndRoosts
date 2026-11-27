package net.satisfy.griffins_and_roosts.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.satisfy.griffins_and_roosts.GriffinRoosts;

public class SoundEventRegistry {
    private static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> GRIFFIN_WING_FLAP = create("griffin.wing_flap");
    public static final RegistrySupplier<SoundEvent> GRIFFIN_SHAKE = create("griffin.shake");
    public static final RegistrySupplier<SoundEvent> GRIFFIN_WARN = create("griffin.warn");

    private static RegistrySupplier<SoundEvent> create(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(GriffinRoosts.identifier(name)));
    }

    public static void init() {
        SOUNDS.register();
    }
}
