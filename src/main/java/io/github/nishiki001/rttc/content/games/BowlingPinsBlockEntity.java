package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Ten pins in four rows. Which of them fall is worked out at once when the ball comes, row by row; nothing here is an entity. */
public class BowlingPinsBlockEntity extends GameBlockEntity {
    public static final int ROWS = 4;
    private static final int ALL = (1 << BowlingGame.PINS) - 1;
    /** In blocks: between two pins, between two rows, and from the front to the first pin. */
    private static final double ACROSS = 4.5 / 16, DEEP = 3.7 / 16, FIRST = 2.5 / 16;
    /** How close the ball's middle must come to a pin, how far a pin falls to the side, and how close it must land to the next one to take it along. */
    private static final double HIT = 3.2 / 16, FALLS = 3.5 / 16, TAKES = 1.8 / 16, PUSH = 0.4 / 16;
    private static final float TAKES_ALONG = 0.8F;
    /** Until the pins are cleared, and how far away a player may be who still has a ball to throw. */
    private static final int SWEEP = 40, HERE = 48;
    private int standing = ALL, lying;
    /** Whose frame it is, if it isn't over after the first ball. */
    @Nullable
    private UUID turn;
    private boolean fresh;
    private final Map<UUID, BowlingGame> games = new HashMap<>();
    /** On the client: when it heard that they fell. */
    private long fell;

    public BowlingPinsBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOWLING_PINS.get(), pos, state, BestList.mostPoints());
    }

    /** To the side of the middle, in blocks. */
    public static double across(int row, int pin) {
        return (pin - row / 2.0) * ACROSS;
    }

    /** From the front of the block. */
    public static double deep(int row) {
        return FIRST + row * DEEP;
    }

    /** The bit of a pin; each row has one more than the one before. */
    public static int bit(int row, int pin) {
        return 1 << (row * (row + 1) / 2 + pin);
    }

    /** Which of the pins fall when the ball crosses the front this far from the middle, and goes this much to the side on each block. */
    static int fallen(int standing, double across, double slope, RandomSource random) {
        int fallen = 0;
        double[] pushed = new double[ROWS]; // to which side the pins of the row before fall
        for (int row = 0; row < ROWS; row++) {
            double ball = across + slope * deep(row), next = across;
            double[] before = pushed;
            pushed = new double[ROWS];
            for (int pin = 0; pin <= row; pin++) {
                if ((standing & bit(row, pin)) == 0) {
                    continue;
                }
                double place = across(row, pin), off = (place - ball) / HIT;
                if (Math.abs(off) < 1) {
                    fallen |= bit(row, pin);
                    pushed[pin] = off;
                    next -= off * PUSH;
                    continue;
                }
                for (int other = 0; other < row; other++) {
                    if ((fallen & bit(row - 1, other)) != 0 && Math.abs(across(row - 1, other) + before[other] * FALLS - place) < TAKES && random.nextFloat() < TAKES_ALONG) {
                        fallen |= bit(row, pin);
                        pushed[pin] = before[other];
                        break;
                    }
                }
            }
            across = next;
        }
        return fallen;
    }

    /** A ball is here, at this place and on this way. Only one from the front counts. */
    void bowl(Player player, Vec3 place, Vec3 way, double thrownFrom) {
        Direction back = getBlockState().getValue(BowlingPinsBlock.FACING).getOpposite();
        Vec3 deep = Vec3.atLowerCornerOf(back.getNormal()), side = Vec3.atLowerCornerOf(back.getClockWise().getNormal()), offset = place.subtract(Vec3.atCenterOf(this.worldPosition));
        double speed = way.dot(deep);
        if (speed < 1.0E-3) {
            return;
        }
        if (this.lying != 0 || this.fresh) {
            sweep();
        }
        if (thrownFrom < BowlingBall.LANE) {
            player.displayClientMessage(Component.translatable("message.rttc.bowling_pins.too_close", (int) BowlingBall.LANE), true);
            return;
        }
        if (this.turn != null && !this.turn.equals(player.getUUID())) {
            Player other = this.level.getPlayerByUUID(this.turn);
            if (other != null && other.blockPosition().closerThan(this.worldPosition, HERE)) {
                player.displayClientMessage(Component.translatable("message.rttc.bowling_pins.turn", other.getDisplayName()), true);
                return;
            }
            this.games.remove(this.turn); // gone in the middle of a frame
            this.turn = null;
            this.standing = ALL;
        }
        double slope = way.dot(side) / speed;
        this.lying = fallen(this.standing, offset.dot(side) - slope * (offset.dot(deep) + 0.5), slope, this.level.random);
        this.standing &= ~this.lying;
        if (this.lying != 0) {
            this.level.playSound(null, this.worldPosition, SoundEvents.BAMBOO_WOOD_BREAK, SoundSource.BLOCKS, 1.5F, 1.2F);
        }
        score(player, Integer.bitCount(this.lying));
        this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), SWEEP);
        changed();
    }

    private void score(Player player, int pins) {
        BowlingGame game = this.games.computeIfAbsent(player.getUUID(), id -> new BowlingGame());
        boolean second = this.standing + this.lying != ALL;
        game.roll(pins);
        this.fresh = this.standing == 0 || !game.isFrameOpen();
        this.turn = game.isFrameOpen() ? player.getUUID() : null;
        String what = this.standing != 0 ? "pins" : second ? "spare" : "strike";
        if (this.standing == 0) {
            this.level.playSound(null, this.worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.7F, second ? 1.2F : 1.6F);
        }
        if (game.isOver()) {
            this.games.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("message.rttc.bowling_pins.over", pins, game.score()), false);
            finish(player, game.score());
        } else {
            player.displayClientMessage(Component.translatable("message.rttc.bowling_pins." + what, pins, game.frame() + 1, game.score()), true);
        }
    }

    void sweep() {
        this.lying = 0;
        if (this.fresh) {
            this.fresh = false;
            this.standing = ALL;
        }
        changed();
    }

    private void changed() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public int standing() {
        return this.standing;
    }

    public int lying() {
        return this.lying;
    }

    /** On the client, in ticks. */
    public float sinceFall(float partialTick) {
        return this.level.getGameTime() - this.fell + partialTick;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        savePins(tag);
        tag.putBoolean("fresh", this.fresh);
        if (this.turn != null) {
            tag.putUUID("turn", this.turn);
        }
        CompoundTag games = new CompoundTag();
        this.games.forEach((player, game) -> games.putIntArray(player.toString(), game.rolls()));
        tag.put("games", games);
    }

    private void savePins(CompoundTag tag) {
        tag.putInt("standing", this.standing);
        tag.putInt("lying", this.lying);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int before = this.lying;
        this.standing = tag.contains("standing") ? tag.getInt("standing") & ALL : ALL;
        this.lying = tag.getInt("lying") & ALL;
        if (this.level != null && this.lying != before) {
            this.fell = this.level.getGameTime();
        }
        this.fresh = tag.getBoolean("fresh");
        this.turn = tag.hasUUID("turn") ? tag.getUUID("turn") : null;
        this.games.clear();
        CompoundTag games = tag.getCompound("games");
        games.getAllKeys().forEach(player -> this.games.put(UUID.fromString(player), new BowlingGame(games.getIntArray(player))));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        savePins(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
