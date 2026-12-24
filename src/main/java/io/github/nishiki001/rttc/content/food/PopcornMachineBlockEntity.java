package io.github.nishiki001.rttc.content.food;

import io.github.nishiki001.rttc.machine.ServingMachineBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PopcornMachineBlockEntity extends ServingMachineBlockEntity {
    public PopcornMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POPCORN_MACHINE.get(), pos, state, "popcorn_machine", stack -> stack.is(ModItems.MAIZE), stack -> stack.is(Items.PAPER));
    }

    @Override
    protected ItemStack serving(ItemStack bean) {
        return ModItems.POPCORN.toStack();
    }

    @Override
    protected SoundEvent sound() {
        return SoundEvents.CHICKEN_EGG;
    }

    @Override
    protected boolean looksWrong() {
        return getBlockState().getValue(PopcornMachineBlock.POPS) != isReady();
    }

    @Override
    protected void look(ServerLevel level) {
        if (looksWrong()) {
            level.setBlock(this.worldPosition, getBlockState().setValue(PopcornMachineBlock.POPS, isReady()), Block.UPDATE_CLIENTS);
        }
    }
}
