package io.github.nishiki001.rttc.content.biofuel;

import io.github.nishiki001.rttc.content.oil.StirredTankBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

/** Turns whatever rots in a composter into ethanol: the better it does there, the more there is in it. What is left is mulch, for the next harvest. */
public class FermenterBlockEntity extends StirredTankBlockEntity {
    public static final int WATTS = 1000, AMOUNT = 50;
    /** In mB of ethanol from something that always fills a composter. */
    private static final int BEST = 100;
    /** In mB of ethanol for one mulch. */
    public static final int REST = 250;

    /** Only comes out. If it is full, what is left over is lost. */
    public final ItemStackHandler mulch = new ItemStackHandler() {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IItemHandler items = new CombinedInvWrapper(this.input, this.mulch);
    private int rest;

    public FermenterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FERMENTER.get(), pos, state, ModFluids.ETHANOL.source, WATTS, AMOUNT);
    }

    @Override
    protected int worth(ItemStack stack) {
        Compostable compostable = stack.getItemHolder().getData(NeoForgeDataMaps.COMPOSTABLES);
        return compostable == null ? 0 : Math.round(compostable.chance() * BEST);
    }

    @Override
    protected void made(int amount) {
        this.rest += amount;
        for (; this.rest >= REST; this.rest -= REST) {
            ItemStack there = this.mulch.getStackInSlot(0);
            if (there.getCount() < ModItems.MULCH.get().getDefaultMaxStackSize()) {
                this.mulch.setStackInSlot(0, new ItemStack(ModItems.MULCH.get(), there.getCount() + 1));
            }
        }
    }

    @Override
    protected IItemHandler items() {
        return this.items;
    }

    @Override
    protected void dropItems(Level level) {
        super.dropItems(level);
        Block.popResource(level, this.worldPosition, this.mulch.getStackInSlot(0));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.out(this.mulch, 0);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("mulch", this.mulch.serializeNBT(registries));
        tag.putInt("rest", this.rest);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("mulch")) {
            this.mulch.deserializeNBT(registries, tag.getCompound("mulch"));
        }
        this.rest = tag.getInt("rest");
    }
}
