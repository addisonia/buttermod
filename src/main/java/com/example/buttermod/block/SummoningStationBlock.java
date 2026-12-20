package com.example.buttermod.block;

import com.example.buttermod.registry.ModBlockEntities;
import com.example.buttermod.registry.ModBlocks;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class SummoningStationBlock extends BaseEntityBlock {
    public static final MapCodec<SummoningStationBlock> CODEC = simpleCodec(SummoningStationBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public SummoningStationBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACTIVE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /**
     * Checks whether a solid 3x3 of Butter Gem Blocks sits directly beneath the
     * Summoning Station.
     */
    public static boolean hasValidBase(LevelReader level, BlockPos pos) {
        BlockPos centerBelow = pos.below();
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!level.getBlockState(centerBelow.offset(dx, 0, dz)).is(ModBlocks.BUTTER_GEM_BLOCK)) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hitResult) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SummoningStationBlockEntity station) {
            if (station.isRitualRunning()) {
                player.displayClientMessage(
                        Component.literal("The machine is already awake...")
                                .withStyle(ChatFormatting.DARK_RED),
                        true);
            } else {
                if (!hasValidBase(level, pos)) {
                    player.displayClientMessage(
                            Component.literal("Error: Summoning Station must be on a 3x3 Butter Gem Block platform!")
                                    .withStyle(ChatFormatting.RED),
                            true);
                }
                player.openMenu(station);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof SummoningStationBlockEntity station
                    && !station.isRitualRunning()) {
                Containers.dropContents(level, pos, station);
                level.updateNeighbourForOutputSignal(pos, this);
            }
            super.onRemove(state, level, pos, newState, movedByPiston);
        }
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SummoningStationBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(
                        type, ModBlockEntities.SUMMONING_STATION, SummoningStationBlockEntity::serverTick);
    }
}