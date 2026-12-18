package com.example.buttermod.entity;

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
}