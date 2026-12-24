package io.github.nishiki001.rttc.content.climate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Another climate for one place of 4 x 4 blocks: its biome, as vanilla's /fillbiome changes it, and the natural ground at the surface. What somebody has built or
 * planted stays, also when it is only just under the grass. Doing it again changes nothing.
 */
final class Terraforming {
    /** Caves further below the sea keep their biomes. */
    private static final int BELOW_SEA = 16;
    private static final int DEEP = 3, ROOM = 7;

    enum Change {
        NONE, GROUND, BIOME
    }

    /** How far from a mast, with a ragged edge that is the same every time. */
    record Reach(BlockPos mast, int blocks) {
        private static final int RAGGED = 4;

        /** For the middle of a place; x and z in quarts. */
        boolean contains(int x, int z) {
            return squared(QuartPos.toBlock(x) + 2, QuartPos.toBlock(z) + 2) <= this.blocks * this.blocks;
        }

        private boolean changes(int x, int z) {
            int far = this.blocks - Math.floorMod(Mth.getSeed(x, 0, z) >> 16, RAGGED);
            return squared(x, z) <= far * far;
        }

        private int squared(int x, int z) {
            return (x - this.mast.getX()) * (x - this.mast.getX()) + (z - this.mast.getZ()) * (z - this.mast.getZ());
        }

        /** The ring on the mast isn't the surface. */
        private BlockPos surface(ServerLevel level, int x, int z) {
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
            boolean under = Math.abs(x - this.mast.getX()) <= TerraformerBlock.RING && Math.abs(z - this.mast.getZ()) <= TerraformerBlock.RING;
            return new BlockPos(x, under ? Math.min(y, this.mast.getY() - 1) : y, z);
        }
    }

    private Terraforming() {}

