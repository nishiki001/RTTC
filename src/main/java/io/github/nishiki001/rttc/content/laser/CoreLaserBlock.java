package io.github.nishiki001.rttc.content.laser;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A ring on the ground, and above it on four legs coils that press all their power through one lens, straight down. */
public class CoreLaserBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller back to the beam, and up to the lens. */
    public static final int TO_BEAM = 2, TO_LENS = 2;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("WWWWW", "W   W", "W   W", "W   W", "WWCWW")
            .layer("S   S", "     ", "     ", "     ", "S   S")
            .layer("S   S", "     ", "  L  ", "     ", "S   S")
            .layer("STTTS", "TNNNT", "TNNNT", "TNNNT", "STTTS")
            .layer("     ", " TTT ", " TNT ", " TTT ", "     ")
            .layer("     ", "     ", "  N  ", "     ", "     ")
            .controller('C').block('S', ModBlocks.STEEL_BEAM).block('L', ModBlocks.LASER_LENS).block('T', ModBlocks.TITANIUM_SHELL).block('N', ModBlocks.FUSION_COIL)
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public CoreLaserBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(CoreLaserBlock::new);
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

    /** Where the lens is. */
    static BlockPos lens(BlockPos controller, Direction facing) {
        return controller.relative(facing.getOpposite(), TO_BEAM).above(TO_LENS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CoreLaserBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CoreLaserBlockEntity laser) {
            for (int slot = 0; slot < laser.items.getSlots(); slot++) {
                popResource(level, pos, laser.items.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
