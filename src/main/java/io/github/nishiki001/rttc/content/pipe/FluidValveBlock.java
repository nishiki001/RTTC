package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.fluid.TankBlock;
import io.github.nishiki001.rttc.network.BlockNetworks;
import java.util.Map;
import javax.annotation.Nullable;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;

/**
 * Between two lines of fluid pipes: lets things through one way, while it is open. It is an end of the first line and no part of any, so nothing has to be found again
 * when it opens or shuts.
 */
public class FluidValveBlock extends DirectionalBlock {
    /** By hand. A signal turns it round. */
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN, POWERED = BlockStateProperties.POWERED;
    /** Whether it only gets what nobody else on its line wants. */
    public static final BooleanProperty OVERFLOW = BooleanProperty.create("overflow");
    private static final Map<Direction.Axis, VoxelShape> SHAPES = Map.of(Direction.Axis.X, Block.box(0, 3, 3, 16, 13, 13), Direction.Axis.Y, Block.box(3, 0, 3, 13, 16, 13),
            Direction.Axis.Z, Block.box(3, 3, 0, 13, 13, 16));

    public FluidValveBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(OPEN, true).setValue(POWERED, false).setValue(OVERFLOW, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return simpleCodec(FluidValveBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, OPEN, POWERED, OVERFLOW);
    }

    public static boolean flows(BlockState state) {
        return state.getValue(OPEN) != state.getValue(POWERED);
    }

    static boolean isOverflow(BlockState state) {
        return state.getBlock() instanceof FluidValveBlock && state.getValue(OVERFLOW);
    }

    /** Away from the pipe that was clicked. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getClickedFace()).setValue(POWERED, context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING).getAxis());
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbour, BlockPos from, boolean movedByPiston) {
        boolean powered = level.hasNeighborSignal(pos);
        if (!level.isClientSide && powered != state.getValue(POWERED)) {
            BlockState changed = state.setValue(POWERED, powered);
            level.setBlock(pos, changed, Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.3F, flows(changed) ? 1.4F : 1.1F);
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            BlockState changed = state.cycle(player.isSecondaryUseActive() ? OVERFLOW : OPEN);
            level.setBlock(pos, changed, Block.UPDATE_CLIENTS);
            level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.3F, flows(changed) ? 1.4F : 1.1F);
            player.displayClientMessage(Component.translatable("message.rttc.fluid_valve." + (!flows(changed) ? "shut" : changed.getValue(OVERFLOW) ? "overflow" : "open")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    /** What pipes and machines find at its sides: the way in at its back, and in front something that takes nothing, so that pipes connect to it. */
    @Nullable
    public static IFluidHandler at(Level level, BlockPos pos, BlockState state, @Nullable Direction side) {
        Direction facing = state.getValue(FACING);
        return side == facing.getOpposite() ? new Inlet(level, pos) : side == facing ? EmptyFluidHandler.INSTANCE : null;
    }

    private record Inlet(Level level, BlockPos pos) implements FluidPassage {
        @Override
        public int fill(FluidStack resource, FluidAction action, boolean storage) {
            BlockState state = this.level.getBlockState(this.pos);
            if (!(state.getBlock() instanceof FluidValveBlock) || !flows(state) || !(this.level instanceof ServerLevel server)) {
                return 0;
            }
            Direction facing = state.getValue(FACING);
            BlockPos next = this.pos.relative(facing);
            LevelChunk chunk = BlockNetworks.loadedChunk(server, next);
            if (chunk == null || !storage && chunk.getBlockState(next).getBlock() instanceof TankBlock) {
                return 0;
            }
            IFluidHandler to = server.getCapability(Capabilities.FluidHandler.BLOCK, next, facing.getOpposite());
            return to == null ? 0 : to instanceof FluidPassage passage ? passage.fill(resource, action, storage) : to.fill(resource, action);
        }
    }
}
