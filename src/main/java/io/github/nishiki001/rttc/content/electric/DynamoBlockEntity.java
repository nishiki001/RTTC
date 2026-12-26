package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DynamoBlockEntity extends GeneratorBlockEntity implements Panelled {
    private final EnergyStore energy;
    private final StorePort port;
    private final Outlets outlets = new Outlets(this);

    public DynamoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DYNAMO.get(), pos, state, magnet(state).power, magnet(state).watts);
        this.energy = store(magnet(state).watts);
        this.port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true);
    }

    private static DynamoMagnet magnet(BlockState state) {
        return ((DynamoBlock) state.getBlock()).magnet;
    }

    @Nullable
    public ElectricPort port(@Nullable Direction side) {
        return side != null && side.getAxis() == getBlockState().getValue(DirectionalMachineBlock.FACING).getAxis() ? null : this.port;
    }

    @Override
    EnergyStore store() {
        return this.energy;
    }

    @Override
    BlockPos storePos() {
        return this.worldPosition;
    }

    @Override
    void serverTick() {
        super.serverTick();
        this.outlets.run();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.energy.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.load(tag);
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).energy(this.energy);
    }
}
