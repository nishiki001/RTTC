package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A steam engine as big as a house. The shaft comes out of the controller's front; the cylinder stands at the back, over the hatch for the steam. */
public class BeamEngineBlock extends SteamEngineBlock implements MultiblockController {
    /** The cylinder, the pillar that carries the beam, and room for the beam and the flywheel. */
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("BHB", "BBB", "BCB")
            .layer(" B ", " S.", " ..")
            .layer(" B ", " S.", " ..")
            .layer(" . ", " . ", " . ")
            .controller('C').block('B', ModBlocks.BRONZE_CASING).block('S', ModBlocks.STEEL_BLOCK).block('H', ModBlocks.FLUID_HATCH).clear('.')
            .build();

    public BeamEngineBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.getMainHandItem().isEmpty() && level instanceof ServerLevel server && !MultiblockFeedback.check(server, player, this, pos, state.getValue(FACING))) {
            return InteractionResult.CONSUME;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BeamEngineBlockEntity(pos, state);
    }
}
