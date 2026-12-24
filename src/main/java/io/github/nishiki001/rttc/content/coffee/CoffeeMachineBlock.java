package io.github.nishiki001.rttc.content.coffee;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.ServingMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Fills cups, out of roasted beans or dried tea and steam. */
public class CoffeeMachineBlock extends ServingMachineBlock {
    public CoffeeMachineBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(CoffeeMachineBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoffeeMachineBlockEntity(pos, state);
    }
}
