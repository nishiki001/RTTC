package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.ItemStackHandler;

/** One slot of fuel for a boiler. Coal goes in and stays in. */
public class CoalBunker extends ItemStackHandler {
    private final Runnable changed;

    public CoalBunker(Runnable changed) {
        super(1);
        this.changed = changed;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.is(ModTags.BOILER_FUEL) && stack.getBurnTime(RecipeType.SMELTING) > 0;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.changed.run();
    }

    public int count() {
        return getStackInSlot(0).getCount();
    }

    /** Takes one piece and returns for how many ticks it burns, 0 if there is none. */
    public int burnOne() {
        ItemStack coal = getStackInSlot(0);
        if (coal.isEmpty()) {
            return 0;
        }
        int ticks = coal.getBurnTime(RecipeType.SMELTING);
        setStackInSlot(0, coal.copyWithCount(coal.getCount() - 1));
        return ticks;
    }
}
