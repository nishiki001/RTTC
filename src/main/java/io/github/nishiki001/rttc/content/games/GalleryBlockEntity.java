package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** A round of half a minute for one player: ducks around it stand up for a moment, and the faster one hits them the better. Does nothing between rounds. */
public class GalleryBlockEntity extends GameBlockEntity {
    static final int ROUND = 600, STANDS = 50, STEP = 5, MOST_UP = 3;
    static final int POINTS = 10, QUICK_POINTS = 20;
    /** Ticks within which a hit is a quick one. */
    static final int QUICK = 20;
    /** Where it looks for ducks when a round begins. */
    static final int AROUND = 16, HIGH = 6;
    /** From a duck, in blocks. */
    static final int LINE = 4;

    /** The player of this round, if there is one. A round that gets unloaded is over. */
    @Nullable
    private UUID player;
    private long begun;
    private int points;
    private final List<BlockPos> ducks = new ArrayList<>();
    /** Those that stand, and since when. */
    private final Map<BlockPos, Long> up = new HashMap<>();

    public GalleryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GALLERY.get(), pos, state, BestList.mostPoints());
    }

    int points() {
        return this.points;
    }

    void begin(Player player) {
        if (this.player != null) {
            player.displayClientMessage(Component.translatable("message.rttc.gallery.busy"), true);
            return;
        }
        this.ducks.clear();
        for (BlockPos pos : BlockPos.betweenClosed(this.worldPosition.offset(-AROUND, -HIGH, -AROUND), this.worldPosition.offset(AROUND, HIGH, AROUND))) {
            if (this.level.isLoaded(pos) && this.level.getBlockState(pos).getBlock() instanceof PopUpTargetBlock) {
                this.ducks.add(pos.immutable());
                PopUpTargetBlock.turn(this.level, pos, false);
            }
        }
        if (this.ducks.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.rttc.gallery.no_ducks", AROUND), true);
            return;
        }
        this.player = player.getUUID();
        this.begun = this.level.getGameTime();
        this.points = 0;
        player.displayClientMessage(Component.translatable("message.rttc.gallery.go", ROUND / 20), true);
        this.level.playSound(null, this.worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1, 1.2F);
        this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), 2 * STEP);
    }

    /** A step of a round: some lie down again, and maybe another one stands up. */
    void go(RandomSource random) {
        if (this.player == null) {
            return;
        }
        long now = this.level.getGameTime();
        if (now - this.begun >= ROUND) {
            Player shooter = this.level.getPlayerByUUID(this.player);
            close();
            if (shooter != null) {
                shooter.displayClientMessage(Component.translatable("message.rttc.gallery.over", this.points), false);
                finish(shooter, this.points);
            }
            this.level.playSound(null, this.worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1, 0.8F);
            return;
        }
        this.up.entrySet().removeIf(duck -> {
            boolean lies = now - duck.getValue() >= STANDS;
            if (lies) {
                PopUpTargetBlock.turn(this.level, duck.getKey(), false);
            }
            return lies;
        });
        if (this.up.size() < MOST_UP && random.nextInt(3) != 0) {
            BlockPos duck = this.ducks.get(random.nextInt(this.ducks.size()));
            if (!this.up.containsKey(duck) && this.level.isLoaded(duck)) {
                PopUpTargetBlock.turn(this.level, duck, true);
                this.up.put(duck, now);
            }
        }
        this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), STEP);
    }

    /** Ends the round. */
    void close() {
        this.up.keySet().stream().filter(this.level::isLoaded).toList().forEach(duck -> PopUpTargetBlock.turn(this.level, duck, false));
        this.up.clear();
        this.ducks.clear();
        this.player = null;
    }

    /** Somebody has hit a duck, which may belong to a round: of a gallery that is at most one chunk away. */
    static void hit(Level level, BlockPos duck, Player player) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (level.getChunkSource().getChunkNow((duck.getX() >> 4) + x, (duck.getZ() >> 4) + z) instanceof LevelChunk chunk) {
                    for (var there : List.copyOf(chunk.getBlockEntities().values())) {
                        if (there instanceof GalleryBlockEntity gallery && gallery.up.containsKey(duck)) {
                            gallery.count(duck, player);
                            return;
                        }
                    }
                }
            }
        }
    }

    private void count(BlockPos duck, Player shooter) {
        long stood = this.level.getGameTime() - this.up.remove(duck);
        if (!shooter.getUUID().equals(this.player)) {
            return;
        }
        if (shooter.position().closerThan(duck.getBottomCenter(), LINE)) {
            shooter.displayClientMessage(Component.translatable("message.rttc.gallery.too_close", LINE), true);
            return;
        }
        this.points += stood <= QUICK ? QUICK_POINTS : POINTS;
        shooter.displayClientMessage(Component.translatable("message.rttc.gallery.points", this.points, (ROUND - (this.level.getGameTime() - this.begun)) / 20), true);
    }
}
