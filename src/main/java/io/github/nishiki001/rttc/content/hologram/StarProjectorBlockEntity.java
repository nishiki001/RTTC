package io.github.nishiki001.rttc.content.hologram;

import io.github.nishiki001.rttc.electric.PaidLightBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class StarProjectorBlockEntity extends PaidLightBlockEntity {
    public static final int WATTS = 100;

    public StarProjectorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAR_PROJECTOR.get(), pos, state, WATTS);
    }
}
