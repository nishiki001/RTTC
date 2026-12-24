package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.arcade.ArcadeGame;
import io.github.nishiki001.rttc.content.arcade.ArcadeMenu;
import io.github.nishiki001.rttc.content.arcade.ArcadePayloads;
import io.github.nishiki001.rttc.content.party.BestList;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The game on the left, the best of it on the right, and a button for each game below. Arrows or WASD, and space. */
public class ArcadeScreen extends AbstractContainerScreen<ArcadeMenu> {
    private static final int MARGIN = 8, TOP = 18, LIST = 98, LINE = 11, BUTTON = 20, GAP = 6;
    /** Ticks between two messages to the server. */
    private static final int SEND = 10;
    private static final int BLACK = 0xFF000000, LIGHT = 0xFFFFFFFF, DARK = 0xFF555555, GREY = 0xFFC6C6C6, GLASS = 0xFF0C0C14, YELLOW = 0xFFF8E060, WHITE = 0xFFF0F0F0, FAINT = 0xFF9098A8, VEIL = 0xB0000000;

    /** The bits of {@link ArcadeGame}: what is down now, and what was at any time since the last tick. */
    private int held, tapped;
    /** Games that were started here, and whether the server has been asked for another. */
    private int seen;
    private boolean waiting;
    private final ByteArrayOutputStream keys = new ByteArrayOutputStream();

    public ArcadeScreen(ArcadeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = MARGIN * 3 + ArcadeGame.WIDTH + LIST;
        this.imageHeight = TOP + ArcadeGame.HEIGHT + GAP + BUTTON + MARGIN;
        this.seen = menu.starts();
    }

    @Override
    protected void init() {
        super.init();
        ArcadeGame.Title[] titles = ArcadeGame.Title.values();
        int spare = this.imageWidth - 2 * MARGIN - (titles.length - 1) * GAP, x = this.leftPos + MARGIN;
        for (ArcadeGame.Title title : titles) {
            spare -= this.font.width(name(title));
        }
        for (ArcadeGame.Title title : titles) {
            int width = this.font.width(name(title)) + spare / titles.length;
            addRenderableWidget(Button.builder(name(title), button -> begin(title))
                    .bounds(x, this.topPos + this.imageHeight - MARGIN - BUTTON, width, BUTTON).build());
            x += width + GAP;
        }
    }

    private static Component name(ArcadeGame.Title title) {
        return Component.translatable("gui.rttc.arcade." + title.name().toLowerCase(Locale.ROOT));
    }

