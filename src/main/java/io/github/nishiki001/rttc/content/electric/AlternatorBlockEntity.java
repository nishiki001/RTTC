package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Fills the store of its terminal. How much it makes depends on its coils. */
public class AlternatorBlockEntity extends GeneratorBlockEntity implements Panelled {
    /** In Nm. */
    public static final int POWER = 16_000;
    /** With copper coils, in W for each rad/s. */
    public static final int WATTS = AlternatorBlock.COILS * WindingBlock.COPPER;

    private final MultiblockWatch watch = new MultiblockWatch(AlternatorBlock.PATTERN, this::countCoils);
    private int coils = WATTS;

    public AlternatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ALTERNATOR.get(), pos, state, POWER, WATTS);
    }

    private void countCoils() {
        this.coils = 0;
        AlternatorBlock.PATTERN.forEach(this.worldPosition, getBlockState().getValue(FacingMachineBlock.FACING),
                (pos, part) -> this.coils += this.level.getBlockState(pos).getBlock() instanceof WindingBlock coil ? coil.watts : 0);
    }

    @Override
    int watts() {
        return this.coils;
    }

    /** Wind and water don't always bring all of it, so it makes do with what there is. */
    @Override
    public int demand() {
        return 0;
    }

    @Override
    public int takes() {
        return wants();
    }

    @Override
    double share(KineticNetwork network) {
        return network.share();
    }

    @Nullable
    @Override
    EnergyStore store() {
        PowerTerminalBlockEntity terminal = PowerTerminalBlockEntity.of(this.level, this.watch, this.worldPosition, getBlockState().getValue(FacingMachineBlock.FACING), storePos());
        return terminal == null ? null : terminal.energy;
    }

    @Override
    BlockPos storePos() {
        return this.worldPosition.relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite(), AlternatorBlock.TERMINAL);
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).energy(this::store);
    }
}
