package net.satisfy.griffins_and_roosts.fabric;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.fabricmc.api.ModInitializer;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.fabric.config.GriffinRoostsFabricConfig;

public class GriffinRoostsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        AutoConfig.register(GriffinRoostsFabricConfig.class, GsonConfigSerializer::new);
        GriffinRoosts.init();
    }
}
