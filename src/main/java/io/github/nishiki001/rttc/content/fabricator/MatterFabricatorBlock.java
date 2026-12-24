package io.github.nishiki001.rttc.content.fabricator;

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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

/** A chamber of glass between two coils, with what is copied floating in its middle. */
public class MatterFabricatorBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** From the controller back to the middle, and as far up. */
    public static final int RADIUS = 2;
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MWWWM", "WRRRW", "WRNRW", "WRRRW", "MWCWM")
            .layer("MGGGM", "G...G", "G...G", "G...G", "MGGGM")
            .layer("MGGGM", "G...G", "G...G", "G...G", "MGGGM")
            .layer("MGGGM", "G...G", "G...G", "G...G", "MGGGM")
            .layer("MMMMM", "MRRRM", "MRNRM", "MRRRM", "MMMMM")
            .controller('C').clear('.').block('M', ModBlocks.MACHINE_CASING).block('R', ModBlocks.REACTOR_CASING).block('N', ModBlocks.WINDING).wall('G', () -> Blocks.GLASS, List.of(ModBlocks.REINFORCED_GLASS))
            .wall('W', ModBlocks.MACHINE_CASING, List.of(ModBlocks.BANK_TERMINAL, ModBlocks.ITEM_HATCH))
            .build();

    public MatterFabricatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(MatterFabricatorBlock::new);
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

    static BlockPos middle(BlockPos controller, Direction facing) {
        return controller.relative(facing.getOpposite(), RADIUS).above(RADIUS);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MatterFabricatorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MatterFabricatorBlockEntity fabricator) {
            for (int slot = 0; slot < fabricator.items.getSlots(); slot++) {
                popResource(level, pos, fabricator.items.getStackInSlot(slot));
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
