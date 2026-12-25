package io.github.nishiki001.rttc.content.volcano;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * A cone with a lake of lava in its crater, a vent at the bottom of that, and a shaft down to a chamber full of lava. Written chunk by chunk, so everything about its shape
 * comes from its own seed. Ore gets into the stone inside it later, as anywhere.
 */
public class VolcanoPiece extends StructurePiece {
    static final int DEEP = 5, CHAMBER = 8;
    /** Of the radius: the lake, and how far the ground around it is black. Of the height: the lake's surface. */
    static final double LAKE = 0.2, AROUND = 1.2, FULL = 0.58;
    private static final double HEIGHT = 1.4, STEEPER = 1.5;
    private static final int STREAKS = 4, CRUST = 4, SHAFT = 2;
    /** The least rock between its chamber and the ground. */
    private static final int ROOF = 40;
    private static final float SULPHUR = 0.09F, SOIL = 0.45F;

    private final BlockPos middle;
    private final int radius, bottom;
    private final long seed;
    private final double[] streaks = new double[STREAKS];
    private final double bumps;

    public VolcanoPiece(BlockPos middle, int radius, int bottom, long seed) {
        super(ModWorldgen.VOLCANO_PIECE.get(), 0, box(middle, radius, bottom));
        this.middle = middle;
        this.radius = radius;
        this.bottom = bottom;
        this.seed = seed;
        RandomSource random = RandomSource.create(seed);
        for (int i = 0; i < STREAKS; i++) {
            this.streaks[i] = random.nextDouble() * 2 * Math.PI;
        }
        this.bumps = random.nextDouble() * Math.PI;
    }

    public VolcanoPiece(CompoundTag tag) {
        this(new BlockPos(tag.getInt("x"), tag.getInt("y"), tag.getInt("z")), tag.getInt("radius"), tag.getInt("bottom"), tag.getLong("seed"));
    }

    private static BoundingBox box(BlockPos middle, int radius, int bottom) {
        int wide = Mth.ceil(AROUND * radius);
        return new BoundingBox(middle.getX() - wide, bottom, middle.getZ() - wide, middle.getX() + wide, middle.getY() + Mth.ceil(HEIGHT * radius), middle.getZ() + wide);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("x", this.middle.getX());
        tag.putInt("y", this.middle.getY());
        tag.putInt("z", this.middle.getZ());
        tag.putInt("radius", this.radius);
        tag.putInt("bottom", this.bottom);
        tag.putLong("seed", this.seed);
    }

    int lake() {
        return this.middle.getY() + (int) (FULL * HEIGHT * this.radius);
    }

    BlockPos vent() {
        return this.middle.atY(lake() - DEEP - 1);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pos) {
        for (int x = Math.max(box.minX(), this.boundingBox.minX()); x <= Math.min(box.maxX(), this.boundingBox.maxX()); x++) {
            for (int z = Math.max(box.minZ(), this.boundingBox.minZ()); z <= Math.min(box.maxZ(), this.boundingBox.maxZ()); z++) {
                column(level, x, z, random);
            }
        }
    }

    private void column(WorldGenLevel level, int x, int z, RandomSource random) {
        int dx = x - this.middle.getX(), dz = z - this.middle.getZ();
        double angle = Math.atan2(dz, dx), blocks = Math.sqrt(dx * dx + dz * dz), far = blocks / this.radius * (1 + 0.07 * Math.sin(5 * angle + this.bumps));
        if (far > AROUND) {
            return;
        }
        BlockState stone = ModBlocks.VOLCANIC_STONE.get().defaultBlockState();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, 0, z);
        int ground = level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z), lake = lake();
        boolean wet = far < LAKE;
        int top = far >= 1 ? 0 : wet ? lake - DEEP : this.middle.getY() + (int) Math.round(HEIGHT * this.radius * Math.pow(1 - far, STEEPER));
        if (top <= ground) {
            if (!wet && random.nextDouble() < (AROUND - far) / (AROUND - 0.8)) {
                level.setBlock(pos.setY(ground - 1), stone, Block.UPDATE_CLIENTS); // it runs out into the land around it
            }
        } else {
            for (int y = ground - 1; y < top; y++) {
                level.setBlock(pos.setY(y), y < top - CRUST ? Blocks.STONE.defaultBlockState() : stone, Block.UPDATE_CLIENTS);
            }
            if (!wet) {
                level.setBlock(pos.setY(top - 1), surface(x, z, angle, far, random), Block.UPDATE_CLIENTS);
            }
        }
        if (wet) {
            for (int y = top; y < lake; y++) {
                level.setBlock(pos.setY(y), Blocks.LAVA.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
        }
        below(level, pos, blocks, stone);
    }

    private BlockState surface(int x, int z, double angle, double far, RandomSource random) {
        if (isStreak(angle, far)) {
            return Blocks.MAGMA_BLOCK.defaultBlockState();
        }
        if (far > SOIL && Math.sin(0.23 * x + this.bumps) * Math.sin(0.19 * z - this.bumps) > 0.45) {
            return ModBlocks.VOLCANIC_SOIL.get().defaultBlockState();
        }
        return random.nextFloat() < SULPHUR * (1 - far) * 2 ? ModBlocks.SULPHUR_CRUST.get().defaultBlockState() : ModBlocks.VOLCANIC_STONE.get().defaultBlockState();
    }

    /** They wind a little on their way down. */
    private boolean isStreak(double angle, double far) {
        for (double streak : this.streaks) {
            double off = Mth.wrapDegrees(Math.toDegrees(angle - streak - 0.25 * Math.sin(9 * far)));
            if (Math.abs(off) * far < 1.7 && far < 0.85) {
                return true;
            }
        }
        return false;
    }

    /** The shaft and the chamber, each with a wall, or caves would fill with lava. */
    private void below(WorldGenLevel level, BlockPos.MutableBlockPos pos, double blocks, BlockState stone) {
        if (blocks > CHAMBER + 1 || this.middle.getY() - this.bottom < ROOF + 2 * CHAMBER) {
            if (blocks == 0) {
                level.setBlock(pos.setY(vent().getY()), ModBlocks.VOLCANIC_VENT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            return;
        }
        int chamber = this.bottom + CHAMBER + 6;
        for (int y = chamber - CHAMBER - 1; y < lake() - DEEP; y++) {
            double from = y > chamber ? Math.min(blocks - SHAFT, Math.hypot(blocks, y - chamber) - CHAMBER) : Math.hypot(blocks, y - chamber) - CHAMBER;
            if (from <= 1) {
                level.setBlock(pos.setY(y), from <= 0 ? Blocks.LAVA.defaultBlockState() : stone, Block.UPDATE_CLIENTS);
            }
        }
        if (blocks == 0) {
            level.setBlock(pos.setY(vent().getY()), ModBlocks.VOLCANIC_VENT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        }
    }
}
