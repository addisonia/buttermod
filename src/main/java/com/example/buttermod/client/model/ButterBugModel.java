package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBugEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterBugModel extends HierarchicalModel<ButterBugEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_bug"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart leftAntenna;
    private final ModelPart rightAntenna;
    private final ModelPart[] leftLegs;
    private final ModelPart[] rightLegs;

    public ButterBugModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.leftAntenna = this.head.getChild("left_antenna");
        this.rightAntenna = this.head.getChild("right_antenna");
        this.leftLegs = new ModelPart[] {
                this.body.getChild("left_leg_0"),
                this.body.getChild("left_leg_1"),
                this.body.getChild("left_leg_2")
        };
        this.rightLegs = new ModelPart[] {
                this.body.getChild("right_leg_0"),
                this.body.getChild("right_leg_1"),
                this.body.getChild("right_leg_2")
        };
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Domed, segmented glossy butter carapace + plump rear shell
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.5F, -3.5F, -4.5F, 9.0F, 5.0F, 9.0F)
                        .texOffs(0, 15)
                        .addBox(-3.5F, -5.0F, -3.5F, 7.0F, 2.0F, 7.0F)
                        .texOffs(28, 15)
                        .addBox(-3.5F, -2.5F, 4.5F, 7.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 21.0F, 0.0F));

        PartDefinition head = body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(36, 0)
                        .addBox(-3.0F, -2.0F, -4.0F, 6.0F, 3.5F, 4.0F)
                        .texOffs(36, 8)
                        .addBox(-2.0F, 0.5F, -5.5F, 1.5F, 1.0F, 2.0F)
                        .texOffs(44, 8)
                        .addBox(0.5F, 0.5F, -5.5F, 1.5F, 1.0F, 2.0F),
                PartPose.offset(0.0F, 0.0F, -4.5F));

        head.addOrReplaceChild("left_antenna",
                CubeListBuilder.create()
                        .texOffs(0, 25)
                        .addBox(0.0F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(1.5F, -1.5F, -3.5F, -0.35F, -0.35F, 0.0F));

        head.addOrReplaceChild("right_antenna",
                CubeListBuilder.create()
                        .texOffs(12, 25)
                        .addBox(-1.0F, -0.5F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offsetAndRotation(-1.5F, -1.5F, -3.5F, -0.35F, 0.35F, 0.0F));

        float[] legZ = {-2.5F, 0.5F, 3.5F};
        for (int i = 0; i < 3; i++) {
            body.addOrReplaceChild("left_leg_" + i,
                    CubeListBuilder.create()
                            .texOffs(24, 25)
                            .addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.5F, 1.5F),
                    PartPose.offsetAndRotation(4.0F, 1.0F, legZ[i], 0.0F, 0.0F, 0.45F));

            body.addOrReplaceChild("right_leg_" + i,
                    CubeListBuilder.create()
                            .texOffs(36, 25)
                            .addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.5F, 1.5F),
                    PartPose.offsetAndRotation(-4.0F, 1.0F, legZ[i], 0.0F, 0.0F, -0.45F));
        }

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterBugEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.6F;
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.5F;

        float wiggle = Mth.sin(ageInTicks * 0.25F) * 0.18F;
        this.leftAntenna.xRot = -0.35F + wiggle;
        this.rightAntenna.xRot = -0.35F - wiggle;

        // Tripod insect scuttle
        for (int i = 0; i < 3; i++) {
            float phase = (i % 2 == 0) ? 0.0F : (float) Math.PI;
            float stride = Mth.cos(limbSwing * 1.3F + phase) * 0.55F * limbSwingAmount;
            float lift = Math.abs(Mth.sin(limbSwing * 1.3F + phase)) * 0.28F * limbSwingAmount;

            this.leftLegs[i].yRot = stride;
            this.leftLegs[i].zRot = 0.45F - lift;

            this.rightLegs[i].yRot = -stride;
            this.rightLegs[i].zRot = -0.45F + lift;
        }
    }
}