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
                        output.accept(ModBlocks.BUTTERCRUNCH);
                        output.accept(ModBlocks.CREAMY_STONE);
                        output.accept(ModBlocks.WHIPPED_CREAM_BLOCK);
                        output.accept(ModBlocks.MARGARINE_TURF);
                        output.accept(ModBlocks.MARGARINE_SOIL);
                        output.accept(ModBlocks.BUTTERGRASS);
                        output.accept(ModBlocks.BUTTERCUP);
                        output.accept(ModItems.BUTTER_STICK);
                        output.accept(ModItems.BUTTERBALL);
                        output.accept(ModItems.BUTTERKNIFE);
                        output.accept(ModItems.RAW_BUTTERFISH);
                        output.accept(ModItems.BUTTER_BUCKET);
                        output.accept(ModItems.SPOILED_MILK_BUCKET);
                        output.accept(ModItems.MELTED_BUTTER_BUCKET);
                        output.accept(ModItems.BUTTERBEE_SPAWN_EGG);
                        output.accept(ModItems.CREAM_COW_SPAWN_EGG);
                        output.accept(ModItems.BUTTERFISH_SPAWN_EGG);
                        output.accept(ModItems.BUTTER_OCEAN_FISH_SPAWN_EGG);
                        output.accept(ModItems.BUTTERAGON_SPAWN_EGG);
                        output.accept(ModItems.BUTTER_BUG_SPAWN_EGG);
                    })
                    .build());

    public static void register() {}

    private ModCreativeTabs() {}
}