package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class CreamyCoyoteEntity extends Animal {
    @Nullable
    private UUID fleeFromPlayer;
    private int fleeTicks = 0;

    public CreamyCoyoteEntity(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 5.0)
                .add(Attributes.FOLLOW_RANGE, 14.0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // After biting an aggravating player once, bolt away from them!
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(
                this,
                Player.class,
                18.0F,
                1.35,
                1.65,
                entity -> this.fleeTicks > 0 && entity.getUUID().equals(this.fleeFromPlayer)));
        this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.4F));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25, true));
        this.goalSelector.addGoal(4, new BreedGoal(this, 1.0));
        this.goalSelector.addGoal(5, new TemptGoal(this, 1.15, this::isFood, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return CreamyCoyoteEntity.this.fleeTicks <= 0 && super.canUse();
            }
        });
        // Actively hunts nearby Salty Snakes (and ignores players unless aggravated)
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, SaltySnakeEntity.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.fleeTicks > 0) {
            this.fleeTicks--;
            if (this.fleeTicks == 0) {
                this.fleeFromPlayer = null;
            }
        }
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effectInstance) {
        // Immune to Poison and Wither from Salty Snakes & Slippery Scorpions
        if (effectInstance.is(MobEffects.POISON) || effectInstance.is(MobEffects.WITHER)) {
            return false;
        }
        return super.canBeAffected(effectInstance);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        float dmg = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (target instanceof SaltySnakeEntity) {
            // Guaranteed 2-shot kill on 16 HP Salty Snakes (9.0 x 2 = 18.0)
            dmg = 9.0F;
        }
        boolean hit = target.hurt(this.damageSources().mobAttack(this), dmg);
        if (hit && target instanceof Player player) {
            // Bite once in retaliation, then immediately run away!
            this.playSound(ModSounds.CREAMY_COYOTE_BITE, 0.9F, 0.85F);
            this.setTarget(null);
            this.setLastHurtByMob(null);
            this.fleeFromPlayer = player.getUUID();
            this.fleeTicks = 240; // Run away for 12 seconds
        }
        return hit;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModItems.MARINATED_PORKCHOP)
                || stack.is(ModItems.BUTTERY_VENISON)
                || stack.is(ModItems.RAW_BUTTERFISH)
                || stack.is(ModItems.BUTTERBALL);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.CREAMY_COYOTE.create(level);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.random.nextInt(4) == 0 ? ModSounds.CREAMY_COYOTE_HOWL : ModSounds.CREAMY_COYOTE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.CREAMY_COYOTE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CREAMY_COYOTE_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 0.82F + this.random.nextFloat() * 0.18F;
    }

    public static boolean canCoyoteSpawn(EntityType<CreamyCoyoteEntity> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(ModBlocks.SALTED_BUTTER)
                || below.is(ModBlocks.HARDENED_SALTED_BUTTER)
                || below.is(ModBlocks.AGED_SALTED_BUTTER)
                || below.is(ModBlocks.HARDENED_BUTTER)
                || below.is(ModBlocks.SOFT_BUTTER)
                || below.is(ModBlocks.CRACKED_BUTTER)
                || below.is(ModBlocks.MOLDY_BUTTER)
                || below.is(ModTags.Blocks.BUTTER_PLANTABLE);
        return validGround && level.getRawBrightness(pos, 0) > 7;
    }
}