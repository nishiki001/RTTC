package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.machine.ItemTank;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** A pickaxe and shovel in one, faster than diamond, that never breaks but runs on steam. Digs what iron can. */
public class RockDrillItem extends PoweredToolItem {
    /** In mB. */
    public static final int CAPACITY = 4000, PER_BLOCK = 10;
    private static final float SPEED = 9;
    private static final int BAR_COLOR = 0xE8E8E8;

    public RockDrillItem(Properties properties) {
        super(new Tool(List.of(Tool.Rule.deniesDrops(BlockTags.INCORRECT_FOR_IRON_TOOL),
                Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, SPEED), Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, SPEED)), 1, 0), true, properties);
    }

    public static ItemTank tank(ItemStack drill) {
        return new ItemTank(drill, CAPACITY, fluid -> fluid.is(ModFluids.STEAM));
    }

    static int steam(ItemStack stack) {
        return ItemTank.amount(stack);
    }

    @Override
    protected boolean works(ItemStack stack) {
        return steam(stack) >= PER_BLOCK;
    }

    @Override
    protected void pay(ItemStack stack) {
        ItemTank.use(stack, PER_BLOCK);
    }

    @Override
    protected float filled(ItemStack stack) {
        return (float) steam(stack) / CAPACITY;
    }

    /** Straight from a boiler. */
    public static void fill(ItemStack stack, BoilerBlockEntity boiler, Player player) {
        int got = tank(stack).fill(new FluidStack(ModFluids.STEAM, boiler.draw(CAPACITY - steam(stack), false)), IFluidHandler.FluidAction.EXECUTE);
        if (got > 0) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.4F, 1.6F);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.rock_drill", steam(stack), CAPACITY).withStyle(ChatFormatting.GRAY));
        super.appendHoverText(stack, context, lines, flag);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }
}
