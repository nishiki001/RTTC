package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.SpeedCards;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** The opposite of the freezer. Works once a second. A bucket of lava costs twice the power that a lava generator gets out of it. */
public class MelterBlockEntity extends ElectricBlockEntity implements Described, SpeedCards.Holder {
    public static final int WATTS = 4000;
    /** For a bucket. */
    public static final int LAVA_SECONDS = 50, ICE_SECONDS = 2;
    private static final int INTERVAL = 20, BUCKETS = 16;

    private final SpeedCards cards = new SpeedCards(this, this.energy);
    public final StorePort port = this.cards.port(Voltage.LOW);
    public final InputSlot in = new InputSlot(this, stack -> Melting.of(stack) != null);
    private final SavedTank tank = new SavedTank(this, BUCKETS * FluidType.BUCKET_VOLUME, fluid -> true);
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    /** For pipes and buckets. */
    public final IFluidHandler outlet = TankAccess.drainOnly(this.tank);
    private int done; // seconds

    public MelterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MELTER.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            second(level);
        }
    }

    void second(ServerLevel level) {
        this.tank.push(level, this.tanks);
        for (int i = 0; i < this.cards.speed(); i++) {
            work(level);
        }
    }

    private void work(ServerLevel level) {
        String problem = problem();
        if (problem != null) {
            if (this.done > 0 && problem.equals("empty")) {
                this.done = 0;
                setChanged();
            }
            return;
        }
        Melting melting = Melting.of(this.in.stack());
        this.energy.use(cost());
        if (++this.done >= melting.seconds()) {
            this.done = 0;
            this.in.use(1);
            this.tank.fill(new FluidStack(melting.fluid(), melting.amount()), IFluidHandler.FluidAction.EXECUTE);
            level.playSound(null, this.worldPosition, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.4F, 0.7F);
        }
        setChanged();
    }

    @Nullable
    private String problem() {
        Melting melting = this.in.stack().isEmpty() ? null : Melting.of(this.in.stack());
        return melting == null ? "empty" : this.tank.fill(new FluidStack(melting.fluid(), melting.amount()), IFluidHandler.FluidAction.SIMULATE) < melting.amount() ? "full" : this.energy.energy() < cost() ? "no_power" : null;
    }

    @Override
    public SpeedCards cards() {
        return this.cards;
    }

    /** In J, for a second's work. */
    private double cost() {
        return WATTS * this.cards.cost();
    }

    @Override
    public Component describe() {
        String problem = problem();
        return problem != null ? Component.translatable("message.rttc.melter." + problem) : Component.translatable("message.rttc.melter.running", this.in.stack().getHoverName());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.cards.save(tag, registries);
        tag.put("in", this.in.serializeNBT(registries));
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("done", this.done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.cards.load(tag, registries);
        this.in.deserializeNBT(registries, tag.getCompound("in"));
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        this.done = tag.getInt("done");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.cards(this.cards);
        panel.in(this.in, 0).progress(() -> {
            Melting melting = this.in.stack().isEmpty() ? null : Melting.of(this.in.stack());
            return melting == null ? 0 : this.done / (double) melting.seconds();
        }).tank(this.tank);
    }
}
