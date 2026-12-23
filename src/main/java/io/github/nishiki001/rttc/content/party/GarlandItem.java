package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.rope.RopeItem;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Lights or flags on a string between two {@link GarlandHookBlock hooks}: in the colour that it was dyed, or in many. */
public class GarlandItem extends RopeItem {
    private static final DyeColor[] MANY = {DyeColor.RED, DyeColor.YELLOW, DyeColor.LIME, DyeColor.LIGHT_BLUE, DyeColor.MAGENTA, DyeColor.ORANGE};

    private final boolean shines;

    public GarlandItem(boolean shines, Properties properties) {
        super("garland", properties);
        this.shines = shines;
    }

    public boolean shines() {
        return this.shines;
    }

    @Nullable
    private static DyeColor dyed(ItemStack stack) {
        return stack.get(DataComponents.BASE_COLOR);
    }

    /** Of the light or flag with this number. */
    public static int colour(ItemStack stack, int number) {
        DyeColor dyed = dyed(stack);
        return (dyed != null ? dyed : MANY[Math.floorMod(number, MANY.length)]).getTextureDiffuseColor();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        DyeColor dyed = dyed(stack);
        lines.add((dyed == null ? Component.translatable("tooltip.rttc.garland.many") : Component.translatable("color.minecraft." + dyed.getName())).withStyle(ChatFormatting.GRAY));
    }
}
