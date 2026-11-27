package net.satisfy.griffins_and_roosts.client.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.joml.Quaternionf;

public final class GriffinSpeedEffects {
    private static final float MAX_FOV_BOOST = 0.18F;
    private static final int STREAKS = 28;
    private static final RandomSource RANDOM = RandomSource.create();
    private static final float[] ANGLE = new float[STREAKS];
    private static final float[] DISTANCE = new float[STREAKS];
    private static final float[] LENGTH = new float[STREAKS];
    private static final int[] WIDTH = new int[STREAKS];
    private static float intensity;
    private static float intensityO;
    private static WindSound sound;

    private GriffinSpeedEffects() {
    }

    public static void tick(Minecraft minecraft) {
        intensityO = intensity;
        LocalPlayer player = minecraft.player;
        float target = 0.0F;
        if (player != null && PlatformHelper.enableSpeedEffects() && player.getVehicle() instanceof Griffin griffin && griffin.getControllingPassenger() == player) {
            target = griffin.speedEffect();
        }
        intensity += (target - intensity) * 0.15F;
        if (intensity < 0.01F) {
            intensity = 0.0F;
        }
        if (player == null || intensity <= 0.0F || minecraft.isPaused()) {
            return;
        }
        for (int i = 0; i < STREAKS; i++) {
            DISTANCE[i] += 0.04F + intensity * 0.08F;
            if (DISTANCE[i] > 1.1F || LENGTH[i] == 0.0F) {
                ANGLE[i] = RANDOM.nextFloat() * Mth.TWO_PI;
                DISTANCE[i] = 0.45F + RANDOM.nextFloat() * 0.35F;
                LENGTH[i] = 0.1F + RANDOM.nextFloat() * 0.2F;
                WIDTH[i] = RANDOM.nextFloat() < 0.3F ? 2 : 1;
            }
        }
        if (sound == null || sound.isStopped()) {
            sound = new WindSound();
            minecraft.getSoundManager().play(sound);
        }
    }

    public static double modifyFov(double fov, float partialTick) {
        float value = Mth.lerp(partialTick, intensityO, intensity);
        return value > 0.0F ? fov * (1.0F + MAX_FOV_BOOST * value * value) : fov;
    }

    public static void renderHud(GuiGraphics graphics, float partialTick) {
        float value = Mth.lerp(partialTick, intensityO, intensity);
        if (value < 0.2F) {
            return;
        }
        float strength = (value - 0.2F) / 0.8F * (GogglesHud.clearSight() ? 0.35F : 1.0F);
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        float cx = width / 2.0F;
        float cy = height / 2.0F;
        float radius = Mth.sqrt(cx * cx + cy * cy);
        for (int i = 0; i < STREAKS; i++) {
            if (LENGTH[i] == 0.0F) {
                continue;
            }
            float fade = Mth.clamp((DISTANCE[i] - 0.45F) * 4.0F, 0.0F, 1.0F) * Mth.clamp((1.1F - DISTANCE[i]) * 4.0F, 0.0F, 1.0F);
            int alpha = (int) (strength * fade * (WIDTH[i] == 2 ? 70.0F : 120.0F));
            if (alpha <= 2) {
                continue;
            }
            int color = alpha << 24 | 0xE8F4FF;
            int clear = 0x00E8F4FF;
            graphics.pose().pushPose();
            graphics.pose().translate(cx, cy, 0.0F);
            graphics.pose().mulPose(new Quaternionf().rotateZ(ANGLE[i]));
            int start = (int) (DISTANCE[i] * radius);
            int length = Math.max(4, (int) (LENGTH[i] * radius * (0.6F + strength)));
            int mid = start + length / 3;
            int half = WIDTH[i] / 2;
            graphics.fillGradient(-half, start, WIDTH[i] - half, mid, clear, color);
            graphics.fillGradient(-half, mid, WIDTH[i] - half, start + length, color, clear);
            graphics.pose().popPose();
        }
    }

    private static final class WindSound extends AbstractTickableSoundInstance {
        private WindSound() {
            super(SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
            looping = true;
            delay = 0;
            volume = 0.0F;
            relative = true;
        }

        @Override
        public void tick() {
            if (intensity <= 0.0F) {
                stop();
                return;
            }
            volume = Mth.clamp(intensity * 0.8F, 0.0F, 0.8F);
            pitch = 0.8F + intensity * 0.4F;
        }
    }
}
