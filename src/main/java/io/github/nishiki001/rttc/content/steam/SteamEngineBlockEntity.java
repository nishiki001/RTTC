package io.github.nishiki001.rttc.content.steam;

import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Direction;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Starts when the boiler has pressure and runs until it has none. It only uses steam while a machine needs its power. */
public class SteamEngineBlockEntity extends BlockEntity implements KineticMachine {
    public static final int POWER = 2000;
    public static final int SPEED = 4;
    private static final int CHUFF_INTERVAL = 15;

    private final SteamSupply steam = new SteamSupply(this);
    private long lastTick;
    private final Spin flywheel = new Spin(24);

    public SteamEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_ENGINE.get(), pos, state);
    }

    @Override
    public int supply() {
        return this.steam.isRunning() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Override
    public int speed() {
        return SPEED;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.steam.problem();
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        this.steam.look(level, this.worldPosition.relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite()));
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        if (network != null && network.isTurning() && network.demand() > 0) {
            this.steam.use();
        }
    }

    void clientTick() {
        boolean turning = getBlockState().getValue(KineticPart.TURNING);
        this.flywheel.tick(turning);
        if (turning && this.level.getGameTime() % CHUFF_INTERVAL == 0) {
            this.level.playLocalSound(this.worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.04F, 0.5F, false);
        }
    }

    /** Of the flywheel, in degrees, for the renderer. */
    public float angle(float partialTick) {
        return this.flywheel.angle(partialTick);
    }

    /** At the back, where the boiler goes. */
    @Nullable
    public IFluidHandler steamInlet(@Nullable Direction side) {
        return side == getBlockState().getValue(FacingMachineBlock.FACING).getOpposite() ? this.steam.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.steam.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.steam.load(tag, registries);
    }
}
