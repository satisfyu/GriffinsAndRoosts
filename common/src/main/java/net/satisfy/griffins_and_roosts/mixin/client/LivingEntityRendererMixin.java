package net.satisfy.griffins_and_roosts.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Unique
    private static final String RENDER = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V";

    @Inject(method = RENDER, at = @At("HEAD"))
    private void griffins_and_roosts$pushTilt(LivingEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        Griffin griffin = griffins_and_roosts$griffin(entity);
        if (griffin == null) {
            return;
        }
        poseStack.pushPose();
        if (griffin.tiltStrength(partialTick) > 0.0F) {
            Vec3 pivot = griffin.getPosition(partialTick).add(0.0, griffin.tiltPivot(), 0.0).subtract(entity.getPosition(partialTick));
            poseStack.translate(pivot.x, pivot.y, pivot.z);
            poseStack.mulPose(griffin.tilt(partialTick));
            poseStack.translate(-pivot.x, -pivot.y, -pivot.z);
        }
        if (entity != griffin) {
            float bodyYaw = Mth.rotLerp(partialTick, griffin.yBodyRotO, griffin.yBodyRot);
            Vec3 sway = new Vec3(0.0, griffin.riderLift(), griffin.riderForward()).yRot(-bodyYaw * Mth.DEG_TO_RAD);
            poseStack.translate(sway.x, sway.y, sway.z);
            poseStack.mulPose(Axis.YP.rotationDegrees(-bodyYaw));
            poseStack.mulPose(Axis.XP.rotation(griffin.riderPitch()));
            poseStack.mulPose(Axis.ZP.rotation(griffin.riderRoll()));
            poseStack.mulPose(Axis.YP.rotationDegrees(bodyYaw));
        }
    }

    @Inject(method = RENDER, at = @At("RETURN"))
    private void griffins_and_roosts$popTilt(LivingEntity entity, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci) {
        if (griffins_and_roosts$griffin(entity) != null) {
            poseStack.popPose();
        }
    }

    @Unique
    private static Griffin griffins_and_roosts$griffin(LivingEntity entity) {
        if (entity instanceof Griffin griffin) {
            return griffin;
        }
        return entity.getVehicle() instanceof Griffin griffin ? griffin : null;
    }
}
