package io.github.nishiki001.rttc.content.windpower;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** The front of the foot. On that stands a mast, one of three heights, and the blades turn in front of its top, right above this block. 1000 V from the terminal at the back. */
public class WindTurbineBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** In blocks, by size. */
    private static final int[] MASTS = {12, 18, 24};
    static final List<MultiblockPattern> SIZES = Stream.of(0, 1, 2).map(size -> turbine(MASTS[size])).toList();
    static final int TERMINAL = 2; // blocks behind the controller

    public WindTurbineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    private static MultiblockPattern turbine(int mast) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder().layer("MTM", "MMM", "MCM");
        for (int i = 0; i < mast; i++) {
            pattern.layer("   ", " W ", "   ");
        }
        return pattern.layer("   ", " M ", " . ").controller('C').block('M', ModBlocks.MACHINE_CASING).block('T', ModBlocks.POWER_TERMINAL)
                .block('W', () -> Blocks.WHITE_CONCRETE, () -> Blocks.LIGHT_GRAY_CONCRETE).clear('.').build();
    }

    /** Where the blades turn. */
    public static BlockPos hub(BlockPos pos, int size) {
        return pos.above(MASTS[size] + 1);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(WindTurbineBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return SIZES.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WindTurbineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((WindTurbineBlockEntity) be).spin.tick(s.getValue(LIT)) : super.getTicker(level, state, type);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
