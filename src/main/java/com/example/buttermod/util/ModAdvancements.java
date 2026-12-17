package com.example.buttermod.util;

import com.example.buttermod.ButterMod;
import com.example.buttermod.registry.ModTags;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageTypes;

public final class ModAdvancements {
    public static void grant(ServerPlayer player, String id) {
        if (player == null || player.getServer() == null) {
            return;
        }
        AdvancementHolder holder = player.getServer().getAdvancements().get(ButterMod.id(id));
        if (holder == null) {
            return;
        }
        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        if (!progress.isDone()) {
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(holder, criterion);
            }
        }
    }

    public static void registerEvents() {
        // "All Buttered Up!" when equipping a full set of Butter Armor
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 10 != 0) {
                return;
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (ButterArmorHelper.hasFullButterArmor(player)) {
                    grant(player, "all_buttered_up");
                }
            }
        });

        // "Saturated Fatty" when drowning in Melted Butter
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer player && damageSource.is(DamageTypes.DROWN)) {
                boolean inButter = player.isEyeInFluid(ModTags.Fluids.MELTED_BUTTER)
                        || player.level().getFluidState(player.blockPosition()).is(ModTags.Fluids.MELTED_BUTTER)
                        || player.level().getFluidState(player.blockPosition().above()).is(ModTags.Fluids.MELTED_BUTTER);
                if (inButter) {
                    grant(player, "saturated_fatty");
                }
            }
        });
    }

    private ModAdvancements() {}
}