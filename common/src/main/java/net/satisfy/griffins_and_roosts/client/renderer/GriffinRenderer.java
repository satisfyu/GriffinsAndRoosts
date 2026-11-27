package net.satisfy.griffins_and_roosts.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.client.model.GriffinModel;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;

public class GriffinRenderer extends MobRenderer<Griffin, GriffinModel> {
    private static final ResourceLocation[] TEXTURES = {
            GriffinRoosts.identifier("textures/entity/griffin.png"),
            GriffinRoosts.identifier("textures/entity/griffin_gray.png"),
            GriffinRoosts.identifier("textures/entity/griffin_white.png"),
            GriffinRoosts.identifier("textures/entity/griffin_dark.png")
    };

    public static ResourceLocation texture(int variant) {
        return TEXTURES[variant >= 0 && variant < TEXTURES.length ? variant : 0];
    }

    public GriffinRenderer(EntityRendererProvider.Context context) {
        super(context, new GriffinModel(context.bakeLayer(GriffinModel.LAYER)), 1.0F);
        addLayer(new GriffinGearLayer(this, context.getItemRenderer()));
    }

    @Override
    public void render(Griffin griffin, float yaw, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light) {
        super.render(griffin, yaw, partialTick, poseStack, buffers, light);
        if (!griffin.isInvisible()) {
            HangingCauldronRenderer.render(griffin, partialTick, poseStack, buffers, light);
        }
    }

    @Override
    public ResourceLocation getTextureLocation(Griffin griffin) {
        return texture(griffin.getVariant());
    }
}
