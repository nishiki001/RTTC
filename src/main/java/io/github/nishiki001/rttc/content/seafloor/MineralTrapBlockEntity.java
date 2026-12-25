package io.github.nishiki001.rttc.content.seafloor;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.geothermal.SteamHoodBlock;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Metal for ever out of the hot water of a black smoker, a piece now and then. The metal only settles where that meets the cold sea, so it has to stand in water. */
public class MineralTrapBlockEntity extends BlockEntity implements Panelled, Described {
    public static final ResourceKey<LootTable> TABLE = ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("mineral_trap"));
    /** In ticks, for one piece. */
    public static final int EVERY = 20 * 20;
    static final int SLOTS = 9;

    public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final Neighbours<IItemHandler> inventories = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK);

    public MineralTrapBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MINERAL_TRAP.get(), pos, state);
    }

    void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), EVERY) == 0) {
            work((ServerLevel) this.level);
        }
    }

    void work(ServerLevel level) {
        if (isOnVent() && isInWater()) {
            LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
            for (ItemStack stack : level.getServer().reloadableRegistries().getLootTable(TABLE).getRandomItems(params)) {
                put(stack);
            }
        }
        IItemHandler above = this.inventories.at(level, Direction.UP);
        for (int slot = 0; slot < SLOTS && above != null; slot++) {
            ItemStack stack = this.items.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                this.items.setStackInSlot(slot, ItemHandlerHelper.insertItemStacked(above, stack.copy(), false));
            }
        }
    }

    /** What has no room is washed away. */
    private void put(ItemStack stack) {
        for (int slot = 0; slot < SLOTS && !stack.isEmpty(); slot++) {
            ItemStack there = this.items.getStackInSlot(slot);
            if (there.isEmpty() || ItemStack.isSameItemSameComponents(there, stack)) {
                int fits = Math.min(stack.getCount(), stack.getMaxStackSize() - there.getCount());
                if (fits > 0) {
                    this.items.setStackInSlot(slot, stack.copyWithCount(there.getCount() + fits));
                    stack.shrink(fits);
                }
            }
        }
    }

    private boolean isOnVent() {
        return this.level.getBlockState(this.worldPosition.below()).is(ModBlocks.SMOKER_VENT);
    }

    private boolean isInWater() {
        return getBlockState().getValue(SteamHoodBlock.WATERLOGGED);
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.mineral_trap." + (!isOnVent() ? "no_vent" : !isInWater() ? "dry" : "running"), EVERY / 20);
    }

    /** What is inside, when the block breaks. */
    void drop() {
        for (int slot = 0; slot < SLOTS; slot++) {
            Block.popResource(this.level, this.worldPosition, this.items.getStackInSlot(slot));
        }
    }

    @Override
    public void panel(Panel panel) {
        for (int slot = 0; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("out", this.items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("out"));
    }
}
