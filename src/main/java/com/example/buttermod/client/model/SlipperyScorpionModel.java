package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SlipperyScorpionEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SlipperyScorpionModel extends HierarchicalModel<SlipperyScorpionEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("slippery_scorpion"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart leftClaw;
    private final ModelPart rightClaw;
    private final ModelPart tail1;
    private final ModelPart tail2;
    private final ModelPart[] leftLegs = new ModelPart[4];
    private final ModelPart[] rightLegs = new ModelPart[4];

    public SlipperyScorpionModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.leftClaw = this.body.getChild("left_claw");
        this.rightClaw = this.body.getChild("right_claw");
        this.tail1 = this.body.getChild("tail1");
        this.tail2 = this.tail1.getChild("tail2");
        for (int i = 0; i < 4; i++) {
            this.leftLegs[i] = this.body.getChild("left_leg_" + i);
            this.rightLegs[i] = this.body.getChild("right_leg_" + i);
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.5F, -3.0F, -5.0F, 7.0F, 3.0F, 10.0F),
                PartPose.offset(0.0F, 22.0F, 0.0F));

        // Twin pinching front claws
        body.addOrReplaceChild("left_claw",
                CubeListBuilder.create()
                        .texOffs(0, 16)
                        .addBox(0.0F, -1.5F, -5.0F, 2.0F, 2.0F, 5.0F)
                        .texOffs(16, 16)
                        .addBox(-0.5F, -2.0F, -9.0F, 3.0F, 2.5F, 4.0F),
                PartPose.offsetAndRotation(3.0F, -1.0F, -4.5F, 0.0F, -0.35F, 0.0F));

        body.addOrReplaceChild("right_claw",
                CubeListBuilder.create()
                        .texOffs(32, 16)
                        .addBox(-2.0F, -1.5F, -5.0F, 2.0F, 2.0F, 5.0F)
                        .texOffs(48, 16)
                        .addBox(-2.5F, -2.0F, -9.0F, 3.0F, 2.5F, 4.0F),
                PartPose.offsetAndRotation(-3.0F, -1.0F, -4.5F, 0.0F, 0.35F, 0.0F));

        // Arched stinging scorpion tail curving forward over its back
        PartDefinition tail1 = body.addOrReplaceChild("tail1",
                CubeListBuilder.create()
                        .texOffs(36, 0)
                        .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 2.5F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -2.0F, 5.0F, 0.95F, 0.0F, 0.0F));

        PartDefinition tail2 = tail1.addOrReplaceChild("tail2",
                CubeListBuilder.create()
                        .texOffs(36, 10)
                        .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F),
                PartPose.offsetAndRotation(0.0F, -0.5F, 5.5F, 1.15F, 0.0F, 0.0F));

        tail2.addOrReplaceChild("stinger",
                CubeListBuilder.create()
                        .texOffs(54, 0)
                        .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F),
                PartPose.offsetAndRotation(0.0F, 0.0F, 5.5F, 0.65F, 0.0F, 0.0F));

        // 8 scuttling arachnid legs (4 per side)
        for (int i = 0; i < 4; i++) {
            float zOff = -3.0F + i * 2.2F;
            body.addOrReplaceChild("left_leg_" + i,
                    CubeListBuilder.create().texOffs(0, 26).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(3.5F, -1.0F, zOff, 0.0F, 0.0F, 0.4F));
            body.addOrReplaceChild("right_leg_" + i,
                    CubeListBuilder.create().texOffs(16, 26).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F),
                    PartPose.offsetAndRotation(-3.5F, -1.0F, zOff, 0.0F, 0.0F, -0.4F));
        }

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(SlipperyScorpionEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.tail1.xRot = 0.95F + Mth.sin(ageInTicks * 0.16F) * 0.12F;
        this.tail2.xRot = 1.15F + Mth.cos(ageInTicks * 0.16F) * 0.12F;
        this.leftClaw.yRot = -0.35F + Mth.sin(ageInTicks * 0.2F) * 0.12F;
        this.rightClaw.yRot = 0.35F - Mth.sin(ageInTicks * 0.2F) * 0.12F;

        for (int i = 0; i < 4; i++) {
            float phase = limbSwing * 1.4F + i * 1.5F;
            float swing = Mth.sin(phase) * 0.45F * limbSwingAmount;
            this.leftLegs[i].yRot = swing;
            this.rightLegs[i].yRot = -swing;
        }
    }
}