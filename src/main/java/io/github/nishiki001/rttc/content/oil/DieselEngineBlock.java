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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Four pistons that one can see from above and through the glass. Diesel in at the top of the back, and the shaft comes out of the controller's front. */
public class DieselEngineBlock extends FacingMachineBlock implements MultiblockController {
    static final int LENGTH = 3; // from the controller to the back
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MMM", "MMM", "MMM", "MCM")
            .layer("MHM", "G.G", "G.G", "MMM")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS).block('H', ModBlocks.FLUID_HATCH).clear('.')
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
            BlockPos cylinder = pos.above().relative(back, 1 + random.nextInt(2));
            level.addParticle(ParticleTypes.LARGE_SMOKE, cylinder.getX() + 0.5, cylinder.getY() + 1.1, cylinder.getZ() + 0.5, 0, 0.06, 0);
        }
    }
}
