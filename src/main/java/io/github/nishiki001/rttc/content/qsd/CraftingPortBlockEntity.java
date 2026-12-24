package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.content.teleport.Linkable;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Linked with one automatic workbench: what that makes, the device can order. The ingredients wait in here until the pipe takes them. */
public class CraftingPortBlockEntity extends PortBlockEntity implements Linkable, Described {
    @Nullable
    private GlobalPos target;

    public CraftingPortBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRAFTING_PORT.get(), pos, state);
    }

    @Nullable
    private WorkbenchBlockEntity workbench(ServerLevel level) {
        LevelChunk chunk = this.target == null ? null : BlockNetworks.loadedChunk(level, this.target.pos());
        return chunk != null && chunk.getBlockEntity(this.target.pos()) instanceof WorkbenchBlockEntity workbench ? workbench : null;
    }

    /** What its workbench makes, or null if it makes nothing, is gone or isn't loaded. */
    @Nullable
    WorkbenchBlockEntity.Pattern pattern(ServerLevel level) {
        WorkbenchBlockEntity workbench = workbench(level);
        return workbench == null ? null : workbench.pattern();
    }

    boolean isEmpty() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (!this.items.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** Only while it is empty. */
    void load(List<ItemStack> ingredients) {
        for (int slot = 0; slot < ingredients.size(); slot++) {
            this.items.setStackInSlot(slot, ingredients.get(slot));
        }
    }

    void send(ServerLevel level, Direction out) {
        IItemHandler to = isEmpty() ? null : outside(level, out);
        for (int slot = 0; to != null && slot < SLOTS; slot++) {
            ItemStack stack = this.items.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                this.items.setStackInSlot(slot, ItemHandlerHelper.insertItemStacked(to, stack.copy(), false));
            }
        }
    }

    @Nullable
    @Override
    public GlobalPos target() {
        return this.target;
    }

    @Override
    public void setTarget(@Nullable GlobalPos target) {
        this.target = target;
        setChanged();
    }

    @Override
    public boolean fits(Linkable other) {
        return other instanceof WorkbenchBlockEntity workbench && workbench.getLevel() == this.level;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.crafting_port.";
        if (this.target == null || !(this.level instanceof ServerLevel server)) {
            return Component.translatable(key + "not_linked");
        }
        WorkbenchBlockEntity.Pattern pattern = pattern(server);
        return pattern == null ? Component.translatable(key + "nothing") : Component.translatable(key + "makes", pattern.result().getHoverName());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.target != null) {
            GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, this.target).ifSuccess(pos -> tag.put("target", pos));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.target = GlobalPos.CODEC.parse(NbtOps.INSTANCE, tag.getCompound("target")).result().orElse(null);
    }
}
