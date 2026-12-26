package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;

/** A tool that never breaks but runs on something, and is no better than a hand when that is gone. */
public abstract class PoweredToolItem extends Item {
    public static final int BAR_WIDTH = 13;

    /** How much slower it digs many at once, and how much harder than the one in the middle the others may be. */
    private static final float WIDE_SPEED = 0.5F, HARDER = 3;

    private final int reach;
    private boolean digging; // breaking the others comes back here for each of them

    /** reach is how many blocks on every side of the one in the middle it can dig at once: with 1, that is 3 x 3. */
    protected PoweredToolItem(Tool tool, int reach, Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.TOOL, tool));
        this.reach = reach;
    }

    /** What the player has chosen, up to what it can. */
    private int reach(ItemStack stack) {
        return Math.min(this.reach, stack.getOrDefault(ModDataComponents.MODE, 0));
    }

    /** Whether there is enough in it for one more block. */
    protected abstract boolean works(ItemStack stack);

    /** Takes out what one block costs. */
    protected abstract void pay(ItemStack stack);

    /** From 0 to 1. */
    protected abstract float filled(ItemStack stack);

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        float speed = works(stack) ? super.getDestroySpeed(stack, state) : 1;
        return speed > 1 && reach(stack) > 0 ? speed * WIDE_SPEED : speed;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return works(stack) && super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && works(stack) && state.getDestroySpeed(level, pos) != 0 && !(miner instanceof Player player && player.hasInfiniteMaterials())) {
            pay(stack);
        }
        if (miner instanceof ServerPlayer player && !this.digging && reach(stack) > 0 && !player.isShiftKeyDown() && super.isCorrectToolForDrops(stack, state)) {
            this.digging = true;
            try {
                digAround(stack, player, state, pos);
            } finally {
                this.digging = false;
            }
        }
        return true;
    }

    /** As if the player broke each of them, so that whatever protects an area can say no. Nothing that has something inside, and nothing much harder. */
    private void digAround(ItemStack stack, ServerPlayer player, BlockState dug, BlockPos pos) {
        ServerLevel level = player.serverLevel();
        Vec3 eye = player.getEyePosition(), way = player.getLookAngle();
        BlockHitResult hit = Shapes.block().clip(eye, eye.add(way.scale(player.blockInteractionRange() + 1)), pos);
        Direction.Axis axis = (hit == null ? Direction.getNearest(way) : hit.getDirection()).getAxis();
        float hardest = HARDER * dug.getDestroySpeed(level, pos);
        int reach = reach(stack), x = axis == Direction.Axis.X ? 0 : reach, y = axis == Direction.Axis.Y ? 0 : reach, z = axis == Direction.Axis.Z ? 0 : reach;
        BlockPos middle = pos.above(Math.max(0, y - 1)); // so that the floor stays when one looks straight ahead
        for (BlockPos other : BlockPos.betweenClosed(middle.offset(-x, -y, -z), middle.offset(x, y, z))) {
            BlockState state = level.getBlockState(other);
            if (works(stack) && !other.equals(pos) && Digging.isDiggable(level, other, state) && super.getDestroySpeed(stack, state) > 1 && isCorrectToolForDrops(stack, state)
                    && state.getDestroySpeed(level, other) <= hardest) {
                player.gameMode.destroyBlock(other.immutable());
            }
        }
    }

    /** Sneaking switches between one block and all that it can dig at once. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (this.reach == 0 || !player.isSecondaryUseActive()) {
            return super.use(level, player, hand);
        }
        if (!level.isClientSide) {
            int next = (reach(stack) + 1) % (this.reach + 1);
            if (next == 0) {
                stack.remove(ModDataComponents.MODE);
            } else {
                stack.set(ModDataComponents.MODE, next);
            }
            player.displayClientMessage(size(stack), true);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.3F, next == 0 ? 1.4F : 1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private Component size(ItemStack stack) {
        int width = 2 * reach(stack) + 1;
        return Component.translatable("tooltip.rttc.drill." + (width == 1 ? "single" : "wide"), width);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        if (this.reach > 0) {
            lines.add(size(stack).copy().withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return filled(stack) < 1;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.ceil(BAR_WIDTH * filled(stack));
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }

    /** What is in it changes with every block, which must not start the next one again. */
    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack before, ItemStack after) {
        return !after.is(before.getItem()) || works(before) != works(after);
    }
}
