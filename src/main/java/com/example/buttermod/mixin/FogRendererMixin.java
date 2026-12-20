package com.example.buttermod.mixin;

import com.example.buttermod.client.ClientAtmosphereState;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    @Shadow
    private static float fogRed;
    @Shadow
    private static float fogGreen;
    @Shadow
    private static float fogBlue;

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void buttermod$tintButterfogColor(Camera camera, float partialTicks, ClientLevel level,
            int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        float dark = ClientAtmosphereState.getDarkBlend();
        float purple = ClientAtmosphereState.getPurpleBlend();
        float butterfog = ClientAtmosphereState.getButterfogBlend();
        if (dark <= 0.01F && purple <= 0.01F && butterfog <= 0.01F) {
            return;
        }

        if (dark > 0.01F) {
            fogRed = Mth.lerp(dark, fogRed, 0.06F);
            fogGreen = Mth.lerp(dark, fogGreen, 0.03F);
            fogBlue = Mth.lerp(dark, fogBlue, 0.04F);
        }
        if (purple > 0.01F) {
            fogRed = Mth.lerp(purple, fogRed, 0.30F);
            fogGreen = Mth.lerp(purple, fogGreen, 0.10F);
            fogBlue = Mth.lerp(purple, fogBlue, 0.36F);
        }
        if (butterfog > 0.01F) {
            // Sickly golden-purple Butterfog rolling in from the horizon
            fogRed = Mth.lerp(butterfog * 0.72F, fogRed, 0.78F);
            fogGreen = Mth.lerp(butterfog * 0.72F, fogGreen, 0.66F);
            fogBlue = Mth.lerp(butterfog * 0.72F, fogBlue, 0.34F);
        }
        RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void buttermod$applyButterfogDistance(Camera camera, FogRenderer.FogMode fogMode,
            float farPlaneDistance, boolean shouldCreateFog,
            float partialTick, CallbackInfo ci) {
        float butterfog = ClientAtmosphereState.getButterfogBlend();
        if (butterfog > 0.05F && fogMode == FogRenderer.FogMode.FOG_TERRAIN) {
            // Thick distant haze that still lets the 200-block silhouette loom terrifyingly
            // out of the mist
            float start = Mth.lerp(butterfog, farPlaneDistance * 0.75F, 34.0F);
            float end = Mth.lerp(butterfog, farPlaneDistance, Math.min(farPlaneDistance, 175.0F));
            RenderSystem.setShaderFogStart(start);
            RenderSystem.setShaderFogEnd(end);
        }
    }
}