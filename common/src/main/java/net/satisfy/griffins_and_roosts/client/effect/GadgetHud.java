package net.satisfy.griffins_and_roosts.client.effect;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;

public class GadgetHud {
    private static final int OFFSET_X = 95;
    private static final int OFFSET_Y = 41;

    private GadgetHud() {
    }

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.options.hideGui || !PlatformHelper.showGadgetInfo() || !(player.getVehicle() instanceof Griffin griffin) || griffin.getControllingPassenger() != player) {
            return;
        }
        ItemStack load = griffin.getGadgetLoad();
        int gadget = griffin.getGadget();
        int x = graphics.guiWidth() / 2 + OFFSET_X;
        int y = graphics.guiHeight() - OFFSET_Y;
        if (gadget != Griffin.GADGET_DISPENSER && gadget != Griffin.GADGET_CAULDRON) {
            return;
        }
        ItemStack shown = load.isEmpty() ? griffin.gadgetIcon() : load;
        int count = gadget == Griffin.GADGET_CAULDRON ? griffin.getWater() : load.getCount();
        graphics.renderItem(shown, x, y);
        graphics.renderItemDecorations(minecraft.font, shown, x, y, String.valueOf(count));
    }
}
