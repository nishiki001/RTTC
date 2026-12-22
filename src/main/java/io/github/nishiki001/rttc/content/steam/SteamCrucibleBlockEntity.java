package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.bronze.AlloyingRecipe;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlockEntity;
import io.github.nishiki001.rttc.content.bronze.CrucibleMenu;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Steam makes it hot, not bellows. One ingot more from the same metal, faster, so with less charcoal. */
public class SteamCrucibleBlockEntity extends CrucibleBlockEntity {
    public static final int TICKS_WITH_STEAM = 500; // 25 s

    public SteamCrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_CRUCIBLE.get(), pos, state, TICKS_WITH_STEAM, true);
    }

    @Override
    protected ItemStack result(AlloyingRecipe recipe) {
        return recipe.refined();
    }

    @Override
    protected int hottest(int bellows) {
        return useSteam() ? MAX_HEAT : HEAT[0];
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new CrucibleMenu(ModMenus.STEAM_CRUCIBLE.get(), containerId, inventory, this, this.data);
    }
}
