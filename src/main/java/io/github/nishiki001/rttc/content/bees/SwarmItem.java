package io.github.nishiki001.rttc.content.bees;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Bees without a home. A click on an empty hive gives them one. */
public class SwarmItem extends Item {
    public final BeeBreed breed;

    public SwarmItem(BeeBreed breed, Properties properties) {
        super(properties);
        this.breed = breed;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(this.breed.isPicky() ? "bees.rttc.picky" : "bees.rttc." + this.breed.id + ".perk").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("bees.rttc.likes", ComponentUtils.formatList(this.breed.climates, BeeClimate::title)).withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("bees.rttc.likes_air", this.breed.humidity.title()).withStyle(ChatFormatting.GRAY));
        lines.add((this.breed.mother == null ? Component.translatable("bees.rttc." + this.breed.id + ".from")
                : Component.translatable("bees.rttc.from", this.breed.mother.title(), this.breed.father.title())).withStyle(ChatFormatting.DARK_GRAY));
    }
}