    private void begin(ArcadeGame.Title title) {
        if (this.waiting) {
            return;
        }
        send(); // the server ends the old one when it hears of the new one, so nothing more is played of it here
        this.waiting = true;
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, title.ordinal());
        setFocused(null);
    }

    @Override
    protected void containerTick() {
        ArcadeGame game = this.menu.game();
        if (game == null) {
            return;
        }
        if (this.seen != this.menu.starts()) {
            this.seen = this.menu.starts();
            this.waiting = false;
            this.tapped = 0;
        }
        if (this.waiting || game.isOver()) {
            return;
        }
        int now = this.held | this.tapped;
        this.tapped = 0;
        this.keys.write(now);
        game.tick(now);
        switch (game.sound()) {
            case SCORE -> beep(1.8F);
            case HIT -> beep(0.9F);
            case JUMP -> beep(1.3F);
            case OVER -> beep(0.5F);
            case NONE -> {}
        }
        if (this.keys.size() >= SEND || game.isOver()) {
            send();
        }
    }

    private void beep(float pitch) {
        this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BIT.value(), pitch, 0.25F));
    }

    private void send() {
        if (this.keys.size() > 0) {
            PacketDistributor.sendToServer(new ArcadePayloads.Keys(this.keys.toByteArray()));
            this.keys.reset();
        }
    }

    /** What was played since the last message counts as well. */
    @Override
    public void onClose() {
        send();
        super.onClose();
    }

    private static int bit(int key) {
        return switch (key) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> ArcadeGame.LEFT;
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> ArcadeGame.RIGHT;
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> ArcadeGame.UP;
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> ArcadeGame.DOWN;
            case GLFW.GLFW_KEY_SPACE -> ArcadeGame.FIRE;
            default -> 0;
        };
    }

    private boolean isPlaying() {
        return this.menu.game() != null && !this.menu.game().isOver();
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        int bit = bit(key);
        if (bit == 0 || this.menu.game() == null) {
            return super.keyPressed(key, scanCode, modifiers);
        }
        if (!isPlaying() && key == GLFW.GLFW_KEY_SPACE && (this.held & bit) == 0) {
            begin(this.menu.title());
        }
        this.held |= bit;
        this.tapped |= bit;
        return true;
    }

    @Override
    public boolean keyReleased(int key, int scanCode, int modifiers) {
        this.held &= ~bit(key);
        return super.keyReleased(key, scanCode, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int right = this.leftPos + this.imageWidth, bottom = this.topPos + this.imageHeight;
        g.fill(this.leftPos, this.topPos, right, bottom, BLACK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 1, bottom - 1, DARK);
        g.fill(this.leftPos + 1, this.topPos + 1, right - 3, bottom - 3, LIGHT);
        g.fill(this.leftPos + 3, this.topPos + 3, right - 3, bottom - 3, GREY);
        int x = this.leftPos + MARGIN, y = this.topPos + TOP;
        g.fill(x - 1, y - 1, x + ArcadeGame.WIDTH + 1, y + ArcadeGame.HEIGHT + 1, DARK);
        g.fill(x, y, x + ArcadeGame.WIDTH, y + ArcadeGame.HEIGHT, GLASS);
        ArcadeGame game = this.menu.game();
        int middle = x + ArcadeGame.WIDTH / 2;
        if (game == null) {
            g.drawCenteredString(this.font, Component.translatable("gui.rttc.arcade.choose"), middle, y + 40, YELLOW);
            g.drawCenteredString(this.font, Component.translatable("gui.rttc.arcade.keys"), middle, y + 54, FAINT);
        } else {
            g.drawManaged(() -> game.draw((left, top, width, height, colour) -> { // all boxes at once
                if (width > 0 && height > 0) {
                    g.fill(x + left, y + top, x + Math.min(left + width, ArcadeGame.WIDTH), y + Math.min(top + height, ArcadeGame.HEIGHT), colour);
                }
            }));
            g.drawString(this.font, Integer.toString(game.score()), x + 3, y + 3, WHITE);
            if (game.isOver()) {
                g.fill(x, y + 34, x + ArcadeGame.WIDTH, y + 72, VEIL);
                g.drawCenteredString(this.font, Component.translatable("gui.rttc.arcade.over", game.score()), middle, y + 40, YELLOW);
                g.drawCenteredString(this.font, Component.translatable("gui.rttc.arcade.again"), middle, y + 56, WHITE);
            }
        }
        list(g, x + ArcadeGame.WIDTH + MARGIN, y);
    }

    private void list(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + LIST + 1, y + ArcadeGame.HEIGHT + 1, DARK);
        g.fill(x, y, x + LIST, y + ArcadeGame.HEIGHT, GLASS);
        ArcadeGame.Title title = this.menu.title() == null ? ArcadeGame.Title.WORM : this.menu.title();
        g.drawCenteredString(this.font, name(title), x + LIST / 2, y + 3, YELLOW);
        List<BestList.Entry> best = this.menu.best(title);
        for (int i = 0; i < best.size(); i++) {
            BestList.Entry entry = best.get(i);
            String score = Integer.toString(entry.score());
            int colour = entry.player().equals(this.minecraft.player.getUUID()) ? YELLOW : WHITE, line = y + 15 + i * LINE, left = LIST - 6 - this.font.width(score);
            g.drawString(this.font, this.font.plainSubstrByWidth((i + 1) + " " + entry.name(), left - 6), x + 3, line, colour, false);
            g.drawString(this.font, score, x + 3 + left, line, colour, false);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(this.font, this.title, MARGIN, 6, 0x404040, false);
    }
}
