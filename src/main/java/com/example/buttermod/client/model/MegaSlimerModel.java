package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.MegaSlimerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class MegaSlimerModel extends HierarchicalModel<MegaSlimerEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("mega_slimer"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart jaw;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart seg4;
    private final ModelPart tail;

    public MegaSlimerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.jaw = this.head.getChild("jaw");
        this.seg1 = this.head.getChild("seg1");
        this.seg2 = this.seg1.getChild("seg2");
        this.seg3 = this.seg2.getChild("seg3");
        this.seg4 = this.seg3.getChild("seg4");
        this.tail = this.seg4.getChild("tail");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 56 model units long x 2.0 renderer scale = 112 units = exact 7.0 blocks long!
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-6.0F, -8.0F, -10.0F, 12.0F, 7.0F, 10.0F)
                        .texOffs(46, 0)
                        .addBox(3.5F, -13.0F, -8.5F, 2.0F, 5.5F, 2.0F)
                        .texOffs(56, 0)
                        .addBox(-5.5F, -13.0F, -8.5F, 2.0F, 5.5F, 2.0F),
                PartPose.offset(0.0F, 24.0F, -18.0F));

        head.addOrReplaceChild("jaw",
                CubeListBuilder.create()
                        .texOffs(66, 0)
                        .addBox(-5.0F, -2.0F, -9.0F, 10.0F, 2.5F, 9.0F),
                PartPose.offset(0.0F, -0.5F, 0.0F));

        PartDefinition seg1 = head.addOrReplaceChild("seg1",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-6.5F, -9.5F, 0.0F, 13.0F, 9.5F, 11.0F)
                        .texOffs(50, 20)
                        .addBox(-1.0F, -12.5F, 1.0F, 2.0F, 3.5F, 9.0F),
                PartPose.offset(0.0F, 0.0F, -0.5F));

        PartDefinition seg2 = seg1.addOrReplaceChild("seg2",
                CubeListBuilder.create()
                        .texOffs(0, 44)
                        .addBox(-6.0F, -9.0F, 0.0F, 12.0F, 9.0F, 11.0F)
                        .texOffs(48, 44)
                        .addBox(-1.0F, -12.0F, 1.0F, 2.0F, 3.5F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 10.0F));

        PartDefinition seg3 = seg2.addOrReplaceChild("seg3",
                CubeListBuilder.create()
                        .texOffs(0, 68)
                        .addBox(-5.0F, -7.5F, 0.0F, 10.0F, 7.5F, 10.0F)
                        .texOffs(42, 68)
                        .addBox(-1.0F, -10.0F, 1.0F, 2.0F, 3.0F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 10.0F));

        PartDefinition seg4 = seg3.addOrReplaceChild("seg4",
                CubeListBuilder.create()
                        .texOffs(0, 88)
                        .addBox(-4.0F, -6.0F, 0.0F, 8.0F, 6.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 9.0F));

        seg4.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(38, 88)
                        .addBox(-2.5F, -4.0F, 0.0F, 5.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 8.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MegaSlimerEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float amp = Math.max(0.10F, limbSwingAmount * 0.35F);
        float phase = ageInTicks * 0.11F + limbSwing * 0.45F;

        this.head.yRot = Mth.clamp(netHeadYaw, -25.0F, 25.0F) * ((float) Math.PI / 180.0F) * 0.35F;
        this.jaw.xRot = 0.12F + 0.10F * Mth.sin(ageInTicks * 0.15F);
        this.seg1.yRot = Mth.sin(phase) * amp;
        this.seg2.yRot = Mth.sin(phase - 0.85F) * amp * 1.15F;
        this.seg3.yRot = Mth.sin(phase - 1.7F) * amp * 1.25F;
        this.seg4.yRot = Mth.sin(phase - 2.55F) * amp * 1.35F;
        this.tail.yRot = Mth.sin(phase - 3.4F) * amp * 1.45F;
    }
}