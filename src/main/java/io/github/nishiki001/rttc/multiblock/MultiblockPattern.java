package io.github.nishiki001.rttc.multiblock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * The shape of a multiblock, declared once as a constant and shared by all machines of that kind:
 * <pre>{@code
 * MultiblockPattern.builder()
 *         .layer("AAA", "AAA", "ACA")   // bottom layer first; rows from back to front, as seen from the controller's front
 *         .layer(" A ", "A.A", " A ")
 *         .controller('C').block('A', ModBlocks.ADOBE_BRICKS).clear('.')   // a space is ignored
 *         .build();
 * }</pre>
 * The controller block does all the work; the other blocks stay ordinary blocks and don't know about it. Machines check
 * themselves with a {@link MultiblockWatch}, and tell players what is wrong with {@link MultiblockFeedback}. The
 * controller's block implements {@link MultiblockController}, which is all it takes to get a page in JEI.
 */
public final class MultiblockPattern {
    /** UNLOADED: some of it is in a chunk that isn't loaded, so nobody knows. Machines wait, they don't break. */
    public enum Status { FORMED, INCOMPLETE, UNLOADED }

    /** One place in the shape. {@code block} is null where the place must be clear (air, snow or plants); {@code instead} is as good, or null. */
    public record Part(@Nullable Supplier<? extends Block> block, @Nullable Supplier<? extends Block> instead) {
        boolean matches(BlockState state) {
            return this.block != null ? state.is(this.block.get()) || this.instead != null && state.is(this.instead.get()) : state.canBeReplaced() && state.getFluidState().isEmpty();
        }
    }

    public record Problem(BlockPos pos, Part part) {}

    private record Cell(int x, int y, int z, Part part) {}

    /** By {@link Direction#get2DDataValue}. */
    private final Cell[][] cells;
    private final int height;

    private MultiblockPattern(Cell[][] cells, int height) {
        this.cells = cells;
        this.height = height;
    }

    public int height() {
        return this.height;
    }

    /** Fast: stops at the first wrong block and builds no list. {@code facing} is where the controller's front points. */
    public Status status(Level level, BlockPos controller, Direction facing) {
        return scan(level, controller, facing, null);
    }

    /** Every wrong block, for telling a player. Places that aren't loaded are left out. */
    public List<Problem> problems(Level level, BlockPos controller, Direction facing) {
        List<Problem> problems = new ArrayList<>();
        scan(level, controller, facing, problems);
        return problems;
    }

    public void forEach(BlockPos controller, Direction facing, BiConsumer<BlockPos, Part> action) {
        for (Cell cell : this.cells[facing.get2DDataValue()]) {
            action.accept(controller.offset(cell.x, cell.y, cell.z), cell.part);
        }
    }

    /** Whether this place belongs to a solid part of the shape, other than the controller. Doesn't look at the level. */
    public boolean isWall(BlockPos controller, Direction facing, BlockPos pos) {
        for (Cell cell : this.cells[facing.get2DDataValue()]) {
            if (cell.part.block != null && pos.getX() == controller.getX() + cell.x && pos.getY() == controller.getY() + cell.y
                    && pos.getZ() == controller.getZ() + cell.z) {
                return true;
            }
        }
        return false;
    }

    /** How many of each block it takes besides the controller, in the order they appear from the bottom up. */
    public Map<Block, Integer> materials() {
        Map<Block, Integer> materials = new LinkedHashMap<>();
        for (Cell cell : this.cells[0]) {
            if (cell.part.block != null) {
                materials.merge(cell.part.block.get(), 1, Integer::sum);
            }
        }
        return materials;
    }

    /** Blocks that may take the place of some of the {@link #materials}. */
    public Set<Block> alternatives() {
        Set<Block> alternatives = new LinkedHashSet<>();
        for (Cell cell : this.cells[0]) {
            if (cell.part.instead != null) {
                alternatives.add(cell.part.instead.get());
            }
        }
        return alternatives;
    }

