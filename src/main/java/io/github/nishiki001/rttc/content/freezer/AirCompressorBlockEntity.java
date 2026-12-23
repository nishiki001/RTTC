package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Once a second it presses some air together and sends it into every tank and pipe next to it. */
public class AirCompressorBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 800;
    /** In mB a second, as much as a freezer cools down. */
    public static final int AIR = FreezerBlockEntity.NITROGEN;
    private static final int INTERVAL = 20;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    private final SavedTank tank = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.COMPRESSED_AIR));
    public final IFluidHandler outlet = TankAccess.drainOnly(this.tank);
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);

    public AirCompressorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AIR_COMPRESSOR.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            second(level);
        }
    }

    void second(ServerLevel level) {
        if (problem() == null) {
            this.energy.use(WATTS);
            this.tank.fill(new FluidStack(ModFluids.COMPRESSED_AIR, AIR), IFluidHandler.FluidAction.EXECUTE);
        }
        for (Direction side : Direction.values()) {
            push(level, this.tanks, side, this.tank);
        }
    }

    /** As much as goes in there. */
    static void push(ServerLevel level, Neighbours<IFluidHandler> tanks, Direction side, SavedTank tank) {
        IFluidHandler next = tank.isEmpty() ? null : tanks.at(level, side);
        if (next != null) {
            tank.drain(next.fill(tank.getFluid().copy(), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private String problem() {
        return this.tank.getSpace() < AIR ? "full" : this.energy.energy() < WATTS ? "no_power" : null;
    }

    @Override
    public Component describe() {
        String problem = problem();
        return Component.translatable("message.rttc.air_compressor." + (problem == null ? "running" : problem), AIR, WATTS);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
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
