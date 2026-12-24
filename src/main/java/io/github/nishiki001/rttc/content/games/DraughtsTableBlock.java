package io.github.nishiki001.rttc.content.games;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A table whose top is the board. Red sits at its front. Every click on a field counts. */
public class DraughtsTableBlock extends TurnableBlock implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(box(0, 13, 0, 16, 16, 16), box(6, 0, 6, 10, 13, 10));

    public DraughtsTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(DraughtsTableBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DraughtsTableBlockEntity(pos, state);
    }

    /** The field at this place on the block, both from 0 to 1. */
    static int field(Direction front, double x, double z) {
        double right = switch (front) {
            case SOUTH -> x;
            case NORTH -> 1 - x;
            case EAST -> 1 - z;
            default -> z;
        }, down = switch (front) {
            case SOUTH -> z;
            case NORTH -> 1 - z;
            case EAST -> x;
            default -> 1 - x;
        };
        int size = Draughts.SIZE;
        return Mth.clamp(Mth.floor(down * size), 0, size - 1) * size + Mth.clamp(Mth.floor(right * size), 0, size - 1);
    }

    /** The middle of a field, the other way round. */
    public static Vec3 place(Direction front, int field) {
        double right = (Draughts.column(field) + 0.5) / Draughts.SIZE, down = (Draughts.row(field) + 0.5) / Draughts.SIZE;
        return switch (front) {
            case SOUTH -> new Vec3(right, 1, down);
            case NORTH -> new Vec3(1 - right, 1, 1 - down);
            case EAST -> new Vec3(down, 1, 1 - right);
            default -> new Vec3(1 - down, 1, right);
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (hit.getDirection() != Direction.UP) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof DraughtsTableBlockEntity table) {
            if (player.isSecondaryUseActive()) {
                table.restart(player);
            } else {
                table.click(player, field(state.getValue(FACING), hit.getLocation().x - pos.getX(), hit.getLocation().z - pos.getZ()));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof DraughtsTableBlockEntity table) {
            table.think(random);
        }
    }
}
