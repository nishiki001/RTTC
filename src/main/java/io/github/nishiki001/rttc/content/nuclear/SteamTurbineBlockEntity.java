package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.SeveralTanks;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.steam.SteamSupply;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Fills the store of its terminal, and uses no steam while that is full. */
public class SteamTurbineBlockEntity extends BlockEntity implements Panelled, HatchedMultiblock, ElectricBlock.Ticking, Described {
    /** As much steam as this many steam engines: two large boilers full. */
    public static final int USERS = 16;
    /** Cooling water in mB a tick, and how many times as much power it makes with that. */
    public static final int COOLING = 5;
    public static final double COOLED = 1.25;
    /** What its steam becomes, in mB of water a tick. The warm cooling water comes on top of that. */
    public static final int CONDENSED = 2;

    private final MultiblockWatch watch = new MultiblockWatch(SteamTurbineBlock.PATTERN);
    private final SteamSupply steam = new SteamSupply(this, USERS);
    /** On the client. */
    public final Spin spin = new Spin(24);
    private final SavedTank cooling = new SavedTank(this, FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.COOLING_WATER));
    /** For a Cooling Tower or a boiler. What has no room is gone, so nobody needs to take it. */
    private final SavedTank water = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(Fluids.WATER));
    /** Cooling water in and water out, at every hatch in a corner. */
    private final IFluidHandler loop = SeveralTanks.of(TankAccess.fillOnly(this.cooling), TankAccess.drainOnly(this.water));
    private boolean charging = true, cooled;

    public SteamTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_TURBINE.get(), pos, state);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        TurbineRotor rotor = getBlockState().getValue(SteamTurbineBlock.ROTOR);
        Direction facing = getBlockState().getValue(SteamTurbineBlock.FACING);
        this.steam.look(level, this.worldPosition);
        PowerTerminalBlockEntity terminal = rotor == TurbineRotor.NONE || !this.steam.isRunning() ? null
                : PowerTerminalBlockEntity.of(level, this.watch, this.worldPosition, facing, this.worldPosition.relative(facing.getOpposite(), SteamTurbineBlock.TERMINAL));
        boolean lit = false;
        if (terminal != null) {
            this.charging = terminal.energy.needsMore(this.charging);
            if (this.charging && this.steam.use(USERS)) {
                this.cooled = this.cooling.getFluidAmount() >= COOLING;
                if (this.cooled) {
                    this.cooling.drain(COOLING, IFluidHandler.FluidAction.EXECUTE);
                }
                this.water.fill(new FluidStack(Fluids.WATER, CONDENSED + (this.cooled ? COOLING : 0)), IFluidHandler.FluidAction.EXECUTE);
                terminal.energy.add(watts(rotor) / 20.0);
                level.blockEntityChanged(terminal.getBlockPos());
                lit = true;
            }
        }
        if (getBlockState().getValue(SteamTurbineBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(SteamTurbineBlock.LIT, lit));
        }
    }

    private double watts(TurbineRotor rotor) {
        return rotor.watts * (this.cooled ? COOLED : 1);
    }

    @Override
    public Component describe() {
        TurbineRotor rotor = getBlockState().getValue(SteamTurbineBlock.ROTOR);
        if (rotor == TurbineRotor.NONE) {
            return Component.translatable("message.rttc.steam_turbine.no_rotor");
        }
        Component problem = this.steam.problem();
        return problem != null ? problem : this.charging ? Component.translatable(this.cooled ? "message.rttc.steam_turbine.cooled" : "message.rttc.dynamo.running", (int) watts(rotor)) : Component.translatable("message.rttc.dynamo.idle");
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        if (hatch.equals(SteamTurbineBlock.steamHatch(getBlockState(), this.worldPosition))) {
            return this.steam.inlet;
        }
        Direction facing = getBlockState().getValue(SteamTurbineBlock.FACING);
        BlockPos front = hatch.getY() != this.worldPosition.getY() ? null : hatch.relative(facing, Math.abs(hatch.get(facing.getAxis()) - this.worldPosition.get(facing.getAxis())));
        boolean corner = front != null && front.distManhattan(this.worldPosition) == 1 && (front.equals(hatch) || front.equals(hatch.relative(facing, SteamTurbineBlock.TERMINAL)));
        return corner ? this.loop : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.steam.save(tag, registries);
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("cooling", this.cooling.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.steam.load(tag, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.cooling.readFromNBT(registries, tag.getCompound("cooling"));
    }

    @Override
    public void panel(Panel panel) {
        this.steam.panel(panel);
        panel.tank(this.cooling).tank(this.water);
        panel.energy(() -> this.level.getBlockEntity(this.worldPosition.relative(getBlockState().getValue(SteamTurbineBlock.FACING).getOpposite(), SteamTurbineBlock.TERMINAL))
                instanceof PowerTerminalBlockEntity terminal ? terminal.energy : null);
    }
}
