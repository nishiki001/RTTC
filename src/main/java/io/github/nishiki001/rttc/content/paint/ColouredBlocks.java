package io.github.nishiki001.rttc.content.paint;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Finds the other colours of a block by its name, for vanilla's, ours and those of other mods: there must be one of each colour. */
public final class ColouredBlocks {
    /** What the coloured ones are called, for blocks that have no colour yet. */
    private static final Map<Block, String> PLAIN = Map.of(Blocks.GLASS, "stained_glass", Blocks.GLASS_PANE, "stained_glass_pane", Blocks.TERRACOTTA, "terracotta", Blocks.CANDLE, "candle");
    private static final Map<Block, Map<DyeColor, Block>> FOUND = new ConcurrentHashMap<>();

    private ColouredBlocks() {}

    /** Null if there is none, or it is that already. */
    @Nullable
    public static Block in(Block block, DyeColor color) {
        Block other = FOUND.computeIfAbsent(block, ColouredBlocks::find).get(color);
        return other == block ? null : other;
    }

    private static Map<DyeColor, Block> find(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        if (PLAIN.containsKey(block)) {
            return all(id, PLAIN.get(block));
        }
        for (DyeColor color : DyeColor.values()) {
            Map<DyeColor, Block> found = id.getPath().startsWith(color.getName() + "_") ? all(id, id.getPath().substring(color.getName().length() + 1)) : Map.of();
            if (!found.isEmpty()) {
                return found;
            }
        }
        return Map.of();
    }

    /** Beds, banners and shulker boxes have something in them, or a second half, so they stay as they are. */
    private static Map<DyeColor, Block> all(ResourceLocation id, String name) {
        Map<DyeColor, Block> blocks = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            Optional<Block> block = BuiltInRegistries.BLOCK.getOptional(id.withPath(color.getName() + "_" + name));
            if (block.isEmpty() || block.get().defaultBlockState().hasBlockEntity()) {
                return Map.of();
            }
            blocks.put(color, block.get());
        }
        return blocks;
    }
}
