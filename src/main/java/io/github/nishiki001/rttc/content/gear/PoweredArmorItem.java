package io.github.nishiki001.rttc.content.gear;

import org.jetbrains.annotations.Nullable;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Something to wear with a battery inside. It doesn't wear out. */
public class PoweredArmorItem extends ArmorItem implements EnergyItem {
    private final int capacity;
    @Nullable
    private final PoweredSuit.Tier tier;

    public PoweredArmorItem(Holder<ArmorMaterial> material, Type type, int capacity, Properties properties) {
        this(material, type, capacity, null, properties);
    }

    /** A piece of a suit. */
    public PoweredArmorItem(PoweredSuit.Tier tier, Type type, Properties properties) {
        this(tier.material, type, tier.capacity, tier, properties);
    }

    /** A piece of a suit that looks different from the others. */
    protected PoweredArmorItem(PoweredSuit.Tier tier, Holder<ArmorMaterial> material, Type type, Properties properties) {
        this(material, type, tier.capacity, tier, properties);
    }

    private PoweredArmorItem(Holder<ArmorMaterial> material, Type type, int capacity, @Nullable PoweredSuit.Tier tier, Properties properties) {
        super(material, type, properties.stacksTo(1));
        this.capacity = capacity;
        this.tier = tier;
    }

    /** Null if it isn't part of a suit. */
    @Nullable
    public PoweredSuit.Tier tier() {
        return this.tier;
    }

    @Override
    public int capacity() {
        return this.capacity;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        ItemStack held = context.getItemInHand();
        int cap = PoweredSuit.oxygenCapacity(held);
        if (player == null || cap <= 0) {
            return super.useOn(context);
        }
        Level level = context.getLevel();
        IFluidHandler tank = level.getCapability(Capabilities.FluidHandler.BLOCK, context.getClickedPos(), context.getClickedFace());
        if (tank == null) {
            return super.useOn(context);
        }
        if (!level.isClientSide && FluidUtil.interactWithFluidHandler(player, context.getHand(), tank)) {
            return InteractionResult.SUCCESS;
        }
        return PoweredSuit.oxygen(held) < cap && !tank.drain(new FluidStack(ModFluids.OXYGEN, 1), IFluidHandler.FluidAction.SIMULATE).isEmpty()
                ? InteractionResult.sidedSuccess(level.isClientSide) : super.useOn(context);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(EnergyItem.describe(stack));
        if (this.tier != null) {
            if (getType() == Type.CHESTPLATE && this.tier.oxygen > 0) {
                lines.add(Component.translatable("tooltip.rttc.suit_oxygen", PoweredSuit.oxygen(stack), this.tier.oxygen).withStyle(ChatFormatting.GRAY));
            }
            lines.add(Component.translatable("tooltip.rttc.powered_suit", Math.round(this.tier.reduction * PoweredSuit.share(getType().getSlot()) * 100))
                    .withStyle(ChatFormatting.GRAY));
            if (this.tier.gear && getType() != Type.CHESTPLATE) {
                lines.add(Component.translatable("tooltip.rttc.suit_gear." + getType().getName()).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return EnergyItem.filled(stack) < 1;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.ceil(PoweredToolItem.BAR_WIDTH * EnergyItem.filled(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }
}
