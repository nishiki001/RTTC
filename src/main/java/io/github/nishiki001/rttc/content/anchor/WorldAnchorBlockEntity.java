package io.github.nishiki001.rttc.content.anchor;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Holds a ticket for every chunk around it, which the level saves. It counts only the time in which it does. */
public class WorldAnchorBlockEntity extends BlockEntity implements Panelled, Described {
    public static final TicketController TICKETS = new TicketController(RTTC.id("world_anchor"));
    /** How many chunks it reaches in each direction. */
    public static final int REACH = 1;
    /** Ticks for one ender pearl: 4 hours. */
    public static final int PEARL = 4 * 60 * 60 * 20;
    private static final int MINUTE = 60 * 20, SAVE_INTERVAL = 100;

    public final ItemStackHandler pearls = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Items.ENDER_PEARL);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int left;

    public WorldAnchorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WORLD_ANCHOR.get(), pos, state);
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        boolean lit = getBlockState().getValue(WorldAnchorBlock.LIT), on = ServerSettings.WORLD_ANCHORS.get() && !level.hasNeighborSignal(this.worldPosition);
        if (on && this.left == 0 && !this.pearls.extractItem(0, 1, false).isEmpty()) {
            this.left = PEARL;
        }
        on &= this.left > 0;
        if (on && --this.left % SAVE_INTERVAL == 0) {
            level.blockEntityChanged(this.worldPosition);
        }
        if (on != lit) {
            hold(level, this.worldPosition, on);
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(WorldAnchorBlock.LIT, on));
            level.playSound(null, this.worldPosition, on ? SoundEvents.RESPAWN_ANCHOR_CHARGE : SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.BLOCKS, 0.7F, 1);
        }
    }

    static void hold(ServerLevel level, BlockPos pos, boolean hold) {
        ChunkPos.rangeClosed(new ChunkPos(pos), REACH).forEach(c -> TICKETS.forceChunk(level, pos, c.x, c.z, hold, true));
    }

    @Override
    public Component describe() {
        if (!ServerSettings.WORLD_ANCHORS.get()) {
            return Component.translatable("message.rttc.world_anchor.forbidden");
        }
        int minutes = this.left / MINUTE;
        return this.left == 0 ? Component.translatable("message.rttc.world_anchor.empty")
                : Component.translatable("message.rttc.world_anchor." + (getBlockState().getValue(WorldAnchorBlock.LIT) ? "on" : "off"), minutes / 60, minutes % 60, this.pearls.getStackInSlot(0).getCount());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("pearls", this.pearls.serializeNBT(registries));
        tag.putInt("left", this.left);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.pearls.deserializeNBT(registries, tag.getCompound("pearls"));
        this.left = tag.getInt("left");
    }

    @Override
    public void panel(Panel panel) {
        panel.in(this.pearls, 0).gauge(Panel.Look.ENERGY, () -> (double) this.left / PEARL, this::describe);
    }
}
