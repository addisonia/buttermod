package com.example.buttermod.fluid;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModFluids;
import com.example.buttermod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public abstract class BoilingButterFluid extends FlowingFluid {
    @Override
    public Fluid getFlowing() {
        return ModFluids.FLOWING_BOILING_BUTTER;
    }

    @Override
    public Fluid getSource() {
        return ModFluids.BOILING_BUTTER;
    }

    @Override
    public Item getBucket() {
        return ModItems.BOILING_BUTTER_BUCKET;
    }

    @Override
    public boolean isSame(Fluid fluid) {
        return fluid == getSource() || fluid == getFlowing();
    }

    @Override
    protected boolean canConvertToSource(Level level) {
        return false;
    }

    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }

    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return 2;
    }

    @Override
    protected int getDropOff(LevelReader level) {
        return 2;
    }

    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos,
                                        Fluid fluid, Direction direction) {
        return direction == Direction.DOWN && !isSame(fluid);
    }

    @Override
    public int getTickDelay(LevelReader level) {
        return 20;
    }

    @Override
    protected float getExplosionResistance() {
        return 100.0F;
    }

    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        return ModBlocks.BOILING_BUTTER.defaultBlockState()
                .setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL_LAVA);
    }

    @Nullable
    @Override
    public ParticleOptions getDripParticle() {
        return ParticleTypes.FALLING_HONEY;
    }

    @Override
    public void animateTick(Level level, BlockPos pos, FluidState state, RandomSource random) {
        BlockPos above = pos.above();
        if (level.getBlockState(above).isAir() && !level.getBlockState(above).isSolidRender(level, above)) {
            if (random.nextInt(10) == 0) {
                level.addParticle(
                        ParticleTypes.BUBBLE_POP,
                        pos.getX() + random.nextDouble(),
                        pos.getY() + 0.94,
                        pos.getZ() + random.nextDouble(),
                        0.0, 0.04, 0.0);
            }
            if (random.nextInt(18) == 0) {
                level.addParticle(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        pos.getX() + random.nextDouble(),
                        pos.getY() + 0.96,
                        pos.getZ() + random.nextDouble(),
                        0.0, 0.045, 0.0);
            }
            if (random.nextInt(26) == 0) {
                level.addParticle(
                        ParticleTypes.FALLING_NECTAR,
                        pos.getX() + random.nextDouble(),
                        pos.getY() + 0.95,
                        pos.getZ() + random.nextDouble(),
                        0.0, 0.03, 0.0);
            }
            if (random.nextInt(95) == 0) {
                level.playLocalSound(
                        pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
                        SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS,
                        0.28F + random.nextFloat() * 0.14F, 1.15F + random.nextFloat() * 0.25F, false);
            }
        }
    }

    public static class Flowing extends BoilingButterFluid {
        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(LEVEL);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }
    }

    public static class Source extends BoilingButterFluid {
        @Override
        public int getAmount(FluidState state) {
            return 8;
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }
    }
}
