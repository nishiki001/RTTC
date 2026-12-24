package io.github.nishiki001.rttc.content.qsd;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** For both ports of a quantum storage device. */
public class PortBlock extends BaseEntityBlock {
    private final BiFunction<BlockPos, BlockState, PortBlockEntity> entity;

    public PortBlock(BiFunction<BlockPos, BlockState, PortBlockEntity> entity, Properties properties) {
        super(properties);
        this.entity = entity;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(p -> new PortBlock(this.entity, p));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.entity.apply(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    /** The pictures of an export port aren't real. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CraftingPortBlockEntity port) {
            for (int slot = 0; slot < PortBlockEntity.SLOTS; slot++) {
                Block.popResource(level, pos, port.items.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
