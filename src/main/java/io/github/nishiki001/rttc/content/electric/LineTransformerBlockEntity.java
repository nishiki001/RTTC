package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Between 1000 V and a power line. How much gets lost depends on its coils. If all of them are superconducting, a superconducting cable gets ten times as much through. */
public class LineTransformerBlockEntity extends TransformerBlockEntity {
    /** More than a turbine makes. */
    public static final int WATTS = 200_000, STRONG_WATTS = 2_000_000;

    private final MultiblockWatch watch = new MultiblockWatch(LineTransformerBlock.PATTERN, this::countCoils);
    private final StorePort superIn = new SuperPort(ElectricPort.Role.MACHINE, this.input), superOut = new SuperPort(ElectricPort.Role.SOURCE, this.energy);
    private double coils;
    /** Whether all coils are superconducting. */
    private boolean strong;

    private final class SuperPort extends StorePort {
        SuperPort(Role role, EnergyStore store) {
            super(LineTransformerBlockEntity.this, role, Voltage.HIGH, store, true);
        }

        @Override
        protected double rate() {
            return LineTransformerBlockEntity.this.strong ? STRONG_WATTS / 20.0 : 0;
        }
    }

    public LineTransformerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LINE_TRANSFORMER.get(), pos, state, Voltage.HIGH, Voltage.LINE, WATTS);
    }

    private void countCoils() {
        this.coils = 0;
        int[] best = {0};
        LineTransformerBlock.PATTERN.forEach(this.worldPosition, getBlockState().getValue(LineTransformerBlock.FACING), (pos, part) -> {
            if (this.level.getBlockState(pos).getBlock() instanceof WindingBlock coil) {
                this.coils += coil.kept / LineTransformerBlock.COILS;
                best[0] += coil == ModBlocks.SUPERCONDUCTING_WINDING.get() ? 1 : 0;
            }
        });
        setStrong(best[0] == LineTransformerBlock.COILS);
    }

    /** Its stores hold what gets through in two ticks. */
    private void setStrong(boolean strong) {
        if (strong != this.strong) {
            this.strong = strong;
            double capacity = (strong ? STRONG_WATTS : WATTS) / 10.0;
            this.input.resize(capacity);
            this.energy.resize(capacity);
        }
    }

    @Override
    protected double highRate() {
        return (this.strong ? STRONG_WATTS : WATTS) / 20.0;
    }

    @Override
    protected int received() {
        return super.received() + (stepsUp() ? this.superIn.received() : 0);
    }

    @Override
    protected Direction highSide() {
        return Direction.UP;
    }

    @Override
    protected double kept() {
        return this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(LineTransformerBlock.FACING)) == MultiblockPattern.Status.FORMED ? this.coils : 0;
    }

    /** For an insulator, or for a cable: the port at this side if it is one for them. */
    @Nullable
    public ElectricPort port(@Nullable Direction side, boolean line) {
        return line == (side == highSide()) ? port(side) : null;
    }

    /** For a superconducting cable, where the others go. */
    @Nullable
    public ElectricPort superPort(@Nullable Direction side) {
        return side == null || side == highSide() ? null : stepsUp() ? this.superIn : this.superOut;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("strong", this.strong);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        setStrong(tag.getBoolean("strong")); // first, or there would be no room for what is in it
        super.loadAdditional(tag, registries);
    }

    @Override
    public Component describe() {
        return Component.translatable(stepsUp() ? "message.rttc.line_transformer.up" : "message.rttc.line_transformer.down", received(),
                String.format(Locale.ROOT, "%.1f", 100 * (1 - this.coils)));
    }
}
