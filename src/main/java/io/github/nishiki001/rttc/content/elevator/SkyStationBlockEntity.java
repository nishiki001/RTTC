package io.github.nishiki001.rttc.content.elevator;

import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.content.moon.Moon;
import io.github.nishiki001.rttc.content.teleport.Linkable;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/** Looks around once a second. What it sends and what it has got wait in slots of its own, and what is on the way in a {@link SkyLanes.Lane}. */
public abstract class SkyStationBlockEntity extends BlockEntity implements Panelled, HatchedMultiblock, TerminalOwner, ElectricBlock.Ticking, Described, Linkable {
    /** Stacks that go at once, each way. */
    public static final int LOAD = 9;
    protected static final int SECOND = 20;
    /** Seconds in the tunnel until somebody is lifted, and until they are gone. */
    private static final int LIFT = 2, GO = 3;
    /** How far up in the tunnel somebody still counts. */
    private static final int REACH = 16;

    /** First what goes, then what has come. */
    final ItemStackHandler items = new ItemStackHandler(2 * LOAD) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    final RangedWrapper sending = new RangedWrapper(this.items, 0, LOAD), received = new RangedWrapper(this.items, LOAD, 2 * LOAD);
    private final IItemHandler inlet = new OneWay(this.sending, true), outlet = new OneWay(this.received, false);
    final EnergyStore energy;
    private int terminals;
    private final MultiblockWatch watch;
    protected boolean whole, sky;
    private int boarding;
    @Nullable
    private GlobalPos target;

