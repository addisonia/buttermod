package com.example.buttermod.entity;

import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ButterBoatEntity extends Boat {
    public ButterBoatEntity(EntityType<? extends Boat> entityType, Level level) {
        super(entityType, level);
    }

    public ButterBoatEntity(Level level, double x, double y, double z) {
        this(ModEntities.BUTTER_BOAT, level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    @Override
    public Item getDropItem() {
        return ModItems.BUTTER_BOAT;
    }
}