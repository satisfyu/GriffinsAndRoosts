package net.satisfy.griffins_and_roosts.mixin.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.item.FlareGunItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart hat;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void griffins_and_roosts$flareGunAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
        if (entity.getVehicle() instanceof Griffin griffin && griffin.getFirstPassenger() == entity) {
            float tilt = griffin.tiltStrength(Mth.frac(ageInTicks));
            if (tilt > 0.0F) {
                head.xRot *= 1.0F - tilt;
                hat.copyFrom(head);
            }
        }
        if (!entity.isUsingItem() || !(entity.getUseItem().getItem() instanceof FlareGunItem)) {
            return;
        }
        float ticks = entity.getTicksUsingItem() + Mth.frac(ageInTicks);
        float raise = Mth.clamp(ticks / FlareGunItem.RAISE_TICKS, 0.0F, 1.0F);
        float strength = 1.0F - (1.0F - raise) * (1.0F - raise) * (1.0F - raise);
        float recoil = ticks >= FlareGunItem.RAISE_TICKS ? Mth.clamp(1.0F - (ticks - FlareGunItem.RAISE_TICKS) / 4.0F, 0.0F, 1.0F) * 0.3F : 0.0F;
        boolean right = (entity.getUsedItemHand() == InteractionHand.MAIN_HAND) == (entity.getMainArm() == HumanoidArm.RIGHT);
        ModelPart arm = right ? rightArm : leftArm;
        ModelPart braceLeg = right ? leftLeg : rightLeg;
        float side = right ? 1.0F : -1.0F;
        arm.xRot = Mth.lerp(strength, arm.xRot, -2.1F + recoil);
        arm.yRot = Mth.lerp(strength, arm.yRot, -0.15F * side);
        arm.zRot = Mth.lerp(strength, arm.zRot, 0.2F * side);
        head.xRot = Mth.lerp(strength, head.xRot, -0.55F);
        hat.copyFrom(head);
        braceLeg.xRot = Mth.lerp(strength, braceLeg.xRot, 0.55F);
        braceLeg.zRot = Mth.lerp(strength, braceLeg.zRot, -0.08F * side);
    }
}
