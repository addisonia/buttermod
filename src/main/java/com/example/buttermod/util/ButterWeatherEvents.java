package com.example.buttermod.util;

import com.example.buttermod.ButterMod;
import com.example.buttermod.registry.ModDimensions;
import com.example.buttermod.registry.ModEffects;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

public final class ButterWeatherEvents {
    private static final ResourceKey<Biome> SLOP_SWAMP = ResourceKey.create(Registries.BIOME,
            ButterMod.id("slop_swamp"));
    private static final ResourceKey<Biome> FORESTED_FIELDS = ResourceKey.create(Registries.BIOME,
            ButterMod.id("forested_fields"));
    private static final ResourceKey<Biome> FLOATERS = ResourceKey.create(Registries.BIOME, ButterMod.id("floaters"));

    // 3-minute weather windows (3600 ticks), synced automatically via world
    // gameTime
    private static final long WINDOW_TICKS = 3600L;

    /**
     * Returns true when golden Buttery Rain is actively falling at this position.
     */
    public static boolean isButteryRainingAt(Level level, BlockPos pos) {
        if (!level.dimension().equals(ModDimensions.BUTTER_DIMENSION_KEY)) {
            return false;
        }
        Holder<Biome> biome = level.getBiome(pos);
        double chance;
        int salt;
        if (biome.is(SLOP_SWAMP)) {
            chance = 0.38; // Most common in Slop Swamp
            salt = 101;
        } else if (biome.is(FORESTED_FIELDS)) {
            chance = 0.16; // Less common in Forested Fields
            salt = 202;
        } else if (biome.is(FLOATERS)) {
            chance = 0.14; // Less common in Floaters
            salt = 303;
        } else {
            return false;
        }

        // Allow /weather rain to also trigger Buttery Rain immediately for easy testing
        if (level.isRaining()) {
            return true;
        }

        long window = level.getGameTime() / WINDOW_TICKS;
        long hash = (window * 6364136223846793005L + salt * 1442695040888963407L);
        hash ^= (hash >>> 33);
        hash *= 0xff51afd7ed558ccdL;
        hash ^= (hash >>> 33);
        double roll = (hash & 0xFFFFL) / 65535.0;
        return roll < chance;
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 80 != 0) {
                return;
            }
            ServerLevel butterLevel = server.getLevel(ModDimensions.BUTTER_DIMENSION_KEY);
            if (butterLevel == null) {
                return;
            }
            for (ServerPlayer player : butterLevel.players()) {
                if (player.isSpectator() || ButterArmorHelper.hasFullButterArmor(player)) {
                    continue;
                }
                BlockPos pos = player.blockPosition();
                if (butterLevel.canSeeSky(pos.above()) && isButteryRainingAt(butterLevel, pos)) {
                    // Light buttery rain sheen (short 4-second Buttered refresh while standing
                    // uncovered)
                    if (!player.hasEffect(ModEffects.BUTTERED)) {
                        player.addEffect(new MobEffectInstance(ModEffects.BUTTERED, 80, 0, true, false, true));
                    }
                }
            }
        });
    }

    private ButterWeatherEvents() {
    }
}