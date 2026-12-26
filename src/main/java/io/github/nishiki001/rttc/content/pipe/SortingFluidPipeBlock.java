package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;

/** The {@link SortingPipeBlock diamond pipe} for fluids. */
public class SortingFluidPipeBlock extends PipeShapeBlock implements EntityBlock {
    /** In mB a tick, as much as gold. */
    public static final int FLOW = FluidPipeMaterial.GOLD.flow;

    public SortingFluidPipeBlock(Properties properties) {
        super(RADIUS, Capabilities.FluidHandler.BLOCK, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(SortingFluidPipeBlock::new);
    }

    /** Others are found by what they take, as everything else around it. */
    @Override
    protected boolean isPipe(Block block) {
        return false;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SortingFluidPipeBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof SortingFluidPipeBlockEntity pipe) {
            player.openMenu(pipe);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Asked for when it starts to show something. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof SortingFluidPipeBlockEntity pipe) {
            if (pipe.isFlowing(level.getGameTime())) {
                level.scheduleTick(pos, this, FluidNetwork.SHOWN);
            } else {
                pipe.show(level, FluidStack.EMPTY);
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(FluidPipeBlock.carries(FLOW));
    }
}
