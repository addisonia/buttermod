package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.Fluid;

public final class ModTags {
        public static final class Blocks {
                public static final TagKey<Block> BUTTER_PLANTABLE = TagKey.create(Registries.BLOCK,
                                ButterMod.id("butter_plantable"));
                public static final TagKey<Block> PORTAL_FRAME_BLOCKS = TagKey.create(Registries.BLOCK,
                                ButterMod.id("portal_frame_blocks"));

                private Blocks() {
                }
        }

        public static final class Fluids {
                public static final TagKey<Fluid> MELTED_BUTTER = TagKey.create(Registries.FLUID,
                                ButterMod.id("melted_butter"));
                public static final TagKey<Fluid> WHOLE_MILK = TagKey.create(Registries.FLUID,
                                ButterMod.id("whole_milk"));
                public static final TagKey<Fluid> HOT_CREAM = TagKey.create(Registries.FLUID,
                                ButterMod.id("hot_cream"));
                public static final TagKey<Fluid> HEAVY_CREAM = TagKey.create(Registries.FLUID,
                                ButterMod.id("heavy_cream"));

                public static final TagKey<Fluid> EXPIRED_BUTTER = TagKey.create(Registries.FLUID,
                                ButterMod.id("expired_butter"));

                private Fluids() {
                }
        }

        public static final class Structures {
                public static final TagKey<Structure> BUTTER_TEMPLE = TagKey.create(Registries.STRUCTURE,
                                ButterMod.id("butter_temple"));

                private Structures() {
                }
        }

        public static final TagKey<Fluid> BOILING_BUTTER = TagKey.create(Registries.FLUID,
                        ButterMod.id("boiling_butter"));

        private ModTags() {
        }
}