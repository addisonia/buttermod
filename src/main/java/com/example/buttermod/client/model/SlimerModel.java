package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SlimerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SlimerModel extends HierarchicalModel<SlimerEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("slimer"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart tail;

    public SlimerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.seg1 = this.head.getChild("seg1");
        this.seg2 = this.seg1.getChild("seg2");
        this.seg3 = this.seg2.getChild("seg3");
        this.tail = this.seg3.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Banana-slug / land-eel head with twin sensory eyestalks (total length ~30 units = ~1.8 blocks)
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-2.5F, -4.0F, -6.0F, 5.0F, 4.0F, 6.0F)
                        .texOffs(24, 0)
                        .addBox(1.2F, -6.5F, -5.0F, 1.0F, 3.0F, 1.0F)
                        .texOffs(30, 0)
                        .addBox(-2.2F, -6.5F, -5.0F, 1.0F, 3.0F, 1.0F),
                PartPose.offset(0.0F, 24.0F, -9.0F));

        PartDefinition seg1 = head.addOrReplaceChild("seg1",
                CubeListBuilder.create()
                        .texOffs(0, 12)
                        .addBox(-3.0F, -5.0F, 0.0F, 6.0F, 5.0F, 7.0F)
                        .texOffs(28, 12)
                        .addBox(-0.5F, -6.5F, 0.5F, 1.0F, 2.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        PartDefinition seg2 = seg1.addOrReplaceChild("seg2",
                CubeListBuilder.create()
                        .texOffs(0, 26)
                        .addBox(-2.5F, -4.5F, 0.0F, 5.0F, 4.5F, 7.0F)
                        .texOffs(26, 26)
                        .addBox(-0.5F, -6.0F, 0.5F, 1.0F, 2.0F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 6.5F));

        PartDefinition seg3 = seg2.addOrReplaceChild("seg3",
                CubeListBuilder.create()
                        .texOffs(0, 40)
                        .addBox(-2.0F, -3.5F, 0.0F, 4.0F, 3.5F, 6.0F),
                PartPose.offset(0.0F, 0.0F, 6.5F));

        seg3.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(22, 40)
                        .addBox(-1.5F, -2.5F, 0.0F, 3.0F, 2.5F, 5.0F),
                PartPose.offset(0.0F, 0.0F, 5.5F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(SlimerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float slitherAmp = Math.max(0.14F, limbSwingAmount * 0.45F);
        float phase = ageInTicks * 0.22F + limbSwing * 0.85F;

        this.head.yRot = Mth.clamp(netHeadYaw, -30.0F, 30.0F) * ((float) Math.PI / 180.0F) * 0.4F;
        this.seg1.yRot = Mth.sin(phase) * slitherAmp;
        this.seg2.yRot = Mth.sin(phase - 1.0F) * slitherAmp * 1.15F;
        this.seg3.yRot = Mth.sin(phase - 2.0F) * slitherAmp * 1.25F;
        this.tail.yRot = Mth.sin(phase - 3.0F) * slitherAmp * 1.35F;
    }
}