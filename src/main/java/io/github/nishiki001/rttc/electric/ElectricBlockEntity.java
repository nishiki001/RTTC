package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** With an {@link EnergyStore} that is saved. */
public abstract class ElectricBlockEntity extends BlockEntity implements Panelled, ElectricBlock.Ticking {
    public final EnergyStore energy;

    protected ElectricBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, EnergyStore energy) {
        super(type, pos, state);
        this.energy = energy;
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
        panel.energy(this.energy);
    }
}
