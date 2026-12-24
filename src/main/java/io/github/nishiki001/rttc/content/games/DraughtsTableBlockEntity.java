package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.content.party.ConfettiItem;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A game of {@link Draughts}. Whoever clicks a piece plays its colour, until they go away. The table itself plays for a colour that has nobody, as long as
 * somebody is there for the other one. It never ticks, but asks for a tick when it has to think.
 */
public class DraughtsTableBlockEntity extends BlockEntity {
    /** A player further away than this has left the game. */
    static final int NEAR = 10;
    static final int THINKS = 30, DEPTH = 4;

    private Draughts game = new Draughts();
    private int selected = -1;
    /** The last one, so that one sees it move. */
    private int lastMove = -1;
    private int moves;
    /** When this client heard of the last move. */
    private long movedAt;
    @Nullable
    private UUID red, white;

    public DraughtsTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRAUGHTS_TABLE.get(), pos, state);
    }

    public Draughts game() {
        return this.game;
    }

    void setGame(Draughts game) {
        this.game = game;
        this.selected = -1;
        this.lastMove = -1;
        changed();
    }

    /** The field of the piece that somebody has picked up, or -1. */
    public int selected() {
        return this.selected;
    }

    /** Where the piece on this field has just come from, or the field itself. */
    public int cameFrom(int field) {
        return this.lastMove >= 0 && Draughts.to(this.lastMove) == field ? Draughts.from(this.lastMove) : field;
    }

    public long movedAt() {
        return this.movedAt;
    }

    private void changed() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Nullable
    private Player player(int side) {
        UUID id = side == Draughts.RED ? this.red : this.white;
        Player player = id == null ? null : this.level.getPlayerByUUID(id);
        return player != null && player.distanceToSqr(Vec3.atCenterOf(this.worldPosition)) <= NEAR * NEAR ? player : null;
    }

    /** The colour of this player, or 0. */
    private int side(Player player) {
        return player.getUUID().equals(this.red) ? Draughts.RED : player.getUUID().equals(this.white) ? Draughts.WHITE : 0;
    }

    private static Component name(int side) {
        return Component.translatable(side == Draughts.RED ? "message.rttc.draughts.red" : "message.rttc.draughts.white");
    }

    private static void tell(@Nullable Player player, String key, Object... with) {
        if (player != null) {
            player.displayClientMessage(Component.translatable("message.rttc.draughts." + key, with), true);
        }
    }

    /** Only those who play may do that, or anybody when they are gone. */
    void restart(Player player) {
        if (side(player) == 0 && (player(Draughts.RED) != null || player(Draughts.WHITE) != null)) {
            tell(player, "busy");
            return;
        }
        this.red = null;
        this.white = null;
        setGame(new Draughts());
        tell(player, "new");
    }

    void click(Player player, int field) {
        if (this.game.isOver()) {
            restart(player);
            return;
        }
        int piece = this.game.at(field), side = side(player);
        if (piece != 0 && side == 0) {
            side = Mth.sign(piece);
            Player there = player(side);
            if (there != null) {
                tell(player, "taken", there.getDisplayName(), name(side));
                return;
            }
            if (side == Draughts.RED) {
                this.red = player.getUUID();
            } else {
                this.white = player.getUUID();
            }
            setChanged();
            tell(player, "you", name(side));
        }
        if (side == 0) {
            tell(player, "choose");
        } else if (side != this.game.turn()) {
            Player other = player(-side);
            tell(player, "wait", other == null ? getBlockState().getBlock().getName() : other.getDisplayName());
            next();
        } else if (Mth.sign(piece) == side) {
            if (this.game.targets(field).isEmpty()) {
                tell(player, this.game.moves().intStream().anyMatch(move -> Math.abs(Draughts.row(Draughts.from(move)) - Draughts.row(Draughts.to(move))) == 2) ? "must_jump" : "stuck");
            } else {
                this.selected = field;
                changed();
            }
        } else if (this.selected >= 0 && this.game.targets(this.selected).contains(field)) {
            play(Draughts.move(this.selected, field));
        }
    }

    private void play(int move) {
        int side = this.game.turn();
        this.game.play(move);
        this.lastMove = move;
        this.moves++;
        this.selected = this.game.jumping; // goes on with the same one
        changed();
        this.level.playSound(null, this.worldPosition, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.6F, side == Draughts.RED ? 1.5F : 1.7F);
        if (this.game.isOver()) {
            finish();
        } else {
            if (this.game.turn() != side) {
                tell(player(-side), "your_turn");
            }
            next();
        }
    }

    /** Asks for a tick if it has to move for somebody who isn't there. */
    private void next() {
        if (player(this.game.turn()) == null && player(-this.game.turn()) != null) {
            this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), THINKS);
        }
    }

    void think(RandomSource random) {
        if (!this.game.isOver() && player(this.game.turn()) == null && player(-this.game.turn()) != null) {
            play(this.game.think(DEPTH, random));
        }
    }

    private void finish() {
        int winner = -this.game.turn();
        for (int side = -1; side <= 1; side += 2) {
            if (this.game.isDrawn()) {
                tell(player(side), "draw");
            } else {
                tell(player(side), "wins", name(winner));
            }
        }
        if (!this.game.isDrawn() && player(winner) != null) {
            ConfettiItem.burst((ServerLevel) this.level, Vec3.atCenterOf(this.worldPosition).add(0, 0.6, 0), new Vec3(0, 0.7, 0), SoundSource.BLOCKS);
        }
    }

    private void saveGame(CompoundTag tag) {
        tag.putByteArray("fields", this.game.fields.clone());
        tag.putInt("turn", this.game.turn);
        tag.putInt("jumping", this.game.jumping);
        tag.putInt("quiet", this.game.quiet);
        tag.putInt("selected", this.selected);
        tag.putInt("last", this.lastMove);
        tag.putInt("moves", this.moves);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveGame(tag);
        if (this.red != null) {
            tag.putUUID("red", this.red);
        }
        if (this.white != null) {
            tag.putUUID("white", this.white);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        byte[] fields = tag.getByteArray("fields");
        if (fields.length == Draughts.FIELDS) { // else it was put down with a tag of its own
            this.game = new Draughts(fields.clone(), tag.getInt("turn") < 0 ? Draughts.WHITE : Draughts.RED, tag.getInt("jumping"), tag.getInt("quiet"));
            this.selected = tag.getInt("selected");
            this.lastMove = tag.getInt("last");
            if (this.moves != tag.getInt("moves") && this.level != null) {
                this.movedAt = this.level.getGameTime();
            }
            this.moves = tag.getInt("moves");
        }
        this.red = tag.hasUUID("red") ? tag.getUUID("red") : null;
        this.white = tag.hasUUID("white") ? tag.getUUID("white") : null;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveGame(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
