package net.satisfy.griffins_and_roosts.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;

public class GriffinModel extends HierarchicalModel<Griffin> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(GriffinRoosts.identifier("griffin"), "main");
    private static final float FOLD_X = 0.3758F;
    private static final float FOLD_Y = 0.3251F;
    private static final float FOLD_Z = 0.7802F;
    private static final float FOLD_DROP = 1.425F;
    private static final float TIP_FOLD = 0.9774F;

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart neck;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftWingTip;
    private final ModelPart rightWingTip;
    private final ModelPart leftFrontLeg;
    private final ModelPart rightFrontLeg;
    private final ModelPart leftHindLeg;
    private final ModelPart rightHindLeg;
    private final ModelPart tail;
    private final ModelPart saddle;
    private final ModelPart tailMid;
    private final ModelPart tailTip;
    private final float wingY;
    private final float bodyY;
    private final float frontLegY;
    private final float hindLegY;
    private final Map<Griffin, Motion> motions = new WeakHashMap<>();

    private static final class Motion {
        float flight;
        float walk;
        float tailPhase;
        float still;
        float sit;
        float lie;
        float turn;
        float airSpeed;
        float last = Float.NaN;
    }

    public GriffinModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.root = root;
        this.body = root.getChild("body");
        this.neck = body.getChild("neck");
        this.head = neck.getChild("head");
        this.jaw = head.getChild("jaw");
        this.leftWing = body.getChild("left_wing");
        this.rightWing = body.getChild("right_wing");
        this.leftWingTip = leftWing.getChild("left_wing2");
        this.rightWingTip = rightWing.getChild("right_wing2");
        this.tail = body.getChild("tail");
        this.saddle = body.getChild("saddle");
        this.leftFrontLeg = root.getChild("left_front_leg");
        this.rightFrontLeg = root.getChild("right_front_leg");
        this.leftHindLeg = root.getChild("left_hind_leg");
        this.rightHindLeg = root.getChild("right_hind_leg");
        this.tailMid = tail.getChild("tail2");
        this.tailTip = tailMid.getChild("tail3");
        this.wingY = leftWing.y;
        this.bodyY = body.y;
        this.frontLegY = leftFrontLeg.y;
        this.hindLegY = leftHindLeg.y;
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition parts = mesh.getRoot();
        PartDefinition body = parts.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 32).mirror(false).addBox(-7.0F, -8.0F, -19.0F, 13.0F, 16.0F, 15.0F), PartPose.offset(0.0F, -1.0F, 0.0F));
        body.addOrReplaceChild("cube_1", CubeListBuilder.create().texOffs(0, 0).mirror(false).addBox(-5.0F, -8.5F, -10.0F, 10.0F, 14.0F, 18.0F), PartPose.offsetAndRotation(0.0F, 2.5F, 6.0F, -0.0654F, 0.0F, 0.0F));
        PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create(), PartPose.offset(0.0F, -10.0F, -7.0F));
        neck.addOrReplaceChild("cube_2", CubeListBuilder.create().texOffs(34, 75).mirror(false).addBox(-3.0F, -36.5F, -19.0F, 7.0F, 15.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 12.5F, 18.0F, 0.6981F, 0.0F, 0.0F));
        neck.addOrReplaceChild("cube_3", CubeListBuilder.create().texOffs(66, 97).mirror(false).addBox(-3.0F, -35.0F, -23.0F, 6.0F, 18.0F, 7.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(0.0F, 15.0F, 17.0F, 0.5236F, 0.0F, 0.0F));
        PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, -13.0F));
        head.addOrReplaceChild("cube_4", CubeListBuilder.create().texOffs(34, 63).mirror(false).addBox(-2.0F, -63.0F, -33.0F, 4.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 60.0F, 24.0F, 0.1004F, 0.0F, 0.0F));
        head.addOrReplaceChild("cube_5", CubeListBuilder.create().texOffs(58, 122).mirror(false).addBox(-2.0F, -63.0F, -35.0F, 4.0F, 7.0F, 2.0F, new CubeDeformation(0.022F)), PartPose.offsetAndRotation(0.0F, 60.0F, 24.0F, 0.1004F, 0.0F, 0.0F));
        head.addOrReplaceChild("cube_6", CubeListBuilder.create().texOffs(112, 115).mirror(false).addBox(-0.5F, -2.0F, -4.5F, 0.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(4.5F, -3.0F, -0.5F, 0.6485F, -0.0183F, 0.1824F));
        head.addOrReplaceChild("cube_7", CubeListBuilder.create().texOffs(40, 120).mirror(false).addBox(0.5F, -2.0F, -4.5F, 0.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(-4.5F, -3.0F, -0.5F, 0.6485F, 0.0183F, -0.1824F));
        head.addOrReplaceChild("cube_8", CubeListBuilder.create().texOffs(90, 52).mirror(false).addBox(-6.0F, -6.5F, -7.5F, 8.0F, 9.0F, 10.0F, new CubeDeformation(0.04F)), PartPose.offsetAndRotation(2.0F, 2.5F, -1.5F, 0.1004F, 0.0F, 0.0F));
        head.addOrReplaceChild("cube_9", CubeListBuilder.create().texOffs(34, 99).mirror(false).addBox(-3.0F, 0.0F, -5.0F, 5.0F, 0.0F, 10.0F), PartPose.offsetAndRotation(0.0F, -4.0F, -4.0F, 0.3272F, 0.0F, 0.0F));
        PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create(), PartPose.offset(0.0F, 5.0F, -8.5F));
        jaw.addOrReplaceChild("cube_10", CubeListBuilder.create().texOffs(120, 82).mirror(false).addBox(-0.5F, 0.0F, -2.0F, 3.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(-1.0F, -0.5F, -3.5F, 0.1134F, 0.0F, 0.0F));
        PartDefinition left_wing = body.addOrReplaceChild("left_wing", CubeListBuilder.create().texOffs(56, 35).mirror().addBox(-1.0F, -0.5F, -1.0F, 16.0F, 1.0F, 11.0F, new CubeDeformation(0.04F)).texOffs(92, 97).mirror().addBox(0.0F, -0.5F, 9.0F, 14.0F, 0.0F, 7.0F, new CubeDeformation(0.14F)), PartPose.offset(6.0F, -7.5F, -11.0F));
        PartDefinition left_wing2 = left_wing.addOrReplaceChild("left_wing2", CubeListBuilder.create().texOffs(48, 16).mirror().addBox(21.0F, -0.5F, -0.5F, 14.0F, 0.0F, 19.0F).texOffs(56, 47).mirror().addBox(0.0F, -0.5F, 13.5F, 21.0F, 0.0F, 5.0F).texOffs(56, 0).mirror().addBox(0.0F, -1.5F, -0.5F, 21.0F, 2.0F, 14.0F), PartPose.offset(15.0F, 0.0F, -0.5F));
        PartDefinition right_wing = body.addOrReplaceChild("right_wing", CubeListBuilder.create().texOffs(56, 35).mirror(false).addBox(-15.0F, -0.5F, -1.0F, 16.0F, 1.0F, 11.0F, new CubeDeformation(0.04F)).texOffs(92, 97).mirror(false).addBox(-14.0F, -0.5F, 9.0F, 14.0F, 0.0F, 7.0F, new CubeDeformation(0.14F)), PartPose.offset(-6.0F, -7.5F, -11.0F));
        PartDefinition right_wing2 = right_wing.addOrReplaceChild("right_wing2", CubeListBuilder.create().texOffs(48, 16).mirror(false).addBox(-35.0F, -0.5F, -0.5F, 14.0F, 0.0F, 19.0F).texOffs(56, 47).mirror(false).addBox(-21.0F, -0.5F, 13.5F, 21.0F, 0.0F, 5.0F).texOffs(56, 0).mirror(false).addBox(-21.0F, -1.5F, -0.5F, 21.0F, 2.0F, 14.0F), PartPose.offset(-15.0F, 0.0F, -0.5F));
        PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(120, 71).mirror(false).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 3.0F, 8.0F), PartPose.offset(0.0F, -3.0F, 14.0F));
        PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(106, 16).mirror(false).addBox(-1.0F, -2.0F, -0.5F, 2.0F, 3.0F, 11.0F), PartPose.offset(0.0F, 0.0F, 8.5F));
        tail2.addOrReplaceChild("cube_11", CubeListBuilder.create().texOffs(118, 1).mirror().addBox(-1.5F, 0.5F, -5.0F, 3.0F, 0.0F, 11.0F), PartPose.offsetAndRotation(-1.5F, -0.5F, 3.5F, 0.0F, 0.0F, -0.7854F));
        tail2.addOrReplaceChild("cube_12", CubeListBuilder.create().texOffs(118, 1).mirror(false).addBox(-1.5F, 0.5F, -5.0F, 3.0F, 0.0F, 11.0F), PartPose.offsetAndRotation(1.5F, -0.5F, 3.5F, 0.0F, 0.0F, 0.7854F));
        PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(112, 104).mirror(false).addBox(-2.0F, -2.5F, 0.0F, 4.0F, 4.0F, 7.0F), PartPose.offset(0.0F, 0.5F, 10.5F));
        tail3.addOrReplaceChild("cube_13", CubeListBuilder.create().texOffs(130, 99).mirror(false).addBox(0.5F, -1.5F, -3.0F, 0.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(2.5F, 0.0F, 4.0F, -0.1222F, 0.1658F, 0.0F));
        tail3.addOrReplaceChild("cube_14", CubeListBuilder.create().texOffs(130, 99).mirror().addBox(-0.5F, -1.5F, -3.0F, 0.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(-2.5F, 0.0F, 4.0F, -0.1222F, -0.1658F, 0.0F));
        tail3.addOrReplaceChild("cube_15", CubeListBuilder.create().texOffs(130, 99).mirror(false).addBox(0.0F, -1.5F, -3.0F, 0.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 4.0F, 0.0F, 0.1396F, -1.5708F));
        tail3.addOrReplaceChild("cube_16", CubeListBuilder.create().texOffs(130, 99).mirror(false).addBox(0.0F, -1.5F, -3.0F, 0.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 4.0F, 0.0F, -0.1396F, -1.5708F));
        PartDefinition saddle = body.addOrReplaceChild("saddle", CubeListBuilder.create(), PartPose.offset(0.5F, -4.5F, -0.5F));
        saddle.addOrReplaceChild("cube_17", CubeListBuilder.create().texOffs(142, 83).mirror(false).addBox(-7.0F, -1.0F, -4.5F, 14.0F, 2.0F, 13.0F, new CubeDeformation(0.04F)), PartPose.offsetAndRotation(-0.5F, -3.5F, -1.0F, -0.0567F, 0.0F, 0.0F));
        saddle.addOrReplaceChild("cube_18", CubeListBuilder.create().texOffs(146, -4).mirror(false).addBox(0.0F, -5.0F, -3.0F, 0.0F, 12.0F, 5.0F, new CubeDeformation(0.14F)), PartPose.offsetAndRotation(6.5F, 0.5F, 0.5F, -0.0567F, 0.0F, 0.0F));
        saddle.addOrReplaceChild("cube_19", CubeListBuilder.create().texOffs(146, -4).mirror().addBox(0.0F, -5.0F, -3.0F, 0.0F, 12.0F, 5.0F, new CubeDeformation(0.14F)), PartPose.offsetAndRotation(-7.5F, 0.5F, 0.5F, -0.0567F, 0.0F, 0.0F));
        saddle.addOrReplaceChild("cube_20", CubeListBuilder.create().texOffs(151, 67).mirror(false).addBox(-5.0F, -2.0F, -4.5F, 10.0F, 1.0F, 11.0F, new CubeDeformation(0.08F)), PartPose.offsetAndRotation(-0.5F, -3.5F, -1.0F, -0.0567F, 0.0F, 0.0F));
        PartDefinition left_front_leg = parts.addOrReplaceChild("left_front_leg", CubeListBuilder.create().texOffs(110, 30).mirror(false).addBox(-2.5F, 23.0F, -4.0F, 5.0F, 2.0F, 7.0F, new CubeDeformation(0.02F)).texOffs(100, 91).mirror(false).addBox(-2.5F, 23.0F, -8.0F, 5.0F, 2.0F, 3.0F), PartPose.offset(6.5F, -1.0F, -11.0F));
        left_front_leg.addOrReplaceChild("cube_21", CubeListBuilder.create().texOffs(56, 52).mirror(false).addBox(-3.0F, -6.5F, -3.5F, 7.0F, 13.0F, 10.0F), PartPose.offsetAndRotation(-0.5F, 5.5F, -1.5F, 0.0436F, 0.0F, 0.0F));
        left_front_leg.addOrReplaceChild("cube_22", CubeListBuilder.create().texOffs(0, 108).mirror(false).addBox(4.0F, -6.5F, -1.0F, 4.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(-6.5F, 17.5F, -1.0F, -0.0524F, 0.0F, 0.0F));
        PartDefinition right_front_leg = parts.addOrReplaceChild("right_front_leg", CubeListBuilder.create().texOffs(116, 91).mirror(false).addBox(-2.5F, 23.0F, -8.0F, 5.0F, 2.0F, 3.0F).texOffs(110, 39).mirror(false).addBox(-2.5F, 23.0F, -4.0F, 5.0F, 2.0F, 7.0F, new CubeDeformation(0.02F)), PartPose.offset(-6.5F, -1.0F, -11.0F));
        right_front_leg.addOrReplaceChild("cube_23", CubeListBuilder.create().texOffs(56, 52).mirror().addBox(-4.0F, -6.5F, -3.5F, 7.0F, 13.0F, 10.0F), PartPose.offsetAndRotation(0.5F, 5.5F, -1.5F, 0.0436F, 0.0F, 0.0F));
        right_front_leg.addOrReplaceChild("cube_24", CubeListBuilder.create().texOffs(20, 109).mirror(false).addBox(-8.0F, -6.5F, -1.0F, 4.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(6.5F, 17.5F, -1.0F, -0.0524F, 0.0F, 0.0F));
        PartDefinition left_hind_leg = parts.addOrReplaceChild("left_hind_leg", CubeListBuilder.create().texOffs(116, 91).mirror().addBox(-1.5F, 23.0F, -5.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(110, 39).mirror().addBox(-1.5F, 23.0F, -2.0F, 5.0F, 2.0F, 7.0F, new CubeDeformation(0.02F)), PartPose.offset(5.5F, -1.0F, 9.0F));
        left_hind_leg.addOrReplaceChild("cube_25", CubeListBuilder.create().texOffs(92, 104).mirror().addBox(-2.0F, -7.0F, -4.5F, 4.0F, 14.0F, 6.0F), PartPose.offsetAndRotation(0.5F, 16.0F, 2.5F, 0.2705F, 0.0F, 0.0F));
        left_hind_leg.addOrReplaceChild("cube_26", CubeListBuilder.create().texOffs(0, 86).mirror().addBox(-4.0F, -5.5F, -5.5F, 7.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(0.5F, 4.5F, 0.5F, -0.1353F, 0.0F, 0.0F));
        PartDefinition right_hind_leg = parts.addOrReplaceChild("right_hind_leg", CubeListBuilder.create().texOffs(110, 39).mirror(false).addBox(-3.5F, 23.0F, -2.0F, 5.0F, 2.0F, 7.0F, new CubeDeformation(0.02F)).texOffs(116, 91).mirror(false).addBox(-3.5F, 23.0F, -5.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(-5.5F, -1.0F, 9.0F));
        right_hind_leg.addOrReplaceChild("cube_27", CubeListBuilder.create().texOffs(92, 104).mirror(false).addBox(-2.0F, -7.0F, -4.5F, 4.0F, 14.0F, 6.0F), PartPose.offsetAndRotation(-0.5F, 16.0F, 2.5F, 0.2705F, 0.0F, 0.0F));
        right_hind_leg.addOrReplaceChild("cube_28", CubeListBuilder.create().texOffs(0, 86).mirror(false).addBox(-3.0F, -5.5F, -5.5F, 7.0F, 12.0F, 10.0F), PartPose.offsetAndRotation(-0.5F, 4.5F, 0.5F, -0.1353F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 256, 256);
    }

    public ModelPart body() {
        return body;
    }

    @Override
    public ModelPart root() {
        return root;
    }

    private void wings(float fold, float flap, float sweep, float tip) {
        leftWing.xRot = FOLD_X * fold;
        rightWing.xRot = FOLD_X * fold;
        leftWing.yRot = -FOLD_Y * fold - sweep;
        rightWing.yRot = FOLD_Y * fold + sweep;
        leftWing.zRot = FOLD_Z * fold + flap;
        rightWing.zRot = -FOLD_Z * fold - flap;
        leftWing.y = wingY + FOLD_DROP * fold;
        rightWing.y = wingY + FOLD_DROP * fold;
        leftWingTip.yRot = -TIP_FOLD * fold;
        rightWingTip.yRot = TIP_FOLD * fold;
        leftWingTip.zRot = tip;
        rightWingTip.zRot = -tip;
    }

    private void tailWave(float phase, float amount, float lift) {
        tail.yRot = Mth.sin(phase) * 0.1F * amount;
        tailMid.yRot = Mth.sin(phase - 0.9F) * 0.14F * amount;
        tailTip.yRot = Mth.sin(phase - 1.8F) * 0.2F * amount;
        tail.xRot = lift;
        tailMid.xRot = Mth.sin(phase * 0.5F - 0.6F) * 0.05F * amount;
        tailTip.xRot = Mth.sin(phase * 0.5F - 1.2F) * 0.08F * amount;
    }

    private static float smooth(float value) {
        return value * value * (3.0F - 2.0F * value);
    }

    private static float keys(float p, float[] times, float[] values) {
        if (p <= times[0]) {
            return values[0];
        }
        for (int i = 1; i < times.length; i++) {
            if (p <= times[i]) {
                float f = (p - times[i - 1]) / (times[i] - times[i - 1]);
                return Mth.lerp(smooth(f), values[i - 1], values[i]);
            }
        }
        return values[values.length - 1];
    }

    private static final float[] STEP_TIMES = {0.0F, 0.6F, 0.78F, 0.92F, 1.0F};
    private static final float[] STEP_SWING = {-0.42F, 0.48F, 0.2F, -0.5F, -0.42F};
    private static final float[] STEP_LIFT = {0.0F, 0.0F, -2.6F, -1.2F, 0.0F};

    private static float stepSwing(float phase) {
        return keys(Mth.frac(phase), STEP_TIMES, STEP_SWING);
    }

    private static float stepLift(float phase) {
        return keys(Mth.frac(phase), STEP_TIMES, STEP_LIFT);
    }

    private static float envelope(float p, float in, float out) {
        return Math.min(1.0F, Math.min(p / in, (1.0F - p) / out));
    }

    public void feedTransform(PoseStack poseStack) {
        root.translateAndRotate(poseStack);
        body.translateAndRotate(poseStack);
        neck.translateAndRotate(poseStack);
        head.translateAndRotate(poseStack);
    }

    public void setupPerched(float ageInTicks) {
        saddle.visible = false;
        float breath = Mth.sin(ageInTicks * 0.07F);
        float look = Mth.sin(ageInTicks * 0.025F) * Mth.sin(ageInTicks * 0.0071F + 1.0F);
        float preen = Math.max(0.0F, Mth.sin(ageInTicks * 0.011F) - 0.85F) * 4.0F;
        body.y = bodyY + breath * 0.25F;
        body.xRot = breath * 0.01F;
        body.zRot = 0.0F;
        neck.xRot = breath * 0.03F;
        neck.yRot = look * 0.35F;
        head.yRot = look * 0.5F;
        head.xRot = preen * 0.5F - breath * 0.03F;
        head.zRot = Mth.sin(ageInTicks * 0.031F) * Mth.sin(ageInTicks * 0.013F) * 0.2F;
        jaw.xRot = Math.max(0.0F, Mth.sin(ageInTicks * 0.043F) - 0.95F) * 6.0F;
        float ruffle = Math.max(0.0F, Mth.sin(ageInTicks * 0.017F) - 0.9F) * 3.0F;
        float shake = Mth.sin(ageInTicks * 1.2F) * ruffle;
        wings(1.0F - ruffle, shake * 0.1F + breath * 0.02F, 0.0F, shake * 0.15F);
        leftFrontLeg.xRot = 0.0F;
        rightFrontLeg.xRot = 0.0F;
        leftHindLeg.xRot = 0.0F;
        rightHindLeg.xRot = 0.0F;
        leftFrontLeg.y = frontLegY;
        rightFrontLeg.y = frontLegY;
        leftHindLeg.y = hindLegY;
        rightHindLeg.y = hindLegY;
        leftHindLeg.zRot = 0.0F;
        rightHindLeg.zRot = 0.0F;
        leftFrontLeg.zRot = 0.0F;
        rightFrontLeg.zRot = 0.0F;
        tail.zRot = 0.0F;
        tailWave(ageInTicks * 0.06F, 1.0F, 0.25F + breath * 0.04F);
    }

    @Override
    public void setupAnim(Griffin griffin, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        saddle.visible = griffin.isSaddled();
        Motion motion = motions.computeIfAbsent(griffin, g -> new Motion());
        float dt = Float.isNaN(motion.last) ? 1.0F : Mth.clamp(ageInTicks - motion.last, 0.0F, 5.0F);
        motion.last = ageInTicks;
        float flightTarget = griffin.isFlying() ? 1.0F : 0.0F;
        motion.flight += Mth.clamp(flightTarget - motion.flight, -dt * 0.07F, dt * 0.07F);
        motion.walk = Mth.lerp(1.0F - (float) Math.pow(0.75F, dt), motion.walk, Math.min(1.0F, limbSwingAmount * 1.6F));
        float fly = smooth(motion.flight);
        float ground = 1.0F - fly;
        float walk = motion.walk * ground;
        float idle = 1.0F - motion.walk;
        float t = ageInTicks;
        float partial = Mth.frac(t);

        float upright = 1.0F - griffin.tiltStrength(partial);
        float lookYaw = netHeadYaw * upright * Mth.DEG_TO_RAD;
        float lookPitch = headPitch * upright * Mth.DEG_TO_RAD;

        float breath = Mth.sin(t * 0.07F);
        float gait = limbSwing * 0.085F;
        float gaitWave = gait * Mth.TWO_PI;

        float dive = Math.max(griffin.speedEffect(), griffin.glide(Mth.frac(ageInTicks)));
        float beat = griffin.flapProgress(Mth.frac(ageInTicks));
        float cycle = t * 0.35F;
        float flap = Mth.sin(cycle) * 0.6F * (1.0F - dive);
        float tip = Mth.sin(cycle - 0.9F) * 0.35F * (1.0F - dive);
        if (beat > 0.6F) {
            float burst = (1.0F - beat) * Mth.PI * 5.0F;
            flap = Mth.sin(burst) * 1.1F;
            tip = Mth.sin(burst - 0.9F) * 0.5F;
        }

        float stride = Mth.sin(gaitWave * 2.0F);
        body.y = bodyY + ground * (breath * 0.3F + stride * 0.7F * motion.walk) + fly * Mth.cos(cycle) * (1.0F - dive);
        body.xRot = ground * (breath * 0.012F + Mth.sin(gaitWave * 2.0F + 0.6F) * 0.035F * motion.walk) + fly * dive * 0.1F;
        body.zRot = ground * Mth.sin(gaitWave) * 0.07F * motion.walk;

        float neckGround = breath * 0.03F + Mth.sin(gaitWave * 2.0F - 0.7F) * 0.16F * motion.walk;
        neck.xRot = Mth.lerp(fly, neckGround, 0.35F + Mth.sin(cycle + 0.6F) * 0.04F);
        neck.yRot = lookYaw * 0.45F + ground * Mth.sin(gaitWave - 0.5F) * 0.08F * motion.walk;
        head.yRot = lookYaw * 0.55F - ground * Mth.sin(gaitWave - 0.5F) * 0.06F * motion.walk;
        head.xRot = lookPitch * 0.5F - neck.xRot * 0.85F;
        head.zRot = ground * idle * Mth.sin(t * 0.031F) * Mth.sin(t * 0.013F) * 0.18F - body.zRot * 0.8F - neck.yRot * 0.15F;
        jaw.xRot = ground * idle * Math.max(0.0F, Mth.sin(t * 0.043F) - 0.95F) * 6.0F;

        float lf = stepSwing(gait + 0.25F) * motion.walk;
        float rf = stepSwing(gait + 0.75F) * motion.walk;
        float lh = stepSwing(gait) * motion.walk;
        float rh = stepSwing(gait + 0.5F) * motion.walk;
        float ease = 1.0F - (float) Math.pow(0.85F, dt);
        float yawDelta = Mth.wrapDegrees(griffin.yBodyRot - griffin.yBodyRotO);
        motion.turn = Mth.lerp(ease, motion.turn, Mth.clamp(yawDelta * 0.04F, -0.35F, 0.35F));
        float horizontal = (float) griffin.getDeltaMovement().horizontalDistance();
        motion.airSpeed = Mth.lerp(ease, motion.airSpeed, Mth.clamp(horizontal * 2.5F, 0.0F, 1.0F));
        float calm = 1.0F - dive;
        float dangle = (1.0F - motion.airSpeed) * calm;
        float kick = beat > 0.6F ? Mth.sin((1.0F - beat) * Mth.PI * 2.5F) * 0.35F : 0.0F;
        float frontBase = 0.95F - dangle * 0.55F + dive * 0.4F;
        float hindBase = 1.25F - dangle * 0.6F + dive * 0.3F;
        float frontSwing = 0.16F * calm + dangle * 0.08F;
        float hindSwing = 0.24F * calm + dangle * 0.12F;
        float flyLf = frontBase + Mth.sin(cycle - 1.4F) * frontSwing + kick;
        float flyRf = frontBase + Mth.sin(cycle - 1.05F) * frontSwing * 0.85F + kick * 0.8F;
        float flyLh = hindBase + Mth.sin(cycle - 1.9F) * hindSwing - kick * 0.5F;
        float flyRh = hindBase + Mth.sin(cycle - 2.3F) * hindSwing * 0.9F - kick * 0.4F;
        leftFrontLeg.xRot = Mth.lerp(fly, lf, flyLf);
        rightFrontLeg.xRot = Mth.lerp(fly, rf, flyRf);
        leftHindLeg.xRot = Mth.lerp(fly, lh, flyLh);
        rightHindLeg.xRot = Mth.lerp(fly, rh, flyRh);
        float sway = fly * (-motion.turn + Mth.sin(cycle * 0.5F + 0.7F) * 0.04F * dangle);
        leftFrontLeg.zRot = sway * 0.7F;
        rightFrontLeg.zRot = sway * 0.7F;
        leftFrontLeg.y = frontLegY + stepLift(gait + 0.25F) * walk;
        rightFrontLeg.y = frontLegY + stepLift(gait + 0.75F) * walk;
        leftHindLeg.y = hindLegY + stepLift(gait) * walk;
        rightHindLeg.y = hindLegY + stepLift(gait + 0.5F) * walk;
        leftHindLeg.zRot = sway;
        rightHindLeg.zRot = sway;

        float groundFlap = breath * 0.03F + Mth.sin(gaitWave * 2.0F - 0.8F) * 0.05F * motion.walk;
        float groundTip = Mth.sin(gaitWave * 2.0F - 1.6F) * 0.08F * motion.walk;
        wings(ground, Mth.lerp(fly, groundFlap, -flap - dive * 0.3F), fly * dive * 0.9F, Mth.lerp(fly, groundTip, -tip));

        motion.tailPhase = (motion.tailPhase + dt * Mth.lerp(fly, 0.05F + limbSwingAmount * 0.085F * Mth.TWO_PI, 0.12F)) % (Mth.TWO_PI * 100.0F);
        float tailPhase = motion.tailPhase;
        float tailLift = Mth.lerp(fly, Mth.cos(gaitWave * 2.0F) * 0.1F * motion.walk + breath * 0.03F, 0.3F + Mth.sin(cycle - 1.2F) * 0.06F);
        tailWave(tailPhase, Mth.lerp(fly, 1.0F + motion.walk * 1.8F, 0.6F), tailLift);
        tail.zRot = ground * Mth.sin(gaitWave - 1.0F) * 0.12F * motion.walk;

        int maneuver = griffin.shownManeuver();
        float progress = griffin.shownProgress(partial);
        float cheer = griffin.celebration(partial);
        float feed = griffin.feeding(partial);
        float warn = griffin.warning(partial);
        boolean canRest = !griffin.isFlying() && !griffin.isVehicle() && maneuver == Griffin.NO_MANEUVER && cheer <= 0.0F && feed <= 0.0F && warn <= 0.0F && limbSwingAmount < 0.02F && motion.flight < 0.01F;
        motion.still = canRest ? motion.still + dt : 0.0F;
        float sitTarget = motion.still > SIT_AFTER ? 1.0F : 0.0F;
        float lieTarget = motion.still > LIE_AFTER ? 1.0F : 0.0F;
        motion.sit += Mth.clamp(sitTarget - motion.sit, -dt * 0.08F, dt * 0.04F);
        motion.lie += Mth.clamp(lieTarget - motion.lie, -dt * 0.06F, dt * 0.025F);
        if (motion.sit > 0.0F) {
            rest(smooth(motion.sit), smooth(motion.lie), t, lookYaw, lookPitch);
        }
        if (maneuver == Griffin.LAUNCH) {
            launch(progress);
        } else if (maneuver == Griffin.STOP) {
            stop(progress, t);
        } else if (maneuver == Griffin.ROLL) {
            float pose = Mth.sin(progress * Mth.PI) * fly;
            leftWing.yRot = Mth.lerp(pose, leftWing.yRot, 1.0F);
            rightWing.yRot = Mth.lerp(pose, rightWing.yRot, -1.0F);
        }

        if (cheer > 0.0F && !griffin.isFlying()) {
            float spread = Mth.sin(cheer * Mth.PI);
            float flutter = Mth.sin(t * 0.9F) * 0.25F * spread;
            wings(1.0F - spread, -1.6F * spread - flutter, 0.0F, -Mth.sin(t * 0.9F - 0.9F) * 0.3F * spread);
            head.xRot = -0.6F * spread;
            neck.xRot = -0.3F * spread;
            jaw.xRot = 0.35F * spread;
            body.xRot = -0.08F * spread;
            tailWave(t * 0.3F, 1.5F, 0.4F * spread);
        } else if (griffin.isMissingOwner() && !griffin.isFlying()) {
            head.xRot = 0.8F + lookPitch * 0.2F;
            neck.xRot = 0.2F;
            tail.xRot = 0.4F;
        }

        if (feed > 0.0F) {
            feed(feed, t);
        }
        if (warn > 0.0F && !griffin.isFlying()) {
            warn(warn, t, lookYaw);
        }
        float seatY = -10.0F * Mth.cos(body.xRot) + 10.0F + body.y - bodyY;
        float seatZ = -10.0F * Mth.sin(body.xRot);
        griffin.setRiderSway(-seatY / 16.0F, -seatZ / 16.0F, body.xRot, -body.zRot);
    }

    private void warn(float p, float t, float lookYaw) {
        float w = envelope(p, 0.12F, 0.2F);
        float shiver = Mth.sin(t * 2.2F) * 0.04F * w;
        body.y = Mth.lerp(w, body.y, bodyY + 3.0F);
        body.xRot = Mth.lerp(w, body.xRot, 0.12F);
        neck.xRot = Mth.lerp(w, neck.xRot, 0.55F);
        neck.yRot = Mth.lerp(w, neck.yRot, lookYaw * 0.5F);
        head.xRot = Mth.lerp(w, head.xRot, -0.5F + shiver);
        head.yRot = Mth.lerp(w, head.yRot, lookYaw * 0.5F);
        head.zRot = Mth.lerp(w, head.zRot, 0.0F);
        jaw.xRot = Mth.lerp(w, jaw.xRot, 0.55F + Mth.sin(t * 1.4F) * 0.08F);
        wings(1.0F - w, -1.1F * w - shiver, 0.0F, -0.5F * w);
        leftFrontLeg.xRot = Mth.lerp(w, leftFrontLeg.xRot, -0.25F);
        rightFrontLeg.xRot = Mth.lerp(w, rightFrontLeg.xRot, -0.25F);
        tail.xRot = Mth.lerp(w, tail.xRot, -0.35F);
        tail.yRot = Mth.lerp(w, tail.yRot, Mth.sin(t * 0.8F) * 0.35F);
        tailMid.yRot = Mth.lerp(w, tailMid.yRot, Mth.sin(t * 0.8F - 0.9F) * 0.4F);
        tailTip.yRot = Mth.lerp(w, tailTip.yRot, Mth.sin(t * 0.8F - 1.8F) * 0.5F);
    }

    private static final float SIT_AFTER = 100.0F;
    private static final float LIE_AFTER = 600.0F;

    private void rest(float sit, float lie, float t, float lookYaw, float lookPitch) {
        float breath = Mth.sin(t * Mth.lerp(lie, 0.07F, 0.045F));
        float doze = lie * Math.max(0.0F, Mth.sin(t * 0.004F + 2.0F));
        float bodyDrop = Mth.lerp(lie, 6.0F, 15.0F) + breath * 0.3F;
        float bodyPitch = Mth.lerp(lie, -0.35F, 0.0F) + breath * 0.01F;
        body.y = Mth.lerp(sit, body.y, bodyY + bodyDrop);
        body.xRot = Mth.lerp(sit, body.xRot, bodyPitch);
        body.zRot = Mth.lerp(sit, body.zRot, 0.0F);

        float neckPitch = Mth.lerp(lie, 0.3F, 0.25F + doze * 0.35F) + breath * 0.03F;
        neck.xRot = Mth.lerp(sit, neck.xRot, neckPitch);
        neck.yRot = Mth.lerp(sit, neck.yRot, lookYaw * 0.45F * (1.0F - doze));
        head.xRot = Mth.lerp(sit, head.xRot, lookPitch * 0.5F * (1.0F - doze) - neckPitch * 0.85F - bodyPitch + doze * 0.45F);
        head.yRot = Mth.lerp(sit, head.yRot, lookYaw * 0.55F * (1.0F - doze));
        head.zRot = Mth.lerp(sit, head.zRot, doze * 0.15F);
        jaw.xRot = Mth.lerp(doze, jaw.xRot, 0.0F);

        float frontDrop = Mth.lerp(lie, 2.0F, 17.0F);
        float frontPitch = Mth.lerp(lie, -0.12F, -1.35F);
        float hindDrop = Mth.lerp(lie, 11.0F, 15.0F);
        float hindPitch = Mth.lerp(lie, -1.0F, -1.5F);
        float hindSplay = lie * 0.25F;
        leftFrontLeg.y = Mth.lerp(sit, leftFrontLeg.y, frontLegY + frontDrop);
        rightFrontLeg.y = Mth.lerp(sit, rightFrontLeg.y, frontLegY + frontDrop);
        leftFrontLeg.xRot = Mth.lerp(sit, leftFrontLeg.xRot, frontPitch);
        rightFrontLeg.xRot = Mth.lerp(sit, rightFrontLeg.xRot, frontPitch);
        leftHindLeg.y = Mth.lerp(sit, leftHindLeg.y, hindLegY + hindDrop);
        rightHindLeg.y = Mth.lerp(sit, rightHindLeg.y, hindLegY + hindDrop);
        leftHindLeg.xRot = Mth.lerp(sit, leftHindLeg.xRot, hindPitch);
        rightHindLeg.xRot = Mth.lerp(sit, rightHindLeg.xRot, hindPitch);
        leftHindLeg.zRot = sit * -hindSplay;
        rightHindLeg.zRot = sit * hindSplay;

        float droop = lie * 0.06F + breath * 0.02F;
        wings(1.0F, droop, 0.0F, 0.0F);

        float wave = t * Mth.lerp(lie, 0.05F, 0.02F);
        float sway = Mth.lerp(lie, 0.6F, 0.35F);
        tail.yRot = Mth.lerp(sit, tail.yRot, Mth.sin(wave) * 0.1F * sway + lie * 0.35F);
        tailMid.yRot = Mth.lerp(sit, tailMid.yRot, Mth.sin(wave - 0.9F) * 0.14F * sway + lie * 0.3F);
        tailTip.yRot = Mth.lerp(sit, tailTip.yRot, Mth.sin(wave - 1.8F) * 0.2F * sway + lie * 0.25F);
        tail.xRot = Mth.lerp(sit, tail.xRot, Mth.lerp(lie, -0.55F, -0.55F));
        tailMid.xRot = Mth.lerp(sit, tailMid.xRot, Mth.lerp(lie, 0.25F, 0.35F));
        tailTip.xRot = Mth.lerp(sit, tailTip.xRot, Mth.lerp(lie, 0.3F, 0.15F));
        tail.zRot = Mth.lerp(sit, tail.zRot, 0.0F);
    }

    private static final float[] LAUNCH_TIMES = {0.0F, 0.22F, 0.42F, 0.62F, 0.82F, 1.0F};

    private void launch(float p) {
        float w = envelope(p, 0.06F, 0.2F);
        float stroke = keys(p, LAUNCH_TIMES, new float[]{0.0F, -1.35F, 1.05F, -1.0F, 0.7F, 0.0F});
        float lag = keys(Math.max(0.0F, p - 0.07F), LAUNCH_TIMES, new float[]{0.0F, -1.35F, 1.05F, -1.0F, 0.7F, 0.0F});
        float open = keys(p, new float[]{0.0F, 0.15F, 0.85F, 1.0F}, new float[]{0.0F, 1.0F, 1.0F, 0.0F});
        wings(1.0F - open, stroke * open, 0.0F, (lag - stroke) * 0.6F * open);
        body.y = Mth.lerp(w, body.y, bodyY + keys(p, new float[]{0.0F, 0.2F, 0.38F, 1.0F}, new float[]{0.0F, 3.0F, -2.0F, 0.0F}));
        body.xRot = Mth.lerp(w, body.xRot, keys(p, new float[]{0.0F, 0.2F, 0.4F, 1.0F}, new float[]{0.0F, 0.15F, -0.4F, -0.1F}));
        neck.xRot = Mth.lerp(w, neck.xRot, keys(p, new float[]{0.0F, 0.2F, 0.45F, 1.0F}, new float[]{0.0F, 0.4F, -0.3F, 0.2F}));
        head.xRot = Mth.lerp(w, head.xRot, -neck.xRot * 0.8F - body.xRot * 0.5F);
        float front = keys(p, new float[]{0.0F, 0.2F, 0.4F, 1.0F}, new float[]{0.0F, -0.35F, 0.5F, 0.9F});
        float hind = keys(p, new float[]{0.0F, 0.2F, 0.4F, 1.0F}, new float[]{0.0F, 0.45F, 1.1F, 1.2F});
        leftFrontLeg.xRot = Mth.lerp(w, leftFrontLeg.xRot, front);
        rightFrontLeg.xRot = Mth.lerp(w, rightFrontLeg.xRot, front);
        leftHindLeg.xRot = Mth.lerp(w, leftHindLeg.xRot, hind);
        rightHindLeg.xRot = Mth.lerp(w, rightHindLeg.xRot, hind);
        tail.xRot = Mth.lerp(w, tail.xRot, keys(p, new float[]{0.0F, 0.2F, 0.45F, 1.0F}, new float[]{0.0F, 0.3F, -0.45F, 0.2F}));
        tailMid.xRot = Mth.lerp(w, tailMid.xRot, keys(p, new float[]{0.0F, 0.28F, 0.52F, 1.0F}, new float[]{0.0F, 0.2F, -0.3F, 0.1F}));
    }

    private void stop(float p, float t) {
        float w = envelope(p, 0.12F, 0.3F);
        float beat = Mth.sin(p * Mth.PI * 4.0F) * 0.45F * (1.0F - p);
        float tipBeat = Mth.sin(p * Mth.PI * 4.0F - 1.0F) * 0.35F * (1.0F - p);
        leftWing.xRot = Mth.lerp(w, leftWing.xRot, -0.35F);
        rightWing.xRot = Mth.lerp(w, rightWing.xRot, -0.35F);
        leftWing.yRot = Mth.lerp(w, leftWing.yRot, -0.85F);
        rightWing.yRot = Mth.lerp(w, rightWing.yRot, 0.85F);
        leftWing.zRot = Mth.lerp(w, leftWing.zRot, -0.35F - beat);
        rightWing.zRot = Mth.lerp(w, rightWing.zRot, 0.35F + beat);
        leftWingTip.yRot = Mth.lerp(w, leftWingTip.yRot, -0.35F);
        rightWingTip.yRot = Mth.lerp(w, rightWingTip.yRot, 0.35F);
        leftWingTip.zRot = Mth.lerp(w, leftWingTip.zRot, 0.45F - tipBeat);
        rightWingTip.zRot = Mth.lerp(w, rightWingTip.zRot, -0.45F + tipBeat);
        body.xRot = Mth.lerp(w, body.xRot, -0.55F);
        neck.xRot = Mth.lerp(w, neck.xRot, -0.45F);
        head.xRot = Mth.lerp(w, head.xRot, 0.6F + Mth.sin(t * 0.8F) * 0.03F);
        leftFrontLeg.xRot = Mth.lerp(w, leftFrontLeg.xRot, -1.15F);
        rightFrontLeg.xRot = Mth.lerp(w, rightFrontLeg.xRot, -1.05F);
        leftHindLeg.xRot = Mth.lerp(w, leftHindLeg.xRot, -0.55F);
        rightHindLeg.xRot = Mth.lerp(w, rightHindLeg.xRot, -0.65F);
        tail.xRot = Mth.lerp(w, tail.xRot, -0.5F);
        tailMid.xRot = Mth.lerp(w, tailMid.xRot, -0.25F);
        tailTip.xRot = Mth.lerp(w, tailTip.xRot, 0.2F);
    }

    private static final float[] FEED_TIMES = {0.0F, 0.08F, 0.25F, 0.36F, 0.5F, 0.6F, 0.68F, 0.85F, 1.0F};

    private void feed(float p, float t) {
        float w = envelope(p, 0.08F, 0.12F);
        float shake = p < 0.26F ? Mth.sin(p * 55.0F) * 0.4F * Mth.sin(p / 0.26F * Mth.PI) : 0.0F;
        float neckPitch = keys(p, FEED_TIMES, new float[]{0.0F, 0.35F, 0.3F, -0.55F, -0.4F, -0.35F, 0.2F, -0.1F, 0.0F});
        float headPitch = keys(p, FEED_TIMES, new float[]{0.0F, 0.1F, 0.1F, -0.7F, -0.55F, -0.5F, 0.3F, -0.15F, 0.0F});
        float jawOpen = keys(p, FEED_TIMES, new float[]{0.0F, 0.25F, 0.25F, 0.15F, 0.55F, 0.6F, 0.0F, 0.0F, 0.0F});
        float gulp = p > 0.68F ? Mth.sin((p - 0.68F) / 0.32F * Mth.PI * 3.0F) * 0.12F * (1.0F - p) * 3.0F : 0.0F;
        neck.xRot = Mth.lerp(w, neck.xRot, neckPitch + gulp);
        neck.yRot = Mth.lerp(w, neck.yRot, shake * 0.5F);
        head.xRot = Mth.lerp(w, head.xRot, headPitch - gulp * 1.5F);
        head.yRot = Mth.lerp(w, head.yRot, shake);
        head.zRot = Mth.lerp(w, head.zRot, -shake * 0.4F);
        jaw.xRot = Mth.lerp(w, jaw.xRot, jawOpen);
        float hop = keys(p, FEED_TIMES, new float[]{0.0F, 0.0F, 0.0F, 0.15F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F});
        wings(1.0F - hop, -hop * 1.2F, 0.0F, 0.0F);
        tail.xRot = Mth.lerp(w, tail.xRot, 0.25F + Mth.sin(t * 0.6F) * 0.05F);
    }

    public static float feedItemArc(float p) {
        if (p < 0.33F || p > 0.6F) {
            return 0.0F;
        }
        float f = (p - 0.33F) / 0.27F;
        return 4.0F * f * (1.0F - f);
    }
}
