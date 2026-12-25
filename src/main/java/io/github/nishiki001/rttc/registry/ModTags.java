package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.RTTC;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;

/** RTTC's own tags. Contents come from datagen. */
public final class ModTags {
    /** Blocks that may cover a charcoal pit (dirt-like, sand, gravel, clay, stone). */
    public static final TagKey<Block> CHARCOAL_PIT_COVER = TagKey.create(Registries.BLOCK, RTTC.id("charcoal_pit_cover"));
    /** Of all bees, vanilla's Honeycomb among them. */
    public static final TagKey<Item> COMBS = TagKey.create(Registries.ITEM, RTTC.id("combs"));
    /** Where bees fly to. */
    public static final TagKey<Block> BEE_FLOWERS = TagKey.create(Registries.BLOCK, RTTC.id("bee_flowers"));

    /** What burns off cave gas as long as it stands near. */
    public static final TagKey<Block> OPEN_FLAMES = TagKey.create(Registries.BLOCK, RTTC.id("open_flames"));
    /** What a sledge slides on. */
    public static final TagKey<Block> SLEDGE_RUNS = TagKey.create(Registries.BLOCK, RTTC.id("sledge_runs"));
    /** Under a hot tub. What can be lit has to be. */
    public static final TagKey<Block> WARMS_HOT_TUBS = TagKey.create(Registries.BLOCK, RTTC.id("warms_hot_tubs"));
    /** What a chimney carries the smoke of, while it is lit. */
    public static final TagKey<Block> SMOKES = TagKey.create(Registries.BLOCK, RTTC.id("smokes"));
    /** What a snow plough throws off the track. */
    public static final TagKey<Block> PLOUGHED = TagKey.create(Registries.BLOCK, RTTC.id("ploughed"));
    /** What is gone when a flamethrower hits it. */
    public static final TagKey<Block> BURNS_AWAY = TagKey.create(Registries.BLOCK, RTTC.id("burns_away"));
    /** What a forklift can carry: blocks of one piece with something inside. */
    public static final TagKey<Block> FORKLIFT = TagKey.create(Registries.BLOCK, RTTC.id("forklift"));
    /** What redstone cables are drawn to, besides everything that dust connects to. */
    public static final TagKey<Block> REDSTONE_CABLES_REACH = TagKey.create(Registries.BLOCK, RTTC.id("redstone_cables_reach"));
    /** Pipes, cables and shafts: things that go through a wall without letting air out of a sealed room. */
    public static final TagKey<Block> AIRTIGHT = TagKey.create(Registries.BLOCK, RTTC.id("airtight"));
    /** What a wrench turns, and what it takes down when sneaking. */
    public static final TagKey<Block> WRENCH_TURNS = TagKey.create(Registries.BLOCK, RTTC.id("wrench_turns")), WRENCH_TAKES_DOWN = TagKey.create(Registries.BLOCK, RTTC.id("wrench_takes_down"));
    /** Whose contents a store desk shows: chests, crates and the like, but not machines. */
    public static final TagKey<Block> DESK_REACHES = TagKey.create(Registries.BLOCK, RTTC.id("desk_reaches"));
    public static final TagKey<Item> NEON_TUBES = TagKey.create(Registries.ITEM, RTTC.id("neon_tubes"));
    public static final TagKey<Item> REDSTONE_CABLES = TagKey.create(Registries.ITEM, RTTC.id("redstone_cables"));
    /** What the bloomery smelts into iron ingots (raw iron, iron ores). */
    public static final TagKey<Item> BLOOMERY_ORES = TagKey.create(Registries.ITEM, RTTC.id("bloomery_ores"));
    /** What the bloomery and crucible burn (charcoal). */
    public static final TagKey<Item> HEARTH_FUEL = TagKey.create(Registries.ITEM, RTTC.id("hearth_fuel"));

    /** What a boiler burns (coal, charcoal, coke, blocks of coal). */
    public static final TagKey<Item> BOILER_FUEL = TagKey.create(Registries.ITEM, RTTC.id("boiler_fuel"));

    /** What a tunnel bore builds with (cobblestone, stone, dirt). */
    public static final TagKey<Item> BORE_FILLING = TagKey.create(Registries.ITEM, RTTC.id("bore_filling"));
    /** Ground and what grows on it. Nothing that players make. */
    public static final TagKey<Block> BULLDOZED = TagKey.create(Registries.BLOCK, RTTC.id("bulldozed"));
    /** Natural ground, which a carrier frame doesn't take along. */
    public static final TagKey<Block> CARRIERS_LET_GO = TagKey.create(Registries.BLOCK, RTTC.id("carriers_let_go"));
    /** What a mower cuts. */
    public static final TagKey<Block> MOWN = TagKey.create(Registries.BLOCK, RTTC.id("mown"));

