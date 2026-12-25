package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeEnd;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class PowerPoleBlockEntity extends RopeEnd {
    static final int MOST = 6, LONGEST = 48, LONGEST_ALUMINIUM = 128;

    public PowerPoleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_POLE.get(), pos, state, MOST, LONGEST);
    }

    @Override
    protected boolean takes(ItemStack rope) {
        return rope.is(ModItems.POWER_LINE) || rope.is(ModItems.ALUMINIUM_LINE);
    }

    @Override
    protected int longest(ItemStack rope) {
        return rope.is(ModItems.ALUMINIUM_LINE) ? LONGEST_ALUMINIUM : super.longest(rope);
    }

    @Override
    protected void ropesChanged() {
        if (this.level instanceof ServerLevel server) {
            server.getData(ModAttachments.ELECTRIC_NETWORKS).changed(this.worldPosition);
        }
    }
}
