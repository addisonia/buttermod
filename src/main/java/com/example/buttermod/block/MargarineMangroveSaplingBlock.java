package com.example.buttermod.block;

import com.example.buttermod.ButterMod;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public class MargarineMangroveSaplingBlock extends SaplingBlock {
    public static final ResourceKey<ConfiguredFeature<?, ?>> MANGROVE_KEY =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ButterMod.id("margarine_mangrove"));

    public static final TreeGrower MANGROVE_GROWER = new TreeGrower(
            "buttermod:margarine_mangrove",
            Optional.empty(),
            Optional.of(MANGROVE_KEY),
            Optional.empty());

    public MargarineMangroveSaplingBlock(Properties properties) {
        super(MANGROVE_GROWER, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModBlocks.MOLDY_BUTTER)
                || state.is(ModTags.Blocks.BUTTER_PLANTABLE)
                || super.mayPlaceOn(state, level, pos);
    }
}