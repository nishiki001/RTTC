package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.content.farming.SprinklerBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/** What stands on top of the tower and helps. */
public record Roof(int booms, @Nullable BlockPos sprinkler, boolean hygrometer, boolean aciditySensor, boolean secondMotor) {
    static final int RADIUS = 7, BOOM = 3, MAX_BOOMS = 2;
    public static final int WIDEST = RADIUS + BOOM * MAX_BOOMS;
    private static final Roof EMPTY = new Roof(0, null, false, false, false);

    public int radius() {
        return RADIUS + BOOM * this.booms;
    }

    /** Also on the client, where the field is drawn. */
    public static Roof read(Level level, BlockPos controller, Direction facing) {
        BlockPos middle = controller.relative(facing.getOpposite(), 2).above(CultivatorBlock.HEIGHT);
        Roof roof = EMPTY;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) {
            LevelChunk chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) {
                continue;
            }
            BlockState state = chunk.getBlockState(pos);
            roof = new Roof(Math.min(MAX_BOOMS, roof.booms + (state.is(ModBlocks.CULTIVATOR_BOOM) ? 1 : 0)), state.is(ModBlocks.SPRINKLER) ? pos.immutable() : roof.sprinkler,
                    roof.hygrometer | state.is(ModBlocks.HYGROMETER), roof.aciditySensor | state.is(ModBlocks.ACIDITY_SENSOR), roof.secondMotor | state.is(ModBlocks.SECOND_MOTOR));
        }
        return roof;
    }

    /** The one on the roof needs no pipe. */
    @Nullable
    static SprinklerBlockEntity sprinklerAt(Level level, @Nullable BlockPos pos) {
        return pos != null && level.isLoaded(pos) && level.getBlockEntity(pos) instanceof SprinklerBlockEntity sprinkler ? sprinkler : null;
    }
}
