package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;

public class StampMillBlockEntity extends PounderBlockEntity<StampingRecipe> {
    public static final int POWER = 1600;
    public static final int TICKS = 240; // 3 s at 4 rad/s
    public static final int MIN_SPEED = 2;
    public static final int STAMPS = 3;
    private static final int TURN = 36; // ticks for one turn of the cams

    public StampMillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STAMP_MILL.get(), pos, state, ModRecipes.STAMPING.get(), POWER, TICKS, MIN_SPEED, SoundEvents.GRAVEL_BREAK, 360 / TURN);
    }

    /** One stamp after the other. */
    @Override
    protected void working(ServerLevel level) {
        if (level.getGameTime() % (TURN / STAMPS) == 0) {
            level.playSound(null, this.worldPosition, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.6F, 0.5F + 0.1F * level.random.nextFloat());
        }
    }
}
