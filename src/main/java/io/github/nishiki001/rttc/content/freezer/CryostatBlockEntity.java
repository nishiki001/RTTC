package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.ElectricNetwork;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Keeps all superconducting cables cold that it is connected with. Two of them on the same cables share the work. */
public class CryostatBlockEntity extends BlockEntity implements Panelled, ElectricBlock.Ticking, Described {
    /** Enough for the longest cable. */
    private static final int CAPACITY = 4 * FluidType.BUCKET_VOLUME;

    private final SavedTank tank = new SavedTank(this, CAPACITY, f -> f.is(ModFluids.LIQUID_NITROGEN));
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    /** Only there so that cables connect: it neither gives nor takes any power. */
    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, new EnergyStore(0, 0), true);
    private final Outlets outlets = new Outlets(this);

    public CryostatBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRYOSTAT.get(), pos, state);
    }

    @Override
    public void serverTick() {
        List<ElectricNetwork> cables = this.outlets.networks();
        for (int i = 0; i < cables.size(); i++) {
            int needed = cables.get(i).coolant();
            if (needed > 0 && this.tank.getFluidAmount() >= needed) {
                this.tank.drain(needed, IFluidHandler.FluidAction.EXECUTE);
                cables.get(i).cool();
            }
        }
    }

    @Override
    public Component describe() {
        int cooled = 0;
        boolean warm = false;
        for (ElectricNetwork cable : this.outlets.networks()) {
            cooled += cable.isSuperconducting() ? cable.size() : 0;
            warm |= cable.coolant() > 0;
        }
        return Component.translatable("message.rttc.cryostat." + (cooled == 0 ? "no_cable" : warm ? "empty" : "running"), cooled);
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
    }
}
