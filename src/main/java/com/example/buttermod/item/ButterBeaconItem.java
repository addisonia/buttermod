package com.example.buttermod.item;

import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.util.ButterArmorHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class ButterBeaconItem extends Item {
    private static final int MAX_BURST_TICKS = 80; // 4 seconds of continuous spray
    private static final int COOLDOWN_TICKS = 200; // 10-second cooldown
    private static final double RANGE = 18.0;
    private static final double BEAM_RADIUS = 1.9;

    public ButterBeaconItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_BURST_TICKS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int used = this.getUseDuration(stack, user) - remainingUseDuration;
        Vec3 origin = user.getEyePosition().add(user.getLookAngle().scale(0.8));
        Vec3 dir = user.getLookAngle().normalize();

        for (double dist = 1.2; dist <= RANGE; dist += 1.4) {
            Vec3 p = origin.add(dir.scale(dist));
            double spread = 0.25 + (dist / RANGE) * 0.9;
            serverLevel.sendParticles(ParticleTypes.FALLING_HONEY, p.x, p.y, p.z, 3, spread, spread * 0.7, spread,
                    0.02);
            if (used % 2 == 0 && ((int) dist) % 3 == 0) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 1, spread * 0.4, spread * 0.4,
                        spread * 0.4, 0.01);
            }
        }

        if (used % 6 == 0) {
            level.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.85F, 1.35F);
        }

        // 10 damage/sec -> 5.0 damage every 10 ticks
        if (used % 10 == 0) {
            AABB searchBox = user.getBoundingBox().expandTowards(dir.scale(RANGE)).inflate(BEAM_RADIUS + 1.0);
            List<LivingEntity> candidates = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, searchBox, e -> e != user && e.isAlive());

            for (LivingEntity target : candidates) {
                Vec3 toTarget = target.getBoundingBox().getCenter().subtract(origin);
                double proj = toTarget.dot(dir);
                if (proj < 0.0 || proj > RANGE) {
                    continue;
                }
                Vec3 closest = origin.add(dir.scale(proj));
                double radialSqr = target.getBoundingBox().getCenter().distanceToSqr(closest);
                double allowed = BEAM_RADIUS + target.getBbWidth() * 0.5;
                if (radialSqr <= allowed * allowed) {
                    float dmg = ButterArmorHelper.scaleButterDamage(target, 5.0F);
                    if (user instanceof Player player) {
                        target.hurt(serverLevel.damageSources().playerAttack(player), dmg);
                    } else {
                        target.hurt(serverLevel.damageSources().mobAttack(user), dmg);
                    }
                    if (!ButterArmorHelper.hasFullButterArmor(target)) {
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
                        target.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 80, 0));
                    }
                }
            }

            if (user instanceof Player player && !player.getAbilities().instabuild) {
                EquipmentSlot slot = player.getUsedItemHand() == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND
                        : EquipmentSlot.OFFHAND;
                stack.hurtAndBreak(1, player, slot);
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        applyCooldown(level, livingEntity);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        applyCooldown(level, livingEntity);
        return stack;
    }

    private void applyCooldown(Level level, LivingEntity entity) {
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.7F, 1.15F);
            }
        }
    }
}