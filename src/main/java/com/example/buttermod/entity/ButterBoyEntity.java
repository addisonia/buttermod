package com.example.buttermod.entity;

import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.item.ButterboyCompassItem;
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
import java.util.UUID;

public class ButterBoyEntity extends PathfinderMob implements Merchant {
    private static final EntityDataAccessor<Boolean> DATA_TRADED =
            SynchedEntityData.defineId(ButterBoyEntity.class, EntityDataSerializers.BOOLEAN);

    @Nullable
    private Player tradingPlayer;
    private MerchantOffers offers = new MerchantOffers();
    private boolean offersInitialized = false;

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
    public void aiStep() {
        super.aiStep();
        // Publish live coordinates so every Butterboy Compass tracks Butter Boy
        if (!this.level().isClientSide && this.tickCount % 10 == 0 && this.level().getServer() != null) {
            ButterWorldData.get(this.level().getServer()).updateButterBoyPos(this.blockPosition());
        }
    }

    private void ensureOffers(ServerLevel serverLevel) {
        if (this.offersInitialized && !this.offers.isEmpty()) {
            return;
        }
        MerchantOffers built = new MerchantOffers();

        // 5 Butter Gems or 5 Greasy Gems -> Buttery Map to Mr. Butterman
        ItemStack map = ButteryMapHelper.createButteryMap(serverLevel, this.blockPosition());
        if (!map.isEmpty()) {
            built.add(new MerchantOffer(
                    new ItemCost(ModItems.BUTTER_GEM, 5),
                    map.copy(), 12, 5, 0.05F));
            built.add(new MerchantOffer(
                    new ItemCost(ModItems.GREASY_GEM, 5),
                    map.copy(), 12, 5, 0.05F));
        }

        // 8 Butter Gems or 8 Greasy Gems -> Greasy Saddle (NOT Butter Ores!)
        built.add(new MerchantOffer(
                new ItemCost(ModItems.BUTTER_GEM, 8),
                new ItemStack(ModItems.GREASY_SADDLE), 12, 5, 0.05F));
        built.add(new MerchantOffer(
                new ItemCost(ModItems.GREASY_GEM, 8),
                new ItemStack(ModItems.GREASY_SADDLE), 12, 5, 0.05F));

        this.offers = built;
        this.offersInitialized = true;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || !this.isAlive() || this.tradingPlayer != null) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel) {
            this.setHasTraded(true);

            // Give each player a Butterboy Compass the very first time they interact with Butter Boy
            if (serverLevel.getServer() != null) {
                ButterWorldData data = ButterWorldData.get(serverLevel.getServer());
                data.updateButterBoyPos(this.blockPosition());
                if (data.markReceivedCompass(player.getUUID())) {
                    ItemStack compass = new ItemStack(ModItems.BUTTERBOY_COMPASS);
                    ButterboyCompassItem.updateTarget(compass, this.blockPosition());
                    if (!player.getInventory().add(compass)) {
                        player.drop(compass, false);
                    }
                    player.displayClientMessage(
                            Component.literal("Here! take this so that you can always find me.")
                                    .withStyle(ChatFormatting.GOLD),
                            false);
                }
            }

            ensureOffers(serverLevel);
            this.setTradingPlayer(player);
            this.openTradingScreen(player, this.getDisplayName(), 1);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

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
        if (this.level() instanceof ServerLevel serverLevel) {
            ensureOffers(serverLevel);
        }
        return this.offers;
    }

    @Override
    public void overrideOffers(MerchantOffers offers) {
        this.offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        this.ambientSoundTime = -this.getAmbientSoundInterval();
        this.playSound(SoundEvents.VILLAGER_YES, 1.0F, this.getVoicePitch());
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    this.getX(), this.getY() + 0.8, this.getZ(),
                    10, 0.35, 0.35, 0.35, 0.05);
        }
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {}

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {}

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

    @Override
    public void die(DamageSource damageSource) {
        this.setTradingPlayer(null);
        super.die(damageSource);
        if (!this.level().isClientSide && this.level() instanceof ServerLevel serverLevel && serverLevel.getServer() != null) {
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
                    worm.moveTo(wx + 0.5, wy + 0.15, wz + 0.5, this.random.nextFloat() * 360.0F, 0.0F);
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
        return ModSounds.BUTTER_BOY_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.BUTTER_BOY_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.BUTTER_BOY_DEATH;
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
            if (this.boy.hasTraded() || this.boy.getTradingPlayer() != null) {
                return false;
            }
            this.targetPlayer = this.boy.level().getNearestPlayer(this.boy, 28.0);
            return this.targetPlayer != null && !this.targetPlayer.isSpectator();
        }

        @Override
        public boolean canContinueToUse() {
            return !this.boy.hasTraded()
                    && this.boy.getTradingPlayer() == null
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