package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.CreamyCoyoteEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class CreamyCoyoteModel extends HierarchicalModel<CreamyCoyoteEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("creamy_coyote"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart frontLeft;
    private final ModelPart frontRight;
    private final ModelPart backLeft;
    private final ModelPart backRight;

    public CreamyCoyoteModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
        this.frontLeft = root.getChild("front_left");
        this.frontRight = root.getChild("front_right");
        this.backLeft = root.getChild("back_left");
        this.backRight = root.getChild("back_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-3.0F, -3.0F, -6.5F, 6.0F, 6.0F, 13.0F),
                PartPose.offset(0.0F, 14.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-3.0F, -3.5F, -5.0F, 6.0F, 5.0F, 5.0F)
                        .texOffs(24, 20)
                        .addBox(-1.5F, -1.0F, -9.0F, 3.0F, 2.5F, 4.0F)
                        .texOffs(24, 28)
                        .addBox(1.5F, -6.5F, -2.5F, 2.0F, 3.5F, 1.0F)
                        .texOffs(32, 28)
                        .addBox(-3.5F, -6.5F, -2.5F, 2.0F, 3.5F, 1.0F),
                PartPose.offset(0.0F, -1.5F, -6.5F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(38, 0)
                        .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 9.0F),
                PartPose.offsetAndRotation(0.0F, -1.0F, 6.5F, -0.45F, 0.0F, 0.0F));

        // Recessed slightly inward from torso walls (x = +/-1.85, y = 16 -> 24) to eliminate Z-fighting
        root.addOrReplaceChild("front_left",
                CubeListBuilder.create().texOffs(0, 34).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(1.85F, 16.0F, -4.5F));

        root.addOrReplaceChild("front_right",
                CubeListBuilder.create().texOffs(10, 34).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(-1.85F, 16.0F, -4.5F));

        root.addOrReplaceChild("back_left",
                CubeListBuilder.create().texOffs(20, 34).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(1.85F, 16.0F, 4.8F));

        root.addOrReplaceChild("back_right",
                CubeListBuilder.create().texOffs(30, 34).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 8.0F, 2.0F),
                PartPose.offset(-1.85F, 16.0F, 4.8F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(CreamyCoyoteEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

        float walk = Mth.cos(limbSwing * 0.75F) * 1.15F * limbSwingAmount;
        this.frontLeft.xRot = walk;
        this.backRight.xRot = walk;
        this.frontRight.xRot = -walk;
        this.backLeft.xRot = -walk;
        this.tail.yRot = Mth.sin(ageInTicks * 0.2F) * 0.28F;
    }
}