    /** What lights a charcoal pit or bloomery (fire starter, flint and steel). */
    public static final TagKey<Item> FIRE_LIGHTERS = TagKey.create(Registries.ITEM, RTTC.id("fire_lighters"));

    /** What sets cave gas off when somebody carries it in a hand. */
    public static final TagKey<Item> HELD_FLAMES = TagKey.create(Registries.ITEM, RTTC.id("held_flames"));

    /** What goes into the water of an agitated vat, one for each bucket. */
    public static final TagKey<Item> TANNING_AGENTS = TagKey.create(Registries.ITEM, RTTC.id("tanning_agents"));

    /** What hammers ingots into plates; it must come back from the crafting grid by itself. */
    public static final TagKey<Item> HAMMERS = TagKey.create(Registries.ITEM, RTTC.id("hammers"));
    public static final TagKey<Item> IRON_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/iron"));

    public static final TagKey<Item> COPPER_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/copper"));
    public static final TagKey<Item> BRONZE_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/bronze"));

    public static final TagKey<Block> TIN_ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores/tin"));
    public static final TagKey<Item> TIN_ORE_ITEMS = TagKey.create(Registries.ITEM, TIN_ORES.location());
    public static final TagKey<Item> RAW_TIN = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "raw_materials/tin"));
    public static final TagKey<Item> TIN_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/tin"));
    public static final TagKey<Item> BRONZE_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/bronze"));

    public static final TagKey<Block> URANIUM_ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores/uranium"));
    public static final TagKey<Item> URANIUM_ORE_ITEMS = TagKey.create(Registries.ITEM, URANIUM_ORES.location());
    public static final TagKey<Item> RAW_URANIUM = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "raw_materials/uranium"));
    public static final TagKey<Item> URANIUM_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/uranium"));

    public static final TagKey<Item> STEEL_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/steel"));
    public static final TagKey<Item> STEEL_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/steel"));
    public static final TagKey<Block> STEEL_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/steel"));
    public static final TagKey<Item> STEEL_BLOCK_ITEMS = TagKey.create(Registries.ITEM, STEEL_BLOCKS.location());
    public static final TagKey<Item> TITANIUM_DUSTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "dusts/titanium"));
    public static final TagKey<Item> TITANIUM_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/titanium"));
    public static final TagKey<Item> TITANIUM_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/titanium"));
    public static final TagKey<Block> TITANIUM_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/titanium"));
    public static final TagKey<Item> TITANIUM_BLOCK_ITEMS = TagKey.create(Registries.ITEM, TITANIUM_BLOCKS.location());
    public static final TagKey<Item> ALUMINIUM_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/aluminium"));
    public static final TagKey<Item> ALUMINIUM_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/aluminium"));
    public static final TagKey<Block> ALUMINIUM_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/aluminium"));
    public static final TagKey<Item> ALUMINIUM_BLOCK_ITEMS = TagKey.create(Registries.ITEM, ALUMINIUM_BLOCKS.location());
    public static final TagKey<Block> NIOBIUM_ORES = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores/niobium"));
    public static final TagKey<Item> NIOBIUM_ORE_ITEMS = TagKey.create(Registries.ITEM, NIOBIUM_ORES.location());
    public static final TagKey<Item> RAW_NIOBIUM = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "raw_materials/niobium"));
    public static final TagKey<Item> NIOBIUM_INGOTS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots/niobium"));
    public static final TagKey<Item> NIOBIUM_PLATES = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "plates/niobium"));
    public static final TagKey<Block> NIOBIUM_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "storage_blocks/niobium"));
    public static final TagKey<Item> NIOBIUM_BLOCK_ITEMS = TagKey.create(Registries.ITEM, NIOBIUM_BLOCKS.location());
    public static final TagKey<Item> CHEESE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "foods/cheese"));
    public static final TagKey<Item> COKE = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "coal_coke"));

    /** Enough of it in the roof makes a room a greenhouse. */
    public static final TagKey<Block> GREENHOUSE_GLASS = TagKey.create(Registries.BLOCK, RTTC.id("greenhouse_glass"));
    /** What a greenhouse makes grow faster, as far as it grows by random ticks. */
    public static final TagKey<Block> GREENHOUSE_PLANTS = TagKey.create(Registries.BLOCK, RTTC.id("greenhouse_plants"));
    /** What a monster truck drives through. */
    public static final TagKey<Block> FLATTENED = TagKey.create(Registries.BLOCK, RTTC.id("flattened_by_monster_truck"));

    /** What a supply link fills up as well, besides blocks, food and what one throws. */
    public static final TagKey<Item> RESTOCKED = TagKey.create(Registries.ITEM, RTTC.id("restocked"));

    /** So cold that a superconducting cable needs only a third of the nitrogen. */
    public static final TagKey<Biome> FRIGID = TagKey.create(Registries.BIOME, RTTC.id("is_frigid"));

    private ModTags() {}
}
