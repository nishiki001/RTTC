package io.github.nishiki001.rttc.content.storm;

import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.content.electric.WindingBlock;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockSizes;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Calls lightning onto its tip in a thunderstorm. What it brings has to be gone after {@link #BURST}, or it goes into the ground.
 */
public class LightningTowerBlockEntity extends ElectricBlockEntity implements Described {
    /** In J, for each size, before the coils take their part. */
    static final int[] STRIKE = {1_500_000, 5_000_000, 12_000_000};
    /** So many ticks a strike lasts. */
    public static final int BURST = 40;
    /** What ordinary cables can take out of it. */
    public static final int WATTS = 1_000_000;
    /** Seconds from one strike to the next, on average: with its tip at the height of the sea, and so many blocks above it. */
    static final int LOW = 45, HIGH = 25, HIGHEST = 200;
    private static final int SECOND = 20;

    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.HIGH, this.energy, true);
    /** Superconducting cables take all of it, as a pulse. */
    public final StorePort superPort = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.HIGH, this.energy, true, Double.MAX_VALUE) {
        /** Twice the average at first, and then less and less until the last tick takes the rest. */
        @Override
        public double available() {
            return super.available() * Math.min(1, 2.0 / Math.max(1, left));
        }
    };
    private final Outlets outlets = new Outlets(this);
    private final MultiblockSizes sizes = new MultiblockSizes(LightningTowerBlock.SIZES);
    private double coils; // the part of a strike that they keep
    private boolean standing;
    private int left; // ticks of the burst
    /** Seconds of thunderstorm until the next strike, or 0 if nobody has thrown the dice yet. */
    private int next;

    public LightningTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIGHTNING_TOWER.get(), pos, state, new EnergyStore(STRIKE[STRIKE.length - 1], WATTS / 20.0));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel server) {
            LightningTowers.of(server).add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel server) {
            LightningTowers.of(server).remove(this);
        }
    }

    /** Whether it is whole, which size, and which coils it has. */
    boolean look() {
        Direction facing = getBlockState().getValue(LightningTowerBlock.FACING);
        this.standing = this.sizes.look(this.level, this.worldPosition, facing) == MultiblockPattern.Status.FORMED;
        if (this.standing) {
            double[] sum = new double[2];
            this.sizes.pattern().forEach(this.worldPosition, facing, (pos, part) -> {
                if (this.level.getBlockState(pos).getBlock() instanceof WindingBlock coil) {
                    sum[0] += (double) coil.watts / WindingBlock.PERFECT;
                    sum[1]++;
                }
            });
            this.coils = sum[0] / sum[1];
        }
        return this.standing;
    }

    /** As of the last look. */
    boolean isStanding() {
        return this.standing;
    }

    int size() {
        return this.sizes.current();
    }

    /** The lightning rod at the top. */
    BlockPos tip() {
        return this.worldPosition.above(this.sizes.pattern().height() - 1);
    }

    /** Seconds between two strikes, on average. */
    static double interval(int aboveTheSea) {
        return Mth.clampedLerp(LOW, HIGH, (double) aboveTheSea / HIGHEST);
    }

    private double interval() {
        return interval(tip().getY() - this.level.getSeaLevel());
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (this.left > 0) {
            this.outlets.run();
            if (--this.left == 0) {
                this.energy.set(0);
            }
            level.blockEntityChanged(this.worldPosition);
        }
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), SECOND) == 0 && Planet.hasLightning(level) && problem() == null && isDue(level.random)) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            bolt.moveTo(Vec3.atBottomCenterOf(tip().above()));
            bolt.setVisualOnly(true); // the rod takes it, nothing burns
            level.addFreshEntity(bolt);
        }
    }

    /** Called once a second. For sure after a while, but nobody knows when. */
    boolean isDue(RandomSource random) {
        if (this.next <= 0) {
            this.next = Mth.nextInt(random, shortest(interval()), longest(interval()));
        }
        level.blockEntityChanged(this.worldPosition);
        return --this.next == 0;
    }

    static int shortest(double interval) {
        return (int) Math.round(interval / 2);
    }

    static int longest(double interval) {
        return (int) Math.round(interval * 1.5);
    }

    /** Something hit its tip. */
    void strike(ServerLevel level) {
        if (look()) {
            this.energy.add(STRIKE[size()] * this.coils);
            this.left = BURST;
            setChanged();
            FlashPayload.send(level, Vec3.atCenterOf(tip()), Vec3.atCenterOf(this.worldPosition), FlashPayload.Look.LIGHTNING);
        }
    }

    /** Why it draws no lightning, apart from the weather. */
    private String problem() {
        return !look() ? "incomplete" : !this.level.canSeeSky(tip().above()) ? "no_sky" : LightningTowers.of((ServerLevel) this.level).isInShadow(this) ? "shadow" : null;
    }

    @Override
    public Component describe() {
        String problem = problem();
        return problem != null ? Component.translatable("message.rttc.lightning_tower." + problem, LightningTowers.SHADOW)
                : Component.translatable("message.rttc.lightning_tower." + (Planet.hasLightning(this.level) ? "storm" : "calm"), shortest(interval()), longest(interval()),
                        String.format(Locale.ROOT, "%.1f", STRIKE[size()] * this.coils / 1_000_000));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.gauge(Panel.Look.SHAFT, () -> this.coils, () -> Component.translatable("gui.rttc.panel.coils", Math.round(100 * this.coils)));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("left", this.left);
        tag.putInt("next", this.next);
        tag.putInt("size", size());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.left = tag.getInt("left");
        this.next = tag.getInt("next");
        this.sizes.setCurrent(tag.getInt("size"));
    }
}
