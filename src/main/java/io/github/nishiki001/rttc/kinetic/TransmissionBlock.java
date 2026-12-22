package io.github.nishiki001.rttc.kinetic;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.material.PushReaction;

/** A part that only passes power on: no block entity, never ticks, and breaks under too much power. */
public abstract class TransmissionBlock extends KineticBlock {
    public final KineticMaterial material;

    protected TransmissionBlock(KineticMaterial material) {
        super(Properties.ofFullCopy(material.like).strength(2.0F, 3.0F).pushReaction(PushReaction.BLOCK));
        this.material = material;
    }

    @Override
    public int limit() {
        return this.material.limit;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.rttc.kinetic.limit", limit()).withStyle(ChatFormatting.GRAY));
    }
}
