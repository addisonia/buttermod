package com.example.buttermod.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.sounds.SoundEvent;
import com.example.buttermod.registry.ModSounds;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModTags;
import com.example.buttermod.util.ModAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CreamCowEntity extends Cow {
    public CreamCowEntity(EntityType<? extends Cow> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Cow.createAttributes()
                .add(Attributes.MAX_HEALTH, 14.0);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.25, this::isFood, false));
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        boolean milking = player.getItemInHand(hand).is(Items.BUCKET) && !this.isBaby();
        InteractionResult result = super.mobInteract(player, hand);
        if (milking && result.consumesAction() && !this.level().isClientSide && player instanceof ServerPlayer sp) {
            ModAdvancements.grant(sp, "extra_thick");
        }
        return result;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ModBlocks.BUTTERGRASS.asItem())
                || stack.is(ModBlocks.BUTTERCUP.asItem())
                || super.isFood(stack);
    }

    @Nullable
    @Override
    public Cow getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
        return ModEntities.CREAM_COW.create(level);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.92F;
    }

    public static boolean canButterSpawn(EntityType<CreamCowEntity> type, ServerLevelAccessor level,
                                         MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        BlockState below = level.getBlockState(pos.below());
        boolean validGround = below.is(ModTags.Blocks.BUTTER_PLANTABLE)
                || below.is(BlockTags.ANIMALS_SPAWNABLE_ON);
        return validGround && (spawnType == MobSpawnType.SPAWNER || level.getRawBrightness(pos, 0) > 8);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.CREAM_COW_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return ModSounds.CREAM_COW_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.CREAM_COW_DEATH;
    }
}