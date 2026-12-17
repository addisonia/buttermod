package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.block.ButterPortalBlock;
import com.example.buttermod.block.ButtercupBlock;
import com.example.buttermod.block.ButtergrassBlock;
import com.example.buttermod.block.MeltedButterLiquidBlock;
import com.example.buttermod.block.MilkCauldronBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    // Portal frame block (crafted from 9 sticks of butter)
    public static final Block BUTTER_BLOCK = registerWithItem("butter_block",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(0.8F, 1.5F)
                    .friction(0.68F)
                    .sound(SoundType.HONEY_BLOCK)));

    // Butter Bay terrain blocks
    public static final Block HARDENED_BUTTER = registerWithItem("hardened_butter",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .strength(0.9F, 1.8F)
                    .sound(SoundType.PACKED_MUD)));

    public static final Block SOFT_BUTTER = registerWithItem("soft_butter",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.45F, 0.8F)
                    .friction(0.68F)
                    .sound(SoundType.HONEY_BLOCK)));

    public static final Block CRACKED_BUTTER = registerWithItem("cracked_butter",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(0.75F, 1.2F)
                    .sound(SoundType.PACKED_MUD)));

    public static final Block BUTTERSTONE = registerWithItem("butterstone",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_YELLOW)
                    .strength(1.5F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)));

    public static final Block BUTTERCRUNCH = registerWithItem("buttercrunch",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(1.1F, 2.5F)
                    .sound(SoundType.TUFF)));

    // Creamy Cliffs blocks
    public static final Block CREAMY_STONE = registerWithItem("creamy_stone",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.QUARTZ)
                    .strength(1.6F, 6.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.CALCITE)));

    public static final Block WHIPPED_CREAM_BLOCK = registerWithItem("whipped_cream_block",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SNOW)
                    .strength(0.35F, 0.5F)
                    .sound(SoundType.SNOW)));

    // Margarine Meadows blocks & plants
    public static final Block MARGARINE_TURF = registerWithItem("margarine_turf",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_GREEN)
                    .strength(0.65F, 0.8F)
                    .sound(SoundType.MOSS)));

    public static final Block MARGARINE_SOIL = registerWithItem("margarine_soil",
            new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.55F, 0.7F)
                    .sound(SoundType.ROOTED_DIRT)));

    public static final Block BUTTERGRASS = registerWithItem("buttergrass",
            new ButtergrassBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .replaceable()
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)));

    public static final Block BUTTERCUP = registerWithItem("buttercup",
            new ButtercupBlock(MobEffects.MOVEMENT_SPEED, 6.0F, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_YELLOW)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY)));

    // Fluid & portal blocks (no BlockItem)
    public static final LiquidBlock MELTED_BUTTER = registerWithoutItem("melted_butter",
            new MeltedButterLiquidBlock(ModFluids.MELTED_BUTTER,
                    BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                            .mapColor(MapColor.GOLD)
                            .replaceable()
                            .noCollission()
                            .strength(100.0F)
                            .pushReaction(PushReaction.DESTROY)
                            .noLootTable()
                            .liquid()
                            .sound(SoundType.EMPTY)));

    public static final Block BUTTER_PORTAL = registerWithoutItem("butter_portal",
            new ButterPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .noCollission()
                    .strength(-1.0F)
                    .sound(SoundType.GLASS)
                    .lightLevel(state -> 11)
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)));

    public static final Block MILK_CAULDRON = registerWithoutItem("milk_cauldron",
            new MilkCauldronBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)));

    public static final Block BUTTER_CAULDRON = registerWithoutItem("butter_cauldron",
            new MilkCauldronBlock.Butter(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)));

    public static final Block SPOILED_MILK_CAULDRON = registerWithoutItem("spoiled_milk_cauldron",
            new MilkCauldronBlock.SpoiledMilk(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)));

    private static <T extends Block> T registerWithItem(String name, T block) {
        T registered = registerWithoutItem(name, block);
        Registry.register(BuiltInRegistries.ITEM, ButterMod.id(name),
                new BlockItem(registered, new Item.Properties()));
        return registered;
    }

    private static <T extends Block> T registerWithoutItem(String name, T block) {
        return Registry.register(BuiltInRegistries.BLOCK, ButterMod.id(name), block);
    }

    public static void register() {}

    private ModBlocks() {}
}