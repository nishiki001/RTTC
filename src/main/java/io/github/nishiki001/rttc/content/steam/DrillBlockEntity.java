package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.Ejector;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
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
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Goes through the 9 columns below it, layer by layer, down to the bottom of the world. Leaves alone what can't be broken, what has an
 * inventory, and what a protection mod forbids. It digs like an iron pickaxe, and
 * also leaves alone what that gets nothing from.
 */
public class DrillBlockEntity extends BlockEntity implements KineticMachine {
    public static final int POWER = 1000;
    private static final int LAYER = 9;
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);
    /** Work for a block, in ticks at 1 rad/s: a bit for every block, and more for hard ones. Stone takes 1 s with steam. */
    private static final int WORK = 20, WORK_PER_HARDNESS = 40;

    private final Ejector ejector = new Ejector(this);
    private final List<ItemStack> dug = new ArrayList<>();
    private int next, progress, ejectIn; // next: which block, counted from the top
    private boolean tooSlow, done;
    private long lastTick;
    private final Spin bit = new Spin(24);

    public DrillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRILL.get(), pos, state);
    }

    @Override
    public int demand() {
        return !this.done && !this.tooSlow && this.dug.isEmpty() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.tooSlow ? Component.translatable("message.rttc.kinetic.too_slow", SteamEngineBlockEntity.SPEED)
                : this.done ? Component.translatable("message.rttc.drill.done", depth())
                : this.dug.isEmpty() ? null : Component.translatable("message.rttc.kinetic.blocked");
    }

    @Nullable
    @Override
    public Component details() {
        return getBlockState().getValue(KineticPart.TURNING) ? Component.translatable("message.rttc.drill.depth", depth()) : null;
    }

    /** How many layers are finished. */
    public int depth() {
        return this.next / LAYER;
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
        if (this.tooSlow || network == null || !network.isTurning()) {
            return;
        }
        for (int skipped = 0; skipped < LAYER; skipped++) { // through a cave a layer a tick
            BlockPos pos = position(this.next);
            if (pos.getY() < level.getMinBuildHeight()) {
                this.done = true;
                setChanged();
                return;
            }
            LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
            if (chunk == null) {
                return; // wait
            }
            BlockState state = chunk.getBlockState(pos);
            float hardness = state.getDestroySpeed(level, pos);
            if (state.isAir() || state.getBlock() instanceof LiquidBlock || hardness < 0 || state.hasBlockEntity()
                    || state.requiresCorrectToolForDrops() && !TOOL.isCorrectToolForDrops(state)) {
                advance(level);
                continue;
            }
            this.progress += source;
            level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
            if (this.progress >= WORK + hardness * WORK_PER_HARDNESS) {
                dig(level, pos, state);
                advance(level);
            }
            return;
        }
    }

    private BlockPos position(int index) {
        int column = index % LAYER;
        return this.worldPosition.offset(column % 3 - 1, -1 - index / LAYER, column / 3 - 1);
    }

    private void advance(ServerLevel level) {
        this.next++;
        this.progress = 0;
        setChanged();
        if (this.next % LAYER == 0) { // for the renderer
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private void dig(ServerLevel level, BlockPos pos, BlockState state) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        if (!level.mayInteract(player, pos) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled()) {
            return;
        }
        Block.getDrops(state, level, pos, null, null, TOOL).stream().filter(s -> !s.isEmpty()).forEach(this.dug::add);
        level.destroyBlock(pos, false);
        this.ejectIn = Ejector.INTERVAL;
        eject(level); // so that it only waits when there is no room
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
        tag.putInt("next", this.next);
        tag.putInt("progress", this.progress);
        tag.putBoolean("done", this.done);
        ListTag items = new ListTag();
        this.dug.forEach(s -> items.add(s.save(registries)));
        tag.put("dug", items);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.next = tag.getInt("next");
        this.progress = tag.getInt("progress");
        this.done = tag.getBoolean("done");
        this.dug.clear();
        tag.getList("dug", Tag.TAG_COMPOUND).forEach(t -> ItemStack.parse(registries, t).ifPresent(this.dug::add));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("next", this.next);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
