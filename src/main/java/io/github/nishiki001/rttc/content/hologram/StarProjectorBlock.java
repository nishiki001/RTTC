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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A night sky on the walls and the ceiling around it. Each player's own game finds out where the stars fall. */
public class StarProjectorBlock extends ElectricBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** Whether the constellations have lines. */
    public static final BooleanProperty LINES = BooleanProperty.create("lines");
    /** How far away a wall may be, in blocks, and how high above the floor the light comes from. */
    public static final int RANGE = 24;
    public static final double LAMP = 10 / 16.0;
    private static final VoxelShape SHAPE = Shapes.or(box(4, 0, 4, 12, 2, 12), box(3, 5, 3, 13, 15, 13), box(6, 2, 6, 10, 5, 10));

    public StarProjectorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(LINES, true));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(StarProjectorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, LINES);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            if (state.getValue(LIT)) {
                level.setBlock(pos, state.cycle(LINES), Block.UPDATE_CLIENTS);
            } else {
                player.displayClientMessage(Component.translatable("message.rttc.hologram_table.no_power"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StarProjectorBlockEntity(pos, state);
    }
}
