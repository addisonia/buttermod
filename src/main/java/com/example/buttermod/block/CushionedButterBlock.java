package com.example.buttermod.block;

import com.example.buttermod.util.ModAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CushionedButterBlock extends Block {
    private final float fallDamageMultiplier;
    private final boolean squishyLanding;

    public CushionedButterBlock(float fallDamageMultiplier, Properties properties) {
        this(fallDamageMultiplier, false, properties);
    }

    public CushionedButterBlock(float fallDamageMultiplier, boolean squishyLanding, Properties properties) {
        super(properties);
        this.fallDamageMultiplier = fallDamageMultiplier;
        this.squishyLanding = squishyLanding;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        if (this.squishyLanding && fallDistance >= 1.0F && !level.isClientSide) {
            float volume = Mth.clamp(0.45F + fallDistance * 0.08F, 0.5F, 1.4F);
            float pitch = Mth.clamp(1.15F - fallDistance * 0.025F, 0.65F, 1.15F)
                    + (level.random.nextFloat() - 0.5F) * 0.12F;
            level.playSound(null, pos, SoundEvents.SLIME_SQUISH, SoundSource.BLOCKS, volume, pitch);
            if (fallDistance >= 3.0F) {
                level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, volume * 0.7F, 0.9F);
            }
            if (fallDistance >= 50.0F && entity instanceof ServerPlayer serverPlayer) {
                ModAdvancements.grant(serverPlayer, "squish");
            }
        }
        entity.causeFallDamage(fallDistance, this.fallDamageMultiplier, level.damageSources().fall());
    }
}