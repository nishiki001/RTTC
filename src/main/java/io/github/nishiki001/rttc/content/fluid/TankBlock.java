package io.github.nishiki001.rttc.content.fluid;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/** A clear cube of one fluid, which can be seen in it. Broken, it keeps what is inside. */
public class TankBlock extends TransparentBlock implements EntityBlock {
    public final TankMaterial material;

    public TankBlock(TankMaterial material, Properties properties) {
        super(properties);
        this.material = material;
    }

    @Override
    protected MapCodec<? extends TransparentBlock> codec() {
        return simpleCodec(properties -> new TankBlock(this.material, properties));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TankBlockEntity(pos, state);
    }

    /** Buckets and everything else that holds fluid. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
            BlockHitResult hit) {
        if (FluidUtil.getFluidHandler(stack.copyWithCount(1)).isEmpty() || !(level.getBlockEntity(pos) instanceof TankBlockEntity tank)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            FluidUtil.interactWithFluidHandler(player, hand, tank.tank);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide); // even when full, or the water would be poured over it
    }

    /** Tells what is in it. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TankBlockEntity tank) {
            player.displayClientMessage(TankItem.describe(tank.tank.getFluid(), this.material), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TankBlockEntity tank ? tank.signal() : 0;
    }
}
