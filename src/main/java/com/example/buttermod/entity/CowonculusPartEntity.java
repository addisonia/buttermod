package com.example.buttermod.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class CowonculusPartEntity extends Entity {
    private static final EntityDataAccessor<Float> DATA_WIDTH = SynchedEntityData.defineId(CowonculusPartEntity.class,
            EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> DATA_HEIGHT = SynchedEntityData.defineId(CowonculusPartEntity.class,
            EntityDataSerializers.FLOAT);

    @Nullable
    private CowonculusEntity parent;
    private String partName = "body";

    public CowonculusPartEntity(EntityType<? extends CowonculusPartEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public void configure(CowonculusEntity parent, String partName, float width, float height) {
        this.parent = parent;
        this.partName = partName;
        this.entityData.set(DATA_WIDTH, width);
        this.entityData.set(DATA_HEIGHT, height);
        this.refreshDimensions();
        this.setBoundingBox(this.makeBoundingBox());
    }

    public String getPartName() {
        return this.partName;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_WIDTH, 16.0F);
        builder.define(DATA_HEIGHT, 16.0F);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_WIDTH.equals(key) || DATA_HEIGHT.equals(key)) {
            this.refreshDimensions();
            this.setBoundingBox(this.makeBoundingBox());
        }
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.scalable(this.entityData.get(DATA_WIDTH), this.entityData.get(DATA_HEIGHT));
    }

    @Override
    public void tick() {
        // Skip super.tick()/baseTick() to avoid scanning millions of fluid blocks
        // inside giant AABBs
        this.firstTick = false;
        this.tickCount++;
        this.xo = this.getX();
        this.yo = this.getY();
        this.zo = this.getZ();
        if (!this.level().isClientSide && (this.parent == null || !this.parent.isAlive() || this.parent.isRemoved())) {
            this.discard();
        }
    }

    @Override
    protected boolean updateInWaterStateAndDoFluidPushing() {
        return false;
    }

    @Override
    protected void checkInsideBlocks() {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean isAttackable() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || this.parent == null) {
            return false;
        }
        return this.parent.hurtFromPart(this, source, amount);
    }

    @Override
    public boolean is(Entity entity) {
        return this == entity || this.parent == entity;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        // Must return true so F3+B renders the full cow-shaped multi-part wireframe
        // silhouette
        return distance < 640.0 * 640.0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
    }
}