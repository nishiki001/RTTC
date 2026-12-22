package io.github.nishiki001.rttc.content.electric;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockFeedback;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Strikes monsters around it with lightning. Needs 1000 V. */
public class TeslaCoilBlock extends ElectricBlock implements MultiblockController {
    static final int HEIGHT = 3; // of the ball above the controller
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder().layer("C").layer("W").layer("W").layer("B")
            .controller('C').block('W', ModBlocks.WINDING).block('B', () -> Blocks.COPPER_BLOCK).build();
    static final Direction FRONT = Direction.NORTH; // it looks the same from every side

    public TeslaCoilBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(TeslaCoilBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TeslaCoilBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && MultiblockFeedback.check(server, player, this, pos, FRONT) && level.getBlockEntity(pos) instanceof TeslaCoilBlockEntity coil) {
            player.displayClientMessage(coil.describe(), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
