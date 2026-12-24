package io.github.nishiki001.rttc.content.export;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Large orders, for a train or two. Whoever has finished enough of them gets a higher rank: more kinds of goods, better pay, better presents, and a trophy. It holds
 * no goods, only how many have come.
 */
public class ExportDepotBlockEntity extends BlockEntity implements ElectricBlock.Ticking, HatchedMultiblock, Panelled, Described, Reading.Source {
    /** After so many finished orders one has each rank. */
    static final int[] RANKS = {0, 2, 5, 10, 18};
    /** Then there is a last trophy. */
    static final int LAST_TROPHY = 30;
    /** Ticks until the next order. */
    static final int WAIT = 1200;
    static final int REWARDS = 9;
    /** Slots that pay, presents and a trophy need at most. */
    private static final int ROOM = 5;
    private static final int LOOK = 100, SYNC = 10, BLOCK = 9;
    final List<ExportLine> lines = new ArrayList<>();
    final ItemStackHandler rewards = new ItemStackHandler(REWARDS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    final IItemHandler goods = new Goods();
    final IFluidHandler fluids = new Liquids();
    private int finished;
    private long nextOrder;
    private boolean whole, dirty;

    public ExportDepotBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXPORT_DEPOT.get(), pos, state);
    }

    /** From 1 to 5. */
    int rank() {
        int rank = 1;
        while (rank < RANKS.length && this.finished >= RANKS[rank]) {
            rank++;
        }
        return rank;
    }

    void setFinished(int finished) {
        this.finished = finished;
    }

    /** What is still wanted, for the board on the wall. */
    public List<ExportLine> lines() {
        return this.lines;
    }

    /** Whether all of the building was there when it looked the last time. */
    boolean isOpen() {
        return this.whole;
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + (this.worldPosition.hashCode() & 0xFF);
        if (time % LOOK == 0) {
            look(level);
        }
        if (this.dirty && time % SYNC == 0) {
            this.dirty = false;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        if (this.whole && this.lines.isEmpty() && level.getGameTime() >= this.nextOrder && time % SYNC == 0) {
            order(ExportLine.order(level.random, rank()));
        }
    }

    void look(ServerLevel level) {
        this.whole = ExportDepotBlock.PATTERN.status(level, this.worldPosition, getBlockState().getValue(ExportDepotBlock.FACING)) == MultiblockPattern.Status.FORMED;
        if (this.whole) {
            ExportDepotBlock.PATTERN.forEach(this.worldPosition, getBlockState().getValue(ExportDepotBlock.FACING), (pos, part) -> {
                if (part.optional() && level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                    hatch.claim(level, this.worldPosition);
                }
            });
            tryFinish(level); // it may have waited for room
        }
    }

    void order(List<ExportLine> order) {
        this.lines.clear();
        this.lines.addAll(order);
        changed();
    }

    private void changed() {
        this.dirty = true;
        setChanged();
    }

    private void delivered() {
        changed();
        if (this.level instanceof ServerLevel server) {
            tryFinish(server);
        }
    }

    private boolean isComplete() {
        return !this.lines.isEmpty() && this.lines.stream().allMatch(line -> line.missing() == 0);
    }

    private boolean hasRoom() {
        int empty = 0;
        for (int slot = 0; slot < REWARDS; slot++) {
            empty += this.rewards.getStackInSlot(slot).isEmpty() ? 1 : 0;
        }
        return empty >= ROOM;
    }

    private void tryFinish(ServerLevel level) {
        if (!isComplete() || !hasRoom()) {
            return;
        }
        int before = rank();
        LootTable presents = level.getServer().reloadableRegistries().getLootTable(presents(before));
        pay();
        presents.getRandomItems(new LootParams.Builder(level).create(LootContextParamSets.EMPTY)).forEach(this::reward);
        this.finished++;
        int trophy = rank() > before ? before - 1 : this.finished == LAST_TROPHY ? ModBlocks.TROPHIES.size() - 1 : -1;
        if (trophy >= 0) {
            reward(new ItemStack(ModBlocks.TROPHIES.get(trophy)));
        }
        level.playSound(null, this.worldPosition, trophy >= 0 ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1, 1);
        close(level);
    }

    /** How many of our records this rank can get, the first ones on the list. */
    public static int records(int rank) {
        return Math.min(2 * rank, rank + 3);
    }

    /** The loot table with the presents for this rank. */
    public static ResourceKey<LootTable> presents(int rank) {
        return ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("export_depot/" + rank));
    }

    /** As blocks, and the rest as emeralds. */
    private void pay() {
        int emeralds = this.lines.stream().mapToInt(ExportLine::pay).sum();
        reward(new ItemStack(Items.EMERALD_BLOCK, emeralds / BLOCK));
        reward(new ItemStack(Items.EMERALD, emeralds % BLOCK));
    }

    /** There is always room for it, or it would have waited. */
    private void reward(ItemStack stack) {
        ItemStack left = ItemHandlerHelper.insertItemStacked(this.rewards, stack, false);
        if (!left.isEmpty()) {
            Block.popResource(this.level, this.worldPosition.above(), left);
        }
    }

    private void close(ServerLevel level) {
        this.lines.clear();
        this.nextOrder = level.getGameTime() + WAIT;
        changed();
    }

    /** Pays for what has come, but there are no presents, and it doesn't count. */
    void settle() {
        if (!this.lines.isEmpty() && !isComplete() && hasRoom()) {
            pay();
            close((ServerLevel) this.level);
        }
    }

    @Override
    public Component describe() {
        String key = "message.rttc.export_depot.";
        if (this.lines.isEmpty()) {
            return Component.translatable(key + "waiting", rank(), this.finished);
        }
        if (isComplete()) {
            return Component.translatable(key + "full");
        }
        return Component.translatable(key + "wanted", rank(), (int) (100 * done()), this.lines.stream().mapToInt(ExportLine::pay).sum());
    }

    private double done() {
        return this.lines.stream().mapToDouble(ExportLine::part).average().orElse(0);
    }

    @Override
    public Reading reading() {
        return Reading.of("parcel", 100 * done(), 100);
    }

    @Override
    public void panel(Panel panel) {
        for (int i = 0; i < ExportLine.MOST; i++) {
            int line = i;
            panel.gauge(Panel.Look.ENERGY, () -> line < this.lines.size() ? this.lines.get(line).part() : 0,
                    () -> line < this.lines.size() ? this.lines.get(line).describe() : Component.translatable("gui.rttc.panel.empty"));
        }
        for (int slot = 0; slot < REWARDS; slot++) {
            panel.out(this.rewards, slot);
        }
        panel.button("gui.rttc.export_depot.settle", player -> settle());
    }

    private boolean isHatch(BlockPos pos) {
        return this.whole && pos.getY() == this.worldPosition.getY() && ExportDepotBlock.PATTERN.isWall(this.worldPosition, getBlockState().getValue(ExportDepotBlock.FACING), pos);
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return isHatch(hatch) ? this.fluids : null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return isHatch(hatch) ? this.goods : null;
    }

    /** In slot 0 what is wanted, as new and no more of it; the others give what one gets for it. */
    private final class Goods implements IItemHandler {
        @Override
        public int getSlots() {
            return REWARDS + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? ItemStack.EMPTY : ExportDepotBlockEntity.this.rewards.getStackInSlot(slot - 1);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != 0) {
                return stack;
            }
            for (ExportLine line : ExportDepotBlockEntity.this.lines) {
                if (line.wants(stack)) {
                    int taken = Math.min(stack.getCount(), line.missing());
                    if (!simulate) {
                        line.deliver(taken);
                        delivered();
                    }
                    return stack.copyWithCount(stack.getCount() - taken);
                }
            }
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? ItemStack.EMPTY : ExportDepotBlockEntity.this.rewards.extractItem(slot - 1, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return Item.ABSOLUTE_MAX_STACK_SIZE;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && ExportDepotBlockEntity.this.lines.stream().anyMatch(line -> line.wants(stack));
        }
    }

    /** What is wanted goes in, and nothing comes out. */
    private final class Liquids implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return FluidStack.EMPTY;
        }

        @Override
        public int getTankCapacity(int tank) {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return ExportDepotBlockEntity.this.lines.stream().anyMatch(line -> line.wants(stack.getFluid()));
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            for (ExportLine line : ExportDepotBlockEntity.this.lines) {
                if (!resource.isEmpty() && line.wants(resource.getFluid())) {
                    int taken = Math.min(resource.getAmount(), line.missing());
                    if (action.execute()) {
                        line.deliver(taken);
                        delivered();
                    }
                    return taken;
                }
            }
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    private void saveLines(CompoundTag tag) {
        ListTag list = new ListTag();
        this.lines.forEach(line -> list.add(line.save()));
        tag.put("lines", list);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveLines(tag);
        tag.put("rewards", this.rewards.serializeNBT(registries));
        tag.putInt("finished", this.finished);
        tag.putLong("next_order", this.nextOrder);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.lines.clear();
        for (Tag line : tag.getList("lines", Tag.TAG_COMPOUND)) {
            ExportLine loaded = ExportLine.load((CompoundTag) line);
            if (loaded != null && this.lines.size() < ExportLine.MOST) {
                this.lines.add(loaded);
            }
        }
        if (tag.contains("rewards")) { // not what is sent to a client
            this.rewards.deserializeNBT(registries, tag.getCompound("rewards"));
        }
        this.finished = tag.getInt("finished");
        this.nextOrder = tag.getLong("next_order");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveLines(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
