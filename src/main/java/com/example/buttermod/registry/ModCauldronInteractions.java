package com.example.buttermod.registry;

import com.example.buttermod.util.ModAdvancements;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ModCauldronInteractions {
        public static final CauldronInteraction.InteractionMap MILK = CauldronInteraction
                        .newInteractionMap("buttermod:milk");
        public static final CauldronInteraction.InteractionMap BUTTER = CauldronInteraction
                        .newInteractionMap("buttermod:butter");
        public static final CauldronInteraction.InteractionMap SPOILED_MILK = CauldronInteraction
                        .newInteractionMap("buttermod:spoiled_milk");

        public static void register() {
                CauldronInteraction.EMPTY.map().put(ModItems.WHOLE_MILK_BUCKET,
                                (state, level, pos, player, hand, stack) -> CauldronInteraction.emptyBucket(
                                                level, pos, player, hand, stack,
                                                ModBlocks.MILK_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY));

                MILK.map().put(Items.BUCKET,
                                (state, level, pos, player, hand, stack) -> CauldronInteraction.fillBucket(
                                                state, level, pos, player, hand, stack,
                                                new ItemStack(Items.MILK_BUCKET), s -> true, SoundEvents.BUCKET_FILL));

                BUTTER.map().put(Items.BUCKET, (state, level, pos, player, hand, stack) -> {
                        ItemInteractionResult res = CauldronInteraction.fillBucket(
                                        state, level, pos, player, hand, stack,
                                        new ItemStack(ModItems.BUTTER_BUCKET), s -> true,
                                        SoundEvents.HONEY_BLOCK_BREAK);
                        if (res.consumesAction() && !level.isClientSide && player instanceof ServerPlayer sp) {
                                ModAdvancements.grant(sp, "fine_wine");
                        }
                        return res;
                });

                SPOILED_MILK.map().put(Items.BUCKET, (state, level, pos, player, hand, stack) -> {
                        ItemInteractionResult res = CauldronInteraction.fillBucket(
                                        state, level, pos, player, hand, stack,
                                        new ItemStack(ModItems.SPOILED_MILK_BUCKET), s -> true,
                                        SoundEvents.BUCKET_FILL);
                        if (res.consumesAction() && !level.isClientSide && player instanceof ServerPlayer sp) {
                                ModAdvancements.grant(sp, "not_fine_wine");
                        }
                        return res;
                });
        }

        private ModCauldronInteractions() {
        }
}