package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.laser.FocusLensItem;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.orchard.Timber;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item tags (tool tags, rttc:bloomery_ores, rttc:hearth_fuel, rttc:fire_lighters). */
public class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper files) {
        super(output, lookup, blockTags, RTTC.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(FocusLensItem.finds(DyeColor.WHITE)).add(ModItems.RAW_TIN.get(), Items.QUARTZ, Items.END_STONE);
        tag(FocusLensItem.finds(DyeColor.ORANGE)).add(Items.RAW_COPPER, Items.MAGMA_CREAM, Items.BLAZE_POWDER);
        tag(FocusLensItem.finds(DyeColor.MAGENTA)).add(Items.SHULKER_SHELL);
        tag(FocusLensItem.finds(DyeColor.LIGHT_BLUE)).add(Items.DIAMOND, ModItems.MOON_CRYSTAL.get());
        tag(FocusLensItem.finds(DyeColor.YELLOW)).add(Items.RAW_GOLD, Items.GLOWSTONE_DUST, ModItems.MOON_CHEESE.get());
        tag(FocusLensItem.finds(DyeColor.LIME)).add(ModItems.RAW_URANIUM.get());
        tag(FocusLensItem.finds(DyeColor.PINK)).add(ModItems.LITHIUM.get());
        tag(FocusLensItem.finds(DyeColor.GRAY)).add(ModItems.TITANIUM_DUST.get());
        tag(FocusLensItem.finds(DyeColor.LIGHT_GRAY)).add(Items.RAW_IRON);
        tag(FocusLensItem.finds(DyeColor.CYAN)).add(Items.ENDER_PEARL);
        tag(FocusLensItem.finds(DyeColor.PURPLE)).add(ModItems.RAW_NIOBIUM.get());
        tag(FocusLensItem.finds(DyeColor.BLUE)).add(Items.LAPIS_LAZULI);
        tag(FocusLensItem.finds(DyeColor.BROWN)).add(Items.ANCIENT_DEBRIS);
        tag(FocusLensItem.finds(DyeColor.GREEN)).add(Items.EMERALD);
        tag(FocusLensItem.finds(DyeColor.RED)).add(Items.REDSTONE);
        tag(FocusLensItem.finds(DyeColor.BLACK)).add(Items.COAL, Items.OBSIDIAN);
        tag(ItemTags.PICKAXES).add(ModItems.FLINT_PICKAXE.get());
        tag(ItemTags.AXES).add(ModItems.FLINT_AXE.get());
        tag(ItemTags.SHOVELS).add(ModItems.FLINT_SHOVEL.get());
        tag(ItemTags.HOES).add(ModItems.FLINT_HOE.get());
        tag(ItemTags.SWORDS).add(ModItems.FLINT_SWORD.get());
        tag(ModTags.BLOOMERY_ORES).add(Items.RAW_IRON, Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE, ModItems.CRUSHED_IRON.get());
        tag(ModTags.HEARTH_FUEL).add(Items.CHARCOAL);
        tag(ModTags.BOILER_FUEL).addTag(ItemTags.COALS).addTag(Tags.Items.STORAGE_BLOCKS_COAL).add(ModBlocks.DRIED_PEAT.asItem());
        tag(ItemTags.PICKAXES).add(ModItems.STEEL_PICKAXE.get());
        tag(ItemTags.AXES).add(ModItems.STEEL_AXE.get());
        tag(ItemTags.SHOVELS).add(ModItems.STEEL_SHOVEL.get());
        tag(ItemTags.HOES).add(ModItems.STEEL_HOE.get());
        tag(ItemTags.SWORDS).add(ModItems.STEEL_SWORD.get(), ModItems.ELECTRIC_SWORD.get());
        tag(ItemTags.CLUSTER_MAX_HARVESTABLES).add(ModItems.STEEL_PICKAXE.get());
        tag(ModTags.STEEL_INGOTS).add(ModItems.STEEL_INGOT.get());
        tag(ModTags.STEEL_PLATES).add(ModItems.STEEL_PLATE.get());
        copy(ModTags.STEEL_BLOCKS, ModTags.STEEL_BLOCK_ITEMS);
        tag(ModTags.TITANIUM_DUSTS).add(ModItems.TITANIUM_DUST.get());
        tag(Tags.Items.DUSTS).addTag(ModTags.TITANIUM_DUSTS);
        tag(ModTags.TITANIUM_INGOTS).add(ModItems.TITANIUM_INGOT.get());
        tag(ModTags.TITANIUM_PLATES).add(ModItems.TITANIUM_PLATE.get());
        copy(ModTags.TITANIUM_BLOCKS, ModTags.TITANIUM_BLOCK_ITEMS);
        copy(ModTags.NIOBIUM_BLOCKS, ModTags.NIOBIUM_BLOCK_ITEMS);
        copy(ModTags.NIOBIUM_ORES, ModTags.NIOBIUM_ORE_ITEMS);
        tag(ModTags.RAW_NIOBIUM).add(ModItems.RAW_NIOBIUM.get());
        tag(ModTags.NIOBIUM_INGOTS).add(ModItems.NIOBIUM_INGOT.get());
        tag(ModTags.NIOBIUM_PLATES).add(ModItems.NIOBIUM_PLATE.get());
        tag(ModTags.ALUMINIUM_INGOTS).add(ModItems.ALUMINIUM_INGOT.get());
        tag(ModTags.ALUMINIUM_PLATES).add(ModItems.ALUMINIUM_PLATE.get());
        copy(ModTags.ALUMINIUM_BLOCKS, ModTags.ALUMINIUM_BLOCK_ITEMS);
        copy(Tags.Blocks.STORAGE_BLOCKS, Tags.Items.STORAGE_BLOCKS);
        tag(ModTags.COKE).add(ModItems.COKE.get());
        tag(ModTags.BOILER_FUEL).addTag(ModTags.COKE);
        copy(BlockTags.PLANKS, ItemTags.PLANKS);
        copy(BlockTags.DOORS, ItemTags.DOORS);
        copy(BlockTags.TRAPDOORS, ItemTags.TRAPDOORS);
        copy(BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
        copy(BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
        for (Timber timber : Timber.values()) {
            copy(timber.logs, timber.logItems);
        }
        copy(BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN);
        copy(BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
        copy(BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
        copy(BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
        copy(BlockTags.WOODEN_TRAPDOORS, ItemTags.WOODEN_TRAPDOORS);
        copy(BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
        copy(BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
        copy(Tags.Blocks.FENCES_WOODEN, Tags.Items.FENCES_WOODEN);
        copy(Tags.Blocks.FENCE_GATES_WOODEN, Tags.Items.FENCE_GATES_WOODEN);
        tag(ItemTags.LEAVES).add(ModItems.MAPLE_LEAVES.get());
        tag(ItemTags.SAPLINGS).add(ModItems.MAPLE_SAPLING.get());
        tag(ModTags.HELD_FLAMES).add(Items.TORCH, Items.SOUL_TORCH);
        tag(ModTags.FIRE_LIGHTERS).add(ModItems.FIRE_STARTER.get(), Items.FLINT_AND_STEEL);
        tag(ModTags.COMBS).add(Items.HONEYCOMB);
        ModItems.COMBS.values().forEach(comb -> tag(ModTags.COMBS).add(comb.get()));
        tag(Tags.Items.SLIMEBALLS).add(ModItems.BEE_GLUE.get());
        for (Fruit fruit : Fruit.values()) {
            tag(ItemTags.LEAVES).add(ModItems.FRUIT_LEAVES.get(fruit).get());
            tag(ItemTags.SAPLINGS).add(ModItems.FRUIT_SAPLINGS.get(fruit).get());
        }
        tag(Tags.Items.FOODS_FRUIT).add(ModItems.LEMON.get(), ModItems.MANGO.get());
        tag(ModTags.HAMMERS).add(ModItems.HAMMER.get());
        tag(ModTags.IRON_PLATES).add(ModItems.IRON_PLATE.get());
        copy(Tags.Blocks.CHESTS, Tags.Items.CHESTS);
        tag(ModTags.COPPER_PLATES).add(ModItems.COPPER_PLATE.get());
        tag(ModTags.BRONZE_PLATES).add(ModItems.BRONZE_PLATE.get());
        ModItems.RECORDS.forEach(record -> tag(Tags.Items.MUSIC_DISCS).add(record.get()));
        tag(Tags.Items.SEEDS).add(ModItems.MAIZE.get(), ModItems.COFFEE_BEANS.get(), ModItems.FLAX_SEEDS.get(), ModItems.RAPESEED.get(), ModItems.RICE.get());
        tag(ItemTags.VILLAGER_PLANTABLE_SEEDS).add(ModItems.MAIZE.get(), ModItems.COFFEE_BEANS.get(), ModItems.FLAX_SEEDS.get(), ModItems.RAPESEED.get());
        tag(ItemTags.CHICKEN_FOOD).add(ModItems.MAIZE.get(), ModItems.FLAX_SEEDS.get(), ModItems.RAPESEED.get(), ModItems.RICE.get());
        tag(Tags.Items.CROPS).add(ModItems.RICE.get());
        tag(Tags.Items.FOODS_BREAD).add(ModItems.RICE_BREAD.get());
        tag(ModTags.TANNING_AGENTS).add(ModItems.SAWDUST.get());
        tag(Tags.Items.TOOLS_WRENCH).add(ModItems.WRENCH.get());
        tag(Tags.Items.TOOLS).add(ModItems.HAMMER.get());
        ModItems.NEON_TUBES.forEach(tube -> tag(ModTags.NEON_TUBES).add(tube.get()));
        ModItems.REDSTONE_CABLES.forEach(cable -> tag(ModTags.REDSTONE_CABLES).add(cable.get()));
        copy(ModTags.TIN_ORES, ModTags.TIN_ORE_ITEMS);
        copy(ModTags.URANIUM_ORES, ModTags.URANIUM_ORE_ITEMS);
        tag(ItemTags.SMELTS_TO_GLASS).add(ModItems.MOON_DUST.get(), ModItems.MARS_DUST.get());
        copy(Tags.Blocks.ORES, Tags.Items.ORES);
        copy(Tags.Blocks.ORES_IN_GROUND_STONE, Tags.Items.ORES_IN_GROUND_STONE);
        copy(Tags.Blocks.ORES_IN_GROUND_NETHERRACK, Tags.Items.ORES_IN_GROUND_NETHERRACK);
        copy(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, Tags.Items.ORES_IN_GROUND_DEEPSLATE);
        tag(ModTags.RAW_TIN).add(ModItems.RAW_TIN.get());
        tag(ModTags.RAW_URANIUM).add(ModItems.RAW_URANIUM.get());
        tag(ModTags.URANIUM_INGOTS).add(ModItems.URANIUM_INGOT.get());
        tag(Tags.Items.RAW_MATERIALS).addTag(ModTags.RAW_TIN).addTag(ModTags.RAW_URANIUM).addTag(ModTags.RAW_NIOBIUM);
        tag(ModTags.TIN_INGOTS).add(ModItems.TIN_INGOT.get());
        tag(ModTags.BRONZE_INGOTS).add(ModItems.BRONZE_INGOT.get());
        tag(Tags.Items.INGOTS).addTag(ModTags.ALUMINIUM_INGOTS).addTag(ModTags.TIN_INGOTS).addTag(ModTags.BRONZE_INGOTS).addTag(ModTags.STEEL_INGOTS).addTag(ModTags.URANIUM_INGOTS).addTag(ModTags.TITANIUM_INGOTS).addTag(ModTags.NIOBIUM_INGOTS);
        tag(ModTags.BORE_FILLING).addTag(Tags.Items.COBBLESTONES).addTag(Tags.Items.STONES).addTag(ItemTags.DIRT).add(ModItems.MOON_DUST.get(), ModItems.MARS_DUST.get());
        copy(BlockTags.RAILS, ItemTags.RAILS);
        tag(ItemTags.DYEABLE).add(ModItems.FLARE.get(), ModItems.KITE.get(), ModItems.GOLF_BALL.get(), ModItems.BACKPACK.get());
        tag(ItemTags.HEAD_ARMOR).add(ModItems.DIVING_HELMET.get(), ModItems.GOGGLES.get(), ModItems.VOLT_HELMET.get(), ModItems.ECLIPSE_HELMET.get(), ModItems.NOVA_HELMET.get());
        tag(ItemTags.CHEST_ARMOR).add(ModItems.JETPACK.get(), ModItems.VOLT_CHESTPLATE.get(), ModItems.ECLIPSE_CHESTPLATE.get(), ModItems.NOVA_CHESTPLATE.get(), ModItems.ZERO_G_CHESTPLATE.get());
        tag(ItemTags.LEG_ARMOR).add(ModItems.ELECTRIC_LEGGINGS.get(), ModItems.VOLT_LEGGINGS.get(), ModItems.ECLIPSE_LEGGINGS.get(), ModItems.NOVA_LEGGINGS.get());
        tag(ItemTags.FOOT_ARMOR).add(ModItems.SKATES.get(), ModItems.SPRING_BOOTS.get(), ModItems.MOON_BOOTS.get(), ModItems.VOLT_BOOTS.get(), ModItems.ECLIPSE_BOOTS.get(), ModItems.NOVA_BOOTS.get());
        tag(Tags.Items.TOOLS).add(ModItems.ROCK_DRILL.get(), ModItems.FLAMETHROWER.get(), ModItems.ELECTRIC_DRILL.get(), ModItems.TITANIUM_DRILL.get(), ModItems.NIOBIUM_DRILL.get(), ModItems.CHAINSAW.get(), ModItems.TITANIUM_CHAINSAW.get(), ModItems.NIOBIUM_CHAINSAW.get(), ModItems.EXCHANGER.get(), ModItems.MAGNET.get(), ModItems.ORE_SCANNER.get(), ModItems.MINING_LASER.get(), ModItems.TRACTOR_BEAM.get());
        tag(ModTags.CHEESE).add(ModItems.CHEESE.get(), ModItems.MOON_CHEESE.get());
        tag(ItemTags.DURABILITY_ENCHANTABLE).add(ModItems.FIRE_STARTER.get());
    }
}
