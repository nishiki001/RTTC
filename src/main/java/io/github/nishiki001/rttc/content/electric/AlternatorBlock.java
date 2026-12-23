package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** A dynamo for a whole beam engine, which makes 1000 V. The shaft goes in at the front, and the cable leaves from the terminal at the back. */
public class AlternatorBlock extends FacingMachineBlock implements MultiblockController {
    static final int TERMINAL = 2; // blocks behind the controller
    static final int COILS = 5;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MTM", "WSW", "MCM")
            .layer("MMM", "WWW", "MMM")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).wall('W', ModBlocks.WINDING, List.of(ModBlocks.GOLD_WINDING, ModBlocks.SUPERCONDUCTING_WINDING)).block('S', ModBlocks.STEEL_BLOCK).block('T', ModBlocks.POWER_TERMINAL)
            .build();

    public AlternatorBlock(Properties properties) {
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
        return new AlternatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (l, pos, s, be) -> ((AlternatorBlockEntity) be).serverTick();
    }
}
