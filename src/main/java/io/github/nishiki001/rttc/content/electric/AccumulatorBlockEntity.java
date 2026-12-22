package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class AccumulatorBlockEntity extends BlockEntity {
    /** In J: an hour of a lamp, or 14 minutes of a macerator. */
    public static final int CAPACITY = 500_000;
    /** How much goes in or out, in W. */
    public static final int WATTS = 2000;
    private static final int SHOW_INTERVAL = 10;

    final EnergyStore energy = new EnergyStore(CAPACITY, WATTS / 20.0);
    public final StorePort port = new StorePort(this, ElectricPort.Role.STORAGE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);

    public AccumulatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ACCUMULATOR.get(), pos, state);
    }

    void serverTick() {
        this.outlets.run();
        if (this.level.getGameTime() % SHOW_INTERVAL == 0) {
            int charge = Mth.ceil(this.energy.energy() * AccumulatorBlock.FULL / CAPACITY);
            if (charge != getBlockState().getValue(AccumulatorBlock.CHARGE)) {
                this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(AccumulatorBlock.CHARGE, charge));
            }
        }
    }

    Component describe() {
        return describe((int) this.energy.energy());
    }

    static Component describe(int joules) {
        return Component.translatable("message.rttc.accumulator", joules / 1000, CAPACITY / 1000);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.energy.set(input.getOrDefault(ModDataComponents.ENERGY, 0));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (this.energy.energy() >= 1) {
            components.set(ModDataComponents.ENERGY, (int) this.energy.energy());
        }
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("energy");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("energy", this.energy.energy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.set(tag.getDouble("energy"));
    }
}
