package io.github.nishiki001.rttc.content.cultivator;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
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

/**
 * A hollow tower in the middle of a square field, which it looks after. Its bottom layer is in the ground, and the controller is flush in the wall above.
 * Hatches and modules go anywhere into the walls, only not into the layer of diffusers. A redstone signal at the controller stops it.
 */
public class CultivatorBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    /** 3, 4 and 5 blocks wide. */
    static final List<MultiblockPattern> SIZES = List.of(tower(1), tower(2), tower(3));
    /** Above the controller. */
    static final int DIFFUSERS = 2;

    public CultivatorBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(CultivatorBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    private static MultiblockPattern tower(int size) {
        int width = Field.towerWidth(size), left = (width - 1) / 2;
        String[] full = new String[width], walls = new String[width], diffusers = new String[width];
        Arrays.fill(full, "W".repeat(width));
        Arrays.fill(walls, "W" + ".".repeat(width - 2) + "W");
        Arrays.fill(diffusers, "D" + ".".repeat(width - 2) + "D");
        walls[0] = walls[width - 1] = full[0];
        diffusers[0] = diffusers[width - 1] = "D".repeat(width);
        String[] front = walls.clone();
        front[width - 1] = "W".repeat(left) + "C" + "W".repeat(width - left - 1);
        return MultiblockPattern.builder().layer(full).layer(front).layer(walls).layer(diffusers).layer(full)
                .controller('C').block('D', ModBlocks.DIFFUSER).clear('.')
                .wall('W', ModBlocks.WAXED_ADOBE_BRICKS, List.of(ModBlocks.ENERGY_HATCH, ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH, ModBlocks.HYGROMETER, ModBlocks.ACIDITY_SENSOR,
                        ModBlocks.CULTIVATOR_MOTOR))
                .build();
    }

    @Override
    public MultiblockPattern multiblock() {
        return SIZES.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    /** From 1 to 3, or 0 while none is complete. Looks for {@code likely} first. Also on the client, where the field is drawn. */
    public static int sizeAt(Level level, BlockPos controller, Direction facing, int likely) {
        if (likely > 0 && SIZES.get(likely - 1).status(level, controller, facing) == MultiblockPattern.Status.FORMED) {
            return likely;
        }
        for (int size = 1; size <= SIZES.size(); size++) {
            if (size != likely && SIZES.get(size - 1).status(level, controller, facing) == MultiblockPattern.Status.FORMED) {
                return size;
            }
        }
        return 0;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CultivatorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))
                && level.getBlockEntity(pos) instanceof CultivatorBlockEntity cultivator) {
            player.openMenu(cultivator);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof CultivatorBlockEntity cultivator) {
            cultivator.dropContents();
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
