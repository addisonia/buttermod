package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.GoopyGeckoEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GoopyGeckoModel extends HierarchicalModel<GoopyGeckoEntity> {
        public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ButterMod.id("goopy_gecko"),
                        "main");

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart head;
        private final ModelPart tongue;
        private final ModelPart tail1;
        private final ModelPart tail2;
        private final ModelPart frontLeft;
        private final ModelPart frontRight;
        private final ModelPart backLeft;
        private final ModelPart backRight;

        public GoopyGeckoModel(ModelPart root) {
                this.root = root;
                this.body = root.getChild("body");
                this.head = this.body.getChild("head");
                this.tongue = this.head.getChild("tongue");
                this.tail1 = this.body.getChild("tail1");
                this.tail2 = this.tail1.getChild("tail2");
                this.frontLeft = this.body.getChild("front_left");
                this.frontRight = this.body.getChild("front_right");
                this.backLeft = this.body.getChild("back_left");
                this.backRight = this.body.getChild("back_right");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition mesh = new MeshDefinition();
                PartDefinition root = mesh.getRoot();

                // Low, sleek gecko torso with a goopy butter ridge along its spine
                PartDefinition body = root.addOrReplaceChild("body",
                                CubeListBuilder.create()
                                                .texOffs(0, 0)
                                                .addBox(-2.5F, -2.5F, -4.0F, 5.0F, 3.0F, 8.0F)
                                                .texOffs(36, 12)
                                                .addBox(-1.0F, -3.5F, -3.0F, 2.0F, 1.0F, 6.0F),
                                PartPose.offset(0.0F, 22.0F, 0.0F));

                // Wide gecko head with big bulging glossy eyes
                PartDefinition head = body.addOrReplaceChild("head",
                                CubeListBuilder.create()
                                                .texOffs(28, 0)
                                                .addBox(-2.5F, -2.0F, -4.5F, 5.0F, 3.0F, 5.0F)
                                                .texOffs(48, 0)
                                                .addBox(1.5F, -2.5F, -3.5F, 2.0F, 2.0F, 2.0F)
                                                .texOffs(48, 4)
                                                .addBox(-3.5F, -2.5F, -3.5F, 2.0F, 2.0F, 2.0F),
                                PartPose.offset(0.0F, -1.2F, -4.0F));

                // Animated quick-flicking pink gecko tongue
                head.addOrReplaceChild("tongue",
                                CubeListBuilder.create()
                                                .texOffs(56, 0)
                                                .addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
                                PartPose.offset(0.0F, 0.2F, -4.5F));

                // Plump two-segment swishing gecko tail
                PartDefinition tail1 = body.addOrReplaceChild("tail1",
                                CubeListBuilder.create()
                                                .texOffs(0, 12)
                                                .addBox(-2.0F, -1.2F, 0.0F, 4.0F, 2.0F, 5.0F),
                                PartPose.offset(0.0F, -0.8F, 4.0F));

                tail1.addOrReplaceChild("tail2",
                                CubeListBuilder.create()
                                                .texOffs(20, 12)
                                                .addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F),
                                PartPose.offset(0.0F, 0.0F, 4.8F));

                // Four splayed gecko legs with wide sticky climbing toe pads
                body.addOrReplaceChild("front_left",
                                CubeListBuilder.create()
                                                .texOffs(0, 20)
                                                .addBox(0.0F, -0.5F, -1.0F, 3.0F, 2.0F, 2.0F)
                                                .texOffs(0, 25)
                                                .addBox(2.1F, 1.0F, -1.5F, 2.0F, 1.0F, 3.0F),
                                PartPose.offset(2.55F, 0.0F, -2.5F));

                body.addOrReplaceChild("front_right",
                                CubeListBuilder.create()
                                                .texOffs(12, 20)
                                                .addBox(-3.0F, -0.5F, -1.0F, 3.0F, 2.0F, 2.0F)
                                                .texOffs(12, 25)
                                                .addBox(-4.1F, 1.0F, -1.5F, 2.0F, 1.0F, 3.0F),
                                PartPose.offset(-2.55F, 0.0F, -2.5F));

                body.addOrReplaceChild("back_left",
                                CubeListBuilder.create()
                                                .texOffs(24, 20)
                                                .addBox(0.0F, -0.5F, -1.0F, 3.0F, 2.0F, 2.0F)
                                                .texOffs(24, 25)
                                                .addBox(2.1F, 1.0F, -1.5F, 2.0F, 1.0F, 3.0F),
                                PartPose.offset(2.55F, 0.0F, 2.5F));

                body.addOrReplaceChild("back_right",
                                CubeListBuilder.create()
                                                .texOffs(36, 20)
                                                .addBox(-3.0F, -0.5F, -1.0F, 3.0F, 2.0F, 2.0F)
                                                .texOffs(36, 25)
                                                .addBox(-4.1F, 1.0F, -1.5F, 2.0F, 1.0F, 3.0F),
                                PartPose.offset(-2.55F, 0.0F, 2.5F));

                return LayerDefinition.create(mesh, 64, 32);
        }

        @Override
        public ModelPart root() {
                return this.root;
        }

        @Override
        public void setupAnim(GoopyGeckoEntity entity, float limbSwing, float limbSwingAmount,
                        float ageInTicks, float netHeadYaw, float headPitch) {
                this.head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * ((float) Math.PI / 180.0F);
                this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

                // Tilt flat against tree trunks when climbing
                this.body.xRot = 0.0F;
                float scurry = Mth.sin(limbSwing * 1.4F) * 0.55F * limbSwingAmount;
                if (entity.isClimbing()) {
                        scurry = Mth.sin(ageInTicks * 0.65F) * 0.45F;
                }
                this.frontLeft.yRot = scurry;
                this.backRight.yRot = scurry;
                this.frontRight.yRot = -scurry;
                this.backLeft.yRot = -scurry;

                // Swishing lizard body & tail wave
                this.tail1.yRot = Mth.sin(ageInTicks * 0.18F + limbSwing * 0.8F) * 0.35F;
                this.tail2.yRot = Mth.sin(ageInTicks * 0.18F + limbSwing * 0.8F - 1.1F) * 0.48F;

                // Occasional quick tongue flick
                float cycle = ageInTicks % 95.0F;
                this.tongue.zScale = (cycle < 6.0F) ? Mth.sin((cycle / 6.0F) * (float) Math.PI) : 0.0F;
        }
}