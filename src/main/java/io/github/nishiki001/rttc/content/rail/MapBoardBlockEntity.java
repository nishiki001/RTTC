package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.machine.WallBoardBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Knows the map if it is the one that draws it. The lines are sent when they change, the trains once a second, and nothing while nobody is near. */
public class MapBoardBlockEntity extends BlockEntity {
    /** How many cells fit on one board, each way. */
    public static final int CELLS = 24;
    private static final int NEAR = 48;
    /** Looks at the lines only every so many times. */
    private static final int RARELY = 10;

    /** Null for the one where it hangs. */
    @Nullable
    private ResourceKey<Level> shown;
    @Nullable
    private WallBoardBlock.Size size;
    private RailChart chart = RailChart.NONE;
    private List<RailChart.Moving> trains = List.of();
    private int looks;

    public MapBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAP_BOARD.get(), pos, state);
    }

    /** Null if it draws nothing. */
    @Nullable
    public WallBoardBlock.Size size() {
        return this.size;
    }

    public RailChart chart() {
        return this.chart;
    }

    public List<RailChart.Moving> trains() {
        return this.trains;
    }

    /** Whether it is the one that draws, and so has to look again. */
    boolean look(ServerLevel level) {
        WallBoardBlock.Size size = WallBoardBlock.size(level, this.worldPosition, getBlockState());
        boolean other = this.size == null ? size != null : !this.size.equals(size);
        this.size = size;
        if (size == null) {
            if (other) {
                this.chart = RailChart.NONE;
                this.trains = List.of();
                send(level);
            }
            return false;
        }
        if (!other && level.getNearestPlayer(this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), NEAR, player -> true) == null) {
            this.looks = 0;
            return true;
        }
        refresh(level, other);
        return true;
    }

    private void refresh(ServerLevel level, boolean other) {
        ServerLevel shown = shown(level);
        if (other || this.looks % RARELY == 0) {
            RailChart chart = RailChart.draw(shown, this.size.wide() * CELLS, this.size.high() * CELLS, this.worldPosition);
            if (other || !chart.equals(this.chart)) {
                this.chart = chart;
                this.trains = chart.trains(shown);
                send(level);
            }
        }
        this.looks++;
        List<RailChart.Moving> trains = this.chart.trains(shown);
        if (!trains.equals(this.trains)) {
            this.trains = trains;
            var packet = ClientboundBlockEntityDataPacket.create(this, (board, registries) -> withTrains(new CompoundTag()));
            level.getChunkSource().chunkMap.getPlayers(new ChunkPos(this.worldPosition), false).forEach(player -> player.connection.send(packet));
        }
    }

    private void send(ServerLevel level) {
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** The dimension on the map. */
    ServerLevel shown(ServerLevel here) {
        ServerLevel shown = this.shown == null ? null : here.getServer().getLevel(this.shown);
        return shown == null ? here : shown;
    }

    void turnPage(ServerLevel here) {
        if (this.size == null) {
            return; // it hasn't looked yet
        }
        ServerLevel shown = shown(here);
        List<ServerLevel> pages = StreamSupport.stream(here.getServer().getAllLevels().spliterator(), false)
                .filter(level -> level == here || level == shown || !Tracks.of(level).isEmpty() || !Stations.of(level).all().isEmpty()).toList();
        this.shown = pages.get((pages.indexOf(shown) + 1) % pages.size()).dimension();
        setChanged();
        refresh(here, true);
    }

    private CompoundTag withTrains(CompoundTag tag) {
        tag.put("trains", RailChart.Moving.CODEC.listOf().encodeStart(NbtOps.INSTANCE, this.trains).getOrThrow());
        return tag;
    }

    /** Only the choice of the dimension: the rest is drawn again within a second. */
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.shown != null) {
            tag.putString("shown", this.shown.location().toString());
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = withTrains(new CompoundTag());
        tag.putIntArray("size", this.size == null ? new int[0] : new int[] {this.size.wide(), this.size.high()});
        tag.put("chart", RailChart.CODEC.encodeStart(NbtOps.INSTANCE, this.chart).getOrThrow());
        return tag;
    }

    /** From the disk, or from the server: everything, or only the trains. */
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("shown")) {
            ResourceLocation id = ResourceLocation.tryParse(tag.getString("shown"));
            this.shown = id == null ? null : ResourceKey.create(Registries.DIMENSION, id);
        }
        if (tag.contains("trains")) {
            RailChart.Moving.CODEC.listOf().parse(NbtOps.INSTANCE, tag.get("trains")).ifSuccess(trains -> this.trains = trains);
        }
        if (tag.contains("size")) {
            int[] size = tag.getIntArray("size");
            this.size = size.length == 2 ? new WallBoardBlock.Size(size[0], size[1]) : null;
            RailChart.CODEC.parse(NbtOps.INSTANCE, tag.get("chart")).ifSuccess(chart -> this.chart = chart);
        }
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
