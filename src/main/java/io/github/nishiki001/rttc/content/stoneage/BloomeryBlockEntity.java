package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.hearth.HearthBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;

/** Each ore burns {@link #TICKS_PER_ORE} ticks of charcoal and becomes an iron ingot. */
public class BloomeryBlockEntity extends HearthBlockEntity {
    public static final int ORE = 0, FUEL = 1, OUTPUT = 2, SLOTS = 3;
    public static final int TICKS_PER_ORE = TICKS_PER_CHARCOAL;
    private static final ItemStack RESULT = new ItemStack(Items.IRON_INGOT);

    public BloomeryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOOMERY.get(), pos, state, 1, TICKS_PER_ORE);
    }

    @Override
    protected ItemStack result() {
        return getItem(ORE).is(ModTags.BLOOMERY_ORES) ? RESULT : ItemStack.EMPTY;
    }

    @Override
    protected void consume() {
        getItem(ORE).shrink(1);
    }

    @Override
    protected boolean acceptsInput(int slot, ItemStack stack) {
        return stack.is(ModTags.BLOOMERY_ORES);
    }

    /** Air makes it go twice as fast, not cheaper, however many bellows there are. */
    @Override
    protected void tickLit(int bellows) {
        burn(true);
        if (bellows > 0 && isLit()) {
            burn(true);
        }
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BloomeryMenu(containerId, inventory, this, this.data);
    }
}
