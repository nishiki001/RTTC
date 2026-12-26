package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.pipe.RequestMenu;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Asks how many of something to order, and goes back to the list. */
final class OrderScreen extends Screen {
    private static final int WIDTH = 176, HEIGHT = 92, PLAIN = 0xFFC6C6C6;
    static final int LIGHT = 0xFFFFFFFF, DARK = 0xFF373737;
    private static final int[] STEPS = {1, 10, 64};

    private final Screen parent;
    private final ItemStack kind;
    private final IntConsumer order;
    private EditBox amount;

    OrderScreen(Screen parent, ItemStack kind, IntConsumer order) {
        super(Component.translatable("gui.rttc.request_pipe.title", kind.getHoverName()));
        this.parent = parent;
        this.kind = kind;
        this.order = order;
    }

    @Override
    protected void init() {
        int left = (this.width - WIDTH) / 2, top = (this.height - HEIGHT) / 2;
        String before = this.amount == null ? "1" : this.amount.getValue();
        this.amount = new EditBox(this.font, left + 34, top + 24, 60, 16, this.title);
        this.amount.setFilter(text -> text.matches("\\d{0,5}"));
        this.amount.setValue(before);
        addRenderableWidget(this.amount);
        for (int i = 0; i < STEPS.length; i++) {
            int step = STEPS[i];
            addRenderableWidget(Button.builder(Component.literal("+" + step), b -> this.amount.setValue(Integer.toString(Mth.clamp(amount() + step, 1, RequestMenu.MOST))))
                    .bounds(left + 98 + i * 24, top + 22, 23, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.rttc.request_pipe.order"), b -> order()).bounds(left + 8, top + 62, 78, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose()).bounds(left + 90, top + 62, 78, 20).build());
        setInitialFocus(this.amount);
    }

    private int amount() {
        return this.amount.getValue().isEmpty() ? 0 : Integer.parseInt(this.amount.getValue());
    }

    private void order() {
        if (amount() > 0) {
            this.order.accept(amount());
            onClose();
        }
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(g, mouseX, mouseY, partialTick);
        int left = (this.width - WIDTH) / 2, top = (this.height - HEIGHT) / 2;
        g.fill(left - 1, top - 1, left + WIDTH + 1, top + HEIGHT + 1, DARK);
        g.fill(left, top, left + WIDTH, top + HEIGHT, LIGHT);
        g.fill(left + 1, top + 1, left + WIDTH, top + HEIGHT, PLAIN);
        g.drawString(this.font, this.title, left + 8, top + 8, DARK, false);
        g.renderFakeItem(this.kind, left + 10, top + 24);
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            order();
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
