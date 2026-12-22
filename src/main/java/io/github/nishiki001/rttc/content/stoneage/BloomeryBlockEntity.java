package io.github.nishiki001.rttc.content.stoneage;

import net.minecraft.world.level.block.entity.BlockEntityType;
import io.github.nishiki001.rttc.registry.ModMenus;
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
    private static final int BELLOWS_SPEED = 2;
    private static final ItemStack RESULT = new ItemStack(Items.IRON_INGOT);

    public BloomeryBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.BLOOMERY.get(), pos, state, false);
    }

    protected BloomeryBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean steam) {
        super(type, pos, state, 1, TICKS_PER_ORE, steam);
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

    /** Air makes it go faster, not cheaper: twice as fast with bellows, however many there are. */
    @Override
    protected void tickLit(int bellows) {
        for (int i = bellows > 0 ? BELLOWS_SPEED : 1; i > 0 && isLit(); i--) {
            burn(1);
        }
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BloomeryMenu(ModMenus.BLOOMERY.get(), containerId, inventory, this, this.data);
    }
}
