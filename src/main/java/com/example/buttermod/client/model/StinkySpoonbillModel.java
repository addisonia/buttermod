package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.StinkySpoonbillEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class StinkySpoonbillModel extends HierarchicalModel<StinkySpoonbillEntity> {
        public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ButterMod.id("stinky_spoonbill"),
                        "main");

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart neck;
        private final ModelPart head;
        private final ModelPart leftWing;
        private final ModelPart rightWing;
        private final ModelPart leftLeg;
        private final ModelPart rightLeg;

        public StinkySpoonbillModel(ModelPart root) {
                this.root = root;
                this.body = root.getChild("body");
                this.neck = this.body.getChild("neck");
                this.head = this.neck.getChild("head");
                this.leftWing = this.body.getChild("left_wing");
                this.rightWing = this.body.getChild("right_wing");
                this.leftLeg = root.getChild("left_leg");
                this.rightLeg = root.getChild("right_leg");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition mesh = new MeshDefinition();
                PartDefinition root = mesh.getRoot();

                PartDefinition body = root.addOrReplaceChild("body",
                                CubeListBuilder.create()
                                                .texOffs(0, 0)
                                                .addBox(-3.5F, -3.5F, -5.0F, 7.0F, 6.0F, 10.0F),
                                PartPose.offset(0.0F, 13.0F, 0.0F));

                PartDefinition neck = body.addOrReplaceChild("neck",
                                CubeListBuilder.create()
                                                .texOffs(36, 0)
                                                .addBox(-1.5F, -8.0F, -1.5F, 3.0F, 9.0F, 3.0F),
                                PartPose.offset(0.0F, -2.5F, -4.5F));

                // Signature wide flat spoon-shaped bill + swamp plume crest
                neck.addOrReplaceChild("head",
                                CubeListBuilder.create()
                                                .texOffs(0, 18)
                                                .addBox(-2.5F, -3.5F, -4.0F, 5.0F, 4.0F, 5.0F)
                                                .texOffs(22, 18)
                                                .addBox(-1.0F, -1.5F, -10.0F, 2.0F, 1.5F, 6.0F)
                                                .texOffs(40, 18)
                                                .addBox(-2.5F, -1.7F, -14.0F, 5.0F, 1.7F, 4.0F)
                                                .texOffs(0, 29)
                                                .addBox(-1.0F, -5.0F, -1.0F, 2.0F, 2.0F, 4.0F),
                                PartPose.offset(0.0F, -7.5F, -0.5F));

                body.addOrReplaceChild("left_wing",
                                CubeListBuilder.create()
                                                .texOffs(0, 38)
                                                .addBox(0.08F, -2.5F, -4.0F, 1.0F, 5.0F, 8.0F),
                                PartPose.offset(3.5F, -0.5F, 0.5F));

                body.addOrReplaceChild("right_wing",
                                CubeListBuilder.create()
                                                .texOffs(20, 38)
                                                .addBox(-1.08F, -2.5F, -4.0F, 1.0F, 5.0F, 8.0F),
                                PartPose.offset(-3.5F, -0.5F, 0.5F));

                body.addOrReplaceChild("tail",
                                CubeListBuilder.create()
                                                .texOffs(40, 30)
                                                .addBox(-2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 5.0F),
                                PartPose.offsetAndRotation(0.0F, -1.5F, 5.0F, -0.22F, 0.0F, 0.0F));

                // Tall wading stilt legs + webbed swamp feet
                root.addOrReplaceChild("left_leg",
                                CubeListBuilder.create()
                                                .texOffs(40, 40)
                                                .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F)
                                                .texOffs(46, 40)
                                                .addBox(-1.5F, 8.0F, -2.5F, 3.0F, 1.0F, 3.0F),
                                PartPose.offset(1.6F, 15.0F, 0.5F));

                root.addOrReplaceChild("right_leg",
                                CubeListBuilder.create()
                                                .texOffs(40, 52)
                                                .addBox(-0.5F, 0.0F, -0.5F, 1.0F, 9.0F, 1.0F)
                                                .texOffs(46, 52)
                                                .addBox(-1.5F, 8.0F, -2.5F, 3.0F, 1.0F, 3.0F),
                                PartPose.offset(-1.6F, 15.0F, 0.5F));

                return LayerDefinition.create(mesh, 64, 64);
        }

        @Override
        public ModelPart root() {
                return this.root;
        }

        @Override
        public void setupAnim(StinkySpoonbillEntity entity, float limbSwing, float limbSwingAmount,
                        float ageInTicks, float netHeadYaw, float headPitch) {
                this.head.yRot = Mth.clamp(netHeadYaw, -45.0F, 45.0F) * ((float) Math.PI / 180.0F);
                this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * ((float) Math.PI / 180.0F);

                boolean airborne = entity.isFlying() || (!entity.onGround() && !entity.isInWater());
                if (airborne) {
                        // Horizontal soaring heron/spoonbill flight posture
                        this.body.xRot = 0.24F;
                        this.neck.xRot = 0.72F;
                        this.neck.yRot = 0.0F;
                        this.head.xRot = -0.68F;

                        // Trail both long legs straight back behind the body
                        float legSway = Mth.sin(ageInTicks * 0.25F) * 0.06F;
                        this.leftLeg.xRot = 1.48F + legSway;
                        this.rightLeg.xRot = 1.48F - legSway;

                        // Spread wings wide to the sides and flap smoothly
                        float beat = Mth.sin(ageInTicks * 0.42F) * 0.58F;
                        this.leftWing.yScale = 1.85F;
                        this.rightWing.yScale = 1.85F;
                        this.leftWing.zRot = -1.48F + beat;
                        this.rightWing.zRot = 1.48F - beat;
                } else {
                        // Ground wading & spoon-bill dabble posture
                        this.body.xRot = 0.0F;
                        this.neck.xRot = 0.0F;
                        this.neck.yRot = Mth.sin(ageInTicks * 0.14F) * 0.18F;

                        float walk = Mth.cos(limbSwing * 0.75F) * 1.1F * limbSwingAmount;
                        this.leftLeg.xRot = walk;
                        this.rightLeg.xRot = -walk;

                        this.leftWing.yScale = 1.0F;
                        this.rightWing.yScale = 1.0F;
                        this.leftWing.zRot = 0.0F;
                        this.rightWing.zRot = 0.0F;
                }
        }
}