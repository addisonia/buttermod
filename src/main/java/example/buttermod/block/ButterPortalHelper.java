package com.example.buttermod.block;

import com.example.buttermod.ButterMod;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModTags;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiRecord;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Optional;

public final class ButterPortalHelper {
    public static final ResourceKey<PoiType> BUTTER_PORTAL_POI =
            ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, ButterMod.id("butter_portal"));

    private static final int MIN_WIDTH = 2;
    private static final int MIN_HEIGHT = 3;
    private static final int MAX_SIZE = 21;
    private static final int SEARCH_RADIUS = 96;
    private static final int PORTAL_PLACE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    public static void registerPoi() {
        PointOfInterestHelper.register(ButterMod.id("butter_portal"), 0, 1, ModBlocks.BUTTER_PORTAL);
    }

    public static void registerIgnitionEvent() {
        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.is(Items.FLINT_AND_STEEL)) {
                return InteractionResult.PASS;
            }
            BlockPos clicked = hitResult.getBlockPos();
            if (!world.getBlockState(clicked).is(ModTags.Blocks.PORTAL_FRAME_BLOCKS)) {
                return InteractionResult.PASS;
            }
            BlockPos inside = clicked.relative(hitResult.getDirection());
            Optional<PortalRect> frame = findValidFrame(world, inside);
            if (frame.isEmpty()) {
                return InteractionResult.PASS;
            }
            if (!world.isClientSide) {
                fillPortal(world, frame.get());
                world.playSound(null, inside, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS,
                        1.0F, 0.9F + world.random.nextFloat() * 0.2F);
                if (!player.getAbilities().instabuild) {
                    EquipmentSlot slot = hand == InteractionHand.MAIN_HAND
                            ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
                    stack.hurtAndBreak(1, player, slot);
                }
            }
            return InteractionResult.sidedSuccess(world.isClientSide);
        });
    }

    public static Optional<PortalRect> findValidFrame(LevelAccessor level, BlockPos start) {
        return findFrame(level, start, Direction.Axis.X)
                .or(() -> findFrame(level, start, Direction.Axis.Z));
    }

    private static Optional<PortalRect> findFrame(LevelAccessor level, BlockPos start, Direction.Axis axis) {
        if (!isEmpty(level.getBlockState(start))) {
            return Optional.empty();
        }
        Direction left = axis == Direction.Axis.X ? Direction.WEST : Direction.NORTH;
        Direction right = left.getOpposite();

        BlockPos cursor = start;
        int steps = 0;
        while (steps < MAX_SIZE && isEmpty(level.getBlockState(cursor.below()))) {
            cursor = cursor.below();
            steps++;
        }
        steps = 0;
        while (steps < MAX_SIZE && isEmpty(level.getBlockState(cursor.relative(left)))) {
            cursor = cursor.relative(left);
            steps++;
        }
        BlockPos bottomLeft = cursor;

        int width = 0;
        while (width < MAX_SIZE && isEmpty(level.getBlockState(bottomLeft.relative(right, width)))) {
            width++;
        }
        if (width < MIN_WIDTH || !isFrame(level, bottomLeft.relative(left))
                || !isFrame(level, bottomLeft.relative(right, width))) {
            return Optional.empty();
        }

        int height = 0;
        while (height < MAX_SIZE) {
            BlockPos rowStart = bottomLeft.above(height);
            if (!isFrame(level, rowStart.relative(left)) || !isFrame(level, rowStart.relative(right, width))) {
                break;
            }
            boolean rowEmpty = true;
            for (int x = 0; x < width; x++) {
                if (!isEmpty(level.getBlockState(rowStart.relative(right, x)))) {
                    rowEmpty = false;
                    break;
                }
            }
            if (!rowEmpty) {
                break;
            }
            height++;
        }
        if (height < MIN_HEIGHT) {
            return Optional.empty();
        }

        for (int x = 0; x < width; x++) {
            BlockPos col = bottomLeft.relative(right, x);
            if (!isFrame(level, col.below()) || !isFrame(level, col.above(height))) {
                return Optional.empty();
            }
        }
        return Optional.of(new PortalRect(bottomLeft, axis, width, height));
    }

    private static void fillPortal(LevelAccessor level, PortalRect rect) {
        Direction right = rect.axis() == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        BlockState portalState = ModBlocks.BUTTER_PORTAL.defaultBlockState()
                .setValue(ButterPortalBlock.AXIS, rect.axis());
        for (int y = 0; y < rect.height(); y++) {
            for (int x = 0; x < rect.width(); x++) {
                level.setBlock(rect.bottomLeft().relative(right, x).above(y), portalState, PORTAL_PLACE_FLAGS);
            }
        }
    }

    public static DimensionTransition createTransition(ServerLevel target, Entity entity,
                                                       BlockPos origin, Direction.Axis axis) {
        WorldBorder border = target.getWorldBorder();
        int clampedX = Mth.clamp(origin.getX(), (int) border.getMinX() + 16, (int) border.getMaxX() - 16);
        int clampedZ = Mth.clamp(origin.getZ(), (int) border.getMinZ() + 16, (int) border.getMaxZ() - 16);
        BlockPos center = new BlockPos(clampedX, Mth.clamp(origin.getY(),
                target.getMinBuildHeight() + 8, target.getMaxBuildHeight() - 12), clampedZ);

        Vec3 dest = findExistingPortal(target, center)
                .map(pos -> {
                    BlockPos base = pos;
                    while (target.getBlockState(base.below()).is(ModBlocks.BUTTER_PORTAL)) {
                        base = base.below();
                    }
                    return new Vec3(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
                })
                .orElseGet(() -> {
                    BlockPos bottomLeft = findSafePlacement(target, center);
                    buildPortalAt(target, bottomLeft, axis);
                    Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
                    return new Vec3(
                            bottomLeft.getX() + 0.5 + right.getStepX() * 0.5,
                            bottomLeft.getY(),
                            bottomLeft.getZ() + 0.5 + right.getStepZ() * 0.5
                    );
                });

        return new DimensionTransition(
                target,
                dest,
                Vec3.ZERO,
                entity.getYRot(),
                entity.getXRot(),
                DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET)
        );
    }

    private static Optional<BlockPos> findExistingPortal(ServerLevel target, BlockPos center) {
        PoiManager poi = target.getPoiManager();
        poi.ensureLoadedAndValid(target, center, SEARCH_RADIUS);
        return poi.getInSquare(holder -> holder.is(BUTTER_PORTAL_POI), center,
                        SEARCH_RADIUS, PoiManager.Occupancy.ANY)
                .map(PoiRecord::getPos)
                .filter(pos -> target.getWorldBorder().isWithinBounds(pos)
                        && target.getBlockState(pos).is(ModBlocks.BUTTER_PORTAL))
                .min(Comparator.comparingDouble(pos -> pos.distSqr(center)));
    }

    private static BlockPos findSafePlacement(ServerLevel target, BlockPos center) {
        int minY = Math.max(target.getMinBuildHeight() + 8, 66);
        int maxY = target.getMaxBuildHeight() - 12;

        for (BlockPos.MutableBlockPos candidate : BlockPos.spiralAround(center, 16, Direction.EAST, Direction.SOUTH)) {
            target.getChunk(candidate.getX() >> 4, candidate.getZ() >> 4);
            int y = target.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, candidate).getY();
            if (y >= minY && y <= maxY) {
                BlockState ground = target.getBlockState(new BlockPos(candidate.getX(), y - 1, candidate.getZ()));
                if (ground.isSolidRender(target, candidate) && ground.getFluidState().isEmpty()) {
                    return new BlockPos(candidate.getX(), y, candidate.getZ());
                }
            }
        }
        target.getChunk(center.getX() >> 4, center.getZ() >> 4);
        int fallbackY = Mth.clamp(
                target.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, center).getY(),
                minY, maxY);
        return new BlockPos(center.getX(), fallbackY, center.getZ());
    }

    private static void buildPortalAt(ServerLevel target, BlockPos bottomLeft, Direction.Axis axis) {
        Direction right = axis == Direction.Axis.X ? Direction.EAST : Direction.SOUTH;
        Direction front = axis == Direction.Axis.X ? Direction.SOUTH : Direction.EAST;
        BlockState frame = ModBlocks.BUTTER_BLOCK.defaultBlockState();

        // Clear entry space and add a landing ledge over melted butter lakes
        for (int depth = -1; depth <= 1; depth++) {
            for (int x = -1; x <= 2; x++) {
                BlockPos floor = bottomLeft.relative(right, x).relative(front, depth).below();
                if (depth == 0 || !target.getBlockState(floor).isSolidRender(target, floor)) {
                    target.setBlock(floor, frame, Block.UPDATE_ALL);
                }
                for (int y = 0; y <= 2; y++) {
                    if (depth != 0 && (x == 0 || x == 1)) {
                        target.setBlock(floor.above(y + 1), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    }
                }
            }
        }

        // Build 4x5 frame (2x3 interior)
        for (int y = -1; y <= 3; y++) {
            for (int x = -1; x <= 2; x++) {
                boolean border = x == -1 || x == 2 || y == -1 || y == 3;
                BlockPos p = bottomLeft.relative(right, x).above(y);
                target.setBlock(p, border ? frame : Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        }

        fillPortal(target, new PortalRect(bottomLeft, axis, 2, 3));
    }

    private static boolean isEmpty(BlockState state) {
        return state.isAir() || state.is(Blocks.FIRE);
    }

    private static boolean isFrame(LevelAccessor level, BlockPos pos) {
        return level.getBlockState(pos).is(ModTags.Blocks.PORTAL_FRAME_BLOCKS);
    }

    public record PortalRect(BlockPos bottomLeft, Direction.Axis axis, int width, int height) {}

    private ButterPortalHelper() {}
}