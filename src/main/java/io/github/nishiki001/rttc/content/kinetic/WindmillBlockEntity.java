package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.RotorBlock;
import io.github.nishiki001.rttc.kinetic.RotorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Has its {@link WindRotor} look around now and then. */
public class WindmillBlockEntity extends RotorBlockEntity {
    /** Twice a water wheel's, which is what makes it worth the trouble. */
    public static final int SPEED = 2;
    private static final int CHECK_INTERVAL = 100;

    private WindRotor.State state = WindRotor.State.RUNNING;
    private int power;
    @Nullable
    private WindRotor.Factors factors; // null until the first check

    public WindmillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WINDMILL.get(), pos, state, CHECK_INTERVAL, 90);
    }

    WindRotor rotor() {
        return new WindRotor(getBlockState().getValue(RotorBlock.AXIS), 4, 3, false);
    }

    @Override
    public int supply() {
        return this.power;
    }

    @Override
    public int speed() {
        return SPEED;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.state.problem();
    }

    @Nullable
    @Override
    public Component details() {
        return this.factors == null ? null : this.factors.text("message.rttc.windmill.factors", this.power);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel level) {
            rotor().join(level, this.worldPosition);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel level) {
            WindRotor.leave(level, this.worldPosition);
        }
    }

    @Override
    protected boolean check(ServerLevel level) {
        WindRotor rotor = rotor();
        rotor.join(level, this.worldPosition); // somebody may have turned it
        WindRotor.Found found = rotor.look(level, this.worldPosition);
        if (found == null) {
            return false;
        }
        this.state = found.state();
        this.factors = found.factors();
        int power = this.factors == null ? 0 : this.factors.power();
        if (this.power != power) {
            this.power = power;
            level.blockEntityChanged(this.worldPosition); // only to be saved
        }
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("power", this.power); // so that shafts don't stop for a moment after loading
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.power = tag.getInt("power");
    }
}