    private Status scan(Level level, BlockPos controller, Direction facing, @Nullable List<Problem> problems) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        LevelChunk chunk = null;
        Status status = Status.FORMED;
        for (Cell cell : this.cells[facing.get2DDataValue()]) {
            pos.setWithOffset(controller, cell.x, cell.y, cell.z);
            BlockState state;
            if (level.isOutsideBuildHeight(pos)) {
                state = Blocks.VOID_AIR.defaultBlockState();
            } else {
                int chunkX = SectionPos.blockToSectionCoord(pos.getX()), chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
                if (chunk == null || chunk.getPos().x != chunkX || chunk.getPos().z != chunkZ) {
                    chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ); // never loads a chunk
                }
                if (chunk == null) {
                    if (problems == null) {
                        return Status.UNLOADED;
                    }
                    status = Status.UNLOADED;
                    continue;
                }
                state = chunk.getBlockState(pos);
            }
            if (!cell.part.matches(state)) {
                if (problems == null) {
                    return Status.INCOMPLETE;
                }
                problems.add(new Problem(pos.immutable(), cell.part));
            }
        }
        return status;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** Mistakes in a pattern crash at startup, not in someone's world. */
    public static final class Builder {
        private final List<String[]> layers = new ArrayList<>();
        private final Map<Character, Part> parts = new HashMap<>();
        private char controller;

        private Builder() {}

        public Builder layer(String... rows) {
            this.layers.add(rows);
            return this;
        }

        public Builder controller(char symbol) {
            this.controller = symbol;
            return this;
        }

        public Builder block(char symbol, Supplier<? extends Block> block) {
            this.parts.put(symbol, new Part(block, null));
            return this;
        }

        /** A place for one block, where another one is just as good. */
        public Builder block(char symbol, Supplier<? extends Block> block, Supplier<? extends Block> instead) {
            this.parts.put(symbol, new Part(block, instead));
            return this;
        }

        public Builder clear(char symbol) {
            this.parts.put(symbol, new Part(null, null));
            return this;
        }

        public MultiblockPattern build() {
            int[] origin = null; // layer, row, column of the controller
            for (int y = 0; y < this.layers.size(); y++) {
                String[] rows = this.layers.get(y);
                for (int row = 0; row < rows.length; row++) {
                    if (rows.length != this.layers.getFirst().length || rows[row].length() != this.layers.getFirst()[0].length()) {
                        throw new IllegalStateException("Layer " + y + " has a different size");
                    }
                    for (int column = 0; column < rows[row].length(); column++) {
                        char symbol = rows[row].charAt(column);
                        if (symbol == this.controller) {
                            if (origin != null) {
                                throw new IllegalStateException("More than one controller");
                            }
                            origin = new int[] {y, row, column};
                        } else if (symbol != ' ' && !this.parts.containsKey(symbol)) {
                            throw new IllegalStateException("Unknown symbol '" + symbol + "'");
                        }
                    }
                }
            }
            if (origin == null) {
                throw new IllegalStateException("No controller");
            }
            Cell[][] cells = new Cell[4][];
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                cells[facing.get2DDataValue()] = cells(origin, facing);
            }
            return new MultiblockPattern(cells, this.layers.size());
        }

        private Cell[] cells(int[] origin, Direction facing) {
            Direction back = facing.getOpposite();
            Direction right = back.getClockWise(); // for someone looking at the front
            List<Cell> cells = new ArrayList<>();
            for (int y = 0; y < this.layers.size(); y++) {
                String[] rows = this.layers.get(y);
                for (int row = 0; row < rows.length; row++) {
                    for (int column = 0; column < rows[row].length(); column++) {
                        Part part = this.parts.get(rows[row].charAt(column));
                        if (part != null) {
                            int b = origin[1] - row, r = column - origin[2];
                            cells.add(new Cell(back.getStepX() * b + right.getStepX() * r, y - origin[0],
                                    back.getStepZ() * b + right.getStepZ() * r, part));
                        }
                    }
                }
            }
            return cells.toArray(Cell[]::new);
        }
    }
}
