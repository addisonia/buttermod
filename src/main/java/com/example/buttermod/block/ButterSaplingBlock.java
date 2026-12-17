package com.example.buttermod.block;

import com.example.buttermod.ButterMod;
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

public class ButterSaplingBlock extends SaplingBlock {
    public static final ResourceKey<ConfiguredFeature<?, ?>> BUTTER_TREE_KEY =
            ResourceKey.create(Registries.CONFIGURED_FEATURE, ButterMod.id("carboniferous_butter_tree"));

    public static final TreeGrower BUTTER_TREE_GROWER = new TreeGrower(
            "buttermod:butter_tree",
            Optional.empty(),
            Optional.of(BUTTER_TREE_KEY),
            Optional.empty());

    public ButterSaplingBlock(Properties properties) {
        super(BUTTER_TREE_GROWER, properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModTags.Blocks.BUTTER_PLANTABLE) || super.mayPlaceOn(state, level, pos);
    }
}