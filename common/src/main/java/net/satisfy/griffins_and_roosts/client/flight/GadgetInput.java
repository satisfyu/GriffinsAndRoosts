package net.satisfy.griffins_and_roosts.client.flight;

import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.network.GriffinGadgetPayload;
import org.lwjgl.glfw.GLFW;

public class GadgetInput {
    public static final String KEY = "key.griffins_and_roosts.use_gadget";
    private static final KeyMapping USE = new KeyMapping(KEY, InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, "key.categories.griffins_and_roosts");
    private static int cooldown;

    private GadgetInput() {
    }

    public static void init() {
        KeyMappingRegistry.register(USE);
    }

    public static void tick(Minecraft minecraft) {
        if (cooldown > 0) {
            cooldown--;
        }
        boolean pressed = USE.isDown();
        while (USE.consumeClick()) {
            pressed = true;
        }
        LocalPlayer player = minecraft.player;
        if (!pressed || cooldown > 0 || player == null || !(player.getVehicle() instanceof Griffin griffin) || griffin.getControllingPassenger() != player || !griffin.canUseGadget()) {
            return;
        }
        cooldown = Griffin.GADGET_COOLDOWN;
        NetworkManager.sendToServer(new GriffinGadgetPayload());
        FlightTutorials.usedGadget(griffin);
    }
}
