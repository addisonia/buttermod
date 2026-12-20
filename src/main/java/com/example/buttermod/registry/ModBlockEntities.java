package com.example.buttermod.registry;

import com.example.buttermod.block.SummoningStationBlockEntity;
import com.example.buttermod.ButterMod;
import com.example.buttermod.block.MilkCauldronBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public final class ModBlockEntities {
    public static final BlockEntityType<MilkCauldronBlockEntity> MILK_CAULDRON = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ButterMod.id("milk_cauldron"),
            BlockEntityType.Builder.of(MilkCauldronBlockEntity::new, ModBlocks.MILK_CAULDRON).build(null));

    public static final BlockEntityType<SummoningStationBlockEntity> SUMMONING_STATION = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE,
            ButterMod.id("summoning_station"),
            BlockEntityType.Builder.of(SummoningStationBlockEntity::new, ModBlocks.SUMMONING_STATION).build(null));

    public static void register() {
    }

    private ModBlockEntities() {
    }
}