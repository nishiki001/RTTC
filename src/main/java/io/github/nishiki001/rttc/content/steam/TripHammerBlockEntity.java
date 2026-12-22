package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.state.BlockState;

public class TripHammerBlockEntity extends ProcessorBlockEntity<HammeringRecipe> {
    public static final int POWER = 800;
    public static final int TICKS = 160; // 2 s at 4 rad/s

    private final Spin cam = new Spin(18);
    private final MultiblockWatch watch = new MultiblockWatch(TripHammerBlock.PATTERN);

    public TripHammerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TRIP_HAMMER.get(), pos, state, ModRecipes.HAMMERING.get(), POWER, TICKS, SteamEngineBlockEntity.SPEED, SoundEvents.ANVIL_PLACE);
    }

    @Override
    protected boolean isWhole() {
        return this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(TripHammerBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    void clientTick() {
        this.cam.tick(getBlockState().getValue(KineticPart.TURNING));
    }

    /** How high the head is, from 0 to 1, for the renderer: lifted slowly, then it drops. */
    public float lift(float partialTick) {
        float turn = this.cam.angle(partialTick) / 360;
        return turn < 0 ? 0 : turn < 0.8F ? turn / 0.8F : Math.max(0, 1 - (turn - 0.8F) / 0.1F);
    }
}
