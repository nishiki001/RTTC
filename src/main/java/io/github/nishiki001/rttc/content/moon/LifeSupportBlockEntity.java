package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Air for everybody around it, on the moon and under water. */
public class LifeSupportBlockEntity extends AuraBlockEntity {
    public static final int WATTS = 300;
    /** Enough for a tent; a base needs an oxygen vent. */
    public static final int REACH = 4;

    public LifeSupportBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIFE_SUPPORT.get(), pos, state, WATTS, REACH);
    }

    @Override
    protected void work(ServerLevel level) {
        AirSupplies.of(level).supply(this.worldPosition, REACH, level.getGameTime());
    }

    @Override
    protected String running() {
        return "message.rttc.life_support.running";
    }
}
