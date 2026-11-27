package net.satisfy.griffins_and_roosts.client.model;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.satisfy.griffins_and_roosts.GriffinRoosts;

public class GriffinRiderArmorModel extends HumanoidModel<LivingEntity> {
    public static final ModelLayerLocation LAYER_HEAD = new ModelLayerLocation(GriffinRoosts.identifier("griffin_rider_armor"), "head");
    public static final ModelLayerLocation LAYER_CHEST = new ModelLayerLocation(GriffinRoosts.identifier("griffin_rider_armor"), "chest");
    public static final ModelLayerLocation LAYER_LEGS = new ModelLayerLocation(GriffinRoosts.identifier("griffin_rider_armor"), "legs");
    public static final ModelLayerLocation LAYER_FEET = new ModelLayerLocation(GriffinRoosts.identifier("griffin_rider_armor"), "feet");

    public GriffinRiderArmorModel(ModelPart root, EquipmentSlot slot) {
        super(root);
        head.getChild("cap").visible = slot == EquipmentSlot.HEAD;
        body.getChild("jacket").visible = slot == EquipmentSlot.CHEST;
        rightArm.getChild("jacket").visible = slot == EquipmentSlot.CHEST;
        leftArm.getChild("jacket").visible = slot == EquipmentSlot.CHEST;
        rightLeg.getChild("trousers").visible = slot == EquipmentSlot.LEGS;
        leftLeg.getChild("trousers").visible = slot == EquipmentSlot.LEGS;
        rightLeg.getChild("boots").visible = slot == EquipmentSlot.FEET;
        leftLeg.getChild("boots").visible = slot == EquipmentSlot.FEET;
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5.0F, 2.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5.0F, 2.0F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9F, 12.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9F, 12.0F, 0.0F));
        PartDefinition headcap = head.addOrReplaceChild("cap", CubeListBuilder.create(), PartPose.ZERO);
        headcap.addOrReplaceChild("cap_0", CubeListBuilder.create().texOffs(0, 30).addBox(-5F, -8.5F, -5F, 10F, 1F, 10F, new CubeDeformation(0F)), PartPose.ZERO);
        headcap.addOrReplaceChild("cap_1", CubeListBuilder.create().texOffs(0, 16).addBox(-3F, -16F, -3F, 6F, 8F, 6F, new CubeDeformation(0F)), PartPose.ZERO);
        headcap.addOrReplaceChild("cap_2", CubeListBuilder.create().texOffs(0, 49).addBox(-3F, -10F, -3F, 6F, 2F, 6F, new CubeDeformation(0.25F)), PartPose.ZERO);
        headcap.addOrReplaceChild("cap_3", CubeListBuilder.create().texOffs(24, 41).addBox(1F, -6F, -1F, 0F, 8F, 8F, new CubeDeformation(0F)), PartPose.offsetAndRotation(2F, -12F, -2F, -0.0436F, 0.0436F, 0.0436F));
        headcap.addOrReplaceChild("cap_4", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -8F, -4F, 8F, 8F, 8F, new CubeDeformation(0.25F)), PartPose.ZERO);
        PartDefinition bodyjacket = body.addOrReplaceChild("jacket", CubeListBuilder.create(), PartPose.ZERO);
        bodyjacket.addOrReplaceChild("jacket_0", CubeListBuilder.create().texOffs(32, 0).addBox(-4F, 0F, -2F, 8F, 12F, 4F, new CubeDeformation(0.35F)), PartPose.ZERO);
        PartDefinition rightarmjacket = rightArm.addOrReplaceChild("jacket", CubeListBuilder.create(), PartPose.ZERO);
        rightarmjacket.addOrReplaceChild("jacket_0", CubeListBuilder.create().texOffs(40, 40).mirror().addBox(-3F, -2F, -2F, 4F, 5F, 4F, new CubeDeformation(0.5F)), PartPose.ZERO);
        rightarmjacket.addOrReplaceChild("jacket_1", CubeListBuilder.create().texOffs(0, 57).mirror().addBox(-3F, 8F, -2F, 4F, 2F, 4F, new CubeDeformation(0.15F)), PartPose.ZERO);
        PartDefinition leftarmjacket = leftArm.addOrReplaceChild("jacket", CubeListBuilder.create(), PartPose.ZERO);
        leftarmjacket.addOrReplaceChild("jacket_0", CubeListBuilder.create().texOffs(40, 40).addBox(-1F, -2F, -2F, 4F, 5F, 4F, new CubeDeformation(0.5F)), PartPose.ZERO);
        leftarmjacket.addOrReplaceChild("jacket_1", CubeListBuilder.create().texOffs(0, 57).addBox(-1F, 8F, -2F, 4F, 2F, 4F, new CubeDeformation(0.15F)), PartPose.ZERO);
        PartDefinition leftlegtrousers = leftLeg.addOrReplaceChild("trousers", CubeListBuilder.create(), PartPose.ZERO);
        leftlegtrousers.addOrReplaceChild("trousers_0", CubeListBuilder.create().texOffs(56, 0).addBox(4F, 14F, -4.5F, 1F, 4F, 3F, new CubeDeformation(0.35F)), PartPose.offsetAndRotation(-1.9F, -12F, 0F, 0.2182F, 0F, 0F));
        leftlegtrousers.addOrReplaceChild("trousers_1", CubeListBuilder.create().texOffs(48, 16).addBox(-1.9F, 0F, -2F, 4F, 8F, 4F, new CubeDeformation(0.35F)), PartPose.ZERO);
        PartDefinition leftlegboots = leftLeg.addOrReplaceChild("boots", CubeListBuilder.create(), PartPose.ZERO);
        leftlegboots.addOrReplaceChild("boots_0", CubeListBuilder.create().texOffs(40, 49).addBox(-1.9F, 8F, -2F, 4F, 4F, 4F, new CubeDeformation(0.25F)), PartPose.ZERO);
        PartDefinition rightlegtrousers = rightLeg.addOrReplaceChild("trousers", CubeListBuilder.create(), PartPose.ZERO);
        rightlegtrousers.addOrReplaceChild("trousers_0", CubeListBuilder.create().texOffs(48, 28).mirror().addBox(-2.1F, 0F, -2F, 4F, 8F, 4F, new CubeDeformation(0.35F)), PartPose.ZERO);
        rightlegtrousers.addOrReplaceChild("trousers_1", CubeListBuilder.create().texOffs(56, 7).addBox(-1.1F, 5F, -3F, 3F, 3F, 1F, new CubeDeformation(0.35F)), PartPose.ZERO);
        PartDefinition rightlegboots = rightLeg.addOrReplaceChild("boots", CubeListBuilder.create(), PartPose.ZERO);
        rightlegboots.addOrReplaceChild("boots_0", CubeListBuilder.create().texOffs(40, 49).mirror().addBox(-2.1F, 8F, -2F, 4F, 4F, 4F, new CubeDeformation(0.25F)), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
