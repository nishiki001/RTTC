package io.github.nishiki001.rttc.content.ender;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** All of one colour have the same liquid in them. */
public class EnderTankBlock extends EnderBlock {
    public EnderTankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(EnderTankBlock::new);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent()) {
            if (level instanceof ServerLevel server) {
                FluidUtil.interactWithFluidHandler(player, hand, EnderChannels.of(server).fluid(state.getValue(COLOUR)));
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            player.displayClientMessage(describe(server, pos), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public Component describe(ServerLevel level, BlockPos pos) {
        FluidTank tank = EnderChannels.of(level).fluid(level.getBlockState(pos).getValue(COLOUR));
        return super.describe(level, pos).copy().append(". ").append(tank.isEmpty() ? Component.translatable("message.rttc.ender_tank.empty")
                : Component.translatable("message.rttc.ender_tank", tank.getFluid().getHoverName(), tank.getFluidAmount() / 1000, EnderChannels.BUCKETS));
    }
}
