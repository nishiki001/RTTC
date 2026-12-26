package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Collects rain, and gives water to the locomotives of a train that stands under its spout. */
public class WaterTowerBlockEntity extends BlockEntity implements ElectricBlock.Ticking, HatchedMultiblock, Panelled, Described {
    public static final int CAPACITY = 64 * FluidType.BUCKET_VOLUME;
    private static final int INTERVAL = 10;
    /** For each look: 2 buckets a second for a train, and 3 buckets of rain a minute. */
    static final int FLOW = FluidType.BUCKET_VOLUME, RAIN = 25;
    /** How many heights of the water clients are told about. */
    private static final int STEPS = 48;
    private static final int SPOUT_TICKS = 16;

    public final FluidTank tank = new SavedTank(this, CAPACITY, fluid -> fluid.is(Fluids.WATER));
    private boolean pours, rains;
    private int shown;
    /** On the client: since when the spout goes up or down. */
    private long spoutSince = Long.MIN_VALUE / 2;
    /** Also on the client, for what is only drawn on a whole one. */
    private final MultiblockWatch watch = new MultiblockWatch(WaterTowerBlock.PATTERN);

    public WaterTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATER_TOWER.get(), pos, state);
    }

    private Direction facing() {
        return getBlockState().getValue(WaterTowerBlock.FACING);
    }

    /** The place above the middle of the tank. */
    private BlockPos sky() {
        return this.worldPosition.relative(facing().getOpposite(), WaterTowerBlock.TO_MIDDLE).above(WaterTowerBlock.DEEP + 1);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if ((level.getGameTime() + (this.worldPosition.hashCode() & 0xFF)) % INTERVAL != 0) {
            return;
        }
        BlockPos rails = this.worldPosition.relative(facing(), WaterTowerBlock.TO_RAILS).below(WaterTowerBlock.HIGH);
        List<AbstractMinecart> train = this.tank.isEmpty() ? List.of() : Trains.standing(level, new AABB(rails).expandTowards(0, 1, 0));
        boolean rain = level.isRaining() && this.tank.getSpace() > 0 && level.isRainingAt(sky());
        boolean whole = (rain || !train.isEmpty()) && WaterTowerBlock.PATTERN.status(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        this.rains = whole && rain;
        if (this.rains) {
            collect();
        }
        boolean poured = whole && pour(train);
        int height = Mth.ceil((float) STEPS * this.tank.getFluidAmount() / CAPACITY);
        if (poured != this.pours) {
            level.playSound(null, this.worldPosition, poured ? SoundEvents.IRON_TRAPDOOR_OPEN : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 0.6F);
        }
        if (poured) {
            level.playSound(null, rails, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.6F, 0.7F);
        }
        if (poured != this.pours || height != this.shown) {
            this.pours = poured;
            this.shown = height;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** The rain of half a second. */
    void collect() {
        this.tank.fill(new FluidStack(Fluids.WATER, RAIN), IFluidHandler.FluidAction.EXECUTE);
    }

    /** Only into locomotives: a Tank Cart may be on its way to get something else. */
    private boolean pour(List<AbstractMinecart> train) {
        int left = FLOW;
        for (AbstractMinecart cart : train) {
            IFluidHandler boiler = left > 0 && cart instanceof Locomotive ? cart.getCapability(Capabilities.FluidHandler.ENTITY, null) : null;
            if (boiler != null) {
                left -= TankAccess.move(this.tank, boiler, left, false);
            }
        }
        return left < FLOW;
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.water_tower." + (this.pours ? "pours" : this.rains ? "rains" : this.tank.isEmpty() ? "empty" : "waits"));
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && WaterTowerBlock.PATTERN.isWall(this.worldPosition, facing(), hatch) ? this.tank : null;
    }

    /** On the client. */
    public boolean isWhole() {
        return this.watch.whileRunning(this.level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
    }

    /** On the client: from 0 to 1. */
    public float water() {
        return (float) this.shown / STEPS;
    }

    public boolean pours() {
        return this.pours;
    }

    /** On the client: how far the spout is down, from 0 to 1. */
    public float spout(float partialTick) {
        float done = Mth.clamp((this.level.getGameTime() - this.spoutSince + partialTick) / SPOUT_TICKS, 0, 1);
        return this.pours ? done : 1 - done;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("shown")) { // sent to a client
            boolean pours = tag.getBoolean("pours");
            if (pours != this.pours && this.level != null) {
                this.spoutSince = this.level.getGameTime();
            }
            this.pours = pours;
            this.shown = tag.getInt("shown");
            return;
        }
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("shown", Mth.ceil((float) STEPS * this.tank.getFluidAmount() / CAPACITY));
        tag.putBoolean("pours", this.pours);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.WOOD;
    }
}