    /** x and z in quarts. Clients have to be told about a new biome. */
    static Change turn(ServerLevel level, LevelChunk chunk, int x, int z, LandClimate climate, Reach reach) {
        int surface = QuartPos.fromBlock(chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, QuartPos.toBlock(x) + 2, QuartPos.toBlock(z) + 2));
        Holder<Biome> biome = climate.biome(level, x, surface, z);
        boolean turned = !chunk.getNoiseBiome(x, surface, z).equals(biome);
        if (turned) {
            int lowest = Math.min(surface, QuartPos.fromBlock(sea(level) - BELOW_SEA));
            chunk.fillBiomesFromNoise((qx, qy, qz, sampler) -> qx != x || qz != z || qy < lowest ? chunk.getNoiseBiome(qx, qy, qz)
                    : climate == LandClimate.ORIGINAL ? climate.biome(level, qx, qy, qz) : biome, level.getChunkSource().randomState().sampler());
            chunk.setUnsaved(true);
        }
        LandClimate.Ground ground = climate.ground(biome);
        boolean changed = false;
        for (int i = 0; ground != LandClimate.Ground.KEEP && i < 16; i++) {
            BlockPos pos = reach.surface(level, QuartPos.toBlock(x) + i % 4, QuartPos.toBlock(z) + i / 4);
            if (!reach.changes(pos.getX(), pos.getZ())) {
                continue;
            }
            changed |= change(level, pos, ground, biome.value());
            if (turned) {
                grow(level, pos, climate, level.random);
            }
        }
        if (turned) {
            plant(level, reach.surface(level, QuartPos.toBlock(x) + level.random.nextInt(4), QuartPos.toBlock(z) + level.random.nextInt(4)), climate, level.random);
        }
        return turned ? Change.BIOME : changed ? Change.GROUND : Change.NONE;
    }

    /** The level itself says 63 also where it is flat. */
    private static int sea(ServerLevel level) {
        return level.getChunkSource().getGenerator().getSeaLevel();
    }

    private static boolean change(ServerLevel level, BlockPos pos, LandClimate.Ground ground, Biome biome) {
        BlockState state = level.getBlockState(pos), above = level.getBlockState(pos.above());
        if (state.is(Blocks.WATER)) {
            return biome.shouldFreeze(level, pos, false) && level.setBlockAndUpdate(pos, Blocks.ICE.defaultBlockState());
        }
        if (state.is(Blocks.ICE)) {
            return !biome.coldEnoughToSnow(pos) && canMelt(level, pos) && level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        }
        if (!isNatural(state) || !above.isAir() && !isWeed(above)) { // what fell on rocks and roofs melts, too
            return above.is(Blocks.SNOW) && above.getValue(SnowLayerBlock.LAYERS) == 1 && !biome.coldEnoughToSnow(pos.above()) && level.removeBlock(pos.above(), false);
        }
        boolean changed = false;
        if (above.is(Blocks.SNOW) ? !biome.coldEnoughToSnow(pos.above()) : !above.isAir() && above.is(Blocks.DEAD_BUSH) != (ground == LandClimate.Ground.SAND)) { // each weed on its own ground
            changed = level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        changed |= ground == LandClimate.Ground.SAND ? sand(level, pos) : green(level, pos, state);
        if (biome.shouldSnow(level, pos.above())) {
            changed |= !above.is(Blocks.SNOW) && level.setBlockAndUpdate(pos.above(), Blocks.SNOW.defaultBlockState());
        }
        return changed;
    }

    /** From below, and never over a hole, so that nothing falls: earth stays there, which can become grass again. */
    private static boolean sand(ServerLevel level, BlockPos top) {
        int deep = 1;
        while (deep < DEEP && isNatural(level.getBlockState(top.below(deep)))) {
            deep++;
        }
        boolean changed = false;
        for (int i = deep - 1; i >= 0; i--) {
            BlockPos pos = top.below(i);
            BlockState state = level.getBlockState(pos);
            boolean holds = level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
            if (!state.is(Blocks.SAND) && (holds || state.is(Blocks.GRASS_BLOCK))) {
                changed |= level.setBlockAndUpdate(pos, (holds ? Blocks.SAND : Blocks.DIRT).defaultBlockState());
            }
        }
        return changed;
    }

    /** Beaches stay. */
    private static boolean green(ServerLevel level, BlockPos top, BlockState state) {
        if (state.is(Blocks.DIRT)) {
            return level.setBlockAndUpdate(top, Blocks.GRASS_BLOCK.defaultBlockState());
        }
        if (!state.is(Blocks.SAND) || top.getY() < sea(level)) {
            return false;
        }
        for (int i = 1; i < DEEP && level.getBlockState(top.below(i)).is(Blocks.SAND); i++) {
            level.setBlockAndUpdate(top.below(i), Blocks.DIRT.defaultBlockState());
        }
        return level.setBlockAndUpdate(top, Blocks.GRASS_BLOCK.defaultBlockState());
    }

    private static boolean isNatural(BlockState state) {
        return state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.DIRT) || state.is(Blocks.COARSE_DIRT) || state.is(Blocks.PODZOL) || state.is(Blocks.SAND);
    }

    private static boolean isWeed(BlockState state) {
        return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.FERN) || state.is(Blocks.DEAD_BUSH) || state.is(Blocks.SNOW);
    }

    /** Where the water has nowhere to go. */
    private static boolean canMelt(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            BlockPos next = pos.relative(side);
            BlockState state = level.getBlockState(next);
            if (side != Direction.UP && !state.is(Blocks.ICE) && !state.is(Blocks.WATER) && !state.isFaceSturdy(level, next, side.getOpposite())) {
                return false;
            }
        }
        return true;
    }

    private static void grow(ServerLevel level, BlockPos ground, LandClimate climate, RandomSource random) {
        int chance = random.nextInt(100);
        Block weed = switch (climate) {
            case MEADOW -> chance < 12 ? Blocks.SHORT_GRASS : chance < 13 ? Blocks.DANDELION : chance < 14 ? Blocks.POPPY : null;
            case FOREST -> chance < 6 ? Blocks.SHORT_GRASS : null;
            case JUNGLE -> chance < 14 ? Blocks.SHORT_GRASS : chance < 20 ? Blocks.FERN : null;
            case DESERT -> chance < 1 ? Blocks.DEAD_BUSH : null;
            default -> null;
        };
        if (weed != null) {
            put(level, ground, weed);
        }
    }

    /** One for each place at most, and only where it won't grow into something. */
    private static void plant(ServerLevel level, BlockPos ground, LandClimate climate, RandomSource random) {
        int chance = random.nextInt(100);
        Block plant = switch (climate) {
            case FOREST -> chance < 25 ? Blocks.OAK_SAPLING : chance < 35 ? Blocks.BIRCH_SAPLING : null;
            case JUNGLE -> chance < 35 ? Blocks.JUNGLE_SAPLING : null;
            case DESERT -> chance < 8 ? Blocks.CACTUS : null;
            default -> null;
        };
        if (plant == null) {
            return;
        }
        for (BlockPos pos : BlockPos.betweenClosed(ground.offset(-2, 1, -2), ground.offset(2, ROOM, 2))) {
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && !isWeed(state) && !(pos.getY() == ground.getY() + 1 && isNatural(state))) {
                return;
            }
        }
        put(level, ground, plant);
    }

    private static void put(ServerLevel level, BlockPos ground, Block plant) {
        BlockPos pos = ground.above();
        if (isNatural(level.getBlockState(ground)) && level.getBlockState(pos).isAir() && plant.defaultBlockState().canSurvive(level, pos)) {
            level.setBlockAndUpdate(pos, plant.defaultBlockState());
        }
    }
}
