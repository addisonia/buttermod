package com.example.buttermod.registry;

import com.example.buttermod.block.SoggyButterBlock;
import com.example.buttermod.block.SummoningStationBlock;
import com.example.buttermod.ButterMod;
import com.example.buttermod.block.BoilingButterLiquidBlock;
import com.example.buttermod.block.ButterLeavesBlock;
import com.example.buttermod.block.ButterPortalBlock;
import com.example.buttermod.block.ButterSaplingBlock;
import com.example.buttermod.block.ButterSplashBlock;
import com.example.buttermod.block.ButtercupBlock;
import com.example.buttermod.block.ButtergrassBlock;
import com.example.buttermod.block.CreamyCactusBlock;
import com.example.buttermod.block.CrispyShrubBlock;
import com.example.buttermod.block.CushionedButterBlock;
import com.example.buttermod.block.ExpiredButterLiquidBlock;
import com.example.buttermod.block.MeltedButterLiquidBlock;
import com.example.buttermod.block.MilkCauldronBlock;
import com.example.buttermod.block.SlimyShrubBlock;
import com.example.buttermod.block.WhippedCreamLayerBlock;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.MangroveRootsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import com.example.buttermod.block.HotCreamLiquidBlock;
import com.example.buttermod.block.MargarineMangroveSaplingBlock;

