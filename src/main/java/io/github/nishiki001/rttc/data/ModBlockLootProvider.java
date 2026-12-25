package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.orchard.Timber;
import io.github.nishiki001.rttc.content.wood.TwoWoodsBlock;
import io.github.nishiki001.rttc.machine.TwoHigh;
import java.util.List;
import com.google.common.collect.Iterables;
import io.github.nishiki001.rttc.content.bees.BeeBreed;
import io.github.nishiki001.rttc.content.bees.WildNestBlock;
import io.github.nishiki001.rttc.content.orchard.FruitLeavesBlock;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.content.food.PizzaBlock;
import java.util.Map;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import io.github.nishiki001.rttc.content.coffee.CoffeeBlock;
import io.github.nishiki001.rttc.content.door.VaultDoorBlock;
import io.github.nishiki001.rttc.content.farming.RiceBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRegistries;
import java.util.Set;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

/** Block loot tables. Every RTTC block must get one (datagen fails otherwise). */
public class ModBlockLootProvider extends BlockLootSubProvider {
    public ModBlockLootProvider(HolderLookup.Provider registries) {
        super(Set.of(), FeatureFlags.REGISTRY.allFlags(), registries);
    }

    /** Combs for everybody, the bees only for whoever smoked them. */
    private LootTable.Builder wildNest(Block nest) {
        LootTable.Builder table = LootTable.lootTable();
        for (BeeBreed breed : BeeBreed.WILD) {
            var ofBreed = StatePropertiesPredicate.Builder.properties().hasProperty(WildNestBlock.BREED, breed);
            table.withPool(LootPool.lootPool().add(LootItem.lootTableItem(breed.combs().getItem()).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 3))))
                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(nest).setProperties(ofBreed)));
            table.withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.SWARMS.get(breed))).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(nest)
                    .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(WildNestBlock.BREED, breed).hasProperty(WildNestBlock.CALM, true))));
        }
        return table;
    }

    @Override
    protected void generate() {
        dropSelf(ModBlocks.ADOBE_BRICKS.get());
        var fortune = this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        var ripeFlax = LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.FLAX.get())
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, CropBlock.MAX_AGE));
        add(ModBlocks.FLAX.get(), block -> createCropDrops(block, Items.STRING, ModItems.FLAX_SEEDS.get(), ripeFlax));
        add(ModBlocks.MAIZE.get(), block -> createCropDrops(block, ModItems.MAIZE.get(), ModItems.MAIZE.get(), LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, CropBlock.MAX_AGE))));
        add(ModBlocks.RAPESEED.get(), block -> createCropDrops(block, ModItems.RAPESEED.get(), ModItems.RAPESEED.get(), LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, CropBlock.MAX_AGE))));
        Map.of(ModBlocks.FIRE_PEPPER, ModItems.FIRE_PEPPER, ModBlocks.MOONBELL, Items.GLOWSTONE_DUST, ModBlocks.SLIME_BULB, Items.SLIME_BALL, ModBlocks.MARS_POTATO, ModItems.MARS_POTATO)
                .forEach((crop, harvest) -> add(crop.get(), block -> createCropDrops(block, harvest.asItem(), crop.asItem(), LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CropBlock.AGE, CropBlock.MAX_AGE)))));
        for (var machine : List.of(ModBlocks.SEED_PRESS, ModBlocks.FERMENTER, ModBlocks.BIO_REFINERY, ModBlocks.COMBUSTION_GENERATOR)) {
            dropSelf(machine.get());
        }
        add(ModBlocks.COFFEE_PLANT.get(), block -> createCropDrops(block, ModItems.COFFEE_BEANS.get(), ModItems.COFFEE_BEANS.get(), LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(CoffeeBlock.AGE, CoffeeBlock.MAX_AGE))));
        dropOther(ModBlocks.RICE.get(), ModItems.RICE.get());
        add(ModBlocks.RICE_EARS.get(), block -> applyExplosionDecay(block, LootTable.lootTable().withPool(LootPool.lootPool()
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(RiceBlock.AGE, RiceBlock.MAX_AGE)))
                .add(LootItem.lootTableItem(ModItems.RICE.get()).apply(ApplyBonusCount.addBonusBinomialDistributionCount(fortune, 0.5714286F, 3))))));
        ModBlocks.METAL_CHESTS.values().forEach(b -> add(b.get(), this::createNameableBlockEntityTable));
        dropSelf(ModBlocks.AIR_HATCH.get());
        ModBlocks.SHAFTS.values().forEach(b -> dropSelf(b.get()));
        ModBlocks.GEARBOXES.values().forEach(b -> dropSelf(b.get()));
        ModBlocks.CLUTCHES.values().forEach(b -> dropSelf(b.get()));
        dropSelf(ModBlocks.WATER_WHEEL.get());
        dropSelf(ModBlocks.HORSE_MILL.get());
        dropSelf(ModBlocks.TREADWHEEL.get());
        dropSelf(ModBlocks.CAROUSEL.get());
        dropSelf(ModBlocks.WINDMILL.get());
        dropSelf(ModBlocks.SAW.get());
        dropSelf(ModBlocks.WORKBENCH.get());
        dropSelf(ModBlocks.RAID_SIREN.get());
        dropSelf(ModBlocks.STORE_DESK.get());
        dropSelf(ModBlocks.STORAGE_CABLE.get());
        dropWith(ModBlocks.QUANTUM_STORAGE.get(), ModDataComponents.QUANTUM_STORE.get());
        dropWith(ModBlocks.POCKET_ROOM.get(), ModDataComponents.POCKET_ROOM.get());
        dropSelf(ModBlocks.STORAGE_UNIT.get());
        dropSelf(ModBlocks.EXPORT_PORT.get());
        dropSelf(ModBlocks.CRAFTING_PORT.get());
        dropSelf(ModBlocks.STORAGE_INTERFACE.get());
        dropSelf(ModBlocks.BELLOWS.get());
        dropSelf(ModBlocks.MILLSTONE.get());
        dropSelf(ModBlocks.AGITATED_VAT.get());
        dropSelf(ModBlocks.BOILER.get());
        dropSelf(ModBlocks.SMOKESTACK.get());
        dropSelf(ModBlocks.STEAM_HOOD.get());
        dropSelf(ModBlocks.MINERAL_TRAP.get());
        dropSelf(ModBlocks.DREDGE.get());
        dropSelf(ModBlocks.SMOKER_STONE.get());
        dropSelf(ModBlocks.PEAT.get());
        dropSelf(ModBlocks.DRIED_PEAT.get());
        dropSelf(ModBlocks.SINTER.get());
        dropSelf(ModBlocks.BAUXITE.get());
        dropSelf(ModBlocks.ALUMINIUM_BLOCK.get());
        dropSelf(ModBlocks.LARGE_BOILER.get());
        dropSelf(ModBlocks.STEEL_BOILER.get());
        dropSelf(ModBlocks.STEAM_ENGINE.get());
        dropSelf(ModBlocks.TRIP_HAMMER.get());
        dropSelf(ModBlocks.WHISTLE.get());
        dropSelf(ModBlocks.CALLIOPE.get());
        dropSelf(ModBlocks.SPRINKLER.get());
        add(ModBlocks.PIZZA.get(), pizza -> LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(pizza).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(pizza)
                .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(PizzaBlock.SLICES, PizzaBlock.WHOLE))))));
        dropSelf(ModBlocks.LAVA_GENERATOR.get());
        dropSelf(ModBlocks.THERMOPILE.get());
        dropSelf(ModBlocks.RELAY.get());
        dropSelf(ModBlocks.BRAZIER.get());
        dropSelf(ModBlocks.LIGHTNING_TOWER.get());
        dropSelf(ModBlocks.DISCO_FLOOR.get());
        dyed(ModBlocks.ENDER_CRATE.get());
        dyed(ModBlocks.ENDER_TANK.get());
        dyed(ModBlocks.SMOKE_MACHINE.get());
        dyed(ModBlocks.TRAMPOLINE.get());
        dyed(ModBlocks.WATER_SLIDE.get());
        dyed(ModBlocks.SOFA.get());
        dyed(ModBlocks.DOMINO.get());
        dropSelf(ModBlocks.HOT_TUB.get());
        dropSelf(ModBlocks.SAUNA_STOVE.get());
        dyed(ModBlocks.GOLF_HOLE.get());
        dropSelf(ModBlocks.GOLF_GREEN.get());
        add(ModBlocks.LAWN.get(), block -> createSingleItemTableWithSilkTouch(block, Blocks.DIRT));
        dyed(ModBlocks.TABLE_LAMP.get());
        dropOther(ModBlocks.ROPE_BRIDGE.get(), ModItems.ROPE_BRIDGE);
        dyed(ModBlocks.CHANDELIER.get());
        Block scarecrow = ModBlocks.SCARECROW.get();
        add(scarecrow, LootTable.lootTable().withPool(applyExplosionCondition(scarecrow, LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(scarecrow).apply(CopyBlockState.copyState(scarecrow).copy(DyedBlock.COLOUR))
                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(scarecrow).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(TwoHigh.HALF, DoubleBlockHalf.LOWER)))))));
        dyed(ModBlocks.LAVA_LAMP.get());
        dropSelf(ModBlocks.WIND_CHIMES.get());
        dropSelf(ModBlocks.THEREMIN.get());
        add(ModBlocks.PRESENT.get(), block -> LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(block)
                .apply(CopyBlockState.copyState(block).copy(DyedBlock.COLOUR))
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME).include(DataComponents.LORE).include(DataComponents.CONTAINER))))));
        dyed(ModBlocks.CURTAIN.get());
        add(ModBlocks.SLEEPING_BAG.get(), block -> createSinglePropConditionTable(block, BedBlock.PART, BedPart.HEAD));
        add(ModBlocks.HAMMOCK.get(), block -> createSinglePropConditionTable(block, BedBlock.PART, BedPart.HEAD));
        dyed(ModBlocks.LASER_PROJECTOR.get());
        dyed(ModBlocks.FOUNTAIN_JET.get());
        dyed(ModBlocks.LIGHTHOUSE.get());
        add(ModBlocks.ARCADE_MACHINE.get(), block -> createSinglePropConditionTable(block, TwoHigh.HALF, DoubleBlockHalf.LOWER));
        add(ModBlocks.CLAW_MACHINE.get(), block -> createSinglePropConditionTable(block, TwoHigh.HALF, DoubleBlockHalf.LOWER));
        dropSelf(ModBlocks.MOON_FIELD.get());
        dropSelf(ModBlocks.MOON_LAMP.get());
        dropSelf(ModBlocks.LIFE_SUPPORT.get());
        dropSelf(ModBlocks.OXYGEN_VENT.get());
        dropSelf(ModBlocks.ROAD_LINE.get());
        dropSelf(ModBlocks.FINISH_LINE.get());
        dropSelf(ModBlocks.ROAD_ARROW.get());
        dropSelf(ModBlocks.ROAD_CROSSING.get());
        dropSelf(ModBlocks.ROAD_PARKING.get());
        dropSelf(ModBlocks.FUEL_PUMP.get());
        dropSelf(ModBlocks.SHOWCASE.get());
        dropSelf(ModBlocks.AQUARIUM.get());
        dropWith(ModBlocks.KEG.get(), ModDataComponents.KEG.get());
        dropSelf(ModBlocks.WEATHER_STATION.get());
        dropSelf(ModBlocks.MOON_PANEL.get());
        dropSelf(ModBlocks.MOON_BRICKS.get());
        for (var block : List.of(ModBlocks.MARS_DUST, ModBlocks.MARS_STONE, ModBlocks.BANDED_MARS_STONE, ModBlocks.VOLCANIC_STONE, ModBlocks.MARS_BRICKS, ModBlocks.NIOBIUM_BLOCK)) {
            dropSelf(block.get());
        }
        add(ModBlocks.NIOBIUM_ORE.get(), block -> createOreDrop(block, ModItems.RAW_NIOBIUM.get()));
        dropSelf(ModBlocks.VOLCANIC_SOIL.get());
        for (var block : List.of(ModBlocks.SULPHUR_ORE, ModBlocks.SULPHUR_CRUST)) {
            add(block.get(), b -> createSilkTouchDispatchTable(b, applyExplosionDecay(b, LootItem.lootTableItem(ModItems.SULPHUR.get())
                    .apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 3))).apply(ApplyBonusCount.addOreBonusCount(this.registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE))))));
        }
        add(ModBlocks.SALT_CRUST.get(), block -> createSilkTouchDispatchTable(block, applyExplosionDecay(block, LootItem.lootTableItem(ModItems.SALT.get()).apply(SetItemCountFunction.setCount(UniformGenerator.between(2, 4))))));
        add(ModBlocks.MOON_STONE.get(), block -> createSingleItemTableWithSilkTouch(block, ModItems.MOON_ROCK));
        dropSelf(ModBlocks.MOON_DUST.get());
        dropSelf(ModBlocks.ASTEROID_STONE.get());
        dropSelf(ModBlocks.LIGHT_BRIDGE.get());
        dropSelf(ModBlocks.AIR_CURTAIN.get());
        add(ModBlocks.STAR_CRYSTAL_ORE.get(), block -> createOreDrop(block, ModItems.STAR_CRYSTAL.get()));
        add(ModBlocks.ION_CRYSTAL_ORE.get(), block -> createOreDrop(block, ModItems.ION_CRYSTAL.get()));
        dropSelf(ModBlocks.ION_CRYSTAL_BLOCK.get());
        add(ModBlocks.MOON_CHEESE_ORE.get(), block -> createOreDrop(block, ModItems.MOON_CHEESE.get()));
        add(ModBlocks.MOON_CRYSTAL_ORE.get(), block -> createOreDrop(block, ModItems.MOON_CRYSTAL.get()));
        dropSelf(ModBlocks.MARE_STONE.get());
        add(ModBlocks.ILMENITE_ORE.get(), block -> createOreDrop(block, ModItems.ILMENITE.get()));
        dropSelf(ModBlocks.MISSION_CONTROL.get());
        dropSelf(ModBlocks.DRAFTING_TABLE.get());
        dropSelf(ModBlocks.PARCEL_OFFICE.get());
        dropSelf(ModBlocks.COLLECTOR.get());
        dropSelf(ModBlocks.ROBOT_ARM.get());
        dropSelf(ModBlocks.NEON_SIGN.get());
        dropSelf(ModBlocks.GEOTHERMAL_WELL.get());
        dropSelf(ModBlocks.HEAT_EXCHANGER.get());
        dropSelf(ModBlocks.WELL_PIPE.get());
        dropSelf(ModBlocks.EVAPORATOR.get());
        dropSelf(ModBlocks.SOLAR_TOWER.get());
        dropSelf(ModBlocks.HELIOSTAT.get());
        dropSelf(ModBlocks.MIRROR.get());
        dropSelf(ModBlocks.SKY_SIGN.get());
        dropWith(ModBlocks.EXPERIENCE_DRAIN.get(), ModDataComponents.FLUID.get());
        dropSelf(ModBlocks.MONSTER_MACHINE.get());
        dropSelf(ModBlocks.ENGRAVER.get());
        dropSelf(ModBlocks.BREWING_VAT.get());
        dropSelf(ModBlocks.TRADING_POST.get());
        dropSelf(ModBlocks.VAPORIZER.get());
        dropSelf(ModBlocks.TELEPORT_JAMMER.get());
        dropSelf(ModBlocks.FREEZER.get());
        dropSelf(ModBlocks.MELTER.get());
        dropSelf(ModBlocks.CARRIER_FRAME.get());
        dropSelf(ModBlocks.CARRIER_MOTOR.get());
        dropSelf(ModBlocks.PASSENGER_TUBE.get());
        dropSelf(ModBlocks.COFFEE_MACHINE.get());
        dropSelf(ModBlocks.POPCORN_MACHINE.get());
        for (Timber.Parts parts : ModBlocks.TIMBER.values()) {
            parts.all().stream().filter(block -> block != parts.slab() && block != parts.door()).forEach(block -> dropSelf(block.get()));
            add(parts.slab().get(), this::createSlabItemTable);
            add(parts.door().get(), this::createDoorTable);
        }
        dropSelf(ModBlocks.MAPLE_SAPLING.get());
        dropSelf(ModBlocks.TREE_TAP.get());
        add(ModBlocks.MAPLE_LEAVES.get(), block -> createLeavesDrops(block, ModBlocks.MAPLE_SAPLING.get(), 0.05F));
        ModBlocks.FRUIT_SAPLINGS.values().forEach(sapling -> dropSelf(sapling.get()));
        ModBlocks.FRUIT_LEAVES.forEach((fruit, leaves) -> add(leaves.get(), block -> createLeavesDrops(block, ModBlocks.FRUIT_SAPLINGS.get(fruit).get(), 0.05F)
                .withPool(LootPool.lootPool().add(LootItem.lootTableItem(fruit.item())).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                        .setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(FruitLeavesBlock.STAGE, FruitLeavesBlock.RIPE))))));
        add(ModBlocks.TEA_BUSH.get(), block -> LootTable.lootTable().withPool(LootPool.lootPool().add(LootItem.lootTableItem(ModItems.TEA_LEAVES))));
        dropSelf(ModBlocks.RADAR.get());
        dropSelf(ModBlocks.HOLOGRAM_TABLE.get());
        dropSelf(ModBlocks.STAR_PROJECTOR.get());
        dropSelf(ModBlocks.SWING.get());
        dropSelf(ModBlocks.PHONOGRAPH.get());
        dropSelf(ModBlocks.SPEAKER.get());
        dropWith(ModBlocks.SEQUENCER.get(), ModDataComponents.TUNE.get());
        dropWith(ModBlocks.STEP_CONTROLLER.get(), ModDataComponents.PROGRAM.get());
        dropSelf(ModBlocks.WATCHER.get());
        dropSelf(ModBlocks.SHEARER.get());
        dropSelf(ModBlocks.FEEDING_TROUGH.get());
        dropSelf(ModBlocks.BAIT_POST.get());
        dropSelf(ModBlocks.SORTING_GATE.get());
        dropSelf(ModBlocks.CENTRIFUGE.get());
        dropSelf(ModBlocks.PRINTING_PRESS.get());
        dropSelf(ModBlocks.APIARY.get());
        add(ModBlocks.BEE_TOWER.get(), block -> createSinglePropConditionTable(block, TwoHigh.HALF, DoubleBlockHalf.LOWER));
        dropSelf(ModBlocks.BEEHOUSE.get());
        add(ModBlocks.WILD_NEST.get(), this::wildNest);
        dropSelf(ModBlocks.FLOOD_GATE.get());
        dropSelf(ModBlocks.LEVEL_CROSSING.get());
        dropSelf(ModBlocks.LAUNCH_PAD.get());
        dropSelf(ModBlocks.STATION_RAIL.get());
        dropSelf(ModBlocks.STEEL_RAIL.get());
        dropSelf(ModBlocks.CHAIN_LIFT_RAIL.get());
        dropSelf(ModBlocks.MAGLEV_RAIL.get());
        dropSelf(ModBlocks.MAGLEV_FEEDER.get());
        dropSelf(ModBlocks.ROUTING_RAIL.get());
        dropSelf(ModBlocks.SIGNAL_RAIL.get());
        dropSelf(ModBlocks.STAMP_MILL.get());
        dropSelf(ModBlocks.BEAM_ENGINE.get());
        dropSelf(ModBlocks.BRONZE_CASING.get());
        dropSelf(ModBlocks.ENCASED_ADOBE_BRICKS.get());
        dropSelf(ModBlocks.ENCASED_FIRE_BRICKS.get());
        dropSelf(ModBlocks.FLUID_HATCH.get());
        add(ModBlocks.STEAM_BLOOMERY.get(), this::createNameableBlockEntityTable);
        add(ModBlocks.STEAM_CRUCIBLE.get(), this::createNameableBlockEntityTable);
        dropSelf(ModBlocks.KILN_BRICKS.get());
        dropSelf(ModBlocks.FIRE_BRICKS.get());
        dropSelf(ModBlocks.COKE_OVEN.get());
        dropSelf(ModBlocks.STEEL_BLOCK.get());
        dropSelf(ModBlocks.TITANIUM_BLOCK.get());
        add(ModBlocks.BLAST_FURNACE.get(), this::createNameableBlockEntityTable);
        dropSelf(ModBlocks.TREATED_PLANKS.get());
        dropSelf(ModBlocks.TREATED_STAIRS.get());
        add(ModBlocks.TREATED_SLAB.get(), this::createSlabItemTable);
        add(ModBlocks.ASPHALT_SLAB.get(), this::createSlabItemTable);
        dropSelf(ModBlocks.ASPHALT.get());
        dropSelf(ModBlocks.CATWALK.get());
        dropSelf(ModBlocks.GAUGE.get());
        dropSelf(ModBlocks.DISPLAY_BOARD.get());
        dropSelf(ModBlocks.MAP_BOARD.get());
        dropSelf(ModBlocks.NOTICE_BOARD.get());
        dropSelf(ModBlocks.ALARM.get());
        dropSelf(ModBlocks.STATION_CLOCK.get());
        dropSelf(ModBlocks.CUCKOO_CLOCK.get());
        dropSelf(ModBlocks.TOWER_BELL.get());
        dropSelf(ModBlocks.RACE_POST.get());
        dropSelf(ModBlocks.TOY_RAILS.get());
        dropSelf(ModBlocks.KEYPAD.get());
        dropSelf(ModBlocks.STEEL_TRAPDOOR.get());
        add(ModBlocks.STEEL_DOOR.get(), this::createDoorTable);
        add(ModBlocks.VAULT_DOOR.get(), block -> LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool().add(LootItem.lootTableItem(block).when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block).setProperties(StatePropertiesPredicate.Builder.properties().hasProperty(VaultDoorBlock.PART, VaultDoorBlock.MIDDLE)))))));
        dropSelf(ModBlocks.RADIO.get());
        dropSelf(ModBlocks.LOGIC_PLATE.get());
        dropSelf(ModBlocks.HOURGLASS.get());
        dropSelf(ModBlocks.GARLAND_HOOK.get());
        dropSelf(ModBlocks.ZIP_POST.get());
        dropSelf(ModBlocks.TELEGRAPH.get());
        dropSelf(ModBlocks.TELEGRAPH_POLE.get());
        dropSelf(ModBlocks.DART_BOARD.get());
        dropSelf(ModBlocks.GALLERY.get());
        dropSelf(ModBlocks.DRAUGHTS_TABLE.get());
        dropSelf(ModBlocks.TELESCOPE.get());
        dropSelf(ModBlocks.PERISCOPE.get());
        dropSelf(ModBlocks.PERISCOPE_TUBE.get());
        dropSelf(ModBlocks.ORRERY.get());
        dropSelf(ModBlocks.STREET_LAMP.get());
        dropSelf(ModBlocks.POP_UP_TARGET.get());
        dropSelf(ModBlocks.BOWLING_PINS.get());
        dropSelf(ModBlocks.CABLE_CAR_STATION.get());
        dropSelf(ModBlocks.CABLE_PYLON.get());
        dropSelf(ModBlocks.POWER_POLE.get());
        ModBlocks.NEON_TUBES.values().forEach(tube -> dropSelf(tube.get()));
        dropSelf(ModBlocks.BARBED_WIRE.get());
        dropSelf(ModBlocks.LAND_MINE.get());
        ModBlocks.REDSTONE_CABLES.values().forEach(cable -> dropSelf(cable.get()));
        dropSelf(ModBlocks.STEAM_CANNON.get());
        for (var item : Iterables.concat(ModItems.FACTORY, ModItems.MASONRY)) {
            Block block = item.get().getBlock();
            add(block, block instanceof SlabBlock ? createSlabItemTable(block) : createSingleItemTable(block));
        }
        dropSelf(ModBlocks.PUMP.get());
        ModBlocks.CRATES.values().forEach(b -> dropWith(b.get(), ModDataComponents.CRATE.get()));
        ModBlocks.TANKS.values().forEach(b -> dropWith(b.get(), ModDataComponents.FLUID.get()));
        dropSelf(ModBlocks.COPPER_CABLE.get());
        dropSelf(ModBlocks.INSULATED_COPPER_CABLE.get());
        dropSelf(ModBlocks.SUPERCONDUCTING_CABLE.get());
        dropSelf(ModBlocks.MACHINE_CASING.get());
        ModItems.CHARGES.forEach(item -> dropSelf(item.get().getBlock()));
        ModItems.REINFORCED.forEach(item -> dropSelf(item.get().getBlock()));
        ModItems.ELECTRIC.forEach(item -> dropSelf(item.get().getBlock()));
        add(ModBlocks.REACTOR.get(), this::createNameableBlockEntityTable);
        add(ModBlocks.URANIUM_ORE.get(), block -> createOreDrop(block, ModItems.RAW_URANIUM.get()));
        add(ModBlocks.DEEPSLATE_URANIUM_ORE.get(), block -> createOreDrop(block, ModItems.RAW_URANIUM.get()));
        dropWith(ModBlocks.ACCUMULATOR.get(), ModDataComponents.ENERGY.get());
        dropWith(ModBlocks.BATTERY_BANK.get(), ModDataComponents.ENERGY.get());
        dropSelf(ModBlocks.DRILL.get());
        ModBlocks.ITEM_PIPES.values().forEach(pipe -> dropSelf(pipe.get()));
        dropSelf(ModBlocks.ACTUATOR.get());
        dropSelf(ModBlocks.CONVEYOR_BELT.get());
        dropSelf(ModBlocks.INCLINED_BELT.get());
        dropSelf(ModBlocks.FAN.get());
        dropSelf(ModBlocks.BLOCK_BREAKER.get());
        dropSelf(ModBlocks.BLOCK_PLACER.get());
        dropSelf(ModBlocks.MECHANICAL_HAND.get());
        dropSelf(ModBlocks.WINCH.get());
        dropSelf(ModBlocks.WEIGHT_DRUM.get());
        dropSelf(ModBlocks.ESCAPEMENT.get());
        dropSelf(ModBlocks.CULTIVATOR.get());
        dropSelf(ModBlocks.WAXED_ADOBE_BRICKS.get());
        dropSelf(ModBlocks.DIFFUSER.get());
        dropSelf(ModBlocks.ENERGY_HATCH.get());
        dropSelf(ModBlocks.ITEM_HATCH.get());
        dropSelf(ModBlocks.HYGROMETER.get());
        dropSelf(ModBlocks.ACIDITY_SENSOR.get());
        dropSelf(ModBlocks.CULTIVATOR_MOTOR.get());
        dropSelf(ModBlocks.FLUID_PIPE.get());
        dropSelf(ModBlocks.FLUID_VALVE.get());
        dropSelf(ModBlocks.FLUID_SPOUT.get());
        dropSelf(ModBlocks.GREENHOUSE.get());
        dropSelf(ModBlocks.TERRAFORMER.get());
        dropSelf(ModBlocks.FUSION_REACTOR.get());
        dropSelf(ModBlocks.CORE_LASER.get());
        dropSelf(ModBlocks.WARP_GATE.get());
        dropSelf(ModBlocks.ARC_FURNACE.get());
        dropSelf(ModBlocks.ELECTROLYSIS_HALL.get());
        dropSelf(ModBlocks.LEACHING_PLANT.get());
        dropSelf(ModBlocks.CRYSTAL_VAT.get());
        dropSelf(ModBlocks.TREMOR_FERN.get());
        dropSelf(ModBlocks.GLOWCAP.get());
        dropSelf(ModBlocks.ATMOSPHERE_SPIRE.get());
        dropSelf(ModBlocks.INDUCTION_SPIRE.get());
        dropSelf(ModBlocks.ASTEROID_CATCHER.get());
        dropSelf(ModBlocks.RADIO_TELESCOPE.get());
        dropSelf(ModBlocks.PARTICLE_COLLIDER.get());
        dropSelf(ModBlocks.SPACE_ELEVATOR.get());
        dropSelf(ModBlocks.ORBITAL_DOCK.get());
        dropSelf(ModBlocks.SUPPLY_CANNON.get());
        dropSelf(ModBlocks.EXPORT_DEPOT.get());
        ModBlocks.TROPHIES.forEach(trophy -> dropSelf(trophy.get()));
        dropSelf(ModBlocks.LASER_LENS.get());
        dropSelf(ModBlocks.LOADING_STATION.get());
        dropSelf(ModBlocks.WATER_TOWER.get());
        dropSelf(ModBlocks.GRAND_APIARY.get());
        dropSelf(ModBlocks.WOODWORKING_BENCH.get());
        ModBlocks.WOODWORK.forEach(work -> add(work.get(), block -> LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(block).apply(CopyBlockState.copyState(block).copy(TwoWoodsBlock.FIRST).copy(TwoWoodsBlock.SECOND)))))));
        dropSelf(ModBlocks.TITANIUM_SHELL.get());
        dropSelf(ModBlocks.FUSION_COIL.get());
        dropWhenSilkTouch(ModBlocks.GREENHOUSE_GLASS.get());
        dropSelf(ModBlocks.GLASS_FLUID_PIPE.get());
        dropSelf(ModBlocks.GLASS_ITEM_PIPE.get());
        dropSelf(ModBlocks.GLASS_CABLE.get());
        dropSelf(ModBlocks.FLUID_EXTRACTOR_PIPE.get());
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

    /** Itself, and what is inside. */
    private void dropWith(Block block, DataComponentType<?> content) {
        add(block, LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(block)
                .apply(CopyComponentsFunction.copyComponents(CopyComponentsFunction.Source.BLOCK_ENTITY).include(DataComponents.CUSTOM_NAME).include(content))))));
    }

    @Override
    protected Iterable<Block> getKnownBlocks() {
        return ModRegistries.BLOCKS.getEntries().stream().map(h -> (Block) h.get()).filter(b -> !(b instanceof LiquidBlock)).toList();
    }

    /** Remembers its colour. */
    private void dyed(Block block) {
        add(block, LootTable.lootTable().withPool(applyExplosionCondition(block, LootPool.lootPool().setRolls(ConstantValue.exactly(1)).add(LootItem.lootTableItem(block).apply(CopyBlockState.copyState(block).copy(DyedBlock.COLOUR))))));
    }
}
