package io.github.nishiki001.rttc.content.volcano;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The cone, its eruptions and its soil. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class VolcanoTests {
    private static final int RADIUS = 40, CHUNKS = 3;

    private VolcanoTests() {}

    private static BlockPos ground(GameTestHelper h, int z) {
        BlockPos far = h.absolutePos(BlockPos.ZERO).north(z);
        return new ChunkPos(far).getMiddleBlockPosition(h.getLevel().getMinBuildHeight() + 4);
    }

    private static VolcanoPiece build(ServerLevel level, BlockPos ground) {
        VolcanoPiece saved = new VolcanoPiece(ground, RADIUS, level.getMinBuildHeight(), 42);
        VolcanoPiece piece = new VolcanoPiece(saved.createTag(StructurePieceSerializationContext.fromLevel(level)));
        ChunkPos.rangeClosed(new ChunkPos(ground), CHUNKS).forEach(c -> {
            level.setChunkForced(c.x, c.z, true);
            piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), RandomSource.create(c.toLong()),
                    new BoundingBox(c.getMinBlockX(), level.getMinBuildHeight(), c.getMinBlockZ(), c.getMaxBlockX(), level.getMaxBuildHeight(), c.getMaxBlockZ()), c, ground);
        });
        return piece;
    }

    private static void leave(ServerLevel level, BlockPos ground) {
        ChunkPos.rangeClosed(new ChunkPos(ground), CHUNKS).forEach(c -> level.setChunkForced(c.x, c.z, false));
    }

    /** It stands, its lake is full, and an eruption only changes the cone: neither what somebody built on it nor the land around it. */
    @GameTest(template = "empty", batch = "volcano", timeoutTicks = 4000)
    public static void volcanoErupts(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos ground = ground(h, 19_000);
        VolcanoPiece piece = build(level, ground);
        BlockPos vent = piece.vent();
        h.assertTrue(level.getBlockState(vent).is(ModBlocks.VOLCANIC_VENT) && level.getBlockState(vent.above(VolcanoPiece.DEEP)).is(Blocks.LAVA), "a vent under a lake");
        h.assertTrue(piece.vent().above(VolcanoPiece.DEEP + 1).equals(VolcanicVentBlockEntity.opening(level, vent)), "open");
        int rim = level.getHeight(Heightmap.Types.WORLD_SURFACE, vent.getX() + (int) (0.24 * RADIUS), vent.getZ());
        h.assertTrue(rim > piece.lake() && rim > ground.getY() + 30, "higher than its lake: " + rim);
        Map<BlockPos, BlockState> before = new HashMap<>();
        int soil = 0, sulphur = 0;
        for (BlockPos pos : BlockPos.betweenClosed(ground.offset(-52, 0, -52), ground.offset(52, 0, 52))) {
            BlockPos top = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, pos).below();
            before.put(top, level.getBlockState(top));
            soil += level.getBlockState(top).is(ModBlocks.VOLCANIC_SOIL) ? 1 : 0;
            sulphur += level.getBlockState(top).is(ModBlocks.SULPHUR_CRUST) ? 1 : 0;
        }
        h.assertTrue(soil > 100 && sulphur > 40, soil + " soil, " + sulphur + " sulphur");
        BlockPos hut = level.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, ground.offset(20, 0, 0));
        for (BlockPos pos : BlockPos.betweenClosed(hut.offset(-4, 0, -4), hut.offset(4, 0, 4))) {
            level.setBlockAndUpdate(pos, Blocks.OAK_PLANKS.defaultBlockState());
        }
        VolcanicVentBlockEntity entity = (VolcanicVentBlockEntity) level.getBlockEntity(vent);
        entity.eruptAt(level.getGameTime() + 5);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(level.getBlockState(vent).getValue(VolcanicVentBlock.ERUPTING), "begins"))
                .thenWaitUntil(() -> h.assertFalse(level.getBlockState(vent).getValue(VolcanicVentBlock.ERUPTING), "ends")).thenIdle(200).thenExecute(() -> {
                    int changed = 0;
                    for (Map.Entry<BlockPos, BlockState> entry : before.entrySet()) {
                        BlockState now = level.getBlockState(entry.getKey());
                        if (now != entry.getValue()) {
                            changed++;
                            h.assertTrue(entry.getKey().atY(0).closerThan(ground.atY(0), RADIUS), "outside at " + entry.getKey().subtract(ground));
                        }
                    }
                    h.assertTrue(changed > 60, "only " + changed + " new blocks");
                    BlockPos.betweenClosed(hut.offset(-4, 0, -4), hut.offset(4, 0, 4)).forEach(pos -> h.assertTrue(level.getBlockState(pos).is(Blocks.OAK_PLANKS), "the hut stands"));
                    leave(level, ground);
                }).thenSucceed();
    }

    /** With something on the vent it stays quiet. */
    @GameTest(template = "empty")
    public static void ventCanBePlugged(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 3);
        h.setBlock(at, ModBlocks.VOLCANIC_VENT.get());
        h.setBlock(at.above(), Blocks.OBSIDIAN);
        ((VolcanicVentBlockEntity) h.getBlockEntity(at)).eruptAt(h.getLevel().getGameTime() + 2);
        h.onEachTick(() -> h.assertBlockProperty(at, VolcanicVentBlock.ERUPTING, false));
        h.runAfterDelay(30, h::succeed);
    }

    /** Always wet, nobody tramples it, and a block on top doesn't turn it to dirt. Vanilla's crops and ours take it for a field. */
    @GameTest(template = "empty")
    public static void soilStaysGood(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        Block soil = ModBlocks.VOLCANIC_SOIL.get();
        h.setBlock(at, soil);
        h.setBlock(at.above(), Blocks.WHEAT);
        BlockState state = h.getBlockState(at);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, at.east(3));
        soil.fallOn(h.getLevel(), state, h.absolutePos(at), pig, 10);
        for (int i = 0; i < 2000; i++) {
            state.randomTick(h.getLevel(), h.absolutePos(at), h.getLevel().random);
        }
        h.assertTrue(h.getBlockState(at).getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE, "wet");
        h.assertTrue(h.getBlockState(at.above()).getValue(CropBlock.AGE) == CropBlock.MAX_AGE, "the wheat grows");
        h.setBlock(at.above(), Blocks.STONE);
        h.runAfterDelay(5, () -> {
            h.assertBlockPresent(soil, at);
            h.succeed();
        });
    }
}
