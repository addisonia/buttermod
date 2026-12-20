package com.example.buttermod.block;

import com.example.buttermod.entity.CowonculusEntity;
import com.example.buttermod.menu.SummoningStationMenu;
import com.example.buttermod.network.CowonculusAtmospherePayload;
import com.example.buttermod.registry.ModBlockEntities;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModEntities;
import com.example.buttermod.registry.ModItems;
import com.example.buttermod.util.ModAdvancements;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SummoningStationBlockEntity extends BlockEntity implements Container, MenuProvider {
    public static final int SLOT_DECAYING_HEART = 0;
    public static final int SLOT_BUTTER_BEACON = 1;
    public static final int SLOT_SYNTHETIC_SLIME = 2;
    public static final int SLOT_BUTTER_BLOCKS = 3;
    public static final int SLOT_OTTERS_EYE = 4;
    public static final int SLOT_COUNT = 5;

    private static final int TICK_POWER_START = 80; // 4s
    private static final int TICK_RED_MESSAGE = 140; // 7s
    private static final int TICK_POWER_END = 320; // 16s (after 12s of powering up)
    private static final int TICK_COWONCULUS_SPAWN = 440; // 22s (after 6s of silence)

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private boolean ritualRunning = false;
    private int ritualTicks = 0;
    @Nullable
    private UUID summonerUuid;

    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            if (index == 0) {
                return (level != null && SummoningStationBlock.hasValidBase(level, worldPosition)) ? 1 : 0;
            }
            return 0;
        }

        @Override
        public void set(int index, int value) {
        }

        @Override
        public int getCount() {
            return 1;
        }
    };

    public SummoningStationBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SUMMONING_STATION, pos, state);
    }

    public boolean isRitualRunning() {
        return this.ritualRunning;
    }

    public static boolean isValidForSlot(int slot, ItemStack stack) {
        return switch (slot) {
            case SLOT_DECAYING_HEART -> stack.is(ModItems.DECAYING_HEART);
            case SLOT_BUTTER_BEACON -> stack.is(ModItems.BUTTER_BEACON);
            case SLOT_SYNTHETIC_SLIME -> stack.is(ModItems.SYNTHETIC_SLIME);
            case SLOT_BUTTER_BLOCKS -> stack.is(ModBlocks.BUTTER_BLOCK.asItem());
            case SLOT_OTTERS_EYE -> stack.is(ModItems.OTTERS_EYE);
            default -> false;
        };
    }

    public boolean areAllRequirementsFulfilled() {
        return this.items.get(SLOT_DECAYING_HEART).is(ModItems.DECAYING_HEART)
                && this.items.get(SLOT_DECAYING_HEART).getCount() >= 1
                && this.items.get(SLOT_BUTTER_BEACON).is(ModItems.BUTTER_BEACON)
                && this.items.get(SLOT_BUTTER_BEACON).getCount() >= 1
                && this.items.get(SLOT_SYNTHETIC_SLIME).is(ModItems.SYNTHETIC_SLIME)
                && this.items.get(SLOT_SYNTHETIC_SLIME).getCount() >= 1
                && this.items.get(SLOT_BUTTER_BLOCKS).is(ModBlocks.BUTTER_BLOCK.asItem())
                && this.items.get(SLOT_BUTTER_BLOCKS).getCount() >= 64
                && this.items.get(SLOT_OTTERS_EYE).is(ModItems.OTTERS_EYE)
                && this.items.get(SLOT_OTTERS_EYE).getCount() >= 1;
    }

    public void checkAndTriggerRitual(@Nullable Player triggerPlayer) {
        if (this.level == null || this.level.isClientSide || this.ritualRunning) {
            return;
        }
        if (!SummoningStationBlock.hasValidBase(this.level, this.worldPosition)) {
            return;
        }
        if (!areAllRequirementsFulfilled()) {
            return;
        }

        for (int i = 0; i < SLOT_COUNT; i++) {
            this.items.set(i, ItemStack.EMPTY);
        }
        this.ritualRunning = true;
        this.ritualTicks = 0;
        if (triggerPlayer != null) {
            this.summonerUuid = triggerPlayer.getUUID();
        }
        this.setChanged();

        if (this.level instanceof ServerLevel serverLevel) {
            for (ServerPlayer sp : getNearbyPlayers(serverLevel, this.worldPosition, 160.0)) {
                ModAdvancements.grant(sp, "prometheus");
                if (sp.containerMenu instanceof SummoningStationMenu) {
                    sp.closeContainer();
                }
            }
            serverLevel.playSound(null, this.worldPosition, SoundEvents.BEACON_ACTIVATE,
                    SoundSource.BLOCKS, 1.8F, 0.7F);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SummoningStationBlockEntity station) {
        if (!station.ritualRunning || !(level instanceof ServerLevel serverLevel)) {
            return;
        }

        station.ritualTicks++;
        int t = station.ritualTicks;
        List<ServerPlayer> players = getNearbyPlayers(serverLevel, pos, 260.0);

        if (t == TICK_POWER_START) {
            serverLevel.setBlockAndUpdate(pos, state.setValue(SummoningStationBlock.ACTIVE, true));
            serverLevel.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 2.5F, 0.5F);
            serverLevel.playSound(null, pos, SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 1.5F, 0.45F);
        }

        if (t >= TICK_POWER_START && t < TICK_POWER_END) {
            float progress = (float) (t - TICK_POWER_START) / (float) (TICK_POWER_END - TICK_POWER_START);

            CowonculusAtmospherePayload packet = new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_DARK,
                    0.0F,
                    0.45F + progress * 0.95F);
            for (ServerPlayer sp : players) {
                ServerPlayNetworking.send(sp, packet);
            }

            if (t % 12 == 0) {
                float pitch = 0.55F + progress * 1.15F;
                serverLevel.playSound(null, pos, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 2.2F, pitch);
                serverLevel.playSound(null, pos, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 1.4F, pitch * 0.85F);
            }
            if (t % 18 == 0) {
                serverLevel.playSound(null, pos, SoundEvents.RAVAGER_STEP, SoundSource.BLOCKS, 2.0F, 0.4F);
            }

            serverLevel.sendParticles(
                    ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
                    6, 0.45, 0.9, 0.45, 0.08);
            serverLevel.sendParticles(
                    new BlockParticleOption(ParticleTypes.BLOCK, ModBlocks.BUTTER_GEM_BLOCK.defaultBlockState()),
                    pos.getX() + 0.5, pos.getY() + 0.15, pos.getZ() + 0.5,
                    12, 2.5, 0.25, 2.5, 0.12);
        }

        if (t == TICK_RED_MESSAGE) {
            Component msg = Component.literal("This Machine Is There To Please")
                    .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD);
            for (ServerPlayer sp : players) {
                sp.sendSystemMessage(msg);
            }
        }

        if (t == TICK_POWER_END) {
            serverLevel.setBlockAndUpdate(pos, state.setValue(SummoningStationBlock.ACTIVE, false));
            serverLevel.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2.4F, 0.45F);
        }

        if (t >= TICK_POWER_END && t < TICK_COWONCULUS_SPAWN) {
            CowonculusAtmospherePayload packet = new CowonculusAtmospherePayload(
                    CowonculusAtmospherePayload.SKY_PURPLE, 0.0F, 0.0F);
            for (ServerPlayer sp : players) {
                ServerPlayNetworking.send(sp, packet);
            }
        }

        if (t == TICK_COWONCULUS_SPAWN) {
            spawnCowonculus(serverLevel, pos, players, station.summonerUuid);
            station.ritualRunning = false;
            station.ritualTicks = 0;
            station.setChanged();
        }
    }

    private static void spawnCowonculus(ServerLevel level, BlockPos stationPos,
            List<ServerPlayer> players, @Nullable UUID summonerUuid) {
        ServerPlayer target = null;
        if (summonerUuid != null) {
            Player found = level.getPlayerByUUID(summonerUuid);
            if (found instanceof ServerPlayer sp && sp.isAlive()) {
                target = sp;
            }
        }
        if (target == null && !players.isEmpty()) {
            target = players.get(0);
        }

        double angle = target != null
                ? Math.toRadians(target.getYRot() + 90.0)
                : level.random.nextDouble() * Math.PI * 2.0;
        double spawnDist = 165.0;
        int sx = (int) Math.round(stationPos.getX() + Math.cos(angle) * spawnDist);
        int sz = (int) Math.round(stationPos.getZ() + Math.sin(angle) * spawnDist);
        int sy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sx, sz);

        CowonculusEntity boss = ModEntities.COWONCULUS.create(level);
        if (boss != null) {
            boss.moveTo(sx + 0.5, sy, sz + 0.5, 0.0F, 0.0F);
            boss.setPersistenceRequired();
            if (target != null) {
                boss.setTarget(target);
            }
            level.addFreshEntity(boss);
        }

        CowonculusAtmospherePayload fogPacket = new CowonculusAtmospherePayload(
                CowonculusAtmospherePayload.SKY_PURPLE, 1.0F, 1.2F);
        for (ServerPlayer sp : players) {
            ServerPlayNetworking.send(sp, fogPacket);
            sp.playNotifySound(SoundEvents.COW_AMBIENT, SoundSource.HOSTILE, 6.0F, 0.22F);
            sp.playNotifySound(SoundEvents.COW_HURT, SoundSource.HOSTILE, 5.0F, 0.18F);
            sp.playNotifySound(SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 3.5F, 0.35F);
            sp.playNotifySound(SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 4.0F, 0.30F);
        }
    }

    private static List<ServerPlayer> getNearbyPlayers(ServerLevel level, BlockPos pos, double radius) {
        double r2 = radius * radius;
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer sp : level.players()) {
            if (sp.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= r2) {
                out.add(sp);
            }
        }
        return out;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
        tag.putBoolean("RitualRunning", this.ritualRunning);
        tag.putInt("RitualTicks", this.ritualTicks);
        if (this.summonerUuid != null) {
            tag.putUUID("Summoner", this.summonerUuid);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, this.items, registries);
        this.ritualRunning = tag.getBoolean("RitualRunning");
        this.ritualTicks = tag.getInt("RitualTicks");
        this.summonerUuid = tag.hasUUID("Summoner") ? tag.getUUID("Summoner") : null;
    }

    @Override
    public int getContainerSize() {
        return SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack s : this.items)
            if (!s.isEmpty())
                return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (this.ritualRunning)
            return ItemStack.EMPTY;
        ItemStack result = ContainerHelper.removeItem(this.items, slot, amount);
        if (!result.isEmpty())
            this.setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (this.ritualRunning)
            return ItemStack.EMPTY;
        return ContainerHelper.takeItem(this.items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (this.ritualRunning)
            return;
        this.items.set(slot, stack);
        int limit = (slot == SLOT_BUTTER_BLOCKS) ? 64 : 1;
        if (stack.getCount() > limit)
            stack.setCount(limit);
        this.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return !this.ritualRunning && Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        this.items.clear();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.buttermod.summoning_station");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
        return new SummoningStationMenu(syncId, playerInventory, this, this.dataAccess);
    }
}