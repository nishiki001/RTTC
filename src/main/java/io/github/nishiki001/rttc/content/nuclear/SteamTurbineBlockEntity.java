package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamSupply;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Fills the store of its terminal, and uses no steam while that is full. */
public class SteamTurbineBlockEntity extends BlockEntity implements Panelled, HatchedMultiblock, ElectricBlock.Ticking, Described {
    /** As much steam as this many steam engines: two large boilers full. */
    public static final int USERS = 16;

    private final MultiblockWatch watch = new MultiblockWatch(SteamTurbineBlock.PATTERN);
    private final SteamSupply steam = new SteamSupply(this, USERS);
    /** On the client. */
    public final Spin spin = new Spin(24);
    private boolean charging = true;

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
                terminal.energy.add(rotor.watts / 20.0);
                level.blockEntityChanged(terminal.getBlockPos());
                lit = true;
            }
        }
        if (getBlockState().getValue(SteamTurbineBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(SteamTurbineBlock.LIT, lit));
        }
    }

    @Override
    public Component describe() {
        TurbineRotor rotor = getBlockState().getValue(SteamTurbineBlock.ROTOR);
        if (rotor == TurbineRotor.NONE) {
            return Component.translatable("message.rttc.steam_turbine.no_rotor");
        }
        Component problem = this.steam.problem();
        return problem != null ? problem : this.charging ? Component.translatable("message.rttc.dynamo.running", rotor.watts) : Component.translatable("message.rttc.dynamo.idle");
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.equals(SteamTurbineBlock.steamHatch(getBlockState(), this.worldPosition)) ? this.steam.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.steam.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.steam.load(tag, registries);
    }

    @Override
    public void panel(Panel panel) {
        this.steam.panel(panel);
        panel.energy(() -> this.level.getBlockEntity(this.worldPosition.relative(getBlockState().getValue(SteamTurbineBlock.FACING).getOpposite(), SteamTurbineBlock.TERMINAL))
                instanceof PowerTerminalBlockEntity terminal ? terminal.energy : null);
    }
}
