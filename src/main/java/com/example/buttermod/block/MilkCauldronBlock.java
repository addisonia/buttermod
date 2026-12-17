package com.example.buttermod.block;

import com.example.buttermod.registry.ModBlockEntities;
import com.example.buttermod.registry.ModCauldronInteractions;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.AbstractCauldronBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class MilkCauldronBlock extends AbstractCauldronBlock implements EntityBlock {
    public static final MapCodec<MilkCauldronBlock> CODEC = simpleCodec(MilkCauldronBlock::new);

    public MilkCauldronBlock(Properties properties) {
        super(properties, ModCauldronInteractions.MILK);
    }

    @Override
    protected MapCodec<MilkCauldronBlock> codec() {
        return CODEC;
    }

    @Override
    protected double getContentHeight(BlockState state) {
        return 0.9375;
    }

    @Override
    public boolean isFull(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return 1;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(Blocks.CAULDRON);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (MilkCauldronBlockEntity.isInSunlight(level, pos) && random.nextInt(14) == 0) {
            level.addParticle(ParticleTypes.SMOKE,
                    pos.getX() + 0.25 + random.nextDouble() * 0.5,
                    pos.getY() + 0.96,
                    pos.getZ() + 0.25 + random.nextDouble() * 0.5,
                    0.0, 0.02, 0.0);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MilkCauldronBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return type == ModBlockEntities.MILK_CAULDRON
                ? (lvl, pos, st, be) -> MilkCauldronBlockEntity.serverTick(
                        lvl, pos, st, (MilkCauldronBlockEntity) be)
                : null;
    }

    public static class Butter extends AbstractCauldronBlock {
        public static final MapCodec<Butter> CODEC = simpleCodec(Butter::new);

        public Butter(Properties properties) {
            super(properties, ModCauldronInteractions.BUTTER);
        }

        @Override
        protected MapCodec<Butter> codec() {
            return CODEC;
        }

        @Override
        protected double getContentHeight(BlockState state) {
            return 0.9375;
        }

        @Override
        public boolean isFull(BlockState state) {
            return true;
        }

        @Override
        protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
            return 3;
        }

        @Override
        public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
            return new ItemStack(Blocks.CAULDRON);
        }
    }

    public static class SpoiledMilk extends AbstractCauldronBlock {
        public static final MapCodec<SpoiledMilk> CODEC = simpleCodec(SpoiledMilk::new);

        public SpoiledMilk(Properties properties) {
            super(properties, ModCauldronInteractions.SPOILED_MILK);
        }

        @Override
        protected MapCodec<SpoiledMilk> codec() {
            return CODEC;
        }

        @Override
        protected double getContentHeight(BlockState state) {
            return 0.9375;
        }

        @Override
        public boolean isFull(BlockState state) {
            return true;
        }

        @Override
        protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
            return 2;
        }

        @Override
        public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
            return new ItemStack(Blocks.CAULDRON);
        }
    }
}