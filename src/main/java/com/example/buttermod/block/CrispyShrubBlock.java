package com.example.buttermod.block;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CrispyShrubBlock extends BushBlock {
    public static final MapCodec<CrispyShrubBlock> CODEC = simpleCodec(CrispyShrubBlock::new);
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);

    public CrispyShrubBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(ModBlocks.SALTED_BUTTER)
                || state.is(ModBlocks.HARDENED_SALTED_BUTTER)
                || state.is(ModBlocks.AGED_SALTED_BUTTER)
                || state.is(ModBlocks.HARDENED_BUTTER)
                || state.is(ModBlocks.SOFT_BUTTER)
                || state.is(ModBlocks.CRACKED_BUTTER)
                || state.is(ModBlocks.BUTTER_BLOCK)
                || state.is(ModTags.Blocks.BUTTER_PLANTABLE)
                || super.mayPlaceOn(state, level, pos);
    }
}