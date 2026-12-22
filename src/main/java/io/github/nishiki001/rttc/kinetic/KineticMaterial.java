package io.github.nishiki001.rttc.kinetic;

import io.github.nishiki001.rttc.registry.ModTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;

/**
 * What shafts, gearboxes and clutches are made of. Every material gets all of them, with recipes, models, names and tags, by being
 * listed here; only the textures come from scripts/art/kinetic.py. All materials connect to each other.
 */
public enum KineticMaterial {
    WOOD("wooden", "Wooden", 800, Blocks.OAK_PLANKS, BlockTags.MINEABLE_WITH_AXE, ItemTags.PLANKS),
    IRON("iron", "Iron", 3200, Blocks.IRON_BLOCK, BlockTags.MINEABLE_WITH_PICKAXE, Tags.Items.INGOTS_IRON),
    BRONZE("bronze", "Bronze", 8000, Blocks.COPPER_BLOCK, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.BRONZE_INGOTS),
    STEEL("steel", "Steel", 20000, Blocks.IRON_BLOCK, BlockTags.MINEABLE_WITH_PICKAXE, ModTags.STEEL_INGOTS);

    /** Start of the block ids: wooden_shaft. */
    public final String prefix;
    public final String englishName;
    /** The most power, in Nm, that a part takes before it breaks. */
    public final int limit;
    /** Hardness, sound and map colour come from this block. */
    public final Block like;
    public final TagKey<Block> tool;
    public final TagKey<Item> ingredient;

    KineticMaterial(String prefix, String englishName, int limit, Block like, TagKey<Block> tool, TagKey<Item> ingredient) {
        this.prefix = prefix;
        this.englishName = englishName;
        this.limit = limit;
        this.like = like;
        this.tool = tool;
        this.ingredient = ingredient;
    }
}
