package io.github.nishiki001.rttc.content.hologram;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The land around it as a small model of light. Each player's own game draws it from the land that it already knows. */
public class HologramTableBlock extends ElectricBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Each step shows twice as much. */
    public static final IntegerProperty ZOOM = IntegerProperty.create("zoom", 0, 2);
    /** The model is so many small squares wide. */
    public static final int CELLS = 48;
    private static final VoxelShape SHAPE = Shapes.or(box(2, 0, 2, 14, 2, 14), box(5, 2, 5, 11, 9, 11), box(0, 9, 0, 16, 13, 16));

    public HologramTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(ZOOM, 1));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(HologramTableBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, ZOOM);
    }

    /** How many blocks of land one square stands for, in both directions. */
    public static int scale(BlockState state) {
        return 1 << state.getValue(ZOOM);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (state.getValue(LIT)) {
                BlockState next = state.cycle(ZOOM);
                level.setBlock(pos, next, Block.UPDATE_CLIENTS);
                player.displayClientMessage(Component.translatable("message.rttc.hologram_table.shows", CELLS * scale(next)), true);
            } else {
                player.displayClientMessage(Component.translatable("message.rttc.hologram_table.no_power"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HologramTableBlockEntity(pos, state);
    }
}
