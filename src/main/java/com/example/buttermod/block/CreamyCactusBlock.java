package com.example.buttermod.block;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModTags;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CreamyCactusBlock extends Block {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_15;
    private static final VoxelShape COLLISION_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 15.0, 15.0);
    private static final VoxelShape OUTLINE_SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0);

    public CreamyCactusBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return COLLISION_SHAPE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return OUTLINE_SHAPE;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.canSurvive(level, pos)) {
            level.destroyBlock(pos, true);
        }
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos above = pos.above();
        if (!level.isEmptyBlock(above)) {
            return;
        }
        int height = 1;
        while (level.getBlockState(pos.below(height)).is(this)) {
            height++;
        }
        if (height < 3) {
            int age = state.getValue(AGE);
            if (age == 15) {
                level.setBlockAndUpdate(above, this.defaultBlockState());
                BlockState reset = state.setValue(AGE, 0);
                level.setBlock(pos, reset, 4);
                level.neighborChanged(reset, above, this, pos, false);
            } else {
                level.setBlock(pos, state.setValue(AGE, age + 1), 4);
            }
        }
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            level.scheduleTick(pos, this, 1);
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        for (Direction dir : Direction.Plane.HORIZONTAL) {
            BlockState side = level.getBlockState(pos.relative(dir));
            if (side.isSolid() || !level.getFluidState(pos.relative(dir)).isEmpty()) {
                return false;
            }
        }
        BlockState below = level.getBlockState(pos.below());
        return (below.is(this)
                || below.is(ModBlocks.SALTED_BUTTER)
                || below.is(ModBlocks.HARDENED_SALTED_BUTTER)
                || below.is(ModBlocks.AGED_SALTED_BUTTER)
                || below.is(ModBlocks.HARDENED_BUTTER)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.BUTTER_BLOCK)
                || below.is(ModTags.Blocks.BUTTER_PLANTABLE))
                && level.getFluidState(pos.above()).isEmpty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        // Creamy Cactus NEVER harms players or mobs — it coats them in Buttered
        // instead!
        if (!level.isClientSide && entity instanceof LivingEntity living
                && !ButterArmorHelper.hasFullButterArmor(living)) {
            boolean alreadyButtered = living.hasEffect(ModEffects.BUTTERED);
            living.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 300, 0));
            if (!alreadyButtered || entity.tickCount % 25 == 0) {
                level.playSound(null, living.getX(), living.getY(), living.getZ(),
                        SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.7F, 1.15F);
                if (level instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FALLING_HONEY,
                            living.getX(), living.getY() + 0.7, living.getZ(),
                            6, 0.3, 0.3, 0.3, 0.02);
                }
            }
        }
    }
}