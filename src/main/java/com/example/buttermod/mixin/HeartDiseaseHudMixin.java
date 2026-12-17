package com.example.buttermod.mixin;

import com.example.buttermod.registry.ModEffects;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Gui.class)
public abstract class HeartDiseaseHudMixin {
    @Shadow private int tickCount;

    @WrapOperation(
            method = "renderHearts",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"
            )
    )
    private void buttermod$shakeHeartsWithHeartDisease(Gui instance, GuiGraphics guiGraphics, Gui.HeartType heartType,
                                                       int x, int y, boolean hardcore, boolean blinking, boolean half,
                                                       Operation<Void> original) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.hasEffect(ModEffects.HEART_DISEASE)) {
            int hash = (this.tickCount * 1103515245 + x * 12345) >> 16;
            y += (hash & 1);
        }
        original.call(instance, guiGraphics, heartType, x, y, hardcore, blinking, half);
    }
}