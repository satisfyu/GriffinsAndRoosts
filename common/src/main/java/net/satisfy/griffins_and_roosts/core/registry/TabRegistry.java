package net.satisfy.griffins_and_roosts.core.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.satisfy.griffins_and_roosts.GriffinRoosts;

public class TabRegistry {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.CREATIVE_MODE_TAB);

    public static final RegistrySupplier<CreativeModeTab> GRIFFINROOSTS_TAB = TABS.register("griffins_and_roosts", () -> CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 0)
            .icon(() -> new ItemStack(ObjectRegistry.GRIFFIN_FEATHER.get()))
            .title(Component.translatable("creativetab.griffins_and_roosts.tab_main"))
            .displayItems((parameters, output) -> {
                output.accept(ObjectRegistry.GRIFFIN_ROOST_ITEM.get());
                output.accept(ObjectRegistry.GRIFFIN_FEATHER.get());
                output.accept(ObjectRegistry.GRIFFIN_FEED.get());
                output.accept(ObjectRegistry.GRIFFIN_EGG_ITEM.get());
                output.accept(ObjectRegistry.FLIGHT_GOGGLES.get());
                output.accept(ObjectRegistry.FLARE_GUN.get());
                output.accept(ObjectRegistry.GRIFFIN_RIDER_CAP.get());
                output.accept(ObjectRegistry.GRIFFIN_RIDER_JACKET.get());
                output.accept(ObjectRegistry.GRIFFIN_RIDER_TROUSERS.get());
                output.accept(ObjectRegistry.GRIFFIN_RIDER_BOOTS.get());
                output.accept(ObjectRegistry.DOUBLE_SADDLE.get());
                output.accept(ObjectRegistry.GRIFFIN_BRIDLE.get());
                output.accept(ObjectRegistry.GRIFFIN_SPAWN_EGG.get());
            })
            .build());

    public static void init() {
        TABS.register();
    }
}
