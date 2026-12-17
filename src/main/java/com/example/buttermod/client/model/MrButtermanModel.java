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
    private final ModelPart body;
    private final ModelPart leftArm;
    private final ModelPart rightArm;
    private final ModelPart orbitRing;
    private final ModelPart[] orbitSticks;

    public MrButtermanModel(ModelPart root) {
        this.root = root;
        this.body = root.getChild("body");
        this.leftArm = this.body.getChild("left_arm");
        this.rightArm = this.body.getChild("right_arm");
        this.orbitRing = this.body.getChild("orbit_ring");
        this.orbitSticks = new ModelPart[] {
                this.orbitRing.getChild("orbit_0"),
                this.orbitRing.getChild("orbit_1"),
                this.orbitRing.getChild("orbit_2"),
                this.orbitRing.getChild("orbit_3")
        };
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Towering rectangular slab-of-butter body + top hat + mustache + bowtie + melting lower drip
        PartDefinition body = root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-7.0F, -14.0F, -5.0F, 14.0F, 22.0F, 10.0F)
                        .texOffs(50, 0)
                        .addBox(-5.0F, -5.0F, -6.5F, 10.0F, 2.0F, 2.0F)
                        .texOffs(86, 20)
                        .addBox(-3.0F, 1.0F, -6.0F, 6.0F, 3.0F, 2.0F)
                        .texOffs(0, 34)
                        .addBox(-9.0F, -16.0F, -7.0F, 18.0F, 2.0F, 14.0F)
                        .texOffs(0, 52)
                        .addBox(-6.0F, -26.0F, -5.0F, 12.0F, 10.0F, 10.0F)
                        .texOffs(50, 52)
                        .addBox(-5.0F, 8.0F, -3.0F, 10.0F, 6.0F, 6.0F),
                PartPose.offset(0.0F, 4.0F, 0.0F));

        // Detached floating butter-stick arms
        body.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(50, 8)
                        .addBox(0.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(9.0F, -6.0F, 0.0F));

        body.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(68, 8)
                        .addBox(-4.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F),
                PartPose.offset(-9.0F, -6.0F, 0.0F));

        // Orbiting halo of 4 floating butter missiles
        PartDefinition orbitRing = body.addOrReplaceChild("orbit_ring",
                CubeListBuilder.create(),
                PartPose.offset(0.0F, -2.0F, 0.0F));

        float radius = 15.0F;
        for (int i = 0; i < 4; i++) {
            float angle = i * ((float) Math.PI / 2.0F);
            orbitRing.addOrReplaceChild("orbit_" + i,
                    CubeListBuilder.create()
                            .texOffs(86, 8)
                            .addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                    PartPose.offset(Mth.cos(angle) * radius, 0.0F, Mth.sin(angle) * radius));
        }

        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(MrButtermanEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // Regal hovering bob & slight tilt toward target
        this.body.y = 4.0F + Mth.sin(ageInTicks * 0.12F) * 2.2F;
        this.body.xRot = Mth.clamp(headPitch, -20.0F, 20.0F) * ((float) Math.PI / 180.0F) * 0.35F;

        float armWave = Mth.cos(ageInTicks * 0.16F) * 0.25F;
        this.leftArm.xRot = -0.55F + armWave;
        this.leftArm.zRot = -0.18F - armWave * 0.4F;
        this.rightArm.xRot = -0.55F - armWave;
        this.rightArm.zRot = 0.18F + armWave * 0.4F;

        this.orbitRing.yRot = ageInTicks * 0.11F;
        for (int i = 0; i < this.orbitSticks.length; i++) {
            this.orbitSticks[i].y = Mth.sin(ageInTicks * 0.18F + i * 1.57F) * 3.0F;
            this.orbitSticks[i].zRot = Mth.cos(ageInTicks * 0.12F + i) * 0.25F;
        }
    }
}