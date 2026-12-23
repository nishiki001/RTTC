package io.github.nishiki001.rttc.content.arcade;

import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModMenus;
import java.util.List;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** One player's game. It runs on the client, and again on the server with the keys that come from there: only that one's score counts. */
public class ArcadeMenu extends AbstractContainerMenu {
    private static final long MILLIS = 50;
    /** Ticks that a client may be ahead of the clock, for a connection that stutters. */
    private static final int AHEAD = 60;

    private final ContainerLevelAccess access;
    private final Player player;
    @Nullable
    private ArcadeGame.Title title;
    @Nullable
    private ArcadeGame game;
    private long started;
    private int played, starts;
    private List<List<BestList.Entry>> best = Stream.generate(List::<BestList.Entry>of).limit(ArcadeGame.Title.values().length).toList();

    public ArcadeMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL);
    }

    ArcadeMenu(int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(ModMenus.ARCADE.get(), containerId);
        this.access = access;
        this.player = inventory.player;
    }

    /** The button's number is the game's. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (!(player instanceof ServerPlayer) || button < 0 || button >= ArcadeGame.Title.values().length) {
            return false;
        }
        finish();
        long seed = player.getRandom().nextLong();
        start(ArcadeGame.Title.values()[button], seed);
        send(new ArcadePayloads.Start(this.containerId, this.title, seed));
        return true;
    }

    void start(ArcadeGame.Title title, long seed) {
        this.title = title;
        this.game = title.start(seed);
        this.started = Util.getMillis();
        this.played = 0;
        this.starts++;
    }

    /** On the server. Whoever plays faster than time goes by has changed their client, and the game doesn't count. */
    void play(byte[] keys) {
        if (this.game == null || !(this.player instanceof ServerPlayer)) {
            return;
        }
        this.played += keys.length;
        if (this.played > (Util.getMillis() - this.started) / MILLIS + AHEAD) {
            this.game = null;
            return;
        }
        for (byte key : keys) {
            this.game.tick(key);
        }
        if (this.game.isOver()) {
            finish();
        }
    }

    /** Also when the player walks away in the middle of it. */
    private void finish() {
        if (this.game != null && this.player instanceof ServerPlayer server && ArcadeScores.of(server.serverLevel()).add(this.title, this.player, this.game.score())) {
            sendBest();
        }
        this.game = null;
    }

    void sendBest() {
        if (this.player instanceof ServerPlayer server) {
            ArcadeScores scores = ArcadeScores.of(server.serverLevel());
            send(new ArcadePayloads.Best(this.containerId, Stream.of(ArcadeGame.Title.values()).map(scores::best).toList()));
        }
    }

    private void send(CustomPacketPayload payload) {
        if (this.player instanceof ServerPlayer server && !server.isFakePlayer()) { // not to other mods' fake players
            PacketDistributor.sendToPlayer(server, payload);
        }
    }

    void setBest(List<List<BestList.Entry>> best) {
        this.best = best;
    }

    public List<BestList.Entry> best(ArcadeGame.Title title) {
        return this.best.get(title.ordinal());
    }

    @Nullable
    public ArcadeGame game() {
        return this.game;
    }

    @Nullable
    public ArcadeGame.Title title() {
        return this.title;
    }

    /** Goes up by one with every game, so that the screen knows about a new one. */
    public int starts() {
        return this.starts;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        finish();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.ARCADE_MACHINE.get());
    }
}
