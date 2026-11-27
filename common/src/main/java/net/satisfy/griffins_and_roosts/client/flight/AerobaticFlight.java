package net.satisfy.griffins_and_roosts.client.flight;

import java.util.List;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import com.mojang.blaze3d.platform.InputConstants;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.network.GriffinOrientationPayload;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.lwjgl.glfw.GLFW;

public final class AerobaticFlight {
    private static final float YAW_RATE = 60.0F;
    private static final float BANK_RATE = 40.0F;
    private static final float TURN_RESPONSE = 6.0F;
    private static final float LEVEL_RESPONSE = 2.5F;
    private static final float EXIT_RESPONSE = 8.0F;
    private static final int SEND_INTERVAL = 2;
    private static final KeyMapping TOGGLE = new KeyMapping("key.griffins_and_roosts.toggle_aerobatics", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, "key.categories.griffins_and_roosts");
    private static boolean enabled = true;
    private static float roll;
    private static float turn;
    private static final float ROLL_SECONDS = 0.65F;
    private static final float LOOP_SECONDS = 0.95F;
    private static final float TURN_SECONDS = 1.4F;
    private static int maneuver;
    private static int maneuverSide;
    private static float maneuverTime;
    private static long lastFrame;
    private static boolean sentActive;
    private static final Quaternionf SENT = new Quaternionf();
    @Nullable
    private static Griffin mount;

    private AerobaticFlight() {
    }

    public static void init() {
        KeyMappingRegistry.register(TOGGLE);
    }

    @Nullable
    private static Griffin activeGriffin(@Nullable LocalPlayer player) {
        if (!enabled || player == null || !PlatformHelper.enableAerobatics()) {
            return null;
        }
        return player.getVehicle() instanceof Griffin griffin && griffin.canManeuver() && griffin.getControllingPassenger() == player ? griffin : null;
    }

    public static boolean isActive(LocalPlayer player) {
        return activeGriffin(player) != null;
    }

    public static void begin(Griffin griffin, int id, int side) {
        if (id != Griffin.ROLL && id != Griffin.TURN) {
            return;
        }
        maneuver = id;
        maneuverSide = side;
        maneuverTime = 0.0F;
        if (id == Griffin.ROLL) {
            griffin.pushSideways(side);
        }
    }

    private static float ease(float progress) {
        float value = Mth.clamp(progress, 0.0F, 1.0F);
        return value * value * (3.0F - 2.0F * value);
    }

    private static void maneuverFrame(LocalPlayer player, float delta) {
        float before = maneuverTime;
        maneuverTime += delta;
        if (maneuver == Griffin.ROLL) {
            rotate(player, 0.0F, 360.0F * maneuverSide * (ease(maneuverTime / ROLL_SECONDS) - ease(before / ROLL_SECONDS)), 0.0F);
            if (maneuverTime >= ROLL_SECONDS) {
                maneuver = Griffin.NO_MANEUVER;
            }
            return;
        }
        rotate(player, -180.0F * (ease(maneuverTime / LOOP_SECONDS) - ease(before / LOOP_SECONDS)), 0.0F, 0.0F);
        if (maneuverTime >= LOOP_SECONDS) {
            float left = Math.max(delta, TURN_SECONDS - before);
            roll -= roll * Mth.clamp(delta * 2.0F / left, 0.0F, 1.0F);
        }
        if (maneuverTime >= TURN_SECONDS) {
            maneuver = Griffin.NO_MANEUVER;
        }
    }

    public static boolean handleMouse(LocalPlayer player, double yaw, double pitch) {
        Griffin griffin = activeGriffin(player);
        if (griffin == null) {
            return false;
        }
        float response = 0.15F * griffin.handling();
        if (maneuver == Griffin.TURN) {
            return true;
        }
        rotate(player, (float) pitch * response, (float) yaw * response, 0.0F);
        return true;
    }

