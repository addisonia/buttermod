package com.example.buttermod.item;

import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ButterknifeItem extends SwordItem {
    public ButterknifeItem(Properties properties) {
        super(Tiers.STONE, properties.attributes(SwordItem.createAttributes(Tiers.STONE, 2, -2.2F)));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);

        if (!state.is(ModBlocks.BUTTER_BLOCK) && !state.is(ModBlocks.SOFT_BUTTER)) {
            return super.useOn(context);
        }

        if (!level.isClientSide) {
            Player player = context.getPlayer();
            ItemStack butterball = new ItemStack(ModItems.BUTTERBALL);
            if (player != null) {
                if (!player.getInventory().add(butterball)) {
                    player.drop(butterball, false);
                }
                EquipmentSlot slot = context.getHand() == InteractionHand.MAIN_HAND
                        ? EquipmentSlot.MAINHAND
                        : EquipmentSlot.OFFHAND;
                context.getItemInHand().hurtAndBreak(1, player, slot);
            }

            level.playSound(null, pos, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS,
                    0.85F, 1.25F + level.random.nextFloat() * 0.2F);

            if (level instanceof ServerLevel serverLevel) {
                Direction face = context.getClickedFace();
                serverLevel.sendParticles(
                        new BlockParticleOption(ParticleTypes.BLOCK, state),
                        pos.getX() + 0.5 + face.getStepX() * 0.55,
                        pos.getY() + 0.5 + face.getStepY() * 0.55,
                        pos.getZ() + 0.5 + face.getStepZ() * 0.55,
                        8, 0.15, 0.15, 0.15, 0.04);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public ItemStack getRecipeRemainder(ItemStack stack) {
        ItemStack copy = stack.copy();
        copy.setDamageValue(copy.getDamageValue() + 1);
        return copy.getDamageValue() >= copy.getMaxDamage() ? ItemStack.EMPTY : copy;
    }
}