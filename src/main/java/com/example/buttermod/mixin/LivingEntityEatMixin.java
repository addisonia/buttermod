package com.example.buttermod.mixin;

import com.example.buttermod.util.ButterHealthEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityEatMixin {
    @Inject(
            method = "eat(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/food/FoodProperties;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD")
    )
    private void buttermod$trackButterEating(Level level, ItemStack food, FoodProperties foodProperties,
                                             CallbackInfoReturnable<ItemStack> cir) {
        if (!level.isClientSide && (Object) this instanceof ServerPlayer serverPlayer) {
            ButterHealthEvents.onPlayerEatFood(serverPlayer, food);
        }
    }
}