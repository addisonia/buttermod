package com.example.buttermod.util;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModDimensions;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModTags;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class ButterInteractions {
    public static void register() {
        // 1. Direct Milk Bucket / Whole Milk Bucket -> Empty Cauldron fix
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(Items.MILK_BUCKET) && !stack.is(ModItems.WHOLE_MILK_BUCKET)) {
                return InteractionResult.PASS;
            }
            BlockPos pos = hitResult.getBlockPos();
            if (!level.getBlockState(pos).is(Blocks.CAULDRON)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide) {
                level.setBlockAndUpdate(pos, ModBlocks.MILK_CAULDRON.defaultBlockState());
                level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
                player.awardStat(Stats.FILL_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
                if (!player.getAbilities().instabuild) {
                    player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.BUCKET)));
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        });

        // 2. Allow lying down in beds in the Butter Dimension regardless of daylight
        EntitySleepEvents.ALLOW_SLEEP_TIME.register((player, sleepingPos, vanillaResult) -> {
            if (player.level().dimension().equals(ModDimensions.BUTTER_DIMENSION_KEY)) {
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        });

        // 3. After lying in bed for ~3 seconds (60 ticks), wake player up nauseous + grant "Rested And Weary"
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.isSleeping()
                        && player.level().dimension().equals(ModDimensions.BUTTER_DIMENSION_KEY)
                        && player.getSleepTimer() >= 60) {
                    player.stopSleepInBed(true, true);
                    player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 260, 0));
                    ModAdvancements.grant(player, "rested_and_weary");
                    player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 0.9F, 0.7F);
                    player.displayClientMessage(
                            Component.literal("The thick buttery air makes you too nauseous to sleep!"), true);
                }
            }
        });

        // 4. Right-clicking Melted Butter with an empty Glass Bottle yields a Bottle of Butter
        UseItemCallback.EVENT.register((player, level, hand) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(Items.GLASS_BOTTLE)) {
                return InteractionResultHolder.pass(stack);
            }
            Vec3 eyePos = player.getEyePosition();
            Vec3 lookEnd = eyePos.add(player.getLookAngle().scale(player.blockInteractionRange()));
            BlockHitResult hit = level.clip(new ClipContext(
                    eyePos, lookEnd, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, player));

            if (hit.getType() == HitResult.Type.BLOCK) {
                BlockPos pos = hit.getBlockPos();
                if (level.mayInteract(player, pos)
                        && level.getFluidState(pos).is(ModTags.Fluids.MELTED_BUTTER)) {
                    level.playSound(player, player.getX(), player.getY(), player.getZ(),
                            SoundEvents.BOTTLE_FILL, SoundSource.NEUTRAL, 1.0F, 0.92F);
                    level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
                    player.awardStat(Stats.ITEM_USED.get(Items.GLASS_BOTTLE));
                    ItemStack result = ItemUtils.createFilledResult(
                            stack, player, new ItemStack(ModItems.BUTTER_BOTTLE));
                    return InteractionResultHolder.sidedSuccess(result, level.isClientSide());
                }
            }
            return InteractionResultHolder.pass(stack);
        });
    }

    private ButterInteractions() {}
}