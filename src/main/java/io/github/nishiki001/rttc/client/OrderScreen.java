package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.qsd.QuantumStorageBlockEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Asks how many of something to make once, or always to have, and goes back to the stock. */
final class OrderScreen extends Screen {
    private static final int WIDTH = 176, HEIGHT = 92, PLAIN = 0xFFAEA8C4;
    /** The titanium of the Quantum Storage. */
    static final int LIGHT = 0xFFE4E0F2, DARK = 0xFF302C3E;
    private static final int[] STEPS = {1, 10, 64};

    @FunctionalInterface
    interface Order {
        void accept(int amount, boolean keep);
    }

    private final Screen parent;
    private final ItemStack kind;
    private final int kept;
    private final Order order;
    private EditBox amount;

    OrderScreen(Screen parent, ItemStack kind, int kept, Order order) {
        super(Component.translatable("gui.rttc.order.title", kind.getHoverName()));
        this.parent = parent;
        this.kind = kind;
        this.kept = kept;
        this.order = order;
    }

    @Override
    protected void init() {
        int left = (this.width - WIDTH) / 2, top = (this.height - HEIGHT) / 2;
        String before = this.amount == null ? Integer.toString(Math.max(1, this.kept)) : this.amount.getValue();
        this.amount = new EditBox(this.font, left + 34, top + 24, 60, 16, this.title);
        this.amount.setFilter(text -> text.matches("\\d{0,5}"));
        this.amount.setValue(before);
        addRenderableWidget(this.amount);
        for (int i = 0; i < STEPS.length; i++) {
            int step = STEPS[i];
            addRenderableWidget(Button.builder(Component.literal("+" + step), b -> this.amount.setValue(Integer.toString(Mth.clamp(amount() + step, 1, QuantumStorageBlockEntity.MOST))))
                    .bounds(left + 98 + i * 24, top + 22, 23, 20).build());
        }
        addRenderableWidget(Button.builder(Component.translatable("gui.rttc.order.make"), b -> order(false)).bounds(left + 8, top + 62, 52, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.rttc.order.keep"), b -> order(true)).bounds(left + 62, top + 62, 52, 20)
                .tooltip(Tooltip.create(Component.translatable("gui.rttc.order.keep.about"))).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose()).bounds(left + 116, top + 62, 52, 20).build());
        setInitialFocus(this.amount);
    }

    private int amount() {
        return this.amount.getValue().isEmpty() ? 0 : Integer.parseInt(this.amount.getValue());
    }

    private void order(boolean keep) {
        if (amount() > 0 || keep) {
            this.order.accept(amount(), keep);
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
            order(false);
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
