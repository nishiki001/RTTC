package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Fills a small store while the shaft turns, and needs no power while that is full: so nobody burns coal for electricity that nothing uses. */
public class DynamoBlockEntity extends BlockEntity implements KineticMachine {
    /** In Nm, and what that makes in W for each rad/s: three quarters of what goes in. */
    public static final int POWER = 400, WATTS = 300;
    private static final int TOP_SPEED = 4;

    private final EnergyStore energy = new EnergyStore(WATTS * TOP_SPEED * 2, WATTS * TOP_SPEED / 20.0); // 2 seconds
    private final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);
    private boolean charging = true;
    private long lastTick;

    public DynamoBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DYNAMO.get(), pos, state);
    }

    @Nullable
    public ElectricPort port(@Nullable Direction side) {
        return side != null && side.getAxis() == getBlockState().getValue(FacingMachineBlock.FACING).getAxis() ? null : this.port;
    }

    @Override
    public int demand() {
        return this.charging && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Nullable
    @Override
    public Component details() {
        KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
        return network == null || network.speed() == 0 ? null
                : this.charging ? Component.translatable("message.rttc.dynamo.running", WATTS * network.speed()) : Component.translatable("message.rttc.dynamo.idle");
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if (this.charging) {
            KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
            int speed = network == null ? 0 : network.speed();
            if (speed > 0) {
                this.energy.add(WATTS * speed / 20.0);
                level.blockEntityChanged(this.worldPosition);
            }
        }
        this.outlets.run();
        this.charging = this.energy.energy() < this.energy.capacity * (this.charging ? 1 : 0.5); // not on and off all the time
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putDouble("energy", this.energy.energy());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.energy.set(tag.getDouble("energy"));
    }
}
