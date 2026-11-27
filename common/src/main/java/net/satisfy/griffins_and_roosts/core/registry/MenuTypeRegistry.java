package net.satisfy.griffins_and_roosts.core.registry;

import dev.architectury.registry.menu.MenuRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.menu.GriffinInventoryMenu;

public final class MenuTypeRegistry {
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.MENU);

    public static final RegistrySupplier<MenuType<GriffinInventoryMenu>> GRIFFIN_INVENTORY = MENUS.register("griffin_inventory", () -> MenuRegistry.ofExtended(GriffinInventoryMenu::fromNetwork));

    private MenuTypeRegistry() {
    }

    public static void init() {
        MENUS.register();
    }
}
