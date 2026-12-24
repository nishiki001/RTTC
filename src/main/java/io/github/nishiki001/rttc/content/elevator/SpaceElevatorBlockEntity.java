package io.github.nishiki001.rttc.content.elevator;

import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.teleport.Linkable;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Opens the tunnel, holds it open and sends a load through it every few seconds, all of it for a lot of energy. */
public class SpaceElevatorBlockEntity extends SkyStationBlockEntity implements TerminalOwner {
    /** The most it takes, in W. */
    public static final int WATTS = 4_000_000;
    /** In J: to open the tunnel, for each second that it is open, and for each load, up and down together. */
    public static final int OPEN = 40_000_000, HOLD = 1_000_000, CARRY = 4_000_000;
    /** Seconds from one load to the next. */
    public static final int EVERY = 5;

    final EnergyStore energy = new EnergyStore(OPEN + 2 * CARRY, WATTS / 20.0);
    /** Whether a player wants it open. */
    private boolean wanted;
    private boolean open;
    private int terminals, seconds;

    public SpaceElevatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPACE_ELEVATOR.get(), pos, state);
        this.energy.setOpen(false);
    }

    @Override
    public boolean fits(Linkable other) {
        return other instanceof OrbitalDockBlockEntity && Planet.of(this.level) == null;
    }

    @Override
    protected void onFormed() {
        this.terminals = 0;
        SpaceElevatorBlock.PATTERN.forEach(this.worldPosition, getBlockState().getValue(SkyStationBlock.FACING), (pos, part) -> {
            if (part.optional() && this.level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            }
        });
    }

    /** The button. */
    void openOrClose() {
        this.wanted = !this.wanted;
        this.energy.setOpen(this.wanted);
        setChanged();
    }

    @Override
    protected boolean run(ServerLevel level) {
        boolean can = this.sky && this.wanted && target() != null;
        int price = this.open ? HOLD : OPEN;
        if (!can || this.energy.energy() < price) {
            this.open = false;
            return false;
        }
        this.energy.use(price);
        this.open = true;
        SkyLanes.Lane lane = SkyLanes.of(level.getServer()).lane(here());
        lane.open(level.getGameTime() + 2 * SECOND);
        if (++this.seconds >= EVERY && this.energy.energy() >= CARRY
                && ItemHatchBlockEntity.move(this.sending, lane.up, LOAD) + ItemHatchBlockEntity.move(lane.down, this.received, LOAD) > 0) {
            this.seconds = 0;
            this.energy.use(CARRY);
            flash(level);
        }
        setChanged();
        return true;
    }

    /** What is on the way comes down with it. */
    @Override
    void drop() {
        super.drop();
        if (this.level instanceof ServerLevel server) {
            SkyLanes.Lane lane = SkyLanes.of(server.getServer()).remove(here());
            if (lane != null) {
                drop(lane.up);
                drop(lane.down);
            }
        }
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.space_elevator." + (target() == null ? Planet.of(this.level) != null ? "not_here" : "not_linked" : !this.whole ? "incomplete" : !this.sky ? "no_sky"
                : this.terminals == 0 ? "no_terminal" : this.open ? "open" : this.wanted ? "charging" : "closed"), (int) (100 * Math.min(1, this.energy.energy() / OPEN)));
    }

    @Override
    public void panel(Panel panel) {
        panel.energy(this.energy);
        super.panel(panel);
        panel.button(() -> Component.translatable("gui.rttc.space_elevator." + (this.wanted ? "close" : "open")), player -> openOrClose());
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    @Override
    public double mostThroughTerminals() {
        return WATTS / 20.0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.energy.save(tag);
        tag.putBoolean("wanted", this.wanted);
        tag.putBoolean("open", this.open);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.load(tag);
        this.wanted = tag.getBoolean("wanted");
        this.energy.setOpen(this.wanted);
        this.open = tag.getBoolean("open");
    }
}
