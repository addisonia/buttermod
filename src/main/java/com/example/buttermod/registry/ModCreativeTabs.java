package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public final class ModCreativeTabs {
    public static final CreativeModeTab BUTTER_TAB = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ButterMod.id("butter_dimension"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(ModBlocks.BUTTER_BLOCK))
                    .title(Component.translatable("itemGroup.buttermod.butter_dimension"))
                    .displayItems((params, output) -> {
                        output.accept(ModBlocks.BUTTER_BLOCK);
                        output.accept(ModBlocks.HARDENED_BUTTER);
                        output.accept(ModBlocks.SOFT_BUTTER);
                        output.accept(ModBlocks.CRACKED_BUTTER);
                        output.accept(ModBlocks.BUTTERSTONE);
                        output.accept(ModBlocks.CONDENSED_BUTTER);
                        output.accept(ModBlocks.ULTRA_CONDENSED_BUTTER);
                        output.accept(ModBlocks.CARBONIZED_BUTTER);
                        output.accept(ModBlocks.BUTTER_ORE);
                        output.accept(ModBlocks.BUTTERCRUNCH);
                        output.accept(ModBlocks.CREAMY_STONE);
                        output.accept(ModBlocks.WHIPPED_CREAM_BLOCK);
                        output.accept(ModBlocks.MARGARINE_TURF);
                        output.accept(ModBlocks.MARGARINE_SOIL);
                        output.accept(ModBlocks.BUTTER_LOG);
                        output.accept(ModBlocks.BUTTER_PLANKS);
                        output.accept(ModBlocks.BUTTER_LEAVES);
                        output.accept(ModBlocks.BUTTERGRASS);
                        output.accept(ModBlocks.BUTTERCUP);
                        output.accept(ModBlocks.BUTTER_SPLASH);

                        output.accept(ModItems.BUTTER_STICK);
                        output.accept(ModItems.BUTTERBALL);
                        output.accept(ModItems.BUTTER_GEM);
                        output.accept(ModItems.BUTTERKNIFE);
                        output.accept(ModItems.BUTTER_BOAT);
                        output.accept(ModItems.BUTTER_SWORD);
                        output.accept(ModItems.BUTTER_PICKAXE);
                        output.accept(ModItems.BUTTER_AXE);
                        output.accept(ModItems.BUTTER_SHOVEL);
                        output.accept(ModItems.BUTTER_HOE);
                        output.accept(ModItems.BUTTER_HELMET);
                        output.accept(ModItems.BUTTER_CHESTPLATE);
                        output.accept(ModItems.BUTTER_LEGGINGS);
                        output.accept(ModItems.BUTTER_BOOTS);
                        output.accept(ModItems.RAW_BUTTERFISH);
                        output.accept(ModItems.BUTTER_BUCKET);
                        output.accept(ModItems.SPOILED_MILK_BUCKET);
                        output.accept(ModItems.MELTED_BUTTER_BUCKET);

                        output.accept(ModItems.BUTTERBEE_SPAWN_EGG);
                        output.accept(ModItems.CREAM_COW_SPAWN_EGG);
                        output.accept(ModItems.BUTTERFISH_SPAWN_EGG);
                        output.accept(ModItems.BUTTER_OCEAN_FISH_SPAWN_EGG);
                        output.accept(ModItems.BUTTERAGON_SPAWN_EGG);
                        output.accept(ModItems.CRUSTY_KING_SPAWN_EGG);
                        output.accept(ModItems.MR_BUTTERMAN_SPAWN_EGG);
                        output.accept(ModItems.BUTTER_BUG_SPAWN_EGG);

                        output.accept(ModBlocks.SALTED_BUTTER);
                        output.accept(ModBlocks.HARDENED_SALTED_BUTTER);
                        output.accept(ModBlocks.AGED_SALTED_BUTTER);
                        output.accept(ModBlocks.BUTTER_SAPLING);
                        output.accept(ModItems.SLICED_BREAD);
                        output.accept(ModItems.TOAST);
                        output.accept(ModItems.BUTTERED_TOAST);
                        output.accept(ModItems.BUTTER_BEACON);
                        output.accept(ModItems.BUTTER_SLUG_SPAWN_EGG);
                        output.accept(ModItems.SLIMER_SPAWN_EGG);
                        output.accept(ModItems.MEGA_SLIMER_SPAWN_EGG);

                        output.accept(ModItems.BUTTER_BOTTLE);
                        output.accept(ModItems.WHOLE_MILK_BUCKET);
                        output.accept(ModItems.HOT_CREAM_BUCKET);
                        output.accept(ModItems.DEEP_FRIED_BEEF);
                        output.accept(ModItems.DEEP_FRIED_PORKCHOP);
                        output.accept(ModItems.DEEP_FRIED_CHICKEN);
                        output.accept(ModItems.DEEP_FRIED_MUTTON);
                        output.accept(ModItems.DEEP_FRIED_RABBIT);
                        output.accept(ModItems.DEEP_FRIED_FISH);
                        output.accept(ModItems.DEEP_FRIED_BUTTERFISH);
                        output.accept(ModItems.CREAM_CROW_SPAWN_EGG);
                        output.accept(ModItems.FATTY_FALCON_SPAWN_EGG);

                        output.accept(ModItems.GREASY_GEM);
                        output.accept(ModItems.BUTTER_BOY_SPAWN_EGG);
                        output.accept(ModItems.GREASY_WORM_SPAWN_EGG);
                        output.accept(ModItems.GREASE_GUARDIAN_SPAWN_EGG);

                        output.accept(ModItems.GREASY_SADDLE);
                        output.accept(ModItems.BUTTER_HOG_SPAWN_EGG);

                        output.accept(ModBlocks.FROZEN_BUTTER);
                        output.accept(ModBlocks.WHIPPED_CREAM_LAYER);
                        output.accept(ModBlocks.ICE_CREAM_BLOCK);
                        output.accept(ModBlocks.BUTTERSCOTCH_BLOCK);
                        output.accept(ModItems.BUTTERBOY_COMPASS);
                        output.accept(ModItems.HEAVY_CREAM_BUCKET);
                        output.accept(ModItems.MARINATED_PORKCHOP);
                        output.accept(ModItems.COOKED_MARINATED_PORKCHOP);
                        output.accept(ModItems.BUTTERY_VENISON);
                        output.accept(ModItems.COOKED_BUTTERY_VENISON);
                        output.accept(ModItems.ICE_CREAM);
                        output.accept(ModItems.BUTTERSCOTCH);
                        output.accept(ModItems.LARD_LEECH_SPAWN_EGG);
                        output.accept(ModItems.OILY_OTTER_SPAWN_EGG);
                        output.accept(ModItems.SLIMY_STAG_SPAWN_EGG);

                        output.accept(ModItems.SLIPPERY_STONE);
                        output.accept(ModItems.BUTTER_BOUNCER_SPAWN_EGG);
                        output.accept(ModItems.SALTY_SNAKE_SPAWN_EGG);
                        output.accept(ModItems.BUTTER_BEAR_SPAWN_EGG);
                        output.accept(ModItems.SLIPPERY_SLOTH_SPAWN_EGG);
                        output.accept(ModItems.CREAMY_COYOTE_SPAWN_EGG);
                        output.accept(ModItems.BUTTERY_BAT_SPAWN_EGG);
                        output.accept(ModItems.SLIPPERY_SPIDER_SPAWN_EGG);
                        output.accept(ModItems.SLIPPERY_SCORPION_SPAWN_EGG);
                        output.accept(ModItems.SLIMY_FISH_SPAWN_EGG);

                        output.accept(ModBlocks.MOLDY_BUTTER);
                        output.accept(ModBlocks.SLIMY_SHRUB);
                        output.accept(ModBlocks.MARGARINE_MANGROVE_LOG);
                        output.accept(ModBlocks.MARGARINE_MANGROVE_PLANKS);
                        output.accept(ModBlocks.MARGARINE_MANGROVE_ROOTS);
                        output.accept(ModBlocks.MARGARINE_MANGROVE_LEAVES);
                        output.accept(ModBlocks.MARGARINE_MANGROVE_SAPLING);
                        output.accept(ModItems.EXPIRED_BUTTER_BUCKET);
                        output.accept(ModItems.GIANT_VELVET_STAG_SPAWN_EGG);
                        output.accept(ModItems.STINKY_SPOONBILL_SPAWN_EGG);
                        output.accept(ModItems.BUTTER_BEAVER_SPAWN_EGG);

                        output.accept(ModItems.GOOPY_GECKO_SPAWN_EGG);

                        output.accept(ModBlocks.CREAMY_CACTUS);
                        output.accept(ModBlocks.CRISPY_SHRUB);

                        output.accept(ModBlocks.SOGGY_BUTTER);
                        output.accept(ModItems.BOILING_BUTTER_BUCKET);

                        output.accept(ModBlocks.BUTTER_GEM_BLOCK);
                        output.accept(ModBlocks.SUMMONING_STATION);
                        output.accept(ModItems.DECAYING_HEART);
                        output.accept(ModItems.SYNTHETIC_SLIME);
                        output.accept(ModItems.OTTERS_EYE);
                        output.accept(ModItems.COWONCULUS_SPAWN_EGG);
                        output.accept(ModItems.BUTTER_OF_A_MILLION_YEARS);
                        output.accept(ModItems.MARINATED_BEEF);
                        output.accept(ModItems.BUTTERY_PLASMA_CANNON);
                    })
                    .build());

    public static void register() {
    }

    private ModCreativeTabs() {
    }
}