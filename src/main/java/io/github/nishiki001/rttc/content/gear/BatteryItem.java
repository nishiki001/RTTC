package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Electricity to take along. Right-click charges what is worn and in the hotbar, but no other batteries. */
public class BatteryItem extends Item implements EnergyItem {
    /** In J. */
    public static final int CAPACITY = 100_000;

    public BatteryItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int capacity() {
        return CAPACITY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack battery = player.getItemInHand(hand);
        if (!level.isClientSide) {
            Inventory inventory = player.getInventory();
            boolean charged = false;
            for (ItemStack worn : inventory.armor) {
                charged |= charge(battery, worn);
            }
            for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
                charged |= charge(battery, inventory.getItem(slot));
            }
            charged |= charge(battery, player.getOffhandItem());
            if (charged) {
                level.playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.3F, 0.6F);
            }
        }
        return InteractionResultHolder.sidedSuccess(battery, level.isClientSide);
    }

    private static boolean charge(ItemStack battery, ItemStack other) {
        return !(other.getItem() instanceof BatteryItem) && EnergyItem.drain(battery, EnergyItem.charge(other, EnergyItem.energy(battery))) > 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(EnergyItem.describe(stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(PoweredToolItem.BAR_WIDTH * EnergyItem.filled(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }
}
