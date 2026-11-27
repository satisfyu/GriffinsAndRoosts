package net.satisfy.griffins_and_roosts.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class HangingCauldronRenderer {
    private static final float CAULDRON_SIZE = 0.6F;
    private static final float CHAIN_SIZE = 0.5F;

    private HangingCauldronRenderer() {
    }

    public static void render(Griffin griffin, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        Vec3 bob = griffin.cauldronPosition(partialTick);
        if (bob == null) {
            return;
        }
        Vec3 anchor = griffin.cauldronAnchor(partialTick);
        Vec3 origin = anchor.subtract(griffin.getPosition(partialTick));
        Vector3f hang = bob.subtract(anchor).toVector3f();
        float length = hang.length();
        if (length < 1.0E-3F) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(origin.x, origin.y, origin.z);
        Vector3f offset = new Vector3f(hang);
        Quaternionf along = new Quaternionf().rotationTo(new Vector3f(0.0F, -1.0F, 0.0F), hang.div(length));
        poseStack.pushPose();
        poseStack.mulPose(along);
        for (float done = 0.0F; done < length; done += CHAIN_SIZE) {
            float part = Math.min(CHAIN_SIZE, length - done);
            poseStack.pushPose();
            poseStack.translate(-CHAIN_SIZE / 2.0F, -done - part, -CHAIN_SIZE / 2.0F);
            poseStack.scale(CHAIN_SIZE, part, CHAIN_SIZE);
            renderBlock(griffin, Blocks.CHAIN.defaultBlockState(), poseStack, buffers, light);
            poseStack.popPose();
        }
        poseStack.popPose();
        poseStack.translate(offset.x, offset.y, offset.z);
        poseStack.mulPose(along.slerp(new Quaternionf(), griffin.cauldronUpright(partialTick)));
        poseStack.mulPose(new Quaternionf().rotationXYZ(griffin.cauldronWobble(partialTick), 0.0F, -griffin.cauldronWobble(partialTick)));
        poseStack.translate(-CAULDRON_SIZE / 2.0F, -CAULDRON_SIZE, -CAULDRON_SIZE / 2.0F);
        poseStack.scale(CAULDRON_SIZE, CAULDRON_SIZE, CAULDRON_SIZE);
        renderBlock(griffin, hangingState(griffin), poseStack, buffers, light);
        poseStack.popPose();
    }

    private static BlockState hangingState(Griffin griffin) {
        int level = griffin.waterLevel();
        return level > 0 ? Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, level) : Blocks.CAULDRON.defaultBlockState();
    }

    static void renderBlock(Griffin griffin, BlockState state, PoseStack poseStack, MultiBufferSource buffers, int light) {
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        int color = BiomeColors.getAverageWaterColor(griffin.level(), griffin.blockPosition());
        dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)), state, dispatcher.getBlockModel(state),
                (color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F, light, OverlayTexture.NO_OVERLAY);
    }
}
