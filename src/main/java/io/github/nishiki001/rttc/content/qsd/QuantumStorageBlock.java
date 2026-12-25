package io.github.nishiki001.rttc.content.qsd;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.desk.DeskMenu;
import io.github.nishiki001.rttc.content.desk.Stock;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** The terminal of a cube of glass with storage units in it. The hatches and ports are anywhere in its walls. */
public class QuantumStorageBlock extends FacingElectricBlock implements MultiblockController, Stock.Keeper {
    /** While its ports have power. */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** How far from its bottom the terminal is. */
    private static final int UP = 1;
    /** Blocks along an edge. */
    static final List<Integer> EDGES = List.of(5, 7, 9);
    public static final List<MultiblockPattern> SIZES = EDGES.stream().map(QuantumStorageBlock::cube).toList();

    public QuantumStorageBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    private static MultiblockPattern cube(int edge) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder();
        for (int y = 0; y < edge; y++) {
            int layer = y;
            pattern.layer(IntStream.range(0, edge).mapToObj(row -> {
                StringBuilder line = new StringBuilder();
                for (int column = 0; column < edge; column++) {
                    int outer = (isOuter(layer, edge) ? 1 : 0) + (isOuter(row, edge) ? 1 : 0) + (isOuter(column, edge) ? 1 : 0);
                    line.append(layer == UP && row == edge - 1 && column == edge / 2 ? 'C' : outer == 0 ? 'U' : outer == 1 ? 'G' : 'M');
                }
                return line.toString();
            }).toArray(String[]::new));
        }
        return pattern.controller('C').block('M', ModBlocks.MACHINE_CASING).clear('U', List.of(ModBlocks.STORAGE_UNIT))
                .wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS, ModBlocks.MACHINE_CASING, ModBlocks.ITEM_HATCH, ModBlocks.EXPORT_PORT, ModBlocks.CRAFTING_PORT, ModBlocks.ENERGY_HATCH)).build();
    }

    private static boolean isOuter(int at, int edge) {
        return at == 0 || at == edge - 1;
    }

    /** The middle of its bottom. */
    static BlockPos bottom(BlockState state, BlockPos pos, int edge) {
        return pos.below(UP).relative(state.getValue(FACING).getOpposite(), edge / 2);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(QuantumStorageBlock::new);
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
        return new QuantumStorageBlockEntity(pos, state);
    }

    @Override
    public Stock stock(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof QuantumStorageBlockEntity storage ? storage.stock(level) : QuantumStorageBlockEntity.NOTHING;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING)) && level.getBlockEntity(pos) instanceof QuantumStorageBlockEntity storage) {
            if (storage.store(server) == null) {
                player.displayClientMessage(storage.describe(), true);
            } else {
                player.openMenu(state.getMenuProvider(level, pos));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Nullable
    @Override
    protected MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((id, inventory, player) -> new DeskMenu(ModMenus.QUANTUM_STORAGE.get(), id, inventory, Stock.Source.at(level, pos)), getName());
    }

    /** In creative mode it drops nothing by itself, and with it everything inside would be gone. As with vanilla's shulker boxes. */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof ServerLevel server && player.isCreative() && level.getBlockEntity(pos) instanceof QuantumStorageBlockEntity storage && storage.store(server) != null
                && storage.store(server).total() > 0) {
            Block.dropResources(state, level, pos, storage);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof QuantumStorageBlockEntity storage) {
            storage.leave(server);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
