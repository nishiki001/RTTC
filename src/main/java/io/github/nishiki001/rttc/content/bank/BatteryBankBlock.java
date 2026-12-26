package io.github.nishiki001.rttc.content.bank;

import io.github.nishiki001.rttc.electric.EnergyHatchBlock;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A rack of cells on a floor of casings, which can be {@link EnergyHatchBlock energyHatches} for cables. */
public class BatteryBankBlock extends FacingElectricBlock implements MultiblockController {
    static final List<MultiblockPattern> SIZES = List.of(rack(2), rack(4), rack(6));

    public BatteryBankBlock(Properties properties) {
        super(properties);
    }

    private static MultiblockPattern rack(int rows) {
        MultiblockPattern.Builder pattern = MultiblockPattern.builder().layer("TTT", "TTT", "TCT");
        for (int row = 0; row < rows; row++) {
            pattern.layer("BBB", "BBB", "BBB");
        }
        return pattern.layer("MMM", "MMM", "MMM").controller('C').block('M', ModBlocks.MACHINE_CASING).wall('T', ModBlocks.MACHINE_CASING, List.of(ModBlocks.ENERGY_HATCH))
                .wall('B', ModBlocks.SODIUM_CELL, List.of(ModBlocks.LITHIUM_CELL, ModBlocks.NIOBIUM_CELL)).build();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(BatteryBankBlock::new);
    }

    @Override
    public MultiblockPattern multiblock() {
        return SIZES.getFirst();
    }

    @Override
    public List<MultiblockPattern> sizes() {
        return SIZES;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BatteryBankBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        int joules = stack.getOrDefault(ModDataComponents.ENERGY, 0);
        if (joules > 0) {
            lines.add(Component.translatable("tooltip.rttc.battery_bank", joules / 1000).withStyle(ChatFormatting.GRAY));
        }
    }
}
