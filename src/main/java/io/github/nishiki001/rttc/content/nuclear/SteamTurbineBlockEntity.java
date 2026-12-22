package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamSupply;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Fills the store of its terminal, and uses no steam while that is full. */
public class SteamTurbineBlockEntity extends BlockEntity implements HatchedMultiblock, ElectricBlock.Ticking {
    /** As much steam as this many steam engines: two large boilers full. */
    public static final int USERS = 16;
    public static final int WATTS = PowerTerminalBlockEntity.WATTS;

    private final MultiblockWatch watch = new MultiblockWatch(SteamTurbineBlock.PATTERN);
    private final SteamSupply steam = new SteamSupply(this, USERS);
    /** On the client. */
    public final Spin spin = new Spin(24);
    private boolean charging = true;

    public SteamTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_TURBINE.get(), pos, state);
    }

    /** Null if the shape isn't whole. */
    @Nullable
    private PowerTerminalBlockEntity terminal(ServerLevel level) {
        BlockPos pos = this.worldPosition.relative(getBlockState().getValue(SteamTurbineBlock.FACING).getOpposite(), SteamTurbineBlock.TERMINAL);
        return this.watch.whileRunning(level, this.worldPosition, getBlockState().getValue(SteamTurbineBlock.FACING)) == MultiblockPattern.Status.FORMED
                && level.isLoaded(pos) && level.getBlockEntity(pos) instanceof PowerTerminalBlockEntity terminal ? terminal : null;
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.steam.look(level, this.worldPosition);
        PowerTerminalBlockEntity terminal = this.steam.isRunning() ? terminal(level) : null;
        boolean lit = false;
        if (terminal != null) {
            this.charging = terminal.energy.energy() < terminal.energy.capacity * (this.charging ? 1 : 0.5); // not on and off all the time
            if (this.charging && this.steam.use(USERS)) {
                terminal.energy.add(WATTS / 20.0);
                level.blockEntityChanged(terminal.getBlockPos());
                lit = true;
            }
        }
        if (getBlockState().getValue(SteamTurbineBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(SteamTurbineBlock.LIT, lit));
        }
    }

    Component describe() {
        Component problem = this.steam.problem();
        return problem != null ? problem : this.charging ? Component.translatable("message.rttc.dynamo.running", WATTS) : Component.translatable("message.rttc.dynamo.idle");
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
}
