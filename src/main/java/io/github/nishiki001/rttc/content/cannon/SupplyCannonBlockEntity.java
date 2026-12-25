package io.github.nishiki001.rttc.content.cannon;

import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import org.jetbrains.annotations.Nullable;

/** Fills up with energy for one shot, and keeps it until a flare calls or somebody shoots it to a place that they have chosen. It looks around only now and then, and before it shoots. */
public class SupplyCannonBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, TerminalOwner, Described {
    /** In J, for a shot. */
    public static final int SHOT = 15_000_000;
    /** The most it takes, in W. */
    public static final int WATTS = 1_000_000;
    public static final int LOAD = 9;
    /** In ticks, how long the flash of a shot is seen. */
    public static final int FLASH = 14;
    private static final int LOOK = 40, FIRED = 1;

    public final ItemStackHandler items = new ItemStackHandler(LOAD) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Pipes only bring something. */
    private final IItemHandler inlet = new RangedWrapper(this.items, 0, LOAD) {
        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }
    };
    private final MultiblockWatch watch = new MultiblockWatch(SupplyCannonBlock.PATTERN, this::findHatches);
    private boolean whole, sky;
    private int terminals;
    /** Where it shoots without a flare. */
    private int targetX, targetZ;
    /** On the client. */
    private long fired = Long.MIN_VALUE / 2;

    public SupplyCannonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SUPPLY_CANNON.get(), pos, state, new EnergyStore(SHOT, WATTS / 20.0));
        this.targetX = pos.getX();
        this.targetZ = pos.getZ();
    }

    private Direction facing() {
        return getBlockState().getValue(SupplyCannonBlock.FACING);
    }

    /** In its floor. */
    private BlockPos middle() {
        return this.worldPosition.relative(facing().getOpposite(), SupplyCannonBlock.RADIUS);
    }

    private void findHatches() {
        this.terminals = 0;
        ServerLevel level = (ServerLevel) this.level;
        SupplyCannonBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            } else if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
            }
        });
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), LOOK) != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) this.level;
        look(level);
        boolean ready = problem() == null;
        if (ready != getBlockState().getValue(SupplyCannonBlock.LIT)) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(SupplyCannonBlock.LIT, ready));
            level.playSound(null, middle(), ready ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1.5F, 0.6F);
        }
    }

    private void look(ServerLevel level) {
        BlockPos middle = middle();
        this.whole = this.watch.now(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        this.sky = this.whole && level.getHeight(Heightmap.Types.WORLD_SURFACE, middle.getX(), middle.getZ()) == middle.getY() + 1;
    }

    private boolean isEmpty() {
        for (int slot = 0; slot < LOAD; slot++) {
            if (!this.items.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** Why it can't shoot, as of the last look, or null. */
    @Nullable
    private String problem() {
        return !this.whole ? "incomplete" : !this.sky ? "no_sky" : isEmpty() ? "empty" : this.energy.energy() < SHOT ? this.terminals == 0 ? "no_terminal" : "charging" : null;
    }

    private Component message(String key) {
        return Component.translatable("message.rttc.supply_cannon." + key, (int) (100 * this.energy.energy() / SHOT));
    }

    /** Before a flare is lit, maybe far away: loads all that it stands in, and tells why it can't shoot now, or null. */
    @Nullable
    Component check() {
        ServerLevel level = (ServerLevel) this.level;
        SupplyCannonBlock.PATTERN.load(level, this.worldPosition, facing());
        look(level);
        String problem = problem();
        return problem == null ? null : message(problem);
    }

    /** All that is in it, into the pod. Only right after a {@link #check}. */
    void shoot(ItemStackHandler pod) {
        ServerLevel level = (ServerLevel) this.level;
        for (int slot = 0; slot < LOAD; slot++) {
            pod.setStackInSlot(slot, this.items.getStackInSlot(slot));
            this.items.setStackInSlot(slot, ItemStack.EMPTY);
        }
        this.energy.set(0);
        setChanged();
        BlockPos middle = middle();
        level.blockEvent(this.worldPosition, getBlockState().getBlock(), FIRED, 0);
        level.playSound(null, middle, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.BLOCKS, 8, 0.6F);
        level.playSound(null, middle, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST_FAR, SoundSource.BLOCKS, 8, 0.5F);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, middle.getX() + 0.5, middle.getY() + SupplyCannonBlock.MUZZLE + 0.5, middle.getZ() + 0.5, 40, 0.5, 0.3, 0.5, 0.05);
    }

    /** Not on itself, and not where the world has ended. */
    @Nullable
    private String targetProblem() {
        BlockPos middle = middle();
        return Math.max(Math.abs(this.targetX - middle.getX()), Math.abs(this.targetZ - middle.getZ())) <= SupplyCannonBlock.RADIUS + 1 ? "too_near"
                : !this.level.getWorldBorder().isWithinBounds(new BlockPos(this.targetX, 0, this.targetZ)) ? "too_far" : null;
    }

    /** To the chosen place, on top of whatever is there. That one chunk is loaded for it, or made, and if nobody is near it the pod is there at once. */
    void shootAtTarget(ServerPlayer player) {
        ServerLevel level = (ServerLevel) this.level;
        Component problem = check();
        if (problem == null && targetProblem() != null) {
            problem = message(targetProblem());
        }
        if (problem == null) {
            level.getChunk(this.targetX >> 4, this.targetZ >> 4);
            BlockPos top = new BlockPos(this.targetX, level.getHeight(Heightmap.Types.MOTION_BLOCKING, this.targetX, this.targetZ), this.targetZ);
            BlockPos pos = level.getBlockState(top).canBeReplaced() ? top : top.above(); // a rail, for example
            BlockState pod = ModBlocks.SUPPLY_POD.get().defaultBlockState().setValue(SupplyPodBlock.LANDED, !level.shouldTickBlocksAt(pos));
            if (level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).canBeReplaced() || !Digging.place(level, pos, pod, player)) {
                problem = message("blocked");
            } else if (level.getBlockEntity(pos) instanceof SupplyPodBlockEntity landing) {
                shoot(landing.items);
            }
        }
        player.displayClientMessage(problem != null ? problem : Component.translatable("message.rttc.supply_cannon.shot", this.targetX, this.targetZ), true);
        if (problem == null) {
            player.closeContainer(); // or they wouldn't see it
        }
    }

    @Override
    public boolean triggerEvent(int id, int value) {
        if (id != FIRED) {
            return super.triggerEvent(id, value);
        }
        this.fired = this.level.getGameTime();
        return true;
    }

    /** On the client: how long ago it shot, in ticks. */
    public float sinceShot(float partialTick) {
        return Math.min(this.level.getGameTime() - this.fired, 2 * FLASH) + partialTick;
    }

    @Override
    public Component describe() {
        String problem = problem();
        String target = problem == null ? targetProblem() : null;
        return message(problem != null ? problem : target != null ? target + ".hint" : "ready");
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        for (int slot = 0; slot < LOAD; slot++) {
            panel.in(this.items, slot);
        }
        panel.number("gui.rttc.supply_cannon.x", () -> this.targetX, x -> {
            this.targetX = x;
            setChanged();
        }).number("gui.rttc.supply_cannon.z", () -> this.targetZ, z -> {
            this.targetZ = z;
            setChanged();
        }).button("gui.rttc.supply_cannon.shoot", this::shootAtTarget);
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    @Override
    public double mostThroughTerminals() {
        return WATTS / 20.0;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && SupplyCannonBlock.PATTERN.isWall(this.worldPosition, facing(), hatch) ? this.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.putInt("target_x", this.targetX);
        tag.putInt("target_z", this.targetZ);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
        if (tag.contains("target_x")) {
            this.targetX = tag.getInt("target_x");
            this.targetZ = tag.getInt("target_z");
        }
    }
}
