package io.github.nishiki001.rttc.content.dam;

import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Makes the more the larger the lake is and the higher it stands. The water stays where it is. While nobody needs power it doesn't even look. */
public class WaterTurbineBlockEntity extends BlockEntity implements Panelled, ElectricBlock.Ticking, Described {
    /** With {@link WaterRights#MOST} blocks of water, all of them {@link WaterRights#HIGHEST} above it. */
    public static final int WATTS = 20_000;
    private static final int LOOK = 200;

    private final MultiblockWatch watch = new MultiblockWatch(WaterTurbineBlock.PATTERN);
    /** On the client. */
    public final Spin spin = new Spin(12);
    private int watts, blocks;
    private boolean charging = true, blocked;
    private long nextLook;

    public WaterTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATER_TURBINE.get(), pos, state);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        PowerTerminalBlockEntity terminal = terminal();
        boolean lit = false;
        if (terminal != null) {
            this.charging = terminal.energy.needsMore(this.charging);
            if (this.charging) {
                if (level.getGameTime() >= this.nextLook) {
                    this.nextLook = level.getGameTime() + LOOK;
                    look(level);
                }
                if (this.watts > 0 && !this.blocked) {
                    terminal.energy.add(this.watts / 20.0);
                    level.blockEntityChanged(terminal.getBlockPos());
                    lit = true;
                }
            }
        }
        if (getBlockState().getValue(WaterTurbineBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(WaterTurbineBlock.LIT, lit));
        }
    }

    private PowerTerminalBlockEntity terminal() {
        return PowerTerminalBlockEntity.of(this.level, this.watch, this.worldPosition, getBlockState().getValue(WaterTurbineBlock.FACING), WaterTurbineBlock.terminal(getBlockState(), this.worldPosition));
    }

    private void look(ServerLevel level) {
        BlockPos outlet = WaterTurbineBlock.outlet(getBlockState(), this.worldPosition);
        BlockState out = level.getBlockState(outlet);
        this.blocked = level.isLoaded(outlet) && (out.isCollisionShapeFullBlock(level, outlet) || out.getFluidState().isSourceOfType(Fluids.WATER));
        WaterRights.Lake lake = WaterRights.of(level).take(level, this.worldPosition, this.worldPosition.getY() - 1, WaterTurbineBlock.intakes(getBlockState(), this.worldPosition));
        int watts = (int) ((long) WATTS * lake.height() / (WaterRights.MOST * WaterRights.HIGHEST));
        if (lake.whole() || watts > this.watts) { // or what it knew before still holds
            this.watts = watts;
            this.blocks = lake.blocks();
            setChanged();
        }
    }

    @Override
    public Component describe() {
        return this.blocked ? Component.translatable("message.rttc.water_turbine.blocked")
                : this.watts == 0 ? Component.translatable("message.rttc.water_turbine.no_water")
                : Component.translatable("message.rttc.water_turbine." + (this.charging ? "running" : "idle"), this.watts, this.blocks);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel level) {
            WaterRights.of(level).release(this.worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("watts", this.watts);
        tag.putInt("blocks", this.blocks);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.watts = tag.getInt("watts");
        this.blocks = tag.getInt("blocks");
    }

    @Override
    public void panel(Panel panel) {
        panel.energy(() -> this.level.getBlockEntity(WaterTurbineBlock.terminal(getBlockState(), this.worldPosition)) instanceof PowerTerminalBlockEntity terminal ? terminal.energy : null);
    }
}
