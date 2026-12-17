package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.LardLeechEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LardLeechModel extends HierarchicalModel<LardLeechEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("lard_leech"), "main");

    private final ModelPart root;
    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;

    public LardLeechModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.head = this.body.getChild("head");
        this.tail = this.body.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 10)
                        .addBox(-3.5F, -4.0F, -4.0F, 7.0F, 4.0F, 8.0F),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        body.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.5F, -3.0F, -5.0F, 5.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, -4.0F));

        body.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(32, 0)
                        .addBox(-2.5F, -3.0F, 0.0F, 5.0F, 3.0F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 4.0F));

        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(LardLeechEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        if (entity.isLatched()) {
            // Pulsing, gorging animation while clamped onto a player
            float pulse = Mth.sin(ageInTicks * 0.45F) * 0.16F;
            this.body.xScale = 1.12F + pulse;
            this.body.yScale = 1.12F + pulse;
            this.body.zScale = 0.95F - pulse * 0.5F;
            this.tail.yRot = Mth.sin(ageInTicks * 0.35F) * 0.35F;
            this.head.yRot = 0.0F;
        } else {
            float inch = Mth.sin(limbSwing * 1.1F) * 0.18F * limbSwingAmount;
            this.body.xScale = 1.0F;
            this.body.yScale = 1.0F + Math.max(0.0F, -inch);
            this.body.zScale = 1.0F + inch;
            this.head.yRot = Mth.sin(ageInTicks * 0.25F) * 0.15F;
            this.tail.yRot = Mth.sin(limbSwing * 1.1F - 1.2F) * 0.3F * limbSwingAmount;
        }
    }
}