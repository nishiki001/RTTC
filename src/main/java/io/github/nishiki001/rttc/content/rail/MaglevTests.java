package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MaglevTests {
    private static final String EMPTY = "empty";
    /** The track: maglev up to END, then a curve, and a station at its other end. */
    private static final int END = 300, SOUTH = 6, CARTS = 4, HIGH = 60, STILL = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    /** In J, enough for the wheels, and not to glide. */
    private static final double LITTLE = 50_000;

    private MaglevTests() {}

    /** One line with a train on it, and what was seen while it drove. */
    private static final class Line {
        final GameTestHelper h;
        final ServerLevel level;
        final BlockPos start;
        final List<ChunkPos> chunks;
        final List<AbstractMinecart> train = new ArrayList<>();
        double fastest, longest;
        private Vec3 last;

        Line(GameTestHelper h, int z) {
            this.h = h;
            this.level = h.getLevel();
            this.start = h.absolutePos(new BlockPos(0, HIGH, z));
            this.chunks = ChunkPos.rangeClosed(new ChunkPos(this.start.offset(-16, 0, -16)), new ChunkPos(this.start.offset(END + 16, 0, SOUTH + 16))).toList();
            this.chunks.forEach(c -> this.level.setChunkForced(c.x, c.z, true));
        }

        void build(double joules, EntityType<? extends Locomotive> locomotive) {
            for (int x = 0; x < END; x++) {
                rail(this.start.east(x), ModBlocks.MAGLEV_RAIL.get().defaultBlockState().setValue(StraightRailBlock.SHAPE, RailShape.EAST_WEST));
            }
            rail(this.start.east(END), Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, RailShape.SOUTH_WEST));
            for (int z = 1; z <= SOUTH; z++) {
                rail(this.start.offset(END, 0, z), z == SOUTH ? ModBlocks.STATION_RAIL.get().defaultBlockState() : Blocks.RAIL.defaultBlockState());
            }
            for (int x : new int[] {CARTS * 2 + 2, 200}) {
                this.level.setBlock(this.start.east(x).below(), ModBlocks.MAGLEV_FEEDER.get().defaultBlockState(), STILL);
                feeder(x).energy.set(joules);
            }
            for (int i = 0; i < CARTS; i++) {
                AbstractMinecart cart = i == 0 ? locomotive.create(this.level) : EntityType.CHEST_MINECART.create(this.level);
                add(cart, 7.5 - 1.6 * i);
                this.train.add(cart);
            }
        }

        void add(AbstractMinecart cart, double x) {
            cart.setPos(Vec3.atLowerCornerOf(this.start).add(x, 0.0625, 0.5));
            this.level.addFreshEntity(cart);
        }

        MaglevFeederBlockEntity feeder(int x) {
            return (MaglevFeederBlockEntity) this.level.getBlockEntity(this.start.east(x).below());
        }

        private void rail(BlockPos pos, BlockState state) {
            this.level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), STILL);
            this.level.setBlock(pos, state, STILL);
        }

        void depart() {
            this.train.subList(1, CARTS).reversed().forEach(cart -> TrainTests.couple(this.h, cart));
            if (this.train.getFirst() instanceof DieselLocomotive diesel) {
                diesel.diesel.fill(new FluidStack(ModFluids.DIESEL.source, 1000), IFluidHandler.FluidAction.EXECUTE);
            } else {
                CompoundTag tag = new CompoundTag();
                tag.putDouble("energy", LITTLE);
                ((SuperconductingLocomotive) this.train.getFirst()).readAdditionalSaveData(tag);
            }
            ((Locomotive) this.train.getFirst()).start(-90);
        }

        void watch() {
            if (this.train.isEmpty()) {
                return;
            }
            Vec3 now = this.train.getFirst().position();
            this.fastest = this.last == null ? 0 : Math.max(this.fastest, now.distanceTo(this.last));
            this.last = now;
            this.longest = Math.max(this.longest, now.distanceTo(this.train.getLast().position()));
        }

        void clear() {
            this.train.forEach(AbstractMinecart::discard);
            for (BlockPos pos : BlockPos.betweenClosed(this.start.below(), this.start.offset(END, 0, SOUTH))) {
                this.level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL);
            }
            this.chunks.forEach(c -> this.level.setChunkForced(c.x, c.z, false));
        }
    }

    private static void run(GameTestHelper h, int z, double joules, EntityType<? extends Locomotive> locomotive, Consumer<Line> before, Consumer<Line> until) {
        Line line = new Line(h, z);
        h.onEachTick(line::watch);
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(line.chunks.stream().allMatch(c -> line.level.getChunkSource().getChunkNow(c.x, c.z) != null && line.level.areEntitiesLoaded(c.toLong())), "loads"))
                .thenExecute(() -> {
                    line.build(joules, locomotive);
                    before.accept(line);
                })
                .thenWaitUntil(() -> h.assertTrue(line.train.stream().allMatch(cart -> line.level.getEntity(cart.getUUID()) == cart), "all are there"))
                .thenExecute(line::depart)
                .thenWaitUntil(() -> until.accept(line))
                .thenExecute(line::clear)
                .thenSucceed();
    }

    private static void atStation(Line line) {
        BlockPos at = line.train.getFirst().blockPosition().subtract(line.start);
        line.h.assertTrue(at.equals(new BlockPos(END, 0, SOUTH)) && line.train.getFirst().getDeltaMovement().horizontalDistance() < 0.01, "should wait in the station, is at " + at);
    }

    /** Forty blocks a second, all carts stay together, and it is slow enough again for the curve and the station. */
    @GameTest(template = EMPTY, batch = "maglev", timeoutTicks = 8000)
    public static void maglevGlidesAndBrakes(GameTestHelper h) {
        run(h, 9000, MaglevFeederBlockEntity.CAPACITY, ModEntities.SUPERCONDUCTING_LOCOMOTIVE.get(), line -> {}, line -> {
            atStation(line);
            h.assertTrue(line.fastest > 1.95 && line.fastest < 2.05, "should do 2 blocks a tick, but did " + line.fastest);
            h.assertTrue(line.longest < 1.6 * (CARTS - 1) + 0.5, "should stay together, but was as long as " + line.longest);
            double used = 2 * MaglevFeederBlockEntity.CAPACITY - line.feeder(10).energy.energy() - line.feeder(200).energy.energy();
            double left = ((SuperconductingLocomotive) line.train.getFirst()).energy();
            h.assertTrue(left > SuperconductingLocomotive.CAPACITY / 2.0, "charged on the way, but has " + left + " J");
            double each = (LITTLE + used - left) / END;
            h.assertTrue(each > 500 && each < 1200, "400 blocks with a full charge, but used " + each + " J for each");
        });
    }

    /** Every other train drives there as on steel, and takes no power. */
    @GameTest(template = EMPTY, batch = "maglev_diesel", timeoutTicks = 8000)
    public static void othersDontGlide(GameTestHelper h) {
        run(h, 9300, MaglevFeederBlockEntity.CAPACITY, ModEntities.DIESEL_LOCOMOTIVE.get(), line -> {}, line -> {
            atStation(line);
            h.assertTrue(line.fastest < 1.01 && line.feeder(10).energy.energy() == MaglevFeederBlockEntity.CAPACITY, "should be as fast as on steel, but did " + line.fastest);
        });
    }

    /** Without power the track is no better than steel, and what is left is enough for the wheels. */
    @GameTest(template = EMPTY, batch = "maglev_no_power", timeoutTicks = 8000)
    public static void maglevNeedsPower(GameTestHelper h) {
        run(h, 9100, 0, ModEntities.SUPERCONDUCTING_LOCOMOTIVE.get(), line -> {}, line -> {
            atStation(line);
            h.assertTrue(line.fastest > 0.7 && line.fastest < 1.01, "should be as fast as on steel, but did " + line.fastest);
        });
    }

    /** It doesn't jump over a cart that somebody has left on the track. */
    @GameTest(template = EMPTY, batch = "maglev_blocked", timeoutTicks = 8000)
    public static void maglevStopsBehindCart(GameTestHelper h) {
        AbstractMinecart[] lost = new AbstractMinecart[1];
        int[] ticks = new int[1];
        run(h, 9200, MaglevFeederBlockEntity.CAPACITY, ModEntities.SUPERCONDUCTING_LOCOMOTIVE.get(), line -> line.add(lost[0] = EntityType.MINECART.create(h.getLevel()), 150), line -> {
            h.assertTrue(line.train.getFirst().getX() < lost[0].getX(), "should stay behind it");
            h.assertTrue(++ticks[0] > 400, "drives on");
            h.assertTrue(line.fastest > 1.5, "should have been fast before, but did " + line.fastest);
            lost[0].discard();
        });
    }
}
