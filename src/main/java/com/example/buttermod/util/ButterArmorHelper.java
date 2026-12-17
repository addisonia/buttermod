package com.example.buttermod.util;

import com.example.buttermod.registry.ModItems;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

public final class ButterArmorHelper {
    public static boolean hasFullButterArmor(LivingEntity entity) {
        return entity.getItemBySlot(EquipmentSlot.HEAD).is(ModItems.BUTTER_HELMET)
                && entity.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.BUTTER_CHESTPLATE)
                && entity.getItemBySlot(EquipmentSlot.LEGS).is(ModItems.BUTTER_LEGGINGS)
                && entity.getItemBySlot(EquipmentSlot.FEET).is(ModItems.BUTTER_BOOTS);
    }

    /** Full Butter Armor cuts all butter-themed attack damage in half. */
    public static float scaleButterDamage(LivingEntity target, float rawDamage) {
        return hasFullButterArmor(target) ? rawDamage * 0.5F : rawDamage;
    }

    private ButterArmorHelper() {}
}