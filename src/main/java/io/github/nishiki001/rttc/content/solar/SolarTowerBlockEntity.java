package io.github.nishiki001.rttc.content.solar;

import io.github.nishiki001.rttc.content.comfort.HotTubBlock;
import io.github.nishiki001.rttc.content.electric.SolarPanelBlock;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import javax.annotation.Nullable;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Heat comes in from the mirrors and leaves as steam. What nobody needs yet stays in the hot salt of the tower, for the night. */
public class SolarTowerBlockEntity extends BlockEntity implements Panelled, HatchedMultiblock, ElectricBlock.Ticking, Described {
    /** How many mirrors it can use, and what each is worth in full sun, in mB of steam a second. */
    public static final int MOST_MIRRORS = 128, EACH = 25;
    /** Its pipes let no more through, in mB of steam a second: two turbines. */
    public static final int MOST_STEAM = MOST_MIRRORS * EACH;
    /** From the tower to a mirror, on each axis. */
    static final int NEAREST = 4, RANGE = 32;
    /** In mB of steam: a minute of full sun by itself, and five with a whole stack of salt. */
    static final int BARE_HEAT = 60 * MOST_STEAM, SALT_HEAT = 240 * MOST_STEAM / Item.DEFAULT_MAX_STACK_SIZE;
    private static final int SECOND = 20, LOOK = 5;
    private static final int WATER_CAPACITY = 8 * FluidType.BUCKET_VOLUME, STEAM_CAPACITY = 16 * FluidType.BUCKET_VOLUME;

    final SavedTank water = new SavedTank(this, WATER_CAPACITY, f -> f.is(FluidTags.WATER));
    final SavedTank steam = new SavedTank(this, STEAM_CAPACITY, f -> f.is(ModFluids.STEAM));
    private final IFluidHandler inlet = TankAccess.fillOnly(this.water), outlet = TankAccess.drainOnly(this.steam);
    /** It melts, keeps the heat and never gets less. */
    public final InputSlot salt = new InputSlot(this, stack -> stack.is(ModItems.SALT));
    int heat;
    /** How many mirrors shine at it, also on the client. */
    private int mirrors;
    /** In mB of steam in the last second. */
    private int made;
    private boolean whole, looked;

