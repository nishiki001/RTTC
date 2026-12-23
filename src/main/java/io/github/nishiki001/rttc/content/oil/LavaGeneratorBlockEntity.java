package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Only uses lava while somebody needs the power. */
public class LavaGeneratorBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 1000;
    /** Ticks for 1 mB: a bucket lasts 100 seconds. */
    private static final int TICKS = 2;

    public final FluidTank lava = new SavedTank(this, 8 * FluidType.BUCKET_VOLUME, f -> f.is(Fluids.LAVA));
    public final IFluidHandler inlet = TankAccess.fillOnly(this.lava);
    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);
    private int burning;
    private boolean charging = true;

    public LavaGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAVA_GENERATOR.get(), pos, state, new EnergyStore(2 * WATTS, WATTS / 20.0));
    }

    @Override
    public void serverTick() {
        this.charging = this.energy.needsMore(this.charging);
        boolean lit = this.charging && burn();
        if (lit != getBlockState().getValue(LavaGeneratorBlock.LIT)) {
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(LavaGeneratorBlock.LIT, lit));
        }
        if (this.energy.energy() > 0) {
            this.outlets.run();
        }
    }

    private boolean burn() {
        if (this.burning == 0) {
            if (this.lava.drain(1, IFluidHandler.FluidAction.EXECUTE).isEmpty()) {
                return false;
            }
            this.burning = TICKS;
        }
        this.burning--;
        this.energy.add(WATTS / 20.0);
        this.level.blockEntityChanged(this.worldPosition);
        return true;
    }

    @Override
    public Component describe() {
        String state = this.lava.isEmpty() && this.burning == 0 ? "no_fuel" : this.charging ? "running" : "idle";
        return Component.translatable("message.rttc.lava_generator." + state, WATTS, String.format(Locale.ROOT, "%.1f", this.lava.getFluidAmount() / (float) FluidType.BUCKET_VOLUME));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("lava", this.lava.writeToNBT(registries, new CompoundTag()));
        tag.putInt("burning", this.burning);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.lava.readFromNBT(registries, tag.getCompound("lava"));
        this.burning = tag.getInt("burning");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.lava);
    }
}
