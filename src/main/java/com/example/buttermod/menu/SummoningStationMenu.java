package com.example.buttermod.menu;

import com.example.buttermod.block.SummoningStationBlockEntity;
import com.example.buttermod.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SummoningStationMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    private final Player player;

    public SummoningStationMenu(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory,
                new SimpleContainer(SummoningStationBlockEntity.SLOT_COUNT),
                new SimpleContainerData(1));
    }

    public SummoningStationMenu(int syncId, Inventory playerInventory, Container container, ContainerData data) {
        super(ModMenus.SUMMONING_STATION, syncId);
        checkContainerSize(container, SummoningStationBlockEntity.SLOT_COUNT);
        checkContainerDataCount(data, 1);
        this.container = container;
        this.data = data;
        this.player = playerInventory.player;

        int[] xs = { 26, 53, 80, 107, 134 };
        for (int i = 0; i < SummoningStationBlockEntity.SLOT_COUNT; i++) {
            final int slotIdx = i;
            this.addSlot(new Slot(container, slotIdx, xs[i], 35) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return SummoningStationMenu.this.hasValidBase()
                            && SummoningStationBlockEntity.isValidForSlot(slotIdx, stack);
                }

                @Override
                public int getMaxStackSize() {
                    return slotIdx == SummoningStationBlockEntity.SLOT_BUTTER_BLOCKS ? 64 : 1;
                }

                @Override
                public void setChanged() {
                    super.setChanged();
                    if (container instanceof SummoningStationBlockEntity station) {
                        station.checkAndTriggerRitual(SummoningStationMenu.this.player);
                    }
                }
            });
        }

        // Player Inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
    }

    public boolean hasValidBase() {
        return this.data.get(0) == 1;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            copy = stack.copy();

            if (index < SummoningStationBlockEntity.SLOT_COUNT) {
                if (!this.moveItemStackTo(stack, SummoningStationBlockEntity.SLOT_COUNT, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.hasValidBase()) {
                    return ItemStack.EMPTY;
                }
                boolean moved = false;
                for (int i = 0; i < SummoningStationBlockEntity.SLOT_COUNT; i++) {
                    if (SummoningStationBlockEntity.isValidForSlot(i, stack)) {
                        if (this.moveItemStackTo(stack, i, i + 1, false)) {
                            moved = true;
                            break;
                        }
                    }
                }
                if (!moved) {
                    return ItemStack.EMPTY;
                }
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (this.container instanceof SummoningStationBlockEntity station) {
                station.checkAndTriggerRitual(player);
            }
        }
        return copy;
    }
}