package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.entity.SlimyStagEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ButterCommands {
    private static final String ZOO_TAG = "butterzoo_mob";
    private static final double MAX_ROW_WIDTH = 42.0;

    private record ShowcaseEntry(Mob mob, String customLabel, float minWidth, boolean elevate) {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("butterzoo")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> spawnZoo(ctx.getSource(), true))
                        .then(Commands.literal("frozen")
                                .executes(ctx -> spawnZoo(ctx.getSource(), true)))
                        .then(Commands.literal("live")
                                .executes(ctx -> spawnZoo(ctx.getSource(), false)))
                        .then(Commands.literal("clear")
                                .executes(ctx -> clearZoo(ctx.getSource())))));
    }

    @SuppressWarnings("deprecation")
    private static int spawnZoo(CommandSourceStack source, boolean frozen) {
        ServerLevel level = source.getLevel();
        Vec3 origin = source.getPosition();
        BlockPos originPos = BlockPos.containing(origin);

        // Clear previous showcase mobs so re-running stays clean
        clearTaggedMobs(level);

        List<ResourceLocation> entityIds = BuiltInRegistries.ENTITY_TYPE.keySet().stream()
                .filter(id -> ButterMod.MOD_ID.equals(id.getNamespace()))
                .sorted(Comparator.comparing(ResourceLocation::getPath))
                .toList();

        List<ShowcaseEntry> entries = new ArrayList<>();
        for (ResourceLocation id : entityIds) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
            Entity created = type.create(level);
            if (!(created instanceof Mob mob)) {
                continue;
            }

            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(originPos), MobSpawnType.COMMAND, null);
            boolean aquatic = type.getCategory() == MobCategory.WATER_AMBIENT
                    || type.getCategory() == MobCategory.WATER_CREATURE
                    || id.getPath().equals("butteragon")
                    || id.getPath().equals("crusty_king");

            if (mob instanceof SlimyStagEntity stag) {
                stag.setVariant(0);
                entries.add(new ShowcaseEntry(stag, null, 0.0F, false));

                SlimyStagEntity giant = ModEntities.SLIMY_STAG.create(level);
                if (giant != null) {
                    giant.finalizeSpawn(level, level.getCurrentDifficultyAt(originPos), MobSpawnType.COMMAND, null);
                    giant.setVariant(SlimyStagEntity.VARIANT_GIANT_VELVET);
                    entries.add(new ShowcaseEntry(giant, "Giant Velvet Antler Stag", 3.2F, false));
                }
            } else {
                entries.add(new ShowcaseEntry(mob, null, 0.0F, aquatic));
            }
        }

        // Lay out rows ahead (+Z), automatically spaced by each mob's hitbox width
        double startX = origin.x;
        double baseY = origin.y;
        double cursorX = 0.0;
        double cursorZ = 5.0;
        double rowDepth = 0.0;

        int spawned = 0;
        for (ShowcaseEntry entry : entries) {
            Mob mob = entry.mob();
            float width = Math.max(mob.getBbWidth(), entry.minWidth());
            double slotWidth = Math.max(3.0, width + 1.8);
            double slotDepth = Math.max(3.5, width + 2.0);

            if (cursorX > 0.0 && cursorX + slotWidth > MAX_ROW_WIDTH) {
                cursorX = 0.0;
                cursorZ += rowDepth + 2.5;
                rowDepth = 0.0;
            }

            double x = startX + cursorX + (slotWidth * 0.5);
            double y = baseY + (entry.elevate() && frozen ? 0.5 : 0.0);
            double z = origin.z + cursorZ + (slotDepth * 0.5);

            // Face north (180 deg) toward where you ran the command
            float yaw = 180.0F;
            mob.moveTo(x, y, z, yaw, 0.0F);
            mob.setYHeadRot(yaw);
            mob.setYBodyRot(yaw);
            mob.yRotO = yaw;
            mob.yHeadRotO = yaw;
            mob.yBodyRotO = yaw;

            mob.addTag(ZOO_TAG);
            mob.setPersistenceRequired();
            mob.setInvulnerable(true);
            mob.setNoAi(frozen);
            mob.setNoGravity(frozen);
            mob.setSilent(frozen);

            Component label = entry.customLabel() != null
                    ? Component.literal(entry.customLabel()).withStyle(ChatFormatting.GOLD)
                    : mob.getType().getDescription().copy().withStyle(ChatFormatting.YELLOW);
            mob.setCustomName(label);
            mob.setCustomNameVisible(true);

            level.addFreshEntity(mob);
            spawned++;

            cursorX += slotWidth;
            rowDepth = Math.max(rowDepth, slotDepth);
        }

        final int total = spawned;
        String mode = frozen ? "frozen showcase" : "live AI";
        source.sendSuccess(() -> Component.literal(
                "Spawned " + total + " Butter Mod mobs in " + mode + " mode! Use /butterzoo clear to remove them.")
                .withStyle(ChatFormatting.GOLD), false);
        return total;
    }

    private static int clearZoo(CommandSourceStack source) {
        int removed = clearTaggedMobs(source.getLevel());
        source.sendSuccess(() -> Component.literal("Cleared " + removed + " Butter Zoo mobs.")
                .withStyle(ChatFormatting.YELLOW), false);
        return removed;
    }

    private static int clearTaggedMobs(ServerLevel level) {
        List<Entity> toRemove = new ArrayList<>();
        for (Entity entity : level.getAllEntities()) {
            if (entity.getTags().contains(ZOO_TAG)) {
                toRemove.add(entity);
            }
        }
        toRemove.forEach(Entity::discard);
        return toRemove.size();
    }

    private ButterCommands() {}
}