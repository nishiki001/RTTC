package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/** The rocket with which somebody came. It has some air to spare, and flies home with fuel in it and a launch pad under it. */
public class LandedRocketBlockEntity extends BlockEntity implements RocketSite, Panelled, Described {
    private static final int INTERVAL = 20;
    /** How long it still waits when everybody should be home, for whoever comes a tick later. */
    private static final int LATE = 5;
    @Nullable
    private GlobalPos home;
    private Rocket rocket = Rocket.SMALL;
    private Phase phase = Phase.ON_THE_PAD;
    private long since;
    /** Whether anybody has got home with it. */
    private boolean arrived;
    public final SavedTank tank = new SavedTank(this, Rocket.SMALL.fuelHome(), fluid -> fluid.is(ModFluids.ROCKET_FUEL.source));
    /** For pipes and buckets. */
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);

    public LandedRocketBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LANDED_ROCKET.get(), pos, state);
    }

    @Nullable
    GlobalPos home() {
        return this.home;
    }

    /** It has just come down here. */
    void land(GlobalPos home, Rocket rocket) {
        this.home = home;
        this.rocket = rocket;
        this.tank.setCapacity(rocket.fuelHome());
        supplyAir();
        enter(Phase.ON_THE_PAD);
    }

    private void supplyAir() {
        AirSupplies.of((ServerLevel) this.level).supply(this.worldPosition, this.level.getGameTime());
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            supplyAir();
        }
        long passed = level.getGameTime() - this.since;
        switch (this.phase) {
            case COUNTDOWN -> {
                if (passed < this.phase.ticks) {
                    count(level, this.phase.ticks - passed);
                } else {
                    liftOff(level);
                }
            }
            case RISING -> {
                burn(level);
                if (passed >= this.phase.ticks) {
                    enter(Phase.AWAY);
                }
            }
            case AWAY -> {
                if (passed >= planet().ride + LATE) {
                    leave(level);
                }
            }
            default -> {}
        }
    }

    /** The button. {@link #describe} says what is missing, and a pad that isn't there shows itself. */
    void launch(ServerPlayer player) {
        if (this.phase != Phase.ON_THE_PAD) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!hasPad()) {
            MultiblockFeedback.show(level, player, LandedRocketBlock.pad(this.rocket), this.worldPosition, facing());
        } else if (problem() == null) {
            enter(Phase.COUNTDOWN);
        }
    }

    private void liftOff(ServerLevel level) {
        Component problem = problem();
        if (problem == null && !hasCrew(level)) {
            problem = Component.translatable("message.rttc.moon.nobody"); // it would leave them here
        }
        if (problem != null) {
            enter(Phase.ON_THE_PAD);
            tell(level, problem);
            return;
        }
        this.arrived = false;
        this.tank.drain(this.tank.getCapacity(), IFluidHandler.FluidAction.EXECUTE);
        sound(level, 0, SoundEvents.GENERIC_EXPLODE.value(), LOUD, 0.5F);
        enter(Phase.RISING);
    }

    /** Gone, unless everybody got out on the way: then they are here, and it is as well. */
    private void leave(ServerLevel level) {
        if (this.arrived) {
            level.removeBlock(this.worldPosition, false);
        } else {
            this.tank.fill(new FluidStack(ModFluids.ROCKET_FUEL.source, this.tank.getCapacity()), IFluidHandler.FluidAction.EXECUTE);
            enter(Phase.ON_THE_PAD);
        }
    }

    @Override
    public boolean arrive(ServerPlayer player) {
        ServerLevel level = this.home == null ? null : player.server.getLevel(this.home.dimension());
        if (level != null && level.getBlockEntity(this.home.pos()) instanceof MissionControlBlockEntity control) {
            control.comeHome();
        }
        this.arrived = true;
        Moon.goHome(player, this.home);
        return true;
    }

    private void enter(Phase next) {
        this.phase = next;
        this.since = this.level.getGameTime();
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** As if so much time had passed. */
    void skip(int ticks) {
        this.since -= ticks;
    }

    private boolean hasPad() {
        return LandedRocketBlock.pad(this.rocket).status(this.level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
    }

    @Nullable
    private Component problem() {
        if (this.tank.getSpace() > 0) {
            return Component.translatable("message.rttc.moon.supplies", Component.translatable("message.rttc.moon.fuel", this.tank.getSpace()));
        }
        if (!hasPad()) {
            int width = LandedRocketBlock.width(this.rocket);
            return Component.translatable("message.rttc.moon.no_pad", width, width);
        }
        return this.level.canSeeSky(this.worldPosition.above()) ? null : Component.translatable("message.rttc.moon.no_sky");
    }

    @Override
    public Component describe() {
        if (this.phase == Phase.COUNTDOWN) {
            return Component.translatable("message.rttc.moon.countdown", (this.since + this.phase.ticks - this.level.getGameTime()) / 20);
        }
        Component problem = this.phase == Phase.ON_THE_PAD ? problem() : null;
        return problem != null ? problem : Component.translatable(this.phase == Phase.ON_THE_PAD ? "message.rttc.moon.ready" : "message.rttc.moon.rising");
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank).button("gui.rttc.panel.launch", this::launch).button("gui.rttc.panel.board", player -> {
            if (board(player.serverLevel(), player)) {
                player.closeContainer();
            }
        });
    }

    @Override
    public Rocket rocket() {
        return this.rocket;
    }

    @Override
    public Phase phase() {
        return this.phase;
    }

    @Override
    public long since() {
        return this.since;
    }

    /** It never leaves without anybody. */
    @Override
    public boolean crewed() {
        return true;
    }

    @Override
    public Planet planet() {
        Planet here = Planet.of(this.level);
        return here == null ? Planet.MOON : here;
    }

    @Override
    public float built() {
        return 1;
    }

    @Override
    public BlockPos pad() {
        return this.worldPosition.below();
    }

    @Override
    public Direction facing() {
        return Direction.NORTH;
    }

    @Override
    public int fire() {
        return LandedRocketBlock.width(this.rocket) / 2;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveLook(tag);
        tag.putBoolean("arrived", this.arrived);
        tag.put("fuel", this.tank.writeToNBT(registries, new CompoundTag()));
        if (this.home != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.home).ifSuccess(home -> tag.put("home", home));
        }
    }

    private void saveLook(CompoundTag tag) {
        tag.putInt("rocket", this.rocket.ordinal());
        tag.putInt("phase", this.phase.ordinal());
        tag.putLong("since", this.since);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.rocket = Rocket.bySize(tag.getInt("rocket"));
        this.tank.setCapacity(this.rocket.fuelHome());
        this.phase = Phase.values()[Mth.clamp(tag.getInt("phase"), 0, Phase.values().length - 1)];
        this.since = tag.getLong("since");
        this.arrived = tag.getBoolean("arrived");
        this.tank.readFromNBT(registries, tag.getCompound("fuel"));
        this.home = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("home")).result().orElse(null);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveLook(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
