package io.github.nishiki001.rttc.content.bees;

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
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/** Sets its own climate and light, as long as its hatches bring enough power for that. */
public class GrandApiaryBlockEntity extends HiveBlockEntity implements HatchedMultiblock {
    /** While the climate is set to anything. */
    public static final int WATTS = 400;
    /** Joules for one step of {@link HiveBlock#STEP} ticks. */
    static final double STEP_ENERGY = WATTS / 20.0 * HiveBlock.STEP;
    final EnergyStore energy = new EnergyStore(2 * STEP_ENERGY, 2 * STEP_ENERGY);
    /** Null to leave it as it is outside. */
    @Nullable
    private BeeClimate setting;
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
        return isLit() ? this.setting : super.climate(level);
    }

    @Override
    protected boolean isLit() {
        return this.setting != null && this.powered;
    }

    @Override
    protected int climateControl(int index) {
        return index == HiveReport.STORED ? (int) (100 * this.energy.energy() / this.energy.capacity()) : this.setting == null ? 0 : this.setting.ordinal() + 1;
    }

    /** As outside, cold, mild, hot, and from the beginning. */
    void nextClimate() {
        BeeClimate[] all = BeeClimate.values();
        this.setting = this.setting == null ? all[0] : this.setting.ordinal() + 1 < all.length ? all[this.setting.ordinal() + 1] : null;
        setChanged();
        if (this.level instanceof ServerLevel server) {
            collect(server);
            this.powered |= this.energy.energy() >= STEP_ENERGY;
            refresh(server, isDay(server), server.isRaining());
        }
    }

    @Override
    void work(ServerLevel level, boolean day, boolean rain) {
        collect(level);
        this.powered = this.setting != null && this.energy.energy() >= STEP_ENERGY;
        if (this.powered) {
            this.energy.use(STEP_ENERGY);
        }
        super.work(level, day, rain);
    }

    private void collect(ServerLevel level) {
        if (this.setting == null) {
            return;
        }
        GrandApiaryBlock.PATTERN.forEach(this.worldPosition, getBlockState().getValue(HiveBlock.FACING), (pos, part) -> {
            if (part.optional() && level.isLoaded(pos) && level.getBlockEntity(pos) instanceof EnergyHatchBlockEntity hatch) {
                hatch.empty(this.energy);
            }
        });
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
        tag.putInt("climate", climateControl(HiveReport.SETTING));
        tag.putBoolean("powered", this.powered);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.load(tag);
        int climate = tag.getInt("climate");
        this.setting = climate < 1 || climate > BeeClimate.values().length ? null : BeeClimate.values()[climate - 1];
        this.powered = tag.getBoolean("powered");
    }
}
