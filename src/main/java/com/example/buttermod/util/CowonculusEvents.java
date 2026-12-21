package com.example.buttermod.util;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.ButterBoyEntity;
import com.example.buttermod.entity.CowonculusEntity;
import com.example.buttermod.entity.CrustyKingEntity;
import com.example.buttermod.entity.MegaSlimerEntity;
import com.example.buttermod.entity.MrButtermanEntity;
import com.example.buttermod.entity.OilyOtterEntity;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public final class CowonculusEvents {
    public static final ResourceKey<DamageType> STOMP_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ButterMod.id("cowonculus_stomp"));
    public static final ResourceKey<DamageType> BEAM_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE,
            ButterMod.id("cowonculus_beam"));

    private static final List<PendingButterboyCall> PENDING_CALLS = new ArrayList<>();

    private static class PendingButterboyCall {
        final UUID killerUuid;
        final ResourceKey<Level> dimension;
        int ticksRemaining = 400; // 20 seconds until "The Butterboy calls..."
        boolean firstMessageSent = false;

        PendingButterboyCall(UUID killerUuid, ResourceKey<Level> dimension) {
            this.killerUuid = killerUuid;
            this.dimension = dimension;
        }
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity.level() instanceof ServerLevel serverLevel)) {
                return;
            }

            // 1. Crusty King -> Decaying Heart
            if (entity instanceof CrustyKingEntity) {
                dropItem(serverLevel, entity, new ItemStack(ModItems.DECAYING_HEART));
            }

            // 2. Mega Slimer -> Synthetic Slime
            if (entity instanceof MegaSlimerEntity) {
                dropItem(serverLevel, entity, new ItemStack(ModItems.SYNTHETIC_SLIME));
            }

            // 3. Oily Otter -> 7% chance for Otter's Eye
            if (entity instanceof OilyOtterEntity) {
                if (serverLevel.random.nextFloat() < 0.07F) {
                    dropItem(serverLevel, entity, new ItemStack(ModItems.OTTERS_EYE));
                }
            }

            // 4. Mr. Butterman -> unlock Summoning Station trade & schedule 20s Butterboy
            // call
            if (entity instanceof MrButtermanEntity && serverLevel.getServer() != null) {
                CowonculusWorldData.get(serverLevel.getServer()).setMrButtermanDefeated(true);

                ServerPlayer killer = resolveKiller(serverLevel, entity, damageSource.getEntity());
                if (killer != null) {
                    PENDING_CALLS.add(new PendingButterboyCall(killer.getUUID(), serverLevel.dimension()));
                }
            }

            // 5. Cowonculus -> grant "Lactose Intolerable" + drop Butter Of A Million Years
            // & 20 stacks of Marinated Beef
            if (entity instanceof CowonculusEntity) {
                List<ServerPlayer> winners = serverLevel.getEntitiesOfClass(
                        ServerPlayer.class,
                        new AABB(entity.blockPosition()).inflate(320.0));
                for (ServerPlayer sp : winners) {
                    ModAdvancements.grant(sp, "lactose_intolerable");
                }
                ServerPlayer directKiller = resolveKiller(serverLevel, entity, damageSource.getEntity());
                if (directKiller != null) {
                    ModAdvancements.grant(directKiller, "lactose_intolerable");
                }

                // Glowing epic Butter Of A Million Years trophy
                ItemEntity relic = new ItemEntity(serverLevel,
                        entity.getX(), entity.getY() + 4.0, entity.getZ(),
                        new ItemStack(ModItems.BUTTER_OF_A_MILLION_YEARS));
                relic.setDeltaMovement(0.0, 0.55, 0.0);
                relic.setUnlimitedLifetime();
                relic.setGlowingTag(true);
                serverLevel.addFreshEntity(relic);

                // Fountain of 20 full stacks of Marinated Beef (1,280 total)
                for (int i = 0; i < 20; i++) {
                    double ang = (Math.PI * 2.0 * i) / 20.0;
                    double speed = 0.25 + serverLevel.random.nextDouble() * 0.35;
                    ItemEntity beefStack = new ItemEntity(serverLevel,
                            entity.getX() + Math.cos(ang) * 4.0,
                            entity.getY() + 4.0,
                            entity.getZ() + Math.sin(ang) * 4.0,
                            new ItemStack(ModItems.MARINATED_BEEF, 64));
                    beefStack.setDeltaMovement(Math.cos(ang) * speed, 0.45 + serverLevel.random.nextDouble() * 0.3,
                            Math.sin(ang) * speed);
                    beefStack.setDefaultPickUpDelay();
                    serverLevel.addFreshEntity(beefStack);
                }
            }
        });

        ServerTickEvents.END_SERVER_TICK.register(CowonculusEvents::tickPendingCalls);
    }

    private static void tickPendingCalls(MinecraftServer server) {
        if (PENDING_CALLS.isEmpty()) {
            return;
        }
        Iterator<PendingButterboyCall> it = PENDING_CALLS.iterator();
        while (it.hasNext()) {
            PendingButterboyCall call = it.next();
            call.ticksRemaining--;

            if (!call.firstMessageSent && call.ticksRemaining <= 0) {
                call.firstMessageSent = true;
                call.ticksRemaining = 80; // 4 seconds later -> "Find the Butterboy"

                ServerPlayer player = server.getPlayerList().getPlayer(call.killerUuid);
                if (player != null) {
                    player.sendSystemMessage(
                            Component.literal("The Butterboy calls...")
                                    .withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC));
                    player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT, 1.4F, 0.65F);
                }
            } else if (call.firstMessageSent && call.ticksRemaining <= 0) {
                ServerPlayer player = server.getPlayerList().getPlayer(call.killerUuid);
                if (player != null) {
                    player.sendSystemMessage(
                            Component.literal("Find the Butterboy")
                                    .withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
                    player.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, 1.2F, 0.75F);
                    summonButterBoyToHighestPeakIfFar(player);
                }
                it.remove();
            }
        }
    }

    private static void summonButterBoyToHighestPeakIfFar(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<? extends ButterBoyEntity> boys = level.getEntities(ModEntities.BUTTER_BOY, Entity::isAlive);

        ButterBoyEntity boy = null;
        for (ButterBoyEntity candidate : boys) {
            if (candidate.distanceToSqr(player) <= 100.0 * 100.0) {
                // Already within 100 blocks — no teleport needed
                return;
            }
            if (boy == null || candidate.distanceToSqr(player) < boy.distanceToSqr(player)) {
                boy = candidate;
            }
        }

        BlockPos peak = findHighestPointInRadius(level, player.blockPosition(), 200);
        if (boy == null) {
            boy = ModEntities.BUTTER_BOY.create(level);
            if (boy == null) {
                return;
            }
            boy.moveTo(peak.getX() + 0.5, peak.getY(), peak.getZ() + 0.5, 0.0F, 0.0F);
            boy.setPersistenceRequired();
            boy.setWaitingAtPeak(true, peak);
            level.addFreshEntity(boy);
        } else {
            boy.teleportTo(peak.getX() + 0.5, peak.getY(), peak.getZ() + 0.5);
            boy.setWaitingAtPeak(true, peak);
        }

        if (level.getServer() != null) {
            // Keeps the Butterboy Compass synced if you have one
            try {
                ButterWorldData.get(level.getServer()).updateButterBoyPos(peak);
            } catch (Throwable ignored) {
            }
        }
    }

    /**
     * Finds the highest solid surface block within a 200-block radius without
     * stuttering chunk loads.
     */
    private static BlockPos findHighestPointInRadius(ServerLevel level, BlockPos center, int radius) {
        BlockPos best = center;
        int bestY = Integer.MIN_VALUE;

        // Pass 1: dense 4-block scan across currently loaded chunks in the 200-block
        // circle
        for (int dx = -radius; dx <= radius; dx += 4) {
            for (int dz = -radius; dz <= radius; dz += 4) {
                if (dx * dx + dz * dz > radius * radius)
                    continue;
                int x = center.getX() + dx;
                int z = center.getZ() + dz;
                BlockPos probe = new BlockPos(x, center.getY(), z);
                if (!level.hasChunkAt(probe))
                    continue;

                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y > bestY && isSafeStandingSpot(level, x, y, z)) {
                    bestY = y;
                    best = new BlockPos(x, y, z);
                }
            }
        }

        // Pass 2: sample outer radial ring up to 200 blocks so high peaks outside view
        // distance are checked too
        int[] rings = { 120, 160, 196 };
        for (int r : rings) {
            for (int i = 0; i < 16; i++) {
                double ang = (Math.PI * 2.0 * i) / 16.0;
                int x = center.getX() + (int) Math.round(Math.cos(ang) * r);
                int z = center.getZ() + (int) Math.round(Math.sin(ang) * r);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y > bestY && isSafeStandingSpot(level, x, y, z)) {
                    bestY = y;
                    best = new BlockPos(x, y, z);
                }
            }
        }

        return bestY == Integer.MIN_VALUE
                ? new BlockPos(center.getX(),
                        level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center.getX(), center.getZ()),
                        center.getZ())
                : best;
    }

    private static boolean isSafeStandingSpot(ServerLevel level, int x, int y, int z) {
        BlockPos below = new BlockPos(x, y - 1, z);
        BlockState state = level.getBlockState(below);
        return !state.isAir() && state.getFluidState().isEmpty();
    }

    private static void dropItem(ServerLevel level, Entity source, ItemStack stack) {
        ItemEntity drop = new ItemEntity(level, source.getX(), source.getY() + 0.5, source.getZ(), stack);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
    }

    private static ServerPlayer resolveKiller(ServerLevel level, Entity victim, Entity directAttacker) {
        if (directAttacker instanceof ServerPlayer sp) {
            return sp;
        }
        return level.getEntitiesOfClass(ServerPlayer.class, victim.getBoundingBox().inflate(128.0))
                .stream()
                .findFirst()
                .orElse(null);
    }

    private CowonculusEvents() {
    }
}