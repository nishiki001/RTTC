package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Always has so many of what the player chooses in the chest or machine next to it. */
public class SupplierPipeBlockEntity extends ConsumerPipeBlockEntity implements Panelled {
    private static final int KINDS = 9, LOOK = 4 * WORK, LATER = 5 * LOOK;
    /** Pictures; their number is how many there should be. */
    final ItemStackHandler wanted = new ItemStackHandler(KINDS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            SupplierPipeBlockEntity.this.nextLook = 0;
        }
    };
    private long nextLook;

    public SupplierPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SUPPLIER_PIPE.get(), pos, state);
    }

    @Override
    void serverTick() {
        super.serverTick();
        long now = this.level.getGameTime();
        if (now % LOOK == 0 && now >= this.nextLook && !isRemoved()) {
            supply((ServerLevel) this.level, now);
        }
    }

    private void supply(ServerLevel level, long now) {
        Object2IntMap<ItemStack> lacking = ItemCounts.create();
        for (int slot = 0; slot < KINDS; slot++) {
            ItemStack picture = this.wanted.getStackInSlot(slot);
            ItemCounts.add(lacking, picture, picture.getCount());
        }
        if (lacking.isEmpty()) {
            return;
        }
        waitingFor().object2IntEntrySet().forEach(entry -> ItemCounts.add(lacking, entry.getKey(), -entry.getIntValue()));
        for (Direction side : Direction.values()) {
            IItemHandler inventory = inventory(level, side);
            for (int slot = 0; inventory != null && slot < inventory.getSlots(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                ItemCounts.add(lacking, stack, -stack.getCount());
            }
        }
        for (Object2IntMap.Entry<ItemStack> entry : lacking.object2IntEntrySet()) {
            int amount = entry.getIntValue() <= 0 ? 0 : room(level, entry.getKey(), entry.getIntValue());
            PipeNetwork network = amount == 0 ? null : network(level);
            if (network != null && !order(level, network, entry.getKey(), amount)) {
                this.nextLook = now + LATER; // looking through all chests again and again is dear
            }
        }
    }

    /** As many as there are or can be made. */
    private boolean order(ServerLevel level, PipeNetwork network, ItemStack kind, int amount) {
        for (int part = amount; part > 0; part /= 2) {
            PipePlan plan = new PipePlan(level, network, this, kind, part);
            if (plan.works()) {
                long order = level.random.nextLong();
                plan.start(order);
                await(order, kind, part);
                return part == amount;
            }
        }
        return false;
    }

    @Override
    public void panel(Panel panel) {
        panel.counted(this.wanted, Component.translatable("gui.rttc.supplier_pipe.wanted"));
    }

    @Override
    public Component describe() {
        return !(this.level instanceof ServerLevel server) || !hasInventory(server) ? text("no_chest") : wants().isEmpty() ? text("supplied")
                : text("waits", wants().getFirst().left, wants().getFirst().kind.getHoverName());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("wanted", this.wanted.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("wanted")) { // not in what clients are sent
            this.wanted.deserializeNBT(registries, tag.getCompound("wanted"));
        }
    }
}
