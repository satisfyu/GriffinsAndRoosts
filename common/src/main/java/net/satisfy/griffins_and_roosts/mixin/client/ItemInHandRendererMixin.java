package net.satisfy.griffins_and_roosts.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.satisfy.griffins_and_roosts.core.item.FlareGunItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {
    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"))
    private void griffins_and_roosts$flareGunRaise(AbstractClientPlayer player, float partialTick, float pitch, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        if (!(stack.getItem() instanceof FlareGunItem) || !player.isUsingItem() || player.getUsedItemHand() != hand) {
            return;
        }
        float ticks = player.getTicksUsingItem() + partialTick;
        float raise = Mth.clamp(ticks / FlareGunItem.RAISE_TICKS, 0.0F, 1.0F);
        float strength = 1.0F - (1.0F - raise) * (1.0F - raise) * (1.0F - raise);
        float recoil = ticks >= FlareGunItem.RAISE_TICKS ? Mth.clamp(1.0F - (ticks - FlareGunItem.RAISE_TICKS) / 4.0F, 0.0F, 1.0F) : 0.0F;
        boolean right = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
        float side = right ? 1.0F : -1.0F;
        poseStack.translate(-0.12F * side * strength, 0.3F * strength - 0.06F * recoil, 0.1F * recoil);
        poseStack.mulPose(Axis.XP.rotationDegrees(15.0F * strength - 15.0F * recoil));
        poseStack.mulPose(Axis.ZP.rotationDegrees(-8.0F * side * strength));
    }
}
