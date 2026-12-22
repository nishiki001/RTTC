package io.github.nishiki001.rttc.client.dev;

import io.github.nishiki001.rttc.RTTC;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.BackupConfirmScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Dev-only scripted screenshots for comparing world-gen variants. Inactive unless the {@code rttc.devshots} system
 * property names a viewpoint file (see the {@code devshots} run in build.gradle). Each non-empty, non-# line is
 * {@code name x y z yaw pitch}; lines starting with {@code /} are server commands run right after the next shot's
 * teleport, once its chunks are loaded (e.g. to build a calibration scene). Clouds are turned off, and so is
 * smooth lighting unless the file has a line {@code @smooth}. In a singleplayer world it switches to spectator, noon, clear weather, hides the HUD,
 * then for each viewpoint teleports, waits for the chunks to render and saves
 * {@code screenshots/<world>-<name>.png}. It quits the game after the last one. Test worlds carry world-gen
 * datapacks, which the game flags as experimental, so it also confirms that warning screen on its own.
 */
public final class DevShots {
    private record Shot(String name, double x, double y, double z, float yaw, float pitch, List<String> commands) {}

    private static final int MIN_WAIT = 160;  // ticks after each teleport
    private static final int MAX_WAIT = 900;
    private static final int COMMAND_DELAY = 100; // ticks after a teleport before that shot's commands run
    private static final int MOUSE_DELAY = 20; // ticks from opening a screen to the first click, and between clicks
    private final List<Shot> shots;
    private int index;
    private int wait = -1;
    private boolean prepared;
    private static boolean smoothLighting;
    private int quitIn = -1;

    private DevShots(List<Shot> shots) {
        this.shots = shots;
    }

