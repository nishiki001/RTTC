package io.github.nishiki001.rttc.content.builder;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Puts another layer on a wall or floor, out of the same blocks from the inventory. Each is placed as if the player had done it by hand, with all rules for that. */
public class BuildersWandItem extends Item {
    public static final int MOST = 16;
    private static final int PAUSE = 5;

    public BuildersWandItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        Block block = level.getBlockState(context.getClickedPos()).getBlock();
        if (player == null || block instanceof EntityBlock || !(block.asItem() instanceof BlockItem item)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        int placed = extend(level, player, context.getHand(), item, context.getClickedPos(), context.getClickedFace(), context.getClickLocation().subtract(Vec3.atLowerCornerOf(context.getClickedPos())));
        if (placed > 0) {
            player.getCooldowns().addCooldown(this, PAUSE);
            if (player instanceof ServerPlayer server) { // placing plays it for everybody else
                WallWork.playSound(server, block.defaultBlockState(), context.getClickedPos());
            }
        }
        return placed > 0 ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    private static int extend(Level level, Player player, InteractionHand hand, BlockItem item, BlockPos clicked, Direction face, Vec3 where) {
        return WallWork.walk(level, clicked, face, MOST, pos -> {
            BlockPos front = pos.relative(face); // the game itself has only asked for the clicked block
            if (!level.getBlockState(front).canBeReplaced()) {
                return WallWork.Step.EDGE; // nothing to be done behind something else
            }
            ItemStack stack = WallWork.find(player.getInventory(), item);
            if (stack.isEmpty()) {
                return WallWork.Step.STOP;
            }
            boolean placed = level.mayInteract(player, front) && player.mayUseItemAt(front, face, stack) && stack.useOn(new UseOnContext(level, player, hand, stack, new BlockHitResult(where.add(Vec3.atLowerCornerOf(pos)), face, pos, false))).consumesAction();
            return placed ? WallWork.Step.DONE : WallWork.Step.NOTHING;
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.builders_wand", MOST).withStyle(ChatFormatting.GRAY));
    }
}
