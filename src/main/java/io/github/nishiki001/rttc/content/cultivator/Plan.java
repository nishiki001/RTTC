package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.content.farming.RiceBlock;
import io.github.nishiki001.rttc.content.orchard.TeaBushBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import javax.annotation.Nullable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.TorchflowerCropBlock;

/** What a quarter of the field becomes. The item that is planted there decides, and for fruit trees the player, too. */
public enum Plan {
    CROPS,
    /** Melons and pumpkins: every second row stays free for them. */
    STEMS,
    /** Only beside water. */
    CANE,
    /** Picked, not cut. */
    BUSHES,
    FOREST,
    ORCHARD;

    boolean hasTrees() {
        return this == FOREST || this == ORCHARD;
    }

    /** Trees with something to pick. They are cut for their wood as long as the player doesn't say otherwise. */
    public static boolean canPick(Item item) {
        return item instanceof BlockItem blockItem && ModBlocks.FRUIT_SAPLINGS.values().stream().anyMatch(sapling -> sapling.get() == blockItem.getBlock());
    }

    /** {@code picked} is what the player chose for trees with fruit. */
    @Nullable
    public static Plan of(Item item, boolean picked) {
        return picked && canPick(item) ? ORCHARD : of(item);
    }

    /** Null if it can't be planted by the machine. */
    @Nullable
    public static Plan of(Item item) {
        return switch (item instanceof BlockItem blockItem ? blockItem.getBlock() : null) {
            case null -> null;
            case TorchflowerCropBlock torchflower -> null; // turns into a flower, which the machine leaves alone
            case MangrovePropaguleBlock mangrove -> null; // stands on roots
            case SaplingBlock sapling -> FOREST;
            case StemBlock stem -> STEMS;
            case SugarCaneBlock cane -> CANE;
            case TeaBushBlock tea -> BUSHES;
            case SweetBerryBushBlock berries -> BUSHES;
            case Block block when block instanceof CropBlock || block instanceof RiceBlock || block instanceof NetherWartBlock -> CROPS;
            default -> null;
        };
    }
}
