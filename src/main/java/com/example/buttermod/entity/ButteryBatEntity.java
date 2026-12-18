package com.example.buttermod.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import com.example.buttermod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public class ButteryBatEntity extends Bat {
    public ButteryBatEntity(EntityType<? extends Bat> entityType, Level level) {
        super(entityType, level);
    }

    public static boolean canButterBatSpawn(EntityType<ButteryBatEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return pos.getY() < 56
                && level.isEmptyBlock(pos)
                && level.getFluidState(pos).isEmpty()
                && !level.canSeeSky(pos);
    }

    @Override
    public SoundEvent getAmbientSound() {
        return this.isResting() && this.random.nextInt(4) != 0 ? null : ModSounds.BUTTERY_BAT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.BUTTERY_BAT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BUTTERY_BAT_DEATH;
    }
}