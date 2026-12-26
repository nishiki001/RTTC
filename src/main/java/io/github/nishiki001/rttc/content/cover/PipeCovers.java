package io.github.nishiki001.rttc.content.cover;

import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.attachment.AttachmentSyncHandler;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/**
 * The covers on the pipes and cables of a chunk, each looking like some block. They hang on the chunk, because cables have no block entities. Never changed, but
 * replaced as a whole, so that any thread may read them.
 */
public record PipeCovers(Map<BlockPos, Map<Direction, Block>> all) {
    public static final PipeCovers NONE = new PipeCovers(Map.of());
    /** In pixels. */
    public static final int THICKNESS = 2;

    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);

    static {
        for (Direction side : Direction.values()) {
            int in = 16 - THICKNESS;
            SHAPES.put(side, Block.box(side == Direction.EAST ? in : 0, side == Direction.UP ? in : 0, side == Direction.SOUTH ? in : 0,
                    side == Direction.WEST ? THICKNESS : 16, side == Direction.DOWN ? THICKNESS : 16, side == Direction.NORTH ? THICKNESS : 16));
        }
    }

    /** Those of a chunk, none if it isn't loaded. */
    public static PipeCovers in(Level level, int chunkX, int chunkZ) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(chunkX, chunkZ);
        PipeCovers covers = chunk == null ? null : chunk.getExistingDataOrNull(ModAttachments.PIPE_COVERS);
        return covers == null ? NONE : covers;
    }

    /** What is on the block, by side. */
    public static Map<Direction, Block> at(BlockGetter getter, BlockPos pos) {
        return getter instanceof Level level ? in(level, SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ())).all.getOrDefault(pos, Map.of()) : Map.of();
    }

    public static boolean isClosed(BlockGetter level, BlockPos pos, Direction side) {
        return at(level, pos).containsKey(side);
    }

    public static VoxelShape shape(Map<Direction, Block> covers) {
        return Shapes.or(Shapes.empty(), covers.keySet().stream().map(SHAPES::get).toArray(VoxelShape[]::new));
    }

    /** Puts one there, or takes it off if it is null, and lets the pipe connect to what it can reach now. On the server. */
    static void set(Level level, BlockPos pos, Direction side, @Nullable Block cover) {
        Map<Direction, Block> covers = new EnumMap<>(Direction.class);
        covers.putAll(at(level, pos));
        if (cover == null) {
            covers.remove(side);
        } else {
            covers.put(side, cover);
        }
        put(level, pos, covers);
        level.invalidateCapabilities(pos); // nothing gets in through it
        level.setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(level.getBlockState(pos), level, pos));
    }

    /** Only what is on it, for a block that comes with its covers. */
    public static void put(Level level, BlockPos pos, Map<Direction, Block> covers) {
        LevelChunk chunk = level.getChunkAt(pos);
        Map<BlockPos, Map<Direction, Block>> all = new HashMap<>(in(level, chunk.getPos().x, chunk.getPos().z).all);
        if (covers.isEmpty()) {
            all.remove(pos);
        } else {
            all.put(pos.immutable(), Map.copyOf(covers));
        }
        chunk.setData(ModAttachments.PIPE_COVERS, all.isEmpty() ? NONE : new PipeCovers(all)); // never removed, or clients would not hear of it
    }

    /** Takes them all off, and says what they were. */
    public static Map<Direction, Block> take(Level level, BlockPos pos) {
        Map<Direction, Block> covers = at(level, pos);
        if (!covers.isEmpty()) {
            put(level, pos, Map.of());
        }
        return covers;
    }

    /** For a pipe that is gone. */
    public static void drop(Level level, BlockPos pos) {
        take(level, pos).values().forEach(cover -> Block.popResource(level, pos, CoverItem.of(cover)));
    }

    /** What has been removed from the game since is left out. */
    public static final IAttachmentSerializer<ListTag, PipeCovers> SERIALIZER = new IAttachmentSerializer<>() {
        @Override
        public PipeCovers read(IAttachmentHolder holder, ListTag list, HolderLookup.Provider registries) {
            Map<BlockPos, Map<Direction, Block>> all = new HashMap<>();
            for (Tag entry : list) {
                CompoundTag tag = (CompoundTag) entry;
                Map<Direction, Block> covers = new EnumMap<>(Direction.class);
                for (Direction side : Direction.values()) {
                    ResourceLocation id = ResourceLocation.tryParse(tag.getString(side.getName()));
                    if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
                        covers.put(side, BuiltInRegistries.BLOCK.get(id));
                    }
                }
                if (!covers.isEmpty()) {
                    all.put(BlockPos.of(tag.getLong("pos")), Map.copyOf(covers));
                }
            }
            return new PipeCovers(all);
        }

        @Nullable
        @Override
        public ListTag write(PipeCovers covers, HolderLookup.Provider registries) {
            ListTag list = new ListTag();
            covers.all.forEach((pos, sides) -> {
                CompoundTag tag = new CompoundTag();
                tag.putLong("pos", pos.asLong());
                sides.forEach((side, cover) -> tag.putString(side.getName(), BuiltInRegistries.BLOCK.getKey(cover).toString()));
                list.add(tag);
            });
            return list.isEmpty() ? null : list;
        }
    };

    /** Also has everything drawn again where something has changed. */
    public static final AttachmentSyncHandler<PipeCovers> SYNC = new AttachmentSyncHandler<>() {
        private static final StreamCodec<RegistryFriendlyByteBuf, Map<BlockPos, Map<Direction, Block>>> CODEC = ByteBufCodecs.map(HashMap::new, BlockPos.STREAM_CODEC,
                ByteBufCodecs.map(HashMap::new, Direction.STREAM_CODEC, ByteBufCodecs.registry(Registries.BLOCK)));

        @Override
        public void write(RegistryFriendlyByteBuf buffer, PipeCovers covers, boolean initialSync) {
            CODEC.encode(buffer, covers.all);
        }

        @Override
        public PipeCovers read(IAttachmentHolder holder, RegistryFriendlyByteBuf buffer, @Nullable PipeCovers before) {
            PipeCovers now = new PipeCovers(CODEC.decode(buffer));
            Map<BlockPos, Map<Direction, Block>> old = before == null ? Map.of() : before.all;
            Level level = ((LevelChunk) holder).getLevel();
            Stream.concat(old.keySet().stream(), now.all.keySet().stream()).distinct().filter(pos -> !old.getOrDefault(pos, Map.of()).equals(now.all.get(pos))).forEach(pos -> {
                BlockState state = level.getBlockState(pos);
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_IMMEDIATE);
            });
            return now;
        }
    };

    /** Whether the block there can have covers. */
    public static boolean fitOn(BlockState state) {
        return state.getBlock() instanceof PipeShapeBlock pipe && pipe.takesCovers();
    }
}
