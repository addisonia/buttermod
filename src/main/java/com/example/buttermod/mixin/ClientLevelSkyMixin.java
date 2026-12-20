package com.example.buttermod.mixin;

import com.example.buttermod.client.ClientAtmosphereState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public abstract class ClientLevelSkyMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void buttermod$tintSkyForCowonculus(Vec3 pos, float partialTick, CallbackInfoReturnable<Vec3> cir) {
        float dark = ClientAtmosphereState.getDarkBlend();
        float purple = ClientAtmosphereState.getPurpleBlend();
        if (dark <= 0.01F && purple <= 0.01F) {
            return;
        }
        Vec3 base = cir.getReturnValue();
        double r = base.x;
        double g = base.y;
        double b = base.z;

        if (dark > 0.01F) {
            r = Mth.lerp(dark, r, 0.04);
            g = Mth.lerp(dark, g, 0.02);
            b = Mth.lerp(dark, b, 0.03);
        }
        if (purple > 0.01F) {
            r = Mth.lerp(purple, r, 0.28);
            g = Mth.lerp(purple, g, 0.07);
            b = Mth.lerp(purple, b, 0.36);
        }
        cir.setReturnValue(new Vec3(r, g, b));
    }
}