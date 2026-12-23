package io.github.nishiki001.rttc.content.laser;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Burns one narrow shaft down to bedrock, and from then on brings up ore from below it, which never runs out. What there is depends on the dimension, by a loot
 * table for each. Every find costs the same energy, so more power means more of them.
 */
public class CoreLaserBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, TerminalOwner, Described {
    public static final int WATTS = 2_000_000;
    /** In J, for one block of the shaft and for one find: 4 of them in a second with all its power. */
    public static final int BLOCK = 50_000, FIND = 500_000;
    /** How often it tries to find what lies in the slot for a sample. */
    static final int TRIES = 8;
    static final int SAMPLE = 0, SLOTS = 10;
    private static final int LOOK = 100, SECOND = 20, CHECK = 40, BURN = 10, HUM = 80;
    /** Places with nothing in them that the beam can pass in a tick. */
    private static final int FALL = 64;
    /** Without a find or a block for so long, in ticks, it isn't lit any more. */
    private static final int FADE = 120;
    private static final int STACKS = 4;
    private static final float HURTS = 8;
    private static final ItemStack TOOL = new ItemStack(Items.DIAMOND_PICKAXE);
    /** The sample, then what it has found. */
    final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == SAMPLE ? 1 : super.getSlotLimit(slot);
        }
    };
    private final IItemHandler outside = new Outside();
    private final MultiblockWatch watch = new MultiblockWatch(CoreLaserBlock.PATTERN, this::findHatches);
    private boolean whole, full, bedrock, nothing;
    private int terminals, found;
    /** How far down the beam reaches: the lowest place that it has passed. */
    private int bottom = Integer.MAX_VALUE;
    /** What stands in its way, or null. */
    @Nullable
    private BlockPos obstacle;
    private long lastWork = Long.MIN_VALUE / 2;
    private int shown = Integer.MAX_VALUE;

    public CoreLaserBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CORE_LASER.get(), pos, state, new EnergyStore(4 * FIND, WATTS / 20.0));
    }

    private Direction facing() {
        return getBlockState().getValue(CoreLaserBlock.FACING);
    }

    private BlockPos lens() {
        return CoreLaserBlock.lens(this.worldPosition, facing());
    }

    private void findHatches() {
        this.terminals = 0;
        ServerLevel level = (ServerLevel) this.level;
        CoreLaserBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            } else if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
            }
        });
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + (this.worldPosition.hashCode() & 0xFF);
        boolean lit = getBlockState().getValue(CoreLaserBlock.LIT);
        if (this.energy.energy() < BLOCK && !lit) { // idle
            if (time % LOOK == 0) {
                this.whole = this.watch.now(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
            }
            return;
        }
        this.whole = this.watch.whileRunning(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        if (this.whole) {
            work(level, time);
        }
        boolean works = this.whole && level.getGameTime() - this.lastWork < FADE;
        if (works != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(CoreLaserBlock.LIT, works));
            level.playSound(null, lens(), works ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2, 0.5F);
        }
        if (works) {
            shine(level, time);
        }
        if (this.bottom != this.shown && time % BURN == 0) {
            this.shown = this.bottom;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    private void work(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            push(level);
        }
        if (this.bedrock && time % CHECK == 0) {
            this.bedrock = isClear(level);
        }
        this.energy.setOpen(!this.full && !this.nothing && this.obstacle == null);
        if (!this.bedrock) {
            bore(level, time);
        } else if (!this.full && this.energy.energy() >= FIND && (!this.nothing || time % LOOK == 0)) {
            find(level);
        }
    }

    /** One block at most, but through any amount of air. What is in the way for now is looked at again every second. */
    private void bore(ServerLevel level, long time) {
        int top = lens().getY() - 1;
        if (this.obstacle != null && time % SECOND != 0) {
            return;
        }
        this.obstacle = null;
        this.bottom = Math.min(this.bottom, top + 1);
        BlockPos.MutableBlockPos pos = lens().mutable();
        for (int i = 0; i < FALL; i++) {
            pos.setY(this.bottom - 1);
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk == null) {
                return;
            }
            BlockState state = chunk.getBlockState(pos);
            if (pos.getY() < level.getMinBuildHeight() || state.getDestroySpeed(level, pos) < 0) {
                this.bedrock = true;
                setChanged();
                return;
            }
            if (!isClear(state)) {
                if (this.energy.energy() < BLOCK) {
                    return;
                }
                List<ItemStack> drops = Digging.isDiggable(level, pos, state) ? Digging.take(level, pos.immutable(), state, TOOL) : null;
                if (drops == null) {
                    this.obstacle = pos.immutable();
                    return;
                }
                this.energy.use(BLOCK);
                this.lastWork = level.getGameTime();
                drops.forEach(this::store); // the rest burns
                this.bottom--;
                setChanged();
                return;
            }
            this.bottom--;
        }
    }

    /** Light goes through air and liquids. */
    private static boolean isClear(BlockState state) {
        return state.isAir() || state.liquid();
    }

    /** Whether still nothing is in the shaft. If there is, it goes on from there. */
    private boolean isClear(ServerLevel level) {
        BlockPos lens = lens();
        LevelChunk chunk = BlockNetworks.loadedChunk(level, lens);
        if (chunk == null) {
            return true;
        }
        BlockPos.MutableBlockPos pos = lens.mutable();
        for (int y = lens.getY() - 1; y >= this.bottom; y--) {
            if (!isClear(chunk.getBlockState(pos.setY(y)))) {
                this.bottom = y + 1;
                return false;
            }
        }
        return true;
    }

    private void find(ServerLevel level) {
        List<ItemStack> ores = roll(level, this.items.getStackInSlot(SAMPLE));
        this.nothing = ores.isEmpty();
        if (this.nothing) {
            return;
        }
        this.energy.use(FIND);
        this.lastWork = level.getGameTime();
        this.found++;
        ores.forEach(this::store);
        this.full = isFull();
    }

    /** The loot table for this dimension, as rttc:core_laser/minecraft/overworld. */
    public static ResourceKey<LootTable> table(ResourceKey<Level> dimension) {
        ResourceLocation id = dimension.location();
        return ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("core_laser/" + id.getNamespace() + "/" + id.getPath()));
    }

    /** What it finds. With a sample it tries a few times to find that; the last try counts. */
    static List<ItemStack> roll(ServerLevel level, ItemStack sample) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(table(level.dimension()));
        LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        List<ItemStack> ores = List.of();
        for (int i = 0; i < (sample.isEmpty() ? 1 : TRIES); i++) {
            ores = table.getRandomItems(params);
            if (ores.stream().anyMatch(ore -> ore.is(sample.getItem()))) {
                break;
            }
        }
        return ores;
    }

    /** Into the slots after the sample; the rest is lost. */
    private void store(ItemStack stack) {
        ItemStack left = stack;
        for (int slot = SAMPLE + 1; slot < SLOTS && !left.isEmpty(); slot++) {
            left = this.items.insertItem(slot, left, false);
        }
    }

    private boolean isFull() {
        for (int slot = SAMPLE + 1; slot < SLOTS; slot++) {
            if (this.items.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void push(ServerLevel level) {
        CoreLaserBlock.PATTERN.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (part.optional() && level.getBlockEntity(pos) instanceof ItemHatchBlockEntity hatch) {
                hatch.push(level, inventory -> ItemHatchBlockEntity.move(this.outside, inventory, STACKS) > 0);
            }
        });
        this.full = isFull();
    }

    /** Nobody should stand in it. */
    private void shine(ServerLevel level, long time) {
        BlockPos lens = lens();
        if (time % HUM == 0) {
            level.playSound(null, lens, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 2, 0.6F);
        }
        if (time % BURN == 0) {
            AABB beam = new AABB(lens.getX() + 0.2, this.bottom, lens.getZ() + 0.2, lens.getX() + 0.8, lens.getY(), lens.getZ() + 0.8);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, beam)) {
                entity.igniteForSeconds(4);
                entity.hurt(level.damageSources().inFire(), HURTS);
            }
        }
    }

    /** The lowest place of the beam, on the client, too. */
    public int bottom() {
        return this.bottom;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.core_laser.";
        if (this.obstacle != null) {
            return Component.translatable(key + "obstacle", this.level.getBlockState(this.obstacle).getBlock().getName(), this.obstacle.getY());
        }
        if (this.nothing) {
            return Component.translatable(key + "nothing");
        }
        if (this.full) {
            return Component.translatable("message.rttc.kinetic.blocked");
        }
        if (this.terminals == 0) {
            return Component.translatable(key + "no_terminal");
        }
        if (!getBlockState().getValue(CoreLaserBlock.LIT)) {
            return Component.translatable(key + "no_power");
        }
        return this.bedrock ? Component.translatable(key + "finding", this.found) : Component.translatable(key + "boring", this.bottom);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.in(this.items, SAMPLE);
        for (int slot = SAMPLE + 1; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.progress(() -> this.bedrock ? Math.min(1, this.energy.energy() / FIND) : 0);
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    @Override
    public double mostThroughTerminals() {
        return WATTS / 20.0;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && CoreLaserBlock.PATTERN.isWall(this.worldPosition, facing(), hatch) ? this.outside : null;
    }

    /** Pipes only take what it has found. */
    private final class Outside implements IItemHandler {
        @Override
        public int getSlots() {
            return SLOTS - 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return CoreLaserBlockEntity.this.items.getStackInSlot(slot + 1);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return CoreLaserBlockEntity.this.items.extractItem(slot + 1, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return CoreLaserBlockEntity.this.items.getSlotLimit(slot + 1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.putInt("bottom", this.bottom);
        tag.putBoolean("bedrock", this.bedrock);
        tag.putInt("found", this.found);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("items")) { // not what is sent to a client
            this.items.deserializeNBT(registries, tag.getCompound("items"));
        }
        this.bottom = tag.contains("bottom") ? tag.getInt("bottom") : Integer.MAX_VALUE;
        this.bedrock = tag.getBoolean("bedrock");
        this.found = tag.getInt("found");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("bottom", this.bottom);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
