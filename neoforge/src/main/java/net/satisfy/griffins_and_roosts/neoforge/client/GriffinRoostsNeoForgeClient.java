package net.satisfy.griffins_and_roosts.neoforge.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.client.GriffinRoostsClient;
import net.satisfy.foundation.neoforge.client.FoundationArmorExtensions;
import net.satisfy.griffins_and_roosts.core.item.GriffinRiderArmorItem;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.satisfy.griffins_and_roosts.client.gui.GriffinInventoryScreen;
import net.satisfy.griffins_and_roosts.core.menu.GriffinInventoryMenu;
import net.satisfy.griffins_and_roosts.core.registry.MenuTypeRegistry;

@Mod(value = GriffinRoosts.MOD_ID, dist = Dist.CLIENT)
public class GriffinRoostsNeoForgeClient {
    public GriffinRoostsNeoForgeClient(IEventBus modEventBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        GriffinRoostsClient.init();
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(GriffinRoostsClient::setup));
        modEventBus.addListener(GriffinRoostsNeoForgeClient::registerExtensions);
        modEventBus.addListener((RegisterMenuScreensEvent event) -> event.<HorseInventoryMenu, GriffinInventoryScreen>register(MenuTypeRegistry.GRIFFIN_INVENTORY.get(), (menu, inventory, title) -> new GriffinInventoryScreen((GriffinInventoryMenu) menu, inventory, title)));
    }

    private static void registerExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(FoundationArmorExtensions.INSTANCE, ObjectRegistry.GRIFFIN_RIDER_CAP.get(), ObjectRegistry.GRIFFIN_RIDER_JACKET.get(), ObjectRegistry.GRIFFIN_RIDER_TROUSERS.get(), ObjectRegistry.GRIFFIN_RIDER_BOOTS.get());
    }
}
