package com.example.buttermod.item;

import com.example.buttermod.entity.CowonculusPartEntity;
import com.example.buttermod.network.CowonculusAtmospherePayload;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.util.ButterWorldData;
import com.example.buttermod.util.ModAdvancements;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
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
    public static final int MAX_USE_TICKS = 240; // 12 seconds of continuous laser fire
    public static final int COOLDOWN_TICKS = 30; // 1.5-second cooldown
    public static final double RANGE = 256.0;
    private static final double BEAM_HIT_RADIUS = 4.2;
    private static final double IMPACT_HIT_RADIUS = 7.5;
    private static final float DAMAGE_PER_TICK_PULSE = 20.0F;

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
            // Punchy plasma ignition blast heard immediately when firing
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.PLASMA_CANNON_START, SoundSource.PLAYERS, 1.8F, 0.95F);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    ModSounds.PLASMA_CANNON_LOOP, SoundSource.PLAYERS, 1.4F, 1.15F);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    public static Vec3 computeBeamEnd(Level level, LivingEntity user, float partialTick) {
        Vec3 eye = user.getEyePosition(partialTick);
        Vec3 maxEnd = eye.add(user.getViewVector(partialTick).normalize().scale(RANGE));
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
        Vec3 origin = user.getEyePosition().add(user.getLookAngle().scale(0.9));
        Vec3 endPos = computeBeamEnd(serverLevel, user, 1.0F);
        Vec3 delta = endPos.subtract(origin);
        double len = delta.length();
        Vec3 dir = len > 0.01 ? delta.normalize() : user.getLookAngle().normalize();

        // Scorching flame/purple energy trail along the beam + wide impact detonation
        // FX
        if (used % 2 == 0) {
            int steps = Math.min(36, Math.max(6, (int) (len / 4.5)));
            for (int i = 1; i <= steps; i++) {
                Vec3 p = origin.add(dir.scale((len * i) / steps));
                serverLevel.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, 0.35, 0.35, 0.35, 0.01);
                if (i % 3 == 0) {
                    serverLevel.sendParticles(ParticleTypes.WITCH, p.x, p.y, p.z, 1, 0.45, 0.45, 0.45, 0.01);
                }
            }
            serverLevel.sendParticles(ParticleTypes.EXPLOSION, endPos.x, endPos.y, endPos.z,
                    2, 1.4, 1.0, 1.4, 0.04);
            serverLevel.sendParticles(ParticleTypes.FLAME, endPos.x, endPos.y, endPos.z,
                    8, 1.8, 0.9, 1.8, 0.09);
        }

        // Continuous plasma beam hum & crackle at both the player and the impact point
        if (used > 0 && used % 5 == 0) {
            float pitch = 1.05F + (serverLevel.random.nextFloat() * 0.14F);
            serverLevel.playSound(null, user.getX(), user.getY(), user.getZ(),
                    ModSounds.PLASMA_CANNON_LOOP, SoundSource.PLAYERS, 1.35F, pitch);
            if (used % 10 == 0) {
                serverLevel.playSound(null, endPos.x, endPos.y, endPos.z,
                        ModSounds.PLASMA_CANNON_LOOP, SoundSource.PLAYERS, 1.5F, 0.78F);
            }
        }

        // High-power wide laser damage pulse every 4 ticks
        if (used % 4 == 0) {
            DamageSource dmgSource = (user instanceof Player p)
                    ? serverLevel.damageSources().playerAttack(p)
                    : serverLevel.damageSources().mobAttack(user);

            AABB searchBox = new AABB(origin, endPos).inflate(IMPACT_HIT_RADIUS + 2.0);
            List<Entity> candidates = serverLevel.getEntities(user, searchBox,
                    e -> e.isAlive() && e.isPickable()
                            && (e instanceof LivingEntity || e instanceof CowonculusPartEntity));

            Set<UUID> rolled = BURST_ROLLED_TARGETS.computeIfAbsent(user.getUUID(), id -> new HashSet<>());
            boolean hitBossPartThisPulse = false;

            for (Entity target : candidates) {
                Vec3 center = target.getBoundingBox().getCenter();
                double impactRadius = IMPACT_HIT_RADIUS + target.getBbWidth() * 0.5;
                boolean nearImpact = center.distanceToSqr(endPos) <= impactRadius * impactRadius;
                boolean inShaft = false;

                if (!nearImpact) {
                    Vec3 toTarget = center.subtract(origin);
                    double proj = toTarget.dot(dir);
                    if (proj >= 0.0 && proj <= len + 2.0) {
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
                    target.hurt(dmgSource, DAMAGE_PER_TICK_PULSE);
                    continue;
                }

                if (target instanceof LivingEntity living) {
                    living.invulnerableTime = 0;
                    living.hurt(dmgSource, DAMAGE_PER_TICK_PULSE);
                    living.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 140, 1));
                    living.igniteForSeconds(4);

                    if (living instanceof ServerPlayer sp) {
                        ServerPlayNetworking.send(sp, new CowonculusAtmospherePayload(
                                CowonculusAtmospherePayload.SKY_NORMAL, 0.0F, 0.9F, 0.68F));
                    }

                    // Exact same status effects and odds as Cowmunculus's butterbeam:
                    // 30% Nausea, 15% Wither, 25% Poison, 10% Heart Disease (+1 level if already
                    // afflicted)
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
                    String roman = switch (rec.heartDiseaseLevel) {
                        case 1 -> "I";
                        case 2 -> "II";
                        case 3 -> "III";
                        case 4 -> "IV";
                        default -> "V";
                    };
                    sp.displayClientMessage(
                            Component.literal("The plasma beam clogged your arteries! Heart Disease progressed to "
                                    + roman + "!"),
                            false);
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
            level.playSound(null, entity.getX(), entity.getY(), entity.getZ(),
                    ModSounds.PLASMA_CANNON_STOP, SoundSource.PLAYERS, 1.2F, 0.85F);
        }
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Fires a massive corrupted butter plasma beam.")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.literal("Hold Right-Click to vaporize everything in its path.")
                .withStyle(ChatFormatting.DARK_PURPLE));
    }
}