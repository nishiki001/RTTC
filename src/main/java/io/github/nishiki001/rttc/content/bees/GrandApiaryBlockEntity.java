package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchOwner;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** Sets its own climate and light, as long as its hatches bring enough power for that. */
public class GrandApiaryBlockEntity extends HiveBlockEntity implements HatchedMultiblock, EnergyHatchOwner {
    private int energyHatches;
    /** While it makes its own climate. */
    public static final int WATTS = 400;
    /** Joules for one step of {@link HiveBlock#STEP} ticks. */
    static final double STEP_ENERGY = WATTS / 20.0 * HiveBlock.STEP;
    final EnergyStore energy = new EnergyStore(2 * STEP_ENERGY, 2 * STEP_ENERGY);
    /** Or it is as outside. */
    private boolean controlled;
    private BeeClimate temperature = BeeClimate.MILD;
    private BeeHumidity humidity = BeeHumidity.FRESH;
    /** Whether the power for this step was there. */
    private boolean powered;

    public GrandApiaryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRAND_APIARY.get(), pos, state);
    }

    @Override
    protected boolean isWhole(ServerLevel level) {
        return GrandApiaryBlock.PATTERN.status(level, this.worldPosition, getBlockState().getValue(HiveBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    @Override
    protected BeeClimate climate(ServerLevel level) {
        return isLit() ? this.temperature : super.climate(level);
    }

    @Override
    protected boolean isLit() {
        return this.controlled && this.powered;
    }

    @Override
    protected int climateControl(int index) {
        return switch (index) {
            case HiveReport.STORED -> (int) (100 * this.energy.energy() / this.energy.capacity());
            case HiveReport.TEMPERATURE -> this.temperature.ordinal();
            case HiveReport.HUMIDITY -> this.humidity.ordinal();
            default -> this.controlled ? 1 : 0;
        };
    }

    @Override
    protected boolean isAirRight(BeeBreed breed) {
        return isLit() && breed.humidity == this.humidity;
    }

    void setClimate(boolean controlled, BeeClimate temperature, BeeHumidity humidity) {
        this.controlled = controlled;
        this.temperature = temperature;
        this.humidity = humidity;
        setChanged();
        if (this.level instanceof ServerLevel server) {
            findEnergyHatches(server);
            this.powered |= this.energy.energy() >= STEP_ENERGY;
            refresh(server, isDay(server), server.isRaining());
        }
    }

    /** 0 switches it on and off; then come the places of the two sliders, and moving one switches it on. */
    boolean press(int button) {
        int place = button - 1, temperatures = BeeClimate.values().length;
        if (button < 0 || place >= temperatures + BeeHumidity.values().length) {
            return false;
        }
        if (button == 0) {
            setClimate(!this.controlled, this.temperature, this.humidity);
        } else if (place < temperatures) {
            setClimate(true, BeeClimate.values()[place], this.humidity);
        } else {
            setClimate(true, this.temperature, BeeHumidity.values()[place - temperatures]);
        }
        return true;
    }

    @Override
    void work(ServerLevel level, boolean day, boolean rain) {
        findEnergyHatches(level);
        this.powered = this.controlled && this.energy.energy() >= STEP_ENERGY;
        if (this.powered) {
            this.energy.use(STEP_ENERGY);
        }
        super.work(level, day, rain);
    }

    private void findEnergyHatches(ServerLevel level) {
        if (!this.controlled) {
            return;
        }
        this.energyHatches = EnergyHatchBlockEntity.connectAll(level, GrandApiaryBlock.PATTERN, this.worldPosition, getBlockState().getValue(HiveBlock.FACING), this);
    }

    @Nullable
    @Override
    public EnergyStore hatchStore() {
        return this.controlled && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role hatchRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int energyHatches() {
        return this.energyHatches;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && GrandApiaryBlock.PATTERN.isWall(this.worldPosition, getBlockState().getValue(HiveBlock.FACING), hatch) ? this.outside : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.energy.save(tag);
        tag.putBoolean("controlled", this.controlled);
        tag.putInt("temperature", this.temperature.ordinal());
        tag.putInt("humidity", this.humidity.ordinal());
        tag.putBoolean("powered", this.powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.load(tag);
        this.controlled = tag.getBoolean("controlled");
        this.temperature = BeeClimate.values()[Mth.clamp(tag.getInt("temperature"), 0, BeeClimate.values().length - 1)];
        this.humidity = BeeHumidity.values()[Mth.clamp(tag.getInt("humidity"), 0, BeeHumidity.values().length - 1)];
        this.powered = tag.getBoolean("powered");
    }
}
