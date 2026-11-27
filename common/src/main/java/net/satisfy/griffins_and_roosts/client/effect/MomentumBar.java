package net.satisfy.griffins_and_roosts.client.effect;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;

public final class MomentumBar {
    private static final ResourceLocation BACKGROUND = ResourceLocation.withDefaultNamespace("hud/experience_bar_background");
    private static final ResourceLocation PROGRESS = GriffinRoosts.identifier("hud/momentum_progress");
    private static final ResourceLocation FULL = GriffinRoosts.identifier("hud/momentum_full");
    private static final float LOCKED_SHADE = 0.45F;
    private static final int WIDTH = 182;
    private static final int HEIGHT = 5;
    private static final int BOTTOM = 29;
    private static final float VISIBLE_FROM = 0.01F;
    private static final float FADE = 0.15F;
    private static float value;
    private static float valueO;
    private static float alpha;
    private static float alphaO;
    private static final int DENY_TICKS = 10;
    private static int denyTicks;
    private static float limit = 1.0F;

    private MomentumBar() {
    }

    public static void tick(Minecraft minecraft) {
        valueO = value;
        alphaO = alpha;
        if (denyTicks > 0) {
            denyTicks--;
        }
        LocalPlayer player = minecraft.player;
        if (player == null || !PlatformHelper.showMomentumBar() || !(player.getVehicle() instanceof Griffin griffin) || griffin.getControllingPassenger() != player) {
            value = 0.0F;
            alpha = 0.0F;
            return;
        }
        float momentum = griffin.isFlying() ? griffin.speedEffect() : 0.0F;
        limit = griffin.momentumLimit();
        value += (momentum - value) * 0.4F;
        alpha = Mth.approach(alpha, momentum > VISIBLE_FROM || denyTicks > 0 ? 1.0F : 0.0F, FADE);
    }

    public static void deny() {
        denyTicks = DENY_TICKS;
    }

    public static boolean isVisible() {
        return alpha > 0.0F;
    }

    public static void render(GuiGraphics graphics, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        float shown = Mth.lerp(partialTick, alphaO, alpha);
        if (shown <= 0.0F || minecraft.options.hideGui) {
            return;
        }
        int x = (graphics.guiWidth() - WIDTH) / 2;
        if (denyTicks > 0) {
            x += denyTicks % 4 < 2 ? 1 : -1;
        }
        int y = graphics.guiHeight() - BOTTOM;
        float momentum = Mth.lerp(partialTick, valueO, value);
        int available = Mth.floor(limit * WIDTH);
        int filled = Math.min(available, Mth.ceil(momentum * WIDTH));
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, shown);
        graphics.blitSprite(BACKGROUND, WIDTH, HEIGHT, 0, 0, x, y, available, HEIGHT);
        if (available < WIDTH) {
            RenderSystem.setShaderColor(LOCKED_SHADE, LOCKED_SHADE, LOCKED_SHADE, shown);
            graphics.blitSprite(BACKGROUND, WIDTH, HEIGHT, available, 0, x + available, y, WIDTH - available, HEIGHT);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, shown);
        }
        if (filled > 0) {
            graphics.blitSprite(momentum >= limit * 0.97F ? FULL : PROGRESS, WIDTH, HEIGHT, 0, 0, x, y, filled, HEIGHT);
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();
    }
}
