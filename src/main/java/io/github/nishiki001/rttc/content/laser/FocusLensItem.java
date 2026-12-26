package io.github.nishiki001.rttc.content.laser;

import io.github.nishiki001.rttc.RTTC;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Turns the light of a core laser into its colour, and each colour finds more of some ores: those in its tag. */
public class FocusLensItem extends Item {
    private static final Map<DyeColor, TagKey<Item>> FINDS = new EnumMap<>(DyeColor.class);

    static {
        for (DyeColor colour : DyeColor.values()) {
            FINDS.put(colour, TagKey.create(Registries.ITEM, RTTC.id("focus_lens/" + colour.getName())));
        }
    }

    public FocusLensItem(Properties properties) {
        super(properties.component(DataComponents.BASE_COLOR, DyeColor.RED));
    }

    public static TagKey<Item> finds(DyeColor colour) {
        return FINDS.get(colour);
    }

    public static DyeColor colour(ItemStack lens) {
        return lens.getOrDefault(DataComponents.BASE_COLOR, DyeColor.RED);
    }

    public ItemStack of(DyeColor colour) {
        ItemStack lens = new ItemStack(this);
        lens.set(DataComponents.BASE_COLOR, colour);
        return lens;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(getDescriptionId(), Component.translatable("color.minecraft." + colour(stack).getName()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        BuiltInRegistries.ITEM.getTagOrEmpty(finds(colour(stack))).forEach(ore -> lines.add(Component.translatable("tooltip.rttc.focus_lens", ore.value().getDescription()).withStyle(ChatFormatting.GRAY)));
    }
}
