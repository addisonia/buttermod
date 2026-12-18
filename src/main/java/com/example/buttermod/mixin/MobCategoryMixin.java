package com.example.buttermod.mixin;

import net.minecraft.world.entity.MobCategory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobCategory.class)
public abstract class MobCategoryMixin {
    @Inject(method = "getMaxInstancesPerChunk", at = @At("RETURN"), cancellable = true)
    private void buttermod$boostCreatureCap(CallbackInfoReturnable<Integer> cir) {
        if ((Object) this == MobCategory.CREATURE && cir.getReturnValue() < 32) {
            cir.setReturnValue(32);
        }
    }
}