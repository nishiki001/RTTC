package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

public class TripHammerBlockEntity extends PounderBlockEntity<HammeringRecipe> {
    public static final int POWER = 800;
    public static final int TICKS = 160; // 2 s at 4 rad/s

    public TripHammerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRIP_HAMMER.get(), pos, state, ModRecipes.HAMMERING.get(), POWER, TICKS, SteamEngineBlockEntity.SPEED, SoundEvents.ANVIL_PLACE, 18);
    }
}
