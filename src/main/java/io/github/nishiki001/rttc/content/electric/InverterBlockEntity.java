package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Gives the cables what the panels make that touch it. */
public class InverterBlockEntity extends ElectricBlockEntity implements Described {
    /** The most that gets through: 50 solar panels. */
    public static final int WATTS = 10_000;

    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);
    private double watts;
    private long lookAt;

    public InverterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.INVERTER.get(), pos, state, new EnergyStore(WATTS / 10.0, WATTS / 20.0));
    }

    @Override
    public void serverTick() {
        long now = this.level.getGameTime();
        if (now >= this.lookAt) {
            this.lookAt = now + SolarField.INTERVAL;
            this.watts = fields().stream().mapToDouble(SolarField::share).sum();
        }
        if (this.watts > 0) {
            this.energy.add(Math.min(this.watts, WATTS) / 20);
        }
        if (this.energy.energy() > 0) {
            this.outlets.run();
        }
    }

    private Set<SolarField> fields() {
        Set<SolarField> fields = new HashSet<>();
        for (Direction side : Direction.values()) {
            SolarField field = InverterBlock.takes(getBlockState(), side) ? SolarFields.at((ServerLevel) this.level, this.worldPosition.relative(side)) : null;
            if (field != null) {
                fields.add(field);
            }
        }
        return fields;
    }

    @Override
    public Component describe() {
        Set<SolarField> fields = fields();
        if (fields.isEmpty()) {
            return Component.translatable("message.rttc.inverter.no_panels");
        }
        if (fields.stream().anyMatch(SolarField::isTooLong)) {
            return Component.translatable("message.rttc.inverter.too_many", SolarField.MAX_PARTS);
        }
        int panels = fields.stream().mapToInt(SolarField::size).sum();
        return this.watts > WATTS ? Component.translatable("message.rttc.inverter.full", Math.round(this.watts), panels, WATTS)
                : Component.translatable(this.watts > 0 ? "message.rttc.inverter.running" : "message.rttc.inverter.dark", Math.round(this.watts), panels);
    }
}
