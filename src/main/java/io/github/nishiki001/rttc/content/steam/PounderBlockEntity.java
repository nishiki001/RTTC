package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.ProcessingRecipe;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class PounderBlockEntity<R extends ProcessingRecipe> extends ProcessorBlockEntity<R> implements Panelled {
    private final Spin cam;
    private final MultiblockWatch watch;

    /** degrees is how far its cam turns in a tick; the rest is as in {@link ProcessorBlockEntity}. */
    protected PounderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<R> recipes, int power, int ticks, int minSpeed, SoundEvent sound,
            int degrees) {
        super(type, pos, state, recipes, power, ticks, minSpeed, sound);
        this.cam = new Spin(degrees);
        this.watch = new MultiblockWatch(((MultiblockController) state.getBlock()).multiblock());
    }

    @Override
    protected boolean isWhole() {
        return this.watch.whileRunning(this.level, this.worldPosition, getBlockState().getValue(PounderBlock.FACING)) == MultiblockPattern.Status.FORMED;
    }

    void clientTick() {
        this.cam.tick(getBlockState().getValue(KineticPart.TURNING));
    }

    /** How far the cam has turned, from 0 to 1. */
    public float turn(float partialTick) {
        return Math.max(0, this.cam.angle(partialTick) / 360);
    }

    /** How high a head is, from 0 to 1, when its cam has turned this far: lifted slowly, then it drops. */
    public static float lift(float turn) {
        return turn < 0.8F ? turn / 0.8F : Math.max(0, 1 - (turn - 0.8F) / 0.1F);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.BRONZE;
    }
}
