package io.github.nishiki001.rttc.content.windpower;

import io.github.nishiki001.rttc.content.kinetic.WindRotor;
import io.github.nishiki001.rttc.content.kinetic.WindmillBlockEntity;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.kinetic.LargeRotorBlockEntity;
import io.github.nishiki001.rttc.kinetic.ShaftHatchOwner;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** The same wind and speed as a windmill, so both can push the same shafts. In a thunderstorm it brakes instead of breaking something. */
public class WindTurbineBlockEntity extends LargeRotorBlockEntity {
    /** In Nm, in clear weather, with nothing that takes any of it away. */
    public static final int POWER = 5000;
    private static final int WIND_INTERVAL = 100;

    private WindRotor.State state = WindRotor.State.RUNNING;
    @Nullable
    private WindRotor.Factors factors; // null until it has looked
    private boolean storm;
    /** Where its rotor is known to the level, or null. */
    @Nullable
    private BlockPos joined;

    public WindTurbineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WIND_TURBINE.get(), pos, state, WindmillBlockEntity.SPEED, WIND_INTERVAL, 3);
    }

    private WindRotor rotor() {
        return new WindRotor(facing().getAxis(), 6, 5, true);
    }

    @Override
    protected void shapeChanged(ServerLevel level) {
        BlockPos hub = isWhole() ? hub() : null;
        if (this.joined != null && !this.joined.equals(hub)) {
            leave(level);
        }
        if (this.joined == null && hub != null) {
            rotor().join(level, hub);
            this.joined = hub;
        }
    }

    @Override
    protected int look(ServerLevel level) {
        WindRotor.Found found = rotor().look(level, hub());
        if (found == null) {
            return -1;
        }
        this.state = found.state();
        this.factors = found.factors();
        this.storm = Planet.of(level) == null && level.isThundering();
        return this.factors == null || this.storm ? 0 : (int) Math.round(POWER * this.factors.all() / 10) * 10;
    }

    private void leave(ServerLevel level) {
        if (this.joined != null) {
            WindRotor.leave(level, this.joined);
            this.joined = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel level) {
            leave(level);
        }
    }

    @Nullable
    @Override
    public Component problem() {
        return this.state.problem() != null ? this.state.problem() : this.storm ? Component.translatable("message.rttc.wind_turbine.storm")
                : ((ShaftHatchOwner) getBlockState().getBlock()).missingHatch(this.level, this.worldPosition, getBlockState());
    }

    @Nullable
    @Override
    public Component details() {
        return this.factors == null ? null : this.factors.text("message.rttc.windmill.factors", supply());
    }
}
