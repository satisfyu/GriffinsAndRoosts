package net.satisfy.griffins_and_roosts.client.effect;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.item.FlightGogglesItem;

public final class GogglesHud {
    private static final int MARKER_Y = 18;
    private static final ResourceLocation HOME = GriffinRoosts.identifier("goggles/home");
    private static final ResourceLocation HOME_LEFT = GriffinRoosts.identifier("goggles/home_left");
    private static final ResourceLocation HOME_RIGHT = GriffinRoosts.identifier("goggles/home_right");

    private GogglesHud() {
    }

    public static boolean clearSight() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() instanceof Griffin && FlightGogglesItem.isWearing(player);
    }

    public static void render(GuiGraphics graphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || !(player.getVehicle() instanceof Griffin griffin) || griffin.getState() != Griffin.FREE || !FlightGogglesItem.isWearing(player)) {
            return;
        }
        BlockPos home = griffin.syncedHome().orElse(null);
        if (home == null) {
            return;
        }
        double dx = home.getX() + 0.5 - player.getX();
        double dz = home.getZ() + 0.5 - player.getZ();
        int distance = Mth.floor(Math.sqrt(dx * dx + dz * dz));
        float bearing = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
        float diff = Mth.wrapDegrees(bearing - player.getViewYRot(partialTick));
        float halfFov = minecraft.options.fov().get() / 2.0F;
        int width = graphics.guiWidth();
        float offset = Mth.clamp(diff / halfFov, -1.0F, 1.0F);
        int x = Mth.floor(width / 2.0F + offset * (width / 2.0F - 30.0F));
        Font font = minecraft.font;
        boolean ahead = Math.abs(diff) <= halfFov;
        ResourceLocation sprite = ahead ? HOME : diff < 0 ? HOME_LEFT : HOME_RIGHT;
        int size = ahead ? 13 : 16;
        Component label = Component.translatable("hud.griffins_and_roosts.goggles.home", distance).withStyle(ChatFormatting.GRAY);
        graphics.drawCenteredString(font, label, x, MARKER_Y, 0xFFFFFF);
        graphics.blitSprite(sprite, x - size / 2, MARKER_Y + 10, size, size);
    }
}
