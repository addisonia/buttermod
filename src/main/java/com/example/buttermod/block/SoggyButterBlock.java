package com.example.buttermod.block;

import com.example.buttermod.util.ModAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SoggyButterBlock extends CushionedButterBlock {
    public SoggyButterBlock(float fallDamageMultiplier, boolean squishyLanding, Properties properties) {
        super(0.0F, squishyLanding, properties);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, direction);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        // Entities pass into and slowly sink through Soggy Butter
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 0.0F, level.damageSources().fall());
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // Reduce ALL (100%) fall damage and play a squishy landing sound when dropping in
        if (entity.fallDistance >= 2.0F && !level.isClientSide) {
            float fall = entity.fallDistance;
            float volume = Mth.clamp(0.45F + fall * 0.07F, 0.5F, 1.35F);
            float pitch = Mth.clamp(1.10F - fall * 0.02F, 0.65F, 1.10F);
            level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, volume, pitch);
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, volume * 0.65F, 0.85F);
            if (fall >= 50.0F && entity instanceof ServerPlayer serverPlayer) {
                ModAdvancements.grant(serverPlayer, "squish");
            }
        }
        entity.resetFallDistance();

        // Slowly sink downward through Soggy Butter while still allowing slow upward climb/jump out
        boolean rising = entity.getDeltaMovement().y > 0.04;
        entity.makeStuckInBlock(state, rising
                ? new Vec3(0.58, 0.28, 0.58)
                : new Vec3(0.58, 0.07, 0.58));
    }
}
