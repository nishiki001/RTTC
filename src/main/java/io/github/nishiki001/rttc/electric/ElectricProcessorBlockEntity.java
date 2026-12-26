package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.machine.RecipeMachineBlockEntity;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Turns one item into another with electricity. With less power than it wants it works slower. It only takes power while it works. */
public abstract class ElectricProcessorBlockEntity extends RecipeMachineBlockEntity implements Panelled, Described, SpeedCards.Holder, ElectricBlock.Ticking {
    /** How long it looks busy after it last was, so that it doesn't flicker. */
    private static final int GLOW = 10;

    private final int watts;
    private final EnergyStore energy;
    private final SpeedCards cards;
    public final StorePort port;
    private boolean working;
    private long litUntil;

    /** ticks is how long one result takes with full power. */
    protected ElectricProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Voltage voltage, int watts, int ticks, SoundEvent sound) {
        this(type, pos, state, voltage, watts, ticks, 1, sound);
    }

    /** outputs is how many different things a recipe can give: 1 or 2. */
    protected ElectricProcessorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Voltage voltage, int watts, int ticks, int outputs, SoundEvent sound) {
        super(type, pos, state, watts / 20.0 * ticks, outputs, sound);
        this.watts = watts;
        this.energy = new EnergyStore(watts / 20.0 * 2, watts / 20.0);
        this.energy.setOpen(false);
        this.cards = new SpeedCards(this, this.energy);
        this.port = this.cards.port(voltage);
    }

    @Override
    public void serverTick() {
        this.working = canWork();
        this.energy.setOpen(this.working);
        long now = this.level.getGameTime();
        if (this.working) {
            double used = this.energy.use(watts() / 20.0);
            if (used > 0) {
                this.litUntil = now + GLOW;
                advance(used / this.cards.cost());
            }
        }
        boolean lit = now < this.litUntil;
        if (getBlockState().getValue(ElectricMachineBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(ElectricMachineBlock.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }

    /** Tank that buckets fill or empty on right-click, if any. */
    @Nullable
    public IFluidHandler bucketTank() {
        return null;
    }

    @Override
    public SpeedCards cards() {
        return this.cards;
    }

    /** What it takes with its cards. */
    private int watts() {
        return this.watts * this.cards.power();
    }

    @Override
    public Component describe() {
        return !this.working ? Component.translatable("gui.rttc.electric.idle", watts())
                : this.port.received() == 0 ? Component.translatable("gui.rttc.electric.no_power", watts())
                : Component.translatable("gui.rttc.electric.power", this.port.received(), watts(), (int) Math.round(this.port.loss() * 100));
    }

    @Override
    public void panel(Panel panel) {
        panel.gauge(Panel.Look.ENERGY, () -> (double) this.port.received() / watts(), this::describe).cards(this.cards);
        slots(panel);
    }

    /** One for the input, and one for each thing that a recipe can give. */
    protected void slots(Panel panel) {
        panel.machine(this, this::progress);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.energy.save(tag);
        this.cards.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.cards.load(tag, registries);
    }
}
