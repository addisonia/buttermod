package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBoyEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class ButterBoyModel extends HierarchicalModel<ButterBoyEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(ButterMod.id("butter_boy"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart rightArm;
    private final ModelPart leftArm;
    private final ModelPart rightLeg;
    private final ModelPart leftLeg;

    public ButterBoyModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Chubby kid head + little explorer butter-cap brim
        root.addOrReplaceChild("head",
                CubeListBuilder.create()
                        .texOffs(0, 0)
                        .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F)
                        .texOffs(32, 0)
                        .addBox(-4.5F, -8.5F, -5.5F, 9.0F, 2.0F, 7.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        // Little overall torso + scout backpack
        root.addOrReplaceChild("body",
                CubeListBuilder.create()
                        .texOffs(0, 18)
                        .addBox(-4.0F, 0.0F, -2.0F, 8.0F, 11.0F, 4.0F)
                        .texOffs(26, 18)
                        .addBox(-3.0F, 1.5F, 2.0F, 6.0F, 7.0F, 3.0F),
                PartPose.offset(0.0F, 2.0F, 0.0F));

        root.addOrReplaceChild("right_arm",
                CubeListBuilder.create()
                        .texOffs(0, 36)
                        .addBox(-3.0F, -1.5F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(-4.0F, 3.5F, 0.0F));

        // Left arm clutches a rolled-up golden Buttery Map scroll
        PartDefinition leftArm = root.addOrReplaceChild("left_arm",
                CubeListBuilder.create()
                        .texOffs(14, 36)
                        .addBox(0.0F, -1.5F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.offset(4.0F, 3.5F, 0.0F));

        leftArm.addOrReplaceChild("map_scroll",
                CubeListBuilder.create()
                        .texOffs(44, 18)
                        .addBox(0.5F, 6.5F, -4.5F, 2.0F, 2.0F, 7.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("right_leg",
                CubeListBuilder.create()
                        .texOffs(28, 36)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(-2.0F, 13.0F, 0.0F));

        root.addOrReplaceChild("left_leg",
                CubeListBuilder.create()
                        .texOffs(46, 36)
                        .addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F),
                PartPose.offset(2.0F, 13.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(ButterBoyEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -45.0F, 45.0F) * ((float) Math.PI / 180.0F);
        this.head.xRot = Mth.clamp(headPitch, -30.0F, 30.0F) * ((float) Math.PI / 180.0F);

        float walk = Mth.cos(limbSwing * 0.8F) * 1.1F * limbSwingAmount;
        this.rightLeg.xRot = walk;
        this.leftLeg.xRot = -walk;
        this.rightArm.xRot = -walk * 0.85F;
        // Holds the rolled map forward slightly when eager to trade
        this.leftArm.xRot = entity.hasTraded() ? walk * 0.85F : (-0.55F + walk * 0.25F);
    }
}