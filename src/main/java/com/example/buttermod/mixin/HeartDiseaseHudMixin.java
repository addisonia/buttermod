package com.example.buttermod.mixin;

import com.example.buttermod.registry.ModEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Gui.class)
public abstract class HeartDiseaseHudMixin {
    @ModifyArgs(
            method = "renderHearts",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Gui;renderHeart(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Gui$HeartType;IIZZZ)V"
            )
    )
    private void buttermod$shakeHeartsWithHeartDisease(Args args) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.hasEffect(ModEffects.HEART_DISEASE)) {
            int x = args.get(2);
            int y = args.get(3);
            int hash = (mc.player.tickCount * 1103515245 + x * 12345 + y * 31) >> 16;
            args.set(3, y + (hash & 1));
        }
    }
}