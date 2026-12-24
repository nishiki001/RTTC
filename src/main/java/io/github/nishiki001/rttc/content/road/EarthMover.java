package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.farming.Trees;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** One that takes away the ground in front of it, down to a level that it keeps, and fills holes with it. It takes only what is natural, and whole trees. */
public abstract class EarthMover extends WorkVehicle {
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);
    /** Degrees; whoever looks down further wants to go down. */
    private static final float DOWN = 40;

    /** Where the lowest blocks are that it takes, while its tool is down. */
    private int grade;
    private boolean full;
    /** Logs that turned out to belong to a building, since the tool went down; and whether this look has already asked about one. */
    private final LongSet built = new LongOpenHashSet();
    private boolean asked;

    protected EarthMover(EntityType<? extends EarthMover> type, Level level, int slots) {
        super(type, level, DyeColor.YELLOW, slots);
    }

    /** One look at everything that the tool reaches. */
    abstract void sweep(ServerLevel level, ServerPlayer driver);

    @Override
    final void work(ServerLevel level, ServerPlayer driver) {
        int floor = floor();
        if (floor < this.grade || floor > this.grade + 1) { // it has driven down or up something
            this.grade = floor;
        }
        boolean wasFull = this.full;
        this.full = false;
        this.asked = false;
        sweep(level, driver);
        if (this.full && !wasFull) {
            driver.displayClientMessage(Component.translatable("message.rttc.bulldozer.full"), true);
        }
    }

    protected final int grade() {
        return this.grade;
    }

    /** What it is called in its messages. */
    private String name() {
        return EntityType.getKey(getType()).getPath();
    }

    /** Whether the hold takes all of this. */
    protected boolean hasRoom(List<ItemStack> drops) {
        return drops.stream().allMatch(this.cargo::canAddItem);
    }

    @Override
    Component switchTool(ServerPlayer driver) {
        return Component.translatable("message.rttc." + name() + "." + lower(driver.getXRot() > DOWN));
    }

    /** Down to the floor, one block deeper, or up again. Returns which. */
    final String lower(boolean deeper) {
        int floor = floor();
        this.built.clear();
        playSound(SoundEvents.PISTON_EXTEND, 0.4F, 0.6F);
        if (!isDown()) {
            setDown(true);
            this.grade = floor;
        } else if (!deeper) {
            setDown(false);
            return "up";
        }
        if (deeper) {
            this.grade = floor - 1; // twice before it has got there is still one
            return "deeper";
        }
        return "down";
    }

    protected final int floor() {
        return Mth.floor(getY() + 0.5);
    }

    /** Takes what is there if it is natural, or the whole tree. */
    protected final void dig(ServerLevel level, BlockPos pos, ServerPlayer driver) {
        BlockState state = level.getBlockState(pos);
        boolean log = state.is(BlockTags.LOGS);
        if (state.isAir() || !log && !state.is(ModTags.BULLDOZED) || !Digging.isDiggable(level, pos, state)) {
            return;
        }
        if (!log) {
            take(level, pos, driver);
        } else if (!this.asked && !this.full && !this.built.contains(pos.asLong())) {
            this.asked = true;
            BlockPos trunk = pos;
            while (trunk.getY() > this.grade && level.getBlockState(trunk.below()).is(BlockTags.LOGS)) {
                trunk = trunk.below();
            }
            LongList tree = Trees.find(level, trunk);
            if (tree.isEmpty()) {
                this.built.add(pos.asLong());
            }
            for (int i = 0; i < tree.size() && !this.full; i++) {
                take(level, BlockPos.of(tree.getLong(i)), driver);
            }
        }
    }

    /** Into the hold, if there is room. */
    private void take(ServerLevel level, BlockPos pos, ServerPlayer driver) {
        BlockState state = level.getBlockState(pos);
        if (hasRoom(Block.getDrops(state, level, pos, null, driver, TOOL))) {
            remove(level, pos, state, driver);
        } else {
            this.full = true;
        }
    }

    /** Returns whether it is gone. What has no room falls down. */
    protected final boolean remove(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer driver) {
        List<ItemStack> drops = Digging.take(level, pos, state, TOOL, driver);
        if (drops != null) {
            drops.stream().map(this.cargo::addItem).forEach(this::spawnAtLocation);
        }
        return drops != null;
    }

    /** With the first stone or earth there is. */
    protected final void fill(ServerLevel level, BlockPos pos, ServerPlayer driver) {
        if (!level.getBlockState(pos).canBeReplaced() || !level.mayInteract(driver, pos)) {
            return;
        }
        for (int slot = 0; slot < this.cargo.getContainerSize(); slot++) {
            ItemStack stack = this.cargo.getItem(slot);
            if (stack.is(ModTags.BORE_FILLING) && stack.getItem() instanceof BlockItem item) {
                BlockState state = item.getBlock().defaultBlockState();
                if (level.isUnobstructed(state, pos, CollisionContext.empty()) && Digging.place(level, pos, state, driver)) {
                    this.cargo.removeItem(slot, 1);
                }
                return;
            }
        }
    }

    /** With its tool down it must not climb what it is about to take away. */
    @Override
    public float maxUpStep() {
        return isDown() ? 0.6F : 1;
    }
}
