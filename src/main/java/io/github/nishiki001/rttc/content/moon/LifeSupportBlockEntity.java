package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Air for everybody around it, on the moon and under water. */
public class LifeSupportBlockEntity extends AreaMachineBlockEntity {
    public static final int WATTS = 300;

    public LifeSupportBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIFE_SUPPORT.get(), pos, state, WATTS);
    }

    @Override
    protected void work(ServerLevel level) {
        AirSupplies.of(level).supply(this.worldPosition, level.getGameTime());
    }

    @Override
    protected String running() {
        return "message.rttc.life_support.running";
    }
}
