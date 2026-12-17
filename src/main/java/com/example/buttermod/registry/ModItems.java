package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.item.ButterStickItem;
import com.example.buttermod.item.ButterknifeItem;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.UseAnim;

public final class ModItems {
    public static final Item BUTTER_STICK = register("butter_stick",
            new ButterStickItem(new Item.Properties()));

    public static final Item BUTTERBALL = register("butterball",
            new Item(new Item.Properties()));

    public static final Item BUTTERKNIFE = register("butterknife",
            new ButterknifeItem(new Item.Properties()));

    public static final Item RAW_BUTTERFISH = register("raw_butterfish",
            new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(2)
                    .saturationModifier(0.2F)
                    .build())));

    public static final Item BUTTER_BUCKET = register("butter_bucket",
            new Item(new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final Item SPOILED_MILK_BUCKET = register("spoiled_milk_bucket",
            new Item(new Item.Properties()
                    .craftRemainder(Items.BUCKET)
                    .stacksTo(1)
                    .food(new FoodProperties.Builder()
                            .nutrition(1)
                            .saturationModifier(0.1F)
                            .alwaysEdible()
                            .usingConvertsTo(Items.BUCKET)
                            .effect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0), 1.0F)
                            .effect(new MobEffectInstance(MobEffects.POISON, 120, 0), 0.85F)
                            .build())) {
                @Override
                public UseAnim getUseAnimation(ItemStack stack) {
                    return UseAnim.DRINK;
                }

                @Override
                public SoundEvent getEatingSound() {
                    return SoundEvents.GENERIC_DRINK;
                }
            });

    public static final Item MELTED_BUTTER_BUCKET = register("melted_butter_bucket",
            new BucketItem(ModFluids.MELTED_BUTTER,
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final Item BUTTERBEE_SPAWN_EGG = register("butterbee_spawn_egg",
            new SpawnEggItem(ModEntities.BUTTERBEE, 0xF6D34A, 0xFFF7D6, new Item.Properties()));

    public static final Item CREAM_COW_SPAWN_EGG = register("cream_cow_spawn_egg",
            new SpawnEggItem(ModEntities.CREAM_COW, 0xFFF6DC, 0xE6B94C, new Item.Properties()));

    public static final Item BUTTERFISH_SPAWN_EGG = register("butterfish_spawn_egg",
            new SpawnEggItem(ModEntities.BUTTERFISH, 0xF7D44A, 0xE88B28, new Item.Properties()));

    public static final Item BUTTER_OCEAN_FISH_SPAWN_EGG = register("butter_ocean_fish_spawn_egg",
            new SpawnEggItem(ModEntities.BUTTER_OCEAN_FISH, 0xD9A936, 0xFFF2C2, new Item.Properties()));

    public static final Item BUTTERAGON_SPAWN_EGG = register("butteragon_spawn_egg",
            new SpawnEggItem(ModEntities.BUTTERAGON, 0xB89838, 0xD98787, new Item.Properties()));

    public static final Item BUTTER_BUG_SPAWN_EGG = register("butter_bug_spawn_egg",
            new SpawnEggItem(ModEntities.BUTTER_BUG, 0xF5C838, 0x6E4712, new Item.Properties()));

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(BuiltInRegistries.ITEM, ButterMod.id(name), item);
    }

    public static void register() {}

    private ModItems() {}
}