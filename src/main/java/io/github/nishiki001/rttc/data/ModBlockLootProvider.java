package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRegistries;
import java.util.Set;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** Block loot tables. Every RTTC block must get one (datagen fails otherwise). */
public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.ADOBE_BRICKS.get());
        ModBlocks.METAL_CHESTS.values().forEach(b -> add(b.get(), this::createNameableBlockEntityTable));
        dropSelf(ModBlocks.AIR_HATCH.get());
        ModBlocks.SHAFTS.values().forEach(b -> dropSelf(b.get()));
        ModBlocks.GEARBOXES.values().forEach(b -> dropSelf(b.get()));
        ModBlocks.CLUTCHES.values().forEach(b -> dropSelf(b.get()));
        dropSelf(ModBlocks.WATER_WHEEL.get());
        dropSelf(ModBlocks.WINDMILL.get());
        dropSelf(ModBlocks.SAW.get());
        dropSelf(ModBlocks.BELLOWS.get());
        dropSelf(ModBlocks.MILLSTONE.get());
        add(ModBlocks.TIN_ORE.get(), block -> createOreDrop(block, ModItems.RAW_TIN.get()));
        add(ModBlocks.DEEPSLATE_TIN_ORE.get(), block -> createOreDrop(block, ModItems.RAW_TIN.get()));
        dropSelf(ModBlocks.CRUCIBLE_LINING.get());
        add(ModBlocks.CRUCIBLE.get(), this::createNameableBlockEntityTable);
        add(ModBlocks.BLOOMERY.get(), this::createNameableBlockEntityTable);
        add(ModBlocks.SMOULDERING_LOG_PILE.get(), noDrop());
        add(ModBlocks.CHARCOAL_PILE.get(), block -> LootTable.lootTable().withPool(applyExplosionCondition(block,
                LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(Items.CHARCOAL).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F)))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModRegistries.BLOCKS.getEntries().stream().map(h -> (Block) h.get()).toList();
    }
}
