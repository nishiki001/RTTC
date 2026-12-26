package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A closed block of steel with two rows of cylinders on it. Diesel in at the back, and the shaft comes out of the controller's front. */
public class DieselEngineBlock extends FacingMachineBlock implements MultiblockController {
    static final int LENGTH = 3; // from the controller to the back
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MMM", "MMM", "MMM", "MCM")
            .layer("MHM", "MMM", "MMM", "MMM")
            .layer("Z Z", "Z Z", "Z Z", "Z Z")
            .controller('C').block('M', ModBlocks.STEEL_CASING).block('Z', ModBlocks.ENGINE_CYLINDER).block('H', ModBlocks.FLUID_HATCH)
            .build();

    public DieselEngineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return side == state.getValue(FACING);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DieselEngineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((DieselEngineBlockEntity) be).spin.tick(s.getValue(TURNING)) : (l, pos, s, be) -> ((DieselEngineBlockEntity) be).serverTick();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(TURNING)) {
            level.playLocalSound(pos, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 0.12F, 0.5F, false);
            Direction back = state.getValue(FACING).getOpposite();
            BlockPos valley = pos.above(2).relative(back, random.nextInt(LENGTH + 1)); // between the rows
            level.addParticle(ParticleTypes.LARGE_SMOKE, valley.getX() + 0.5, valley.getY() + 0.3, valley.getZ() + 0.5, 0, 0.06, 0);
        }
    }
}
