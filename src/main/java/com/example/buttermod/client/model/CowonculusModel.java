package com.example.buttermod.client.model;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.CowonculusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class CowonculusModel extends EntityModel<CowonculusEntity> {
        public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(ButterMod.id("cowonculus"),
                        "main");

        private final ModelPart root;
        private final ModelPart body;
        private final ModelPart neck;
        private final ModelPart head;
        private final ModelPart jaw;
        private final ModelPart legFL;
        private final ModelPart legFR;
        private final ModelPart legBL;
        private final ModelPart legBR;
        private final ModelPart tailBase;
        private final ModelPart tailMid;
        private final ModelPart tailTip;

        public CowonculusModel(ModelPart root) {
                this.root = root;
                this.body = root.getChild("body");
                this.neck = root.getChild("neck");
                this.head = this.neck.getChild("head");
                this.jaw = this.head.getChild("jaw");
                this.legFL = root.getChild("leg_fl");
                this.legFR = root.getChild("leg_fr");
                this.legBL = root.getChild("leg_bl");
                this.legBR = root.getChild("leg_br");
                this.tailBase = root.getChild("tail_base");
                this.tailMid = this.tailBase.getChild("tail_mid");
                this.tailTip = this.tailMid.getChild("tail_tip");
        }

        public static LayerDefinition createBodyLayer() {
                MeshDefinition mesh = new MeshDefinition();
                PartDefinition root = mesh.getRoot();

                // ===== BLOATED CORRUPTED TORSO =====
                CubeListBuilder bodyCubes = CubeListBuilder.create()
                                // Core bloated torso
                                .texOffs(0, 0).addBox(-24.0F, -34.0F, -38.0F, 48.0F, 34.0F, 76.0F, CubeDeformation.NONE)
                                // Hunched muscular shoulder & spine ridge
                                .texOffs(0, 114)
                                .addBox(-15.0F, -47.0F, -24.0F, 30.0F, 14.0F, 44.0F, CubeDeformation.NONE)
                                // Sagging rancid-butter underbelly
                                .texOffs(0, 176)
                                .addBox(-19.0F, -2.0F, -26.0F, 38.0F, 12.0F, 52.0F, CubeDeformation.NONE)

                                // Torn open dark crimson-purple flank flesh cavities (left & right)
                                .texOffs(260, 4)
                                .addBox(-26.0F, -27.0F, -20.0F, 4.0F, 20.0F, 46.0F, CubeDeformation.NONE)
                                .texOffs(260, 74)
                                .addBox(22.0F, -27.0F, -20.0F, 4.0F, 20.0F, 46.0F, CubeDeformation.NONE)

                                // Asymmetric bulging violet/pus corruption tumors
                                .texOffs(260, 164)
                                .addBox(18.0F, -42.0F, -14.0F, 16.0F, 18.0F, 20.0F, CubeDeformation.NONE)
                                .texOffs(336, 164)
                                .addBox(-32.0F, -28.0F, 8.0F, 14.0F, 14.0F, 16.0F, CubeDeformation.NONE)
                                .texOffs(260, 206)
                                .addBox(-12.0F, -54.0F, -10.0F, 12.0F, 10.0F, 14.0F, CubeDeformation.NONE)
                                .texOffs(316, 206)
                                .addBox(8.0F, -52.0F, 10.0F, 12.0F, 10.0F, 14.0F, CubeDeformation.NONE)
                                .texOffs(260, 236)
                                .addBox(-28.0F, -38.0F, -28.0F, 12.0F, 12.0F, 12.0F, CubeDeformation.NONE)

                                // Grotesque veiny drooping udder (rear belly) + 6 uneven milk-spraying teats
                                .texOffs(260, 324).addBox(-13.0F, 2.0F, 2.0F, 26.0F, 13.0F, 22.0F, CubeDeformation.NONE)
                                .texOffs(372, 324).addBox(-9.5F, 14.0F, 5.0F, 4.0F, 7.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(372, 324).addBox(5.5F, 14.0F, 5.0F, 4.0F, 7.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(372, 324).addBox(-9.5F, 14.0F, 12.0F, 4.0F, 8.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(372, 324).addBox(5.5F, 14.0F, 12.0F, 4.0F, 7.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(372, 324).addBox(-6.0F, 14.0F, 19.0F, 4.0F, 7.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(372, 324).addBox(2.0F, 14.0F, 19.0F, 4.0F, 8.0F, 4.0F, CubeDeformation.NONE)

                                // Hanging melted-butter stalactites dripping off the belly & flanks
                                .texOffs(12, 468).addBox(-16.0F, 9.0F, 10.0F, 4.0F, 12.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(12, 468).addBox(12.0F, 9.0F, 18.0F, 4.0F, 14.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(12, 468).addBox(-22.0F, -4.0F, -6.0F, 4.0F, 13.0F, 4.0F, CubeDeformation.NONE)
                                .texOffs(12, 468).addBox(20.0F, -2.0F, 4.0F, 4.0F, 11.0F, 4.0F, CubeDeformation.NONE);

                // Exposed yellowed bone ribs jutting out of both flanks (6 pairs)
                for (int r = 0; r < 6; r++) {
                        float rz = -17.0F + r * 8.0F;
                        float rh = (r % 2 == 0) ? 19.0F : 16.0F;
                        bodyCubes.texOffs(426, 8).addBox(-28.0F, -26.0F, rz, 3.0F, rh, 4.0F, CubeDeformation.NONE);
                        bodyCubes.texOffs(426, 8).addBox(25.0F, -26.0F, rz, 3.0F, rh, 4.0F, CubeDeformation.NONE);
                }

                // Jagged protruding spine vertebrae spikes along the back
                for (int s = 0; s < 5; s++) {
                        float sz = -22.0F + s * 11.0F;
                        float sy = (s < 3) ? -57.0F : -45.0F;
                        bodyCubes.texOffs(448, 8).addBox(-3.0F, sy, sz, 6.0F, 11.0F, 7.0F, CubeDeformation.NONE);
                }

                root.addOrReplaceChild("body", bodyCubes, PartPose.offset(0.0F, -8.0F, 0.0F));

                // ===== TWISTED MUSCULAR NECK & DEWLAP =====
                PartDefinition neck = root.addOrReplaceChild("neck",
                                CubeListBuilder.create()
                                                .texOffs(126, 260)
                                                .addBox(-12.0F, -14.0F, -16.0F, 24.0F, 24.0F, 18.0F,
                                                                CubeDeformation.NONE)
                                                // Sagging fleshy dewlap folds beneath throat
                                                .texOffs(126, 306)
                                                .addBox(-6.0F, 8.0F, -14.0F, 12.0F, 16.0F, 14.0F, CubeDeformation.NONE)
                                                // Neck tumor
                                                .texOffs(260, 236).addBox(10.0F, -10.0F, -12.0F, 8.0F, 10.0F, 10.0F,
                                                                CubeDeformation.NONE),
                                PartPose.offset(0.0F, -32.0F, -34.0F));

                // ===== GROTESQUE BOVINE SKULL, BROKEN HORNS, EARS & MULTI-EYES =====
                PartDefinition head = neck.addOrReplaceChild("head",
                                CubeListBuilder.create()
                                                // Core skull (front face painted with glowing crimson corrupted eyes!)
                                                .texOffs(4, 260)
                                                .addBox(-15.0F, -16.0F, -28.0F, 30.0F, 20.0F, 28.0F,
                                                                CubeDeformation.NONE)
                                                // Heavy furrowed brow ridge
                                                .texOffs(4, 312)
                                                .addBox(-16.0F, -18.0F, -29.0F, 32.0F, 6.0F, 10.0F,
                                                                CubeDeformation.NONE)
                                                // Flared cracked cow snout
                                                .texOffs(4, 332)
                                                .addBox(-13.0F, -6.0F, -38.0F, 26.0F, 13.0F, 14.0F,
                                                                CubeDeformation.NONE)
                                                // Ragged drooping asymmetrical cow ears
                                                .texOffs(4, 364)
                                                .addBox(-26.0F, -11.0F, -14.0F, 12.0F, 5.0F, 6.0F, CubeDeformation.NONE)
                                                .texOffs(4, 364)
                                                .addBox(14.0F, -13.0F, -13.0F, 12.0F, 5.0F, 6.0F, CubeDeformation.NONE)
                                                // Bulging skull corruption tumor + extra mutated eye sac
                                                .texOffs(260, 236)
                                                .addBox(-19.0F, -14.0F, -24.0F, 7.0F, 9.0F, 10.0F, CubeDeformation.NONE)
                                                .texOffs(260, 236)
                                                .addBox(12.0F, -21.0F, -20.0F, 8.0F, 8.0F, 8.0F, CubeDeformation.NONE)
                                                // Left crooked swept-forward bone horn (2 segments)
                                                .texOffs(426, 42)
                                                .addBox(-23.0F, -28.0F, -16.0F, 8.0F, 16.0F, 8.0F, CubeDeformation.NONE)
                                                .texOffs(426, 72)
                                                .addBox(-28.0F, -36.0F, -26.0F, 6.0F, 10.0F, 14.0F,
                                                                CubeDeformation.NONE)
                                                // Right jagged bifurcated horn
                                                .texOffs(426, 42)
                                                .addBox(15.0F, -30.0F, -15.0F, 8.0F, 18.0F, 8.0F, CubeDeformation.NONE)
                                                .texOffs(426, 72)
                                                .addBox(20.0F, -40.0F, -22.0F, 6.0F, 12.0F, 11.0F, CubeDeformation.NONE)
                                                .texOffs(462, 42)
                                                .addBox(21.0F, -28.0F, -10.0F, 6.0F, 6.0F, 10.0F, CubeDeformation.NONE)
                                                // Jagged upper fangs
                                                .texOffs(426, 104)
                                                .addBox(-11.0F, 6.0F, -36.0F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE)
                                                .texOffs(426, 104)
                                                .addBox(-4.0F, 6.0F, -37.0F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE)
                                                .texOffs(426, 104)
                                                .addBox(2.0F, 6.0F, -37.0F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE)
                                                .texOffs(426, 104)
                                                .addBox(8.0F, 6.0F, -36.0F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE),
                                PartPose.offset(0.0F, -2.0F, -12.0F));

                // ===== UNHINGED GAPING LOWER JAW WITH CROOKED TEETH & LOLLING TONGUE =====
                head.addOrReplaceChild("jaw",
                                CubeListBuilder.create()
                                                .texOffs(4, 424)
                                                .addBox(-13.0F, 0.0F, -34.0F, 26.0F, 9.0F, 28.0F, CubeDeformation.NONE)
                                                // Swollen lolling purple-pink tongue
                                                .texOffs(260, 372)
                                                .addBox(-6.0F, -3.0F, -39.0F, 12.0F, 4.0F, 22.0F, CubeDeformation.NONE)
                                                // Lower jagged teeth
                                                .texOffs(426, 104)
                                                .addBox(-10.0F, -4.0F, -32.0F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE)
                                                .texOffs(426, 104)
                                                .addBox(-3.0F, -5.0F, -33.0F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE)
                                                .texOffs(426, 104)
                                                .addBox(3.0F, -4.0F, -33.0F, 3.0F, 4.0F, 3.0F, CubeDeformation.NONE)
                                                .texOffs(426, 104)
                                                .addBox(8.0F, -5.0F, -32.0F, 3.0F, 5.0F, 3.0F, CubeDeformation.NONE),
                                PartPose.offset(0.0F, 5.0F, -2.0F));

                // ===== FOUR ARTICULATED PILLAR LEGS WITH GNARLED KNEES & SPLIT CLOVEN HOOVES
                // =====
                CubeListBuilder legBuilder = CubeListBuilder.create()
                                // Muscular upper haunch/thigh
                                .texOffs(154, 114).addBox(-8.0F, 0.0F, -8.0F, 16.0F, 16.0F, 16.0F, CubeDeformation.NONE)
                                // Gnarled swollen knee joint
                                .texOffs(154, 150).addBox(-9.0F, 14.0F, -9.0F, 18.0F, 8.0F, 18.0F, CubeDeformation.NONE)
                                // Tapering lower shin
                                .texOffs(190, 180)
                                .addBox(-6.0F, 21.0F, -6.0F, 12.0F, 11.0F, 12.0F, CubeDeformation.NONE)
                                // Split cloven colossal hooves (left & right dark keratin toes)
                                .texOffs(424, 330).addBox(-8.5F, 28.0F, -9.0F, 7.0F, 7.0F, 14.0F, CubeDeformation.NONE)
                                .texOffs(424, 330).addBox(1.5F, 28.0F, -9.0F, 7.0F, 7.0F, 14.0F, CubeDeformation.NONE)
                                // Dripping knee boil
                                .texOffs(260, 236).addBox(6.0F, 15.0F, -4.0F, 5.0F, 6.0F, 6.0F, CubeDeformation.NONE);

                root.addOrReplaceChild("leg_fl", legBuilder, PartPose.offset(-20.0F, -11.0F, -28.0F));
                root.addOrReplaceChild("leg_fr", legBuilder, PartPose.offset(20.0F, -11.0F, -28.0F));
                root.addOrReplaceChild("leg_bl", legBuilder, PartPose.offset(-20.0F, -11.0F, 28.0F));
                root.addOrReplaceChild("leg_br", legBuilder, PartPose.offset(20.0F, -11.0F, 28.0F));

                // ===== 3-SEGMENT BARBED WHIP TAIL WITH BONE-BUTTER MACE TIP =====
                PartDefinition tailBase = root.addOrReplaceChild("tail_base",
                                CubeListBuilder.create()
                                                .texOffs(120, 424)
                                                .addBox(-5.0F, -5.0F, 0.0F, 10.0F, 10.0F, 20.0F, CubeDeformation.NONE)
                                                .texOffs(448, 8)
                                                .addBox(-2.0F, -10.0F, 7.0F, 4.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                                PartPose.offset(0.0F, -26.0F, 36.0F));

                PartDefinition tailMid = tailBase.addOrReplaceChild("tail_mid",
                                CubeListBuilder.create()
                                                .texOffs(182, 424)
                                                .addBox(-4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 18.0F, CubeDeformation.NONE)
                                                .texOffs(448, 8)
                                                .addBox(-2.0F, -9.0F, 6.0F, 4.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                                PartPose.offset(0.0F, 0.0F, 18.0F));

                tailMid.addOrReplaceChild("tail_tip",
                                CubeListBuilder.create()
                                                // Heavy spiked bone-and-rancid-butter mace club
                                                .texOffs(120, 456)
                                                .addBox(-7.0F, -7.0F, 0.0F, 14.0F, 14.0F, 18.0F, CubeDeformation.NONE)
                                                .texOffs(424, 364)
                                                .addBox(-12.0F, -2.0F, 4.0F, 24.0F, 4.0F, 4.0F, CubeDeformation.NONE)
                                                .texOffs(424, 364)
                                                .addBox(-2.0F, -12.0F, 6.0F, 4.0F, 24.0F, 4.0F, CubeDeformation.NONE)
                                                .texOffs(424, 364)
                                                .addBox(-11.0F, -2.0F, 12.0F, 22.0F, 4.0F, 4.0F, CubeDeformation.NONE),
                                PartPose.offset(0.0F, 0.0F, 16.0F));

                return LayerDefinition.create(mesh, 512, 512);
        }

        @Override
        public void setupAnim(CowonculusEntity entity, float limbSwing, float limbSwingAmount,
                        float ageInTicks, float netHeadYaw, float headPitch) {
                float rear = entity.getRearProgress(0.0F);
                float phase = entity.getWalkPhase();
                float swing = Mth.sin(phase) * 0.40F * (1.0F - Mth.clamp(rear, 0.0F, 1.0F));

                if (rear > 0.02F) {
                        float rearRad = rear * CowonculusEntity.MAX_REAR_DEGREES * ((float) Math.PI / 180.0F);
                        float paw = Mth.sin(ageInTicks * 0.45F) * 0.22F * rear;
                        this.legBL.xRot = -rearRad * 0.85F;
                        this.legBR.xRot = -rearRad * 0.85F;
                        this.legFL.xRot = -0.65F * rear + paw;
                        this.legFR.xRot = -0.65F * rear - paw;
                } else {
                        this.legFL.xRot = swing;
                        this.legBR.xRot = swing;
                        this.legFR.xRot = -swing;
                        this.legBL.xRot = -swing;
                }

                // Sneeze head pitch: rear head back & shiver while inhaling, then whip
                // violently forward
                float sneezePitch = 0.0F;
                float sneezeJitter = 0.0F;
                int snt = entity.getSneezeTicks();
                if (snt > CowonculusEntity.SNEEZE_BURST_TICK) {
                        float p = (float) (CowonculusEntity.SNEEZE_TOTAL_TICKS - snt)
                                        / (float) (CowonculusEntity.SNEEZE_TOTAL_TICKS
                                                        - CowonculusEntity.SNEEZE_BURST_TICK);
                        sneezePitch = -0.58F * p;
                        sneezeJitter = Mth.sin(ageInTicks * 2.2F) * 0.06F * p;
                } else if (snt > 0) {
                        float p = (float) snt / (float) CowonculusEntity.SNEEZE_BURST_TICK;
                        sneezePitch = 0.65F * p;
                }

                this.body.zRot = Mth.sin(phase) * 0.045F * (1.0F - Mth.clamp(rear, 0.0F, 1.0F));
                this.neck.xRot = 0.06F + Mth.sin(ageInTicks * 0.05F) * 0.04F - rear * 0.35F + sneezePitch * 0.45F;
                this.head.xRot = Mth.sin(ageInTicks * 0.06F) * 0.05F - rear * 0.25F + sneezePitch;
                this.head.yRot = Mth.clamp(netHeadYaw, -35.0F, 35.0F) * ((float) Math.PI / 180.0F) + sneezeJitter;

                float jawOpen = 0.12F + Mth.sin(ageInTicks * 0.08F) * 0.06F;
                if (entity.getBeamTicks() > 0) {
                        jawOpen = 0.82F;
                } else if (entity.getSonarTicks() > 0) {
                        jawOpen = 0.68F;
                } else if (snt > 0 && snt <= CowonculusEntity.SNEEZE_BURST_TICK) {
                        jawOpen = 0.85F;
                } else if (snt > CowonculusEntity.SNEEZE_BURST_TICK) {
                        jawOpen = 0.35F;
                } else if (rear > 0.15F) {
                        jawOpen = 0.76F * Mth.clamp(rear, 0.0F, 1.0F);
                }
                this.jaw.xRot = jawOpen;

                int tt = entity.getTailTicks();
                if (tt > 0) {
                        float whip = Mth.sin(((float) tt / 30.0F) * (float) Math.PI * 2.0F);
                        this.tailBase.yRot = whip * 0.95F;
                        this.tailMid.yRot = whip * 0.85F;
                        this.tailTip.yRot = whip * 0.75F;
                        this.tailBase.xRot = -0.15F;
                } else {
                        this.tailBase.yRot = Mth.sin(ageInTicks * 0.07F) * 0.25F;
                        this.tailMid.yRot = Mth.sin(ageInTicks * 0.07F - 0.7F) * 0.30F;
                        this.tailTip.yRot = Mth.sin(ageInTicks * 0.07F - 1.4F) * 0.35F;
                        this.tailBase.xRot = -0.40F - rear * 0.35F;
                }
        }

        @Override
        public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight,
                        int packedOverlay, int color) {
                this.root.render(poseStack, buffer, packedLight, packedOverlay, color);
        }
}