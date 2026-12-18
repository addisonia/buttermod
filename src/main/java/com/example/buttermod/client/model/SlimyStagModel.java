package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SlimyStagEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SlimyStagModel extends HierarchicalModel<SlimyStagEntity> {
        public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ButterMod.id("slimy_stag"),
                        "main");

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart saddle;
        private final ModelPart neck;
        private final ModelPart head;
        private final ModelPart tail;
        private final ModelPart frontLeft;
        private final ModelPart frontRight;
        private final ModelPart backLeft;
        private final ModelPart backRight;

        public SlimyStagModel(ModelPart root) {
                this.root = root;
                this.body = root.getChild("body");
                this.saddle = this.body.getChild("saddle");
                this.neck = this.body.getChild("neck");
                this.head = this.neck.getChild("head");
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
                                                .addBox(-5.0F, -5.0F, -10.0F, 10.0F, 9.0F, 20.0F),
                                PartPose.offset(0.0F, 10.0F, 0.0F));

                // Toggleable Greasy Saddle (non-coplanar, zero Z-fighting)
                body.addOrReplaceChild("saddle",
                                CubeListBuilder.create()
                                                .texOffs(0, 64)
                                                .addBox(-5.5F, -5.6F, -5.5F, 11.0F, 5.5F, 11.0F)
                                                .texOffs(48, 64)
                                                .addBox(-4.0F, -7.4F, 3.0F, 8.0F, 2.0F, 2.0F)
                                                .texOffs(48, 72)
                                                .addBox(-3.5F, -7.2F, -5.2F, 7.0F, 1.8F, 1.8F),
                                PartPose.ZERO);

                PartDefinition neck = body.addOrReplaceChild("neck",
                                CubeListBuilder.create()
                                                .texOffs(64, 0)
                                                .addBox(-3.0F, -10.0F, -3.0F, 6.0F, 11.0F, 6.0F),
                                PartPose.offsetAndRotation(0.0F, -3.0F, -8.5F, 0.28F, 0.0F, 0.0F));

                PartDefinition head = neck.addOrReplaceChild("head",
                                CubeListBuilder.create()
                                                .texOffs(64, 20)
                                                .addBox(-3.5F, -4.0F, -6.0F, 7.0F, 6.0F, 7.0F)
                                                .texOffs(96, 20)
                                                .addBox(-2.0F, -1.0F, -10.0F, 4.0F, 3.0F, 4.0F)
                                                .texOffs(96, 0)
                                                .addBox(3.5F, -3.5F, -1.5F, 3.0F, 2.0F, 1.0F)
                                                .texOffs(108, 0)
                                                .addBox(-6.5F, -3.5F, -1.5F, 3.0F, 2.0F, 1.0F),
                                PartPose.offsetAndRotation(0.0F, -9.5F, -1.0F, -0.25F, 0.0F, 0.0F));

                // Branching antlers (become colossal crimson-gold velvet antlers on the 1/100
                // Giant Velvet variant)
                head.addOrReplaceChild("left_antler",
                                CubeListBuilder.create()
                                                .texOffs(96, 30)
                                                .addBox(0.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                                                .texOffs(96, 44)
                                                .addBox(2.0F, -11.0F, -1.0F, 4.0F, 2.0F, 2.0F)
                                                .texOffs(96, 50)
                                                .addBox(4.0F, -15.5F, -1.0F, 2.0F, 5.5F, 2.0F),
                                PartPose.offsetAndRotation(2.0F, -4.0F, -1.5F, -0.15F, 0.0F, 0.25F));

                head.addOrReplaceChild("right_antler",
                                CubeListBuilder.create()
                                                .texOffs(110, 30)
                                                .addBox(-2.0F, -9.0F, -1.0F, 2.0F, 9.0F, 2.0F)
                                                .texOffs(110, 44)
                                                .addBox(-6.0F, -11.0F, -1.0F, 4.0F, 2.0F, 2.0F)
                                                .texOffs(110, 50)
                                                .addBox(-6.0F, -15.5F, -1.0F, 2.0F, 5.5F, 2.0F),
                                PartPose.offsetAndRotation(-2.0F, -4.0F, -1.5F, -0.15F, 0.0F, -0.25F));

                body.addOrReplaceChild("tail",
                                CubeListBuilder.create()
                                                .texOffs(92, 8)
                                                .addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 5.0F),
                                PartPose.offsetAndRotation(0.0F, -2.5F, 10.0F, 0.25F, 0.0F, 0.0F));

                root.addOrReplaceChild("front_left",
                                CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                                PartPose.offset(3.2F, 10.0F, -7.0F));

                root.addOrReplaceChild("front_right",
                                CubeListBuilder.create().texOffs(14, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                                PartPose.offset(-3.2F, 10.0F, -7.0F));

                root.addOrReplaceChild("back_left",
                                CubeListBuilder.create().texOffs(28, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                                PartPose.offset(3.2F, 10.0F, 7.5F));

                root.addOrReplaceChild("back_right",
                                CubeListBuilder.create().texOffs(42, 32).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F),
                                PartPose.offset(-3.2F, 10.0F, 7.5F));

                return LayerDefinition.create(mesh, 128, 128);
        }

        @Override
        public ModelPart root() {
                return this.root;
        }

        @Override
        public void setupAnim(SlimyStagEntity entity, float limbSwing, float limbSwingAmount,
                        float ageInTicks, float netHeadYaw, float headPitch) {
                this.saddle.visible = entity.isSaddled();
                this.head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * ((float) Math.PI / 180.0F);
                this.head.xRot = -0.25F + Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

                float walk = Mth.cos(limbSwing * 0.65F) * 1.15F * limbSwingAmount;
                this.frontLeft.xRot = walk;
                this.backRight.xRot = walk;
                this.frontRight.xRot = -walk;
                this.backLeft.xRot = -walk;
                this.tail.yRot = Mth.sin(ageInTicks * 0.16F) * 0.25F;
        }
}