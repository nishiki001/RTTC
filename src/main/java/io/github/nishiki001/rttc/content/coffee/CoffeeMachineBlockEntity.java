package io.github.nishiki001.rttc.content.coffee;

import io.github.nishiki001.rttc.machine.ServingMachineBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Coffee out of roasted beans, or tea out of dried leaves. */
public class CoffeeMachineBlockEntity extends ServingMachineBlockEntity {
    public CoffeeMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COFFEE_MACHINE.get(), pos, state, "coffee_machine", stack -> stack.is(ModItems.ROASTED_COFFEE_BEANS) || stack.is(ModItems.DRIED_TEA), stack -> stack.is(ModItems.CUP));
    }

    @Override
    protected ItemStack serving(ItemStack bean) {
        return bean.is(ModItems.DRIED_TEA) ? ModItems.TEA.toStack() : ModItems.COFFEE.toStack();
    }

    @Override
    protected SoundEvent sound() {
        return SoundEvents.BREWING_STAND_BREW;
    }
}
