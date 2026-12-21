package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.item.ButterBoatItem;
import com.example.buttermod.item.ButterStickItem;
import com.example.buttermod.item.ButterknifeItem;
import com.example.buttermod.item.ButteryPlasmaCannonItem;
import com.example.buttermod.item.GiantVelvetStagSpawnEggItem;
import com.example.buttermod.item.ModToolTiers;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.UseAnim;
import com.example.buttermod.item.ButterBeaconItem;
import net.minecraft.world.item.Rarity;
import com.example.buttermod.item.ButterballItem;
import com.example.buttermod.item.ButterboyCompassItem;

public final class ModItems {
        public static final Item BUTTER_STICK = register("butter_stick",
                        new ButterStickItem(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(3)
                                        .saturationModifier(0.35F)
                                        .alwaysEdible()
                                        .build())));

        public static final Item BUTTERBALL = register("butterball",
                        new ButterballItem(new Item.Properties()));

        public static final Item BUTTER_GEM = register("butter_gem",
                        new Item(new Item.Properties()));

        public static final Item BUTTERKNIFE = register("butterknife",
                        new ButterknifeItem(new Item.Properties()));

        public static final Item BUTTER_BOAT = register("butter_boat",
                        new ButterBoatItem(new Item.Properties().stacksTo(1)));

        // Butter Tools (Diamond power, Iron durability = 250)
        public static final Item BUTTER_SWORD = register("butter_sword",
                        new SwordItem(ModToolTiers.BUTTER, new Item.Properties()
                                        .attributes(SwordItem.createAttributes(ModToolTiers.BUTTER, 3, -2.4F))));

        public static final Item BUTTER_PICKAXE = register("butter_pickaxe",
                        new PickaxeItem(ModToolTiers.BUTTER, new Item.Properties()
                                        .attributes(PickaxeItem.createAttributes(ModToolTiers.BUTTER, 1.0F, -2.8F))));

        public static final Item BUTTER_AXE = register("butter_axe",
                        new AxeItem(ModToolTiers.BUTTER, new Item.Properties()
                                        .attributes(AxeItem.createAttributes(ModToolTiers.BUTTER, 5.0F, -3.0F))));

        public static final Item BUTTER_SHOVEL = register("butter_shovel",
                        new ShovelItem(ModToolTiers.BUTTER, new Item.Properties()
                                        .attributes(ShovelItem.createAttributes(ModToolTiers.BUTTER, 1.5F, -3.0F))));

        public static final Item BUTTER_HOE = register("butter_hoe",
                        new HoeItem(ModToolTiers.BUTTER, new Item.Properties()
                                        .attributes(HoeItem.createAttributes(ModToolTiers.BUTTER, -3.0F, 0.0F))));

        // Butter Armor (Diamond protection/toughness, Iron durability multiplier = 15)
        public static final Item BUTTER_HELMET = register("butter_helmet",
                        new ArmorItem(ModArmorMaterials.BUTTER, ArmorItem.Type.HELMET,
                                        new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(15))));

        public static final Item BUTTER_CHESTPLATE = register("butter_chestplate",
                        new ArmorItem(ModArmorMaterials.BUTTER, ArmorItem.Type.CHESTPLATE,
                                        new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(15))));

        public static final Item BUTTER_LEGGINGS = register("butter_leggings",
                        new ArmorItem(ModArmorMaterials.BUTTER, ArmorItem.Type.LEGGINGS,
                                        new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(15))));

        public static final Item BUTTER_BOOTS = register("butter_boots",
                        new ArmorItem(ModArmorMaterials.BUTTER, ArmorItem.Type.BOOTS,
                                        new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(15))));

        public static final Item RAW_BUTTERFISH = register("raw_butterfish",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(2)
                                        .saturationModifier(0.2F)
                                        .build())));

        public static final Item SLICED_BREAD = register("sliced_bread",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(2)
                                        .saturationModifier(0.3F)
                                        .build())));

        public static final Item TOAST = register("toast",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(4)
                                        .saturationModifier(0.6F)
                                        .build())));

        public static final Item BUTTERED_TOAST = register("buttered_toast",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(8)
                                        .saturationModifier(0.85F)
                                        .build())));

        public static final Item BUTTER_BEACON = register("butter_beacon",
                        new ButterBeaconItem(new Item.Properties()
                                        .stacksTo(1)
                                        .durability(384)
                                        .rarity(Rarity.EPIC)));

        public static final Item BUTTER_SLUG_SPAWN_EGG = register("butter_slug_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_SLUG, 0xFFE36B, 0xC9901A, new Item.Properties()));

        public static final Item SLIMER_SPAWN_EGG = register("slimer_spawn_egg",
                        new SpawnEggItem(ModEntities.SLIMER, 0xF5E342, 0x8F8A24, new Item.Properties()));

        public static final Item MEGA_SLIMER_SPAWN_EGG = register("mega_slimer_spawn_egg",
                        new SpawnEggItem(ModEntities.MEGA_SLIMER, 0xA3981D, 0x3D320E, new Item.Properties()));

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
                                                        .effect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0),
                                                                        1.0F)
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

        public static final Item BUTTERFISH_SPAWN_EGG = register("butterfish_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTERFISH, 0xF7D44A, 0xE88B28, new Item.Properties()));

        public static final Item BUTTER_OCEAN_FISH_SPAWN_EGG = register("butter_ocean_fish_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_OCEAN_FISH, 0xD9A936, 0xFFF2C2, new Item.Properties()));

        public static final Item BUTTERAGON_SPAWN_EGG = register("butteragon_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTERAGON, 0xB89838, 0xD98787, new Item.Properties()));

        public static final Item CRUSTY_KING_SPAWN_EGG = register("crusty_king_spawn_egg",
                        new SpawnEggItem(ModEntities.CRUSTY_KING, 0x4A3114, 0xFFD93B, new Item.Properties()));

        public static final Item MR_BUTTERMAN_SPAWN_EGG = register("mr_butterman_spawn_egg",
                        new SpawnEggItem(ModEntities.MR_BUTTERMAN, 0xFFE24A, 0x222222, new Item.Properties()));

        public static final Item BUTTER_BUG_SPAWN_EGG = register("butter_bug_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_BUG, 0xF5C838, 0x6E4712, new Item.Properties()));

        public static final Item WHOLE_MILK_BUCKET = register("whole_milk_bucket",
                        new BucketItem(ModFluids.LIQUID_MILK,
                                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

        public static final Item HOT_CREAM_BUCKET = register("hot_cream_bucket",
                        new BucketItem(ModFluids.HOT_CREAM,
                                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

        public static final Item BUTTER_BOTTLE = register("butter_bottle",
                        new Item(new Item.Properties()
                                        .craftRemainder(Items.GLASS_BOTTLE)
                                        .stacksTo(16)
                                        .food(new FoodProperties.Builder()
                                                        .nutrition(4)
                                                        .saturationModifier(0.45F)
                                                        .alwaysEdible()
                                                        .usingConvertsTo(Items.GLASS_BOTTLE)
                                                        .effect(new MobEffectInstance(ModEffects.BUTTERED, 200, 0),
                                                                        0.5F)
                                                        .build())) {
                                @Override
                                public UseAnim getUseAnimation(ItemStack stack) {
                                        return UseAnim.DRINK;
                                }

                                @Override
                                public SoundEvent getEatingSound() {
                                        return SoundEvents.HONEY_DRINK;
                                }
                        });

        public static final Item CREAM_COW_SPAWN_EGG = register("cream_cow_spawn_egg",
                        new SpawnEggItem(ModEntities.CREAM_COW, 0xD9A243, 0xFFF3CC, new Item.Properties()));

        public static final Item CREAM_CROW_SPAWN_EGG = register("cream_crow_spawn_egg",
                        new SpawnEggItem(ModEntities.CREAM_CROW, 0xFFFFFF, 0x262933, new Item.Properties()));

        public static final Item FATTY_FALCON_SPAWN_EGG = register("fatty_falcon_spawn_egg",
                        new SpawnEggItem(ModEntities.FATTY_FALCON, 0x7A786E, 0xF0C946, new Item.Properties()));

        public static final Item GREASY_GEM = register("greasy_gem",
                        new Item(new Item.Properties()));

        public static final Item BUTTER_BOY_SPAWN_EGG = register("butter_boy_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_BOY, 0xFFE35C, 0x3D6EC9, new Item.Properties()));

        public static final Item GREASY_WORM_SPAWN_EGG = register("greasy_worm_spawn_egg",
                        new SpawnEggItem(ModEntities.GREASY_WORM, 0xA88A28, 0x6E1E24, new Item.Properties()));

        public static final Item GREASE_GUARDIAN_SPAWN_EGG = register("grease_guardian_spawn_egg",
                        new SpawnEggItem(ModEntities.GREASE_GUARDIAN, 0x3A2E1E, 0xFFCC29, new Item.Properties()));

        public static final Item GREASY_SADDLE = register("greasy_saddle",
                        new Item(new Item.Properties().stacksTo(1)));

        public static final Item BUTTER_HOG_SPAWN_EGG = register("butter_hog_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_HOG, 0xF5C742, 0xD97D54, new Item.Properties()));

        public static final Item DEEP_FRIED_BEEF = register("deep_fried_beef",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(6).saturationModifier(0.0F).build())));

        public static final Item DEEP_FRIED_PORKCHOP = register("deep_fried_porkchop",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(6).saturationModifier(0.0F).build())));

        public static final Item DEEP_FRIED_CHICKEN = register("deep_fried_chicken",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(6).saturationModifier(0.0F).build())));

        public static final Item DEEP_FRIED_MUTTON = register("deep_fried_mutton",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(6).saturationModifier(0.0F).build())));

        public static final Item DEEP_FRIED_RABBIT = register("deep_fried_rabbit",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(6).saturationModifier(0.0F).build())));

        public static final Item DEEP_FRIED_FISH = register("deep_fried_fish",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(6).saturationModifier(0.0F).build())));

        public static final Item DEEP_FRIED_BUTTERFISH = register("deep_fried_butterfish",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(6).saturationModifier(0.0F).build())));

        public static final Item BUTTERBOY_COMPASS = register("butterboy_compass",
                        new ButterboyCompassItem(new Item.Properties().stacksTo(1)));

        public static final Item HEAVY_CREAM_BUCKET = register("heavy_cream_bucket",
                        new BucketItem(ModFluids.HEAVY_CREAM,
                                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

        public static final Item MARINATED_PORKCHOP = register("marinated_porkchop",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(3).saturationModifier(0.35F).build())));

        public static final Item COOKED_MARINATED_PORKCHOP = register("cooked_marinated_porkchop",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(8).saturationModifier(0.8F).build())));

        public static final Item BUTTERY_VENISON = register("buttery_venison",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(3).saturationModifier(0.35F).build())));

        public static final Item COOKED_BUTTERY_VENISON = register("cooked_buttery_venison",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(8).saturationModifier(0.8F).build())));

        // 1 hunger bar (2 nutrition), 0 saturation, always edible
        public static final Item ICE_CREAM = register("ice_cream",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(2).saturationModifier(0.0F).alwaysEdible().build())));

        public static final Item BUTTERSCOTCH = register("butterscotch",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(2).saturationModifier(0.0F).alwaysEdible().build())));

        public static final Item LARD_LEECH_SPAWN_EGG = register("lard_leech_spawn_egg",
                        new SpawnEggItem(ModEntities.LARD_LEECH, 0xD4B574, 0x6E1B24, new Item.Properties()));

        public static final Item OILY_OTTER_SPAWN_EGG = register("oily_otter_spawn_egg",
                        new SpawnEggItem(ModEntities.OILY_OTTER, 0x5E411E, 0xF5D98E, new Item.Properties()));

        public static final Item SLIMY_STAG_SPAWN_EGG = register("slimy_stag_spawn_egg",
                        new SpawnEggItem(ModEntities.SLIMY_STAG, 0x9AD1A8, 0xF5E27A, new Item.Properties()));

        public static final Item SLIPPERY_STONE = register("slippery_stone",
                        new Item(new Item.Properties().rarity(Rarity.RARE)));

        public static final Item BUTTER_BOUNCER_SPAWN_EGG = register("butter_bouncer_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_BOUNCER, 0xFFAE2B, 0xD92B2B, new Item.Properties()));

        public static final Item SALTY_SNAKE_SPAWN_EGG = register("salty_snake_spawn_egg",
                        new SpawnEggItem(ModEntities.SALTY_SNAKE, 0xE6D8B5, 0x5C9E31, new Item.Properties()));

        public static final Item BUTTER_BEAR_SPAWN_EGG = register("butter_bear_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_BEAR, 0xE8B84B, 0xFFF2C2, new Item.Properties()));

        public static final Item SLIPPERY_SLOTH_SPAWN_EGG = register("slippery_sloth_spawn_egg",
                        new SpawnEggItem(ModEntities.SLIPPERY_SLOTH, 0xA89268, 0xF5E087, new Item.Properties()));

        public static final Item CREAMY_COYOTE_SPAWN_EGG = register("creamy_coyote_spawn_egg",
                        new SpawnEggItem(ModEntities.CREAMY_COYOTE, 0xF2DFB6, 0xB88B4A, new Item.Properties()));

        public static final Item BUTTERY_BAT_SPAWN_EGG = register("buttery_bat_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTERY_BAT, 0xC9982E, 0x5E4014, new Item.Properties()));

        public static final Item SLIPPERY_SPIDER_SPAWN_EGG = register("slippery_spider_spawn_egg",
                        new SpawnEggItem(ModEntities.SLIPPERY_SPIDER, 0x4A3C19, 0xA2E62E, new Item.Properties()));

        public static final Item SLIPPERY_SCORPION_SPAWN_EGG = register("slippery_scorpion_spawn_egg",
                        new SpawnEggItem(ModEntities.SLIPPERY_SCORPION, 0xD4BF83, 0x69297D, new Item.Properties()));

        public static final Item SLIMY_FISH_SPAWN_EGG = register("slimy_fish_spawn_egg",
                        new SpawnEggItem(ModEntities.SLIMY_FISH, 0xE8A82E, 0x73D998, new Item.Properties()));

        public static final Item EXPIRED_BUTTER_BUCKET = register("expired_butter_bucket",
                        new BucketItem(ModFluids.EXPIRED_BUTTER,
                                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

        public static final Item GIANT_VELVET_STAG_SPAWN_EGG = register("giant_velvet_stag_spawn_egg",
                        new GiantVelvetStagSpawnEggItem(0xFFF2C2, 0xA61228, new Item.Properties()));

        public static final Item STINKY_SPOONBILL_SPAWN_EGG = register("stinky_spoonbill_spawn_egg",
                        new SpawnEggItem(ModEntities.STINKY_SPOONBILL, 0xD4B8C4, 0x7A9E42, new Item.Properties()));

        public static final Item BUTTER_BEAVER_SPAWN_EGG = register("butter_beaver_spawn_egg",
                        new SpawnEggItem(ModEntities.BUTTER_BEAVER, 0x9E6B2E, 0xF5D25B, new Item.Properties()));

        public static final Item GOOPY_GECKO_SPAWN_EGG = register("goopy_gecko_spawn_egg",
                        new SpawnEggItem(ModEntities.GOOPY_GECKO, 0xD9E838, 0xF5B82E, new Item.Properties()));

        public static final Item BOILING_BUTTER_BUCKET = register("boiling_butter_bucket",
                        new BucketItem(ModFluids.BOILING_BUTTER,
                                        new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

        public static final Item DECAYING_HEART = register("decaying_heart",
                        new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)));

        public static final Item SYNTHETIC_SLIME = register("synthetic_slime",
                        new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

        public static final Item OTTERS_EYE = register("otters_eye",
                        new Item(new Item.Properties().rarity(Rarity.RARE)));

        public static final Item COWONCULUS_SPAWN_EGG = register("cowonculus_spawn_egg",
                        new SpawnEggItem(ModEntities.COWONCULUS, 0xD9B93B, 0x5A1C6E, new Item.Properties()));

        public static final Item BUTTER_OF_A_MILLION_YEARS = register("butter_of_a_million_years",
                        new Item(new Item.Properties()
                                        .stacksTo(1)
                                        .rarity(Rarity.EPIC)
                                        .fireResistant()
                                        .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)));

        public static final Item MARINATED_BEEF = register("marinated_beef",
                        new Item(new Item.Properties().food(new FoodProperties.Builder()
                                        .nutrition(8)
                                        .saturationModifier(0.85F)
                                        .build())));

        public static final Item BUTTERY_PLASMA_CANNON = register("buttery_plasma_cannon",
                        new ButteryPlasmaCannonItem(new Item.Properties()
                                        .stacksTo(1)
                                        .rarity(Rarity.EPIC)
                                        .fireResistant()));

        private static <T extends Item> T register(String name, T item) {
                return Registry.register(BuiltInRegistries.ITEM, ButterMod.id(name), item);
        }

        public static void register() {
        }

        private ModItems() {
        }
}