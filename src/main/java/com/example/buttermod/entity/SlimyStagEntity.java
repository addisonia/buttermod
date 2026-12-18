package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.util.ModAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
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

public class SlimyStagEntity extends Animal implements PlayerRideableJumping {
    public static final int VARIANT_NORMAL = 0;
    public static final int VARIANT_FROST_CREAM = 1;
    public static final int VARIANT_CARAMEL_MINT = 2;
    public static final int VARIANT_BERRY_GLAZE = 3;
    public static final int VARIANT_GIANT_VELVET = 4; // 1/100 rare giant stag

    private static final EntityDataAccessor<Integer> DATA_VARIANT = SynchedEntityData.defineId(SlimyStagEntity.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_TAMED = SynchedEntityData.defineId(SlimyStagEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_SADDLED = SynchedEntityData.defineId(SlimyStagEntity.class,
            EntityDataSerializers.BOOLEAN);

    private int temper = 0;
    private int buckTimer = 0;
    private float pendingJumpScale = 0.0F;

    public SlimyStagEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 26.0)
                .add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT, VARIANT_NORMAL);
        builder.define(DATA_TAMED, false);
        builder.define(DATA_SADDLED, false);
    }

    public int getVariant() {
        return this.entityData.get(DATA_VARIANT);
    }

    public boolean isGiantVelvet() {
        return this.getVariant() == VARIANT_GIANT_VELVET;
    }

    public void setVariant(int variant) {
        this.entityData.set(DATA_VARIANT, Mth.clamp(variant, 0, VARIANT_GIANT_VELVET));
        this.refreshDimensions();
        if (this.isGiantVelvet()) {
            AttributeInstance hp = this.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null && hp.getBaseValue() < 70.0) {
                hp.setBaseValue(70.0);
                this.setHealth(70.0F);
            }
            AttributeInstance step = this.getAttribute(Attributes.STEP_HEIGHT);
            if (step != null) {
                step.setBaseValue(1.6);
            }
        }
    }

    public boolean isTamed() {
        return this.entityData.get(DATA_TAMED);
    }

    public void setTamed(boolean tamed) {
        this.entityData.set(DATA_TAMED, tamed);
    }

    public boolean isSaddled() {
        return this.entityData.get(DATA_SADDLED);
    }

    public void setSaddled(boolean saddled) {
        this.entityData.set(DATA_SADDLED, saddled);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_VARIANT.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }

    @Override
    public EntityDimensions getDefaultDimensions(Pose pose) {
        if (this.isGiantVelvet()) {
            return EntityDimensions.scalable(2.0F, 3.4F).withEyeHeight(2.9F);
        }
        return super.getDefaultDimensions(pose);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
            MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
        RandomSource rng = level.getRandom();
        if (rng.nextInt(100) == 0) {
            this.setVariant(VARIANT_GIANT_VELVET);
        } else if (rng.nextFloat() < 0.30F) {
            // 3 uncommon coat variants
            this.setVariant(1 + rng.nextInt(3));
        } else {
            this.setVariant(VARIANT_NORMAL);
        }
        return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.55));
        // Giant Velvet Antler Stag flees when an untamed player sprints at it!
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(
                this,
                Player.class,
                16.0F,
                1.55,
                2.05,
                entity -> this.isGiantVelvet()
                        && !this.isTamed()
                        && entity instanceof Player p
                        && p.isSprinting()
                        && !p.isCreative()
                        && !p.isSpectator()));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.2, this::isFood, false));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.ICE_CREAM)
                || stack.is(ModItems.BUTTERSCOTCH)
                || stack.is(ModBlocks.BUTTERGRASS.asItem())
                || stack.is(ModBlocks.BUTTERCUP.asItem());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        // Feeding boosts horse-style taming temper & heals
        if (this.isFood(stack)) {
            if (!this.isTamed() && !this.isBaby()) {
                if (!this.level().isClientSide) {
                    this.temper = Math.min(100, this.temper + 20);
                    stack.consume(1, player);
                    this.heal(4.0F);
                    this.playSound(SoundEvents.HORSE_EAT, 1.0F, 1.0F);
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                this.getX(), this.getY() + this.getBbHeight() * 0.7, this.getZ(),
                                6, 0.35, 0.35, 0.35, 0.04);
                    }
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            return super.mobInteract(player, hand);
        }

        // Equip Greasy Saddle (must be tamed first!)
        if (stack.is(ModItems.GREASY_SADDLE) && !this.isBaby()) {
            if (!this.isTamed()) {
                if (!this.level().isClientSide) {
                    this.playSound(SoundEvents.GOAT_SCREAMING_AMBIENT, 0.8F, 0.85F);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
            if (!this.isSaddled()) {
                if (!this.level().isClientSide) {
                    this.setSaddled(true);
                    stack.consume(1, player);
                    this.level().playSound(null, this, SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 1.0F, 0.95F);
                }
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }

        // Sneak + empty hand removes Greasy Saddle when empty
        if (player.isSecondaryUseActive() && stack.isEmpty() && this.isSaddled() && this.getPassengers().isEmpty()) {
            if (!this.level().isClientSide) {
                this.setSaddled(false);
                ItemStack saddle = new ItemStack(ModItems.GREASY_SADDLE);
                if (!player.getInventory().add(saddle)) {
                    player.drop(saddle, false);
                }
                this.level().playSound(null, this, SoundEvents.HORSE_SADDLE, SoundSource.NEUTRAL, 0.9F, 1.1F);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        // Mount to tame (1 rider) or ride once saddled (up to 2 players on Giant Velvet
        // Antler!)
        int maxRiders = (this.isTamed() && this.isSaddled() && this.isGiantVelvet()) ? 2 : 1;
        if (!this.isBaby() && this.getPassengers().size() < maxRiders && (!this.isTamed() || this.isSaddled())) {
            if (!this.level().isClientSide) {
                if (!this.isTamed()) {
                    this.buckTimer = 0;
                }
                player.setYRot(this.getYRot());
                player.setXRot(this.getXRot());
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void tick() {
        super.tick();
        // Horse-like taming loop while a player is riding an untamed Slimy Stag
        if (!this.level().isClientSide && !this.isTamed() && this.getFirstPassenger() instanceof Player rider) {
            this.buckTimer++;
            if (this.buckTimer >= 35) {
                this.buckTimer = 0;
                int chance = this.isGiantVelvet() ? Math.max(5, this.temper - 15) : this.temper;
                if (this.random.nextInt(100) < chance) {
                    this.setTamed(true);
                    this.level().playSound(null, this, SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.8F, 1.25F);
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.HEART,
                                this.getX(), this.getY() + this.getBbHeight() * 0.8, this.getZ(),
                                10, 0.5, 0.4, 0.5, 0.05);
                    }
                } else {
                    // Buck the player off & increase temper for the next attempt
                    this.temper = Math.min(100, this.temper + (this.isGiantVelvet() ? 15 : 25));
                    this.ejectPassengers();
                    rider.push((this.random.nextDouble() - 0.5) * 0.5, 0.4, (this.random.nextDouble() - 0.5) * 0.5);
                    this.playSound(SoundEvents.GOAT_SCREAMING_AMBIENT, 1.0F, 0.75F);
                    if (this.level() instanceof ServerLevel sl) {
                        sl.sendParticles(ParticleTypes.SMOKE,
                                this.getX(), this.getY() + this.getBbHeight() * 0.7, this.getZ(),
                                10, 0.4, 0.3, 0.4, 0.04);
                    }
                }
            }
        }
    }

    @Nullable
    @Override
    public LivingEntity getControllingPassenger() {
        if (this.isTamed() && this.isSaddled() && this.getFirstPassenger() instanceof LivingEntity living) {
            return living;
        }
        return null;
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

    private boolean isOnColdCreamSurface() {
        BlockState at = this.level().getBlockState(this.blockPosition());
        BlockState below = this.level().getBlockState(this.blockPosition().below());
        return isColdBlock(at) || isColdBlock(below);
    }

    private static boolean isColdBlock(BlockState s) {
        return s.is(ModBlocks.FROZEN_BUTTER)
                || s.is(ModBlocks.WHIPPED_CREAM_BLOCK)
                || s.is(ModBlocks.WHIPPED_CREAM_LAYER)
                || s.is(ModBlocks.ICE_CREAM_BLOCK)
                || s.is(ModBlocks.BUTTERSCOTCH_BLOCK)
                || s.is(ModBlocks.CREAMY_STONE)
                || s.is(ModBlocks.HEAVY_CREAM);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        int maxRiders = (this.isTamed() && this.isSaddled() && this.isGiantVelvet()) ? 2 : 1;
        return this.getPassengers().size() < maxRiders;
    }

    @Override
    protected void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        this.setRot(player.getYRot(), player.getXRot() * 0.5F);
        this.yRotO = this.yBodyRot = this.yHeadRot = this.getYRot();

        if (this.pendingJumpScale > 0.0F && this.onGround()) {
            // Normal stag jumps ~2.5 blocks; Giant Velvet Antler leaps up to 15 blocks
            // high!
            double baseJump = this.isGiantVelvet() ? 1.76 : 0.62;
            double jumpY = baseJump * (0.45 + 0.55 * this.pendingJumpScale);
            Vec3 vel = this.getDeltaMovement();
            this.setDeltaMovement(vel.x, jumpY, vel.z);
            this.hasImpulse = true;
            this.playSound(ModSounds.SLIMY_STAG_JUMP, 1.2F, this.isGiantVelvet() ? 0.58F : 1.0F);
            this.pendingJumpScale = 0.0F;
        }
    }

    @Override
    protected float getRiddenSpeed(Player player) {
        float speed = (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED);
        // Giant Velvet Antler stag is even faster (~2.45x base speed)
        if (this.isGiantVelvet()) {
            speed *= 2.45F;
        }
        // Travels faster on Cold Cream biome blocks
        if (isOnColdCreamSurface()) {
            speed *= 1.42F;
        }
        return speed;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        int index = this.getPassengers().indexOf(passenger);
        if (index < 0) {
            return;
        }
        if (this.isGiantVelvet()) {
            float forwardOffset = (index == 0) ? 0.58F : -0.68F;
            float rad = this.yBodyRot * ((float) Math.PI / 180.0F);
            double dx = -Mth.sin(rad) * forwardOffset;
            double dz = Mth.cos(rad) * forwardOffset;
            callback.accept(passenger, this.getX() + dx, this.getY() + 2.45, this.getZ() + dz);
        } else {
            callback.accept(passenger, this.getX(), this.getY() + 1.28, this.getZ());
        }
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        // Safely absorbs full 15-block landings on the Giant Velvet Antler Stag
        float safeDrop = this.isGiantVelvet() ? 18.0F : 4.5F;
        if (fallDistance <= safeDrop) {
            return false;
        }
        return super.causeFallDamage(fallDistance - safeDrop, multiplier * 0.5F, source);
    }

    // --- PlayerRideableJumping ---

    @Override
    public void onPlayerJump(int jumpPower) {
        if (jumpPower < 0) {
            jumpPower = 0;
        }
        this.pendingJumpScale = jumpPower >= 90 ? 1.0F : 0.4F + 0.4F * (float) jumpPower / 90.0F;
    }

    @Override
    public boolean canJump() {
        return this.isTamed() && this.isSaddled();
    }

    @Override
    public void handleStartJump(int jumpPower) {
    }

    @Override
    public void handleStopJump() {
    }

    // --- Giant Velvet Antler Drops & "Predator" Advancement ---

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        if (this.isGiantVelvet()) {
            this.spawnAtLocation(ModItems.SLIPPERY_STONE);
        }
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (this.isSaddled()) {
            this.spawnAtLocation(ModItems.GREASY_SADDLE);
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide && this.isGiantVelvet()) {
            Entity killer = damageSource.getEntity();
            if (killer instanceof ServerPlayer sp) {
                ModAdvancements.grant(sp, "predator");
            } else if (this.getKillCredit() instanceof ServerPlayer sp) {
                ModAdvancements.grant(sp, "predator");
            }
        }
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        SlimyStagEntity child = ModEntities.SLIMY_STAG.create(level);
        if (child != null) {
            int v = this.random.nextBoolean() ? this.getVariant()
                    : (otherParent instanceof SlimyStagEntity o ? o.getVariant() : VARIANT_NORMAL);
            child.setVariant(v == VARIANT_GIANT_VELVET && this.random.nextInt(10) != 0 ? VARIANT_NORMAL : v);
        }
        return child;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Variant", this.getVariant());
        compound.putBoolean("Tamed", this.isTamed());
        compound.putBoolean("Saddled", this.isSaddled());
        compound.putInt("Temper", this.temper);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setVariant(compound.getInt("Variant"));
        this.setTamed(compound.getBoolean("Tamed"));
        this.setSaddled(compound.getBoolean("Saddled"));
        this.temper = compound.getInt("Temper");
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SLIMY_STAG_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.SLIMY_STAG_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SLIMY_STAG_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return (this.isGiantVelvet() ? 0.52F : 0.72F) + this.random.nextFloat() * 0.14F;
    }

    public static boolean canStagSpawn(EntityType<SlimyStagEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean coldOrCliffGround = below.is(ModBlocks.FROZEN_BUTTER)
                || below.is(ModBlocks.WHIPPED_CREAM_BLOCK)
                || below.is(ModBlocks.WHIPPED_CREAM_LAYER)
                || below.is(ModBlocks.ICE_CREAM_BLOCK)
                || below.is(ModBlocks.CREAMY_STONE)
                || below.is(ModBlocks.BUTTERSTONE)
                || below.is(ModBlocks.HARDENED_BUTTER);
        if ((below.is(ModBlocks.CREAMY_STONE) || below.is(ModBlocks.BUTTERSTONE)) && random.nextInt(5) != 0) {
            return false;
        }
        return coldOrCliffGround && (spawnType == MobSpawnType.SPAWNER || level.getRawBrightness(pos, 0) > 8);
    }
}