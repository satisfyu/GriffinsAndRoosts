package net.satisfy.griffins_and_roosts.client.gui;

import dev.architectury.networking.NetworkManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.network.RenameRoostPayload;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import org.lwjgl.glfw.GLFW;

public class RoostRenameScreen extends Screen {
    private static final int PANEL_WIDTH = 220;
    private static final int PANEL_HEIGHT = 90;
    private static final ResourceLocation FRAME_SPRITE = GriffinRoosts.identifier("roost_map/frame");
    private static final int INK = 0xFF3F2A14;

    private final BlockPos pos;
    private final String initialName;
    private EditBox nameField;
    private int left;
    private int top;

    public RoostRenameScreen(BlockPos pos, String name) {
        super(Component.translatable("gui.griffins_and_roosts.rename.title"));
        this.pos = pos;
        this.initialName = name;
    }

    @Override
    protected void init() {
        left = (width - PANEL_WIDTH) / 2;
        top = (height - PANEL_HEIGHT) / 2;
        nameField = new EditBox(font, left + 12, top + 28, PANEL_WIDTH - 24, 18, Component.translatable("gui.griffins_and_roosts.rename.title"));
        nameField.setMaxLength(RenameRoostPayload.MAX_LENGTH);
        nameField.setValue(initialName);
        nameField.setHint(RoostMapScreen.displayName(new RoostData.Roost(pos, "")));
        addRenderableWidget(nameField);
        setInitialFocus(nameField);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> submit()).bounds(left + 12, top + 56, (PANEL_WIDTH - 28) / 2, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose()).bounds(left + PANEL_WIDTH / 2 + 2, top + 56, (PANEL_WIDTH - 28) / 2, 20).build());
    }

    private void submit() {
        NetworkManager.sendToServer(new RenameRoostPayload(pos, nameField.getValue()));
        onClose();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            submit();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blitSprite(FRAME_SPRITE, left, top, PANEL_WIDTH, PANEL_HEIGHT);
        graphics.drawString(font, title, left + (PANEL_WIDTH - font.width(title)) / 2, top + 10, INK, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
