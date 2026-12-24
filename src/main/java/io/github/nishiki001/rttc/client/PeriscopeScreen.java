package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.nishiki001.rttc.content.telescope.PeriscopeBlock;
import io.github.nishiki001.rttc.content.telescope.PeriscopeTubeBlock;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import org.lwjgl.glfw.GLFW;

/**
 * What somebody sees through a periscope. The game looks out of a marker at its top, which only exists here, the way spectators look out of a mob. As this is a screen,
 * nobody walks or digs meanwhile.
 */
final class PeriscopeScreen extends Screen {
    private static final ResourceLocation SCOPE = ResourceLocation.withDefaultNamespace("textures/misc/spyglass_scope.png");
    private static final int BLACK = 0xFF000000, LINES = 0x90000000, TEXT = 0xFFE8E0C0;
    /** Fields of view in degrees, and the one that counts as no zoom. */
    private static final int[] ZOOMS = {70, 35, 14, 6};
    private static final float STEEPEST = 80, KEY = 4;
    /** Of the compass: degrees between two lines and to its ends, and pixels for each. */
    private static final int LINE = 15, HALF = 45, WIDE = 2;
    private static final String[] WINDS = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
    private static final double REACH = 8;

    private final BlockPos pos;
    private final Marker eye;
    private final CameraType before;
    private int zoom;
    private double lastX, lastY;
    private boolean moved;

    private PeriscopeScreen(Minecraft minecraft, BlockPos pos, Vec3 at) {
        super(Component.translatable("block.rttc.periscope"));
        this.pos = pos;
        this.eye = new Marker(EntityType.MARKER, minecraft.level);
        this.eye.setPos(at);
        this.eye.setOldPosAndRot();
        this.before = minecraft.options.getCameraType();
        turn(minecraft.player.getYRot(), 0);
    }

