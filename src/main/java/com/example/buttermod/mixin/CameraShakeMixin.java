package com.example.buttermod.mixin;

import com.example.buttermod.client.ClientAtmosphereState;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraShakeMixin {
    @Shadow
    private float xRot;
    @Shadow
    private float yRot;

    @Shadow
    protected abstract void setRotation(float yRot, float xRot);

    @Inject(method = "setup", at = @At("TAIL"))
    private void buttermod$applyTremorShake(BlockGetter level, Entity entity, boolean detached,
            boolean thirdPersonReverse, float partialTick, CallbackInfo ci) {
        float shake = ClientAtmosphereState.getShakeIntensity();
        if (shake > 0.01F) {
            double time = (System.nanoTime() / 1_000_000_000.0) * 42.0;
            float dy = (float) (Math.sin(time * 1.7) * shake * 1.6);
            float dx = (float) (Math.cos(time * 2.3) * shake * 1.2);
            this.setRotation(this.yRot + dy, this.xRot + dx);
        }
    }
}