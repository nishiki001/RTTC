package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.SeveralTanks;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.SpeedCards;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.TakeOnly;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** A bucket of water becomes ice, a bucket of lava obsidian, and compressed air liquid nitrogen. Works once a second. */
public class FreezerBlockEntity extends ElectricBlockEntity implements Described, SpeedCards.Holder {
    public static final int WATTS = 800;
    /** For one block. */
    public static final int SECONDS = 5;
    /** In mB a second, out of as much air. */
    public static final int NITROGEN = 200;
    private static final int INTERVAL = 20, BUCKETS = 8;

    private final SpeedCards cards = new SpeedCards(this, this.energy);
    public final StorePort port = this.cards.port(Voltage.LOW);
    final SavedTank tank = new SavedTank(this, BUCKETS * FluidType.BUCKET_VOLUME, f -> f.is(Fluids.WATER) || f.is(Fluids.LAVA) || f.is(ModFluids.COMPRESSED_AIR));
    private final SavedTank nitrogen = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.LIQUID_NITROGEN));
    /** For pipes. */
    public final IFluidHandler fluids = SeveralTanks.of(TankAccess.fillOnly(this.tank), TankAccess.drainOnly(this.nitrogen));
    /** Ice and obsidian. */
    public final ItemStackHandler out = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** For pipes and hoppers. */
    public final IItemHandler outlet = new TakeOnly(this.out, 0, 1);
    private int done; // seconds

    public FreezerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FREEZER.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            second(level);
        }
    }

    void second(ServerLevel level) {
        for (int i = 0; i < this.cards.speed(); i++) {
            work(level);
        }
    }

    private void work(ServerLevel level) {
        if (problem() != null) {
            return;
        }
        this.energy.use(cost());
        if (coolsAir()) {
            this.tank.drain(NITROGEN, IFluidHandler.FluidAction.EXECUTE);
            this.nitrogen.fill(new FluidStack(ModFluids.LIQUID_NITROGEN, NITROGEN), IFluidHandler.FluidAction.EXECUTE);
        } else if (++this.done >= SECONDS) {
            this.done = 0;
            this.out.insertItem(0, made(), false);
            this.tank.drain(FluidType.BUCKET_VOLUME, IFluidHandler.FluidAction.EXECUTE);
            level.playSound(null, this.worldPosition, SoundEvents.PLAYER_HURT_FREEZE, SoundSource.BLOCKS, 0.4F, 0.7F);
        }
        setChanged();
    }

    private boolean coolsAir() {
        return this.tank.getFluid().is(ModFluids.COMPRESSED_AIR);
    }

    private ItemStack made() {
        return new ItemStack(this.tank.getFluid().is(Fluids.LAVA) ? Items.OBSIDIAN : Items.ICE);
    }

    @Nullable
    private String problem() {
        return (coolsAir() ? this.nitrogen.getSpace() < NITROGEN : !this.tank.isEmpty() && !this.out.insertItem(0, made(), true).isEmpty()) ? "full" : this.tank.getFluidAmount() < (coolsAir() ? NITROGEN : FluidType.BUCKET_VOLUME) ? "empty" : this.energy.energy() < cost() ? "no_power" : null;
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
        return Component.translatable("message.rttc.freezer." + (problem == null ? "running" : problem), this.tank.getFluidAmount(), this.tank.getCapacity());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.cards.save(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.put("nitrogen", this.nitrogen.writeToNBT(registries, new CompoundTag()));
        tag.put("out", this.out.serializeNBT(registries));
        tag.putInt("done", this.done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.cards.load(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        this.nitrogen.readFromNBT(registries, tag.getCompound("nitrogen"));
        this.out.deserializeNBT(registries, tag.getCompound("out"));
        this.done = tag.getInt("done");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.cards(this.cards);
        panel.tank(this.tank);
        panel.tank(this.nitrogen);
        panel.out(this.out, 0);
    }
}
