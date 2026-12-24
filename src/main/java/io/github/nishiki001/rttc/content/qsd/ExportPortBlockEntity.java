package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.content.desk.Stock;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Sends out what its pictures show, as long as there is some. A machine beside it that builds may help itself. */
public class ExportPortBlockEntity extends PortBlockEntity implements Panelled {
    /** The storage that has this port in its wall, and when it last said so. Not saved. */
    @Nullable
    private QuantumStorageBlockEntity storage;
    private long seen;

    public ExportPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.EXPORT_PORT.get(), pos, state);
    }

    /** What is behind it, or null without a whole storage that has power. */
    @Nullable
    public Stock stock(ServerLevel level) {
        return this.storage == null || this.storage.isRemoved() || level.getGameTime() - this.seen > QuantumStorageBlockEntity.WORK ? null : this.storage.stock(level);
    }

    /** One stack of each kind at most. */
    void export(ServerLevel level, QuantumStorageBlockEntity storage, QuantumStore store, Direction out) {
        this.storage = storage;
        this.seen = level.getGameTime();
        IItemHandler to = outside(level, out);
        for (int slot = 0; to != null && slot < SLOTS; slot++) {
            ItemStack kind = this.items.getStackInSlot(slot);
            int there = kind.isEmpty() ? 0 : Math.min(kind.getMaxStackSize(), store.count(kind));
            if (there == 0) {
                continue;
            }
            int left = ItemHandlerHelper.insertItemStacked(to, kind.copyWithCount(there), true).getCount();
            if (left < there) {
                ItemStack rest = ItemHandlerHelper.insertItemStacked(to, kind.copyWithCount(there - left), false);
                store.take(kind, there - left - rest.getCount());
            }
        }
    }

    @Override
    public void panel(Panel panel) {
        panel.pictures(this.items, Component.translatable("gui.rttc.export_port.wanted"));
    }
}
