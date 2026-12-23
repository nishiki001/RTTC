package io.github.nishiki001.rttc.content.scrap;

import io.github.nishiki001.rttc.electric.ElectricProcessorBlockEntity;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Grinds anything at all to scrap. It has no recipes: whatever it is, it takes the same amount of it. */
public class RecyclerBlockEntity extends ElectricProcessorBlockEntity {
    public static final int WATTS = 200, TICKS = 60;
    /** Of the same item for one scrap. Of what doesn't stack, one is enough. */
    public static final int ITEMS = 8;

    public RecyclerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RECYCLER.get(), pos, state, Voltage.LOW, WATTS, TICKS, SoundEvents.ITEM_BREAK);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return stack.isEmpty() || stack.is(ModItems.SCRAP) || stack.is(ModItems.SCRAP_BOX) || holdsSomething(stack) ? Optional.empty()
                : Optional.of(new Made(ModItems.SCRAP.toStack(), Math.min(ITEMS, stack.getMaxStackSize())));
    }

    /** Nobody wants a full crate or backpack in there. */
    private static boolean holdsSomething(ItemStack stack) {
        return stack.has(ModDataComponents.CRATE) || stack.has(DataComponents.CONTAINER_LOOT) || stack.has(DataComponents.BLOCK_ENTITY_DATA)
                || stack.has(DataComponents.CONTAINER) && stack.get(DataComponents.CONTAINER).nonEmptyItems().iterator().hasNext()
                || stack.has(DataComponents.BUNDLE_CONTENTS) && !stack.get(DataComponents.BUNDLE_CONTENTS).isEmpty();
    }
}
