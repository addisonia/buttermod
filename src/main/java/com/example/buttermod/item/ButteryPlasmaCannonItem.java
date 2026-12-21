package com.example.buttermod.item;

import com.example.buttermod.entity.CowonculusPartEntity;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.util.ButterWorldData;
import com.example.buttermod.util.ModAdvancements;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ButteryPlasmaCannonItem extends Item {
    public static final int CHARGE_TICKS = 15; // 0.75s charge-up
    public static final int FIRE_TICKS = 60; // 3.0s continuous Cowmunculus beam
    public static final int MAX_USE_TICKS = CHARGE_TICKS + FIRE_TICKS;
    public static final int COOLDOWN_TICKS = 120; // 6s cooldown after firing
    public static final double RANGE = 48.0;
    private static final double BEAM_HIT_RADIUS = 2.2;

    // Tracks which targets have already had status effects rolled during a player's
    // current beam burst
    private static final Map<UUID, Set<UUID>> BURST_ROLLED_TARGETS = new HashMap<>();

    public ButteryPlasmaCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_TICKS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            BURST_ROLLED_TARGETS.put(player.getUUID(), new HashSet<>());
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.COWONCULUS_BEAM_CHARGE, SoundSource.PLAYERS, 1.4F, 1.15F);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    public static Vec3 computeBeamEnd(Level level, LivingEntity user) {
        Vec3 eye = user.getEyePosition();
        Vec3 maxEnd = eye.add(user.getLookAngle().scale(RANGE));
        BlockHitResult hit = level.clip(new ClipContext(
                eye, maxEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user));
        return hit.getType() == HitResult.Type.MISS ? maxEnd : hit.getLocation();
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int remainingUseDuration) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        int used = this.getUseDuration(stack, user) - remainingUseDuration;
        Vec3 origin = user.getEyePosition().add(user.getLookAngle().scale(1.0));

        // Charge-up phase (0..14 ticks)
        if (used < CHARGE_TICKS) {
            if (used % 3 == 0) {
                serverLevel.sendParticles(ParticleTypes.GLOW, origin.x, origin.y, origin.z,
                        4, 0.35, 0.35, 0.35, 0.04);
                serverLevel.sendParticles(ParticleTypes.WITCH, origin.x, origin.y, origin.z,
                        2, 0.3, 0.3, 0.3, 0.02);
            }
            return;
        }

        // Firing phase (matches Cowmunculus's molten-butter plasma beam)
        int fireTick = used - CHARGE_TICKS;
        Vec3 endPos = computeBeamEnd(serverLevel, user);
        Vec3 delta = endPos.subtract(origin);
        double len = delta.length();
        Vec3 dir = len > 0.01 ? delta.normalize() : user.getLookAngle().normalize();

        // Scorching flame & purple corruption particles along the beam + impact
        // explosion
        if (fireTick % 2 == 0) {
            int steps = Math.min(24, Math.max(4, (int) (len / 2.2)));
            for (int i = 1; i <= steps; i++) {
                Vec3 p = origin.add(dir.scale((len * i) / steps));
                serverLevel.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, 0.25, 0.25, 0.25, 0.01);
                if (i % 2 == 0) {
                    serverLevel.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 1, 0.35, 0.35, 0.35, 0.01);
                }
            }
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, endPos.x, endPos.y, endPos.z,
                    1, 0.7, 0.7, 0.7, 0.03);
        }

        // Damage pulse every 10 ticks (24.0F = double Butter Beacon damage, same as
        // Cowmunculus!)
        if (fireTick % 10 == 0) {
            serverLevel.playSound(null, user.getX(), user.getY(), user.getZ(),
                    ModSounds.COWONCULUS_BEAM_FIRE, SoundSource.PLAYERS, 1.4F, 0.95F);
            serverLevel.playSound(null, endPos.x, endPos.y, endPos.z,
                    ModSounds.COWONCULUS_BEAM_FIRE, SoundSource.PLAYERS, 1.3F, 0.75F);

            DamageSource dmgSource = (user instanceof Player p)
                    ? serverLevel.damageSources().playerAttack(p)
                    : serverLevel.damageSources().mobAttack(user);

            AABB searchBox = new AABB(origin, endPos).inflate(BEAM_HIT_RADIUS + 4.5);
            List<Entity> candidates = serverLevel.getEntities(user, searchBox,
                    e -> e.isAlive() && e.isPickable()
                            && (e instanceof LivingEntity || e instanceof CowonculusPartEntity));

            Set<UUID> rolled = BURST_ROLLED_TARGETS.computeIfAbsent(user.getUUID(), id -> new HashSet<>());
            boolean hitBossPartThisPulse = false;

            for (Entity target : candidates) {
                Vec3 center = target.getBoundingBox().getCenter();
                boolean nearImpact = center.distanceToSqr(endPos) <= (4.5 + target.getBbWidth() * 0.5)
                        * (4.5 + target.getBbWidth() * 0.5);
                boolean inShaft = false;

                if (!nearImpact) {
                    Vec3 toTarget = center.subtract(origin);
                    double proj = toTarget.dot(dir);
                    if (proj >= 0.0 && proj <= len + 1.5) {
                        Vec3 closest = origin.add(dir.scale(proj));
                        double allowed = BEAM_HIT_RADIUS + target.getBbWidth() * 0.5;
                        inShaft = center.distanceToSqr(closest) <= allowed * allowed;
                    }
                }

                if (!nearImpact && !inShaft) {
                    continue;
                }

                if (target instanceof CowonculusPartEntity) {
                    if (hitBossPartThisPulse)
                        continue;
                    hitBossPartThisPulse = true;
                    target.hurt(dmgSource, 24.0F);
                    continue;
                }

                if (target instanceof LivingEntity living) {
                    living.hurt(dmgSource, 24.0F);
                    living.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 140, 1));
                    living.igniteForSeconds(4);

                    if (rolled.add(living.getUUID())) {
                        rollStatusEffects(serverLevel, living);
                    }
                }
            }
        }
    }

    private static void rollStatusEffects(ServerLevel level, LivingEntity victim) {
        if (level.random.nextFloat() < 0.30F) {
            victim.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 220, 0));
        }
        if (level.random.nextFloat() < 0.15F) {
            victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1));
        }
        if (level.random.nextFloat() < 0.25F) {
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 1));
        }
        if (level.random.nextFloat() < 0.10F) {
            if (victim instanceof ServerPlayer sp && sp.getServer() != null) {
                ButterWorldData data = ButterWorldData.get(sp.getServer());
                ButterWorldData.PlayerHealthRecord rec = data.getHealth(sp.getUUID());
                if (rec.heartDiseaseLevel < 5) {
                    int prev = rec.heartDiseaseLevel;
                    rec.heartDiseaseLevel = prev + 1;
                    rec.intakeHistory.clear();
                    if (prev == 0) {
                        rec.minuteTickCounter = 0;
                        ModAdvancements.grant(sp, "who_needs_nutrition_anyways");
                    }
                    if (rec.heartDiseaseLevel >= 5) {
                        ModAdvancements.grant(sp, "obesity");
                    }
                    data.setDirty();
                }
                int amp = Math.max(0, rec.heartDiseaseLevel - 1);
                sp.addEffect(new MobEffectInstance(
                        ModEffects.HEART_DISEASE, MobEffectInstance.INFINITE_DURATION, amp, false, false, true));
            } else {
                MobEffectInstance cur = victim.getEffect(ModEffects.HEART_DISEASE);
                int nextAmp = cur == null ? 0 : Math.min(4, cur.getAmplifier() + 1);
                victim.addEffect(new MobEffectInstance(ModEffects.HEART_DISEASE, 600, nextAmp));
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        finishBeam(level, livingEntity);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        finishBeam(level, livingEntity);
        return stack;
    }

    private void finishBeam(Level level, LivingEntity entity) {
        if (!level.isClientSide) {
            BURST_ROLLED_TARGETS.remove(entity.getUUID());
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Channels Cowmunculus's corrupted butterbeam.")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Hold Right-Click to charge and vaporize targets.")
                .withStyle(ChatFormatting.DARK_PURPLE));
    }
}