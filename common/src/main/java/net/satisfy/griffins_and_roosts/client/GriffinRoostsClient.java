package net.satisfy.griffins_and_roosts.client;

import java.util.List;
import net.satisfy.griffins_and_roosts.core.network.ScreenNoticePayload;
import net.satisfy.foundation.client.creative.CreativeTabTooltips;
import net.satisfy.foundation.rarity.FoundationRarity;
import net.satisfy.griffins_and_roosts.core.registry.TabRegistry;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import net.satisfy.griffins_and_roosts.client.effect.GadgetHud;
import net.satisfy.griffins_and_roosts.client.effect.GogglesHud;
import net.satisfy.griffins_and_roosts.client.flight.AerobaticFlight;
import net.satisfy.griffins_and_roosts.client.flight.FlightTutorials;
import net.satisfy.griffins_and_roosts.client.flight.GadgetInput;
import net.satisfy.griffins_and_roosts.client.flight.ManeuverInput;
import net.satisfy.griffins_and_roosts.client.effect.GriffinSpeedEffects;
import net.satisfy.griffins_and_roosts.client.effect.MomentumBar;
import dev.architectury.registry.client.level.entity.EntityModelLayerRegistry;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import net.satisfy.griffins_and_roosts.client.renderer.GriffinRoostRenderer;
import dev.architectury.registry.client.level.entity.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import net.satisfy.griffins_and_roosts.client.gui.RoostMapScreen;
import net.satisfy.griffins_and_roosts.client.gui.RoostRenameScreen;
import net.satisfy.griffins_and_roosts.client.model.GriffinModel;
import net.satisfy.griffins_and_roosts.client.model.GriffinRiderArmorModel;
import net.satisfy.griffins_and_roosts.client.overlay.GriffinInfoProvider;
import net.satisfy.foundation.client.armor.ArmorColors;
import net.satisfy.foundation.client.armor.ArmorModels;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;
import net.satisfy.griffins_and_roosts.client.overlay.RoostInfoProvider;
import net.satisfy.griffins_and_roosts.client.overlay.EggInfoProvider;
import net.satisfy.griffins_and_roosts.client.renderer.GriffinRenderer;
import net.satisfy.griffins_and_roosts.core.network.OpenRoostMapPayload;
import net.satisfy.griffins_and_roosts.core.network.RoostFlightsPayload;
import net.satisfy.griffins_and_roosts.core.network.OpenRoostRenamePayload;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;

public class GriffinRoostsClient {
    public static void init() {
        CreativeTabTooltips.register(TabRegistry.GRIFFINROOSTS_TAB.getKey(), FoundationRarity.solid("griffins_and_roosts:feather", 0xD8B26A));
        EntityModelLayerRegistry.register(GriffinModel.LAYER, GriffinModel::createBodyLayer);
        EntityModelLayerRegistry.register(GriffinRiderArmorModel.LAYER_HEAD, GriffinRiderArmorModel::createLayer);
        EntityModelLayerRegistry.register(GriffinRiderArmorModel.LAYER_CHEST, GriffinRiderArmorModel::createLayer);
        EntityModelLayerRegistry.register(GriffinRiderArmorModel.LAYER_LEGS, GriffinRiderArmorModel::createLayer);
        EntityModelLayerRegistry.register(GriffinRiderArmorModel.LAYER_FEET, GriffinRiderArmorModel::createLayer);
        EntityRendererRegistry.register(EntityTypeRegistry.GRIFFIN, GriffinRenderer::new);
        EntityRendererRegistry.register(EntityTypeRegistry.GRIFFIN_FLARE, NoopRenderer::new);
        NetworkManager.registerReceiver(NetworkManager.s2c(), OpenRoostMapPayload.TYPE, OpenRoostMapPayload.CODEC, (payload, context) -> context.queue(() ->
                Minecraft.getInstance().setScreen(new RoostMapScreen(payload.origin(), payload.flags(), payload.roosts(), payload.available(), payload.terrain(), payload.flightSpeed()))));
        NetworkManager.registerReceiver(NetworkManager.s2c(), RoostFlightsPayload.TYPE, RoostFlightsPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (Minecraft.getInstance().screen instanceof RoostMapScreen map) {
                map.updateFlights(payload.flights());
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.s2c(), OpenRoostRenamePayload.TYPE, OpenRoostRenamePayload.CODEC, (payload, context) -> context.queue(() ->
                Minecraft.getInstance().setScreen(new RoostRenameScreen(payload.pos(), payload.name()))));
        NetworkManager.registerReceiver(NetworkManager.s2c(), ScreenNoticePayload.TYPE, ScreenNoticePayload.CODEC, (payload, context) -> context.queue(() ->
                BlockInfoOverlay.showScreenNotice(payload.title(), List.of())));
        AerobaticFlight.init();
        GadgetInput.init();
        ClientTickEvent.CLIENT_POST.register(GadgetInput::tick);
        ClientTickEvent.CLIENT_POST.register(ManeuverInput::tick);
        ClientTickEvent.CLIENT_POST.register(AerobaticFlight::tick);
        ClientTickEvent.CLIENT_POST.register(GriffinSpeedEffects::tick);
        ClientTickEvent.CLIENT_POST.register(MomentumBar::tick);
        ClientGuiEvent.RENDER_HUD.register((graphics, deltaTracker) -> {
            float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
            GriffinSpeedEffects.renderHud(graphics, partialTick);
            GogglesHud.render(graphics, partialTick);
            MomentumBar.render(graphics, partialTick);
            GadgetHud.render(graphics);
        });
        BlockInfoOverlay.registerProvider(new RoostInfoProvider());
        BlockInfoOverlay.registerProvider(new EggInfoProvider());
        BlockInfoOverlay.registerEntityProvider(new GriffinInfoProvider());
    }

    public static Item[] riderArmor() {
        return new Item[]{ObjectRegistry.GRIFFIN_RIDER_CAP.get(), ObjectRegistry.GRIFFIN_RIDER_JACKET.get(), ObjectRegistry.GRIFFIN_RIDER_TROUSERS.get(), ObjectRegistry.GRIFFIN_RIDER_BOOTS.get()};
    }

    public static void setup() {
        FlightTutorials.init();
        ArmorColors.register(riderArmor());
        ArmorModels.register(GriffinRiderArmorModel.LAYER_HEAD, part -> new GriffinRiderArmorModel(part, EquipmentSlot.HEAD), ObjectRegistry.GRIFFIN_RIDER_CAP.get());
        ArmorModels.register(GriffinRiderArmorModel.LAYER_CHEST, part -> new GriffinRiderArmorModel(part, EquipmentSlot.CHEST), ObjectRegistry.GRIFFIN_RIDER_JACKET.get());
        ArmorModels.register(GriffinRiderArmorModel.LAYER_LEGS, part -> new GriffinRiderArmorModel(part, EquipmentSlot.LEGS), ObjectRegistry.GRIFFIN_RIDER_TROUSERS.get());
        ArmorModels.register(GriffinRiderArmorModel.LAYER_FEET, part -> new GriffinRiderArmorModel(part, EquipmentSlot.FEET), ObjectRegistry.GRIFFIN_RIDER_BOOTS.get());
        BlockEntityRendererRegistry.register(EntityTypeRegistry.GRIFFIN_ROOST.get(), GriffinRoostRenderer::new);
    }
}
