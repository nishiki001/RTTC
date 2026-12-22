package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

/** Full of air to breathe under water. It fills up again above. */
public class DivingHelmetItem extends ArmorItem {
    /** In seconds. */
    public static final int AIR = 300;
    private static final int REFILL = 30; // seconds of air in a second
    private static final int BAR_WIDTH = 13, BAR_COLOR = 0x9FE0FF;
    private static final int SECOND = 20;

    public DivingHelmetItem(Holder<ArmorMaterial> material, Properties properties) {
        super(material, Type.HELMET, properties);
    }

    static int air(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.AIR.get(), AIR);
    }

    /** Every tick for everything that lives, on both sides. */
    public static void onBreathe(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        ItemStack helmet = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (!helmet.is(ModItems.DIVING_HELMET)) {
            return;
        }
        int air = air(helmet), change = event.canBreathe() ? REFILL : -1;
        if (!entity.level().isClientSide && entity.tickCount % SECOND == 0 && Mth.clamp(air + change, 0, AIR) != air) {
            helmet.set(ModDataComponents.AIR.get(), Mth.clamp(air + change, 0, AIR));
        }
        if (air > 0) {
            event.setCanBreathe(true);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        int air = air(stack);
        lines.add(Component.translatable("tooltip.rttc.diving_helmet", air / 60, String.format("%02d", air % 60)).withStyle(ChatFormatting.GRAY));
    }

    /** The air is what matters under water; once it is full the bar shows the damage, like on other armour. */
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return air(stack) < AIR || super.isBarVisible(stack);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return air(stack) < AIR ? Math.round((float) BAR_WIDTH * air(stack) / AIR) : super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return air(stack) < AIR ? BAR_COLOR : super.getBarColor(stack);
    }

    /** Or the hand would twitch every second. */
    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }
}
