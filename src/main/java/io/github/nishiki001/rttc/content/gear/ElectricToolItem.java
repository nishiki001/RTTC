package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;

/** Charged in an accumulator or by a battery. The electric drill is just this. */
public class ElectricToolItem extends PoweredToolItem implements EnergyItem {
    /** In J: enough for 500 blocks. */
    public static final int CAPACITY = 50_000, PER_BLOCK = 100;
    protected static final float SPEED = 12;

    protected ElectricToolItem(Tool tool, Properties properties) {
        this(tool, false, properties);
    }

    private ElectricToolItem(Tool tool, boolean drill, Properties properties) {
        super(tool, drill, properties);
    }

    /** Pickaxe and shovel in one, as good as diamond and faster. */
    public static ElectricToolItem drill(Properties properties) {
        return new ElectricToolItem(new Tool(List.of(Tool.Rule.deniesDrops(BlockTags.INCORRECT_FOR_DIAMOND_TOOL), Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, SPEED),
                Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, SPEED)), 1, 0), true, properties);
    }

    @Override
    public int capacity() {
        return CAPACITY;
    }

    @Override
    protected boolean works(ItemStack stack) {
        return EnergyItem.energy(stack) >= PER_BLOCK;
    }

    @Override
    protected void pay(ItemStack stack) {
        EnergyItem.drain(stack, PER_BLOCK);
    }

    @Override
    protected float filled(ItemStack stack) {
        return EnergyItem.filled(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(EnergyItem.describe(stack));
        super.appendHoverText(stack, context, lines, flag);
    }
}
