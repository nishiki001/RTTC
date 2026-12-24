package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.content.gauge.StationClockBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.network.BlockNetworks;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

/**
 * The blocks of a blueprint, each in a file of its own, like vanilla's maps. They are stored as seen by somebody who looks north: x goes to the right, y up
 * and z away from them. Only blocks that one gets for an item are in it, and of their states only what a player chooses when placing them: no grown
 * crops, full cauldrons or anything that is inside.
 */
final class Plan extends SavedData {
    private static final Set<String> KEPT = Set.of("facing", "axis", "half", "type", "hinge", "open", "face", "shape", "rotation", "delay", "mode", "inverted", "hanging", "part", "attachment",
            "orientation", "turned", "top", "time", "color", "aim", "note", "sound", "sends", "strength");
    private static final BlockState NOTHING = Blocks.AIR.defaultBlockState();

    final int width, height, depth;
    private final List<BlockState> palette;
    /** Numbers in the palette, bottom up. */
    private final int[] blocks;

    private Plan(int width, int height, int depth, List<BlockState> palette, int[] blocks) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.palette = palette;
        this.blocks = blocks;
    }

    /** Null if a part of it isn't loaded or there is nothing in it. The empty layers on top don't count. */
    @Nullable
    static Plan scan(ServerLevel level, BoundingBox area, Direction look) {
        boolean along = look.getAxis() == Direction.Axis.Z;
        int width = along ? area.getXSpan() : area.getZSpan(), depth = along ? area.getZSpan() : area.getXSpan(), height = 0;
        Rotation north = turn(look, Direction.NORTH);
        Map<BlockState, Integer> numbers = new HashMap<>();
        List<BlockState> palette = new ArrayList<>(List.of(NOTHING));
        numbers.put(NOTHING, 0);
        int[] blocks = new int[width * depth * area.getYSpan()];
        for (int i = 0; i < blocks.length; i++) {
            int y = i / (width * depth);
            BlockPos pos = at(area, look, i % width, y, i % (width * depth) / width);
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk == null) {
                return null;
            }
            BlockState state = plain(chunk.getBlockState(pos));
            if (!state.isAir()) {
                blocks[i] = numbers.computeIfAbsent(state.rotate(north), s -> {
                    palette.add(s);
                    return palette.size() - 1;
                });
                height = y + 1;
            }
        }
        return height == 0 ? null : new Plan(width, height, depth, palette, Arrays.copyOf(blocks, width * depth * height));
    }

    /** A whole multiblock with its controller in front, in its plainest form: what may be a hatch is a wall. */
    static Plan of(Block controller, MultiblockPattern pattern) {
        Map<BlockPos, BlockState> cells = new HashMap<>();
        BlockState front = controller.defaultBlockState();
        cells.put(BlockPos.ZERO, front.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? front.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH) : front);
        pattern.forEach(BlockPos.ZERO, Direction.SOUTH, (pos, part) -> {
            BlockState state = part.block() == null ? NOTHING : plain(part.block().get().defaultBlockState());
            if (!state.isAir()) {
                cells.put(pos.immutable(), state);
            }
        });
        BoundingBox area = BoundingBox.encapsulatingPositions(cells.keySet()).orElseThrow();
        List<BlockState> palette = new ArrayList<>(List.of(NOTHING));
        int width = area.getXSpan(), height = area.getYSpan(), depth = area.getZSpan();
        int[] blocks = new int[width * height * depth];
        for (int i = 0; i < blocks.length; i++) {
            BlockState state = cells.get(at(area, Direction.NORTH, i % width, i / (width * depth), i % (width * depth) / width));
            if (state != null) {
                if (!palette.contains(state)) {
                    palette.add(state);
                }
                blocks[i] = palette.indexOf(state);
            }
        }
        return new Plan(width, height, depth, palette, blocks);
    }

    /** Where a place of the plan is in an area, for somebody who looks at it this way. */
    static BlockPos at(BoundingBox area, Direction look, int x, int y, int z) {
        Direction right = look.getClockWise();
        int fromX = look.getStepX() + right.getStepX() > 0 ? area.minX() : area.maxX(), fromZ = look.getStepZ() + right.getStepZ() > 0 ? area.minZ() : area.maxZ();
        return new BlockPos(fromX + look.getStepX() * z + right.getStepX() * x, area.minY() + y, fromZ + look.getStepZ() * z + right.getStepZ() * x);
    }

    static Rotation turn(Direction from, Direction to) {
        for (Rotation rotation : Rotation.values()) {
            if (rotation.rotate(from) == to) {
                return rotation;
            }
        }
        throw new IllegalArgumentException(from + " to " + to);
    }

    /** As it is when somebody has just placed it, or air if that isn't possible, as with bedrock. The second half of a door comes with the first. */
    private static BlockState plain(BlockState state) {
        if (!(state.getBlock().asItem() instanceof BlockItem item) || state.getBlock().defaultDestroyTime() < 0 || state.getOptionalValue(BlockStateProperties.DOUBLE_BLOCK_HALF).orElse(null) == DoubleBlockHalf.UPPER
                || state.getOptionalValue(BlockStateProperties.BED_PART).orElse(null) == BedPart.HEAD) {
            return NOTHING;
        }
        if (state.getBlock() instanceof MultifaceBlock || state.getBlock() instanceof VineBlock) {
            return NOTHING; // one item for each side of it
        }
        // the item of a full cauldron is an empty one
        BlockState plain = (item instanceof StandingAndWallBlockItem ? state.getBlock() : item.getBlock()).defaultBlockState();
        for (Property<?> property : state.getProperties()) {
            if (KEPT.contains(property.getName()) && property != StationClockBlock.PART) { // clocks find each other
                plain = copy(state, plain, property);
            }
        }
        // or leaves would fall off
        return plain.hasProperty(BlockStateProperties.PERSISTENT) ? plain.setValue(BlockStateProperties.PERSISTENT, true) : plain;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
        return to.hasProperty(property) ? to.setValue(property, from.getValue(property)) : to;
    }

    /** How many items a block costs. */
    static int cost(BlockState state) {
        return state.getOptionalValue(BlockStateProperties.SLAB_TYPE).orElse(null) == SlabType.DOUBLE ? 2 : 1;
    }

    int size() {
        return this.blocks.length;
    }

    BlockState block(int number) {
        return this.palette.get(this.blocks[number]);
    }

    /** The same building always gets the same one, so copying it again takes no more room. */
    String id() {
        return UUID.nameUUIDFromBytes((this.width + " " + this.height + " " + this.depth + this.palette + Arrays.toString(this.blocks)).getBytes(StandardCharsets.UTF_8)).toString();
    }

    /** Saves it. */
    Blueprint write(MinecraftServer server) {
        Map<Item, Integer> needs = new HashMap<>();
        for (int block : this.blocks) {
            if (block != 0) {
                BlockState state = this.palette.get(block);
                needs.merge(state.getBlock().asItem(), cost(state), Integer::sum);
            }
        }
        List<Blueprint.Need> list = needs.entrySet().stream().map(e -> new Blueprint.Need(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingInt(Blueprint.Need::count).reversed().thenComparing(need -> BuiltInRegistries.ITEM.getKey(need.item()))).toList();
        String id = id();
        setDirty();
        server.overworld().getDataStorage().set(file(id), this);
        return new Blueprint(id, this.width, this.height, this.depth, List.copyOf(list.subList(0, Math.min(Blueprint.LISTED, list.size()))), Math.max(0, list.size() - Blueprint.LISTED));
    }

    /** Null if this world doesn't have it. */
    @Nullable
    static Plan read(MinecraftServer server, Blueprint blueprint) {
        if (!Blueprint.isId(blueprint.id())) {
            return null; // from a client in creative mode
        }
        Plan plan = server.overworld().getDataStorage().get(new Factory<>(() -> {
            throw new IllegalStateException("A plan is never made here");
        }, Plan::load), file(blueprint.id()));
        return plan != null && plan.width == blueprint.width() && plan.height == blueprint.height() && plan.depth == blueprint.depth() ? plan : null;
    }

    private static String file(String id) {
        return "rttc_blueprint_" + id;
    }

    static Plan load(CompoundTag tag, HolderLookup.Provider registries) {
        List<BlockState> palette = new ArrayList<>();
        for (Tag state : tag.getList("palette", Tag.TAG_COMPOUND)) {
            palette.add(NbtUtils.readBlockState(registries.lookupOrThrow(Registries.BLOCK), (CompoundTag) state)); // air for blocks of mods that are gone
        }
        int width = tag.getInt("width"), height = tag.getInt("height"), depth = tag.getInt("depth");
        int[] blocks = tag.getIntArray("blocks");
        if (blocks.length != width * height * depth || Arrays.stream(blocks).anyMatch(block -> block < 0 || block >= palette.size())) {
            return new Plan(0, 0, 0, palette, new int[0]); // broken
        }
        return new Plan(width, height, depth, palette, blocks);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag states = new ListTag();
        this.palette.forEach(state -> states.add(NbtUtils.writeBlockState(state)));
        tag.put("palette", states);
        tag.putInt("width", this.width);
        tag.putInt("height", this.height);
        tag.putInt("depth", this.depth);
        tag.putIntArray("blocks", this.blocks);
        return tag;
    }
}
