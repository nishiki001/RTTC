package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Has a second of light in store, so that it doesn't flicker. */
public class LampBlockEntity extends BlockEntity implements ElectricBlock.Ticking {
    public static final int WATTS = 40;

    private final EnergyStore energy = new EnergyStore(WATTS, WATTS / 10.0);
    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, false);

    public LampBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAMP.get(), pos, state);
    }

    /** What was lit stays lit when its chunk is loaded: that second isn't saved. */
    @Override
    public void onLoad() {
        super.onLoad();
        if (getBlockState().getValue(LampBlock.LIT)) {
            this.energy.set(this.energy.capacity());
        }
    }

    @Override
    public void serverTick() {
        boolean on = !getBlockState().getValue(LampBlock.POWERED);
        boolean lit = getBlockState().getValue(LampBlock.LIT);
        this.energy.setOpen(on);
        double tick = WATTS / 20.0;
        boolean light = on && this.energy.energy() >= (lit ? tick : this.energy.capacity() / 2);
        if (light) {
            this.energy.use(tick);
        }
        if (light != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(LampBlock.LIT, light), Block.UPDATE_ALL);
        }
    }
}
