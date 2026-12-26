package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.network.BlockNetwork;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Parts that are connected. It only remembers places; power is added up from the machines, at most once a tick. It never loads
 * chunks. When anything about its shape changes it is thrown away and found again, see {@link KineticNetworks}.
 */
public final class KineticNetwork extends BlockNetwork {
    private final KineticNetworks owner;
    private final List<BlockPos> machines = new ArrayList<>();
    private int limit = Integer.MAX_VALUE;
    private int load; // of the parts that aren't machines

    private long updated = Long.MIN_VALUE;
    private int supply, demand, speed, shownSpeed;
    private double share;
    private boolean stuck, mismatched, turning, reversedX, reversedZ;
    private boolean shown; // whether the blocks have been told how they turn
    @Nullable
    private BlockPos weakest;
    private int weakestAt; // the supply it was chosen at

    KineticNetwork(KineticNetworks owner, ServerLevel level) {
        super(owner, level);
        this.owner = owner;
    }

    @Override
    protected boolean connects(BlockState part, Direction side) {
        return ((KineticPart) part.getBlock()).connects(part, side);
    }

    @Override
    protected List<BlockPos> farParts(BlockPos pos, BlockState part) {
        return ((KineticPart) part.getBlock()).farParts(pos, part, this::loadedState);
    }

    @Override
    protected void found(BlockPos pos, BlockState part) {
        this.limit = Math.min(this.limit, ((KineticPart) part.getBlock()).limit());
        this.load += ((KineticPart) part.getBlock()).load();
        if (part.getBlock() instanceof EntityBlock) {
            this.machines.add(pos);
        }
    }

    LongList parts() {
        return this.parts;
    }

    /** Machines call this while they work: whether everything turns. */
    public boolean isTurning() {
        update();
        return this.turning;
    }

    /** In rad/s: machines do this many ticks of work per tick. 0 while nothing turns. */
    public int speed() {
        return isTurning() ? this.speed : 0;
    }

    /** How fast the sources would turn it, in rad/s, even if it is stalled. 0 without a source, or if they disagree. */
    public int sourceSpeed() {
        update();
        return this.speed;
    }

    /** Whether the machines need more power than there is, so that nothing turns. */
    public boolean isStalled() {
        return this.supply > 0 && this.demand > this.supply;
    }

    public int supply() {
        return this.supply;
    }

    public int demand() {
        return this.demand;
    }

    /** Which part, from 0 to 1, the machines that are content with less get of what they {@link KineticMachine#takes take}. */
    public double share() {
        return this.share;
    }

    /** What the weakest part takes, in Nm. */
    public int limit() {
        return this.limit;
    }

    /** Whether there is power, but all of it cancels out. */
    public boolean isStuck() {
        return this.stuck;
    }

    /** Whether sources of different speeds push it, so that nothing turns. */
    public boolean isMismatched() {
        return this.mismatched;
    }

    /** Adds up the power, starts or stops the shafts, and strains them if it is too much. Sources call it now and then. */
    public void update() {
        long now = this.level.getGameTime();
        if (now == this.updated || !isValid()) {
            return;
        }
        this.updated = now;
        int made = 0, alongX = 0, alongZ = 0, needed = this.load, wanted = 0, speed = 0;
        boolean pushed = false, mismatched = false;
        for (BlockPos pos : this.machines) {
            LevelChunk chunk = KineticNetworks.loadedChunk(this.level, pos);
            if (chunk == null) { // on its way out, before the unload event
                drop();
                return;
            }
            if (chunk.getBlockEntity(pos) instanceof KineticMachine machine) {
                int power = machine.supply();
                int direction = power == 0 ? 0 : machine.direction();
                if (power > 0) {
                    pushed = true;
                    mismatched |= speed != 0 && speed != machine.speed();
                    speed = machine.speed();
                }
                if (direction == 0) {
                    made += power;
                } else if (chunk.getBlockState(pos).getValue(BlockStateProperties.HORIZONTAL_AXIS) == Direction.Axis.X) {
                    alongX += direction * power;
                } else {
                    alongZ += direction * power;
                }
                needed += machine.demand();
                wanted += machine.takes();
            }
        }
        made += Math.abs(alongX) + Math.abs(alongZ);
        this.supply = isTooLong() || mismatched ? 0 : made;
        int left = Math.clamp(this.supply - needed, 0, wanted);
        this.demand = needed + left;
        this.share = wanted == 0 ? 0 : (double) left / wanted;
        this.stuck = pushed && made == 0;
        this.mismatched = mismatched;
        this.speed = mismatched ? 0 : speed;
        show(this.supply > 0 && !isStalled(), alongX < 0, alongZ < 0);
        strain(now);
    }