public final class ModBlocks {
        // 40% fall damage mitigation
        public static final Block BUTTER_BLOCK = registerWithItem("butter_block",
                        new CushionedButterBlock(0.60F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.GOLD)
                                        .strength(0.8F, 1.5F)
                                        .friction(0.68F)
                                        .sound(SoundType.HONEY_BLOCK)));

        // 90% fall damage mitigation + squish landing sound + 50-block advancement
        public static final Block SOFT_BUTTER = registerWithItem("soft_butter",
                        new CushionedButterBlock(0.10F, true, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .strength(0.45F, 0.8F)
                                        .friction(0.68F)
                                        .sound(SoundType.HONEY_BLOCK)));

        // Hard butter & stone variants: 25% fall damage mitigation
        public static final Block HARDENED_BUTTER = registerWithItem("hardened_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_YELLOW)
                                        .strength(0.9F, 1.8F)
                                        .sound(SoundType.PACKED_MUD)));

        public static final Block CRACKED_BUTTER = registerWithItem("cracked_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.TERRACOTTA_YELLOW)
                                        .strength(0.75F, 1.2F)
                                        .sound(SoundType.PACKED_MUD)));

        // Salty Spines biome blocks
        public static final Block SALTED_BUTTER = registerWithItem("salted_butter",
                        new CushionedButterBlock(0.60F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .strength(0.85F, 1.6F)
                                        .sound(SoundType.HONEY_BLOCK)));

        public static final Block HARDENED_SALTED_BUTTER = registerWithItem("hardened_salted_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.QUARTZ)
                                        .strength(1.3F, 3.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.CALCITE)));

        public static final Block AGED_SALTED_BUTTER = registerWithItem("aged_salted_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.TERRACOTTA_WHITE)
                                        .strength(2.0F, 5.5F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.DRIPSTONE_BLOCK)));

        public static final Block BUTTERSTONE = registerWithItem("butterstone",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.TERRACOTTA_YELLOW)
                                        .strength(1.5F, 6.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.CALCITE)));

        public static final Block CONDENSED_BUTTER = registerWithItem("condensed_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.GOLD)
                                        .strength(2.2F, 6.5F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.DEEPSLATE)));

        public static final Block ULTRA_CONDENSED_BUTTER = registerWithItem("ultra_condensed_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_ORANGE)
                                        .strength(3.2F, 8.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.DEEPSLATE)));

        public static final Block CARBONIZED_BUTTER = registerWithItem("carbonized_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BROWN)
                                        .strength(4.0F, 9.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.BASALT)));

        public static final Block BUTTER_ORE = registerWithItem("butter_ore",
                        new DropExperienceBlock(UniformInt.of(3, 7), BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.GOLD)
                                        .strength(3.0F, 3.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.STONE)));

        public static final Block BUTTERCRUNCH = registerWithItem("buttercrunch",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.TERRACOTTA_ORANGE)
                                        .strength(1.1F, 2.5F)
                                        .sound(SoundType.TUFF)));

        public static final Block CREAMY_STONE = registerWithItem("creamy_stone",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.QUARTZ)
                                        .strength(1.6F, 6.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.CALCITE)));

        public static final Block WHIPPED_CREAM_BLOCK = registerWithItem("whipped_cream_block",
                        new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SNOW)
                                        .strength(0.35F, 0.5F)
                                        .sound(SoundType.SNOW)));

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

        // Carboniferous Butter Trees (with subtle butter drips & sapling)
        public static final Block BUTTER_LOG = registerWithItem("butter_log",
                        new RotatedPillarBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.WOOD)
                                        .strength(2.0F)
                                        .ignitedByLava()
                                        .sound(SoundType.WOOD)));

        public static final Block BUTTER_PLANKS = registerWithItem("butter_planks",
                        new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.GOLD)
                                        .strength(2.0F, 3.0F)
                                        .ignitedByLava()
                                        .sound(SoundType.WOOD)));

        public static final Block BUTTER_LEAVES = registerWithItem("butter_leaves",
                        new ButterLeavesBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_YELLOW)
                                        .strength(0.2F)
                                        .randomTicks()
                                        .sound(SoundType.GRASS)
                                        .noOcclusion()
                                        .isValidSpawn((state, level, pos, type) -> type == EntityType.OCELOT
                                                        || type == EntityType.PARROT)
                                        .isSuffocating((state, level, pos) -> false)
                                        .isViewBlocking((state, level, pos) -> false)
                                        .ignitedByLava()
                                        .pushReaction(PushReaction.DESTROY)
                                        .isRedstoneConductor((state, level, pos) -> false)));

        public static final Block BUTTER_SAPLING = registerWithItem("butter_sapling",
                        new ButterSaplingBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.PLANT)
                                        .noCollission()
                                        .randomTicks()
                                        .instabreak()
                                        .sound(SoundType.GRASS)
                                        .pushReaction(PushReaction.DESTROY)));

        public static final Block BUTTER_SPLASH = registerWithItem("butter_splash",
                        new ButterSplashBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.GOLD)
                                        .replaceable()
                                        .noCollission()
                                        .instabreak()
                                        .noOcclusion()
                                        .sound(SoundType.HONEY_BLOCK)
                                        .pushReaction(PushReaction.DESTROY)));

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

        public static final LiquidBlock LIQUID_MILK = registerWithoutItem("liquid_milk",
                        new MeltedButterLiquidBlock(ModFluids.LIQUID_MILK,
                                        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                                                        .mapColor(MapColor.SNOW)
                                                        .replaceable()
                                                        .noCollission()
                                                        .strength(100.0F)
                                                        .pushReaction(PushReaction.DESTROY)
                                                        .noLootTable()
                                                        .liquid()
                                                        .sound(SoundType.EMPTY)));

        public static final LiquidBlock HOT_CREAM = registerWithoutItem("hot_cream",
                        new HotCreamLiquidBlock(ModFluids.HOT_CREAM,
                                        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                                                        .mapColor(MapColor.SAND)
                                                        .replaceable()
                                                        .noCollission()
                                                        .strength(100.0F)
                                                        .lightLevel(state -> 7)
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

        public static final Block FROZEN_BUTTER = registerWithItem("frozen_butter",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.ICE)
                                        .strength(1.1F, 2.0F)
                                        .friction(0.96F)
                                        .sound(SoundType.GLASS)));

        public static final Block WHIPPED_CREAM_LAYER = registerWithItem("whipped_cream_layer",
                        new WhippedCreamLayerBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SNOW)
                                        .replaceable()
                                        .forceSolidOff()
                                        .randomTicks()
                                        .strength(0.15F)
                                        .sound(SoundType.SNOW)
                                        .isViewBlocking((state, level,
                                                        pos) -> state.getValue(SnowLayerBlock.LAYERS) >= 8)
                                        .pushReaction(PushReaction.DESTROY)));

        public static final Block ICE_CREAM_BLOCK = registerWithItem("ice_cream_block",
                        new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SNOW)
                                        .strength(0.45F, 0.6F)
                                        .sound(SoundType.SNOW)));

        public static final Block BUTTERSCOTCH_BLOCK = registerWithItem("butterscotch_block",
                        new CushionedButterBlock(0.75F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_ORANGE)
                                        .strength(1.3F, 3.0F)
                                        .requiresCorrectToolForDrops()
                                        .sound(SoundType.CALCITE)));

        public static final LiquidBlock HEAVY_CREAM = registerWithoutItem("heavy_cream",
                        new MeltedButterLiquidBlock(ModFluids.HEAVY_CREAM,
                                        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                                                        .mapColor(MapColor.SNOW)
                                                        .replaceable()
                                                        .noCollission()
                                                        .strength(100.0F)
                                                        .pushReaction(PushReaction.DESTROY)
                                                        .noLootTable()
                                                        .liquid()
                                                        .sound(SoundType.EMPTY)));

        private static <T extends Block> T registerWithItem(String name, T block) {
                T registered = registerWithoutItem(name, block);
                Registry.register(BuiltInRegistries.ITEM, ButterMod.id(name),
                                new BlockItem(registered, new Item.Properties()));
                return registered;
        }

        private static <T extends Block> T registerWithoutItem(String name, T block) {
                return Registry.register(BuiltInRegistries.BLOCK, ButterMod.id(name), block);
        }

        public static final Block MOLDY_BUTTER = registerWithItem("moldy_butter",
                        new CushionedButterBlock(0.60F, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_GREEN)
                                        .strength(0.65F, 1.0F)
                                        .sound(SoundType.MUD)));

        public static final Block SLIMY_SHRUB = registerWithItem("slimy_shrub",
                        new SlimyShrubBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.PLANT)
                                        .replaceable()
                                        .noCollission()
                                        .instabreak()
                                        .sound(SoundType.GRASS)
                                        .offsetType(BlockBehaviour.OffsetType.XZ)
                                        .ignitedByLava()
                                        .pushReaction(PushReaction.DESTROY)));

        public static final Block MARGARINE_MANGROVE_LOG = registerWithItem("margarine_mangrove_log",
                        new RotatedPillarBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_BROWN)
                                        .strength(2.0F)
                                        .ignitedByLava()
                                        .sound(SoundType.WOOD)));

        public static final Block MARGARINE_MANGROVE_PLANKS = registerWithItem("margarine_mangrove_planks",
                        new Block(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_LIGHT_GREEN)
                                        .strength(2.0F, 3.0F)
                                        .ignitedByLava()
                                        .sound(SoundType.WOOD)));

        public static final Block MARGARINE_MANGROVE_ROOTS = registerWithItem("margarine_mangrove_roots",
                        new MangroveRootsBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.WOOD)
                                        .strength(0.7F)
                                        .sound(SoundType.MANGROVE_ROOTS)
                                        .noOcclusion()
                                        .ignitedByLava()));

        public static final Block MARGARINE_MANGROVE_LEAVES = registerWithItem("margarine_mangrove_leaves",
                        new LeavesBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_GREEN)
                                        .strength(0.2F)
                                        .randomTicks()
                                        .sound(SoundType.GRASS)
                                        .noOcclusion()
                                        .isValidSpawn((state, level, pos, type) -> type == EntityType.OCELOT
                                                        || type == EntityType.PARROT)
                                        .isSuffocating((state, level, pos) -> false)
                                        .isViewBlocking((state, level, pos) -> false)
                                        .ignitedByLava()
                                        .pushReaction(PushReaction.DESTROY)
                                        .isRedstoneConductor((state, level, pos) -> false)));

        public static final Block MARGARINE_MANGROVE_SAPLING = registerWithItem("margarine_mangrove_sapling",
                        new MargarineMangroveSaplingBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.PLANT)
                                        .noCollission()
                                        .randomTicks()
                                        .instabreak()
                                        .sound(SoundType.GRASS)
                                        .pushReaction(PushReaction.DESTROY)));

        public static final LiquidBlock EXPIRED_BUTTER = registerWithoutItem("expired_butter",
                        new ExpiredButterLiquidBlock(ModFluids.EXPIRED_BUTTER,
                                        BlockBehaviour.Properties.ofFullCopy(Blocks.WATER)
                                                        .mapColor(MapColor.COLOR_GREEN)
                                                        .replaceable()
                                                        .noCollission()
                                                        .strength(100.0F)
                                                        .pushReaction(PushReaction.DESTROY)
                                                        .noLootTable()
                                                        .liquid()
                                                        .sound(SoundType.EMPTY)));

        public static final Block CREAMY_CACTUS = registerWithItem("creamy_cactus",
                        new CreamyCactusBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_YELLOW)
                                        .randomTicks()
                                        .strength(0.4F)
                                        .sound(SoundType.WOOL)
                                        .pushReaction(PushReaction.DESTROY)));

        public static final Block CRISPY_SHRUB = registerWithItem("crispy_shrub",
                        new CrispyShrubBlock(BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.SAND)
                                        .replaceable()
                                        .noCollission()
                                        .instabreak()
                                        .sound(SoundType.GRASS)
                                        .offsetType(BlockBehaviour.OffsetType.XZ)
                                        .ignitedByLava()
                                        .pushReaction(PushReaction.DESTROY)));

        public static final Block SOGGY_BUTTER = registerWithItem("soggy_butter",
                        new SoggyButterBlock(0.0F, true, BlockBehaviour.Properties.of()
                                        .mapColor(MapColor.COLOR_YELLOW)
                                        .strength(0.35F, 0.5F)
                                        .speedFactor(0.85F)
                                        .friction(0.72F)
                                        .noOcclusion()
                                        .sound(SoundType.HONEY_BLOCK)));

        public static final LiquidBlock BOILING_BUTTER = registerWithoutItem("boiling_butter",
                        new BoilingButterLiquidBlock(ModFluids.BOILING_BUTTER,
                                        BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA)
                                                        .mapColor(MapColor.COLOR_ORANGE)
                                                        .lightLevel(state -> 15)));

        public static final Block BUTTER_GEM_BLOCK = registerWithItem("butter_gem_block",
                        new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_BLOCK)
                                        .mapColor(MapColor.GOLD)
                                        .strength(5.0F, 6.0F)
                                        .requiresCorrectToolForDrops()));

        public static final Block SUMMONING_STATION = registerWithItem("summoning_station",
                        new SummoningStationBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN)
                                        .mapColor(MapColor.COLOR_PURPLE)
                                        .strength(8.0F, 1200.0F)
                                        .requiresCorrectToolForDrops()
                                        .lightLevel(state -> state.getValue(SummoningStationBlock.ACTIVE) ? 15 : 0)));

        public static void register() {
        }

        private ModBlocks() {
        }
}