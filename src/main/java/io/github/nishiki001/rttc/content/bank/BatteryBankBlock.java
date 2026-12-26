package io.github.nishiki001.rttc.content.bank;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.EnergyHatchBlock;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;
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
    static final List<Integer> WIDTHS = List.of(3, 5, 7);
    /** Of cells on top of each other. */
    public static final int MOST_ROWS = 16;
    /** Each width with every number of rows, so that one can always add another row. */
    static final List<MultiblockPattern> SIZES = WIDTHS.stream().flatMap(width -> IntStream.rangeClosed(1, MOST_ROWS).mapToObj(rows -> rack(width, rows))).toList();
    /** A cube of each width is enough to see how it is built. */
    private static final List<MultiblockPattern> SHOWN = WIDTHS.stream().map(width -> size(width, width - 2)).toList();

    public BatteryBankBlock(Properties properties) {
        super(properties);
    }

    static MultiblockPattern size(int width, int rows) {
        return SIZES.get(WIDTHS.indexOf(width) * MOST_ROWS + rows - 1);
    }

    private static MultiblockPattern rack(int width, int rows) {
        String[] floor = layer('T', width), cells = layer('B', width);
        floor[width - 1] = "T".repeat(width / 2) + "C" + "T".repeat(width / 2);
        MultiblockPattern.Builder pattern = MultiblockPattern.builder().layer(floor);
        for (int row = 0; row < rows; row++) {
            pattern.layer(cells);
        }
        return pattern.layer(layer('M', width)).controller('C').block('M', ModBlocks.MACHINE_CASING).wall('T', ModBlocks.MACHINE_CASING, List.of(ModBlocks.ENERGY_HATCH))
                .wall('B', ModBlocks.SODIUM_CELL, List.of(ModBlocks.LITHIUM_CELL, ModBlocks.NIOBIUM_CELL)).build();
    }

    private static String[] layer(char part, int width) {
        String[] rows = new String[width];
        Arrays.fill(rows, String.valueOf(part).repeat(width));
        return rows;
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
    public List<MultiblockPattern> shown() {
        return SHOWN;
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
        long joules = stack.getOrDefault(ModDataComponents.BANK_ENERGY, 0L);
        if (joules > 0) {
            lines.add(Component.translatable("tooltip.rttc.battery_bank", joules / 1000).withStyle(ChatFormatting.GRAY));
        }
    }
}
