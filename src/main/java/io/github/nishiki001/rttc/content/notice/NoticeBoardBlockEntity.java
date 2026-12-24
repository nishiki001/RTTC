package io.github.nishiki001.rttc.content.notice;

import io.github.nishiki001.rttc.machine.WallBoardBlock;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Clients only get the page that it shows, as a book can be long. */
public class NoticeBoardBlockEntity extends BlockEntity {
    /** How the renderer has laid out the text. */
    public record Layout(float scale, float wide, List<FormattedCharSequence> lines) {}

    private ItemStack book = ItemStack.EMPTY;
    private int page;
    private DyeColor colour = DyeColor.WHITE;
    /** Null if another one draws. */
    @Nullable
    private WallBoardBlock.Size size;
    /** Only on the client. */
    private Component text = Component.empty();
    /** Only on the client; null when it has to be made again. */
    @Nullable
    public Layout layout;

    public NoticeBoardBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.NOTICE_BOARD.get(), pos, state);
    }

    @Nullable
    public WallBoardBlock.Size size() {
        return this.size;
    }

    public DyeColor colour() {
        return this.colour;
    }

    public Component text() {
        return this.text;
    }

    ItemStack book() {
        return this.book;
    }

    int page() {
        return this.page;
    }

    void setSize(@Nullable WallBoardBlock.Size size) {
        if (!Objects.equals(size, this.size)) {
            this.size = size;
            changed();
        }
    }

    void setBook(ItemStack book) {
        this.book = book;
        this.page = 0;
        changed();
    }

    void setColour(DyeColor colour) {
        this.colour = colour;
        changed();
    }

    void turnPage() {
        this.page = (this.page + 1) % Math.max(1, pages().size());
        changed();
    }

    /** The other one was the first until now. */
    void takeOver(NoticeBoardBlockEntity other) {
        this.book = other.book;
        this.page = other.page;
        this.colour = other.colour;
        changed();
        other.setBook(ItemStack.EMPTY);
    }

    private List<Component> pages() {
        WrittenBookContent written = this.book.get(DataComponents.WRITTEN_BOOK_CONTENT);
        if (written != null) {
            return written.getPages(false);
        }
        WritableBookContent writable = this.book.get(DataComponents.WRITABLE_BOOK_CONTENT);
        return writable == null ? List.of() : writable.getPages(false).<Component>map(Component::literal).toList();
    }

    Component shown() {
        List<Component> pages = pages();
        return this.page < pages.size() ? pages.get(this.page) : Component.empty();
    }

    private void changed() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        look(tag);
        tag.putInt("page", this.page);
        if (!this.book.isEmpty()) {
            tag.put("book", this.book.save(registries));
        }
    }

    private void look(CompoundTag tag) {
        tag.putInt("colour", this.colour.getId());
        tag.putIntArray("size", this.size == null ? new int[0] : new int[] {this.size.wide(), this.size.high()});
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.colour = tag.contains("colour") ? DyeColor.byId(tag.getInt("colour")) : DyeColor.WHITE;
        int[] size = tag.getIntArray("size");
        this.size = size.length == 2 ? new WallBoardBlock.Size(size[0], size[1]) : null;
        this.page = tag.getInt("page");
        this.book = ItemStack.parseOptional(registries, tag.getCompound("book"));
        if (tag.contains("text")) {
            this.text = Objects.requireNonNullElse(Component.Serializer.fromJson(tag.getString("text"), registries), Component.empty());
            this.layout = null;
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        look(tag);
        tag.putString("text", Component.Serializer.toJson(shown(), registries));
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
