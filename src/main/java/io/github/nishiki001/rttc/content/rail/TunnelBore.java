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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.Nullable;

/**
 * A locomotive that goes on where the rails end: it digs a tunnel 3 wide and 3 high and lays rails in it. Rails, and blocks to bridge gaps
 * and to keep water and lava out, come from the carts of its train, and what it digs goes into them.
 */
public class TunnelBore extends SteamLocomotive {
    private static final EntityDataAccessor<Boolean> DIGGING = SynchedEntityData.defineId(TunnelBore.class, EntityDataSerializers.BOOLEAN);
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);
    private static final int SIZE = 3;
    /** Ticks for each block, and for each point of its hardness: 8 for stone. */
    private static final int WORK = 2, WORK_PER_HARDNESS = 4;
    /** How far it may go on the last rail, in blocks from where it begins. */
    private static final double LAST_RAIL = 0.6;
    /** Blocks a tick while it digs. */
    private static final double CREEP = 0.05;
    /** Ticks until it tries again when something is wrong. */
    private static final int RETRY = 20;

    private final List<ItemStack> held = new ArrayList<>(); // dug, but there was no room
    private int progress;
    private long dugAt = -1;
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

    /** Whoever drives it may look around: once it runs it keeps its way, or it would turn back into its own tunnel. */
    @Override
    void start(float yaw) {
        if (!isRunning()) {
            super.start(yaw);
        }
    }

    /** Every tick while it is the first of its train and wants to go on. Returns whether it has to stay where it is. */
    boolean dig(List<AbstractMinecart> train) {
        ServerLevel level = (ServerLevel) this.level();
        BlockPos rail = getCurrentRailPosition();
        Direction ahead = Direction.getNearest(heading().x, 0, heading().z);
        BlockPos next = rail.relative(ahead);
        if (!level.isLoaded(next) || BlockPos.betweenClosedStream(next.below(), next.above()).anyMatch(p -> BaseRailBlock.isRail(level, p))) {
            this.problem = null;
            return false;
        }
        double done = (getX() - rail.getX() - 0.5) * ahead.getStepX() + (getZ() - rail.getZ() - 0.5) * ahead.getStepZ() + 0.5;
        if (!level.isLoaded(next.relative(ahead, 2)) || this.problem != null && level.getGameTime() % RETRY != 0) {
            return done >= LAST_RAIL;
        }
        RailShape along = ahead.getAxis() == Direction.Axis.X ? RailShape.EAST_WEST : RailShape.NORTH_SOUTH;
        BlockState here = level.getBlockState(rail);
        if (!(here.getBlock() instanceof BaseRailBlock block) || block.getRailDirection(here, level, rail, this) != along) {
            this.problem = "crooked";
        } else if (burn()) {
            this.problem = work(level, train, next, ahead, along);
        }
        if (this.problem == null && isPulling()) {
            this.dugAt = level.getGameTime();
            this.entityData.set(DIGGING, true);
        }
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
                String problem = level.getFluidState(inside ? pos.relative(ahead) : pos).isEmpty() ? null : fill(level, train, inside ? pos.relative(ahead) : pos);
                if (problem != null) {
                    return problem;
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
                    if (!Digging.place(level, pos, Blocks.AIR.defaultBlockState())) {
                        return "blocked";
                    }
                    continue;
                }
                return cut(level, train, pos, state);
            }
        }
        if (!Block.canSupportRigidBlock(level, next.below())) { // the same as rails need
            BlockState floor = level.getBlockState(next.below());
            return floor.canBeReplaced() ? fill(level, train, next.below()) : cut(level, train, next.below(), floor);
        }
        ItemStack rail = take(train, s -> s.is(Items.RAIL));
        if (rail.isEmpty()) {
            return "no_rails";
        }
        return place(level, train, next, Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, along), rail);
    }

    /** One tick of work on this block. */
    @Nullable
    private String cut(ServerLevel level, List<AbstractMinecart> train, BlockPos pos, BlockState state) {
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

    /** With the first stone or dirt there is. What is only waterlogged gets dry. */
    @Nullable
    private String fill(ServerLevel level, List<AbstractMinecart> train, BlockPos pos) {
        BlockState there = level.getBlockState(pos);
        if (!there.canBeReplaced()) {
            boolean dries = there.hasProperty(BlockStateProperties.WATERLOGGED);
            return dries && !Digging.place(level, pos, there.setValue(BlockStateProperties.WATERLOGGED, false)) ? "blocked" : null;
        }
        ItemStack stack = take(train, s -> s.is(ModTags.BORE_FILLING) && s.getItem() instanceof BlockItem);
        return stack.isEmpty() ? "no_blocks" : place(level, train, pos, ((BlockItem) stack.getItem()).getBlock().defaultBlockState(), stack);
    }

    /** The item goes back if nobody may build here. */
    @Nullable
    private String place(ServerLevel level, List<AbstractMinecart> train, BlockPos pos, BlockState state, ItemStack item) {
        if (Digging.place(level, pos, state)) {
            return null;
        }
        this.held.add(item);
        store(train);
        return "blocked";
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
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && isDigging() && this.level().getGameTime() - this.dugAt > 2) {
            this.entityData.set(DIGGING, false);
        }
    }

    @Override
    void setRunning(boolean running) {
        super.setRunning(running);
        if (!running) {
            this.problem = null;
            if (isDigging()) { // where the rails end
                setDeltaMovement(Vec3.ZERO);
            }
        }
    }

    /** With an empty hand it says what is wrong, if something is. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        boolean asks = player.getItemInHand(hand).isEmpty() && !player.isSecondaryUseActive();
        if (!asks || this.level().isClientSide || !isRunning() || this.problem == null) {
            return super.interact(player, hand);
        }
        player.displayClientMessage(status(), true);
        return InteractionResult.CONSUME;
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

    /** So that the driver looks out of the hatch. */
    @Override
    protected double seatHeight() {
        return 1.2;
    }
}
