package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeEnd;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class ZipPostBlockEntity extends RopeEnd {
    static final int MOST = 4, LONGEST = 64;

    public ZipPostBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ZIP_POST.get(), pos, state, MOST, LONGEST);
    }

    @Override
    protected boolean takes(ItemStack rope) {
        return rope.is(ModItems.ZIP_ROPE);
    }
}
