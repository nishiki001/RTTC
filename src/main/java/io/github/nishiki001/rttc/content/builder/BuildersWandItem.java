package io.github.nishiki001.rttc.content.builder;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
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
        int placed = extend(level, player, context.getHand(), block, item, context.getClickedPos(), context.getClickedFace(), context.getClickLocation().subtract(Vec3.atLowerCornerOf(context.getClickedPos())));
        if (placed > 0) {
            player.getCooldowns().addCooldown(this, PAUSE);
        }
        return placed > 0 ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }

    /** From the clicked block outwards over all like it that touch each other in one plane. */
    private static int extend(Level level, Player player, InteractionHand hand, Block block, BlockItem item, BlockPos clicked, Direction face, Vec3 where) {
        Deque<BlockPos> open = new ArrayDeque<>(List.of(clicked));
        Set<BlockPos> seen = new HashSet<>(open);
        int placed = 0;
        while (!open.isEmpty() && placed < MOST) {
            BlockPos pos = open.poll();
            if (!level.getBlockState(pos.relative(face)).canBeReplaced()) {
                continue; // nothing to be done behind something else
            }
            ItemStack stack = find(player.getInventory(), item);
            if (stack.isEmpty()) {
                break;
            }
            if (stack.useOn(new UseOnContext(level, player, hand, stack, new BlockHitResult(where.add(Vec3.atLowerCornerOf(pos)), face, pos, false))).consumesAction()) {
                placed++;
            }
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (side.getAxis() != face.getAxis() && level.isLoaded(next) && level.getBlockState(next).is(block) && seen.add(next)) {
                    open.add(next);
                }
            }
        }
        return placed;
    }

    private static ItemStack find(Inventory inventory, BlockItem item) {
        for (ItemStack stack : inventory.items) {
            if (stack.is(item)) {
                return stack;
            }
        }
        return inventory.offhand.getFirst().is(item) ? inventory.offhand.getFirst() : ItemStack.EMPTY;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.builders_wand", MOST).withStyle(ChatFormatting.GRAY));
    }
}
