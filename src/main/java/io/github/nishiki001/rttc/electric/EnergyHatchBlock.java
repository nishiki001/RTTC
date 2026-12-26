package io.github.nishiki001.rttc.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.HatchWall;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/** Where cables of both kinds connect to a {@link BatteryBankBlock battery bank}. */
public class EnergyHatchBlock extends ElectricBlock {
    public EnergyHatchBlock(Properties properties) {
        super(properties);
        registerDefaultState(this.stateDefinition.any().setValue(HatchWall.WALL, HatchWall.MACHINE_CASING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HatchWall.WALL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return HatchWall.fit(defaultBlockState(), context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return HatchWall.fit(state, level, pos);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(EnergyHatchBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new EnergyHatchBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
