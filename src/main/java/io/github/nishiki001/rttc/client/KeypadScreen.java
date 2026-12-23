package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.door.KeypadMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.lwjgl.glfw.GLFW;

/** Twelve buttons and a display. The keyboard works too. */
public class KeypadScreen extends AbstractContainerScreen<KeypadMenu> {
    private static final int MARGIN = 10, SIZE = 20, STEP = 22, DISPLAY = 18, DISPLAY_HEIGHT = 16, KEYS = 40;
    private static final int GREY = 0xFFC6C6C6, LIGHT = 0xFFFFFFFF, DARK = 0xFF555555, BLACK = 0xFF000000, GLASS = 0xFF10240F, GREEN = 0xFF63F35B, RED = 0xFFF35B5B;
    /** From the top left, as on a telephone. */
    private static final int[] LAYOUT = {1, 2, 3, 4, 5, 6, 7, 8, 9, KeypadMenu.CLEAR, 0, KeypadMenu.ENTER};

    public KeypadScreen(KeypadMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 2 * MARGIN + 2 * STEP + SIZE;
        this.imageHeight = KEYS + 3 * STEP + SIZE + MARGIN;
    }

    @Override
    protected void init() {
        super.init();
        this.titleLabelX = (this.imageWidth - this.font.width(this.title)) / 2;
        for (int i = 0; i < LAYOUT.length; i++) {
            int key = LAYOUT[i];
            Component label = key == KeypadMenu.CLEAR ? Component.literal("C") : key == KeypadMenu.ENTER ? Component.literal("OK") : Component.literal(Integer.toString(key));
            addRenderableWidget(Button.builder(label, button -> press(key)).bounds(this.leftPos + MARGIN + i % 3 * STEP, this.topPos + KEYS + i / 3 * STEP, SIZE, SIZE).build());
        }
    }

    private void press(int key) {
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, key);
    }

    @Override
    public boolean charTyped(char typed, int modifiers) {
        if (typed >= '0' && typed <= '9') {
            press(typed - '0');
            return true;
        }
        return super.charTyped(typed, modifiers);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_BACKSPACE) {
            press(key == GLFW.GLFW_KEY_BACKSPACE ? KeypadMenu.CLEAR : KeypadMenu.ENTER);
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int right = this.leftPos + this.imageWidth, bottom = this.topPos + this.imageHeight;
        g.fill(this.leftPos, this.topPos, right, bottom, BLACK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 1, bottom - 1, DARK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 3, bottom - 3, LIGHT);
        g.fill(this.leftPos + 3, this.topPos + 3, right - 3, bottom - 3, GREY);
        int top = this.topPos + DISPLAY;
        g.fill(this.leftPos + MARGIN, top, right - MARGIN, top + DISPLAY_HEIGHT, DARK);
        g.fill(this.leftPos + MARGIN + 1, top + 1, right - MARGIN - 1, top + DISPLAY_HEIGHT - 1, GLASS);
        boolean wrong = this.menu.state() == KeypadMenu.WRONG;
        Component text = this.menu.length() > 0 ? Component.literal("*".repeat(this.menu.length()))
                : Component.translatable(wrong ? "gui.rttc.keypad.wrong" : this.menu.state() == KeypadMenu.NEW ? "gui.rttc.keypad.new" : "gui.rttc.keypad.code");
        g.drawString(this.font, text, this.leftPos + (this.imageWidth - this.font.width(text)) / 2, top + 4, wrong ? RED : GREEN, false);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
    }
}
