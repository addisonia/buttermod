package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.block.SummoningStationBlockEntity;
import com.example.buttermod.entity.ButterBearEntity;
import com.example.buttermod.entity.ButterBeaverEntity;
import com.example.buttermod.entity.ButterBoatEntity;
import com.example.buttermod.entity.ButterBouncerEntity;
import com.example.buttermod.entity.ButterBoyEntity;
import com.example.buttermod.entity.ButterBugEntity;
import com.example.buttermod.entity.ButterHogEntity;
import com.example.buttermod.entity.ButterMissileEntity;
import com.example.buttermod.entity.ButterOceanFishEntity;
import com.example.buttermod.entity.ButterSlugEntity;
import com.example.buttermod.entity.ButteragonEntity;
import com.example.buttermod.entity.ButterbeeEntity;
import com.example.buttermod.entity.ButterfishEntity;
import com.example.buttermod.entity.ButteryBatEntity;
import com.example.buttermod.entity.CowonculusEntity;
import com.example.buttermod.entity.CowonculusPartEntity;
import com.example.buttermod.entity.CreamCowEntity;
import com.example.buttermod.entity.CreamCrowEntity;
import com.example.buttermod.entity.CreamyCoyoteEntity;
import com.example.buttermod.entity.CrustyKingEntity;
import com.example.buttermod.entity.FattyFalconEntity;
import com.example.buttermod.entity.GoopyGeckoEntity;
import com.example.buttermod.entity.GreaseGuardianEntity;
import com.example.buttermod.entity.GreasyWormEntity;
import com.example.buttermod.entity.LardLeechEntity;
import com.example.buttermod.entity.MegaSlimerEntity;
import com.example.buttermod.entity.MrButtermanEntity;
import com.example.buttermod.entity.OilyOtterEntity;
import com.example.buttermod.entity.SaltySnakeEntity;
import com.example.buttermod.entity.SlimerEntity;
import com.example.buttermod.entity.SlimyFishEntity;
import com.example.buttermod.entity.SlimyStagEntity;
import com.example.buttermod.entity.SlipperyScorpionEntity;
import com.example.buttermod.entity.SlipperySlothEntity;
import com.example.buttermod.entity.SlipperySpiderEntity;
import com.example.buttermod.entity.StinkySpoonbillEntity;
import com.example.buttermod.entity.ThrownButterballEntity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ModEntities {
        public static final EntityType<ButterbeeEntity> BUTTERBEE = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butterbee"),
                        EntityType.Builder.of(ButterbeeEntity::new, MobCategory.CREATURE)
                                        .sized(0.7F, 0.6F)
                                        .eyeHeight(0.3F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("butterbee").toString()));

        public static final EntityType<CreamCowEntity> CREAM_COW = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("cream_cow"),
                        EntityType.Builder.of(CreamCowEntity::new, MobCategory.CREATURE)
                                        .sized(0.9F, 1.4F)
                                        .eyeHeight(1.3F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("cream_cow").toString()));

        public static final EntityType<ButterSlugEntity> BUTTER_SLUG = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_slug"),
                        EntityType.Builder.of(ButterSlugEntity::new, MobCategory.CREATURE)
                                        .sized(0.65F, 0.35F)
                                        .eyeHeight(0.2F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("butter_slug").toString()));

        public static final EntityType<SlimerEntity> SLIMER = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("slimer"),
                        EntityType.Builder.of(SlimerEntity::new, MobCategory.CREATURE)
                                        .sized(0.85F, 0.52F)
                                        .eyeHeight(0.32F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("slimer").toString()));

        public static final EntityType<MegaSlimerEntity> MEGA_SLIMER = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("mega_slimer"),
                        EntityType.Builder.of(MegaSlimerEntity::new, MobCategory.MONSTER)
                                        .sized(2.2F, 1.4F)
                                        .eyeHeight(0.85F)
                                        .clientTrackingRange(12)
                                        .build(ButterMod.id("mega_slimer").toString()));

        public static final EntityType<ButterfishEntity> BUTTERFISH = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butterfish"),
                        EntityType.Builder.of(ButterfishEntity::new, MobCategory.WATER_AMBIENT)
                                        .sized(0.5F, 0.4F)
                                        .eyeHeight(0.2F)
                                        .clientTrackingRange(6)
                                        .build(ButterMod.id("butterfish").toString()));

        public static final EntityType<ButterOceanFishEntity> BUTTER_OCEAN_FISH = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_ocean_fish"),
                        EntityType.Builder.of(ButterOceanFishEntity::new, MobCategory.WATER_AMBIENT)
                                        .sized(0.75F, 0.45F)
                                        .eyeHeight(0.22F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("butter_ocean_fish").toString()));

        public static final EntityType<ButteragonEntity> BUTTERAGON = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butteragon"),
                        EntityType.Builder.of(ButteragonEntity::new, MobCategory.MONSTER)
                                        .sized(3.8F, 2.3F)
                                        .eyeHeight(1.15F)
                                        .clientTrackingRange(12)
                                        .build(ButterMod.id("butteragon").toString()));

        public static final EntityType<CrustyKingEntity> CRUSTY_KING = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("crusty_king"),
                        EntityType.Builder.of(CrustyKingEntity::new, MobCategory.MONSTER)
                                        .sized(6.5F, 3.6F)
                                        .eyeHeight(1.8F)
                                        .clientTrackingRange(16)
                                        .build(ButterMod.id("crusty_king").toString()));

        public static final EntityType<MrButtermanEntity> MR_BUTTERMAN = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("mr_butterman"),
                        EntityType.Builder.of(MrButtermanEntity::new, MobCategory.MONSTER)
                                        .sized(1.0F, 3.1F)
                                        .eyeHeight(2.65F)
                                        .clientTrackingRange(14)
                                        .build(ButterMod.id("mr_butterman").toString()));

        public static final EntityType<ButterMissileEntity> BUTTER_MISSILE = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_missile"),
                        EntityType.Builder.<ButterMissileEntity>of(ButterMissileEntity::new, MobCategory.MISC)
                                        .sized(0.5F, 0.5F)
                                        .clientTrackingRange(8)
                                        .updateInterval(2)
                                        .build(ButterMod.id("butter_missile").toString()));

        public static final EntityType<ButterBugEntity> BUTTER_BUG = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_bug"),
                        EntityType.Builder.of(ButterBugEntity::new, MobCategory.MONSTER)
                                        .sized(0.75F, 0.45F)
                                        .eyeHeight(0.25F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("butter_bug").toString()));

        public static final EntityType<ButterBoatEntity> BUTTER_BOAT = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_boat"),
                        EntityType.Builder.<ButterBoatEntity>of(ButterBoatEntity::new, MobCategory.MISC)
                                        .sized(1.375F, 0.5625F)
                                        .eyeHeight(0.5625F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("butter_boat").toString()));

        public static final EntityType<CreamCrowEntity> CREAM_CROW = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("cream_crow"),
                        EntityType.Builder.of(CreamCrowEntity::new, MobCategory.CREATURE)
                                        .sized(0.55F, 0.55F)
                                        .eyeHeight(0.45F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("cream_crow").toString()));

        public static final EntityType<FattyFalconEntity> FATTY_FALCON = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("fatty_falcon"),
                        EntityType.Builder.of(FattyFalconEntity::new, MobCategory.AMBIENT)
                                        .sized(1.3F, 0.75F)
                                        .eyeHeight(0.45F)
                                        .clientTrackingRange(12)
                                        .build(ButterMod.id("fatty_falcon").toString()));

        public static final EntityType<ThrownButterballEntity> THROWN_BUTTERBALL = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("thrown_butterball"),
                        EntityType.Builder.<ThrownButterballEntity>of(ThrownButterballEntity::new, MobCategory.MISC)
                                        .sized(0.25F, 0.25F)
                                        .clientTrackingRange(6)
                                        .updateInterval(10)
                                        .build(ButterMod.id("thrown_butterball").toString()));

        public static final EntityType<ButterBoyEntity> BUTTER_BOY = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_boy"),
                        EntityType.Builder.of(ButterBoyEntity::new, MobCategory.CREATURE)
                                        .sized(0.55F, 0.95F)
                                        .eyeHeight(0.8F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("butter_boy").toString()));

        public static final EntityType<GreasyWormEntity> GREASY_WORM = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("greasy_worm"),
                        EntityType.Builder.of(GreasyWormEntity::new, MobCategory.MONSTER)
                                        .sized(1.4F, 1.1F)
                                        .eyeHeight(0.75F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("greasy_worm").toString()));

        public static final EntityType<GreaseGuardianEntity> GREASE_GUARDIAN = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("grease_guardian"),
                        EntityType.Builder.of(GreaseGuardianEntity::new, MobCategory.AMBIENT)
                                        .sized(3.2F, 2.0F)
                                        .eyeHeight(1.1F)
                                        .clientTrackingRange(16)
                                        .build(ButterMod.id("grease_guardian").toString()));

        public static final EntityType<ButterHogEntity> BUTTER_HOG = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_hog"),
                        EntityType.Builder.of(ButterHogEntity::new, MobCategory.CREATURE)
                                        .sized(1.65F, 1.55F)
                                        .eyeHeight(1.15F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("butter_hog").toString()));

        public static final EntityType<LardLeechEntity> LARD_LEECH = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("lard_leech"),
                        EntityType.Builder.of(LardLeechEntity::new, MobCategory.MONSTER)
                                        .sized(0.65F, 0.35F)
                                        .eyeHeight(0.2F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("lard_leech").toString()));

        public static final EntityType<OilyOtterEntity> OILY_OTTER = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("oily_otter"),
                        EntityType.Builder.of(OilyOtterEntity::new, MobCategory.WATER_CREATURE)
                                        .sized(0.75F, 0.55F)
                                        .eyeHeight(0.35F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("oily_otter").toString()));

        public static final EntityType<SlimyStagEntity> SLIMY_STAG = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("slimy_stag"),
                        EntityType.Builder.of(SlimyStagEntity::new, MobCategory.CREATURE)
                                        .sized(1.05F, 1.8F)
                                        .eyeHeight(1.5F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("slimy_stag").toString()));

        public static final EntityType<ButterBouncerEntity> BUTTER_BOUNCER = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_bouncer"),
                        EntityType.Builder.of(ButterBouncerEntity::new, MobCategory.CREATURE)
                                        .sized(0.7F, 0.45F)
                                        .eyeHeight(0.32F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("butter_bouncer").toString()));

        public static final EntityType<SaltySnakeEntity> SALTY_SNAKE = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("salty_snake"),
                        EntityType.Builder.of(SaltySnakeEntity::new, MobCategory.CREATURE)
                                        .sized(0.75F, 0.35F)
                                        .eyeHeight(0.2F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("salty_snake").toString()));

        public static final EntityType<ButterBearEntity> BUTTER_BEAR = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_bear"),
                        EntityType.Builder.of(ButterBearEntity::new, MobCategory.CREATURE)
                                        .sized(2.1F, 2.0F)
                                        .eyeHeight(1.55F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("butter_bear").toString()));

        public static final EntityType<SlipperySlothEntity> SLIPPERY_SLOTH = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("slippery_sloth"),
                        EntityType.Builder.of(SlipperySlothEntity::new, MobCategory.CREATURE)
                                        .sized(0.8F, 0.75F)
                                        .eyeHeight(0.55F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("slippery_sloth").toString()));

        public static final EntityType<CreamyCoyoteEntity> CREAMY_COYOTE = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("creamy_coyote"),
                        EntityType.Builder.of(CreamyCoyoteEntity::new, MobCategory.CREATURE)
                                        .sized(0.7F, 0.9F)
                                        .eyeHeight(0.72F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("creamy_coyote").toString()));

        public static final EntityType<ButteryBatEntity> BUTTERY_BAT = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("buttery_bat"),
                        EntityType.Builder.of(ButteryBatEntity::new, MobCategory.AMBIENT)
                                        .sized(0.5F, 0.9F)
                                        .eyeHeight(0.45F)
                                        .clientTrackingRange(6)
                                        .build(ButterMod.id("buttery_bat").toString()));

        public static final EntityType<SlipperySpiderEntity> SLIPPERY_SPIDER = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("slippery_spider"),
                        EntityType.Builder.of(SlipperySpiderEntity::new, MobCategory.MONSTER)
                                        .sized(1.4F, 0.9F)
                                        .eyeHeight(0.65F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("slippery_spider").toString()));

        public static final EntityType<SlipperyScorpionEntity> SLIPPERY_SCORPION = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("slippery_scorpion"),
                        EntityType.Builder.of(SlipperyScorpionEntity::new, MobCategory.CREATURE)
                                        .sized(0.9F, 0.55F)
                                        .eyeHeight(0.35F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("slippery_scorpion").toString()));

        public static final EntityType<SlimyFishEntity> SLIMY_FISH = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("slimy_fish"),
                        EntityType.Builder.of(SlimyFishEntity::new, MobCategory.WATER_AMBIENT)
                                        .sized(0.6F, 0.4F)
                                        .eyeHeight(0.2F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("slimy_fish").toString()));

        public static final EntityType<StinkySpoonbillEntity> STINKY_SPOONBILL = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("stinky_spoonbill"),
                        EntityType.Builder.of(StinkySpoonbillEntity::new, MobCategory.CREATURE)
                                        .sized(0.75F, 1.55F)
                                        .eyeHeight(1.25F)
                                        .clientTrackingRange(10)
                                        .build(ButterMod.id("stinky_spoonbill").toString()));

        public static final EntityType<ButterBeaverEntity> BUTTER_BEAVER = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("butter_beaver"),
                        EntityType.Builder.of(ButterBeaverEntity::new, MobCategory.CREATURE)
                                        .sized(0.85F, 0.65F)
                                        .eyeHeight(0.45F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("butter_beaver").toString()));

        public static final EntityType<GoopyGeckoEntity> GOOPY_GECKO = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("goopy_gecko"),
                        EntityType.Builder.of(GoopyGeckoEntity::new, MobCategory.CREATURE)
                                        .sized(0.65F, 0.38F)
                                        .eyeHeight(0.24F)
                                        .clientTrackingRange(8)
                                        .build(ButterMod.id("goopy_gecko").toString()));

        public static final BlockEntityType<SummoningStationBlockEntity> SUMMONING_STATION = Registry.register(
                        BuiltInRegistries.BLOCK_ENTITY_TYPE,
                        ButterMod.id("summoning_station"),
                        BlockEntityType.Builder.of(SummoningStationBlockEntity::new, ModBlocks.SUMMONING_STATION)
                                        .build(null));

        public static final EntityType<CowonculusEntity> COWONCULUS = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("cowonculus"),
                        EntityType.Builder.of(CowonculusEntity::new, MobCategory.MONSTER)
                                        .sized(24.0F, 24.0F)
                                        .eyeHeight(122.0F)
                                        .clientTrackingRange(32)
                                        .fireImmune()
                                        .build(ButterMod.id("cowonculus").toString()));

        public static final EntityType<CowonculusPartEntity> COWONCULUS_PART = Registry.register(
                        BuiltInRegistries.ENTITY_TYPE,
                        ButterMod.id("cowonculus_part"),
                        EntityType.Builder.of(CowonculusPartEntity::new, MobCategory.MISC)
                                        .sized(16.0F, 16.0F)
                                        .clientTrackingRange(32)
                                        .fireImmune()
                                        .build(ButterMod.id("cowonculus_part").toString()));

        public static void register() {
                FabricDefaultAttributeRegistry.register(BUTTERBEE, ButterbeeEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(CREAM_COW, CreamCowEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_SLUG, ButterSlugEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(SLIMER, SlimerEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(MEGA_SLIMER, MegaSlimerEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTERFISH, ButterfishEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_OCEAN_FISH, ButterOceanFishEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTERAGON, ButteragonEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(CRUSTY_KING, CrustyKingEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(MR_BUTTERMAN, MrButtermanEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_BUG, ButterBugEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(CREAM_CROW, CreamCrowEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(FATTY_FALCON, FattyFalconEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_BOY, ButterBoyEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(GREASY_WORM, GreasyWormEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(GREASE_GUARDIAN, GreaseGuardianEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_HOG, ButterHogEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(LARD_LEECH, LardLeechEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(OILY_OTTER, OilyOtterEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(SLIMY_STAG, SlimyStagEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_BOUNCER, ButterBouncerEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(SALTY_SNAKE, SaltySnakeEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_BEAR, ButterBearEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(SLIPPERY_SLOTH, SlipperySlothEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(CREAMY_COYOTE, CreamyCoyoteEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTERY_BAT, ButteryBatEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(SLIPPERY_SPIDER, SlipperySpiderEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(SLIPPERY_SCORPION, SlipperyScorpionEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(SLIMY_FISH, SlimyFishEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(STINKY_SPOONBILL, StinkySpoonbillEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(BUTTER_BEAVER, ButterBeaverEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(GOOPY_GECKO, GoopyGeckoEntity.createAttributes());
                FabricDefaultAttributeRegistry.register(COWONCULUS, CowonculusEntity.createAttributes());

                SpawnPlacements.register(
                                GOOPY_GECKO,
                                SpawnPlacementTypes.NO_RESTRICTIONS,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                GoopyGeckoEntity::canGeckoSpawn);

                SpawnPlacements.register(
                                STINKY_SPOONBILL,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                StinkySpoonbillEntity::canSpoonbillSpawn);
                SpawnPlacements.register(
                                BUTTER_BEAVER,
                                SpawnPlacementTypes.NO_RESTRICTIONS,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterBeaverEntity::canBeaverSpawn);

                SpawnPlacements.register(
                                BUTTER_BOUNCER,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterBouncerEntity::canBouncerSpawn);
                SpawnPlacements.register(
                                SALTY_SNAKE,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                SaltySnakeEntity::canSnakeSpawn);
                SpawnPlacements.register(
                                BUTTER_BEAR,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterBearEntity::canBearSpawn);
                SpawnPlacements.register(
                                SLIPPERY_SLOTH,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                SlipperySlothEntity::canSlothSpawn);
                SpawnPlacements.register(
                                CREAMY_COYOTE,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                CreamyCoyoteEntity::canCoyoteSpawn);
                SpawnPlacements.register(
                                BUTTERY_BAT,
                                SpawnPlacementTypes.NO_RESTRICTIONS,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButteryBatEntity::canButterBatSpawn);
                SpawnPlacements.register(
                                SLIPPERY_SPIDER,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                SlipperySpiderEntity::canSlipperySpiderSpawn);
                SpawnPlacements.register(
                                SLIPPERY_SCORPION,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                SlipperyScorpionEntity::canScorpionSpawn);
                SpawnPlacements.register(
                                SLIMY_FISH,
                                SpawnPlacementTypes.IN_WATER,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                SlimyFishEntity::canSlimyFishSpawn);

                SpawnPlacements.register(
                                LARD_LEECH,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                LardLeechEntity::canLeechSpawn);
                SpawnPlacements.register(
                                OILY_OTTER,
                                SpawnPlacementTypes.IN_WATER,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                OilyOtterEntity::canOtterSpawn);
                SpawnPlacements.register(
                                SLIMY_STAG,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                SlimyStagEntity::canStagSpawn);

                SpawnPlacements.register(
                                BUTTER_HOG,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterHogEntity::canHogSpawn);

                SpawnPlacements.register(
                                GREASE_GUARDIAN,
                                SpawnPlacementTypes.NO_RESTRICTIONS,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                GreaseGuardianEntity::canGuardianSpawn);

                SpawnPlacements.register(
                                CREAM_CROW,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                CreamCrowEntity::canCrowSpawn);
                SpawnPlacements.register(
                                FATTY_FALCON,
                                SpawnPlacementTypes.NO_RESTRICTIONS,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                FattyFalconEntity::canFalconSpawn);

                SpawnPlacements.register(
                                BUTTERBEE,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterbeeEntity::canButterSpawn);
                SpawnPlacements.register(
                                CREAM_COW,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                CreamCowEntity::canButterSpawn);
                SpawnPlacements.register(
                                BUTTER_SLUG,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterSlugEntity::canSlugSpawn);
                SpawnPlacements.register(
                                SLIMER,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                SlimerEntity::canSlimerSpawn);
                SpawnPlacements.register(
                                MEGA_SLIMER,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                MegaSlimerEntity::canMegaSlimerSpawn);
                SpawnPlacements.register(
                                BUTTERFISH,
                                SpawnPlacementTypes.IN_WATER,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterfishEntity::canButterfishSpawn);
                SpawnPlacements.register(
                                BUTTER_OCEAN_FISH,
                                SpawnPlacementTypes.IN_WATER,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterOceanFishEntity::canOceanFishSpawn);
                SpawnPlacements.register(
                                BUTTERAGON,
                                SpawnPlacementTypes.IN_WATER,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButteragonEntity::canButteragonSpawn);
                SpawnPlacements.register(
                                CRUSTY_KING,
                                SpawnPlacementTypes.IN_WATER,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                CrustyKingEntity::canCrustyKingSpawn);
                SpawnPlacements.register(
                                BUTTER_BUG,
                                SpawnPlacementTypes.ON_GROUND,
                                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                                ButterBugEntity::canButterBugSpawn);
        }

        private ModEntities() {
        }
}