    public SolarTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SOLAR_TOWER.get(), pos, state);
    }

    public int mirrors() {
        return this.mirrors;
    }

    BlockPos receiver() {
        return SolarTowerBlock.middle(getBlockState(), this.worldPosition).above(SolarTowerBlock.RECEIVER_HEIGHT);
    }

    /** How much light comes in at the top, from 0 to 1. */
    public double glow() {
        return this.mirrors * sun() / MOST_MIRRORS;
    }

    private double sun() {
        return SolarPanelBlock.light(this.level, receiver().above(SolarTowerBlock.LID + 1 - SolarTowerBlock.RECEIVER_HEIGHT));
    }

    @Override
    public void serverTick() {
        int time = Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), LOOK * SECOND);
        if (time % SECOND != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level;
        BlockState state = getBlockState();
        if (time == 0 || !this.looked) {
            this.looked = true;
            this.whole = SolarTowerBlock.PATTERN.status(level, this.worldPosition, state.getValue(SolarTowerBlock.FACING)) == MultiblockPattern.Status.FORMED;
        }
        int before = this.mirrors;
        if (this.whole) {
            gather(level, time / SECOND);
        } else {
            letGo(level);
        }
        int light = this.mirrors == 0 ? 0 : (int) Math.round(this.mirrors * EACH * sun());
        this.made = this.whole ? boil(light) : 0;
        if (this.whole && !this.steam.isEmpty()) {
            Direction side = state.getValue(SolarTowerBlock.FACING).getClockWise();
            for (int way = -SolarTowerBlock.TO_MIDDLE; way <= SolarTowerBlock.TO_MIDDLE; way += 2 * SolarTowerBlock.TO_MIDDLE) {
                if (level.getBlockEntity(SolarTowerBlock.middle(state, this.worldPosition).relative(side, way)) instanceof FluidHatchBlockEntity hatch) {
                    hatch.push(level, this.steam);
                }
            }
        }
        boolean lit = light > 0;
        if (state.getValue(SolarTowerBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, state.setValue(SolarTowerBlock.LIT, lit));
        } else if (before != this.mirrors) {
            level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    /** Counts its mirrors, and looks at a fifth of them: whether they still see the sun and the tower, and whether there are new ones. */
    private void gather(ServerLevel level, int part) {
        int count = 0, room = MOST_MIRRORS - this.mirrors;
        for (BlockPos pos : level.getData(ModAttachments.HELIOSTATS)) {
            if (!isInRange(pos) || !(level.getBlockEntity(pos) instanceof HeliostatBlockEntity mirror)) {
                continue;
            }
            boolean mine = mirror.shinesAt(this.worldPosition);
            if (Math.floorMod(HashCommon.mix(pos.asLong()), LOOK) == part && (mine || room > 0 && mirror.isFree(level))) {
                boolean sees = sees(level, pos);
                if (sees != mine) {
                    mirror.follow(sees ? this : null);
                    room -= sees ? 1 : -1;
                }
                mine = sees;
            }
            count += mine ? 1 : 0;
        }
        this.mirrors = count;
    }

    private boolean isInRange(BlockPos pos) {
        BlockPos receiver = receiver();
        int far = Math.max(Math.abs(pos.getX() - receiver.getX()), Math.abs(pos.getZ() - receiver.getZ()));
        return far >= NEAREST && far <= RANGE && pos.getY() < receiver.getY() - 1;
    }

    /** Where a mirror shines: just in front of the side of the receiver that it sees. */
    public static Vec3 spot(BlockPos mirror, BlockPos receiver) {
        Vec3 out = new Vec3(mirror.getX() - receiver.getX(), 0, mirror.getZ() - receiver.getZ());
        return Vec3.atCenterOf(receiver).add(out.scale(1.55 / Math.max(Math.abs(out.x), Math.abs(out.z))));
    }

    private boolean sees(ServerLevel level, BlockPos pos) {
        BlockPos receiver = receiver();
        if (!level.canSeeSky(pos) || !level.hasChunksAt(pos, receiver)) {
            return false;
        }
        Vec3 top = Vec3.atBottomCenterOf(pos).add(0, HeliostatBlock.TOP, 0);
        return level.clip(new ClipContext(top, spot(pos, receiver), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    /** All its mirrors, for another tower. */
    void letGo(ServerLevel level) {
        if (this.mirrors > 0) {
            for (BlockPos pos : level.getData(ModAttachments.HELIOSTATS)) {
                if (isInRange(pos) && level.getBlockEntity(pos) instanceof HeliostatBlockEntity mirror && mirror.shinesAt(this.worldPosition)) {
                    mirror.follow(null);
                }
            }
            this.mirrors = 0;
        }
    }

    int mostHeat() {
        return BARE_HEAT + this.salt.stack().getCount() * SALT_HEAT;
    }

    /** A second of light goes in and a second of steam comes out. Returns how much. */
    private int boil(int light) {
        int before = this.heat;
        this.heat = Math.min(mostHeat(), this.heat + light);
        int water = Math.min(this.water.getFluidAmount(), Math.min(Math.min(this.heat, MOST_STEAM), this.steam.getSpace()) / ReactorBlockEntity.STEAM), steam = water * ReactorBlockEntity.STEAM;
        if (water > 0) {
            this.heat -= steam;
            this.water.drain(water, IFluidHandler.FluidAction.EXECUTE);
            this.steam.fill(new FluidStack(ModFluids.STEAM, steam), IFluidHandler.FluidAction.EXECUTE);
        }
        if (this.heat != before) {
            this.level.blockEntityChanged(this.worldPosition);
        }
        return steam;
    }

    @Override
    public Component describe() {
        String now = this.mirrors == 0 && this.heat < ReactorBlockEntity.STEAM ? "no_mirrors" : this.heat < ReactorBlockEntity.STEAM ? "dark"
                : this.water.isEmpty() ? "no_water" : this.steam.getSpace() < ReactorBlockEntity.STEAM ? "full" : getBlockState().getValue(SolarTowerBlock.LIT) ? "running" : "night";
        return Component.translatable("message.rttc.solar_tower." + now, this.mirrors, this.made);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        Direction facing = getBlockState().getValue(SolarTowerBlock.FACING);
        BlockPos middle = SolarTowerBlock.middle(getBlockState(), this.worldPosition);
        return hatch.equals(middle.relative(facing.getOpposite(), SolarTowerBlock.TO_MIDDLE)) ? this.inlet
                : hatch.equals(middle.relative(facing.getClockWise(), SolarTowerBlock.TO_MIDDLE)) || hatch.equals(middle.relative(facing.getCounterClockWise(), SolarTowerBlock.TO_MIDDLE)) ? this.outlet : null;
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.water);
        panel.gauge(Panel.Look.HEAT, () -> (double) this.heat / mostHeat(), () -> Component.translatable("gui.rttc.panel.heat", 100L * this.heat / mostHeat()));
        panel.tank(this.steam).in(this.salt, 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("water", this.water.writeToNBT(registries, new CompoundTag()));
        tag.put("steam", this.steam.writeToNBT(registries, new CompoundTag()));
        tag.put("salt", this.salt.serializeNBT(registries));
        tag.putInt("heat", this.heat);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.water.readFromNBT(registries, tag.getCompound("water"));
        this.steam.readFromNBT(registries, tag.getCompound("steam"));
        this.salt.deserializeNBT(registries, tag.getCompound("salt"));
        this.heat = tag.getInt("heat");
        this.mirrors = tag.getInt("mirrors"); // only in what the client gets
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("mirrors", this.mirrors);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
