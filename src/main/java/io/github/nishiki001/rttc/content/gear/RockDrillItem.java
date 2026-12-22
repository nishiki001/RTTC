package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/** A pickaxe and shovel in one, faster than diamond, that never breaks but runs on steam. Digs what iron can. */
public class RockDrillItem extends Item {
    /** In mB. */
    public static final int CAPACITY = 4000, PER_BLOCK = 10;
    private static final float SPEED = 9;
    private static final int BAR_WIDTH = 13, BAR_COLOR = 0xE8E8E8;

    public RockDrillItem(Properties properties) {
        super(properties.stacksTo(1).component(DataComponents.TOOL, new Tool(List.of(Tool.Rule.deniesDrops(BlockTags.INCORRECT_FOR_IRON_TOOL),
                Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, SPEED), Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, SPEED)), 1, 0)));
    }

    /** For pipes and tanks. Steam only goes in. */
    public static final class Tank extends FluidHandlerItemStack {
        public Tank(ItemStack drill) {
            super(ModDataComponents.FLUID, drill, CAPACITY);
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return fluid.is(ModFluids.STEAM);
        }

        @Override
        public boolean canDrainFluidType(FluidStack fluid) {
            return false;
        }
    }

    static int steam(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.FLUID.get(), SimpleFluidContent.EMPTY).getAmount();
    }

    private static void setSteam(ItemStack stack, int amount) {
        stack.set(ModDataComponents.FLUID.get(), SimpleFluidContent.copyOf(new FluidStack(ModFluids.STEAM, amount)));
    }

    private static boolean works(ItemStack stack) {
        return steam(stack) >= PER_BLOCK;
    }

    /** Straight from a boiler. */
    public static void fill(ItemStack stack, BoilerBlockEntity boiler, Player player) {
        int got = new Tank(stack).fill(new FluidStack(ModFluids.STEAM, boiler.draw(CAPACITY - steam(stack))), IFluidHandler.FluidAction.EXECUTE);
        if (got > 0) {
            player.level().playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.4F, 1.6F);
        }
    }

    @Override
    public float getDestroySpeed(ItemStack stack, BlockState state) {
        return works(stack) ? super.getDestroySpeed(stack, state) : 1;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return works(stack) && super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide && works(stack) && state.getDestroySpeed(level, pos) != 0 && !(miner instanceof Player player && player.hasInfiniteMaterials())) {
            setSteam(stack, steam(stack) - PER_BLOCK);
        }
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.rock_drill", steam(stack), CAPACITY).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return steam(stack) < CAPACITY;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.ceil((float) BAR_WIDTH * steam(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }

    /** The steam changes with every block, which must not start the next one again. */
    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack before, ItemStack after) {
        return !after.is(before.getItem()) || works(before) != works(after);
    }
}
