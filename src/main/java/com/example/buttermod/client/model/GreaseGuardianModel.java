package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.GreaseGuardianEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GreaseGuardianModel extends HierarchicalModel<GreaseGuardianEntity> {
        public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ButterMod.id("grease_guardian"),
                        "main");

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart head;
        private final ModelPart tail;
        private final ModelPart leftWingInner;
        private final ModelPart leftWingOuter;
        private final ModelPart rightWingInner;
        private final ModelPart rightWingOuter;
        private final ModelPart leftTalon;
        private final ModelPart rightTalon;

        public GreaseGuardianModel(ModelPart root) {
                this.root = root;
                this.body = root.getChild("body");
                this.head = this.body.getChild("head");
                this.tail = this.body.getChild("tail");
                this.leftWingInner = this.body.getChild("left_wing_inner");
                this.leftWingOuter = this.leftWingInner.getChild("left_wing_outer");
                this.rightWingInner = this.body.getChild("right_wing_inner");
                this.rightWingOuter = this.rightWingInner.getChild("right_wing_outer");
                this.leftTalon = this.body.getChild("left_talon");
                this.rightTalon = this.body.getChild("right_talon");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition mesh = new MeshDefinition();
                PartDefinition root = mesh.getRoot();

                PartDefinition body = root.addOrReplaceChild("body",
                                CubeListBuilder.create()
                                                .texOffs(0, 0)
                                                .addBox(-5.0F, -4.0F, -8.0F, 10.0F, 8.0F, 16.0F),
                                PartPose.offset(0.0F, 16.0F, 0.0F));

                // Crowned raptor skull + fierce hooked beak + swept feather crest
                body.addOrReplaceChild("head",
                                CubeListBuilder.create()
                                                .texOffs(54, 0)
                                                .addBox(-3.5F, -3.5F, -6.0F, 7.0F, 6.0F, 6.0F)
                                                .texOffs(82, 0)
                                                .addBox(-1.5F, -1.5F, -10.5F, 3.0F, 3.0F, 4.5F)
                                                .texOffs(98, 0)
                                                .addBox(-1.0F, 0.5F, -11.5F, 2.0F, 2.5F, 2.0F)
                                                .texOffs(104, 8)
                                                .addBox(-2.5F, -5.5F, -3.0F, 5.0F, 2.5F, 5.0F),
                                PartPose.offset(0.0F, -1.5F, -8.0F));

                body.addOrReplaceChild("tail",
                                CubeListBuilder.create()
                                                .texOffs(54, 14)
                                                .addBox(-5.0F, -1.0F, 0.0F, 10.0F, 2.0F, 11.0F),
                                PartPose.offset(0.0F, -1.5F, 8.0F));

                PartDefinition leftWingInner = body.addOrReplaceChild("left_wing_inner",
                                CubeListBuilder.create()
                                                .texOffs(0, 26)
                                                .addBox(0.0F, -1.0F, -5.0F, 14.0F, 2.0F, 10.0F),
                                PartPose.offset(5.0F, -2.5F, -1.0F));

                leftWingInner.addOrReplaceChild("left_wing_outer",
                                CubeListBuilder.create()
                                                .texOffs(50, 28)
                                                .addBox(0.0F, -1.0F, -4.0F, 12.0F, 2.0F, 8.0F),
                                PartPose.offset(14.0F, 0.0F, 0.5F));

                PartDefinition rightWingInner = body.addOrReplaceChild("right_wing_inner",
                                CubeListBuilder.create()
                                                .texOffs(0, 40)
                                                .addBox(-14.0F, -1.0F, -5.0F, 14.0F, 2.0F, 10.0F),
                                PartPose.offset(-5.0F, -2.5F, -1.0F));

                rightWingInner.addOrReplaceChild("right_wing_outer",
                                CubeListBuilder.create()
                                                .texOffs(50, 40)
                                                .addBox(-12.0F, -1.0F, -4.0F, 12.0F, 2.0F, 8.0F),
                                PartPose.offset(-14.0F, 0.0F, 0.5F));

                // Massive snatching talons that swing straight down when grabbing or carrying
                // prey
                body.addOrReplaceChild("left_talon",
                                CubeListBuilder.create()
                                                .texOffs(94, 28)
                                                .addBox(-1.8F, 0.0F, -2.2F, 3.6F, 5.5F, 4.4F),
                                PartPose.offset(2.8F, 3.5F, 1.5F));

                body.addOrReplaceChild("right_talon",
                                CubeListBuilder.create()
                                                .texOffs(94, 38)
                                                .addBox(-1.8F, 0.0F, -2.2F, 3.6F, 5.5F, 4.4F),
                                PartPose.offset(-2.8F, 3.5F, 1.5F));

                return LayerDefinition.create(mesh, 128, 64);
        }

        @Override
        public ModelPart root() {
                return this.root;
        }

        @Override
        public void setupAnim(GreaseGuardianEntity entity, float limbSwing, float limbSwingAmount,
                        float ageInTicks, float netHeadYaw, float headPitch) {
                this.leftWingInner.xScale = 1.48F;
                this.rightWingInner.xScale = 1.48F;
                this.head.yRot = Mth.clamp(netHeadYaw, -35.0F, 35.0F) * ((float) Math.PI / 180.0F) * 0.5F;
                boolean grabbing = entity.isSwooping() || !entity.getPassengers().isEmpty();

                // Reach talons downward when snatching or carrying prey
                float talonAngle = grabbing ? -0.15F : 0.65F;
                this.leftTalon.xRot = talonAngle;
                this.rightTalon.xRot = talonAngle;

                if (entity.isSwooping()) {
                        this.body.xRot = 0.42F;
                        this.leftWingInner.yRot = -0.45F;
                        this.rightWingInner.yRot = 0.45F;
                        this.leftWingInner.zRot = -0.22F;
                        this.rightWingInner.zRot = 0.22F;
                        this.leftWingOuter.zRot = 0.42F;
                        this.rightWingOuter.zRot = -0.42F;
                        this.tail.xRot = -0.15F;
                } else {
                        float beatRate = entity.getPassengers().isEmpty() ? 0.12F : 0.24F;
                        float beatAmp = entity.getPassengers().isEmpty() ? 0.22F : 0.38F;
                        float beat = Mth.sin(ageInTicks * beatRate);
                        this.body.xRot = entity.getPassengers().isEmpty() ? 0.03F : -0.14F;
                        this.leftWingInner.yRot = -0.05F;
                        this.rightWingInner.yRot = 0.05F;
                        this.leftWingInner.zRot = -0.08F + beat * beatAmp;
                        this.rightWingInner.zRot = 0.08F - beat * beatAmp;
                        this.leftWingOuter.zRot = -0.12F + Mth.sin(ageInTicks * beatRate - 0.55F) * (beatAmp + 0.06F);
                        this.rightWingOuter.zRot = 0.12F - Mth.sin(ageInTicks * beatRate - 0.55F) * (beatAmp + 0.06F);
                        this.tail.xRot = 0.04F;
                }
        }
}