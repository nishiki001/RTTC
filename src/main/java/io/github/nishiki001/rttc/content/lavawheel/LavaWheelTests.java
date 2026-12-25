package io.github.nishiki001.rttc.content.lavawheel;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LavaWheelTests {
    /** Above the roof of the Nether, where nothing is in the way. It faces east, with its back to the lava. */
    private static final BlockPos SHORE = new BlockPos(408, 160, 408);

    private LavaWheelTests() {}

    private static Stream<ChunkPos> chunks() {
        return ChunkPos.rangeClosed(new ChunkPos(SHORE), 2);
    }

    /** The place that it looks at, with its hub 3 blocks west of the block entity. */
    private static Iterable<BlockPos> sea(BlockPos at) {
        BlockPos hub = at.west(3);
        return BlockPos.betweenClosed(hub.offset(-2, -5, -5), hub.offset(2, -2, 5));
    }

    private static LavaWheelBlockEntity build(ServerLevel level, BlockPos at) {
        BlockPos hub = at.west(3);
        BlockPos.betweenClosed(hub.offset(-3, -6, -6), hub.offset(3, -2, 6)).forEach(pos -> level.setBlock(pos, Blocks.NETHERRACK.defaultBlockState(), Block.UPDATE_CLIENTS));
        sea(at).forEach(pos -> level.setBlock(pos, Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS));
        LavaWheelBlock.PATTERN.forEach(at, Direction.EAST, (pos, part) -> level.setBlockAndUpdate(pos, (part.block() == null ? Blocks.AIR : part.block().get()).defaultBlockState()));
        level.setBlockAndUpdate(at, ModBlocks.LAVA_WHEEL.get().defaultBlockState().setValue(FacingMachineBlock.FACING, Direction.EAST));
        level.setBlockAndUpdate(at.east(), ModBlocks.SHAFTS.get(KineticMaterial.STEEL).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        level.setBlockAndUpdate(at.east(2), ModBlocks.MILLSTONE.get().defaultBlockState());
        LavaWheelBlockEntity wheel = (LavaWheelBlockEntity) level.getBlockEntity(at);
        wheel.lookAtShape(level);
        wheel.lookAround(level);
        return wheel;
    }

    private static void remove(ServerLevel level, BlockPos at) {
        BlockPos.betweenClosed(at.offset(-6, -6, -6), at.offset(2, 5, 6)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_SUPPRESS_DROPS));
    }

    @GameTest(template = "empty", batch = "lava_wheel", timeoutTicks = 60000)
    public static void lavaSeaTurnsAWheel(GameTestHelper h) {
        ServerLevel nether = h.getLevel().getServer().getLevel(Level.NETHER);
        chunks().forEach(c -> nether.setChunkForced(c.x, c.z, true));
        LavaWheelBlockEntity[] wheel = {null};
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks().allMatch(c -> nether.isPositionEntityTicking(c.getMiddleBlockPosition(100))), "loads"))
                .thenExecute(() -> {
                    wheel[0] = build(nether, SHORE);
                    h.assertTrue(wheel[0].isWhole() && wheel[0].supply() == LavaWheelBlockEntity.POWER && wheel[0].problem() == null, "should run: " + wheel[0].supply() + ", " + wheel[0].problem());
                })
                .thenWaitUntil(() -> h.assertTrue(nether.getBlockState(SHORE.east()).getValue(KineticPart.TURNING), "turns its shaft"))
                .thenExecute(() -> {
                    BlockPos under = wheel[0].hub().below(4);
                    nether.setBlock(under, Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_CLIENTS);
                    wheel[0].lookAround(nether);
                    h.assertTrue(wheel[0].supply() == 0 && wheel[0].problem() != null, "a stone in its way");
                    nether.setBlock(under, Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS);
                    wheel[0].lookAround(nether);
                    h.assertTrue(wheel[0].supply() > 0, "free again");
                    int left = LavaWheelBlockEntity.LAVA - 1;
                    for (BlockPos pos : sea(SHORE)) {
                        if (left-- <= 0) {
                            nether.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                        }
                    }
                    wheel[0].lookAround(nether);
                    h.assertTrue(wheel[0].supply() == 0 && wheel[0].problem() != null, "too little lava");
                    remove(nether, SHORE);
                    chunks().forEach(c -> nether.setChunkForced(c.x, c.z, false));
                })
                .thenSucceed();
    }

    @GameTest(template = "empty", batch = "lava_wheel_home")
    public static void lavaIsTooThickAtHome(GameTestHelper h) {
        BlockPos at = h.absolutePos(new BlockPos(3, 40, 3));
        LavaWheelBlockEntity wheel = build(h.getLevel(), at);
        boolean stands = wheel.isWhole() && wheel.supply() == 0 && wheel.problem() != null;
        remove(h.getLevel(), at);
        h.assertTrue(stands, "whole, and stands still");
        h.succeed();
    }
}
