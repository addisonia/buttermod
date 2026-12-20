package com.example.buttermod.registry;

import com.example.buttermod.ButterMod;
import com.example.buttermod.menu.SummoningStationMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    public static final MenuType<SummoningStationMenu> SUMMONING_STATION = Registry.register(
            BuiltInRegistries.MENU,
            ButterMod.id("summoning_station"),
            new MenuType<>(SummoningStationMenu::new, FeatureFlags.VANILLA_SET));

    public static void register() {
    }

    private ModMenus() {
    }
}