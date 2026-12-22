package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.BloomeryMenu;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

/** With steam it is four times as fast and gets twice as much out of the charcoal; without, it is a plain bloomery. */
public class SteamBloomeryBlockEntity extends BloomeryBlockEntity {
    /** Charcoal burns this much faster, and each tick of it does this much more work. */
    private static final int BURN_SPEED = 2, WORK = 2;
    public static final int TICKS_WITH_STEAM = TICKS_PER_ORE / (BURN_SPEED * WORK); // 15 s

    public SteamBloomeryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STEAM_BLOOMERY.get(), pos, state, true);
    }

    @Override
    protected void tickLit(int bellows) {
        if (!useSteam()) {
            burn(1);
            return;
        }
        for (int i = 0; i < BURN_SPEED && isLit(); i++) {
            burn(WORK);
        }
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new BloomeryMenu(ModMenus.STEAM_BLOOMERY.get(), containerId, inventory, this, this.data);
    }
}
