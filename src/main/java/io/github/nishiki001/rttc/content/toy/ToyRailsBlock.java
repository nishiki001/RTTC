package io.github.nishiki001.rttc.content.toy;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Rails for a toy train, on the floor or on a table. No minecart fits, so they aren't rails for vanilla or for our trains. */
public class ToyRailsBlock extends Block implements EntityBlock {
    public enum Track implements StringRepresentable {
        NORTH_SOUTH(Direction.NORTH, Direction.SOUTH), EAST_WEST(Direction.EAST, Direction.WEST), NORTH_EAST(Direction.NORTH, Direction.EAST),
        SOUTH_EAST(Direction.SOUTH, Direction.EAST), SOUTH_WEST(Direction.SOUTH, Direction.WEST), NORTH_WEST(Direction.NORTH, Direction.WEST),
        /** One line over another. */
        CROSS(Direction.NORTH, Direction.SOUTH);

        final Direction one, other;

        Track(Direction one, Direction other) {
            this.one = one;
            this.other = other;
        }

        static Track of(Direction one, Direction other) {
            for (Track track : values()) {
                if (track != CROSS && track.leads(one) && track.leads(other)) {
                    return track;
                }
            }
            throw new IllegalArgumentException(one + " " + other);
        }

        boolean leads(Direction side) {
            return this == CROSS || side == this.one || side == this.other;
        }

        /** Where a train leaves that comes in from a side. */
        Direction through(Direction from) {
            return this == CROSS ? from.getOpposite() : from == this.one ? this.other : this.one;
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Track> TRACK = EnumProperty.create("track", Track.class);
    /** Whether a train was put down here. It drives around, but belongs to this place. */
    public static final BooleanProperty TRAIN = BooleanProperty.create("train");
    private static final VoxelShape SHAPE = box(0, 0, 0, 16, 1, 16);

    public ToyRailsBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(TRACK, Track.NORTH_SOUTH).setValue(TRAIN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(TRACK, TRAIN);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(TRAIN) ? new ToyTrainBlockEntity(pos, state) : null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos next) {
        return side == Direction.DOWN && !canSurvive(state, level, pos) ? Blocks.AIR.defaultBlockState() : state;
    }

    /** The sides on which another one really leads here. */
    private static List<Direction> joined(BlockGetter level, BlockPos pos, Track track) {
        List<Direction> sides = new ArrayList<>();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (track.leads(side) && track(level, pos.relative(side)) instanceof Track next && next.leads(side.getOpposite())) {
                sides.add(side);
            }
        }
        return sides;
    }

    @Nullable
    private static Track track(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.getBlock() instanceof ToyRailsBlock ? state.getValue(TRACK) : null;
    }

    /** Joins up to two others: first those that lead here, then those with an end that is free. Between four it is a crossing. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockGetter level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        List<Direction> sides = new ArrayList<>();
        int around = 0, ready = 0;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos next = pos.relative(side);
            Track track = track(level, next);
            if (track == null) {
                continue;
            }
            around++;
            if (track.leads(side.getOpposite())) {
                sides.add(ready++, side);
            } else if (joined(level, next, track).size() < 2) {
                sides.add(side);
            }
        }
        Direction looks = context.getHorizontalDirection();
        Track track = around == 4 ? Track.CROSS : sides.size() > 1 ? Track.of(sides.get(0), sides.get(1))
                : sides.size() == 1 ? Track.of(sides.getFirst(), sides.getFirst().getOpposite()) : Track.of(looks, looks.getOpposite());
        return defaultBlockState().setValue(TRACK, track);
    }

    /** Those next to it with a free end turn to it. */
    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (old.is(this) || level.isClientSide) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos next = pos.relative(side);
            Track track = track(level, next);
            if (track == null || !state.getValue(TRACK).leads(side) || track.leads(side.getOpposite())) {
                continue;
            }
            List<Direction> joined = joined(level, next, track);
            if (joined.size() < 2) {
                Direction here = side.getOpposite();
                level.setBlock(next, level.getBlockState(next).setValue(TRACK, Track.of(here, joined.isEmpty() ? side : joined.getFirst())), UPDATE_CLIENTS);
            }
        }
        power(level, pos);
    }

    private static void power(Level level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof ToyTrainBlockEntity train) {
            train.run(!level.hasNeighborSignal(pos));
        }
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        if (!level.isClientSide) {
            power(level, pos);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ToyTrainBlockEntity train = level.getBlockEntity(pos) instanceof ToyTrainBlockEntity there ? there : null;
        boolean puts = stack.is(ModItems.TOY_TRAIN) && train == null, paints = stack.getItem() instanceof DyeItem && train != null;
        if (!puts && !paints || !player.mayBuild()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            if (puts) {
                level.setBlockAndUpdate(pos, state.setValue(TRAIN, true));
                train = (ToyTrainBlockEntity) level.getBlockEntity(pos);
                train.begin(ToyTrainBlockEntity.colour(stack));
                power(level, pos);
                level.playSound(null, pos, SoundEvents.METAL_PLACE, SoundSource.BLOCKS, 0.7F, 1.6F);
            } else {
                train.paint(((DyeItem) stack.getItem()).getDyeColor());
            }
            stack.consume(1, player);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** The train whistles; sneak to take it off. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ToyTrainBlockEntity train)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isSecondaryUseActive() && player.mayBuild()) {
            ItemStack item = train.item();
            level.setBlockAndUpdate(pos, state.setValue(TRAIN, false));
            player.getInventory().placeItemBackInInventory(item);
        } else {
            for (int tone = 0; tone < 2; tone++) {
                level.playSound(null, pos, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.BLOCKS, 0.6F, tone == 0 ? 1.5F : 1.9F);
            }
        }
        return InteractionResult.CONSUME;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!next.is(this) && level.getBlockEntity(pos) instanceof ToyTrainBlockEntity train) {
            popResource(level, pos, train.item());
        }
        if (!next.is(this) || !next.getValue(TRAIN)) {
            level.removeBlockEntity(pos);
        }
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        Track track = state.getValue(TRACK);
        return track == Track.CROSS ? state : state.setValue(TRACK, Track.of(rotation.rotate(track.one), rotation.rotate(track.other)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        Track track = state.getValue(TRACK);
        return track == Track.CROSS ? state : state.setValue(TRACK, Track.of(mirror.mirror(track.one), mirror.mirror(track.other)));
    }
}