    public static void frame() {
        long now = System.nanoTime();
        float delta = Mth.clamp((now - lastFrame) / 1.0E9F, 0.0F, 0.1F);
        lastFrame = now;
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        Griffin griffin = activeGriffin(player);
        if (mount != null && mount != griffin) {
            mount.setPilotOrientation(null);
        }
        mount = griffin;
        if (minecraft.isPaused()) {
            return;
        }
        if (griffin == null) {
            turn = 0.0F;
            maneuver = Griffin.NO_MANEUVER;
            roll = player == null ? 0.0F : settle(roll, EXIT_RESPONSE, delta);
            return;
        }
        if (maneuver != Griffin.NO_MANEUVER) {
            turn = 0.0F;
            maneuverFrame(player, delta);
            griffin.setPilotOrientation(Griffin.orientation(player.getYRot(), player.getXRot(), roll));
            return;
        }
        float wanted = -Math.signum(player.xxa) * YAW_RATE * griffin.handling();
        turn = Mth.lerp(1.0F - (float) Math.exp(-TURN_RESPONSE * delta), turn, wanted);
        if (Math.abs(turn) > 0.05F) {
            rotate(player, 0.0F, 0.0F, turn * delta);
        }
        if (player.zza > 0.0F) {
            float bank = Mth.sin(roll * Mth.DEG_TO_RAD) * Mth.cos(player.getXRot() * Mth.DEG_TO_RAD);
            apply(player, player.getYRot() + bank * BANK_RATE * griffin.handling() * delta, player.getXRot());
        } else {
            roll = settle(roll, LEVEL_RESPONSE, delta);
        }
        griffin.setPilotOrientation(Griffin.orientation(player.getYRot(), player.getXRot(), roll));
    }

    private static float settle(float value, float response, float delta) {
        float settled = value * (float) Math.exp(-response * delta);
        return Math.abs(settled) < 0.01F ? 0.0F : settled;
    }

    private static void rotate(LocalPlayer player, float pitchDown, float rollRight, float yawRight) {
        Vec3 forward = player.calculateViewVector(player.getXRot(), player.getYRot());
        Vec3 levelUp = player.calculateViewVector(player.getXRot() - 90.0F, player.getYRot());
        Vec3 levelRight = forward.cross(levelUp);
        double angle = Math.toRadians(roll);
        Vec3 up = levelUp.scale(Math.cos(angle)).add(levelRight.scale(Math.sin(angle)));
        Vec3 right = forward.cross(up);

        angle = Math.toRadians(rollRight);
        up = up.scale(Math.cos(angle)).add(right.scale(Math.sin(angle)));
        right = forward.cross(up);
        angle = Math.toRadians(-pitchDown);
        Vec3 pitched = forward.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
        up = up.scale(Math.cos(angle)).subtract(forward.scale(Math.sin(angle)));
        angle = Math.toRadians(yawRight);
        forward = pitched.scale(Math.cos(angle)).add(right.scale(Math.sin(angle))).normalize();

        float yaw = player.getYRot();
        if (forward.horizontalDistanceSqr() > 1.0E-8) {
            yaw = (float) Math.toDegrees(Math.atan2(-forward.x, forward.z));
        }
        float pitch = (float) -Math.toDegrees(Math.asin(Mth.clamp(forward.y, -1.0, 1.0)));
        levelUp = player.calculateViewVector(pitch - 90.0F, yaw);
        levelRight = player.calculateViewVector(pitch, yaw).cross(levelUp);
        roll = (float) Math.toDegrees(Math.atan2(up.dot(levelRight), up.dot(levelUp)));
        apply(player, yaw, pitch);
    }

    private static void apply(LocalPlayer player, float yaw, float pitch) {
        float change = Mth.wrapDegrees(yaw - player.getYRot());
        float next = player.getYRot() + change;
        player.setYRot(next);
        player.yRotO = next;
        player.setXRot(pitch);
        player.xRotO = pitch;
        if (Math.abs(change) > 90.0F) {
            player.yBob += change;
            player.yBobO += change;
            player.yHeadRot = next;
            player.yHeadRotO = next;
            player.yBodyRot = next;
            player.yBodyRotO = next;
            if (player.getVehicle() instanceof Griffin griffin) {
                griffin.snapYaw(next);
            }
        }
    }

    public static float cameraRoll() {
        return roll;
    }

    public static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        while (TOGGLE.consumeClick()) {
            if (player == null || !PlatformHelper.enableAerobatics() || !(player.getVehicle() instanceof Griffin)) {
                continue;
            }
            enabled = !enabled;
            BlockInfoOverlay.showScreenNotice(Component.translatable("message.griffins_and_roosts.aerobatics." + (enabled ? "on" : "off")), List.of());
        }
        if (player == null || minecraft.getConnection() == null) {
            sentActive = false;
            roll = 0.0F;
            mount = null;
            return;
        }
        Griffin griffin = activeGriffin(player);
        if (griffin == null) {
            if (sentActive) {
                sentActive = false;
                NetworkManager.sendToServer(new GriffinOrientationPayload(new Quaternionf(0.0F, 0.0F, 0.0F, 0.0F)));
            }
            return;
        }
        if (player.tickCount % SEND_INTERVAL != 0) {
            return;
        }
        Quaternionf current = Griffin.orientation(player.getYRot(), player.getXRot(), roll);
        if (!sentActive || !current.equals(SENT)) {
            sentActive = true;
            SENT.set(current);
            NetworkManager.sendToServer(new GriffinOrientationPayload(current));
        }
    }
}
