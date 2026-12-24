package io.github.nishiki001.rttc.content.games;

import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Three darts are a round. The best rounds stay on its list. */
public class DartBoardBlockEntity extends GameBlockEntity {
    static final int DARTS = 3;
    /** From the board, in blocks. */
    static final double LINE = 2.5;
    /** The rings, from the inside: how far out, in pixels, and what they are worth. The texture has the same. */
    private static final double[] RINGS = {1.2, 2.5, 4, 5.5, 7};
    private static final int[] POINTS = {50, 25, 15, 10, 5};

    private record Round(int darts, int points) {}

    /** Those that aren't finished; nobody minds if they are forgotten. */
    private final Map<UUID, Round> rounds = new HashMap<>();

    public DartBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DART_BOARD.get(), pos, state, BestList.mostPoints());
    }

    /** At this place, from the middle of the block. */
    static int points(Direction facing, Vec3 place) {
        Vec3 flat = place.subtract(Vec3.atLowerCornerOf(facing.getNormal()).scale(place.dot(Vec3.atLowerCornerOf(facing.getNormal()))));
        double far = flat.length() * 16;
        for (int i = 0; i < RINGS.length; i++) {
            if (far <= RINGS[i]) {
                return POINTS[i];
            }
        }
        return 0;
    }

    void hit(Player player, Vec3 from, BlockHitResult hit) {
        Vec3 middle = Vec3.atCenterOf(this.worldPosition);
        Direction facing = getBlockState().getValue(DartBoardBlock.FACING);
        if (from.distanceTo(hit.getLocation()) < LINE) {
            player.displayClientMessage(Component.translatable("message.rttc.dart_board.too_close"), true);
            return;
        }
        int points = hit.getDirection() == facing ? points(facing, hit.getLocation().subtract(middle)) : 0;
        Round before = this.rounds.getOrDefault(player.getUUID(), new Round(0, 0)), round = new Round(before.darts + 1, before.points + points);
        if (points == POINTS[0]) {
            this.level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.BLOCKS, 1, 2);
        }
        if (round.darts < DARTS) {
            this.rounds.put(player.getUUID(), round);
            player.displayClientMessage(Component.translatable("message.rttc.dart_board.points", points, round.points, DARTS - round.darts), true);
        } else {
            this.rounds.remove(player.getUUID());
            player.displayClientMessage(Component.translatable("message.rttc.dart_board.round", points, round.points), true);
            finish(player, round.points);
        }
    }

    /** All that stick in it. Returns whether there were any. */
    boolean giveDarts(Player player) {
        List<Dart> darts = this.level.getEntitiesOfClass(Dart.class, new AABB(this.worldPosition).inflate(0.2));
        darts.forEach(dart -> dart.giveTo(player));
        return !darts.isEmpty();
    }
}
