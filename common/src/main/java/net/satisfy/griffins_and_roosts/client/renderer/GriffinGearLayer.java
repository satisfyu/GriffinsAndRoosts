package net.satisfy.griffins_and_roosts.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.satisfy.griffins_and_roosts.client.model.GriffinModel;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;

public class GriffinGearLayer extends RenderLayer<Griffin, GriffinModel> {
    private static final ItemStack CHEST = new ItemStack(Items.CHEST);
    private final ItemRenderer itemRenderer;

    public GriffinGearLayer(RenderLayerParent<Griffin, GriffinModel> parent, ItemRenderer itemRenderer) {
        super(parent);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffers, int light, Griffin griffin, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        renderFeed(poseStack, buffers, light, griffin, partialTick);
        if (griffin.isBaby()) {
            return;
        }
        renderUtility(poseStack, buffers, light, griffin, ageInTicks);
        ItemStack banner = griffin.getDecoration();
        boolean belly = griffin.getGadget() == Griffin.GADGET_DISPENSER;
        if (!griffin.hasChest() && !belly && banner.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        getParentModel().body().translateAndRotate(poseStack);
        if (griffin.hasChest()) {
            renderItem(poseStack, buffers, light, griffin, CHEST, 7.0F, 0.0F, 4.0F, 90.0F, 0.5F);
            renderItem(poseStack, buffers, light, griffin, CHEST, -7.0F, 0.0F, 4.0F, -90.0F, 0.5F);
        }
        if (belly) {
            renderItem(poseStack, buffers, light, griffin, griffin.gadgetIcon(), 0.0F, 8.0F, 1.0F, 0.0F, 1.0F);
        }
        if (!banner.isEmpty()) {
            renderItem(poseStack, buffers, light, griffin, banner, 0.0F, -12.0F, 9.0F, 0.0F, 0.75F);
        }
        poseStack.popPose();
    }

    private void renderUtility(PoseStack poseStack, MultiBufferSource buffers, int light, Griffin griffin, float ageInTicks) {
        int kind = griffin.utilityKind();
        if (kind != Griffin.UTILITY_LANTERN && kind != Griffin.UTILITY_BELL) {
            return;
        }
        float swing = Mth.sin(ageInTicks * 0.12F) * 8.0F + Mth.sin(ageInTicks * 0.31F) * 3.0F;
        poseStack.pushPose();
        getParentModel().body().translateAndRotate(poseStack);
        poseStack.translate(0.0F, 1.0F / 16.0F, -19.5F / 16.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(swing));
        if (kind == Griffin.UTILITY_LANTERN) {
            Block lantern = griffin.getUtility().is(Items.SOUL_LANTERN) ? Blocks.SOUL_LANTERN : Blocks.LANTERN;
            poseStack.scale(-0.5F, -0.5F, 0.5F);
            poseStack.translate(-0.5F, -1.0F, -0.5F);
            HangingCauldronRenderer.renderBlock(griffin, lantern.defaultBlockState().setValue(LanternBlock.HANGING, true), poseStack, buffers, LightTexture.FULL_BRIGHT);
        } else {
            poseStack.translate(0.0F, 4.0F / 16.0F, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
            poseStack.scale(0.5F, 0.5F, 0.5F);
            itemRenderer.renderStatic(griffin.getUtility(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, griffin.level(), griffin.getId());
        }
        poseStack.popPose();
    }

    private void renderFeed(PoseStack poseStack, MultiBufferSource buffers, int light, Griffin griffin, float partialTick) {
        float progress = griffin.feeding(partialTick);
        ItemStack food = griffin.feedItem();
        if (progress <= 0.0F || progress >= 0.6F || food.isEmpty()) {
            return;
        }
        float arc = GriffinModel.feedItemArc(progress);
        float spin = progress > 0.33F ? (progress - 0.33F) / 0.27F * 540.0F : 0.0F;
        poseStack.pushPose();
        getParentModel().feedTransform(poseStack);
        poseStack.translate(0.0F, (4.5F - arc * 5.0F) / 16.0F, (-14.0F - arc * 20.0F) / 16.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(spin));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        itemRenderer.renderStatic(food, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, griffin.level(), griffin.getId());
        poseStack.popPose();
    }

    private void renderItem(PoseStack poseStack, MultiBufferSource buffers, int light, Griffin griffin, ItemStack stack, float x, float y, float z, float yaw, float scale) {
        poseStack.pushPose();
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.scale(scale, scale, scale);
        itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, poseStack, buffers, griffin.level(), griffin.getId());
        poseStack.popPose();
    }
}
