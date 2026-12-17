package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.MrButtermanEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MrButtermanModel extends HierarchicalModel<MrButtermanEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("mr_butterman"), "main");

    private final ModelPart root;
    private final ModelPart bodyRoot;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightStick;
    private final ModelPart leftStick;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;
    private final ModelPart butterBeacon;

    public MrButtermanModel(ModelPart root) {
        this.root = root;
        this.bodyRoot = root.getChild("body_root");
        this.head = this.bodyRoot.getChild("head");
        this.rightArm = this.bodyRoot.getChild("right_arm");
        this.leftArm = this.bodyRoot.getChild("left_arm");
        this.rightStick = this.rightArm.getChild("right_stick");
        this.leftStick = this.leftArm.getChild("left_stick");
        this.rightLeg = this.bodyRoot.getChild("right_leg");
        this.leftLeg = this.bodyRoot.getChild("left_leg");
        this.butterBeacon = this.bodyRoot.getChild("butter_beacon");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Tall player-like torso + bowtie + dripping waist butter
        PartDefinition bodyRoot = root.addOrReplaceChild("body_root",
                CubeListBuilder.create()
                        .texOffs(0, 32)
                        .addBox(-4.0F, -14.0F, -2.0F, 8.0F, 14.0F, 4.0F)
                        .texOffs(26, 32)
                        .addBox(-2.5F, -13.2F, -2.6F, 5.0F, 2.0F, 1.0F)
                        .texOffs(26, 38)
                        .addBox(-4.5F, -3.5F, -2.5F, 9.0F, 4.0F, 5.0F),
                PartPose.offset(0.0F, 11.0F, 0.0F));

        // Player-like head + dapper top hat + epic curled handlebar mustache + butter drips
        bodyRoot.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(34, 0)
                        .addBox(-6.0F, -10.0F, -6.0F, 12.0F, 2.0F, 12.0F)
                        .texOffs(84, 0)
                        .addBox(-4.0F, -18.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        // Epic curled handlebar mustache
                        .texOffs(0, 18)
                        .addBox(-4.0F, -3.2F, -5.6F, 8.0F, 2.0F, 2.0F)
                        .texOffs(22, 18)
                        .addBox(3.5F, -4.0F, -5.8F, 4.0F, 3.0F, 2.0F)
                        .texOffs(36, 18)
                        .addBox(-7.5F, -4.0F, -5.8F, 4.0F, 3.0F, 2.0F)
                        // Melting butter drips down temples & jaw
                        .texOffs(50, 18)
                        .addBox(-4.5F, -8.2F, -4.5F, 9.0F, 3.0F, 9.0F),
                PartPose.offset(0.0F, -14.0F, 0.0F));

        // Right arm physically gripping a Stick of Butter
        PartDefinition rightArm = bodyRoot.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 54)
                        .addBox(-4.0F, -2.0F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(-4.0F, -12.0F, 0.0F));

        rightArm.addOrReplaceChild("right_stick",
                CubeListBuilder.create()
                        .texOffs(72, 54)
                        .addBox(-3.0F, 8.5F, -7.5F, 2.0F, 2.0F, 9.0F),
                PartPose.ZERO);

        // Left arm physically gripping a Stick of Butter
        PartDefinition leftArm = bodyRoot.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(18, 54)
                        .addBox(0.0F, -2.0F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(4.0F, -12.0F, 0.0F));

        leftArm.addOrReplaceChild("left_stick",
                CubeListBuilder.create()
                        .texOffs(96, 54)
                        .addBox(1.0F, 8.5F, -7.5F, 2.0F, 2.0F, 9.0F),
                PartPose.ZERO);

        // Tall legs floating beneath torso
        bodyRoot.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(36, 54)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(-2.0F, 0.0F, 0.0F));

        bodyRoot.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(54, 54)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 13.0F, 4.0F),
                PartPose.offset(2.0F, 0.0F, 0.0F));

        // Phase-2 Butter Beacon Cannon held forward between his hands
        bodyRoot.addOrReplaceChild("butter_beacon",
                CubeListBuilder.create()
                        .texOffs(0, 76)
                        .addBox(-3.0F, -3.0F, -14.0F, 6.0F, 6.0F, 14.0F)
                        .texOffs(44, 76)
                        .addBox(-4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 6.0F)
                        .texOffs(76, 76)
                        .addBox(-4.0F, -4.0F, -16.0F, 8.0F, 8.0F, 3.0F),
                PartPose.offset(0.0F, -7.5F, -4.5F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MrButtermanEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // Hovering float bob
        this.bodyRoot.y = 9.5F + Mth.sin(ageInTicks * 0.11F) * 1.8F;
        this.head.yRot = Mth.clamp(netHeadYaw, -45.0F, 45.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -30.0F, 30.0F) * ((float) Math.PI / 180.0F);

        // Relaxed floating legs
        float legSway = Mth.sin(ageInTicks * 0.09F) * 0.14F;
        this.rightLeg.xRot = 0.15F + legSway;
        this.leftLeg.xRot = 0.15F - legSway;

        int beaconState = entity.getBeaconState();
        float charge = entity.getChargeProgress();
        boolean showBeacon = beaconState != MrButtermanEntity.BEACON_IDLE;

        this.butterBeacon.visible = showBeacon;
        this.rightStick.visible = !showBeacon;
        this.leftStick.visible = !showBeacon;

        if (showBeacon) {
            // Slowly bring out the Butter Beacon during the 10s charge, then brace & vibrate while firing
            float draw = Mth.clamp(charge * 2.2F, 0.15F, 1.0F);
            float shake = (beaconState == MrButtermanEntity.BEACON_FIRING)
                    ? Mth.sin(ageInTicks * 1.9F) * 0.08F : 0.0F;

            this.butterBeacon.xScale = draw;
            this.butterBeacon.yScale = draw;
            this.butterBeacon.zScale = draw;
            this.butterBeacon.xRot = this.head.xRot * 0.65F + shake;
            this.butterBeacon.yRot = this.head.yRot * 0.45F;

            // Both arms swing forward and inward to wield the Butter Beacon
            this.rightArm.xRot = -1.35F * draw + this.head.xRot * 0.5F + shake;
            this.leftArm.xRot = -1.35F * draw + this.head.xRot * 0.5F - shake;
            this.rightArm.yRot = -0.28F * draw;
            this.leftArm.yRot = 0.28F * draw;
            this.rightArm.zRot = 0.06F;
            this.leftArm.zRot = -0.06F;
        } else {
            // Physically brandishing Sticks of Butter in both hands
            float wave = Mth.cos(ageInTicks * 0.15F) * 0.18F;
            this.rightArm.xRot = -0.85F + wave;
            this.leftArm.xRot = -0.85F - wave;
            this.rightArm.yRot = 0.0F;
            this.leftArm.yRot = 0.0F;
            this.rightArm.zRot = 0.12F;
            this.leftArm.zRot = -0.12F;
        }
    }
}