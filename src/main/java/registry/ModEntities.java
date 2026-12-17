package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterbeeEntity;
import com.example.buttermod.entity.CreamCowEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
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

    public static void register() {
        FabricDefaultAttributeRegistry.register(BUTTERBEE, ButterbeeEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(CREAM_COW, CreamCowEntity.createAttributes());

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
    }

    private ModEntities() {}
}