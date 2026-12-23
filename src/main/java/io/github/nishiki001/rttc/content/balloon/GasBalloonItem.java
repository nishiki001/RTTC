package io.github.nishiki001.rttc.content.balloon;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Full of gas. Goes on a fence, on an animal or a friend, or on a string in the hand. */
public class GasBalloonItem extends Item {
    public GasBalloonItem(Properties properties) {
        super(properties);
    }

    /** For its picture. */
    public static int colour(ItemStack stack) {
        return stack.getOrDefault(DataComponents.BASE_COLOR, DyeColor.RED).getTextureDiffuseColor();
    }

    /** Before the fence looks for animals on a lead. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!level.getBlockState(pos).is(BlockTags.FENCES)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            GasBalloon.tie(level, LeashFenceKnotEntity.getOrCreateKnot(level, pos), stack);
            stack.consume(1, context.getPlayer());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.level().isClientSide) {
            GasBalloon.tie(player.level(), target, stack);
            player.getItemInHand(hand).consume(1, player); // in creative the stack here is a copy
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            GasBalloon.tie(level, player, stack);
            stack.consume(1, player);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
