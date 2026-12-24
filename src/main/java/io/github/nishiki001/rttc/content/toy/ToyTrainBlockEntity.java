package io.github.nishiki001.rttc.content.toy;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A toy train. It never ticks: since when it drives and how far it was before is enough to know where it is. */
public class ToyTrainBlockEntity extends BlockEntity {
    public static final int CARS = 3;
    /** In blocks: from the middle of one car to the next, and of all of them. */
    public static final double SPACING = 0.5, LENGTH = CARS * SPACING;
    /** Blocks in a tick. */
    static final double SPEED = 0.07;
    private static final DyeColor FIRST = DyeColor.RED;
    /** Ticks after which the renderer looks at the rails again. */
    private static final int LOOKS = 20;

    private DyeColor colour = FIRST;
    private boolean running = true;
    private long since;
    private double before;

    // client only
    @Nullable
    private ToyLine line;
    private long looked;

    public ToyTrainBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOY_TRAIN.get(), pos, state);
    }

    static DyeColor colour(ItemStack stack) {
        return stack.getOrDefault(DataComponents.BASE_COLOR, FIRST);
    }

    ItemStack item() {
        ItemStack stack = ModItems.TOY_TRAIN.toStack();
        if (this.colour != FIRST) {
            stack.set(DataComponents.BASE_COLOR, this.colour);
        }
        return stack;
    }

    void begin(DyeColor colour) {
        this.since = this.level.getGameTime();
        paint(colour);
    }

    void paint(DyeColor colour) {
        this.colour = colour;
        changed();
    }

    void run(boolean run) {
        if (run != this.running) {
            this.before = driven(0);
            this.since = this.level.getGameTime();
            this.running = run;
            changed();
        }
    }

    private void changed() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    public DyeColor colour() {
        return this.colour;
    }

    /** In blocks, since it was put down. */
    public double driven(float partialTick) {
        return this.before + (this.running ? (this.level.getGameTime() - this.since + partialTick) * SPEED : 0);
    }

    /** For the renderer: remembered for a second. */
    @Nullable
    public ToyLine line() {
        long now = this.level.getGameTime();
        if (this.line == null || now - this.looked >= LOOKS || now < this.looked) {
            this.line = ToyLine.from(this.level, this.worldPosition);
            this.looked = now;
        }
        return this.line;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("colour", this.colour.getId());
        tag.putBoolean("running", this.running);
        tag.putLong("since", this.since);
        tag.putDouble("before", this.before);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.colour = DyeColor.byId(tag.getInt("colour"));
        this.running = tag.getBoolean("running");
        this.since = tag.getLong("since");
        this.before = tag.getDouble("before");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
