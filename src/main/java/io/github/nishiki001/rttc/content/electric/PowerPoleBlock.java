package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** An insulator: a piece of cable from which wires go through the air to others. It only connects to line transformers and other insulators. See {@link io.github.nishiki001.rttc.rope.RopeItem}. */
public class PowerPoleBlock extends CableBlock implements EntityBlock {
    private static final VoxelShape INSULATOR = box(4, 5, 4, 12, 16, 12);
    private final Map<BlockState, VoxelShape> shapes;

    public PowerPoleBlock(Properties properties) {
        super(true, ElectricPort.LINE, properties);
        this.shapes = getShapeForEachState(state -> Shapes.or(super.getShape(state, null, null, null), INSULATOR));
    }

    @Override
    public boolean takesCovers() {
        return false;
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(PowerPoleBlock::new);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.shapes.get(state);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PowerPoleBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole) {
            pole.check(server);
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof PowerPoleBlockEntity pole) {
            pole.untieAll(server);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
