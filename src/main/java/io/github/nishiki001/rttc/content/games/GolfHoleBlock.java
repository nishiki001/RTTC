package io.github.nishiki001.rttc.content.games;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A green with a cup in the middle, and a flag that takes any colour. */
public class GolfHoleBlock extends DyedBlock implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.join(Shapes.block(), box(4, 8, 4, 12, 16, 12), BooleanOp.ONLY_FIRST);

    public GolfHoleBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(GolfHoleBlock::new);
    }

    @Override
    public GolfHoleBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GolfHoleBlockEntity(pos, state);
    }

    /** One can point at all of it, also at the cup. */
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof GolfHoleBlockEntity hole) {
            hole.tell(player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
