package com.example.buttermod.entity;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.util.ButterWorldData;
import com.example.buttermod.util.ButteryMapHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class ButterBoyEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_TRADED =
            SynchedEntityData.defineId(ButterBoyEntity.class, EntityDataSerializers.BOOLEAN);

    public ButterBoyEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0)
                .add(Attributes.MOVEMENT_SPEED, 0.30);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TRADED, false);
    }

    public boolean hasTraded() {
        return this.entityData.get(DATA_TRADED);
    }

    public void setHasTraded(boolean traded) {
        this.entityData.set(DATA_TRADED, traded);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new FollowUntilTradedGoal(this));
        this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);

        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            boolean validPayment = (stack.is(ModBlocks.BUTTER_ORE.asItem()) || stack.is(ModItems.GREASY_GEM))
                    && stack.getCount() >= 5;

            if (validPayment) {
                ItemStack map = ButteryMapHelper.createButteryMap(serverLevel, this.blockPosition());
                if (map.isEmpty()) {
                    player.displayClientMessage(
                            Component.literal("Butter Boy: Hmm... I can't sense Mr. Butterman's temple from this realm!"),
                            false);
                    return InteractionResult.CONSUME;
                }

                if (!player.getAbilities().instabuild) {
                    stack.shrink(5);
                }
                if (!player.getInventory().add(map)) {
                    player.drop(map, false);
                }

                this.setHasTraded(true);
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.VILLAGER_YES,
                        SoundSource.NEUTRAL, 1.0F, 1.35F);
                serverLevel.sendParticles(
                        ParticleTypes.HAPPY_VILLAGER,
                        this.getX(), this.getY() + 0.8, this.getZ(),
                        12, 0.35, 0.35, 0.35, 0.05);
                player.displayClientMessage(
                        Component.literal("Butter Boy: Follow this Buttery Map straight to Mr. Butterman's temple!")
                                .withStyle(ChatFormatting.GOLD),
                        false);
                return InteractionResult.SUCCESS;
            } else {
                this.setHasTraded(true); // Stops persistently trailing once you've spoken to him
                serverLevel.playSound(null, this.blockPosition(), SoundEvents.VILLAGER_AMBIENT,
                        SoundSource.NEUTRAL, 0.9F, 1.4F);
                player.displayClientMessage(
                        Component.literal("Butter Boy: Trade me 5 Butter Ores or 5 Greasy Gems for a Buttery Map to Mr. Butterman!")
                                .withStyle(ChatFormatting.YELLOW),
                        false);
                return InteractionResult.CONSUME;
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
            BlockPos deathPos = this.blockPosition();

            // Flash ominous title right on screen for all nearby players
            Component title = Component.literal("The Butterworld Remembers...")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            for (ServerPlayer sp : serverLevel.players()) {
                if (sp.blockPosition().distSqr(deathPos) <= 80 * 80) {
                    sp.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
                    sp.connection.send(new ClientboundSetTitleTextPacket(title));
                    sp.playNotifySound(SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.6F, 0.55F);
                }
            }

            // Pop 7 Giant Greasy Worms straight out of the ground around the death site
            List<UUID> spawnedWormIds = new ArrayList<>();
            BlockState groundState = serverLevel.getBlockState(deathPos.below());
            if (groundState.isAir()) {
                groundState = ModBlocks.HARDENED_BUTTER.defaultBlockState();
            }

            for (int i = 0; i < 7; i++) {
                double angle = (i * (Math.PI * 2.0) / 7.0) + (this.random.nextDouble() - 0.5) * 0.35;
                double dist = 4.0 + this.random.nextDouble() * 4.5;
                int wx = (int) Math.round(this.getX() + Math.cos(angle) * dist);
                int wz = (int) Math.round(this.getZ() + Math.sin(angle) * dist);
                int wy = serverLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, wx, wz);

                GreasyWormEntity worm = ModEntities.GREASY_WORM.create(serverLevel);
                if (worm != null) {
                    worm.moveTo(wx + 0.5, wy - 0.5, wz + 0.5, this.random.nextFloat() * 360.0F, 0.0F);
                    worm.setDeltaMovement(0.0, 0.58, 0.0);
                    worm.startEmerging();
                    worm.setPersistenceRequired();
                    serverLevel.addFreshEntity(worm);
                    spawnedWormIds.add(worm.getUUID());

                    serverLevel.sendParticles(
                            new BlockParticleOption(ParticleTypes.BLOCK, groundState),
                            wx + 0.5, wy + 0.3, wz + 0.5,
                            24, 0.8, 0.5, 0.8, 0.15);
                    serverLevel.playSound(null, wx, wy, wz,
                            SoundEvents.GRAVEL_BREAK, SoundSource.HOSTILE, 1.3F, 0.6F);
                }
            }

            ButterWorldData.get(serverLevel.getServer()).startButterBoyRevenge(deathPos, spawnedWormIds);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("HasTraded", this.hasTraded());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setHasTraded(compound.getBoolean("HasTraded"));
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return 1.45F + this.random.nextFloat() * 0.15F;
    }

    private static class FollowUntilTradedGoal extends Goal {
        private final ButterBoyEntity boy;
        @Nullable
        private Player targetPlayer;

        public FollowUntilTradedGoal(ButterBoyEntity boy) {
            this.boy = boy;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            if (this.boy.hasTraded()) {
                return false;
            }
            this.targetPlayer = this.boy.level().getNearestPlayer(this.boy, 28.0);
            return this.targetPlayer != null && !this.targetPlayer.isSpectator();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.boy.hasTraded()
                    && this.targetPlayer != null
                    && this.targetPlayer.isAlive()
                    && this.boy.distanceToSqr(this.targetPlayer) <= 32.0 * 32.0;
        }

        @Override
        public void tick() {
            if (this.targetPlayer == null) {
                return;
            }
            this.boy.getLookControl().setLookAt(this.targetPlayer, 30.0F, 30.0F);
            double distSqr = this.boy.distanceToSqr(this.targetPlayer);
            if (distSqr > 9.0) {
                this.boy.getNavigation().moveTo(this.targetPlayer, 1.15);
            } else {
                this.boy.getNavigation().stop();
            }
        }
    }
}