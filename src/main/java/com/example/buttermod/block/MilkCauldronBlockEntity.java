package com.example.buttermod.block;

import com.example.buttermod.registry.ModBlockEntities;
import com.example.buttermod.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class MilkCauldronBlockEntity extends BlockEntity {
    public static final int PROCESS_TICKS = 1200; // 60 seconds (20 ticks/sec)

    private int churnTicks;
    private int spoilTicks;

    public MilkCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MILK_CAULDRON, pos, state);
    }

    public static boolean isInSunlight(Level level, BlockPos pos) {
        // Uses skyDarken instead of isDay() so dimensions with fixed_time still count as sunny
        return level.dimensionType().hasSkyLight()
                && level.getSkyDarken() < 4
                && !level.isRainingAt(pos.above())
                && level.canSeeSky(pos.above());
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MilkCauldronBlockEntity be) {
        if (isInSunlight(level, pos)) {
            be.spoilTicks++;
        } else {
            be.churnTicks++;
        }

        if ((be.churnTicks + be.spoilTicks) % 40 == 0) {
            be.setChanged();
        }

        if (be.spoilTicks >= PROCESS_TICKS) {
            level.setBlockAndUpdate(pos, ModBlocks.SPOILED_MILK_CAULDRON.defaultBlockState());
            level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, 0.8F, 0.8F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.ITEM_SLIME,
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        10, 0.25, 0.05, 0.25, 0.02);
            }
        } else if (be.churnTicks >= PROCESS_TICKS) {
            level.setBlockAndUpdate(pos, ModBlocks.BUTTER_CAULDRON.defaultBlockState());
            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundSource.BLOCKS, 0.9F, 1.0F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.FALLING_NECTAR,
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                        12, 0.25, 0.08, 0.25, 0.02);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ChurnTicks", this.churnTicks);
        tag.putInt("SpoilTicks", this.spoilTicks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.churnTicks = tag.getInt("ChurnTicks");
        this.spoilTicks = tag.getInt("SpoilTicks");
    }
}