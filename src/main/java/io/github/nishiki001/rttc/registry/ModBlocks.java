package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.stoneage.BloomeryBlock;
import io.github.nishiki001.rttc.content.stoneage.SmoulderingLogPileBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Blocks (each with a block item registered in {@link ModItems}). */
public final class ModBlocks {
    /** A log in a lit charcoal pit; glows faintly, drops nothing. */
    public static final DeferredBlock<SmoulderingLogPileBlock> SMOULDERING_LOG_PILE = ModRegistries.BLOCKS.register("smouldering_log_pile",
            () -> new SmoulderingLogPileBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F)
                    .sound(SoundType.WOOD).lightLevel(s -> 4)));
    /** What a charcoal pit leaves behind; drops 1-2 charcoal (loot table), quickest with an axe. */
    public static final DeferredBlock<Block> CHARCOAL_PILE = ModRegistries.BLOCKS.register("charcoal_pile",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0F).sound(SoundType.GRAVEL)));

    /** Clay and sand, not fired yet. */
    public static final DeferredBlock<Block> ADOBE = ModRegistries.BLOCKS.register("adobe",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_YELLOW).strength(0.8F).sound(SoundType.GRAVEL)));
    /** Fired adobe: the walls of a bloomery. */
    public static final DeferredBlock<Block> ADOBE_BRICKS = ModRegistries.BLOCKS.register("adobe_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.TERRACOTTA_ORANGE)));
    /** The bloomery's controller; glows while lit. */
    public static final DeferredBlock<BloomeryBlock> BLOOMERY = ModRegistries.BLOCKS.register("bloomery",
            () -> new BloomeryBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)
                    .lightLevel(s -> s.getValue(BloomeryBlock.LIT) ? 13 : 0)));

    private ModBlocks() {}

    static void init() {}
}