    private void show(boolean turning, boolean reversedX, boolean reversedZ) {
        if (this.shown && this.turning == turning && (!turning || this.shownSpeed == this.speed && this.reversedX == reversedX && this.reversedZ == reversedZ)) {
            return;
        }
        this.shown = true;
        this.turning = turning;
        this.shownSpeed = this.speed;
        this.reversedX = reversedX;
        this.reversedZ = reversedZ;
        this.parts.forEach(p -> {
            BlockPos pos = BlockPos.of(p);
            BlockState state = loadedState(pos);
            if (state == null || !state.hasProperty(KineticPart.TURNING)) {
                return;
            }
            BlockState now = state.setValue(KineticPart.TURNING, turning);
            if (turning && state.hasProperty(KineticPart.REVERSED)) { // a stopped one stays as it was
                Direction.Axis axis = state.getValue(state.hasProperty(BlockStateProperties.AXIS) ? BlockStateProperties.AXIS : BlockStateProperties.HORIZONTAL_AXIS);
                now = now.setValue(KineticPart.REVERSED, axis == Direction.Axis.X && reversedX || axis == Direction.Axis.Z && reversedZ);
            }
            if (turning && state.hasProperty(KineticPart.SPEED)) {
                now = now.setValue(KineticPart.SPEED, this.speed);
            }
            if (now != state) {
                this.level.setBlock(pos, now, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        });
    }

    /** Too much power: the weakest part closest to a source creaks, then breaks. */
    private void strain(long now) {
        if (this.supply <= this.limit) {
            return;
        }
        if (this.weakest == null || this.weakestAt != this.supply) {
            this.weakest = weakest();
            this.weakestAt = this.supply;
        }
        BlockPos pos = this.weakest;
        BlockState state = pos == null ? null : loadedState(pos);
        if (state == null) {
            return;
        }
        switch (this.owner.strain(pos, now)) {
            case HOLDS -> {}
            case CREAKS -> {
                this.level.playSound(null, pos, SoundEvents.LADDER_STEP, SoundSource.BLOCKS, 1.0F, 0.5F);
                this.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                        8, 0.3, 0.3, 0.3, 0);
            }
            case BREAKS -> {
                this.level.playSound(null, pos, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.BLOCKS, 0.7F, 1.0F);
                this.level.destroyBlock(pos, false); // which also ends this network
            }
        }
    }

    /** The same one wherever the network was found from, so that its strain adds up. */
    @Nullable
    private BlockPos weakest() {
        List<BlockPos> sources = this.machines.stream()
                .filter(m -> this.level.getBlockEntity(m) instanceof KineticMachine machine && machine.supply() > 0).toList();
        BlockPos weakest = null;
        int closest = Integer.MAX_VALUE;
        for (int i = 0; i < this.parts.size(); i++) {
            BlockPos pos = BlockPos.of(this.parts.getLong(i));
            BlockState state = loadedState(pos);
            if (state != null && state.getBlock() instanceof KineticPart part && part.limit() == this.limit) {
                int distance = sources.stream().mapToInt(pos::distManhattan).min().orElse(0);
                if (distance < closest || distance == closest && pos.compareTo(weakest) < 0) {
                    closest = distance;
                    weakest = pos;
                }
            }
        }
        return weakest;
    }
}
