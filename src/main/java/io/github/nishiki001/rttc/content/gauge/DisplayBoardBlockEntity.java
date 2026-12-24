package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers what it saw last, for as long as the other block isn't loaded. */
public class DisplayBoardBlockEntity extends BlockEntity {
    /** Of {@link #percent()}. */
    public static final int NOTHING = -1;
    /** Of a letter with its flaps, in blocks, on a small board. The frame around it takes away some. */
    public static final float WIDE = 0.88F / 14, HIGH = 0.11F;
    private static final float FRAME = 0.119F;
    private static final String AWAY = "away";

    /** Where the other block is from here, or null for the one behind. */
    @Nullable
    private BlockPos away;
    private int percent = NOTHING;
    private String big = "--";
    private Block block = Blocks.AIR;
    private List<Reading.Line> list = List.of();
    @Nullable
    private WallBoardBlock.Size size;
    /** Only for the client: what it shows, and whether that is old. */
    public final Flaps flaps = new Flaps();
    private boolean news = true;

    public DisplayBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISPLAY_BOARD.get(), pos, state);
    }

    BlockPos target() {
        return this.away == null ? this.worldPosition.relative(getBlockState().getValue(HangingBlock.FACING).getOpposite()) : this.worldPosition.offset(this.away);
    }

    boolean isLinked() {
        return this.away != null;
    }

    void link(BlockPos target) {
        this.away = target.subtract(this.worldPosition);
        setChanged();
    }

    /** Null if it draws nothing. */
    @Nullable
    public WallBoardBlock.Size size() {
        return this.size;
    }

    /** How many times as large the letters are on a large board. */
    public static int scale(WallBoardBlock.Size size) {
        return Math.min(size.high(), (size.wide() + 1) / 2);
    }

    public static int columns(WallBoardBlock.Size size) {
        return (int) ((size.wide() - FRAME) / (WIDE * scale(size)));
    }

    /** Lines of letters. */
    public static int rows(WallBoardBlock.Size size) {
        return (int) ((size.high() - FRAME) / (HIGH * scale(size)));
    }

    /** Whether there is something new since the last time. */
    public boolean takeNews() {
        boolean news = this.news;
        this.news = false;
        return news;
    }

    public int percent() {
        return this.percent;
    }

    /** The big text: the percentage, if the block has nothing better. */
    public String big() {
        return this.big;
    }

    /** Shown instead of the number, unless it is empty. */
    public List<Reading.Line> list() {
        return this.list;
    }

    /** What is measured, for its name. */
    public Block block() {
        return this.block;
    }

    /** Keeps the last value while the other block isn't loaded. Returns whether it is the one that draws, and so has to look again. */
    boolean look(ServerLevel level) {
        WallBoardBlock.Size size = WallBoardBlock.size(level, this.worldPosition, getBlockState());
        boolean other = !Objects.equals(size, this.size);
        this.size = size;
        BlockPos target = target();
        if (size != null && BlockNetworks.loadedChunk(level, target) != null) {
            Reading reading = Reading.of(level, target);
            int percent = reading == null ? NOTHING : (int) Math.round(reading.part() * 100);
            String big = reading == null ? "--" : reading.big();
            Block block = level.getBlockState(target).getBlock();
            List<Reading.Line> list = reading == null ? List.of() : reading.list().subList(0, Math.min(rows(size) - 1, reading.list().size()));
            if (!list.equals(this.list) || percent != this.percent || !big.equals(this.big) || block != this.block) {
                this.percent = percent;
                this.big = big;
                this.block = block;
                this.list = list;
                setChanged();
                other = true;
            }
        }
        if (other) {
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        return size != null;
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        GlobalPos link = components.get(ModDataComponents.LINK);
        if (link != null) {
            this.away = link.pos().subtract(this.worldPosition);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.away != null) {
            tag.putLong(AWAY, this.away.asLong());
        }
        tag.putInt("percent", this.percent);
        tag.putString("big", this.big);
        tag.putString("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
        ListTag lines = new ListTag();
        for (Reading.Line line : this.list) {
            CompoundTag one = new CompoundTag();
            one.putString("left", line.left());
            one.putString("right", line.right());
            lines.add(one);
        }
        tag.put("list", lines);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("size")) { // from the server
            int[] size = tag.getIntArray("size");
            this.size = size.length == 2 ? new WallBoardBlock.Size(size[0], size[1]) : null;
            this.news = true;
        }
        this.away = tag.contains(AWAY) ? BlockPos.of(tag.getLong(AWAY)) : null;
        if (tag.contains("block")) {
            this.percent = tag.getInt("percent");
            this.big = tag.contains("big") ? tag.getString("big") : this.percent == NOTHING ? "--" : this.percent + "%";
            this.block = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(tag.getString("block")));
        }
        this.list = tag.getList("list", Tag.TAG_COMPOUND).stream().map(CompoundTag.class::cast).map(line -> new Reading.Line(line.getString("left"), line.getString("right"))).toList();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = saveCustomOnly(registries);
        tag.putIntArray("size", this.size == null ? new int[0] : new int[] {this.size.wide(), this.size.high()});
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
