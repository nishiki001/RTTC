package io.github.nishiki001.rttc.content.hologram;

import io.github.nishiki001.rttc.electric.PaidLightBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class HologramTableBlockEntity extends PaidLightBlockEntity {
    public static final int WATTS = 500;

    public HologramTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOLOGRAM_TABLE.get(), pos, state, WATTS);
    }
}
