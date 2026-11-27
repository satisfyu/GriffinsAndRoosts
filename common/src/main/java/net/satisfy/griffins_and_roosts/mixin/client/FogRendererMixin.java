package net.satisfy.griffins_and_roosts.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.satisfy.griffins_and_roosts.client.effect.GogglesHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void griffins_and_roosts$clearSight(Camera camera, FogRenderer.FogMode fogMode, float farPlaneDistance, boolean shouldCreateFog, float partialTick, CallbackInfo ci) {
        if (fogMode == FogRenderer.FogMode.FOG_TERRAIN && camera.getFluidInCamera() == FogType.NONE && GogglesHud.clearSight()) {
            float start = RenderSystem.getShaderFogStart();
            float end = RenderSystem.getShaderFogEnd();
            RenderSystem.setShaderFogStart(start + (end - start) * 0.5F);
        }
    }
}
