package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Between 1000 V and a power line. How much gets lost depends on its coils. */
public class LineTransformerBlockEntity extends TransformerBlockEntity {
    /** More than a turbine makes. */
    public static final int WATTS = 200_000;

    private final MultiblockWatch watch = new MultiblockWatch(LineTransformerBlock.PATTERN, this::countCoils);
    private double coils;

    public LineTransformerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LINE_TRANSFORMER.get(), pos, state, Voltage.HIGH, Voltage.LINE, WATTS);
    }

    private void countCoils() {
        this.coils = 0;
        LineTransformerBlock.PATTERN.forEach(this.worldPosition, getBlockState().getValue(LineTransformerBlock.FACING),
                (pos, part) -> this.coils += this.level.getBlockState(pos).getBlock() instanceof WindingBlock coil ? coil.kept / LineTransformerBlock.COILS : 0);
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

    @Override
    public Component describe() {
        return Component.translatable(stepsUp() ? "message.rttc.line_transformer.up" : "message.rttc.line_transformer.down", received(),
                String.format(Locale.ROOT, "%.1f", 100 * (1 - this.coils)));
    }
}
