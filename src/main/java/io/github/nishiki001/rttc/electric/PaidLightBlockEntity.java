package io.github.nishiki001.rttc.electric;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** For something that only shines while it has power, on 100 V. It pays once a second and is LIT for as long. Clients do the rest. */
public abstract class PaidLightBlockEntity extends ElectricBlockEntity {
    private static final int SECOND = 20;

    private final int watts;
    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);

    protected PaidLightBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int watts) {
        super(type, pos, state, new EnergyStore(watts * 2, watts / 10.0));
        this.watts = watts;
    }

    @Override
    public final void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), SECOND) == 0) {
            pay();
        }
    }

    public final void pay() {
        boolean lit = this.energy.energy() >= this.watts;
        if (lit) {
            this.energy.use(this.watts);
        }
        if (getBlockState().getValue(BlockStateProperties.LIT) != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(BlockStateProperties.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }
}
