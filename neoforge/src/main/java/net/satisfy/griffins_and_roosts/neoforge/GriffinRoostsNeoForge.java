package net.satisfy.griffins_and_roosts.neoforge;

import dev.architectury.platform.hooks.EventBusesHooks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.neoforge.config.GriffinRoostsNeoForgeConfig;

@Mod(GriffinRoosts.MOD_ID)
public class GriffinRoostsNeoForge {
    public GriffinRoostsNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, GriffinRoostsNeoForgeConfig.COMMON);
        modEventBus.addListener((ModConfigEvent.Loading event) -> {
            if (event.getConfig().getSpec() == GriffinRoostsNeoForgeConfig.COMMON) GriffinRoostsNeoForgeConfig.sync();
        });
        modEventBus.addListener((ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() == GriffinRoostsNeoForgeConfig.COMMON) GriffinRoostsNeoForgeConfig.sync();
        });
        EventBusesHooks.whenAvailable(GriffinRoosts.MOD_ID, IEventBus::start);
        GriffinRoosts.init();
    }
}
