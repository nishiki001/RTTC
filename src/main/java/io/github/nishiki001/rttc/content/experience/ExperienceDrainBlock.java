package io.github.nishiki001.rttc.content.experience;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import java.util.List;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/** Right-click: one level in. Sneaking: one level back. Orbs that lie on it go in, too. Nothing about it ticks. */
public class ExperienceDrainBlock extends Block implements EntityBlock {
    public ExperienceDrainBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ExperienceDrainBlockEntity(pos, state);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof ExperienceOrb orb && orb.isAlive() && level.getBlockEntity(pos) instanceof ExperienceDrainBlockEntity drain && drain.take(orb)) {
            level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.2F, 0.6F + level.random.nextFloat() * 0.3F);
        }
        super.stepOn(level, pos, state, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        int points = stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).getAmount() / Experience.POINT;
        if (points > 0) {
            lines.add(ExperienceDrainBlockEntity.describe(points).copy().withStyle(ChatFormatting.GRAY));
        }
    }

    /** Buckets, tanks and glass bottles. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ExperienceDrainBlockEntity drain)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!stack.is(Items.GLASS_BOTTLE)) {
            return MachineFilling.use(stack, level, player, hand, drain.tank, EmptyItemHandler.INSTANCE);
        }
        if (!level.isClientSide) {
            if (drain.fillBottle()) {
                player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(Items.EXPERIENCE_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1, 1);
            } else {
                player.displayClientMessage(drain.describe(), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ExperienceDrainBlockEntity drain) {
            if (player.getMainHandItem().isEmpty() && (player.isSecondaryUseActive() ? drain.give(player) : drain.take(player))) {
                level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.5F, player.isSecondaryUseActive() ? 1.2F : 0.6F);
            }
        }
        return Described.use(level, pos, player);
    }
}
