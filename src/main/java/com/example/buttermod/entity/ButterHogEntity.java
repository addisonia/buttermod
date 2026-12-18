package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PlayerRideable;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ButterHogEntity extends Animal implements PlayerRideable {
    private static final EntityDataAccessor<Boolean> DATA_SADDLED =
            SynchedEntityData.defineId(ButterHogEntity.class, EntityDataSerializers.BOOLEAN);

    public ButterHogEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 44.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.STEP_HEIGHT, 1.25)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SADDLED, false);
    }

    public boolean isSaddled() {
        return this.entityData.get(DATA_SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.entityData.set(DATA_SADDLED, saddled);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.35));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.15, this::isFood, false));
        this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85));
        this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.BUTTERBALL)
                || stack.is(ModItems.BUTTER_STICK)
                || stack.is(ModBlocks.BUTTERGRASS.asItem())
                || stack.is(ModBlocks.BUTTERCUP.asItem());
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.BUTTER_HOG.create(level);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Equip Greasy Saddle
        if (stack.is(ModItems.GREASY_SADDLE) && !this.isSaddled() && !this.isBaby()) {
            if (!this.level().isClientSide) {
                this.setSaddled(true);
                stack.consume(1, player);
                this.level().playSound(null, this, SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 1.0F, 0.9F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Sneak + empty hand removes Greasy Saddle when nobody is riding
        if (player.isSecondaryUseActive() && stack.isEmpty() && this.isSaddled() && this.getPassengers().isEmpty()) {
            if (!this.level().isClientSide) {
                this.setSaddled(false);
                ItemStack saddle = new ItemStack(ModItems.GREASY_SADDLE);
                if (!player.getInventory().add(saddle)) {
                    player.drop(saddle, false);
                }
                this.level().playSound(null, this, SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 0.9F, 1.15F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Feed/breed first if holding food
        if (this.isFood(stack)) {
            return super.mobInteract(player, hand);
        }

        // Mount up to 2 players when equipped with a Greasy Saddle
        if (this.isSaddled() && !this.isBaby() && this.getPassengers().size() < 2) {
            if (!this.level().isClientSide) {
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.isSaddled() && this.getPassengers().size() < 2;
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isSaddled() && this.getFirstPassenger() instanceof LivingEntity living) {
            return living;
        }
        return null;
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setRot(player.getYRot(), player.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();
    }

    @Override
    protected Vec3 getRiddenInput(Player player, Vec3 travelVector) {
        float strafe = player.xxa * 0.55F;
        float forward = player.zza;
        if (forward <= 0.0F) {
            forward *= 0.35F;
        }
        return new Vec3(strafe, 0.0, forward);
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        int index = this.getPassengers().indexOf(passenger);
        if (index < 0) {
            return;
        }
        // Front seat (driver) and back seat (2nd player) along the broad hog back
        float forwardOffset = (index == 0) ? 0.52F : -0.62F;
        float rad = this.yBodyRot * ((float) Math.PI / 180.0F);
        double dx = -Mth.sin(rad) * forwardOffset;
        double dz = Mth.cos(rad) * forwardOffset;
        double seatY = this.getY() + 1.52;
        callback.accept(passenger, this.getX() + dx, seatY, this.getZ() + dz);
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (this.isSaddled()) {
            this.spawnAtLocation(ModItems.GREASY_SADDLE);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("Saddled", this.isSaddled());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setSaddled(compound.getBoolean("Saddled"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.BUTTER_HOG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.BUTTER_HOG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BUTTER_HOG_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        this.playSound(SoundEvents.HOGLIN_STEP, 0.25F, 0.85F);
    }

    @Override
    public float getVoicePitch() {
        return 0.78F + this.random.nextFloat() * 0.14F;
    }

    public static boolean canHogSpawn(EntityType<ButterHogEntity> type, ServerLevelAccessor level,
                                      MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(ModTags.Blocks.BUTTER_PLANTABLE)
                || below.is(ModBlocks.HARDENED_BUTTER)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.CRACKED_BUTTER)
                || below.is(ModBlocks.BUTTER_BLOCK)
                || below.is(BlockTags.ANIMALS_SPAWNABLE_ON);
        return validGround && (spawnType == MobSpawnType.SPAWNER || level.getRawBrightness(pos, 0) > 8);
    }
}