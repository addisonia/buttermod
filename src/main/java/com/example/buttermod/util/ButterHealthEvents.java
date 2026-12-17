package com.example.buttermod.util;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBoyEntity;
import com.example.buttermod.entity.GreasyWormEntity;
import com.example.buttermod.entity.MrButtermanEntity;
import com.example.buttermod.registry.ModDimensions;
import com.example.buttermod.registry.ModEffects;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class ButterHealthEvents {
    public static final ResourceKey<DamageType> STROKE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ButterMod.id("stroke"));

    public static void register() {
        // Every tick: keep Heart Disease permanent until death, run 1-minute stroke rolls,
        // spawn Butter Boy on first entry, check "Who's This Guy??", and manage worm revenge respawn.
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            ButterWorldData data = ButterWorldData.get(server);
            int tickCount = server.getTickCount();

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (!player.isAlive()) {
                    continue;
                }

                // 1. Spawn Butter Boy the first time a player enters the Butter Dimension
                if (player.level().dimension().equals(ModDimensions.BUTTER_DIMENSION_KEY)) {
                    if (data.markVisitedButterDimension(player.getUUID())) {
                        spawnButterBoyNear(player.serverLevel(), player.blockPosition());
                    }

                    // 2. "Who's This Guy??" advancement upon finding Mr. Butterman
                    if (tickCount % 15 == 0) {
                        List<MrButtermanEntity> bosses = player.serverLevel().getEntitiesOfClass(
                                MrButtermanEntity.class,
                                player.getBoundingBox().inflate(34.0),
                                MrButtermanEntity::isAlive);
                        if (!bosses.isEmpty()) {
                            ModAdvancements.grant(player, "whos_this_guy");
                        }
                    }
                }

                // 3. Heart Disease I / II / III enforcement & per-minute stroke rolls
                ButterWorldData.PlayerHealthRecord rec = data.getHealth(player.getUUID());
                if (rec.heartDiseaseLevel > 0) {
                    int amp = rec.heartDiseaseLevel - 1;
                    MobEffectInstance existing = player.getEffect(ModEffects.HEART_DISEASE);
                    if (existing == null || existing.getAmplifier() != amp) {
                        player.addEffect(new MobEffectInstance(
                                ModEffects.HEART_DISEASE,
                                MobEffectInstance.INFINITE_DURATION,
                                amp, false, false, true));
                    }

                    // Slowness I for Heart Disease II; Slowness II for Heart Disease III
                    if (rec.heartDiseaseLevel >= 2 && tickCount % 20 == 0) {
                        int slowAmp = rec.heartDiseaseLevel == 2 ? 0 : 1;
                        player.addEffect(new MobEffectInstance(
                                MobEffects.MOVEMENT_SLOWDOWN, 60, slowAmp, true, false, true));
                    }

                    // Roll once every minute (1200 ticks)
                    rec.minuteTickCounter++;
                    if (rec.minuteTickCounter >= 1200) {
                        rec.minuteTickCounter = 0;
                        data.setDirty();
                        performStrokeRolls(player, rec.heartDiseaseLevel);
                    }
                }
            }

            // 4. Check Butter Boy revenge wave: respawn Butter Boy when all worms are killed or all nearby players are dead
            if (data.revengeActive && tickCount % 20 == 0) {
                ServerLevel butterLevel = server.getLevel(ModDimensions.BUTTER_DIMENSION_KEY);
                if (butterLevel != null && data.butterBoyRespawnPos != null) {
                    Iterator<UUID> it = data.activeWorms.iterator();
                    while (it.hasNext()) {
                        Entity e = butterLevel.getEntity(it.next());
                        if (e == null || !e.isAlive()) {
                            it.remove();
                            data.setDirty();
                        }
                    }

                    BlockPos center = data.butterBoyRespawnPos;
                    List<ServerPlayer> aliveNearby = butterLevel.getEntitiesOfClass(
                            ServerPlayer.class,
                            new AABB(center).inflate(64.0),
                            p -> p.isAlive() && !p.isSpectator());

                    if (data.activeWorms.isEmpty() || aliveNearby.isEmpty()) {
                        // Despawn any leftover worms if everyone nearby died
                        for (UUID wId : data.activeWorms) {
                            Entity w = butterLevel.getEntity(wId);
                            if (w instanceof GreasyWormEntity) {
                                w.discard();
                            }
                        }
                        spawnButterBoyNear(butterLevel, center);
                        data.clearButterBoyRevenge();
                        for (ServerPlayer p : butterLevel.players()) {
                            if (p.blockPosition().distSqr(center) <= 96 * 96) {
                                p.displayClientMessage(Component.literal("Butter Boy has returned..."), true);
                            }
                        }
                    }
                }
            }
        });

        // On player death: grant "Cholesterol" if killed by a stroke, and cure Heart Disease upon death
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer player && player.getServer() != null) {
                if (damageSource.is(STROKE_DAMAGE)) {
                    ModAdvancements.grant(player, "cholesterol");
                }
                ButterWorldData data = ButterWorldData.get(player.getServer());
                ButterWorldData.PlayerHealthRecord rec = data.getHealth(player.getUUID());
                rec.heartDiseaseLevel = 0;
                rec.consecutiveButters = 0;
                rec.minuteTickCounter = 0;
                rec.intakeHistory.clear();
                data.setDirty();
            }
        });
    }

    public static void onPlayerEatFood(ServerPlayer player, ItemStack stack) {
        if (player.getServer() == null) {
            return;
        }
        Item item = stack.getItem();
        boolean isButter = isButterFood(item);
        boolean isDeepFried = isDeepFriedFood(item);

        ButterWorldData data = ButterWorldData.get(player.getServer());
        ButterWorldData.PlayerHealthRecord rec = data.getHealth(player.getUUID());
        long now = player.level().getGameTime();

        // 1. Consecutive butter nausea streak (2->30%, 3->50%, 4->70%, 5+->85%)
        if (isButter) {
            rec.consecutiveButters++;
            float nauseaChance = switch (rec.consecutiveButters) {
                case 0, 1 -> 0.0F;
                case 2 -> 0.30F;
                case 3 -> 0.50F;
                case 4 -> 0.70F;
                default -> 0.85F;
            };
            if (nauseaChance > 0.0F && player.getRandom().nextFloat() < nauseaChance) {
                player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0));
            }
        } else {
            rec.consecutiveButters = 0;
        }

        // 2. Heart Disease progression (1 butter = 1 pt; 1 deep fried food = 2 pts)
        int points = isDeepFried ? 2 : (isButter ? 1 : 0);
        if (points > 0) {
            rec.intakeHistory.add(new long[]{now, points});
            int total = rec.totalPoints(now);

            if (rec.heartDiseaseLevel == 0 && total >= 20) {
                // 10 deep fried foods or 20 butters in 2 hours -> Heart Disease I
                rec.heartDiseaseLevel = 1;
                rec.minuteTickCounter = 0;
                rec.intakeHistory.clear();
                player.addEffect(new MobEffectInstance(
                        ModEffects.HEART_DISEASE, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
                ModAdvancements.grant(player, "who_needs_nutrition_anyways");
                player.displayClientMessage(Component.literal("Your arteries tighten... You developed Heart Disease I!"), false);
            } else if (rec.heartDiseaseLevel == 1 && total >= 16) {
                // 8 more deep fried foods (16 pts) in 2 hours -> Heart Disease II
                rec.heartDiseaseLevel = 2;
                rec.intakeHistory.clear();
                player.addEffect(new MobEffectInstance(
                        ModEffects.HEART_DISEASE, MobEffectInstance.INFINITE_DURATION, 1, false, false, true));
                player.displayClientMessage(Component.literal("Your chest aches... Heart Disease progressed to II!"), false);
            } else if (rec.heartDiseaseLevel == 2 && total >= 12) {
                // 6 more deep fried foods (12 pts) in 2 hours -> Heart Disease III
                rec.heartDiseaseLevel = 3;
                rec.intakeHistory.clear();
                player.addEffect(new MobEffectInstance(
                        ModEffects.HEART_DISEASE, MobEffectInstance.INFINITE_DURATION, 2, false, false, true));
                player.displayClientMessage(Component.literal("Critical cholesterol! Heart Disease progressed to III!"), false);
            }
        }

        data.setDirty();
    }

    private static void performStrokeRolls(ServerPlayer player, int level) {
        DamageSource stroke = new DamageSource(
                player.level().registryAccess()
                        .registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(STROKE_DAMAGE));

        // Base Heart Disease I roll: 5% chance every minute for 7 whole hearts (14 dmg)
        if (player.getRandom().nextFloat() < 0.05F) {
            dealStrokeHit(player, stroke, 14.0F);
        }

        if (!player.isAlive()) {
            return;
        }

        // Separate Heart Disease II roll: 5% chance for 5 whole hearts (10 dmg)
        if (level == 2 && player.getRandom().nextFloat() < 0.05F) {
            dealStrokeHit(player, stroke, 10.0F);
        } else if (level >= 3 && player.getRandom().nextFloat() < 0.10F) {
            // Separate Heart Disease III roll: 10% chance for 9 whole hearts (18 dmg)
            dealStrokeHit(player, stroke, 18.0F);
        }
    }

    private static void dealStrokeHit(ServerPlayer player, DamageSource stroke, float damage) {
        player.invulnerableTime = 0;
        player.hurt(stroke, damage);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.4F, 0.75F);
    }

    public static void spawnButterBoyNear(ServerLevel level, BlockPos nearPos) {
        ButterBoyEntity boy = ModEntities.BUTTER_BOY.create(level);
        if (boy == null) {
            return;
        }
        double x = nearPos.getX() + 2.5;
        double y = nearPos.getY() + 0.5;
        double z = nearPos.getZ() + 2.5;
        boy.moveTo(x, y, z, level.random.nextFloat() * 360.0F, 0.0F);
        boy.setPersistenceRequired();
        level.addFreshEntity(boy);
    }

    private static boolean isButterFood(Item item) {
        return item == ModItems.BUTTER_STICK || item == ModItems.BUTTER_BOTTLE;
    }

    private static boolean isDeepFriedFood(Item item) {
        return item == ModItems.DEEP_FRIED_BEEF
                || item == ModItems.DEEP_FRIED_PORKCHOP
                || item == ModItems.DEEP_FRIED_CHICKEN
                || item == ModItems.DEEP_FRIED_MUTTON
                || item == ModItems.DEEP_FRIED_RABBIT
                || item == ModItems.DEEP_FRIED_FISH
                || item == ModItems.DEEP_FRIED_BUTTERFISH;
    }

    private ButterHealthEvents() {}
}