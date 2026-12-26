package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.kinetic.GathererBlock;
import io.github.nishiki001.rttc.kinetic.ShaftHatchOwner;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Stands in front of a derrick, in which the drill goes down. What it digs comes out at the front, and its shaft goes into a hatch at the foot of the derrick. */
public class DrillBlock extends GathererBlock implements ShaftHatchOwner {
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("HHH", "H.H", "HHH", " C ")
            .layer("L L", " . ", "L L", "   ")
            .layer("L L", " . ", "L L", "   ")
            .layer("LBL", "BIB", "LBL", "   ")
            .controller('C').block('B', ModBlocks.BRONZE_CASING).wall('H', ModBlocks.BRONZE_CASING, List.of(ModBlocks.SHAFT_HATCH)).block('L', () -> ModBlocks.BRONZE_CASINGS.wall().get()).block('I', () -> Blocks.IRON_BLOCK).clear('.')
            .build();

    public DrillBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean connects(BlockState state, Direction side) {
        return ShaftHatchOwner.super.connects(state, side);
    }

    /** The open middle of the derrick, over the hole. */
    public static BlockPos hole(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), 2);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DrillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((DrillBlockEntity) be).clientTick() : super.getTicker(level, state, type);
    }
}
