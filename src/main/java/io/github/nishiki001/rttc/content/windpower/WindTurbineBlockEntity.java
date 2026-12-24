package io.github.nishiki001.rttc.content.windpower;

import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.WindRotor;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** The same wind as for a windmill, but in a thunderstorm it brakes instead of breaking something. It turns whether somebody needs the power or not. */
public class WindTurbineBlockEntity extends BlockEntity implements Panelled, ElectricBlock.Ticking, Described {
    /** In clear weather, with nothing that takes any of it away. */
    public static final int WATTS = 15_000;
    private static final int SHAPE_INTERVAL = 20, WIND_INTERVAL = 100;

    private final MultiblockSizes sizes = new MultiblockSizes(WindTurbineBlock.SIZES);
    /** On the client. */
    public final Spin spin = new Spin(3);
    private WindRotor.State state = WindRotor.State.RUNNING;
    @Nullable
    private WindRotor.Factors factors; // null until it has looked
    private int watts;
    private boolean whole, storm, looked;
    /** Where its rotor is known to the level, or null. */
    @Nullable
    private BlockPos joined;

    public WindTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WIND_TURBINE.get(), pos, state);
    }

    /** By size, from the lowest. */
    public int size() {
        return this.sizes.current();
    }

    /** And so has blades. */
    public boolean isWhole() {
        return this.whole;
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + HashCommon.mix(this.worldPosition.asLong());
        if (Math.floorMod(time, SHAPE_INTERVAL) == 0) {
            lookAtShape(level);
        }
        if (this.whole && (!this.looked && Math.floorMod(time, SHAPE_INTERVAL) == 0 || Math.floorMod(time, WIND_INTERVAL) == 0)) {
            lookAtWind(level);
        }
        boolean lit = this.whole && this.watts > 0;
        if (lit && terminal() instanceof PowerTerminalBlockEntity terminal && terminal.energy.energy() < terminal.energy.capacity()) {
            terminal.energy.add(this.watts / 20.0);
            level.blockEntityChanged(terminal.getBlockPos());
        }
        if (getBlockState().getValue(WindTurbineBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(WindTurbineBlock.LIT, lit));
        }
    }

    void lookAtShape(ServerLevel level) {
        int before = size();
        MultiblockPattern.Status status = this.sizes.look(level, this.worldPosition, getBlockState().getValue(WindTurbineBlock.FACING));
        if (status == MultiblockPattern.Status.UNLOADED) {
            return; // nobody knows, so it stays what it was
        }
        boolean whole = status == MultiblockPattern.Status.FORMED;
        if (size() != before || this.whole != whole) {
            this.whole = whole;
            this.factors = null;
            this.looked = false;
            this.watts = 0;
            setChanged();
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        BlockPos hub = whole ? WindTurbineBlock.hub(this.worldPosition, size()) : null;
        if (this.joined != null && !this.joined.equals(hub)) {
            leave(level);
        }
        if (this.joined == null && hub != null) {
            rotor().join(level, hub);
            this.joined = hub;
        }
    }

    private WindRotor rotor() {
        return new WindRotor(getBlockState().getValue(WindTurbineBlock.FACING).getAxis(), 6, 5, true);
    }

    void lookAtWind(ServerLevel level) {
        WindRotor.Found found = rotor().look(level, WindTurbineBlock.hub(this.worldPosition, size()));
        if (found != null) {
            this.looked = true;
            this.state = found.state();
            this.factors = found.factors();
            this.storm = level.isThundering();
            this.watts = this.factors == null || this.storm ? 0 : (int) Math.round(WATTS * this.factors.all() / 10) * 10;
            level.blockEntityChanged(this.worldPosition); // only to be saved
        }
    }

    int watts() {
        return this.watts;
    }

    @Nullable
    private PowerTerminalBlockEntity terminal() {
        BlockPos pos = this.worldPosition.relative(getBlockState().getValue(WindTurbineBlock.FACING).getOpposite(), WindTurbineBlock.TERMINAL);
        return this.level.isLoaded(pos) && this.level.getBlockEntity(pos) instanceof PowerTerminalBlockEntity terminal ? terminal : null;
    }

    private void leave(ServerLevel level) {
        if (this.joined != null) {
            WindRotor.leave(level, this.joined);
            this.joined = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel level) {
            leave(level);
        }
    }

    @Override
    public Component describe() {
        Component problem = this.state.problem();
        return problem != null ? problem : this.storm ? Component.translatable("message.rttc.wind_turbine.storm")
                : this.factors == null ? Component.translatable("message.rttc.wind_turbine.looking") : this.factors.text("message.rttc.wind_turbine.factors", this.watts);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("watts", this.watts);
        tag.putInt("size", size());
        tag.putBoolean("whole", this.whole);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.watts = tag.getInt("watts");
        this.sizes.setCurrent(tag.getInt("size"));
        this.whole = tag.getBoolean("whole");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void panel(Panel panel) {
        panel.energy(() -> terminal() instanceof PowerTerminalBlockEntity terminal ? terminal.energy : null);
    }
}
