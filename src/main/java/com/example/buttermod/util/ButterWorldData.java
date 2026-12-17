package com.example.buttermod.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ButterWorldData extends SavedData {
    private static final String DATA_NAME = "buttermod_world_data";
    public static final long TWO_HOURS_TICKS = 144_000L; // 2 * 60 * 60 * 20

    public static class PlayerHealthRecord {
        public int consecutiveButters = 0;
        public int heartDiseaseLevel = 0; // 0 = none, 1 = I, 2 = II, 3 = III
        public int minuteTickCounter = 0;
        public final List<long[]> intakeHistory = new ArrayList<>(); // [gameTime, butterPoints]

        public void pruneOld(long now) {
            Iterator<long[]> it = this.intakeHistory.iterator();
            while (it.hasNext()) {
                if (now - it.next()[0] > TWO_HOURS_TICKS) {
                    it.remove();
                }
            }
        }

        public int totalPoints(long now) {
            pruneOld(now);
            int sum = 0;
            for (long[] entry : this.intakeHistory) {
                sum += (int) entry[1];
            }
            return sum;
        }
    }

    private final Map<UUID, PlayerHealthRecord> playerHealth = new HashMap<>();
    private final Set<UUID> butterDimVisitors = new HashSet<>();

    // Active Butter Boy vengeance event
    public boolean revengeActive = false;
    @Nullable
    public BlockPos butterBoyRespawnPos = null;
    public final Set<UUID> activeWorms = new HashSet<>();

    public static ButterWorldData get(MinecraftServer server) {
        ServerLevel overworld = server.overworld();
        return overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(ButterWorldData::new, ButterWorldData::load, null),
                DATA_NAME);
    }

    public PlayerHealthRecord getHealth(UUID uuid) {
        return this.playerHealth.computeIfAbsent(uuid, k -> new PlayerHealthRecord());
    }

    public boolean markVisitedButterDimension(UUID uuid) {
        boolean firstTime = this.butterDimVisitors.add(uuid);
        if (firstTime) {
            this.setDirty();
        }
        return firstTime;
    }

    public void startButterBoyRevenge(BlockPos deathPos, List<UUID> wormIds) {
        this.revengeActive = true;
        this.butterBoyRespawnPos = deathPos.immutable();
        this.activeWorms.clear();
        this.activeWorms.addAll(wormIds);
        this.setDirty();
    }

    public void clearButterBoyRevenge() {
        this.revengeActive = false;
        this.butterBoyRespawnPos = null;
        this.activeWorms.clear();
        this.setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag playersTag = new ListTag();
        for (Map.Entry<UUID, PlayerHealthRecord> entry : this.playerHealth.entrySet()) {
            CompoundTag pt = new CompoundTag();
            pt.putUUID("UUID", entry.getKey());
            PlayerHealthRecord rec = entry.getValue();
            pt.putInt("Streak", rec.consecutiveButters);
            pt.putInt("HDLevel", rec.heartDiseaseLevel);
            pt.putInt("MinTick", rec.minuteTickCounter);

            ListTag hist = new ListTag();
            for (long[] h : rec.intakeHistory) {
                CompoundTag ht = new CompoundTag();
                ht.putLong("T", h[0]);
                ht.putInt("P", (int) h[1]);
                hist.add(ht);
            }
            pt.put("History", hist);
            playersTag.add(pt);
        }
        tag.put("Players", playersTag);

        ListTag visitors = new ListTag();
        for (UUID u : this.butterDimVisitors) {
            visitors.add(StringTag.valueOf(u.toString()));
        }
        tag.put("Visitors", visitors);

        tag.putBoolean("RevengeActive", this.revengeActive);
        if (this.butterBoyRespawnPos != null) {
            tag.putInt("RespawnX", this.butterBoyRespawnPos.getX());
            tag.putInt("RespawnY", this.butterBoyRespawnPos.getY());
            tag.putInt("RespawnZ", this.butterBoyRespawnPos.getZ());
        }
        ListTag worms = new ListTag();
        for (UUID w : this.activeWorms) {
            worms.add(StringTag.valueOf(w.toString()));
        }
        tag.put("ActiveWorms", worms);

        return tag;
    }

    public static ButterWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        ButterWorldData data = new ButterWorldData();

        ListTag playersTag = tag.getList("Players", Tag.TAG_COMPOUND);
        for (int i = 0; i < playersTag.size(); i++) {
            CompoundTag pt = playersTag.getCompound(i);
            UUID uuid = pt.getUUID("UUID");
            PlayerHealthRecord rec = data.getHealth(uuid);
            rec.consecutiveButters = pt.getInt("Streak");
            rec.heartDiseaseLevel = pt.getInt("HDLevel");
            rec.minuteTickCounter = pt.getInt("MinTick");

            ListTag hist = pt.getList("History", Tag.TAG_COMPOUND);
            for (int j = 0; j < hist.size(); j++) {
                CompoundTag ht = hist.getCompound(j);
                rec.intakeHistory.add(new long[]{ht.getLong("T"), ht.getInt("P")});
            }
        }

        ListTag visitors = tag.getList("Visitors", Tag.TAG_STRING);
        for (int i = 0; i < visitors.size(); i++) {
            try {
                data.butterDimVisitors.add(UUID.fromString(visitors.getString(i)));
            } catch (IllegalArgumentException ignored) {}
        }

        data.revengeActive = tag.getBoolean("RevengeActive");
        if (tag.contains("RespawnX")) {
            data.butterBoyRespawnPos = new BlockPos(
                    tag.getInt("RespawnX"),
                    tag.getInt("RespawnY"),
                    tag.getInt("RespawnZ"));
        }
        ListTag worms = tag.getList("ActiveWorms", Tag.TAG_STRING);
        for (int i = 0; i < worms.size(); i++) {
            try {
                data.activeWorms.add(UUID.fromString(worms.getString(i)));
            } catch (IllegalArgumentException ignored) {}
        }

        return data;
    }
}