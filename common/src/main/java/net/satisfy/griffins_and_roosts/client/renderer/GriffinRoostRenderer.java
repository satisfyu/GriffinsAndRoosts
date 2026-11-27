package net.satisfy.griffins_and_roosts.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.satisfy.griffins_and_roosts.client.model.GriffinModel;
import net.satisfy.griffins_and_roosts.core.block.GriffinRoostBlock;
import net.satisfy.griffins_and_roosts.core.block.GriffinRoostBlockEntity;

public class GriffinRoostRenderer implements BlockEntityRenderer<GriffinRoostBlockEntity> {
    private static final float PERCH_HEIGHT = 21.0F / 16.0F;
    private static final float SIT_DROP = 6.0F / 16.0F;

    private final GriffinModel model;

    public GriffinRoostRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new GriffinModel(context.bakeLayer(GriffinModel.LAYER));
    }

    @Override
    public void render(GriffinRoostBlockEntity roost, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!roost.isOccupied() || roost.getLevel() == null) {
            return;
        }
        Direction facing = roost.getBlockState().getValue(GriffinRoostBlock.FACING);
        float modelRotation = (facing.toYRot() + 180.0F) % 360.0F;
        float age = roost.getLevel().getGameTime() + partialTick + (roost.getBlockPos().asLong() % 1000);
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-modelRotation));
        pose.translate(0.5F, PERCH_HEIGHT, 0.0F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F + SIT_DROP, 0.0F);
        model.setupPerched(age);
        model.renderToBuffer(pose, buffers.getBuffer(model.renderType(GriffinRenderer.texture(roost.getVariant()))), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(GriffinRoostBlockEntity roost) {
        return true;
    }
}
