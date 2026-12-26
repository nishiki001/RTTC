package io.github.nishiki001.rttc.content.climate;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** On an island of their own, far from the other tests. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TerraformerTests {
    private TerraformerTests() {}

    /** 4 x 4 blocks of meadow, four deep, with nothing below. Its north-west corner. Beside the rows of tests: the ones that come later would stand in its climate. */
    private static BlockPos island(GameTestHelper h, int far) {
        BlockPos at = h.absolutePos(BlockPos.ZERO).offset(-far, 80, 0);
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

    /** Over a cave the lowest of it stays earth, snow melts on rocks as well, and a lake freezes and melts without running out. */
    @GameTest(template = "empty", batch = "terraform_ground")
    public static void nothingFallsOrRunsOut(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos corner = island(h, 340), thin = corner.south(3), lake = corner.offset(1, 0, 1), edge = corner.east(3).south(), roof = corner.offset(3, 0, 3), rock = corner.east();
        level.setBlockAndUpdate(thin.below(2), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(lake, Blocks.WATER.defaultBlockState());
        level.setBlockAndUpdate(edge, Blocks.ICE.defaultBlockState()); // somebody's, with nothing beside it
        level.setBlockAndUpdate(roof.below(), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(rock, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(rock.above(), Blocks.SNOW.defaultBlockState());
        turn(level, corner, LandClimate.DESERT);
        is(h, thin, Blocks.SAND);
        is(h, thin.below(), Blocks.DIRT);
        is(h, roof, Blocks.DIRT);
        is(h, rock, Blocks.STONE);
        is(h, rock.above(), Blocks.AIR);
        h.assertTrue(turn(level, corner, LandClimate.DESERT) == Terraforming.Change.NONE, "nothing the second time");
        is(h, edge, Blocks.ICE);
        turn(level, corner, LandClimate.SNOW);
        is(h, lake, Blocks.ICE);
        turn(level, corner, LandClimate.MEADOW);
        is(h, roof, Blocks.GRASS_BLOCK);
        is(h, lake, Blocks.WATER);
        is(h, edge, Blocks.ICE);
        h.succeed();
    }

    /** Every block of the game on the grass beside a pond, in the ground, just under it and below everything, through all climates. */
    @GameTest(template = "empty", batch = "terraform_blocks", timeoutTicks = 400)
    public static void everythingBuiltStays(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos corner = island(h, 460);
        List<BlockPos> places = List.of(corner.offset(1, 1, 1), corner.offset(0, 0, 3), corner.offset(3, -1, 0), corner.offset(3, -4, 3));
        Set<Block> land = Set.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.SAND, Blocks.SHORT_GRASS, Blocks.FERN, Blocks.DEAD_BUSH, Blocks.SNOW, Blocks.WATER, Blocks.ICE);
        Set<String> wrong = new TreeSet<>();
        int tried = 0;
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            if (state.isAir() || land.contains(block) || block == Blocks.SUGAR_CANE || block instanceof MushroomBlock) { // cane has a test of its own, and daylight kills mushrooms
                continue;
            }
            for (BlockPos pos : BlockPos.betweenClosed(corner.offset(0, -4, 0), corner.offset(3, 9, 3))) {
                Block there = pos.getY() > corner.getY() || pos.getY() < corner.getY() - 3 ? Blocks.AIR : pos.getY() < corner.getY() ? Blocks.DIRT : Blocks.GRASS_BLOCK;
                level.setBlock(pos, there.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            level.setBlock(corner.offset(2, 0, 1), Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS);
            places.forEach(pos -> level.setBlock(pos, state, Block.UPDATE_CLIENTS));
            places.forEach(pos -> level.setBlock(pos, Block.updateFromNeighbourShapes(level.getBlockState(pos), level, pos), Block.UPDATE_CLIENTS)); // fences join up
            places.forEach(pos -> level.neighborChanged(pos, Blocks.AIR, pos)); // and what starts by itself is on
            List<BlockPos> stands = places.stream().filter(pos -> stands(level, pos, block)).toList();
            Map<BlockPos, BlockState> before = new HashMap<>();
            stands.forEach(pos -> before.put(pos, level.getBlockState(pos)));
            tried += stands.size();
            for (LandClimate climate : LandClimate.values()) {
                turn(level, corner, climate);
                for (BlockPos pos : stands) {
                    if (!stands(level, pos, block) || !level.getBlockState(pos).equals(before.get(pos))) {
                        wrong.add(BuiltInRegistries.BLOCK.getKey(block) + " " + pos.subtract(corner).toShortString() + " " + climate + ": " + level.getBlockState(pos));
                    }
                }
            }
        }
        for (BlockPos pos : BlockPos.betweenClosed(corner.offset(0, -4, 0), corner.offset(3, 9, 3))) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        h.assertTrue(tried > 3000, "has looked at only " + tried);
        h.assertTrue(wrong.isEmpty(), wrong.size() + " of " + tried + " are not left alone: " + wrong);
        h.succeed();
    }

    /** Vanilla's weather freezes a pond in the snow, too, and the cane beside it breaks. Not where there is light. */
    @GameTest(template = "empty", batch = "terraform_ground", timeoutTicks = 60000)
    public static void lightKeepsWaterForSugarCane(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos dark = island(h, 500), bright = island(h, 540);
        for (BlockPos corner : List.of(dark, bright)) {
            level.setBlockAndUpdate(corner.offset(2, 0, 1), Blocks.WATER.defaultBlockState());
            level.setBlockAndUpdate(corner.offset(1, 1, 1), Blocks.SUGAR_CANE.defaultBlockState());
        }
        level.setBlockAndUpdate(bright.offset(3, 1, 1), Blocks.TORCH.defaultBlockState());
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(level.getBrightness(LightLayer.BLOCK, bright.offset(2, 0, 1)) >= 10, "no light yet"))
                .thenExecute(() -> {
                    turn(level, dark, LandClimate.SNOW);
                    turn(level, bright, LandClimate.SNOW);
                    is(h, dark.offset(2, 0, 1), Blocks.ICE);
                    h.assertFalse(stands(level, dark.offset(1, 1, 1), Blocks.SUGAR_CANE), "breaks with its next tick");
                    is(h, bright.offset(2, 0, 1), Blocks.WATER);
                    h.assertTrue(stands(level, bright.offset(1, 1, 1), Blocks.SUGAR_CANE), "should stay by the light");
                })
                .thenSucceed();
    }

    private static boolean stands(ServerLevel level, BlockPos pos, Block block) {
        BlockState state = level.getBlockState(pos);
        return state.is(block) && state.canSurvive(level, pos) && Block.updateFromNeighbourShapes(state, level, pos).is(block);
    }

    /** All around it, once, with power through its terminal. Then it takes no more, also when it is told the same again. */
    @GameTest(template = "empty", batch = "terraformer", timeoutTicks = 4000)
    public static void terraformerGoesOverTheLand(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = new BlockPos(-380, 80, 3), controller = h.absolutePos(at), near = controller.south(12), far = controller.south(30);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(controller), 3).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        Holder<Biome> before = biome(level, far);
        TerraformerBlockEntity[] machine = new TerraformerBlockEntity[1];
        EnergyHatchBlockEntity[] terminal = new EnergyHatchBlockEntity[1];
        double[] left = new double[1];
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    BlockPos.betweenClosed(at.offset(-3, -1, -3), at.offset(3, -1, 4)).forEach(pos -> h.setBlock(pos, Blocks.GRASS_BLOCK));
                    ElectricTests.build(h, at, ModBlocks.TERRAFORMER.get());
                    h.setBlock(at.east(), ModBlocks.ENERGY_HATCH.get());
                    machine[0] = h.getBlockEntity(at);
                    terminal[0] = h.getBlockEntity(at.east());
                    machine[0].energy.add(machine[0].energy.capacity());
                    machine[0].turn(true);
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
                    h.assertTrue(machine[0].energyHatches() == 1 && machine[0].hatchStore() == machine[0].energy && terminal[0].superPort() != null, "its terminal should lead to it");
                    h.assertTrue(biome(level, near).is(Biomes.SNOWY_PLAINS), "should be snowy, not " + biome(level, near));
                    h.assertTrue(biome(level, far).equals(before), "too far away");
                    h.assertBlockPresent(Blocks.SNOW, at.offset(2, 0, 1));
                    machine[0].turn(true);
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