    /** Called from the client entry point; a no-op unless the property is set. */
    public static void registerIfRequested() {
        String spec = System.getProperty("rttc.devshots", "");
        if (spec.isBlank()) {
            return;
        }
        List<Shot> shots = new ArrayList<>();
        List<String> pending = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(Path.of(spec))) {
                String l = line.strip();
                if (l.isEmpty() || l.startsWith("#")) {
                    continue;
                }
                if (l.equals("@smooth")) { // keep smooth lighting on, as players see it
                    smoothLighting = true;
                    continue;
                }
                // @use x y z: open that block's screen for the NEXT shot. Then @click x y [mouse button] or @drag x y dx dy in it,
                // one after the other, in GUI pixels from the middle of the window.
                if (l.startsWith("@use ") || l.startsWith("@click ") || l.startsWith("@drag ")) {
                    pending.add(l);
                    continue;
                }
                if (l.startsWith("/")) { // server command, run after the NEXT shot's teleport
                    pending.add(l.substring(1));
                    continue;
                }
                String[] p = l.split("\\s+");
                shots.add(new Shot(p[0], Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                        Float.parseFloat(p[4]), Float.parseFloat(p[5]), List.copyOf(pending)));
                pending.clear();
            }
        } catch (IOException | RuntimeException e) {
            RTTC.LOGGER.error("[devshots] cannot read viewpoint file {}", spec, e);
            return;
        }
        RTTC.LOGGER.info("[devshots] {} viewpoints from {}", shots.size(), spec);
        DevShots handler = new DevShots(shots);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, e -> handler.tick());
    }

    /** Presses "I know what I'm doing!" on the experimental-settings backup prompt (dev runs only). */
    private static void confirmExperimentalWarning(BackupConfirmScreen screen) {
        for (GuiEventListener child : screen.children()) {
            if (child instanceof Button button && button.getMessage().getContents() instanceof TranslatableContents tc
                    && tc.getKey().equals("selectWorld.backupJoinSkipButton")) {
                RTTC.LOGGER.info("[devshots] skipping the experimental-settings warning for this test world");
                button.onPress();
                return;
            }
        }
    }

    private static int[] numbers(String command) {
        return Arrays.stream(command.split(" ")).skip(1).mapToInt(Integer::parseInt).toArray();
    }

    /** A click, or a left drag if there are four numbers, with the events that MouseHandler fires for other mods. */
    private static void mouse(Minecraft mc, int[] p) {
        double x = mc.screen.width / 2.0 + p[0], y = mc.screen.height / 2.0 + p[1];
        int button = p.length == 3 ? p[2] : 0;
        if (!ClientHooks.onScreenMouseClickedPre(mc.screen, x, y, button)) {
            mc.screen.mouseClicked(x, y, button);
        }
        if (p.length == 4) {
            x += p[2];
            y += p[3];
            if (!ClientHooks.onScreenMouseDragPre(mc.screen, x, y, 0, p[2], p[3])) {
                mc.screen.mouseDragged(x, y, 0, p[2], p[3]);
            }
        }
        if (!ClientHooks.onScreenMouseReleasedPre(mc.screen, x, y, button)) {
            mc.screen.mouseReleased(x, y, button);
        }
    }

    private void tick() {
        Minecraft mc = Minecraft.getInstance();
        MinecraftServer server = mc.getSingleplayerServer();
        if (mc.level == null && mc.screen instanceof BackupConfirmScreen screen) {
            confirmExperimentalWarning(screen); // test worlds carry world-gen datapacks, which count as experimental
            return;
        }
        if (mc.level == null || mc.player == null || server == null) {
            return;
        }
        if (this.quitIn >= 0) {
            if (this.quitIn-- == 0) {
                RTTC.LOGGER.info("[devshots] done, quitting");
                mc.stop();
            }
            return;
        }
        if (!this.prepared) {
            this.prepared = true;
            mc.options.hideGui = true;
            mc.options.pauseOnLostFocus = false; // otherwise an unfocused window pauses and we shoot the menu
            mc.options.ambientOcclusion().set(smoothLighting); // default off: flat Alpha-style face shading
            mc.options.cloudStatus().set(CloudStatus.OFF); // clouds drift through calibration samples
            server.execute(() -> {
                ServerLevel level = server.overworld();
                server.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, server);
                server.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
                level.setDayTime(6000);
                level.setWeatherParameters(1_000_000, 0, false, false);
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    p.setGameMode(GameType.SPECTATOR);
                }
            });
        }
        if (this.index >= this.shots.size()) {
            this.quitIn = 40;
            return;
        }
        Shot shot = this.shots.get(this.index);
        if (this.wait < 0) {
            server.execute(() -> {
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    p.teleportTo(server.overworld(), shot.x(), shot.y(), shot.z(), shot.yaw(), shot.pitch());
                }
            });
            this.wait = 0;
            return;
        }
        if (mc.screen != null && shot.commands().stream().noneMatch(c -> c.startsWith("@use "))) {
            mc.setScreen(null); // close pause menu / any screen, then wait the full time again
            this.wait = 0;
            return;
        }
        this.wait++;
        if (this.wait == COMMAND_DELAY && !shot.commands().isEmpty()) {
            // chunks around the new position are loaded by now; /fill refuses unloaded positions
            server.execute(() -> {
                for (String cmd : shot.commands()) {
                    if (cmd.startsWith("@click ") || cmd.startsWith("@drag ")) {
                        continue; // see mouse()
                    }
                    if (cmd.startsWith("@use ")) {
                        int[] p = numbers(cmd);
                        if (server.overworld().getBlockEntity(new BlockPos(p[0], p[1], p[2])) instanceof MenuProvider menu) {
                            server.getPlayerList().getPlayers().forEach(player -> player.openMenu(menu));
                        }
                        continue;
                    }
                    RTTC.LOGGER.info("[devshots] /{}", cmd);
                    server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), cmd);
                }
            });
        }
        List<String> mouse = shot.commands().stream().filter(c -> c.startsWith("@click ") || c.startsWith("@drag ")).toList();
        int sinceOpen = this.wait - COMMAND_DELAY - MOUSE_DELAY;
        if (sinceOpen >= 0 && sinceOpen % MOUSE_DELAY == 0 && sinceOpen / MOUSE_DELAY < mouse.size() && mc.screen != null) {
            mouse(mc, numbers(mouse.get(sinceOpen / MOUSE_DELAY)));
        }
        int minWait = shot.commands().isEmpty() ? MIN_WAIT : COMMAND_DELAY + MIN_WAIT;
        boolean rendered = mc.levelRenderer.hasRenderedAllSections();
        if (this.wait >= MAX_WAIT || (this.wait >= minWait && rendered)) {
            String name = server.getWorldData().getLevelName() + "-" + shot.name() + ".png";
            int waited = this.wait;
            Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(),
                    msg -> RTTC.LOGGER.info("[devshots] {} ({} ticks, rendered={})", name, waited, rendered));
            this.index++;
            this.wait = -1;
            mc.player.closeContainer();
        }
    }
}
