package io.github.nishiki001.rttc.content.nuclear;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModParticles;
import javax.annotation.Nullable;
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

/** Round and hollow. Water goes in at the back of its foot, cooling water comes out at the sides, and a plume shows from far away that it works. */
public class CoolingTowerBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller to the middle, and how high it is. */
    static final int RADIUS = 3, HEIGHT = 8;
    private static final int PLUME_INTERVAL = 2;
    private static final String[] WIDE = {"  WWW  ", " W...W ", "W.....W", "W.....W", "W.....W", " W...W ", "  WWW  "};
    private static final String[] NARROW = {"       ", "  WWW  ", " W...W ", " W...W ", " W...W ", "  WWW  ", "       "};
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("  WIW  ", " W...W ", "W.....W", "O.....O", "W.....W", " W...W ", "  WCW  ")
            .layer(WIDE).layer(WIDE).layer(NARROW).layer(NARROW).layer(NARROW).layer(NARROW).layer(WIDE)
            .controller('C').block('W', () -> Blocks.LIGHT_GRAY_CONCRETE, () -> Blocks.WHITE_CONCRETE).block('I', ModBlocks.FLUID_HATCH).block('O', ModBlocks.FLUID_HATCH, () -> Blocks.LIGHT_GRAY_CONCRETE).clear('.')
            .build();

    public CoolingTowerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(CoolingTowerBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    static BlockPos middle(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite(), RADIUS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoolingTowerBlockEntity(pos, state);
    }

    /** The plume is no animateTick, which only knows blocks close to the player. */
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide) {
            return super.getTicker(level, state, type);
        }
        return !state.getValue(LIT) ? null : (l, pos, s, be) -> {
            if (l.getGameTime() % PLUME_INTERVAL == 0) {
                BlockPos top = middle(s, pos).above(HEIGHT);
                l.addAlwaysVisibleParticle(ModParticles.PLUME.get(), true, top.getX() + 0.5 + l.random.nextGaussian() * 0.6, top.getY() - 0.5, top.getZ() + 0.5 + l.random.nextGaussian() * 0.6,
                        l.random.nextGaussian() * 0.01, 0.07 + l.random.nextDouble() * 0.03, l.random.nextGaussian() * 0.01);
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }
}
