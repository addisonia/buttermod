package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.GreasyWormEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GreasyWormModel extends HierarchicalModel<GreasyWormEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("greasy_worm"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart seg1;
    private final ModelPart seg2;
    private final ModelPart seg3;
    private final ModelPart tail;

    public GreasyWormModel(ModelPart root) {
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

        // Lamprey-like circular toothed worm head + 4 fleshy grease-slick rings
        PartDefinition head = root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-5.0F, -9.0F, -8.0F, 10.0F, 9.0F, 8.0F)
                        .texOffs(38, 0)
                        .addBox(-4.0F, -8.0F, -10.0F, 8.0F, 7.0F, 2.0F),
                PartPose.offset(0.0F, 24.0F, -10.0F));

        PartDefinition seg1 = head.addOrReplaceChild("seg1",
                CubeListBuilder.create()
                        .texOffs(0, 20)
                        .addBox(-5.5F, -10.0F, 0.0F, 11.0F, 10.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, -0.5F));

        PartDefinition seg2 = seg1.addOrReplaceChild("seg2",
                CubeListBuilder.create()
                        .texOffs(42, 20)
                        .addBox(-5.0F, -9.0F, 0.0F, 10.0F, 9.0F, 9.0F),
                PartPose.offset(0.0F, 0.0F, 8.0F));

        PartDefinition seg3 = seg2.addOrReplaceChild("seg3",
                CubeListBuilder.create()
                        .texOffs(0, 42)
                        .addBox(-4.0F, -7.5F, 0.0F, 8.0F, 7.5F, 8.0F),
                PartPose.offset(0.0F, 0.0F, 8.0F));

        seg3.addOrReplaceChild("tail",
                CubeListBuilder.create()
                        .texOffs(36, 42)
                        .addBox(-2.5F, -5.0F, 0.0F, 5.0F, 5.0F, 7.0F),
                PartPose.offset(0.0F, 0.0F, 7.5F));

        return LayerDefinition.create(mesh, 128, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(GreasyWormEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        float emerge = entity.getEmergeTicks() / 22.0F;
        // Rears upward as it erupts from underground, then writhes rapidly after prey
        this.head.xRot = -emerge * 1.15F;
        this.head.yRot = Mth.clamp(netHeadYaw, -30.0F, 30.0F) * ((float) Math.PI / 180.0F) * 0.45F;

        float amp = Math.max(0.18F, limbSwingAmount * 0.45F);
        float phase = ageInTicks * 0.32F + limbSwing * 0.9F;
        this.seg1.yRot = Mth.sin(phase) * amp;
        this.seg2.yRot = Mth.sin(phase - 0.9F) * amp * 1.15F;
        this.seg3.yRot = Mth.sin(phase - 1.8F) * amp * 1.3F;
        this.tail.yRot = Mth.sin(phase - 2.7F) * amp * 1.4F;
    }
}