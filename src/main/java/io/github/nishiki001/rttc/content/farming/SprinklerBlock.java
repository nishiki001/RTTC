package io.github.nishiki001.rttc.content.farming;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** Rains on the field around it. Takes water from below or above; a redstone signal turns it off. */
public class SprinklerBlock extends BaseEntityBlock {
    /** Whether water comes out. */
    public static final BooleanProperty RUNNING = BooleanProperty.create("running");
    private static final VoxelShape SHAPE = box(4, 0, 4, 12, 16, 12);
    private static final int DROPS = 3;

    public SprinklerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(RUNNING, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SprinklerBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(RUNNING);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SprinklerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.SPRINKLER.get(), level.isClientSide ? (l, pos, s, sprinkler) -> spray(l, pos, s) : (l, pos, s, sprinkler) -> sprinkler.serverTick((ServerLevel) l));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    /** Drops all over the field, and a jet to four sides that turns. */
    private static void spray(Level level, BlockPos pos, BlockState state) {
        if (!state.getValue(RUNNING)) {
            return;
        }
        RandomSource random = level.random;
        double x = pos.getX() + 0.5, y = pos.getY() + 1.05, z = pos.getZ() + 0.5;
        for (int i = 0; i < DROPS; i++) {
            level.addParticle(ParticleTypes.FALLING_WATER, x + (random.nextDouble() - 0.5) * 2 * SprinklerBlockEntity.RANGE, y + random.nextDouble() * 0.6,
                    z + (random.nextDouble() - 0.5) * 2 * SprinklerBlockEntity.RANGE, 0, 0, 0);
        }
        for (int side = 0; side < 4; side++) {
            double angle = level.getGameTime() * 0.15 + side * Math.PI / 2;
            level.addParticle(ParticleTypes.SPLASH, x + Math.cos(angle) * 0.3, y, z + Math.sin(angle) * 0.3, Math.cos(angle) * 0.3, 0.1, Math.sin(angle) * 0.3);
        }
    }
}
