package io.github.nishiki001.rttc.content.nuclear;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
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

/** Steam in at the top, 1000 V out of the terminal at the back, and no shaft in between. */
public class SteamTurbineBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    static final int TERMINAL = 3; // blocks behind the controller
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MMM", "MMM", "MMM", "MMM")
            .layer("MTM", "G.G", "G.G", "MCM")
            .layer("MMM", "MMM", "MHM", "MMM")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).block('G', () -> Blocks.GLASS).block('T', ModBlocks.POWER_TERMINAL).block('H', ModBlocks.FLUID_HATCH).clear('.')
            .build();

    public SteamTurbineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SteamTurbineBlock::new);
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

    static BlockPos steamHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite()).above();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SteamTurbineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((SteamTurbineBlockEntity) be).spin.tick(s.getValue(LIT)) : super.getTicker(level, state, type);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))
                && level.getBlockEntity(pos) instanceof SteamTurbineBlockEntity turbine) {
            player.displayClientMessage(turbine.describe(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(4) == 0) {
            level.playLocalSound(pos, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 0.2F, 1.6F, false);
        }
    }
}
