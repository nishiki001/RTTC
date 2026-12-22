package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.Ejector;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Drills a hole one block wide down to bedrock. At every depth it looks for ores around the hole and takes them out one by one; the
 * ground stays as it is. Leaves alone what can't be broken, what has an inventory, and what a protection mod forbids. It digs like an iron
 * pickaxe, and also leaves alone what that gets nothing from.
 */
public class DrillBlockEntity extends BlockEntity implements KineticMachine {
    public static final int POWER = 1000;
    /** How far from the hole it reaches ores, in blocks to each side. */
    public static final int RADIUS = 7;
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);
    /** In ticks at 1 rad/s: 4 s to drill through a block, half a second through air or water, 3 s for an ore. */
    public static final int LAYER_WORK = 320, OPEN_WORK = 40, ORE_WORK = 240;

    private final Ejector ejector = new Ejector(this);
    private final MultiblockWatch watch = new MultiblockWatch(DrillBlock.PATTERN);
    private final List<ItemStack> dug = new ArrayList<>();
    /** What is left at the depth it has reached. */
    private final LongList ores = new LongArrayList();
    private int depth, found, progress, ejectIn;
    private boolean tooSlow, whole, done;
    private long lastTick;
    private final Spin bit = new Spin(24);

    public DrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRILL.get(), pos, state);
    }

    @Override
    public int demand() {
        return !this.done && !this.tooSlow && this.whole && this.dug.isEmpty() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.tooSlow ? Component.translatable("message.rttc.kinetic.too_slow", SteamEngineBlockEntity.SPEED)
                : this.done ? Component.translatable("message.rttc.drill.done", this.depth, this.found)
                : this.dug.isEmpty() ? null : Component.translatable("message.rttc.kinetic.blocked");
    }

    @Nullable
    @Override
    public Component details() {
        return getBlockState().getValue(KineticPart.TURNING) ? Component.translatable("message.rttc.drill.depth", this.depth, this.found) : null;
    }

    /** How far down the hole goes from the block's own height. */
    public int depth() {
        return this.depth;
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if (!this.dug.isEmpty()) {
            if (--this.ejectIn <= 0) {
                this.ejectIn = Ejector.INTERVAL;
                eject(level);
            }
            return;
        }
        if (this.done) {
            return;
        }
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        int source = network == null ? 0 : network.sourceSpeed();
        this.tooSlow = source > 0 && source < SteamEngineBlockEntity.SPEED;
        this.whole = this.watch.whileRunning(level, this.worldPosition, getBlockState().getValue(DrillBlock.FACING)) == MultiblockPattern.Status.FORMED;
        if (this.tooSlow || !this.whole || network == null || !network.isTurning()) {
            return;
        }
        this.progress += source;
        level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
        if (!this.ores.isEmpty()) {
            if (this.progress >= ORE_WORK) {
                this.progress = 0;
                BlockPos ore = BlockPos.of(this.ores.removeLong(this.ores.size() - 1));
                LevelChunk chunk = KineticNetworks.loadedChunk(level, ore);
                if (chunk != null && isOre(level, chunk, ore) && dig(level, ore, chunk.getBlockState(ore))) { // somebody else may have been here
                    this.found++;
                }
            }
        } else if (this.progress >= OPEN_WORK) {
            drill(level);
        }
    }

    /** The next block of the hole. */
    private void drill(ServerLevel level) {
        BlockPos pos = DrillBlock.hole(getBlockState(), this.worldPosition).below(this.depth + 1);
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        if (chunk == null) {
            return;
        }
        BlockState state = chunk.getBlockState(pos);
        if (pos.getY() < level.getMinBuildHeight() || state.getDestroySpeed(level, pos) < 0) {
            this.done = true;
            setChanged();
            return;
        }
        boolean open = state.isAir() || state.getBlock() instanceof LiquidBlock;
        if (!open && this.progress < LAYER_WORK || !isLoadedAround(level, pos)) {
            return;
        }
        if (!open && canDig(state)) {
            dig(level, pos, state);
        }
        this.progress = 0;
        this.depth++;
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-RADIUS, 0, -RADIUS), pos.offset(RADIUS, 0, RADIUS))) {
            LevelChunk there = KineticNetworks.loadedChunk(level, near);
            if (there != null && isOre(level, there, near)) {
                this.ores.add(near.asLong());
            }
        }
        setChanged();
        level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); // for the renderer
    }

    /** It waits, or it would miss the ores there. */
    private static boolean isLoadedAround(ServerLevel level, BlockPos pos) {
        for (int x : new int[] {-RADIUS, RADIUS}) {
            for (int z : new int[] {-RADIUS, RADIUS}) { // the area is smaller than a chunk
                if (KineticNetworks.loadedChunk(level, pos.offset(x, 0, z)) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean isOre(ServerLevel level, LevelChunk chunk, BlockPos pos) {
        BlockState state = chunk.getBlockState(pos);
        return state.is(Tags.Blocks.ORES) && canDig(state) && state.getDestroySpeed(level, pos) >= 0;
    }

    private static boolean canDig(BlockState state) {
        return !state.hasBlockEntity() && (!state.requiresCorrectToolForDrops() || TOOL.isCorrectToolForDrops(state));
    }

    /** Returns whether it was allowed to. */
    private boolean dig(ServerLevel level, BlockPos pos, BlockState state) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        if (!level.mayInteract(player, pos) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled()) {
            return false;
        }
        Block.getDrops(state, level, pos, null, null, TOOL).stream().filter(s -> !s.isEmpty()).forEach(this.dug::add);
        level.destroyBlock(pos, false);
        this.ejectIn = Ejector.INTERVAL;
        eject(level); // so that it only waits when there is no room
        return true;
    }

    private void eject(ServerLevel level) {
        boolean changed = false;
        for (int i = this.dug.size() - 1; i >= 0; i--) {
            ItemStack stack = this.dug.get(i), rest = this.ejector.eject(level, getBlockState().getValue(DrillBlock.FACING), stack);
            changed |= rest.getCount() != stack.getCount();
            if (rest.isEmpty()) {
                this.dug.remove(i);
            } else {
                this.dug.set(i, rest);
            }
        }
        if (changed) {
            setChanged();
        }
    }

    void dropContents() {
        this.dug.forEach(s -> Block.popResource(this.level, this.worldPosition, s));
    }

    void clientTick() {
        this.bit.tick(getBlockState().getValue(KineticPart.TURNING));
    }

    /** Of the bit, in degrees, for the renderer. */
    public float angle(float partialTick) {
        return this.bit.angle(partialTick);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("depth", this.depth);
        tag.putInt("found", this.found);
        tag.putLongArray("ores", this.ores.toLongArray());
        tag.putInt("progress", this.progress);
        tag.putBoolean("done", this.done);
        ListTag items = new ListTag();
        this.dug.forEach(s -> items.add(s.save(registries)));
        tag.put("dug", items);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.depth = tag.getInt("depth");
        this.found = tag.getInt("found");
        this.ores.clear();
        this.ores.addAll(LongList.of(tag.getLongArray("ores")));
        this.progress = tag.getInt("progress");
        this.done = tag.getBoolean("done");
        this.dug.clear();
        tag.getList("dug", Tag.TAG_COMPOUND).forEach(t -> ItemStack.parse(registries, t).ifPresent(this.dug::add));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("depth", this.depth);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
