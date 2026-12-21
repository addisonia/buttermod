package com.example.buttermod.client;

import com.example.buttermod.network.CowonculusAtmospherePayload;
import net.minecraft.util.Mth;

public final class ClientAtmosphereState {
    private static int targetSkyMode = CowonculusAtmospherePayload.SKY_NORMAL;
    private static float targetFog = 0.0F;
    private static float shakeIntensity = 0.0F;
    private static float beamBlind = 0.0F;
    private static int holdTicks = 0;

    private static float darkBlend = 0.0F;
    private static float purpleBlend = 0.0F;
    private static float fogBlend = 0.0F;

    public static void applyPacket(int skyMode, float butterfog, float shake, float blind) {
        targetSkyMode = skyMode;
        targetFog = Mth.clamp(butterfog, 0.0F, 1.0F);
        shakeIntensity = Math.max(shakeIntensity, Mth.clamp(shake, 0.0F, 6.0F));
        beamBlind = Math.max(beamBlind, Mth.clamp(blind, 0.0F, 1.0F));
        holdTicks = 60;
    }

    public static void tick() {
        if (holdTicks > 0) {
            holdTicks--;
        } else {
            targetSkyMode = CowonculusAtmospherePayload.SKY_NORMAL;
            targetFog = 0.0F;
        }

        float wantDark = targetSkyMode == CowonculusAtmospherePayload.SKY_DARK ? 1.0F : 0.0F;
        float wantPurple = targetSkyMode == CowonculusAtmospherePayload.SKY_PURPLE ? 1.0F : 0.0F;

        darkBlend += (wantDark - darkBlend) * 0.06F;
        purpleBlend += (wantPurple - purpleBlend) * 0.05F;
        fogBlend += (targetFog - fogBlend) * 0.04F;

        // Tremendous quakes decay slower so the slam impact reverberates across the
        // ground
        float decay = shakeIntensity > 1.4F ? 0.93F : 0.86F;
        shakeIntensity *= decay;
        if (shakeIntensity < 0.01F) {
            shakeIntensity = 0.0F;
        }

        if (beamBlind > 0.0F) {
            beamBlind = Math.max(0.0F, beamBlind - 0.032F);
        }
    }

    public static float getDarkBlend() {
        return darkBlend;
    }

    public static float getPurpleBlend() {
        return purpleBlend;
    }

    public static float getButterfogBlend() {
        return fogBlend;
    }

    public static float getShakeIntensity() {
        return shakeIntensity;
    }

    public static float getBeamBlind() {
        return beamBlind;
    }

    public static void reset() {
        targetSkyMode = CowonculusAtmospherePayload.SKY_NORMAL;
        targetFog = 0.0F;
        shakeIntensity = 0.0F;
        beamBlind = 0.0F;
        holdTicks = 0;
        darkBlend = 0.0F;
        purpleBlend = 0.0F;
        fogBlend = 0.0F;
    }

    private ClientAtmosphereState() {
    }
}