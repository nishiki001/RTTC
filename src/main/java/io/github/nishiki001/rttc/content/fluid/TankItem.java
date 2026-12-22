package io.github.nishiki001.rttc.content.fluid;

import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/** A tank with what was in it: named in the tooltip, and as a bar like a tool's. */
public class TankItem extends BlockItem {
    private static final int BAR_WIDTH = 13, BAR_COLOR = 0x5080FF;
    private final TankMaterial material;

    public TankItem(TankBlock block, Properties properties) {
        super(block, properties);
        this.material = block.material;
    }

    private static SimpleFluidContent content(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY);
    }

    public static Component describe(FluidStack fluid, TankMaterial material) {
        return fluid.isEmpty() ? Component.translatable("message.rttc.tank.empty", material.buckets)
                : Component.translatable("message.rttc.tank.fluid", String.format(Locale.ROOT, "%.1f", fluid.getAmount() / (float) FluidType.BUCKET_VOLUME),
                        material.buckets, fluid.getHoverName());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(describe(content(stack).copy(), this.material).copy().withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !content(stack).isEmpty();
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.clamp(Math.round(BAR_WIDTH * content(stack).getAmount() / (float) (this.material.buckets * FluidType.BUCKET_VOLUME)), 1, BAR_WIDTH);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }
}
