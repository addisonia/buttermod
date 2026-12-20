package com.example.buttermod.entity;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.util.ButterWorldData;
import com.example.buttermod.util.ButteryMapHelper;
import com.example.buttermod.util.CowonculusWorldData;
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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class ButterBoyEntity extends PathfinderMob implements Merchant {
    private static final EntityDataAccessor<Boolean> DATA_TRADED = SynchedEntityData.defineId(ButterBoyEntity.class,
            EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DATA_WAITING_AT_PEAK = SynchedEntityData
            .defineId(ButterBoyEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private BlockPos peakPos;
    @Nullable
    private Player tradingPlayer;
    private MerchantOffers offers = new MerchantOffers();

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
        builder.define(DATA_WAITING_AT_PEAK, false);
    }

    public boolean hasTraded() {
        return this.entityData.get(DATA_TRADED);
    }

    public void setHasTraded(boolean traded) {
        this.entityData.set(DATA_TRADED, traded);
    }

    public boolean isWaitingAtPeak() {
        return this.entityData.get(DATA_WAITING_AT_PEAK);
    }

    public void setWaitingAtPeak(boolean waiting, @Nullable BlockPos pos) {
        this.entityData.set(DATA_WAITING_AT_PEAK, waiting);
        this.peakPos = waiting ? pos : null;
        if (waiting) {
            this.getNavigation().stop();
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new StayAtPeakGoal(this));
        this.goalSelector.addGoal(2, new FollowUntilTradedGoal(this));
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8) {
            @Override
            public boolean canUse() {
                return !ButterBoyEntity.this.isWaitingAtPeak()
                        && ButterBoyEntity.this.tradingPlayer == null
                        && super.canUse();
            }
        });
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // Subtle vertical golden sparkle while waiting on the peak so the player can
        // spot him
        if (!this.level().isClientSide && this.isWaitingAtPeak() && this.tickCount % 6 == 0
                && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    this.getX(), this.getY() + 2.2, this.getZ(),
                    2, 0.25, 2.5, 0.25, 0.02);
        }
        // Keep Butterboy Compass synced while alive
        if (!this.level().isClientSide && this.tickCount % 40 == 0
                && this.level() instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
            try {
                ButterWorldData.get(serverLevel.getServer()).updateButterBoyPos(this.blockPosition());
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    private void rebuildOffers(ServerLevel serverLevel) {
        MerchantOffers list = new MerchantOffers();

        // Classic Buttery Map trades
        ItemStack map = ButteryMapHelper.createButteryMap(serverLevel, this.blockPosition());
        if (!map.isEmpty()) {
            list.add(new MerchantOffer(
                    new ItemCost(ModBlocks.BUTTER_ORE.asItem(), 5),
                    Optional.empty(),
                    map.copy(),
                    8, 5, 0.05F));
            list.add(new MerchantOffer(
                    new ItemCost(ModItems.GREASY_GEM, 5),
                    Optional.empty(),
                    map.copy(),
                    8, 5, 0.05F));
        }

        // New post-Mr. Butterman Summoning Station trades (20 Butter Gems OR 20 Greasy
        // Gems + 8 Iron Ingots)
        if (serverLevel.getServer() != null
                && CowonculusWorldData.get(serverLevel.getServer()).isMrButtermanDefeated()) {
            list.add(new MerchantOffer(
                    new ItemCost(ModItems.BUTTER_GEM, 20),
                    Optional.of(new ItemCost(Items.IRON_INGOT, 8)),
                    new ItemStack(ModBlocks.SUMMONING_STATION),
                    4, 20, 0.05F));
            list.add(new MerchantOffer(
                    new ItemCost(ModItems.GREASY_GEM, 20),
                    Optional.of(new ItemCost(Items.IRON_INGOT, 8)),
                    new ItemStack(ModBlocks.SUMMONING_STATION),
                    4, 20, 0.05F));
        }

        this.offers = list;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            // Release peak-hold the moment the player right-clicks him
            if (this.isWaitingAtPeak()) {
                this.setWaitingAtPeak(false, null);
                player.displayClientMessage(
                        Component.literal("Butter Boy: He is gone... yet something older stirs. Take the Station.")
                                .withStyle(ChatFormatting.GOLD),
                        false);
            }
            this.setHasTraded(true);
            this.rebuildOffers(serverLevel);
            this.setTradingPlayer(player);
            this.openTradingScreen(player, this.getDisplayName(), 1);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    // --- Merchant Implementation ---

    @Override
    public void setTradingPlayer(@Nullable Player tradingPlayer) {
        this.tradingPlayer = tradingPlayer;
    }

    @Nullable
    @Override
    public Player getTradingPlayer() {
        return this.tradingPlayer;
    }

    @Override
    public MerchantOffers getOffers() {
        return this.offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        this.setHasTraded(true);
        this.playSound(SoundEvents.VILLAGER_YES, 1.0F, 1.35F);
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        if (!this.level().isClientSide && !stack.isEmpty()) {
            this.playSound(SoundEvents.VILLAGER_TRADE, 0.85F, 1.35F);
        }
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.VILLAGER_YES;
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide;
    }

    // --- Vengeance Wave on Death (Preserved) ---

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.setTradingPlayer(null);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel
                && serverLevel.getServer() != null) {
            BlockPos deathPos = this.blockPosition();
            Component title = Component.literal("The Butterworld Remembers...")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            for (ServerPlayer sp : serverLevel.players()) {
                if (sp.blockPosition().distSqr(deathPos) <= 80 * 80) {
                    sp.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
                    sp.connection.send(new ClientboundSetTitleTextPacket(title));
                    sp.playNotifySound(SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.6F, 0.55F);
                }
            }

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
        compound.putBoolean("WaitingAtPeak", this.isWaitingAtPeak());
        if (this.peakPos != null) {
            compound.putInt("PeakX", this.peakPos.getX());
            compound.putInt("PeakY", this.peakPos.getY());
            compound.putInt("PeakZ", this.peakPos.getZ());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        this.setHasTraded(compound.getBoolean("HasTraded"));
        boolean waiting = compound.getBoolean("WaitingAtPeak");
        BlockPos pos = compound.contains("PeakX")
                ? new BlockPos(compound.getInt("PeakX"), compound.getInt("PeakY"), compound.getInt("PeakZ"))
                : null;
        this.setWaitingAtPeak(waiting, pos);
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

    private static class StayAtPeakGoal extends Goal {
        private final ButterBoyEntity boy;

        public StayAtPeakGoal(ButterBoyEntity boy) {
            this.boy = boy;
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return this.boy.isWaitingAtPeak();
        }

        @Override
        public boolean canContinueToUse() {
            return this.boy.isWaitingAtPeak();
        }

        @Override
        public void tick() {
            this.boy.getNavigation().stop();
            this.boy.setDeltaMovement(0.0, Math.min(0.0, this.boy.getDeltaMovement().y), 0.0);
            if (this.boy.peakPos != null && this.boy.distanceToSqr(
                    this.boy.peakPos.getX() + 0.5, this.boy.peakPos.getY(), this.boy.peakPos.getZ() + 0.5) > 9.0) {
                this.boy.teleportTo(this.boy.peakPos.getX() + 0.5, this.boy.peakPos.getY(),
                        this.boy.peakPos.getZ() + 0.5);
            }
        }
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
            if (this.boy.hasTraded() || this.boy.isWaitingAtPeak() || this.boy.tradingPlayer != null) {
                return false;
            }
            this.targetPlayer = this.boy.level().getNearestPlayer(this.boy, 28.0);
            return this.targetPlayer != null && !this.targetPlayer.isSpectator();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.boy.hasTraded()
                    && !this.boy.isWaitingAtPeak()
                    && this.boy.tradingPlayer == null
                    && this.targetPlayer != null
                    && this.targetPlayer.isAlive()
                    && this.boy.distanceToSqr(this.targetPlayer) <= 32.0 * 32.0;
        }

        @Override
        public void tick() {
            if (this.targetPlayer == null)
                return;
            this.boy.getLookControl().setLookAt(this.targetPlayer, 30.0F, 30.0F);
            if (this.boy.distanceToSqr(this.targetPlayer) > 9.0) {
                this.boy.getNavigation().moveTo(this.targetPlayer, 1.15);
            } else {
                this.boy.getNavigation().stop();
            }
        }
    }
}