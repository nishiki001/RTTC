package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * A locomotive that goes on where the rails end: it digs a tunnel 3 wide and 3 high and lays rails in it. Rails, and blocks to bridge gaps
 * and to keep water and lava out, come from the carts of its train, and what it digs goes into them.
 */
public class TunnelBore extends Locomotive {
    private static final EntityDataAccessor<Boolean> DIGGING = SynchedEntityData.defineId(TunnelBore.class, EntityDataSerializers.BOOLEAN);
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);
    private static final int SIZE = 3;
    /** Ticks for each block, and for each point of its hardness: 8 for stone. */
    private static final int WORK = 2, WORK_PER_HARDNESS = 4;
    /** How far it may go on the last rail, in blocks from where it begins. */
    private static final double LAST_RAIL = 0.6;
    /** Blocks a tick while it digs. */
    private static final double CREEP = 0.05;

    private final List<ItemStack> held = new ArrayList<>(); // dug, but there was no room
    private int progress;
    @Nullable
    private String problem;

    public TunnelBore(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DIGGING, false);
    }

    /** For the renderer. */
    public boolean isDigging() {
        return this.entityData.get(DIGGING);
    }

    /** With the wheel in front. */
    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(1.5);
    }

    /** Every tick while it is the first of its train and wants to go on. Returns whether it has to stay where it is. */
    boolean dig(List<AbstractMinecart> train) {
        ServerLevel level = (ServerLevel) this.level();
        BlockPos rail = getCurrentRailPosition();
        Direction ahead = Direction.getNearest(heading().x, 0, heading().z);
        BlockPos next = rail.relative(ahead);
        if (!level.isLoaded(next.relative(ahead, 2)) || BlockPos.betweenClosedStream(next.below(), next.above()).anyMatch(p -> BaseRailBlock.isRail(level, p))) {
            this.entityData.set(DIGGING, false);
            this.problem = null;
            return false;
        }
        RailShape along = ahead.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
        BlockState here = level.getBlockState(rail);
        if (!(here.getBlock() instanceof BaseRailBlock block) || block.getRailDirection(here, level, rail, this) != along) {
            this.problem = "crooked";
        } else if (burn()) {
            this.problem = work(level, train, next, ahead, along);
        }
        this.entityData.set(DIGGING, this.problem == null && isSteaming());
        double done = (getX() - rail.getX() - 0.5) * ahead.getStepX() + (getZ() - rail.getZ() - 0.5) * ahead.getStepZ() + 0.5;
        return done >= LAST_RAIL;
    }

    /** One tick of digging. Returns what is wrong, or null. */
    @Nullable
    private String work(ServerLevel level, List<AbstractMinecart> train, BlockPos next, Direction ahead, RailShape along) {
        store(train);
        if (!this.held.isEmpty()) {
            return "full";
        }
        Direction right = ahead.getClockWise();
        for (int up = -1; up <= SIZE; up++) { // what could flow in: around the new part and in front of it
            for (int side = -2; side <= 2; side++) {
                boolean inside = up >= 0 && up < SIZE && side >= -1 && side <= 1;
                BlockPos pos = next.above(up).relative(right, side);
                if (!level.getFluidState(inside ? pos.relative(ahead) : pos).isEmpty() && !fill(level, train, inside ? pos.relative(ahead) : pos)) {
                    return "no_blocks";
                }
            }
        }
        for (int up = SIZE - 1; up >= 0; up--) {
            for (int side = -1; side <= 1; side++) {
                BlockPos pos = next.above(up).relative(right, side);
                BlockState state = level.getBlockState(pos);
                if (state.isAir()) {
                    continue;
                }
                if (!state.getFluidState().isEmpty() && state.canBeReplaced()) {
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                    continue;
                }
                float hardness = state.getDestroySpeed(level, pos);
                if (hardness < 0 || state.hasBlockEntity() || state.requiresCorrectToolForDrops() && !TOOL.isCorrectToolForDrops(state)) {
                    return "blocked";
                }
                if (++this.progress < WORK + WORK_PER_HARDNESS * hardness) {
                    return null;
                }
                this.progress = 0;
                List<ItemStack> drops = Digging.take(level, pos, state, TOOL);
                if (drops == null) {
                    return "blocked";
                }
                drops.stream().filter(s -> !s.isEmpty()).forEach(this.held::add);
                store(train);
                return null;
            }
        }
        if (!level.getBlockState(next.below()).isFaceSturdy(level, next.below(), Direction.UP) && !fill(level, train, next.below())) {
            return "no_blocks";
        }
        ItemStack rail = take(train, s -> s.is(Items.RAIL));
        if (rail.isEmpty()) {
            return "no_rails";
        }
        level.setBlock(next, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, along), Block.UPDATE_ALL);
        return null;
    }

    /** With the first stone or dirt there is. */
    private static boolean fill(ServerLevel level, List<AbstractMinecart> train, BlockPos pos) {
        if (!level.getBlockState(pos).canBeReplaced()) {
            return true; // waterlogged, it stays shut
        }
        ItemStack stack = take(train, s -> s.is(ModTags.BORE_FILLING) && s.getItem() instanceof BlockItem);
        return stack.getItem() instanceof BlockItem item && level.setBlock(pos, item.getBlock().defaultBlockState(), Block.UPDATE_ALL);
    }

    /** One of these out of the carts, or nothing. */
    private static ItemStack take(List<AbstractMinecart> train, Predicate<ItemStack> wanted) {
        for (AbstractMinecart cart : train) {
            IItemHandler items = cart instanceof Locomotive ? null : cart.getCapability(Capabilities.ItemHandler.ENTITY_AUTOMATION, null);
            for (int slot = 0; items != null && slot < items.getSlots(); slot++) {
                if (wanted.test(items.getStackInSlot(slot))) {
                    ItemStack taken = items.extractItem(slot, 1, false);
                    if (!taken.isEmpty()) {
                        return taken;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    private void store(List<AbstractMinecart> train) {
        for (AbstractMinecart cart : train) {
            IItemHandler items = this.held.isEmpty() || cart instanceof Locomotive ? null : cart.getCapability(Capabilities.ItemHandler.ENTITY_AUTOMATION, null);
            if (items != null) {
                this.held.replaceAll(s -> ItemHandlerHelper.insertItemStacked(items, s, false));
                this.held.removeIf(ItemStack::isEmpty);
            }
        }
    }

    /** Slowly while it digs, or it would only jump from rail to rail. */
    @Override
    public double getMaxSpeedWithRail() {
        return isDigging() ? CREEP : super.getMaxSpeedWithRail();
    }

    @Override
    void stop() {
        super.stop();
        this.entityData.set(DIGGING, false);
    }

    @Override
    Component status() {
        return isRunning() && this.problem != null ? Component.translatable("message.rttc.tunnel_bore." + this.problem) : super.status();
    }

    @Override
    protected Item getDropItem() {
        return ModItems.TUNNEL_BORE.get();
    }

    @Override
    protected void dropContents() {
        super.dropContents();
        this.held.forEach(this::spawnAtLocation);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        HolderLookup.Provider registries = registryAccess();
        ListTag dug = new ListTag();
        this.held.forEach(s -> dug.add(s.save(registries)));
        tag.put("dug", dug);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.held.clear();
        tag.getList("dug", Tag.TAG_COMPOUND).forEach(t -> ItemStack.parse(registryAccess(), t).ifPresent(this.held::add));
    }
}
