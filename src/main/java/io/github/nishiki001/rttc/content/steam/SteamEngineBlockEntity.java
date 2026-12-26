package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** Starts when the boiler has pressure and runs until it has none. It only uses steam while a machine needs its power. */
public class SteamEngineBlockEntity extends BlockEntity implements Panelled, KineticMachine {
    public static final int POWER = 2000;
    public static final int SPEED = 4;

    private final int size, chuffInterval;
    private final SteamSupply steam;
    private long lastTick;
    private final Spin flywheel;
    private boolean whole;

    public SteamEngineBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.STEAM_ENGINE.get(), pos, state, 1, 24);
    }

    /** size is how many engines it is worth; degrees is how far its flywheel turns in a tick. */
    protected SteamEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int size, int degrees) {
        super(type, pos, state);
        this.size = size;
        this.steam = new SteamSupply(this, size);
        this.flywheel = new Spin(degrees);
        this.chuffInterval = 360 / degrees;
    }

    /** For multiblocks: whether nothing is missing. Asked every tick. */
    protected boolean isWhole() {
        return true;
    }

    /** Where steam comes in: right behind this place. */
    protected BlockPos inlet() {
        return this.worldPosition;
    }

    /** For pipes. */
    protected final IFluidHandler steam() {
        return this.steam.inlet;
    }

    @Override
    public int supply() {
        return this.whole && this.steam.isRunning() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? this.size * POWER : 0;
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
        this.whole = isWhole();
        this.steam.look(level, inlet().relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite()));
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        if (network != null && network.isTurning() && network.demand() > 0 && supply() > 0) {
            this.steam.use(Mth.positiveCeilDiv((int) ((long) network.demand() * supply() / network.supply()), POWER)); // its part of the work
        }
    }

    void clientTick() {
        boolean turning = getBlockState().getValue(KineticPart.TURNING);
        this.flywheel.tick(turning);
        if (turning && this.level.getGameTime() % this.chuffInterval == 0) {
            this.level.playLocalSound(this.worldPosition, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.04F * this.size, 0.5F, false);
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

    @Override
    public void panel(Panel panel) {
        panel.shaft(this);
        this.steam.panel(panel);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.BRONZE;
    }
}