    protected SkyStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, EnergyStore energy) {
        super(type, pos, state);
        this.energy = energy;
        this.watch = new MultiblockWatch(block().multiblock(), this::findTerminals);
    }

    private SkyStationBlock block() {
        return (SkyStationBlock) getBlockState().getBlock();
    }

    private void findTerminals() {
        this.terminals = 0;
        block().multiblock().forEach(this.worldPosition, getBlockState().getValue(SkyStationBlock.FACING), (pos, part) -> {
            if (part.optional() && this.level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            }
        });
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    /** Once a second while it is whole and sees the sky. Returns whether the tunnel is open. */
    protected abstract boolean run(ServerLevel level);

    protected final GlobalPos here() {
        return GlobalPos.of(this.level.dimension(), this.worldPosition);
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), SECOND) != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level;
        BlockState state = getBlockState();
        BlockPos middle = middle();
        look(level);
        boolean open = run(level);
        if (open) {
            board(level, middle);
        } else {
            this.boarding = 0;
        }
        if (this.whole && level.getBlockEntity(hatch(state.getValue(SkyStationBlock.FACING).getCounterClockWise())) instanceof ItemHatchBlockEntity hatch) {
            hatch.push(level, inventory -> ItemHatchBlockEntity.move(this.received, inventory, LOAD) > 0);
        }
        if (state.getValue(SkyStationBlock.LIT) != open) {
            level.setBlockAndUpdate(this.worldPosition, state.setValue(SkyStationBlock.LIT, open));
            level.playSound(null, middle, open ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 4, 0.5F);
        }
    }

    private BlockPos middle() {
        return block().middle(getBlockState(), this.worldPosition);
    }

    private void look(ServerLevel level) {
        BlockPos middle = middle();
        this.whole = this.watch.now(level, this.worldPosition, getBlockState().getValue(SkyStationBlock.FACING)) == MultiblockPattern.Status.FORMED;
        this.sky = this.whole && level.getHeight(Heightmap.Types.WORLD_SURFACE, middle.getX(), middle.getZ()) == middle.getY() + 1;
    }

    /** Whoever stands in the tunnel goes to the other end, all together and for the price of a load. They arrive beside it, so nobody goes back by accident. */
    private void board(ServerLevel level, BlockPos middle) {
        List<ServerPlayer> there = level.getEntitiesOfClass(ServerPlayer.class, new AABB(middle.above()).inflate(0.5, 0, 0.5).expandTowards(0, REACH, 0),
                player -> player.isAlive() && !player.isSpectator());
        if (there.isEmpty()) {
            this.boarding = 0;
            return;
        }
        SkyStationBlockEntity other = otherEnd(level);
        SpaceElevatorBlockEntity tower = this instanceof SpaceElevatorBlockEntity here ? here : other instanceof SpaceElevatorBlockEntity far ? far : null;
        String problem = other == null ? "gone" : !other.whole || !other.sky ? "blocked" : tower == null || tower.energy.energy() < SpaceElevatorBlockEntity.CARRY ? "weak" : null;
        if (problem != null) {
            this.boarding = 0;
            there.forEach(player -> player.displayClientMessage(Component.translatable("message.rttc.sky_station." + problem), true));
            return;
        }
        this.boarding++;
        level.playSound(null, middle, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1, 0.6F + 0.2F * this.boarding);
        if (this.boarding < GO) {
            for (ServerPlayer player : there) {
                player.displayClientMessage(Component.translatable("message.rttc.sky_station." + (this == tower ? "up" : "down")), true);
                if (this.boarding == LIFT) {
                    player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, SECOND + 5, 9, false, false));
                    player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 5 * SECOND, 0, false, false)); // if it closes before they are gone
                }
            }
            return;
        }
        this.boarding = 0;
        tower.energy.use(SpaceElevatorBlockEntity.CARRY);
        tower.setChanged();
        flash(level);
        ServerLevel far = (ServerLevel) other.level;
        Vec3 to = Moon.spot(far, other.middle().relative(other.getBlockState().getValue(SkyStationBlock.FACING), other.block().radius - 1).above());
        for (ServerPlayer player : there) {
            player.removeEffect(MobEffects.LEVITATION);
            player.removeEffect(MobEffects.SLOW_FALLING);
            Moon.go(player, far, to);
        }
        other.flash(far);
    }

    /** Loads the place, as a portal does. Null if nothing there is linked with this one any more. */
    @Nullable
    private SkyStationBlockEntity otherEnd(ServerLevel level) {
        ServerLevel far = this.target == null ? null : level.getServer().getLevel(this.target.dimension());
        if (far == null || !(far.getBlockEntity(this.target.pos()) instanceof SkyStationBlockEntity other) || !here().equals(other.target)) {
            return null;
        }
        other.block().multiblock().load(far, other.worldPosition, other.getBlockState().getValue(SkyStationBlock.FACING));
        other.look(far);
        return other;
    }

    /** One sees and hears a load go or come. */
    protected void flash(ServerLevel level) {
        BlockPos middle = middle();
        level.playSound(null, middle, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.BLOCKS, 1.5F, 1.8F);
        level.sendParticles(ParticleTypes.END_ROD, middle.getX() + 0.5, middle.getY() + 3, middle.getZ() + 0.5, 60, 0.6, 2, 0.6, 0.15);
    }

    private BlockPos hatch(Direction side) {
        return middle().relative(side, block().radius);
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        Direction facing = getBlockState().getValue(SkyStationBlock.FACING);
        return hatch.equals(hatch(facing.getClockWise())) ? this.inlet : hatch.equals(hatch(facing.getCounterClockWise())) ? this.outlet : null;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    @Nullable
    @Override
    public GlobalPos target() {
        return this.target;
    }

    @Override
    public void setTarget(@Nullable GlobalPos target) {
        this.target = target;
        setChanged();
    }

    /** Its controller is gone. */
    void drop() {
        drop(this.items);
    }

    protected final void drop(IItemHandler items) {
        for (int slot = 0; slot < items.getSlots(); slot++) {
            Block.popResource(this.level, this.worldPosition, items.getStackInSlot(slot));
        }
    }

    @Override
    public void panel(Panel panel) {
        panel.energy(this.energy);
        for (int slot = 0; slot < LOAD; slot++) {
            panel.in(this.items, slot);
        }
        for (int slot = LOAD; slot < 2 * LOAD; slot++) {
            panel.out(this.items, slot);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        this.energy.save(tag);
        if (this.target != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.target).ifSuccess(pos -> tag.put("target", pos));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
        this.energy.load(tag);
        this.target = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("target")).result().orElse(null);
    }

    /** What pipes may do at a hatch. */
    private record OneWay(IItemHandler items, boolean in) implements IItemHandler {
        @Override
        public int getSlots() {
            return this.items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return this.items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return this.in ? this.items.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return this.in ? ItemStack.EMPTY : this.items.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return this.items.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return this.in && this.items.isItemValid(slot, stack);
        }
    }
}
