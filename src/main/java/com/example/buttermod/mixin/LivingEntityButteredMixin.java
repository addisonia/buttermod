package com.example.buttermod.mixin;

import com.example.buttermod.registry.ModEffects;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityButteredMixin {
    @ModifyExpressionValue(
            method = "travel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/Block;getFriction()F"
            )
    )
    private float buttermod$applyButteredSlipperiness(float originalFriction) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.hasEffect(ModEffects.BUTTERED)) {
            return Math.max(originalFriction, 0.985F);
        }
        return originalFriction;
    }
}