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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import org.jetbrains.annotations.Nullable;

public class HotCreamLiquidBlock extends LiquidBlock {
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
    private static Item getDeepFriedResult(Item raw) {
        if (raw == Items.BEEF) return ModItems.DEEP_FRIED_BEEF;
        if (raw == Items.PORKCHOP) return ModItems.DEEP_FRIED_PORKCHOP;
        if (raw == Items.CHICKEN) return ModItems.DEEP_FRIED_CHICKEN;
        if (raw == Items.MUTTON) return ModItems.DEEP_FRIED_MUTTON;
        if (raw == Items.RABBIT) return ModItems.DEEP_FRIED_RABBIT;
        if (raw == Items.COD || raw == Items.SALMON) return ModItems.DEEP_FRIED_FISH;
        if (raw == ModItems.RAW_BUTTERFISH) return ModItems.DEEP_FRIED_BUTTERFISH;
        return null;
    }
}