package net.satisfy.griffins_and_roosts.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.griffins_and_roosts.client.flight.AerobaticFlight;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow @Final private Quaternionf rotation;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;
    @Shadow private Vec3 position;

    @Shadow
    protected abstract void setPosition(Vec3 position);

    @Inject(method = "setup", at = @At("HEAD"))
    private void griffins_and_roosts$updateFlight(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
        AerobaticFlight.frame();
    }

    @Inject(method = "setup", at = @At("RETURN"))
    private void griffins_and_roosts$roll(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partialTick, CallbackInfo ci) {
        if (!(entity instanceof LocalPlayer)) {
            return;
        }
        float roll = AerobaticFlight.cameraRoll();
        if (roll != 0.0F) {
            rotation.rotateZ((mirrored ? roll : -roll) * Mth.DEG_TO_RAD);
            up.set(0.0F, 1.0F, 0.0F).rotate(rotation);
            left.set(-1.0F, 0.0F, 0.0F).rotate(rotation);
        }
        if (detached || !(entity.getVehicle() instanceof Griffin griffin) || griffin.getFirstPassenger() != entity || griffin.tiltStrength(partialTick) <= 0.0F) {
            return;
        }
        Vec3 pivot = griffin.getPosition(partialTick).add(0.0, griffin.tiltPivot(), 0.0);
        Vector3f offset = griffin.tilt(partialTick).transform(position.subtract(pivot).toVector3f());
        Vec3 target = pivot.add(offset.x, offset.y, offset.z);
        HitResult hit = entity.level().clip(new ClipContext(pivot, target, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
        if (hit.getType() == HitResult.Type.BLOCK) {
            target = pivot.lerp(hit.getLocation(), 0.8);
        }
        setPosition(target);
    }
}
