package com.example.buttermod.item;

import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.util.ModAdvancements;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ButterStickItem extends Item {
    private static final int BUTTERED_TICKS = 600; // 30 seconds

    public ButterStickItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player,
                                                  LivingEntity target, InteractionHand hand) {
        Level level = player.level();
        if (!level.isClientSide) {
            applyButter(level, target, player, stack);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide) {
                applyButter(level, player, player, stack);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        // Normal right-click eats the Stick of Butter!
        return super.use(level, player, hand);
    }

    private void applyButter(Level level, LivingEntity target, Player user, ItemStack stack) {
        target.addEffect(new MobEffectInstance(ModEffects.BUTTERED, BUTTERED_TICKS, 0));
        if (target instanceof ServerPlayer serverPlayer) {
            ModAdvancements.grant(serverPlayer, "butter_me_pls");
        }
        level.playSound(null, target.getX(), target.getY(), target.getZ(),
                SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.PLAYERS,
                1.0F, 1.05F + level.random.nextFloat() * 0.2F);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.FALLING_HONEY,
                    target.getX(),
                    target.getY() + target.getBbHeight() * 0.5,
                    target.getZ(),
                    16,
                    target.getBbWidth() * 0.45,
                    target.getBbHeight() * 0.35,
                    target.getBbWidth() * 0.45,
                    0.05);
        }

        stack.consume(1, user);
    }
}