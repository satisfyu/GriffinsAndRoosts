package net.satisfy.griffins_and_roosts.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.satisfy.griffins_and_roosts.client.GriffinRoostsClient;
import net.satisfy.foundation.fabric.client.FoundationArmorRenderer;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.satisfy.griffins_and_roosts.client.gui.GriffinInventoryScreen;
import net.satisfy.griffins_and_roosts.core.menu.GriffinInventoryMenu;
import net.satisfy.griffins_and_roosts.core.registry.MenuTypeRegistry;

public class GriffinRoostsClientFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        GriffinRoostsClient.init();
        GriffinRoostsClient.setup();
        MenuScreens.<HorseInventoryMenu, GriffinInventoryScreen>register(MenuTypeRegistry.GRIFFIN_INVENTORY.get(), (menu, inventory, title) -> new GriffinInventoryScreen((GriffinInventoryMenu) menu, inventory, title));
        ArmorRenderer.register(FoundationArmorRenderer.INSTANCE, GriffinRoostsClient.riderArmor());
    }
}
