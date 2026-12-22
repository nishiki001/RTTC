package io.github.nishiki001.rttc.content.steel;

import io.github.nishiki001.rttc.hearth.HearthBlockEntity;
import io.github.nishiki001.rttc.hearth.HearthFuel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/** An iron ingot and a piece of coke become steel. Steam blows the fire: that goes faster, but takes as much coke. */
public class BlastFurnaceBlockEntity extends HearthBlockEntity {
    public static final int IRON = 0, FUEL = 1, OUTPUT = 2, SLOTS = 3;
    public static final int TICKS_PER_INGOT = TICKS_PER_FUEL;
    private static final int STEAM_SPEED = 3;
    public static final int TICKS_WITH_STEAM = TICKS_PER_INGOT / STEAM_SPEED; // 20 s

    public BlastFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLAST_FURNACE.get(), pos, state, 1, TICKS_PER_INGOT, true);
    }

    @Override
    protected HearthFuel fuelKind() {
        return HearthFuel.COKE;
    }

    @Override
    protected ItemStack result() {
        return getItem(IRON).is(Tags.Items.INGOTS_IRON) ? new ItemStack(ModItems.STEEL_INGOT.get()) : ItemStack.EMPTY;
    }

    @Override
    protected void consume() {
        getItem(IRON).shrink(1);
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return stack.is(Tags.Items.INGOTS_IRON);
    }

    @Override
    protected void tickLit(int bellows) {
        for (int i = useSteam() ? STEAM_SPEED : 1; i > 0 && isLit(); i--) {
            burn(1);
        }
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BlastFurnaceMenu(containerId, inventory, this, this.data);
    }
}
