package io.github.nishiki001.rttc.content.climate;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** On an island of their own, far from the other tests. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TerraformerTests {
    private TerraformerTests() {}

    /** 4 x 4 blocks of meadow, four deep, with nothing below. Its north-west corner. */
    private static BlockPos island(GameTestHelper h, int far) {
        BlockPos at = h.absolutePos(BlockPos.ZERO).offset(0, 80, far);
        BlockPos corner = new BlockPos(QuartPos.toBlock(QuartPos.fromBlock(at.getX())), at.getY(), QuartPos.toBlock(QuartPos.fromBlock(at.getZ())));
        for (BlockPos pos : BlockPos.betweenClosed(corner.offset(0, -3, 0), corner.offset(3, 0, 3))) {
            h.getLevel().setBlockAndUpdate(pos, (pos.getY() == corner.getY() ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState());
        }
        return corner;
    }

    private static Terraforming.Change turn(ServerLevel level, BlockPos corner, LandClimate climate) {
        return Terraforming.turn(level, level.getChunkAt(corner), QuartPos.fromBlock(corner.getX()), QuartPos.fromBlock(corner.getZ()), climate, new Terraforming.Reach(corner.west(20), 64));
    }

    /** Without the blur that the game puts on the borders between them. */
    private static Holder<Biome> biome(ServerLevel level, BlockPos pos) {
        return level.getNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()));
    }

    private static void is(GameTestHelper h, BlockPos pos, Block block) {
        BlockState state = h.getLevel().getBlockState(pos);
        h.assertTrue(state.is(block), "should be " + block + ", but is " + state);
    }

    /** What somebody has built stays, nothing falls, and the second time nothing happens. */
    @GameTest(template = "empty", batch = "terraform_ground")
    public static void changesOnlyNaturalGround(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos corner = island(h, 300), house = corner.east(), flower = corner.east(2), pipe = corner.east(3), open = corner.south(2);
        Holder<Biome> before = biome(level, corner);
        level.setBlockAndUpdate(house, Blocks.OAK_PLANKS.defaultBlockState());
        level.setBlockAndUpdate(flower.above(), Blocks.POPPY.defaultBlockState());
        level.setBlockAndUpdate(pipe.below(), Blocks.GLASS.defaultBlockState());
        h.assertTrue(turn(level, corner, LandClimate.DESERT) == Terraforming.Change.BIOME, "should change");
        h.assertTrue(biome(level, corner).is(Biomes.DESERT), "is " + biome(level, corner));
        is(h, open, Blocks.SAND);
        is(h, open.below(2), Blocks.SAND);
        is(h, open.below(3), Blocks.DIRT);
        is(h, house, Blocks.OAK_PLANKS);
        is(h, flower, Blocks.GRASS_BLOCK);
        is(h, flower.above(), Blocks.POPPY);
        is(h, pipe.below(), Blocks.GLASS);
        h.assertTrue(turn(level, corner, LandClimate.DESERT) == Terraforming.Change.NONE, "nothing the second time");

        level.setBlockAndUpdate(open.above(), Blocks.DEAD_BUSH.defaultBlockState()); // now and then one grows there, or a cactus
        turn(level, corner, LandClimate.SNOW);
        is(h, open, Blocks.GRASS_BLOCK);
        is(h, open.above(), Blocks.SNOW);
        h.assertTrue(turn(level, corner, LandClimate.SNOW) == Terraforming.Change.NONE, "nothing the second time");

        turn(level, corner, LandClimate.ORIGINAL);
        h.assertTrue(biome(level, corner).equals(before), "should be as it was, not " + biome(level, corner));
        h.assertFalse(level.getBlockState(open.above()).is(Blocks.SNOW), "the snow should be gone");
        h.succeed();
    }

    /** Over a cave the lowest of it is stone, and a lake freezes and melts without running out. */
    @GameTest(template = "empty", batch = "terraform_ground")
    public static void nothingFallsOrRunsOut(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos corner = island(h, 340), thin = corner.south(3), lake = corner.offset(1, 0, 1), edge = corner.east(3).south();
        level.setBlockAndUpdate(thin.below(2), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(lake, Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(edge, Blocks.ICE.defaultBlockState()); // somebody's, with nothing beside it
        turn(level, corner, LandClimate.DESERT);
        is(h, thin, Blocks.SAND);
        is(h, thin.below(), Blocks.SANDSTONE);
        is(h, edge, Blocks.ICE);
        turn(level, corner, LandClimate.SNOW);
        is(h, lake, Blocks.ICE);
        turn(level, corner, LandClimate.MEADOW);
        is(h, lake, Blocks.WATER);
        is(h, edge, Blocks.ICE);
        h.succeed();
    }

    /** All around it, once, with power through its terminal. Then it takes no more, also when it is told the same again. */
    @GameTest(template = "empty", batch = "terraformer", timeoutTicks = 4000)
    public static void terraformerGoesOverTheLand(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = new BlockPos(3, 80, 380), controller = h.absolutePos(at), near = controller.south(12), far = controller.south(30);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(controller), 3).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        Holder<Biome> before = biome(level, far);
        TerraformerBlockEntity[] machine = new TerraformerBlockEntity[1];
        BankTerminalBlockEntity[] terminal = new BankTerminalBlockEntity[1];
        double[] left = new double[1];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(at.offset(-3, -1, -3), at.offset(3, -1, 4)).forEach(pos -> h.setBlock(pos, Blocks.GRASS_BLOCK));
                    ElectricTests.build(h, at, ModBlocks.TERRAFORMER.get());
                    h.setBlock(at.east(), ModBlocks.BANK_TERMINAL.get());
                    machine[0] = h.getBlockEntity(at);
                    terminal[0] = h.getBlockEntity(at.east());
                    machine[0].energy.add(machine[0].energy.capacity());
                    machine[0].set(LandClimate.SNOW, 16);
                })
                .thenExecuteAfter(60, () -> h.assertTrue(machine[0].energy.energy() == machine[0].energy.capacity(), "not at once"))
                .thenWaitUntil(() -> h.assertBlockProperty(at, BlockStateProperties.LIT, true))
                .thenWaitUntil(() -> {
                    machine[0].energy.add(machine[0].energy.capacity() - machine[0].energy.energy());
                    h.assertTrue(machine[0].isFinished(), "should finish: " + machine[0].describe().getString());
                })
                .thenExecuteAfter(2, () -> {
                    h.assertBlockProperty(at, BlockStateProperties.LIT, false);
                    h.assertTrue(machine[0].terminals() == 1 && machine[0].terminalStore() == machine[0].energy && terminal[0].superPort() != null, "its terminal should lead to it");
                    h.assertTrue(biome(level, near).is(Biomes.SNOWY_PLAINS), "should be snowy, not " + biome(level, near));
                    h.assertTrue(biome(level, far).equals(before), "too far away");
                    h.assertBlockPresent(Blocks.SNOW, at.offset(2, 0, 1));
                    machine[0].set(LandClimate.SNOW, 16);
                    left[0] = machine[0].energy.energy();
                })
                .thenWaitUntil(() -> h.assertTrue(machine[0].isFinished(), "should finish again"))
                .thenExecute(() -> {
                    h.assertTrue(machine[0].energy.energy() == left[0], "costs nothing when nothing changes");
                    ServerSettings.TERRAFORMERS.set(false);
                    try {
                        machine[0].set(LandClimate.DESERT, 16);
                        h.assertTrue(machine[0].describe().getString().equals("Not allowed on this server"), machine[0].describe().getString());
                    } finally {
                        ServerSettings.TERRAFORMERS.set(true);
                    }
                    BlockPos.betweenClosed(at.offset(-3, -1, -3), at.offset(3, 7, 4)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                })
                .thenSucceed();
    }
}
