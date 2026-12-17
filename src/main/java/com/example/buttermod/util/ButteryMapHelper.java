package com.example.buttermod.util;

import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public final class ButteryMapHelper {
    public static ItemStack createButteryMap(ServerLevel level, BlockPos origin) {
        BlockPos templePos = level.findNearestMapStructure(ModTags.Structures.BUTTER_TEMPLE, origin, 250, false);
        if (templePos == null) {
            return ItemStack.EMPTY;
        }

        ItemStack map = MapItem.create(level, templePos.getX(), templePos.getZ(), (byte) 2, true, true);
        MapItem.renderBiomePreviewMap(level, map);
        MapItemSavedData.addTargetDecoration(map, templePos, "+", MapDecorationTypes.RED_X);
        map.set(DataComponents.ITEM_NAME, Component.translatable("item.buttermod.buttery_map"));
        map.set(DataComponents.MAP_COLOR, new MapItemColor(0xF5C838));
        return map;
    }

    private ButteryMapHelper() {}
}