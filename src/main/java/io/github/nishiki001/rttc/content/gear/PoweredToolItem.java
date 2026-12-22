package io.github.nishiki001.rttc.content.gear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** A tool that never breaks but runs on something, and is no better than a hand when that is gone. */
public abstract class PoweredToolItem extends Item {
    public static final int BAR_WIDTH = 13;

    protected PoweredToolItem(Tool tool, Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.TOOL, tool));
    }

    /** Whether there is enough in it for one more block. */
    protected abstract boolean works(ItemStack stack);

    /** Takes out what one block costs. */
    protected abstract void pay(ItemStack stack);

    /** From 0 to 1. */
    protected abstract float filled(ItemStack stack);

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return works(stack) ? super.getDestroySpeed(stack, state) : 1;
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
        return true;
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
