package com.example.buttermod.block;

import com.example.buttermod.registry.ModItems;
import com.example.buttermod.util.ModAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HotCreamLiquidBlock extends LiquidBlock {
    private static final int BURN_INTERVAL_TICKS = 400; // 20 seconds = 0.5 hearts
    private static final Map<UUID, long[]> SOAK_TRACKER = new HashMap<>();

    public HotCreamLiquidBlock(FlowingFluid fluid, Properties properties) {
        super(fluid, properties);
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        super.entityInside(state, level, pos, entity);
        if (level.isClientSide) {
            return;
        }

        if (entity instanceof ServerPlayer serverPlayer) {
            ModAdvancements.grant(serverPlayer, "deep_fried");
        }

        // Slowly simmer living entities: half a heart (1.0F) every 20 seconds
        if (entity instanceof LivingEntity living && !living.fireImmune()) {
            boolean skipCreative = living instanceof Player p && (p.isCreative() || p.isSpectator());
            if (!skipCreative) {
                long now = level.getGameTime();
                if (SOAK_TRACKER.size() > 256) {
                    SOAK_TRACKER.entrySet().removeIf(e -> now - e.getValue()[0] > 600);
                }
                long[] track = SOAK_TRACKER.computeIfAbsent(living.getUUID(), id -> new long[] { now - 1, 0 });
                if (now - track[0] > 25) {
                    track[1] = 0; // Reset soak timer after leaving the spring
                }
                if (now > track[0]) {
                    track[0] = now;
                    track[1]++;
                    if (track[1] >= BURN_INTERVAL_TICKS) {
                        track[1] = 0;
                        living.hurt(level.damageSources().hotFloor(), 1.0F);
                        level.playSound(null, living.getX(), living.getY(), living.getZ(),
                                SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.45F, 1.3F);
                        if (level instanceof ServerLevel sl) {
                            sl.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                                    living.getX(), living.getY() + 0.8, living.getZ(),
                                    4, 0.25, 0.2, 0.25, 0.02);
                        }
                    }
                }
            }
            return;
        }

        if (entity instanceof ItemEntity itemEntity && itemEntity.getAge() >= 15) {
            ItemStack rawStack = itemEntity.getItem();
            Item friedItem = getDeepFriedResult(rawStack.getItem());
            if (friedItem != null) {
                ItemStack friedStack = new ItemStack(friedItem, rawStack.getCount());
                itemEntity.setItem(friedStack);
                itemEntity.setDeltaMovement(
                        (level.random.nextDouble() - 0.5) * 0.16,
                        0.32,
                        (level.random.nextDouble() - 0.5) * 0.16);
                level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS,
                        0.75F, 1.35F + level.random.nextFloat() * 0.25F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(
                            ParticleTypes.LARGE_SMOKE,
                            itemEntity.getX(), itemEntity.getY() + 0.25, itemEntity.getZ(),
                            10, 0.25, 0.2, 0.25, 0.03);
                    serverLevel.sendParticles(
                            ParticleTypes.FALLING_HONEY,
                            itemEntity.getX(), itemEntity.getY() + 0.25, itemEntity.getZ(),
                            8, 0.25, 0.2, 0.25, 0.05);
                }
            }
        }
    }

    @Nullable
    private static Item getDeepFriedResult(Item food) {
        if (food == Items.BEEF || food == Items.COOKED_BEEF)
            return ModItems.DEEP_FRIED_BEEF;
        if (food == Items.PORKCHOP || food == Items.COOKED_PORKCHOP)
            return ModItems.DEEP_FRIED_PORKCHOP;
        if (food == Items.CHICKEN || food == Items.COOKED_CHICKEN)
            return ModItems.DEEP_FRIED_CHICKEN;
        if (food == Items.MUTTON || food == Items.COOKED_MUTTON)
            return ModItems.DEEP_FRIED_MUTTON;
        if (food == Items.RABBIT || food == Items.COOKED_RABBIT)
            return ModItems.DEEP_FRIED_RABBIT;
        if (food == Items.COD || food == Items.SALMON || food == Items.COOKED_COD || food == Items.COOKED_SALMON) {
            return ModItems.DEEP_FRIED_FISH;
        }
        if (food == ModItems.RAW_BUTTERFISH)
            return ModItems.DEEP_FRIED_BUTTERFISH;
        return null;
    }
}