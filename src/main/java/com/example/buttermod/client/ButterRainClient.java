package com.example.buttermod.client;

import com.example.buttermod.util.ButterWeatherEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

public final class ButterRainClient {
    private static int soundCooldown = 0;

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ButterRainClient::onClientTick);
    }

    private static void onClientTick(Minecraft mc) {
        if (mc.isPaused() || mc.level == null || mc.player == null) {
            return;
        }
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        BlockPos playerPos = player.blockPosition();

        if (!ButterWeatherEvents.isButteryRainingAt(level, playerPos)) {
            return;
        }

        RandomSource rng = level.random;
        // Dense golden buttery droplets raining down around the player
        for (int i = 0; i < 24; i++) {
            double rx = player.getX() + (rng.nextDouble() - 0.5) * 28.0;
            double rz = player.getZ() + (rng.nextDouble() - 0.5) * 28.0;
            int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(rx), (int) Math.floor(rz));
            double ry = Math.max(topY + 2.0, player.getY() + 6.0 + rng.nextDouble() * 10.0);

            level.addParticle(
                    rng.nextFloat() < 0.72F ? ParticleTypes.FALLING_HONEY : ParticleTypes.FALLING_NECTAR,
                    rx, ry, rz,
                    0.0, -0.45, 0.0);

            // Golden butter splashes hitting exposed ground surfaces
            if (i < 8 && topY > level.getMinBuildHeight() + 2) {
                level.addParticle(
                        ParticleTypes.LANDING_HONEY,
                        rx, topY + 0.06, rz,
                        0.0, 0.0, 0.0);
            }
        }

        // Soft patter of buttery rain
        if (soundCooldown > 0) {
            soundCooldown--;
        } else if (level.canSeeSky(playerPos.above())) {
            level.playLocalSound(
                    player.getX(), player.getY() + 2.0, player.getZ(),
                    SoundEvents.WEATHER_RAIN, SoundSource.WEATHER,
                    0.18F, 0.82F + rng.nextFloat() * 0.14F, false);
            soundCooldown = 28;
        }
    }

    private ButterRainClient() {
    }
}