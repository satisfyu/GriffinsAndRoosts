package net.satisfy.griffins_and_roosts.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.satisfy.griffins_and_roosts.core.menu.GriffinInventoryMenu;

public class GriffinInventoryScreen extends HorseInventoryScreen {
    private static final ResourceLocation SLOT_SPRITE = GriffinRoosts.identifier("container/griffin/utility_slot");
    private final GriffinInventoryMenu griffinMenu;

    public GriffinInventoryScreen(GriffinInventoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, menu.griffin(), menu.columns());
        this.griffinMenu = menu;
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        if (!isHovering(GriffinInventoryMenu.GEAR_X, GriffinInventoryMenu.GEAR_Y, 16, 16, mouseX, mouseY)) {
            return;
        }
        Component blocked = griffinMenu.griffin().gadgetBlocked(menu.getCarried());
        if (blocked != null) {
            graphics.renderTooltip(font, blocked.copy().withStyle(ChatFormatting.GOLD), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        super.renderBg(graphics, partialTick, mouseX, mouseY);
        if (griffinMenu.griffin().canUseSlot(EquipmentSlot.BODY)) {
            graphics.blitSprite(SLOT_SPRITE, leftPos + GriffinInventoryMenu.GEAR_X - 1, topPos + GriffinInventoryMenu.GEAR_Y - 1, 18, 18);
            graphics.blitSprite(SLOT_SPRITE, leftPos + GriffinInventoryMenu.GEAR_X - 1, topPos + GriffinInventoryMenu.UTILITY_Y - 1, 18, 18);
        }
    }
}
