package com.example.buttermod.client;

import com.example.buttermod.ButterMod;
import com.example.buttermod.block.SummoningStationBlockEntity;
import com.example.buttermod.menu.SummoningStationMenu;
import com.example.buttermod.registry.ModBlocks;
import com.example.buttermod.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class SummoningStationScreen extends AbstractContainerScreen<SummoningStationMenu> {
    private static final ResourceLocation TEXTURE = ButterMod.id("textures/gui/summoning_station.png");

    private final ItemStack[] ghostItems = new ItemStack[] {
            new ItemStack(ModItems.DECAYING_HEART),
            new ItemStack(ModItems.BUTTER_BEACON),
            new ItemStack(ModItems.SYNTHETIC_SLIME),
            new ItemStack(ModBlocks.BUTTER_BLOCK, 64),
            new ItemStack(ModItems.OTTERS_EYE)
    };

    private final String[] slotLabels = new String[] {
            "Decaying Heart (x1)",
            "Butter Beacon (x1)",
            "Synthetic Slime (x1)",
            "Block of Butter (x64)",
            "Otter's Eye (x1)"
    };

    public SummoningStationScreen(SummoningStationMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = (this.width - this.imageWidth) / 2;
        int y = (this.height - this.imageHeight) / 2;
        guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

        boolean validBase = this.menu.hasValidBase();

        // Render unmistakably grayed-out placeholder icons inside unfilled ritual slots
        for (int i = 0; i < SummoningStationBlockEntity.SLOT_COUNT; i++) {
            Slot slot = this.menu.slots.get(i);
            if (!slot.hasItem()) {
                int sx = x + slot.x;
                int sy = y + slot.y;
                guiGraphics.renderFakeItem(this.ghostItems[i], sx, sy);
                // Depth-tested ghost overlay washes out item colors strictly on item pixels
                guiGraphics.fill(RenderType.guiGhostRecipeOverlay(), sx, sy, sx + 16, sy + 16, 0xC87A7A7A);

                // Push above item depth (z=150) to dim the placeholder softly into the slot
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(0.0F, 0.0F, 200.0F);
                int veil = validBase ? 0x88242028 : 0xAA3A1418;
                guiGraphics.fill(sx, sy, sx + 16, sy + 16, veil);
                guiGraphics.pose().popPose();
            }
        }

        // Show bold error banner inside the GUI if the 3x3 Butter Gem Block base is
        // missing
        if (!validBase) {
            guiGraphics.fill(x + 8, y + 57, x + this.imageWidth - 8, y + 71, 0xCC3B0D12);
            guiGraphics.renderOutline(x + 8, y + 57, this.imageWidth - 16, 14, 0xFFFF4040);
            guiGraphics.drawCenteredString(
                    this.font,
                    Component.literal("Needs 3x3 Butter Gem Block base!").withStyle(ChatFormatting.RED),
                    x + this.imageWidth / 2,
                    y + 60,
                    0xFFFF5555);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE6C86E, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle,
                this.inventoryLabelX, this.inventoryLabelY, 0xFFB8AFC4, false);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);

        if (this.hoveredSlot != null
                && this.hoveredSlot.index < SummoningStationBlockEntity.SLOT_COUNT
                && !this.hoveredSlot.hasItem()) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal("Requires: " + this.slotLabels[this.hoveredSlot.index])
                    .withStyle(ChatFormatting.GOLD));
            if (!this.menu.hasValidBase()) {
                lines.add(Component.literal("Place on a 3x3 Butter Gem Block platform first!")
                        .withStyle(ChatFormatting.RED));
            }
            guiGraphics.renderComponentTooltip(this.font, lines, mouseX, mouseY);
        }
    }
}