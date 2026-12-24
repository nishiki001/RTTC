package io.github.nishiki001.rttc.content.hologram;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Pays for the light once a second. */
public class HologramTableBlockEntity extends ElectricBlockEntity {
    public static final int WATTS = 500;
    private static final int SECOND = 20;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);

    public HologramTableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HOLOGRAM_TABLE.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), SECOND) == 0) {
            pay();
        }
    }

    void pay() {
        boolean lit = this.energy.energy() >= WATTS;
        if (lit) {
            this.energy.use(WATTS);
        }
        if (getBlockState().getValue(HologramTableBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(HologramTableBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }
}
