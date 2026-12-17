package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.EnumMap;
import java.util.List;

public final class ModArmorMaterials {
    // Diamond defense & toughness (20 armor, 2.0 toughness) paired with iron durability multiplier (15) in ModItems
    public static final Holder<ArmorMaterial> BUTTER = Registry.registerForHolder(
            BuiltInRegistries.ARMOR_MATERIAL,
            ButterMod.id("butter"),
            new ArmorMaterial(
                    Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                        map.put(ArmorItem.Type.BOOTS, 3);
                        map.put(ArmorItem.Type.LEGGINGS, 6);
                        map.put(ArmorItem.Type.CHESTPLATE, 8);
                        map.put(ArmorItem.Type.HELMET, 3);
                        map.put(ArmorItem.Type.BODY, 11);
                    }),
                    10,
                    SoundEvents.ARMOR_EQUIP_DIAMOND,
                    () -> Ingredient.of(ModItems.BUTTER_GEM),
                    List.of(new ArmorMaterial.Layer(ButterMod.id("butter"))),
                    2.0F,
                    0.0F));

    public static void register() {}

    private ModArmorMaterials() {}
}