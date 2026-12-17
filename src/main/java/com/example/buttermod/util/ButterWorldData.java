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
    public static final long TWO_HOURS_TICKS = 144_000L; // 2 hours in game ticks

    public static class PlayerHealthRecord {
        public int consecutiveButters = 0;
        public int heartDiseaseLevel = 0; // 0 = none, 1..5 = Heart Disease I..V
        public int minuteTickCounter = 0;
        public boolean hasType2Diabetes = false;
        // [gameTime, cholesterolPoints] where 6 points = 1 deep-fried food equivalent
        public final List<long[]> intakeHistory = new ArrayList<>();
        // [gameTime, sugarEquivalents]
        public final List<long[]> sugarHistory = new ArrayList<>();

        public void pruneOld(List<long[]> list, long now) {
            Iterator<long[]> it = list.iterator();
            while (it.hasNext()) {
                if (now - it.next()[0] > TWO_HOURS_TICKS) {
                    it.remove();
                }
            }
        }

        public int totalCholesterolPoints(long now) {
            pruneOld(this.intakeHistory, now);
            int sum = 0;
            for (long[] entry : this.intakeHistory) {
                sum += (int) entry[1];
            }
            return sum;
        }

        public int totalSugarPoints(long now) {
            pruneOld(this.sugarHistory, now);
            int sum = 0;
            for (long[] entry : this.sugarHistory) {
                sum += (int) entry[1];
            }
            return sum;
        }
    }

    private final Map<UUID, PlayerHealthRecord> playerHealth = new HashMap<>();
    private final Set<UUID> butterDimVisitors = new HashSet<>();
    private final Set<UUID> compassRecipients = new HashSet<>();

    @Nullable
    public BlockPos lastButterBoyPos = null;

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

    public boolean markReceivedCompass(UUID uuid) {
        boolean firstTime = this.compassRecipients.add(uuid);
        if (firstTime) {
            this.setDirty();
        }
        return firstTime;
    }

    public void updateButterBoyPos(BlockPos pos) {
        if (this.lastButterBoyPos == null || !this.lastButterBoyPos.equals(pos)) {
            this.lastButterBoyPos = pos.immutable();
            this.setDirty();
        }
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
            pt.putBoolean("Diabetes", rec.hasType2Diabetes);

            ListTag hist = new ListTag();
            for (long[] h : rec.intakeHistory) {
                CompoundTag ht = new CompoundTag();
                ht.putLong("T", h[0]);
                ht.putInt("P", (int) h[1]);
                hist.add(ht);
            }
            pt.put("History", hist);

            ListTag sHist = new ListTag();
            for (long[] h : rec.sugarHistory) {
                CompoundTag ht = new CompoundTag();
                ht.putLong("T", h[0]);
                ht.putInt("P", (int) h[1]);
                sHist.add(ht);
            }
            pt.put("SugarHistory", sHist);
            playersTag.add(pt);
        }
        tag.put("Players", playersTag);

        ListTag visitors = new ListTag();
        for (UUID u : this.butterDimVisitors) {
            visitors.add(StringTag.valueOf(u.toString()));
        }
        tag.put("Visitors", visitors);

        ListTag compasses = new ListTag();
        for (UUID u : this.compassRecipients) {
            compasses.add(StringTag.valueOf(u.toString()));
        }
        tag.put("Compasses", compasses);

        if (this.lastButterBoyPos != null) {
            tag.putInt("BoyX", this.lastButterBoyPos.getX());
            tag.putInt("BoyY", this.lastButterBoyPos.getY());
            tag.putInt("BoyZ", this.lastButterBoyPos.getZ());
        }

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
            rec.hasType2Diabetes = pt.getBoolean("Diabetes");

            ListTag hist = pt.getList("History", Tag.TAG_COMPOUND);
            for (int j = 0; j < hist.size(); j++) {
                CompoundTag ht = hist.getCompound(j);
                rec.intakeHistory.add(new long[]{ht.getLong("T"), ht.getInt("P")});
            }
            ListTag sHist = pt.getList("SugarHistory", Tag.TAG_COMPOUND);
            for (int j = 0; j < sHist.size(); j++) {
                CompoundTag ht = sHist.getCompound(j);
                rec.sugarHistory.add(new long[]{ht.getLong("T"), ht.getInt("P")});
            }
        }

        ListTag visitors = tag.getList("Visitors", Tag.TAG_STRING);
        for (int i = 0; i < visitors.size(); i++) {
            try {
                data.butterDimVisitors.add(UUID.fromString(visitors.getString(i)));
            } catch (IllegalArgumentException ignored) {}
        }

        ListTag compasses = tag.getList("Compasses", Tag.TAG_STRING);
        for (int i = 0; i < compasses.size(); i++) {
            try {
                data.compassRecipients.add(UUID.fromString(compasses.getString(i)));
            } catch (IllegalArgumentException ignored) {}
        }

        if (tag.contains("BoyX")) {
            data.lastButterBoyPos = new BlockPos(tag.getInt("BoyX"), tag.getInt("BoyY"), tag.getInt("BoyZ"));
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