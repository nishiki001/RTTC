package io.github.nishiki001.rttc.content.bank;

import net.minecraft.world.level.block.Block;

/** One place in a {@link BatteryBankBlock battery bank}. It holds nothing itself. */
public class BatteryCellBlock extends Block {
    /** In J. */
    public static final int SODIUM = 1_000_000, LITHIUM = 4_000_000, NIOBIUM = 16_000_000;

    public final int joules;

    public BatteryCellBlock(int joules, Properties properties) {
        super(properties);
        this.joules = joules;
    }
}
