package com.example.buttermod.item;

import com.example.buttermod.registry.ModDimensions;
import com.example.buttermod.util.ButterWorldData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class ButterboyCompassItem extends Item {
    public ButterboyCompassItem(Properties properties) {
        super(properties);
    }

    public static void updateTarget(ItemStack stack, BlockPos butterBoyPos) {
        if (butterBoyPos == null) {
            return;
        }
        GlobalPos target = GlobalPos.of(ModDimensions.BUTTER_DIMENSION_KEY, butterBoyPos);
        LodestoneTracker existing = stack.get(DataComponents.LODESTONE_TRACKER);
        if (existing == null || existing.target().isEmpty() || !existing.target().get().equals(target)) {
            stack.set(DataComponents.LODESTONE_TRACKER, new LodestoneTracker(Optional.of(target), false));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer sp && sp.getServer() != null) {
            ButterWorldData data = ButterWorldData.get(sp.getServer());
            if (data.lastButterBoyPos == null) {
                sp.displayClientMessage(
                        Component.literal("The compass spins wildly — Butter Boy hasn't appeared yet.")
                                .withStyle(ChatFormatting.YELLOW),
                        true);
            } else if (!level.dimension().equals(ModDimensions.BUTTER_DIMENSION_KEY)) {
                sp.displayClientMessage(
                        Component.literal("Butter Boy waits inside the Butter Dimension.")
                                .withStyle(ChatFormatting.GOLD),
                        true);
            } else {
                updateTarget(stack, data.lastButterBoyPos);
                int dist = (int) Math.round(Math.sqrt(sp.blockPosition().distSqr(data.lastButterBoyPos)));
                sp.displayClientMessage(
                        Component.literal("Butter Boy is " + dist + " blocks away.")
                                .withStyle(ChatFormatting.GOLD),
                        true);
            }
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}