    static void onUse(PlayerInteractEvent.RightClickBlock event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!event.getLevel().isClientSide || event.getHand() != InteractionHand.MAIN_HAND || event.getEntity() != minecraft.player || minecraft.screen != null || event.getEntity().isSecondaryUseActive()
                || !(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof PeriscopeBlock) || event.getItemStack().is(ModItems.PERISCOPE_TUBE)) {
            return;
        }
        Vec3 at = PeriscopeTubeBlock.eye(event.getLevel(), event.getPos());
        if (at != null) {
            minecraft.player.playSound(SoundEvents.SPYGLASS_USE, 1, 0.8F);
            PeriscopeScreen screen = new PeriscopeScreen(minecraft, event.getPos(), at);
            minecraft.setScreen(screen);
            minecraft.options.setCameraType(CameraType.FIRST_PERSON);
            minecraft.setCameraEntity(screen.eye);
        }
    }

    static void onHand(RenderHandEvent event) {
        if (Minecraft.getInstance().screen instanceof PeriscopeScreen) {
            event.setCanceled(true);
        }
    }

    static void onFov(ViewportEvent.ComputeFov event) {
        if (Minecraft.getInstance().screen instanceof PeriscopeScreen screen) {
            event.setFOV(ZOOMS[screen.zoom]);
        }
    }

    private void turn(float yaw, float pitch) {
        this.eye.setYRot(Mth.wrapDegrees(yaw));
        this.eye.setXRot(Mth.clamp(pitch, -STEEPEST, STEEPEST));
        this.eye.yRotO = this.eye.getYRot();
        this.eye.xRotO = this.eye.getXRot();
    }

    /** Further in, the same move turns it less. */
    private float fine() {
        return ZOOMS[this.zoom] / (float) ZOOMS[0];
    }

    @Override
    protected void init() {
        this.moved = false;
        InputConstants.grabOrReleaseMouse(this.minecraft.getWindow().getWindow(), InputConstants.CURSOR_DISABLED, 0, 0);
    }

    /** Whatever comes next, the player looks out of their own eyes again and has a mouse. */
    @Override
    public void removed() {
        InputConstants.grabOrReleaseMouse(this.minecraft.getWindow().getWindow(), InputConstants.CURSOR_NORMAL, this.minecraft.getWindow().getScreenWidth() / 2.0, this.minecraft.getWindow().getScreenHeight() / 2.0);
        this.minecraft.options.setCameraType(this.before);
        this.minecraft.setCameraEntity(this.minecraft.player);
    }

    /** Not when somebody hits the player, takes the periscope away or pushes them off. */
    @Override
    public void tick() {
        Vec3 at = PeriscopeTubeBlock.eye(this.minecraft.level, this.pos);
        if (at == null || !(this.minecraft.level.getBlockState(this.pos).getBlock() instanceof PeriscopeBlock) || this.minecraft.player.hurtTime > 0 || !this.pos.closerToCenterThan(this.minecraft.player.position(), REACH)) {
            onClose();
        } else {
            this.eye.setPos(at);
            this.eye.setOldPosAndRot();
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        if (this.moved) {
            double hand = this.minecraft.options.sensitivity().get() * 0.6 + 0.2, much = hand * hand * hand * 8 * 0.15 * this.minecraft.getWindow().getGuiScale() * fine();
            turn((float) (this.eye.getYRot() + (x - this.lastX) * much), (float) (this.eye.getXRot() + (y - this.lastY) * much * (this.minecraft.options.invertYMouse().get() ? -1 : 1)));
        }
        this.moved = true;
        this.lastX = x;
        this.lastY = y;
    }

    @Override
    public boolean mouseScrolled(double x, double y, double sideways, double up) {
        int zoom = Mth.clamp(this.zoom + Mth.sign(up), 0, ZOOMS.length - 1);
        if (zoom != this.zoom) {
            this.zoom = zoom;
            this.minecraft.player.playSound(SoundEvents.SPYGLASS_USE, 0.5F, 1.5F);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (this.minecraft.options.keyShift.matches(key, scan) || this.minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        int right = key == GLFW.GLFW_KEY_RIGHT || this.minecraft.options.keyRight.matches(key, scan) ? 1 : key == GLFW.GLFW_KEY_LEFT || this.minecraft.options.keyLeft.matches(key, scan) ? -1 : 0;
        int down = key == GLFW.GLFW_KEY_DOWN || this.minecraft.options.keyDown.matches(key, scan) ? 1 : key == GLFW.GLFW_KEY_UP || this.minecraft.options.keyUp.matches(key, scan) ? -1 : 0;
        if (right != 0 || down != 0) {
            turn(this.eye.getYRot() + right * KEY * fine(), this.eye.getXRot() + down * KEY * fine());
            return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int round = Math.min(this.width, this.height), left = (this.width - round) / 2, top = (this.height - round) / 2, x = this.width / 2, y = this.height / 2;
        graphics.fill(left, y, left + round, y + 1, LINES);
        graphics.fill(x, top, x + 1, top + round, LINES);
        for (int i = 1; i <= 8; i++) {
            int mark = i % 4 == 0 ? 5 : 2, away = i * round / 20;
            graphics.fill(x - away, y - mark, x - away + 1, y + mark + 1, LINES);
            graphics.fill(x + away, y - mark, x + away + 1, y + mark + 1, LINES);
        }
        RenderSystem.enableBlend();
        graphics.blit(SCOPE, left, top, 0, 0, round, round, round, round);
        RenderSystem.disableBlend();
        graphics.fill(0, 0, left, this.height, BLACK);
        graphics.fill(left + round, 0, this.width, this.height, BLACK);
        graphics.fill(0, 0, this.width, top, BLACK);
        graphics.fill(0, top + round, this.width, this.height, BLACK);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int x = this.width / 2, bottom = this.height - 12;
        graphics.fill(x - HALF * WIDE - 4, bottom - 17, x + HALF * WIDE + 5, bottom + 10, BLACK);
        for (int degrees = 0; degrees < 360; degrees += LINE) {
            int away = Math.round(Mth.wrapDegrees(degrees - this.eye.getYRot()) * WIDE);
            if (Math.abs(away) <= HALF * WIDE) {
                boolean named = degrees % 45 == 0;
                graphics.fill(x + away, bottom - (named ? 5 : 3), x + away + 1, bottom, TEXT);
                if (named) {
                    graphics.drawCenteredString(this.font, WINDS[degrees / 45], x + away, bottom + 1, TEXT);
                }
            }
        }
        graphics.drawCenteredString(this.font, Mth.positiveModulo(Math.round(this.eye.getYRot()) + 180, 360) + "\u00B0   x" + ZOOMS[0] / ZOOMS[this.zoom], x, bottom - 15, TEXT);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
