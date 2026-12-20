package com.example.buttermod.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

public class CowonculusWorldData extends SavedData {
    private static final String DATA_NAME = "buttermod_cowonculus_progress";
    private boolean mrButtermanDefeated = false;

    public static CowonculusWorldData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new Factory<>(CowonculusWorldData::new, CowonculusWorldData::load, null),
                DATA_NAME);
    }

    public boolean isMrButtermanDefeated() {
        return this.mrButtermanDefeated;
    }

    public void setMrButtermanDefeated(boolean defeated) {
        if (this.mrButtermanDefeated != defeated) {
            this.mrButtermanDefeated = defeated;
            this.setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putBoolean("MrButtermanDefeated", this.mrButtermanDefeated);
        return tag;
    }

    public static CowonculusWorldData load(CompoundTag tag, HolderLookup.Provider registries) {
        CowonculusWorldData data = new CowonculusWorldData();
        data.mrButtermanDefeated = tag.getBoolean("MrButtermanDefeated");
        return data;
    }
}