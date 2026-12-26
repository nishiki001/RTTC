package io.github.nishiki001.rttc.content.dam;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.AlternatorBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class DamTests {
    private static final String EMPTY = "empty";
    /** The bearing. Its shaft comes out in the north, so the wheel is south of it. High above the other tests, because it is larger than their rooms. */
    private static final BlockPos AT = new BlockPos(3, 30, 1);
    /** The first block of water behind the grates, from the bearing with the dam in the east. */
    private static final BlockPos WATER = new BlockPos(6, 5, 2);

    private DamTests() {}

    /** A wheel with the dam in the east or, as its other size, in the west. */
    private static WaterTurbineBlockEntity wheel(GameTestHelper h, int size) {
        Direction front = size == 0 ? Direction.WEST : Direction.EAST;
        WaterTurbineBlock.SIZES.get(size).forEach(AT, front, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
        h.setBlock(AT, ModBlocks.WATER_TURBINE.get().defaultBlockState().setValue(WaterTurbineBlock.FACING, front));
        return h.getBlockEntity(AT);
    }

    /** A shaft of water, one block wide and so many high, in stone. */
    private static void lake(GameTestHelper h, int size, int high) {
        BlockPos middle = AT.offset(size == 0 ? WATER.getX() : -WATER.getX(), WATER.getY(), WATER.getZ());
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, -1, -1), middle.offset(1, 4, 1))) {
            boolean water = pos.getX() == middle.getX() && pos.getZ() == middle.getZ() && pos.getY() >= middle.getY() && pos.getY() < middle.getY() + high;
            if (pos.getY() > middle.getY() || pos.getX() != middle.getX() + (size == 0 ? -1 : 1)) { // where the grates are
                h.setBlock(pos, water ? Blocks.WATER : Blocks.STONE);
            }
        }
    }

    private static void remove(GameTestHelper h) {
        BlockPos.betweenClosed(AT.offset(-8, -5, 0), AT.offset(8, 10, 4)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
    }

    /** Every block counts by its height above the foot, 11 for the lowest that reaches the grates. */
    @GameTest(template = EMPTY, batch = "dam_left", timeoutTicks = 200)
    public static void wheelTurnsUnderALake(GameTestHelper h) {
        lake(h, 0, 4);
        WaterTurbineBlockEntity wheel = wheel(h, 0);
        int all = WaterTurbineBlockEntity.power(11 + 12 + 13 + 14);
        h.runAfterDelay(50, () -> {
            h.assertTrue(wheel.supply() == all && wheel.size() == 0 && wheel.problem() == null, "should make " + all + " Nm, not " + wheel.supply());
            h.assertTrue(WaterTurbineBlock.toShaft(h.getBlockState(AT), 0) == Direction.NORTH && !ModBlocks.WATER_TURBINE.get().connects(h.getBlockState(AT), Direction.WEST), "the shaft at its side, not at the front");
            KineticNetwork network = KineticNetworks.at(h.getLevel(), h.absolutePos(AT));
            h.assertTrue(network.speed() == 2 && h.getBlockState(AT).getValue(KineticPart.TURNING), "and turn at 2 rad/s");
            WaterTurbineBlockEntity loaded = new WaterTurbineBlockEntity(wheel.getBlockPos(), wheel.getBlockState());
            loaded.loadCustomOnly(wheel.saveCustomOnly(h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(loaded.supply() == all, "should still turn after loading");
            h.assertTrue(((TranslatableContents) loaded.details().getContents()).getArgs()[1].equals(4) && ((TranslatableContents) loaded.details().getContents()).getArgs()[3].equals("12.5"), "says how much water, and how high: " + loaded.details());
            h.setBlock(AT.offset(-3, 0, 2), Blocks.STONE);
            h.runAfterDelay(35, () -> {
                h.assertTrue(wheel.supply() == 0 && !wheel.isWhole() && !h.getBlockState(AT).getValue(KineticPart.TURNING), "stands still with something in its way");
                remove(h);
                h.succeed();
            });
        });
    }

    /** The mirror image is just as good. Without water it says so. */
    @GameTest(template = EMPTY, batch = "dam_right", timeoutTicks = 200)
    public static void wheelTurnsTheOtherWayRound(GameTestHelper h) {
        lake(h, 1, 0);
        WaterTurbineBlockEntity wheel = wheel(h, 1);
        h.runAfterDelay(25, () -> {
            h.assertTrue(wheel.isWhole() && wheel.size() == 1, "should know on which side the dam is");
            h.assertTrue(wheel.supply() == 0 && wheel.problem() != null, "nothing without water");
            lake(h, 1, 2);
            wheel.lookAround(h.getLevel());
            h.assertTrue(wheel.supply() == WaterTurbineBlockEntity.power(11 + 12) && wheel.problem() == null, "should have found the water, makes " + wheel.supply());
            remove(h);
            h.succeed();
        });
    }

    /** As much as an alternator takes, from the largest lake. */
    @GameTest(template = EMPTY)
    public static void largestLakeFillsAnAlternator(GameTestHelper h) {
        h.assertTrue(WaterTurbineBlockEntity.power(WaterRights.MOST * WaterRights.HIGHEST) == AlternatorBlockEntity.POWER, "should be exactly enough");
        h.succeed();
    }

    /** Each block of water works for one turbine only, and for another one when that is gone. */
    @GameTest(template = EMPTY)
    public static void turbinesShareALake(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(2, 1, 3, 4, 5, 5)) {
            h.setBlock(pos, pos.getX() == 3 && pos.getZ() == 4 && pos.getY() >= 2 && pos.getY() <= 4 ? Blocks.WATER : Blocks.STONE);
        }
        WaterRights rights = WaterRights.of(h.getLevel());
        BlockPos water = h.absolutePos(new BlockPos(3, 2, 4)), one = h.absolutePos(new BlockPos(3, 3, 1)), other = one.east();
        WaterRights.Lake all = new WaterRights.Lake(3, 6, true), nothing = new WaterRights.Lake(0, 0, true);
        h.runAfterDelay(2, () -> {
            h.assertTrue(rights.take(h.getLevel(), one, water.getY(), List.of(water)).equals(all), "the first takes all");
            h.assertTrue(rights.take(h.getLevel(), other, water.getY(), List.of(water)).equals(nothing), "nothing is left");
            h.assertTrue(rights.take(h.getLevel(), one, water.getY(), List.of(water)).equals(all), "it keeps what it has");
            rights.release(one);
            h.assertTrue(rights.take(h.getLevel(), other, water.getY(), List.of(water)).equals(all), "now the other one has it");
            h.assertTrue(rights.take(h.getLevel(), other, water.getY() + 1, List.of(water.above())).equals(new WaterRights.Lake(2, 3, true)), "only what is above it");
            rights.release(other);
            h.succeed();
        });
    }

    /** A lake that is large enough fills every turbine at it, also the last of many. */
    @GameTest(template = EMPTY, batch = "dam_many", timeoutTicks = 400)
    public static void manyTurbinesShareALake(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int turbines = 12;
        BlockPos from = h.absolutePos(new BlockPos(0, 60, 1200)), to = from.offset(35, 9, 35);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(from.offset(-1, 0, -1)), new ChunkPos(to.offset(1, 0, 1))).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(from, to).forEach(pos -> level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
                    WaterRights rights = new WaterRights();
                    List<Integer> blocks = new ArrayList<>();
                    for (int i = 0; i < turbines; i++) {
                        blocks.add(rights.take(level, from.below(5 + i), from.getY(), List.of(new BlockPos(from.getX(), to.getY(), from.getZ()))).blocks());
                    }
                    BlockPos.betweenClosed(from, to).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                    h.assertTrue(blocks.stream().allMatch(b -> b == WaterRights.MOST), "each should get " + WaterRights.MOST + ", not " + blocks);
                }).thenSucceed();
    }
}
