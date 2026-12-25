package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.comfort.GraveBlock;
import io.github.nishiki001.rttc.content.field.LightBlock;
import io.github.nishiki001.rttc.content.field.LightEmitterBlock;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.machine.TwoHigh;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Block;
import io.github.nishiki001.rttc.registry.ModRegistries;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.FireboxBlock;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.content.storage.MetalChestBlock;
import io.github.nishiki001.rttc.content.rail.LevelCrossingBlock;
import io.github.nishiki001.rttc.content.factory.ShutterBlock;
import io.github.nishiki001.rttc.content.gear.WrenchItem;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.door.VaultDoorBlock;
import io.github.nishiki001.rttc.content.pipe.FluidValveBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Block tags (mineable, rttc:charcoal_pit_cover). */
public class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, ExistingFileHelper files) {
        super(output, lookup, RTTC.MODID, files);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        wrench();
        tag(BlockTags.WITHER_IMMUNE).add(ModBlocks.RETURN_CAPSULE.get(), ModBlocks.POCKET_WALL.get(), ModBlocks.ROOM_PORT.get(), ModBlocks.ROOM_EXIT.get());
        tag(BlockTags.DRAGON_IMMUNE).add(ModBlocks.RETURN_CAPSULE.get(), ModBlocks.POCKET_WALL.get(), ModBlocks.ROOM_PORT.get(), ModBlocks.ROOM_EXIT.get());
        tag(BlockTags.RAILS).add(ModBlocks.STATION_RAIL.get(), ModBlocks.SIGNAL_RAIL.get(), ModBlocks.ROUTING_RAIL.get(), ModBlocks.STEEL_RAIL.get(), ModBlocks.CHAIN_LIFT_RAIL.get(), ModBlocks.MAGLEV_RAIL.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.MECHANICAL_HAND.get(), ModBlocks.FLUID_SPOUT.get(), ModBlocks.WATCHER.get(), ModBlocks.STEP_CONTROLLER.get(), ModBlocks.CARRIER_FRAME.get(), ModBlocks.CARRIER_MOTOR.get(), ModBlocks.DREDGE.get(), ModBlocks.VOID_WHEEL.get(), ModBlocks.LAVA_WHEEL.get(), ModBlocks.MAGLEV_FEEDER.get(), ModBlocks.TELEPORT_JAMMER.get(), ModBlocks.TRADING_POST.get(), ModBlocks.THERMOPILE.get(), ModBlocks.MELTER.get(), ModBlocks.SORTING_GATE.get(), ModBlocks.RELAY.get(), ModBlocks.BRAZIER.get(), ModBlocks.ELECTRICITY_METER.get(), ModBlocks.WIND_TURBINE.get(), ModBlocks.COOLING_TOWER.get(), ModBlocks.EVAPORATOR.get(), ModBlocks.ENGRAVER.get(), ModBlocks.BREWING_VAT.get(), ModBlocks.POCKET_ROOM.get(), ModBlocks.VAPORIZER.get(), ModBlocks.SOLAR_TOWER.get(), ModBlocks.HELIOSTAT.get(), ModBlocks.QUANTUM_STORAGE.get(), ModBlocks.STORAGE_UNIT.get(), ModBlocks.EXPORT_PORT.get(), ModBlocks.CRAFTING_PORT.get(), ModBlocks.GEOTHERMAL_WELL.get(), ModBlocks.HEAT_EXCHANGER.get(), ModBlocks.WELL_PIPE.get(), ModBlocks.MIRROR.get(), ModBlocks.AQUARIUM.get(), ModBlocks.STREET_LAMP.get(), ModBlocks.LIGHTHOUSE.get(), ModBlocks.CABLE_CAR_STATION.get(), ModBlocks.CABLE_PYLON.get());
        ModBlocks.TROPHIES.forEach(trophy -> tag(BlockTags.MINEABLE_WITH_PICKAXE).add(trophy.get()));
        ModBlocks.WOODWORK.forEach(work -> tag(BlockTags.MINEABLE_WITH_AXE).add(work.get()));
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.WOODWORKING_BENCH.get(), ModBlocks.TELEGRAPH.get(), ModBlocks.TELEGRAPH_POLE.get(), ModBlocks.ROPE_BRIDGE.get(), ModBlocks.SCARECROW.get(), ModBlocks.WATER_TOWER.get(), ModBlocks.SWING.get(), ModBlocks.STORE_DESK.get(), ModBlocks.STORAGE_INTERFACE.get(), ModBlocks.KEG.get(), ModBlocks.TELESCOPE.get(), ModBlocks.EXPORT_DEPOT.get(), ModBlocks.GRAND_APIARY.get(), ModBlocks.TABLE_LAMP.get(), ModBlocks.LAVA_LAMP.get(), ModBlocks.SOFA.get(), ModBlocks.TRAMPOLINE.get(), ModBlocks.SMOULDERING_LOG_PILE.get(), ModBlocks.CHARCOAL_PILE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.GRAVE.get(), ModBlocks.ADOBE_BRICKS.get(), ModBlocks.BLOOMERY.get(), ModBlocks.CRUCIBLE.get(),
                ModBlocks.CRUCIBLE_LINING.get(), ModBlocks.AIR_HATCH.get());
        for (KineticMaterial material : KineticMaterial.values()) {
            tag(material.tool).add(ModBlocks.SHAFTS.get(material).get(), ModBlocks.GEARBOXES.get(material).get(), ModBlocks.CLUTCHES.get(material).get());
        }
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.THEREMIN.get(), ModBlocks.WATER_WHEEL.get(), ModBlocks.HORSE_MILL.get(), ModBlocks.TREADWHEEL.get(), ModBlocks.CAROUSEL.get(), ModBlocks.CUCKOO_CLOCK.get(), ModBlocks.WINDMILL.get(), ModBlocks.SAW.get(), ModBlocks.WORKBENCH.get(), ModBlocks.BELLOWS.get(),
                ModBlocks.AGITATED_VAT.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.MILLSTONE.get(), ModBlocks.BAUXITE.get(), ModBlocks.ALUMINIUM_BLOCK.get(), ModBlocks.STEAM_HOOD.get(), ModBlocks.MINERAL_TRAP.get(), ModBlocks.SMOKER_STONE.get(), ModBlocks.SINTER.get(), ModBlocks.BOILER.get(), ModBlocks.LARGE_BOILER.get(), ModBlocks.STEEL_BOILER.get(), ModBlocks.STEAM_ENGINE.get(),
                ModBlocks.TRIP_HAMMER.get(), ModBlocks.VAULT_DOOR.get(), ModBlocks.SAUNA_STOVE.get(), ModBlocks.PERISCOPE.get(), ModBlocks.PERISCOPE_TUBE.get(), ModBlocks.CLAW_MACHINE.get(), ModBlocks.POPCORN_MACHINE.get(), ModBlocks.WATER_SLIDE.get(), ModBlocks.TOWER_BELL.get(), ModBlocks.SMOKESTACK.get(), ModBlocks.SEARCHLIGHT.get(), ModBlocks.ROBOT_ARM.get(), ModBlocks.HOLOGRAM_TABLE.get(), ModBlocks.STAR_PROJECTOR.get(), ModBlocks.FOUNTAIN_JET.get(), ModBlocks.BLOCK_BREAKER.get(), ModBlocks.BLOCK_PLACER.get(), ModBlocks.WHISTLE.get(), ModBlocks.CALLIOPE.get(), ModBlocks.SMOKE_MACHINE.get(), ModBlocks.LASER_PROJECTOR.get(), ModBlocks.ARCADE_MACHINE.get(), ModBlocks.LAVA_GENERATOR.get(), ModBlocks.LIGHTNING_TOWER.get(), ModBlocks.ENDER_CRATE.get(), ModBlocks.ENDER_TANK.get(), ModBlocks.MOON_FIELD.get(), ModBlocks.MOON_CRYSTAL_ORE.get(), ModBlocks.MOON_CHEESE_ORE.get(), ModBlocks.LIFE_SUPPORT.get(), ModBlocks.OXYGEN_VENT.get(), ModBlocks.FUEL_PUMP.get(), ModBlocks.WEATHER_STATION.get(), ModBlocks.MOON_PANEL.get(), ModBlocks.MOON_BRICKS.get(), ModBlocks.MOON_STONE.get(), ModBlocks.MISSION_CONTROL.get(), ModBlocks.COLLECTOR.get(), ModBlocks.EXPERIENCE_DRAIN.get(), ModBlocks.MONSTER_MACHINE.get(), ModBlocks.FREEZER.get(), ModBlocks.PASSENGER_TUBE.get(), ModBlocks.COFFEE_MACHINE.get(), ModBlocks.RADAR.get(), ModBlocks.SPRINKLER.get(), ModBlocks.FLOOD_GATE.get(), ModBlocks.LEVEL_CROSSING.get(), ModBlocks.LAUNCH_PAD.get(), ModBlocks.STATION_RAIL.get(), ModBlocks.SIGNAL_RAIL.get(), ModBlocks.ROUTING_RAIL.get(), ModBlocks.STEEL_RAIL.get(), ModBlocks.STAMP_MILL.get(), ModBlocks.BEAM_ENGINE.get(), ModBlocks.PUMP.get(), ModBlocks.DRILL.get(), ModBlocks.BRONZE_CASING.get(), ModBlocks.ENCASED_ADOBE_BRICKS.get(),
                ModBlocks.FLUID_HATCH.get(), ModBlocks.STEAM_BLOOMERY.get(), ModBlocks.STEAM_CRUCIBLE.get(),
                ModBlocks.ACTUATOR.get(), ModBlocks.FLUID_PIPE.get(), ModBlocks.FLUID_VALVE.get(), ModBlocks.FLUID_EXTRACTOR_PIPE.get());
        ModBlocks.ITEM_PIPES.values().forEach(pipe -> tag(BlockTags.MINEABLE_WITH_PICKAXE).add(pipe.get()));
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.KILN_BRICKS.get(), ModBlocks.ENCASED_FIRE_BRICKS.get(), ModBlocks.FIRE_BRICKS.get(), ModBlocks.COKE_OVEN.get(), ModBlocks.BLAST_FURNACE.get(), ModBlocks.STEEL_BLOCK.get(), ModBlocks.TITANIUM_BLOCK.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.RAID_SIREN.get(), ModBlocks.MACHINE_CASING.get(), ModBlocks.WATER_TURBINE.get(), ModBlocks.WINDING.get(), ModBlocks.GOLD_WINDING.get(), ModBlocks.SUPERCONDUCTING_WINDING.get(), ModBlocks.POWER_TERMINAL.get(), ModBlocks.ALTERNATOR.get(), ModBlocks.TRANSFORMER.get(), ModBlocks.LINE_TRANSFORMER.get(), ModBlocks.TESLA_COIL.get(), ModBlocks.SENTRY_GUN.get(), ModBlocks.MOTOR.get(), ModBlocks.QUARRY.get(), ModBlocks.TELEPORTER.get(), ModBlocks.PROJECTOR.get(), ModBlocks.REACTOR_CASING.get(), ModBlocks.REACTOR.get(), ModBlocks.STEAM_TURBINE.get(), ModBlocks.CULTIVATOR.get(), ModBlocks.WAXED_ADOBE_BRICKS.get(), ModBlocks.DIFFUSER.get(), ModBlocks.ENERGY_HATCH.get(), ModBlocks.ITEM_HATCH.get(), ModBlocks.HYGROMETER.get(), ModBlocks.ACIDITY_SENSOR.get(), ModBlocks.CULTIVATOR_MOTOR.get(), ModBlocks.DISTILLATION_TOWER.get(), ModBlocks.MIXING_TANK.get(), ModBlocks.REFINERY.get(), ModBlocks.DIESEL_ENGINE.get(), ModBlocks.ASPHALT.get(), ModBlocks.ASPHALT_SLAB.get(),
                ModBlocks.ACCUMULATOR.get(), ModBlocks.DYNAMO.get(), ModBlocks.COBALT_DYNAMO.get(), ModBlocks.NEODYMIUM_DYNAMO.get(), ModBlocks.LAMP.get(), ModBlocks.FILLER.get(), ModBlocks.BUILDER.get(), ModBlocks.SOLAR_PANEL.get(), ModBlocks.INVERTER.get(), ModBlocks.MACERATOR.get(),
                ModBlocks.ELECTRIC_FURNACE.get(), ModBlocks.PLATE_PRESS.get(), ModBlocks.ELECTROLYZER.get(), ModBlocks.AIR_COMPRESSOR.get(), ModBlocks.CRYOSTAT.get(), ModBlocks.BATTERY_BANK.get(), ModBlocks.BANK_TERMINAL.get(), ModBlocks.SODIUM_CELL.get(), ModBlocks.LITHIUM_CELL.get(), ModBlocks.NIOBIUM_CELL.get(), ModBlocks.RECYCLER.get(), ModBlocks.CHARGING_PAD.get(), ModBlocks.MATTER_FABRICATOR.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.CATWALK.get(), ModBlocks.STEAM_CANNON.get(), ModBlocks.GAUGE.get(), ModBlocks.BARBED_WIRE.get(), ModBlocks.DISPLAY_BOARD.get(), ModBlocks.MAP_BOARD.get(), ModBlocks.ALARM.get(), ModBlocks.POWER_POLE.get(),
                ModBlocks.STATION_CLOCK.get(), ModBlocks.RACE_POST.get(), ModBlocks.KEYPAD.get(), ModBlocks.STEEL_DOOR.get(), ModBlocks.STEEL_TRAPDOOR.get());
        tag(BlockTags.DOORS).add(ModBlocks.STEEL_DOOR.get());
        tag(BlockTags.TRAPDOORS).add(ModBlocks.STEEL_TRAPDOOR.get());
        tag(BlockTags.SNOW_LAYER_CANNOT_SURVIVE_ON).add(ModBlocks.SALT_CRUST.get());
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(ModBlocks.VOLCANIC_SOIL.get(), ModBlocks.PEAT.get(), ModBlocks.DRIED_PEAT.get(), ModBlocks.SALT_CRUST.get(), ModBlocks.GOLF_GREEN.get(), ModBlocks.GOLF_HOLE.get(), ModBlocks.LAWN.get());
        tag(BlockTags.DIRT).add(ModBlocks.LAWN.get());
        tag(BlockTags.ANIMALS_SPAWNABLE_ON).add(ModBlocks.LAWN.get());
        tag(ModTags.MOWN).add(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN);
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.SPEAKER.get(), ModBlocks.SKY_SIGN.get(), ModBlocks.ORRERY.get(), ModBlocks.DART_BOARD.get(), ModBlocks.HOT_TUB.get(), ModBlocks.GALLERY.get(), ModBlocks.DRAUGHTS_TABLE.get(), ModBlocks.POP_UP_TARGET.get(), ModBlocks.BOWLING_PINS.get(), ModBlocks.RADIO.get(), ModBlocks.ZIP_POST.get());
        ModItems.FACTORY.forEach(item -> tag(BlockTags.MINEABLE_WITH_PICKAXE).add(item.get().getBlock()));
        ModBlocks.SHEETS.forEach(sheet -> {
            tag(BlockTags.STAIRS).add(sheet.stairs().get());
            tag(BlockTags.SLABS).add(sheet.slab().get());
        });
        for (ModBlocks.Masonry stone : ModBlocks.MASONRY) {
            Block[] parts = {stone.stairs().get(), stone.slab().get(), stone.wall().get()};
            tag(BlockTags.STAIRS).add(parts[0]);
            tag(BlockTags.SLABS).add(parts[1]);
            tag(BlockTags.WALLS).add(parts[2]);
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(parts);
            if (stone.block() == ModBlocks.REINFORCED_STONE) {
                tag(BlockTags.NEEDS_IRON_TOOL).add(parts);
            }
        }
        for (var item : ModItems.REINFORCED) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(item.get().getBlock());
        }
        tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.REINFORCED_STONE.get(), ModBlocks.WORLD_ANCHOR.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.NUKE.get());
        tag(BlockTags.IMPERMEABLE).add(ModBlocks.REINFORCED_GLASS.get(), ModBlocks.HARDENED_GLASS.get());
        tag(BlockTags.NEEDS_STONE_TOOL).add(ModBlocks.ALUMINIUM_BLOCK.get(), ModBlocks.STEEL_BLOCK.get(), ModBlocks.TITANIUM_BLOCK.get(), ModBlocks.NIOBIUM_BLOCK.get());
        tag(BlockTags.BEACON_BASE_BLOCKS).add(ModBlocks.STEEL_BLOCK.get(), ModBlocks.TITANIUM_BLOCK.get(), ModBlocks.NIOBIUM_BLOCK.get());
        tag(ModTags.STEEL_BLOCKS).add(ModBlocks.STEEL_BLOCK.get());
        tag(ModTags.TITANIUM_BLOCKS).add(ModBlocks.TITANIUM_BLOCK.get());
        tag(ModTags.ALUMINIUM_BLOCKS).add(ModBlocks.ALUMINIUM_BLOCK.get());
        tag(ModTags.NIOBIUM_BLOCKS).add(ModBlocks.NIOBIUM_BLOCK.get());
        tag(Tags.Blocks.STORAGE_BLOCKS).addTag(ModTags.ALUMINIUM_BLOCKS).addTag(ModTags.STEEL_BLOCKS).addTag(ModTags.TITANIUM_BLOCKS).addTag(ModTags.NIOBIUM_BLOCKS);
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.WEIGHT_DRUM.get(), ModBlocks.BAIT_POST.get(), ModBlocks.ESCAPEMENT.get(), ModBlocks.PRINTING_PRESS.get(), ModBlocks.CONVEYOR_BELT.get(), ModBlocks.INCLINED_BELT.get(), ModBlocks.NOTICE_BOARD.get(), ModBlocks.TOY_RAILS.get(), ModBlocks.SEQUENCER.get(), ModBlocks.FAN.get(), ModBlocks.WINCH.get(), ModBlocks.SHOWCASE.get(), ModBlocks.DRAFTING_TABLE.get(), ModBlocks.PARCEL_OFFICE.get(), ModBlocks.PHONOGRAPH.get(), ModBlocks.SHEARER.get(), ModBlocks.FEEDING_TROUGH.get(), ModBlocks.WILD_NEST.get(), ModBlocks.BEEHOUSE.get(), ModBlocks.APIARY.get(), ModBlocks.BEE_TOWER.get(), ModBlocks.CENTRIFUGE.get());
        tag(ModTags.BEE_FLOWERS).addTag(BlockTags.FLOWERS).add(ModBlocks.FLAX.get(), ModBlocks.RAPESEED.get(), ModBlocks.COFFEE_PLANT.get());
        tag(ModTags.WARMS_HOT_TUBS).addTag(BlockTags.FIRE).addTag(BlockTags.CAMPFIRES).add(Blocks.LAVA, Blocks.MAGMA_BLOCK, Blocks.FURNACE, ModBlocks.BOILER.get());
        tag(ModTags.PLOUGHED).addTag(BlockTags.SNOW).addTag(BlockTags.LEAVES).add(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.DEAD_BUSH, Blocks.COBWEB, Blocks.VINE);
        tag(ModTags.BURNS_AWAY).addTag(ModTags.PLOUGHED).add(Blocks.SWEET_BERRY_BUSH, Blocks.BAMBOO, Blocks.BAMBOO_SAPLING, Blocks.GLOW_LICHEN);
        tag(ModTags.FORKLIFT).addTag(Tags.Blocks.CHESTS).addTag(Tags.Blocks.BARRELS).addTag(BlockTags.SHULKER_BOXES).addTag(BlockTags.BEEHIVES).add(Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.BREWING_STAND, Blocks.HOPPER,
                Blocks.DISPENSER, Blocks.DROPPER, Blocks.CRAFTER, Blocks.JUKEBOX, Blocks.LECTERN, Blocks.CHISELED_BOOKSHELF, Blocks.ENCHANTING_TABLE, Blocks.DECORATED_POT);
        ModBlocks.CRATES.values().forEach(crate -> tag(ModTags.FORKLIFT).add(crate.get()));
        ModBlocks.TANKS.values().forEach(tank -> tag(ModTags.FORKLIFT).add(tank.get()));
        tag(ModTags.FORKLIFT).add(ModBlocks.KEG.get(), ModBlocks.BOILER.get(), ModBlocks.SAW.get(), ModBlocks.MILLSTONE.get(), ModBlocks.PRINTING_PRESS.get(), ModBlocks.CENTRIFUGE.get(), ModBlocks.MACERATOR.get(),
                ModBlocks.PLATE_PRESS.get(), ModBlocks.ELECTRIC_FURNACE.get(), ModBlocks.ELECTROLYZER.get(), ModBlocks.SEED_PRESS.get(), ModBlocks.WORKBENCH.get());
        tag(ModTags.OPEN_FLAMES).addTag(BlockTags.FIRE).addTag(BlockTags.CAMPFIRES).add(Blocks.TORCH, Blocks.WALL_TORCH, Blocks.SOUL_TORCH, Blocks.SOUL_WALL_TORCH);
        tag(ModTags.SMOKES).add(Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, ModBlocks.BOILER.get(), ModBlocks.LARGE_BOILER.get(), ModBlocks.STEEL_BOILER.get(), ModBlocks.BLOOMERY.get(), ModBlocks.CRUCIBLE.get(), ModBlocks.STEAM_BLOOMERY.get(),
                ModBlocks.STEAM_CRUCIBLE.get(), ModBlocks.COKE_OVEN.get(), ModBlocks.BLAST_FURNACE.get(), ModBlocks.COMBUSTION_GENERATOR.get(), ModBlocks.ARC_FURNACE.get());
        tag(ModTags.SLEDGE_RUNS).addTag(BlockTags.SNOW).addTag(BlockTags.ICE).add(ModBlocks.MOON_DUST.get(), ModBlocks.MARS_DUST.get());
        tag(ModTags.CARRIERS_LET_GO).addTag(ModTags.BULLDOZED).addTag(Tags.Blocks.ORES).addTag(BlockTags.LOGS).addTag(BlockTags.LEAVES).addTag(BlockTags.ICE).add(Blocks.CLAY, Blocks.END_STONE);
        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED).add(ModBlocks.WORLD_ANCHOR.get(), ModBlocks.QUARRY.get(), ModBlocks.FILLER.get(), ModBlocks.RELAY.get(), ModBlocks.POCKET_ROOM.get(), ModBlocks.TELEPORTER.get(),
                ModBlocks.WINCH.get(), ModBlocks.GALLERY.get(), ModBlocks.HELIOSTAT.get(), ModBlocks.RACE_POST.get(), ModBlocks.RETURN_CAPSULE.get(), ModBlocks.CRAFTING_PORT.get(), ModBlocks.MISSION_CONTROL.get(),
                ModBlocks.DRAWBRIDGE.get(), ModBlocks.LIGHT_BRIDGE.get(), ModBlocks.AIR_CURTAIN.get(), ModBlocks.LANDMARK.get(), ModBlocks.VAULT_DOOR.get(), ModBlocks.EXPORT_PORT.get(), ModBlocks.BANK_TERMINAL.get(), ModBlocks.POWER_TERMINAL.get(), ModBlocks.ENERGY_HATCH.get(), ModBlocks.FLUID_HATCH.get(), ModBlocks.ITEM_HATCH.get());
        tag(ModTags.BULLDOZED).addTag(BlockTags.DIRT).addTag(BlockTags.SAND).addTag(Tags.Blocks.GRAVELS).addTag(BlockTags.BASE_STONE_OVERWORLD).addTag(BlockTags.BASE_STONE_NETHER).addTag(BlockTags.SNOW).addTag(BlockTags.ICE).addTag(Tags.Blocks.ORES)
                .addTag(BlockTags.LEAVES).addTag(BlockTags.FLOWERS).addTag(BlockTags.SAPLINGS).add(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.DEAD_BUSH, Blocks.VINE, Blocks.CACTUS, Blocks.SUGAR_CANE, Blocks.BROWN_MUSHROOM,
                        Blocks.RED_MUSHROOM, Blocks.SANDSTONE, Blocks.RED_SANDSTONE, Blocks.CLAY, Blocks.CALCITE, Blocks.DRIPSTONE_BLOCK, Blocks.POINTED_DRIPSTONE, Blocks.SOUL_SAND, Blocks.SOUL_SOIL, Blocks.END_STONE, ModBlocks.MOON_STONE.get(), ModBlocks.MARE_STONE.get(), ModBlocks.MOON_DUST.get(),
                        ModBlocks.MARS_STONE.get(), ModBlocks.BANDED_MARS_STONE.get(), ModBlocks.MARS_DUST.get(), ModBlocks.VOLCANIC_STONE.get(), ModBlocks.SULPHUR_CRUST.get(), ModBlocks.ASTEROID_STONE.get());
        tag(BlockTags.PLANKS).add(ModBlocks.TREATED_PLANKS.get());
        tag(BlockTags.WOODEN_STAIRS).add(ModBlocks.TREATED_STAIRS.get());
        tag(BlockTags.SLABS).add(ModBlocks.ASPHALT_SLAB.get());
        tag(BlockTags.WOODEN_SLABS).add(ModBlocks.TREATED_SLAB.get());
        tag(BlockTags.CROPS).add(ModBlocks.MAIZE.get(), ModBlocks.COFFEE_PLANT.get(), ModBlocks.FLAX.get(), ModBlocks.RAPESEED.get(), ModBlocks.RICE_EARS.get());
        ModBlocks.ODD_CROPS.forEach(crop -> tag(BlockTags.CROPS).add(crop.get()));
        ModBlocks.TIMBER.forEach((timber, parts) -> {
            tag(timber.logs).add(parts.log().get(), parts.wood().get(), parts.strippedLog().get(), parts.strippedWood().get());
            tag(BlockTags.LOGS_THAT_BURN).addTag(timber.logs);
            tag(BlockTags.OVERWORLD_NATURAL_LOGS).add(parts.log().get());
            tag(BlockTags.PLANKS).add(parts.planks().get());
            tag(BlockTags.WOODEN_STAIRS).add(parts.stairs().get());
            tag(BlockTags.WOODEN_SLABS).add(parts.slab().get());
            tag(BlockTags.WOODEN_FENCES).add(parts.fence().get());
            tag(BlockTags.FENCE_GATES).add(parts.gate().get());
            tag(BlockTags.WOODEN_DOORS).add(parts.door().get());
            tag(BlockTags.WOODEN_TRAPDOORS).add(parts.trapdoor().get());
            tag(BlockTags.WOODEN_PRESSURE_PLATES).add(parts.plate().get());
            tag(BlockTags.WOODEN_BUTTONS).add(parts.button().get());
            tag(Tags.Blocks.FENCES_WOODEN).add(parts.fence().get());
            tag(Tags.Blocks.FENCE_GATES_WOODEN).add(parts.gate().get());
        });
        tag(BlockTags.LEAVES).add(ModBlocks.MAPLE_LEAVES.get());
        tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.MAPLE_LEAVES.get());
        tag(BlockTags.SAPLINGS).add(ModBlocks.MAPLE_SAPLING.get());
        for (Fruit fruit : Fruit.values()) {
            tag(BlockTags.LEAVES).add(ModBlocks.FRUIT_LEAVES.get(fruit).get());
            tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.FRUIT_LEAVES.get(fruit).get());
            tag(BlockTags.SAPLINGS).add(ModBlocks.FRUIT_SAPLINGS.get(fruit).get());
            tag(ModTags.BEE_FLOWERS).add(ModBlocks.FRUIT_LEAVES.get(fruit).get());
        }
        tag(ModTags.REDSTONE_CABLES_REACH).addTags(BlockTags.DOORS, BlockTags.TRAPDOORS, BlockTags.FENCE_GATES).add(Blocks.REDSTONE_LAMP, Blocks.PISTON, Blocks.STICKY_PISTON, Blocks.DISPENSER, Blocks.DROPPER,
                Blocks.HOPPER, ModBlocks.ROBOT_ARM.get(), ModBlocks.SEARCHLIGHT.get(), Blocks.NOTE_BLOCK, Blocks.BELL, Blocks.TNT, ModBlocks.SWITCH.get(), ModBlocks.LAMP.get(), ModBlocks.WHISTLE.get(), ModBlocks.SMOKE_MACHINE.get(), ModBlocks.LASER_PROJECTOR.get(), ModBlocks.DISCO_FLOOR.get(), ModBlocks.MOON_FIELD.get(), ModBlocks.OXYGEN_VENT.get(), ModBlocks.WEATHER_STATION.get(), ModBlocks.MISSION_CONTROL.get(), ModBlocks.COLLECTOR.get(), ModBlocks.NEON_SIGN.get(), ModBlocks.PHONOGRAPH.get(), ModBlocks.CALLIOPE.get(), ModBlocks.SPRINKLER.get(), ModBlocks.FLOOD_GATE.get(), ModBlocks.LEVEL_CROSSING.get(), ModBlocks.LAUNCH_PAD.get(), ModBlocks.ALARM.get(), ModBlocks.SENTRY_GUN.get(), ModBlocks.LAND_MINE.get(), ModBlocks.STEAM_CANNON.get(), ModBlocks.TRANSFORMER.get(), ModBlocks.LINE_TRANSFORMER.get(), ModBlocks.TESLA_COIL.get(), ModBlocks.PROJECTOR.get(),
                ModBlocks.FILLER.get(), ModBlocks.BUILDER.get(), ModBlocks.DIESEL_ENGINE.get(), ModBlocks.TELEPORTER.get(), ModBlocks.WORLD_ANCHOR.get(), ModBlocks.BLOCK_BREAKER.get(), ModBlocks.BLOCK_PLACER.get(), ModBlocks.SHUTTER.get(), ModBlocks.DRAWBRIDGE.get(), ModBlocks.ACTUATOR.get(), ModBlocks.CULTIVATOR.get(), ModBlocks.REACTOR.get());
        ModBlocks.NEON_TUBES.values().forEach(tube -> tag(ModTags.REDSTONE_CABLES_REACH).add(tube.get()));
        ModBlocks.CLUTCHES.values().forEach(clutch -> tag(ModTags.REDSTONE_CABLES_REACH).add(clutch.get()));
        ModBlocks.CRATES.values().forEach(crate -> {
            tag(BlockTags.MINEABLE_WITH_AXE).add(crate.get());
            tag(ModTags.DESK_REACHES).add(crate.get());
        });
        tag(ModTags.DESK_REACHES).addTag(Tags.Blocks.CHESTS_WOODEN).addTag(Tags.Blocks.CHESTS_TRAPPED).addTag(Tags.Blocks.BARRELS).addTag(BlockTags.SHULKER_BOXES);
        ModBlocks.TANKS.values().forEach(tank -> tag(BlockTags.MINEABLE_WITH_PICKAXE).add(tank.get()));
        for (var chest : ModBlocks.METAL_CHESTS.values()) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(chest.get());
            tag(BlockTags.GUARDED_BY_PIGLINS).add(chest.get());
            tag(Tags.Blocks.CHESTS).add(chest.get());
            tag(ModTags.DESK_REACHES).add(chest.get());
        }
        tag(BlockTags.MINEABLE_WITH_PICKAXE).addTag(ModTags.TIN_ORES);
        tag(BlockTags.NEEDS_STONE_TOOL).addTag(ModTags.TIN_ORES);
        tag(ModTags.TIN_ORES).add(ModBlocks.TIN_ORE.get(), ModBlocks.DEEPSLATE_TIN_ORE.get());
        tag(Tags.Blocks.ORES).addTag(ModTags.TIN_ORES);
        tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(ModBlocks.TIN_ORE.get());
        tag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(ModBlocks.DEEPSLATE_TIN_ORE.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).addTag(ModTags.URANIUM_ORES);
        tag(BlockTags.NEEDS_IRON_TOOL).addTag(ModTags.URANIUM_ORES);
        tag(ModTags.URANIUM_ORES).add(ModBlocks.URANIUM_ORE.get(), ModBlocks.DEEPSLATE_URANIUM_ORE.get());
        tag(Tags.Blocks.ORES).addTag(ModTags.URANIUM_ORES);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.MARE_STONE.get(), ModBlocks.ILMENITE_ORE.get());
        tag(Tags.Blocks.ORES).add(ModBlocks.ILMENITE_ORE.get(), ModBlocks.MOON_CHEESE_ORE.get(), ModBlocks.MOON_CRYSTAL_ORE.get(), ModBlocks.STAR_CRYSTAL_ORE.get(), ModBlocks.ION_CRYSTAL_ORE.get());
        tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.ILMENITE_ORE.get(), ModBlocks.MOON_CRYSTAL_ORE.get(), ModBlocks.STAR_CRYSTAL_ORE.get(), ModBlocks.ION_CRYSTAL_ORE.get());
        tag(Tags.Blocks.ORES).add(ModBlocks.BAUXITE.get(), ModBlocks.SULPHUR_ORE.get());
        tag(Tags.Blocks.ORES_IN_GROUND_NETHERRACK).add(ModBlocks.SULPHUR_ORE.get());
        tag(ModTags.NIOBIUM_ORES).add(ModBlocks.NIOBIUM_ORE.get());
        tag(Tags.Blocks.ORES).addTag(ModTags.NIOBIUM_ORES);
        tag(BlockTags.NEEDS_DIAMOND_TOOL).addTag(ModTags.NIOBIUM_ORES);
        tag(BlockTags.MINEABLE_WITH_PICKAXE).addTag(ModTags.NIOBIUM_ORES).add(ModBlocks.BANDED_MARS_STONE.get(), ModBlocks.VOLCANIC_STONE.get(), ModBlocks.SULPHUR_CRUST.get(), ModBlocks.NIOBIUM_BLOCK.get(), ModBlocks.MARS_STONE.get(), ModBlocks.MARS_BRICKS.get(),
                ModBlocks.ASTEROID_STONE.get(), ModBlocks.STAR_CRYSTAL_ORE.get(), ModBlocks.ION_CRYSTAL_ORE.get(), ModBlocks.ION_CRYSTAL_BLOCK.get(), ModBlocks.LIGHT_BRIDGE.get(), ModBlocks.AIR_CURTAIN.get());
        tag(BlockTags.MINEABLE_WITH_SHOVEL).add(ModBlocks.MOON_DUST.get(), ModBlocks.MARS_DUST.get());
        tag(Tags.Blocks.ORES_IN_GROUND_STONE).add(ModBlocks.URANIUM_ORE.get());
        tag(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE).add(ModBlocks.DEEPSLATE_URANIUM_ORE.get());
        tag(ModTags.CHARCOAL_PIT_COVER).addTag(BlockTags.DIRT).addTag(BlockTags.SAND)
                .add(Blocks.GRAVEL, Blocks.CLAY, Blocks.STONE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE);
        tag(ModTags.GREENHOUSE_GLASS).addTag(Tags.Blocks.GLASS_BLOCKS).add(ModBlocks.HARDENED_GLASS.get(), ModBlocks.FACTORY_WINDOW.get(), ModBlocks.REINFORCED_GLASS.get(), ModBlocks.GREENHOUSE_GLASS.get(),
                ModBlocks.GLASS_FLUID_PIPE.get(), ModBlocks.GLASS_ITEM_PIPE.get(), ModBlocks.GLASS_CABLE.get());
        tag(BlockTags.IMPERMEABLE).add(ModBlocks.GREENHOUSE_GLASS.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.GREENHOUSE.get(), ModBlocks.TERRAFORMER.get(), ModBlocks.CRYSTAL_VAT.get(), ModBlocks.CORE_LASER.get(), ModBlocks.WARP_GATE.get(), ModBlocks.ARC_FURNACE.get(), ModBlocks.PARTICLE_COLLIDER.get(), ModBlocks.RADIO_TELESCOPE.get(), ModBlocks.ELECTROLYSIS_HALL.get(), ModBlocks.ASTEROID_CATCHER.get(), ModBlocks.INDUCTION_SPIRE.get(), ModBlocks.ATMOSPHERE_SPIRE.get(), ModBlocks.LEACHING_PLANT.get(), ModBlocks.SULPHUR_ORE.get(), ModBlocks.SPACE_ELEVATOR.get(), ModBlocks.ORBITAL_DOCK.get(), ModBlocks.SUPPLY_CANNON.get(), ModBlocks.SUPPLY_POD.get(), ModBlocks.LASER_LENS.get(), ModBlocks.FUSION_REACTOR.get(), ModBlocks.LOADING_STATION.get(), ModBlocks.TITANIUM_SHELL.get(), ModBlocks.FUSION_COIL.get(), ModBlocks.SEED_PRESS.get(), ModBlocks.FERMENTER.get(), ModBlocks.BIO_REFINERY.get(), ModBlocks.COMBUSTION_GENERATOR.get());
        tag(ModTags.GREENHOUSE_PLANTS).addTag(BlockTags.CROPS).addTag(BlockTags.SAPLINGS).add(Blocks.SUGAR_CANE, Blocks.CACTUS, Blocks.BAMBOO, Blocks.BAMBOO_SAPLING, Blocks.NETHER_WART, Blocks.COCOA,
                Blocks.SWEET_BERRY_BUSH, Blocks.CAVE_VINES, Blocks.KELP, Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM, ModBlocks.TEA_BUSH.get(), ModBlocks.RICE.get());
        ModBlocks.FRUIT_LEAVES.values().forEach(leaves -> tag(ModTags.GREENHOUSE_PLANTS).add(leaves.get()));
        tag(ModTags.AIRTIGHT).add(ModBlocks.CURTAIN_LIGHT.get(), ModBlocks.FLUID_PIPE.get(), ModBlocks.FLUID_EXTRACTOR_PIPE.get(),
                ModBlocks.COPPER_CABLE.get(), ModBlocks.INSULATED_COPPER_CABLE.get(), ModBlocks.SUPERCONDUCTING_CABLE.get(), ModBlocks.SWITCH.get());
        ModBlocks.ITEM_PIPES.values().forEach(pipe -> tag(ModTags.AIRTIGHT).add(pipe.get()));
        ModBlocks.REDSTONE_CABLES.values().forEach(cable -> tag(ModTags.AIRTIGHT).add(cable.get()));
        ModBlocks.SHAFTS.values().forEach(shaft -> tag(ModTags.AIRTIGHT).add(shaft.get()));
        ModBlocks.CLUTCHES.values().forEach(clutch -> tag(ModTags.AIRTIGHT).add(clutch.get()));
    }

    /** All our machines, pipes, cables and shafts. What hangs on something, is part of something bigger or watches one isn't turned. */
    private void wrench() {
        tag(ModTags.WRENCH_TURNS).add(Blocks.DISPENSER, Blocks.DROPPER, Blocks.OBSERVER, Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.REPEATER, Blocks.COMPARATOR);
        tag(ModTags.FLATTENED).addTags(BlockTags.LEAVES, BlockTags.FLOWERS, BlockTags.SAPLINGS, BlockTags.CROPS, BlockTags.WOODEN_FENCES, BlockTags.FENCE_GATES).add(Blocks.SHORT_GRASS, Blocks.TALL_GRASS, Blocks.FERN, Blocks.LARGE_FERN, Blocks.DEAD_BUSH,
                Blocks.SWEET_BERRY_BUSH, Blocks.SUGAR_CANE, Blocks.CACTUS, Blocks.BAMBOO, Blocks.PUMPKIN, Blocks.MELON, Blocks.COBWEB, Blocks.SNOW, Blocks.HAY_BLOCK);
        tag(ModTags.WRENCH_TAKES_DOWN).add(Blocks.DISPENSER, Blocks.DROPPER, Blocks.OBSERVER, Blocks.FURNACE, Blocks.BLAST_FURNACE, Blocks.SMOKER, Blocks.HOPPER);
        for (var entry : ModRegistries.BLOCKS.getEntries()) {
            Block block = entry.get();
            if (block instanceof BedBlock || block instanceof VaultDoorBlock || block instanceof GraveBlock || block instanceof LightBlock || ModBlocks.TIMBER.values().stream().anyMatch(parts -> parts.all().contains(entry))) {
                continue; // nor are vanilla's beds, doors and gates, and light isn't either
            }
            if (WrenchItem.turned(block.defaultBlockState()) != null && !(block instanceof HangingBlock || block instanceof ShutterBlock || block instanceof MetalChestBlock || block instanceof MultiblockController
                    || block instanceof FireboxBlock || block instanceof LevelCrossingBlock || block.defaultBlockState().hasProperty(TwoHigh.HALF))) {
                tag(ModTags.WRENCH_TURNS).add(block);
            }
            if (block != ModBlocks.RETURN_CAPSULE.get() && (block instanceof EntityBlock || block instanceof KineticPart || block instanceof PipeBlock || block instanceof FluidValveBlock || block instanceof LightEmitterBlock)) {
                tag(ModTags.WRENCH_TAKES_DOWN).add(block);
            }
        }
    }
}
