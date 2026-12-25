package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.telegraph.TelegraphPoleBlock;
import io.github.nishiki001.rttc.content.telegraph.TelegraphBlock;
import io.github.nishiki001.rttc.content.zipline.RopeBridgeBlock;
import io.github.nishiki001.rttc.content.farming.ScarecrowBlock;
import io.github.nishiki001.rttc.content.comfort.ChandelierBlock;
import io.github.nishiki001.rttc.content.steam.SmokestackBlock;
import io.github.nishiki001.rttc.content.gauge.CuckooClockBlock;
import io.github.nishiki001.rttc.content.slide.WaterSlideBlock;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.alarm.AlarmBlock;
import io.github.nishiki001.rttc.content.bees.BeeBreed;
import io.github.nishiki001.rttc.content.bees.WildNestBlock;
import io.github.nishiki001.rttc.content.belt.InclinedBeltBlock;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlock;
import io.github.nishiki001.rttc.content.cannon.SupplyPodBlock;
import io.github.nishiki001.rttc.content.coffee.CoffeeBlock;
import io.github.nishiki001.rttc.content.comfort.CurtainBlock;
import io.github.nishiki001.rttc.content.comfort.HotTubBlock;
import io.github.nishiki001.rttc.content.comfort.SofaBlock;
import io.github.nishiki001.rttc.content.comfort.TableLampBlock;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlock;
import io.github.nishiki001.rttc.content.door.KeypadBlock;
import io.github.nishiki001.rttc.content.electric.AccumulatorBlock;
import io.github.nishiki001.rttc.content.electric.DynamoBlock;
import io.github.nishiki001.rttc.content.electric.InverterBlock;
import io.github.nishiki001.rttc.content.electric.LampBlock;
import io.github.nishiki001.rttc.content.electric.SwitchBlock;
import io.github.nishiki001.rttc.content.electric.TransformerBlock;
import io.github.nishiki001.rttc.content.electric.WindingBlock;
import io.github.nishiki001.rttc.content.export.TrophyBlock;
import io.github.nishiki001.rttc.content.factory.CatwalkBlock;
import io.github.nishiki001.rttc.content.factory.DiscoFloorBlock;
import io.github.nishiki001.rttc.content.factory.DrawbridgeBlock;
import io.github.nishiki001.rttc.content.factory.NeonTubeBlock;
import io.github.nishiki001.rttc.content.factory.ShutterBlock;
import io.github.nishiki001.rttc.content.farming.RiceBlock;
import io.github.nishiki001.rttc.content.field.LightBlock;
import io.github.nishiki001.rttc.content.field.LightEmitterBlock;
import io.github.nishiki001.rttc.content.food.PizzaBlock;
import io.github.nishiki001.rttc.content.food.PopcornMachineBlock;
import io.github.nishiki001.rttc.content.freezer.CryostatBlock;
import io.github.nishiki001.rttc.content.games.BowlingPinsBlockEntity;
import io.github.nishiki001.rttc.content.games.PopUpTargetBlock;
import io.github.nishiki001.rttc.content.gauge.GaugeBlock;
import io.github.nishiki001.rttc.content.gauge.StationClockBlock;
import io.github.nishiki001.rttc.content.gauge.TowerBellBlock;
import io.github.nishiki001.rttc.content.hologram.HologramTableBlock;
import io.github.nishiki001.rttc.content.hologram.StarProjectorBlock;
import io.github.nishiki001.rttc.content.toy.DominoBlock;
import io.github.nishiki001.rttc.content.launch.LaunchPadBlock;
import io.github.nishiki001.rttc.content.leather.AgitatedVatBlock;
import io.github.nishiki001.rttc.content.lighthouse.LighthouseBlock;
import io.github.nishiki001.rttc.content.livestock.FeedingTroughBlock;
import io.github.nishiki001.rttc.content.livestock.SortingGateBlock;
import io.github.nishiki001.rttc.content.logic.LogicPlateBlock;
import io.github.nishiki001.rttc.content.logic.StepControllerBlock;
import io.github.nishiki001.rttc.content.logic.WatcherBlock;
import io.github.nishiki001.rttc.content.moon.AuraBlock;
import io.github.nishiki001.rttc.content.music.PhonographBlock;
import io.github.nishiki001.rttc.content.music.SequencerBlock;
import io.github.nishiki001.rttc.content.music.ThereminBlock;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlock;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.orchard.FruitLeavesBlock;
import io.github.nishiki001.rttc.content.orchard.TeaBushBlock;
import io.github.nishiki001.rttc.content.orchard.TreeTapBlock;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.content.party.GarlandHookBlock;
import io.github.nishiki001.rttc.content.party.LaserProjectorBlock;
import io.github.nishiki001.rttc.content.pipe.FluidValveBlock;
import io.github.nishiki001.rttc.content.pipe.ItemPipeBlock;
import io.github.nishiki001.rttc.content.pipe.OneWayPipeBlock;
import io.github.nishiki001.rttc.content.pipe.SortingPipeBlock;
import io.github.nishiki001.rttc.content.race.RacePostBlock;
import io.github.nishiki001.rttc.content.radio.RadioBlock;
import io.github.nishiki001.rttc.content.raid.RaidSirenBlock;
import io.github.nishiki001.rttc.content.rail.LevelCrossingBlock;
import io.github.nishiki001.rttc.content.rail.RoutingRailBlock;
import io.github.nishiki001.rttc.content.rail.SignalRailBlock;
import io.github.nishiki001.rttc.content.rail.StraightRailBlock;
import io.github.nishiki001.rttc.content.relay.RelayBlock;
import io.github.nishiki001.rttc.content.road.LawnBlock;
import io.github.nishiki001.rttc.content.road.RoadMarkingBlock;
import io.github.nishiki001.rttc.content.road.StreetLampBlock;
import io.github.nishiki001.rttc.content.steam.BoilerBlock;
import io.github.nishiki001.rttc.content.steam.CalliopeBlock;
import io.github.nishiki001.rttc.content.steam.SteamCannonBlock;
import io.github.nishiki001.rttc.content.telescope.PeriscopeTubeBlock;
import io.github.nishiki001.rttc.content.toy.ToyRailsBlock;
import io.github.nishiki001.rttc.content.ward.BrazierBlock;
import io.github.nishiki001.rttc.content.wood.ParquetPattern;
import io.github.nishiki001.rttc.content.wood.TableBlock;
import io.github.nishiki001.rttc.content.wood.TwoWoodsBlock;
import io.github.nishiki001.rttc.content.wood.Wood;
import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.electric.ElectricMachineBlock;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.hearth.HearthBlock;
import io.github.nishiki001.rttc.kinetic.ClutchBlock;
import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.RotorBlock;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.machine.TwoHigh;
import io.github.nishiki001.rttc.multiblock.FireboxBlock;
import io.github.nishiki001.rttc.registry.Liquid;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.SculkSensorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.level.block.state.properties.SculkSensorPhase;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.MultiPartBlockStateBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Blockstates and block models. */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper files) {
        super(output, RTTC.MODID, files);
    }

    @Override
    protected void registerStatesAndModels() {
        simpleBlock(ModBlocks.SMOULDERING_LOG_PILE.get());
        simpleBlock(ModBlocks.CHARCOAL_PILE.get());
        simpleBlock(ModBlocks.ADOBE_BRICKS.get());
        simpleBlock(ModBlocks.TIN_ORE.get());
        simpleBlock(ModBlocks.DEEPSLATE_TIN_ORE.get());
        bloomery(ModBlocks.BLOOMERY.get(), "bloomery", "adobe_bricks");
        bloomery(ModBlocks.STEAM_BLOOMERY.get(), "steam_bloomery", "encased_adobe_bricks");
        crucible(ModBlocks.CRUCIBLE.get(), "crucible", "adobe_bricks");
        crucible(ModBlocks.STEAM_CRUCIBLE.get(), "steam_crucible", "encased_adobe_bricks");
        crucibleLining();
        crop(ModBlocks.COFFEE_PLANT.get(), "coffee_plant", CoffeeBlock.AGE, 0, 0, 1, 1, 2, 2, 2, 3);
        simpleBlock(ModBlocks.GLOWCAP.get(), models().cross("glowcap", modLoc("block/glowcap")).renderType("cutout"));
        ModelFile fern = models().cross("tremor_fern", modLoc("block/tremor_fern")).renderType("cutout"), folded = models().cross("tremor_fern_folded", modLoc("block/tremor_fern_folded")).renderType("cutout");
        getVariantBuilder(ModBlocks.TREMOR_FERN.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(SculkSensorBlock.getPhase(state) == SculkSensorPhase.ACTIVE ? folded : fern).build(),
                SculkSensorBlock.POWER, SculkSensorBlock.WATERLOGGED);
        getVariantBuilder(ModBlocks.TEA_BUSH.get()).forAllStates(state -> {
            String stage = "tea_bush_stage" + state.getValue(TeaBushBlock.AGE);
            return ConfiguredModel.builder().modelFile(models().cross(stage, modLoc("block/" + stage)).renderType("cutout")).build();
        });
        timber();
        for (Fruit fruit : Fruit.values()) {
            String leaves = fruit.id + "_leaves", sapling = fruit.id + "_sapling";
            getVariantBuilder(ModBlocks.FRUIT_LEAVES.get(fruit).get()).forAllStatesExcept(state -> {
                int stage = state.getValue(FruitLeavesBlock.STAGE);
                String name = stage == 0 ? leaves : leaves + "_" + stage;
                return ConfiguredModel.builder().modelFile(models().cubeAll(name, modLoc("block/" + name)).renderType("cutout_mipped")).build();
            }, FruitLeavesBlock.DISTANCE, FruitLeavesBlock.PERSISTENT, FruitLeavesBlock.WATERLOGGED);
            simpleBlock(ModBlocks.FRUIT_SAPLINGS.get(fruit).get(), models().cross(sapling, modLoc("block/" + sapling)).renderType("cutout"));
        }
        crop(ModBlocks.MAIZE.get(), "maize", CropBlock.AGE, 0, 0, 1, 1, 2, 2, 2, 3);
        crop(ModBlocks.FLAX.get(), "flax", CropBlock.AGE, 0, 0, 1, 1, 2, 2, 2, 3); // like carrots
        for (var crop : ModBlocks.ODD_CROPS) {
            crop(crop.get(), crop.getId().getPath(), CropBlock.AGE, 0, 0, 1, 1, 2, 2, 2, 3);
        }
        crop(ModBlocks.RAPESEED.get(), "rapeseed", CropBlock.AGE, 0, 0, 1, 1, 2, 2, 2, 3);
        crop(ModBlocks.RICE.get(), "rice", RiceBlock.AGE, 0, 1, 2, 3);
        crop(ModBlocks.RICE_EARS.get(), "rice_ears", RiceBlock.AGE, 0, 1, 2, 3);
        ModBlocks.TANKS.values().forEach(tank -> simpleBlock(tank.get(),
                models().cubeAll(tank.getId().getPath(), blockTexture(tank.get())).renderType("cutout")));
        ModBlocks.CRATES.values().forEach(crate -> {
            String name = crate.getId().getPath();
            horizontalBlock(crate.get(), models().orientable(name, modLoc("block/" + name), modLoc("block/" + name + "_front"), modLoc("block/" + name)));
        });
        ModBlocks.METAL_CHESTS.forEach((metal, block) -> // drawn by its renderer
                simpleBlock(block.get(), models().getBuilder(metal.id()).texture("particle", modLoc("block/" + metal.id()))));
        horizontalBlock(ModBlocks.AIR_HATCH.get(), hearth("air_hatch", "air_hatch_front", "adobe_bricks"));
        for (KineticMaterial material : KineticMaterial.values()) {
            shaft(material);
            gearbox(material);
            clutch(material);
        }
        waterWheel();
        treadwheel();
        horseMill();
        windmill();
        saw();
        millstone();
        ResourceLocation workbench = modLoc("block/automatic_workbench_side");
        ModelFile workbenchModel = models().cube("automatic_workbench", mcLoc("block/oak_planks"), modLoc("block/automatic_workbench_top"), modLoc("block/automatic_workbench_front"), workbench, workbench, workbench)
                .texture("particle", workbench);
        horizontalBlock(ModBlocks.WORKBENCH.get(), state -> workbenchModel);
        ResourceLocation desk = modLoc("block/store_desk_side");
        ModelFile deskModel = models().cube("store_desk", mcLoc("block/oak_planks"), modLoc("block/store_desk_top"), modLoc("block/store_desk_front"), desk, desk, desk).texture("particle", desk);
        horizontalBlock(ModBlocks.STORE_DESK.get(), state -> deskModel);
        List.of(ModBlocks.STORAGE_INTERFACE, ModBlocks.STORAGE_UNIT, ModBlocks.EXPORT_PORT, ModBlocks.CRAFTING_PORT).forEach(block -> simpleBlock(block.get()));
        BlockModelBuilder cableMiddle = part("storage_cable", "storage_cable"), cableArm = part("storage_cable_arm", "storage_cable"), cableItem = part("storage_cable_item", "storage_cable");
        box(cableMiddle, "#metal", 6, 6, 6, 10, 10, 10);
        box(cableArm, "#metal", 6, 6, 0, 10, 10, 6);
        box(cableItem, "#metal", 6, 6, 1, 10, 10, 15);
        arms(getMultipartBuilder(ModBlocks.STORAGE_CABLE.get()).part().modelFile(cableMiddle).addModel().end(), cableArm);
        bellows();
        agitatedVat();
        boiler(ModBlocks.BOILER.get(), "boiler", "bronze_casing", "boiler_top");
        boiler(ModBlocks.LARGE_BOILER.get(), "large_boiler", "bronze_casing", "bronze_casing");
        boiler(ModBlocks.STEEL_BOILER.get(), "steel_boiler", "machine_casing", "machine_casing");
        steamEngine();
        tripHammer();
        stampMill();
        beamEngine();
        conveyorBelt();
        inclinedBelt();
        simpleBlock(ModBlocks.BRONZE_CASING.get());
        simpleBlock(ModBlocks.ENCASED_ADOBE_BRICKS.get());
        simpleBlock(ModBlocks.ENCASED_FIRE_BRICKS.get());
        simpleBlock(ModBlocks.FLUID_HATCH.get());
        simpleBlock(ModBlocks.KILN_BRICKS.get());
        simpleBlock(ModBlocks.FIRE_BRICKS.get());
        cokeOven();
        bloomery(ModBlocks.BLAST_FURNACE.get(), "blast_furnace", "fire_bricks");
        simpleBlock(ModBlocks.STEEL_BLOCK.get());
        simpleBlock(ModBlocks.TITANIUM_BLOCK.get());
        simpleBlock(ModFluids.CREOSOTE.block.get(), models().getBuilder("creosote").texture("particle", mcLoc("block/water_still")));
        simpleBlock(ModFluids.EXPERIENCE.block.get(), models().getBuilder("liquid_experience").texture("particle", mcLoc("block/water_still")));
        simpleBlock(ModBlocks.EXPERIENCE_DRAIN.get(), models().cubeBottomTop("experience_drain", modLoc("block/experience_drain_side"), modLoc("block/bronze_casing"), modLoc("block/experience_drain_top")));
        simpleBlock(ModBlocks.MOON_PANEL.get(), models().withExistingParent("moon_panel", "block/template_daylight_detector").texture("top", modLoc("block/moon_panel_top")).texture("side", modLoc("block/solar_panel_side")));
        ModelFile fuelPump = models().orientable("fuel_pump", modLoc("block/fuel_pump_side"), modLoc("block/fuel_pump_front"), modLoc("block/machine_casing"));
        horizontalBlock(ModBlocks.FUEL_PUMP.get(), state -> fuelPump);
        for (DeferredBlock<? extends RoadMarkingBlock> marking : List.of(ModBlocks.FINISH_LINE, ModBlocks.ROAD_LINE, ModBlocks.ROAD_ARROW, ModBlocks.ROAD_CROSSING, ModBlocks.ROAD_PARKING)) {
            String name = marking.getId().getPath();
            BlockModelBuilder paint = models().withExistingParent(name, mcLoc("block/block")).renderType("cutout").texture("paint", modLoc("block/" + name)).texture("particle", "#paint");
            paint.element().from(0, 0.2F, 0).to(16, 0.2F, 16).face(Direction.UP).uvs(0, 0, 16, 16).texture("#paint").end().end();
            horizontalBlock(marking.get(), state -> paint, 180);
        }
        ModelFile control = models().orientable("mission_control", modLoc("block/machine_casing"), modLoc("block/mission_control_front"), modLoc("block/machine_casing"));
        horizontalBlock(ModBlocks.MISSION_CONTROL.get(), state -> control);
        simpleBlock(ModBlocks.MOON_STONE.get(), ConfiguredModel.allRotations(cubeAll(ModBlocks.MOON_STONE.get()), false));
        simpleBlock(ModBlocks.MOON_DUST.get());
        for (var block : List.of(ModBlocks.MARS_DUST, ModBlocks.MARS_STONE, ModBlocks.BANDED_MARS_STONE, ModBlocks.VOLCANIC_STONE, ModBlocks.SULPHUR_CRUST, ModBlocks.MARS_BRICKS, ModBlocks.NIOBIUM_ORE, ModBlocks.NIOBIUM_BLOCK)) {
            simpleBlock(block.get());
        }
        simpleBlock(ModBlocks.MOON_CHEESE_ORE.get());
        simpleBlock(ModBlocks.ASTEROID_STONE.get(), ConfiguredModel.allRotations(cubeAll(ModBlocks.ASTEROID_STONE.get()), false));
        simpleBlock(ModBlocks.STAR_CRYSTAL_ORE.get());
        simpleBlock(ModBlocks.ION_CRYSTAL_ORE.get());
        simpleBlock(ModBlocks.ION_CRYSTAL_BLOCK.get());
        simpleBlock(ModBlocks.MOON_CRYSTAL_ORE.get());
        simpleBlock(ModBlocks.MARE_STONE.get());
        simpleBlock(ModBlocks.ILMENITE_ORE.get());
        simpleBlock(ModBlocks.MOON_LAMP.get());
        dyedBlock(ModBlocks.ENDER_CRATE, "ender_crate_side", "ender_crate");
        dyedBlock(ModBlocks.ENDER_TANK, "ender_tank", "ender_tank");
        dyedBlock(ModBlocks.SMOKE_MACHINE, "machine_casing", "smoke_machine_top");
        laserProjector();
        lights();
        trampoline();
        games();
        golf();
        sofa();
        sleepingBag();
        hammock();
        BlockModelBuilder grave = part("grave", "grave").texture("stone", mcLoc("block/stone"));
        box(grave, "#stone", 1, 0, 1, 15, 2, 15);
        box(grave, "#metal", 2, 2, 9, 14, 13, 12);
        box(grave, "#stone", 3, 13, 9, 13, 14, 12);
        horizontalBlock(ModBlocks.GRAVE.get(), grave);
        arcadeMachine();
        clawMachine();
        smokestack();
        discoFloor();
        horizontalBlock(ModBlocks.LIGHTNING_TOWER.get(), models().orientable("lightning_tower", modLoc("block/machine_casing"), modLoc("block/lightning_tower"), modLoc("block/lightning_tower_top")));
        pizza();
        hangGlider();
        auraBlock(ModBlocks.LIFE_SUPPORT);
        auraBlock(ModBlocks.MOON_FIELD);
        simpleBlock(ModBlocks.MOON_BRICKS.get());
        simpleBlock(ModBlocks.COLLECTOR.get(), models().cubeBottomTop("collector", modLoc("block/collector_side"), modLoc("block/machine_casing"), modLoc("block/collector_top")));
        ModelFile office = models().orientable("parcel_office", modLoc("block/parcel_office_side"), modLoc("block/parcel_office_front"), modLoc("block/parcel_office_top"));
        horizontalBlock(ModBlocks.PARCEL_OFFICE.get(), state -> office);
        simpleBlock(ModFluids.OIL.block.get(), models().getBuilder("oil").texture("particle", modLoc("block/oil_still")));
        simpleBlock(ModFluids.TAR.block.get(), models().getBuilder("tar").texture("particle", modLoc("block/tar_still")));
        for (Liquid liquid : List.of(ModFluids.DIESEL, ModFluids.ETHANOL, ModFluids.PLANT_OIL, ModFluids.BIODIESEL, ModFluids.KEROSENE, ModFluids.ROCKET_FUEL, ModFluids.LUNAR_SOLUTION, ModFluids.BRINE)) {
            simpleBlock(liquid.block.get(), models().getBuilder(liquid.block.getId().getPath()).texture("particle", mcLoc("block/water_still")));
        }
        simpleBlock(ModBlocks.ASPHALT.get());
        slabBlock(ModBlocks.ASPHALT_SLAB.get(), modLoc("block/asphalt"), modLoc("block/asphalt"));
        for (DeferredBlock<? extends FacingElectricBlock> machine : List.of(ModBlocks.FUSION_REACTOR, ModBlocks.CORE_LASER, ModBlocks.WARP_GATE, ModBlocks.ARC_FURNACE, ModBlocks.PARTICLE_COLLIDER, ModBlocks.RADIO_TELESCOPE, ModBlocks.ELECTROLYSIS_HALL, ModBlocks.ASTEROID_CATCHER, ModBlocks.INDUCTION_SPIRE, ModBlocks.ATMOSPHERE_SPIRE, ModBlocks.LEACHING_PLANT, ModBlocks.CRYSTAL_VAT, ModBlocks.MATTER_FABRICATOR, ModBlocks.QUANTUM_STORAGE, ModBlocks.SPACE_ELEVATOR, ModBlocks.ORBITAL_DOCK, ModBlocks.SUPPLY_CANNON, ModBlocks.SEED_PRESS, ModBlocks.FERMENTER, ModBlocks.BIO_REFINERY, ModBlocks.COMBUSTION_GENERATOR, ModBlocks.MIXING_TANK, ModBlocks.DISTILLATION_TOWER, ModBlocks.REFINERY, ModBlocks.LAVA_GENERATOR, ModBlocks.OXYGEN_VENT, ModBlocks.GREENHOUSE, ModBlocks.TERRAFORMER, ModBlocks.COOLING_TOWER, ModBlocks.EVAPORATOR, ModBlocks.SOLAR_TOWER, ModBlocks.GEOTHERMAL_WELL)) {
            String name = machine.getId().getPath();
            ModelFile off = electricMachine(name, name + "_front"), on = electricMachine(name + "_on", name + "_front_on");
            horizontalBlock(machine.get(), state -> state.getValue(BlockStateProperties.LIT) ? on : off);
        }
        ModelFile engine = electricMachine("diesel_engine", "diesel_engine_front"), engineOn = electricMachine("diesel_engine_on", "diesel_engine_front_on");
        horizontalBlock(ModBlocks.DIESEL_ENGINE.get(), state -> state.getValue(KineticPart.TURNING) ? engineOn : engine);
        BlockModelBuilder piston = part("diesel_piston", "bronze_casing").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"));
        box(piston, "#iron", 3, 9, 5, 13, 11, 11);
        box(piston, "#dark", 3.5F, 8, 5.5F, 12.5F, 9, 10.5F);
        box(piston, "#metal", 3, 5, 5, 13, 8, 11);
        box(piston, "#iron", 7, 0, 7, 9, 5, 9);
        box(part("pump_hose", "pump_hose"), "#metal", 6, 0, 6, 10, 16, 10);
        simpleBlock(ModBlocks.TREATED_PLANKS.get());
        stairsBlock(ModBlocks.TREATED_STAIRS.get(), modLoc("block/treated_planks"));
        slabBlock(ModBlocks.TREATED_SLAB.get(), modLoc("block/treated_planks"), modLoc("block/treated_planks"));
        ModBlocks.ITEM_PIPES.forEach((material, pipe) -> pipe(pipe.get(), material.id));
        actuator();
        locomotive();
        dieselLocomotive();
        passengerCarriage();
        handcar();
        snowPlough();
        tunnelBoreHead();
        tunnelBore();
        straightRail(ModBlocks.STATION_RAIL.get(), "station_rail");
        Function<BlockState, String> signal = state -> "signal_rail" + switch (state.getValue(SignalRailBlock.WAY)) {
            case BOTH -> "";
            case UP -> "_up";
            case DOWN -> "_down";
        } + (state.getValue(SignalRailBlock.RED) ? "_red" : "");
        straightRail(ModBlocks.SIGNAL_RAIL.get(), signal, state -> railModel(signal.apply(state), "", "rail_flat"));
        straightRail(ModBlocks.STEEL_RAIL.get(), "steel_rail");
        straightRail(ModBlocks.CHAIN_LIFT_RAIL.get(), state -> {
            RailShape shape = state.getValue(StraightRailBlock.SHAPE);
            String speed = !state.getValue(KineticPart.TURNING) || !shape.isAscending() ? "" : switch (state.getValue(KineticPart.SPEED)) {
                case 1 -> "_slow";
                case 2 -> "_medium";
                default -> "_fast";
            };
            return "chain_lift_rail" + speed + (speed.isEmpty() || shape == RailShape.ASCENDING_NORTH || shape == RailShape.ASCENDING_EAST ? "" : "_back");
        }, state -> railModel("chain_lift_rail", "", "rail_flat"));
        straightRail(ModBlocks.MAGLEV_RAIL.get(), "maglev_rail");
        simpleBlock(ModBlocks.MAGLEV_FEEDER.get(), models().cubeBottomTop("maglev_feeder", modLoc("block/maglev_feeder"), modLoc("block/machine_casing"), modLoc("block/maglev_feeder_top")));
        routingRail();
        whistle();
        calliope();
        sprinkler();
        cultivator();
        fan();
        arm(ModBlocks.BLOCK_BREAKER.get(), "block_breaker");
        arm(ModBlocks.BLOCK_PLACER.get(), "block_placer");
        arm(ModBlocks.MECHANICAL_HAND.get(), "mechanical_hand");
        winch();
        weightDrum();
        cable(ModBlocks.COPPER_CABLE.get(), "copper_cable", 2);
        cable(ModBlocks.INSULATED_COPPER_CABLE.get(), "insulated_copper_cable", 3);
        superconductingCable();
        for (DeferredBlock<? extends Block> machine : List.of(ModBlocks.AIR_COMPRESSOR, ModBlocks.BATTERY_BANK)) {
            horizontalBlock(machine.get(), electricMachine(machine.getId().getPath(), machine.getId().getPath() + "_front"));
        }
        simpleBlock(ModBlocks.BANK_TERMINAL.get());
        simpleBlock(ModBlocks.TITANIUM_SHELL.get());
        ModBlocks.PARQUET.forEach(this::parquet);
        furniture();
        tableLamp();
        chandelier();
        scarecrow();
        ropeBridge();
        lavaLamp();
        present();
        curtain();
        simpleBlock(ModBlocks.WOODWORKING_BENCH.get(), models().cubeBottomTop("woodworking_bench", modLoc("block/woodworking_bench_side"), mcLoc("block/spruce_planks"), modLoc("block/woodworking_bench_top")));
        ModelFile loading = models().orientable("loading_station", modLoc("block/bronze_casing"), modLoc("block/loading_station_front"), modLoc("block/bronze_casing"));
        horizontalBlock(ModBlocks.LOADING_STATION.get(), state -> loading);
        ModelFile tower = models().orientable("water_tower", modLoc("block/treated_planks"), modLoc("block/water_tower_front"), modLoc("block/treated_planks"));
        horizontalBlock(ModBlocks.WATER_TOWER.get(), state -> tower);
        BlockModelBuilder hoop = part("water_tower_hoop", "steel_block"); // a quarter, and the middle of the tank is at -9
        largeBox(hoop, "#metal", -9, 7, 31, 15.5F, 9, 31.5F);
        largeBox(hoop, "#metal", 15, 7, 15.5F, 15.5F, 9, 31.5F);
        largeBox(hoop, "#metal", 15.5F, 7, 15, 31.5F, 9, 15.5F);
        largeBox(hoop, "#metal", 31, 7, -9, 31.5F, 9, 15.5F);
        BlockModelBuilder spout = part("water_tower_spout", "steel_block").texture("iron", mcLoc("block/iron_block"));
        largeBox(spout, "#iron", 6, 6, -16, 10, 7, 16); // a gutter with a hood at its end
        largeBox(spout, "#metal", 5, 6, -16, 6, 10, 16);
        largeBox(spout, "#metal", 10, 6, -16, 11, 10, 16);
        largeBox(spout, "#metal", 4, 4, -16, 5, 11, -11);
        largeBox(spout, "#metal", 11, 4, -16, 12, 11, -11);
        largeBox(spout, "#metal", 5, 4, -16, 11, 11, -15);
        box(part("loading_station_pipe", "steel_block"), "#metal", 6, 0, 6, 10, 16, 10);
        BlockModelBuilder nozzle = part("loading_station_nozzle", "steel_block");
        box(nozzle, "#metal", 4, 0, 4, 12, 3, 12);
        box(nozzle, "#metal", 5, 3, 5, 11, 5, 11);
        ModelFile depot = models().orientable("export_depot", modLoc("block/treated_planks"), modLoc("block/export_depot_front"), modLoc("block/treated_planks"));
        horizontalBlock(ModBlocks.EXPORT_DEPOT.get(), state -> depot);
        List<ResourceLocation> metals = List.of(modLoc("block/bronze_casing"), mcLoc("block/gold_block"), modLoc("block/titanium_block"), modLoc("block/niobium_block"), mcLoc("block/diamond_block"));
        for (int i = 0; i < metals.size(); i++) {
            TrophyBlock trophy = ModBlocks.TROPHIES.get(i).get();
            simpleBlock(trophy, trophy(ModBlocks.TROPHIES.get(i).getId().getPath(), metals.get(i)));
        }
        BlockModelBuilder lens = part("laser_lens", "titanium_shell").texture("lens", modLoc("block/laser_lens"));
        box(lens, "#metal", 1, 10, 1, 15, 16, 15);
        box(lens, "#metal", 4, 6, 4, 12, 10, 12);
        box(lens, "#lens", 5, 3, 5, 11, 6, 11);
        simpleBlock(ModBlocks.LASER_LENS.get(), lens);
        axisBlock(ModBlocks.FUSION_COIL.get(), modLoc("block/fusion_coil"), modLoc("block/fusion_coil_top"));
        ModelFile upright = models().cubeColumn("cryostat", modLoc("block/cryostat"), modLoc("block/cryostat_end"));
        ModelFile lying = models().cubeColumnHorizontal("cryostat_horizontal", modLoc("block/cryostat"), modLoc("block/cryostat_end"));
        getVariantBuilder(ModBlocks.CRYOSTAT.get()).forAllStatesExcept(state -> {
            Direction.Axis axis = state.getValue(CryostatBlock.AXIS);
            return ConfiguredModel.builder().modelFile(axis.isVertical() ? upright : lying).rotationX(axis.isVertical() ? 0 : 90).rotationY(axis == Direction.Axis.X ? 90 : 0).build();
        }, PipeBlock.PROPERTY_BY_DIRECTION.values().toArray(Property[]::new));
        for (DeferredBlock<? extends Block> cell : List.of(ModBlocks.SODIUM_CELL, ModBlocks.LITHIUM_CELL, ModBlocks.NIOBIUM_CELL)) {
            ResourceLocation side = blockTexture(cell.get()), top = modLoc("block/battery_cell_top");
            simpleBlock(cell.get(), models().cubeBottomTop(cell.getId().getPath(), side, top, top));
        }
        powerPole();
        returnCapsule();
        showcase();
        aquarium();
        keg();
        laidTable();
        weatherStation();
        roadCar();
        bulldozer();
        mower();
        hovercraft();
        biplane();
        fireEngine();
        helicopter();
        trailer();
        balsaGlider();
        ModelFile lawn = models().withExistingParent("lawn", mcLoc("block/grass_block")).texture("top", modLoc("block/lawn_light"));
        ModelFile darkLawn = models().withExistingParent("lawn_dark", mcLoc("block/grass_block")).texture("top", modLoc("block/lawn_dark"));
        getVariantBuilder(ModBlocks.LAWN.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(LawnBlock.DARK) ? darkLawn : lawn).build());
        simpleBlockItem(ModBlocks.LAWN.get(), lawn);
        bumperCar();
        sledge();
        moonRocket();
        draftingTable();
        neonSign();
        passengerTube();
        coffeeMachine();
        popcornMachine();
        hologramTable();
        starProjector();
        dominoes();
        robotArm();
        carousel();
        cuckooClock();
        waterSlide();
        swing();
        towerBell();
        fountainJet();
        ModelFile radar = electricMachine("radar", "radar_front");
        horizontalBlock(ModBlocks.RADAR.get(), state -> radar);
        raidSiren();
        ModelFile freezer = electricMachine("freezer", "freezer_front"), monsters = electricMachine("monster_machine", "monster_machine_front");
        horizontalBlock(ModBlocks.FREEZER.get(), state -> freezer);
        ModelFile melter = electricMachine("melter", "melter_front");
        horizontalBlock(ModBlocks.MELTER.get(), state -> melter);
        simpleBlock(ModBlocks.CARRIER_FRAME.get(), models().cubeAll("carrier_frame", modLoc("block/carrier_frame")).renderType("cutout"));
        directionalBlock(ModBlocks.CARRIER_MOTOR.get(), models().cubeBottomTop("carrier_motor", modLoc("block/carrier_motor_side"), modLoc("block/carrier_motor_back"), modLoc("block/carrier_motor_front")));
        horizontalBlock(ModBlocks.MONSTER_MACHINE.get(), state -> monsters);
        ModelFile engraver = electricMachine("engraver", "engraver_front");
        horizontalBlock(ModBlocks.ENGRAVER.get(), state -> engraver);
        ModelFile vat = electricMachine("brewing_vat", "brewing_vat_front");
        horizontalBlock(ModBlocks.BREWING_VAT.get(), state -> vat);
        ModelFile post = electricMachine("trading_post", "trading_post_front");
        horizontalBlock(ModBlocks.TRADING_POST.get(), state -> post);
        auraBlock(ModBlocks.VAPORIZER);
        auraBlock(ModBlocks.TELEPORT_JAMMER);
        simpleBlock(ModBlocks.POCKET_ROOM.get(), models().cubeBottomTop("pocket_room", modLoc("block/pocket_room"), modLoc("block/pocket_room_top"), modLoc("block/pocket_room_top")));
        simpleBlock(ModBlocks.POCKET_WALL.get());
        simpleBlock(ModBlocks.ROOM_PORT.get());
        simpleBlock(ModBlocks.ROOM_EXIT.get());
        phonograph();
        livestock();
        bees();
        simpleBlock(ModBlocks.FLOOD_GATE.get(), models().cubeBottomTop("flood_gate", modLoc("block/flood_gate_side"), modLoc("block/flood_gate_bottom"), modLoc("block/boiler_top")));
        levelCrossing();
        launchPad();
        powerSwitch();
        for (DeferredBlock<WindingBlock> winding : List.of(ModBlocks.WINDING, ModBlocks.GOLD_WINDING, ModBlocks.SUPERCONDUCTING_WINDING)) {
            String name = winding.getId().getPath();
            simpleBlock(winding.get(), models().cubeColumn(name, modLoc("block/" + name), modLoc("block/" + name + "_top")));
        }
        simpleBlock(ModBlocks.POWER_TERMINAL.get());
        inverter();
        simpleBlock(ModBlocks.TESLA_COIL.get(), models().cubeBottomTop("tesla_coil", modLoc("block/tesla_coil"), modLoc("block/machine_casing"), modLoc("block/copper_winding_top")));
        ModelFile motor = models().cube("electric_motor", modLoc("block/electric_motor"), modLoc("block/electric_motor"), modLoc("block/dynamo_front"), modLoc("block/machine_casing"),
                modLoc("block/electric_motor"), modLoc("block/electric_motor")).texture("particle", modLoc("block/machine_casing"));
        horizontalBlock(ModBlocks.MOTOR.get(), state -> motor);
        horizontalBlock(ModBlocks.QUARRY.get(), electricMachine("quarry", "quarry_front"));
        ModelFile filler = electricMachine("filler", "filler_front");
        horizontalBlock(ModBlocks.FILLER.get(), state -> filler);
        ModelFile builder = electricMachine("builder", "builder_front");
        horizontalBlock(ModBlocks.BUILDER.get(), state -> builder);
        simpleBlock(ModBlocks.SOLAR_PANEL.get(), models().withExistingParent("solar_panel", "block/template_daylight_detector").texture("top", modLoc("block/solar_panel_top")).texture("side", modLoc("block/solar_panel_side")));
        ModelFile flare = models().torch("supply_flare_lit", modLoc("block/supply_flare_lit")).renderType("cutout"), pod = models().cubeColumn("supply_pod", modLoc("block/supply_pod"), modLoc("block/supply_pod_end"));
        getVariantBuilder(ModBlocks.SUPPLY_POD.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(SupplyPodBlock.LANDED) ? pod : flare).build());
        simpleBlock(ModBlocks.LANDMARK.get(), models().torch("landmark", modLoc("block/landmark")).renderType("cutout"));
        box(part("quarry_beam", "quarry_frame"), "#metal", 6, 6, 0, 10, 10, 16);
        box(part("quarry_beam_begin", "quarry_frame"), "#metal", 6, 6, 10, 10, 10, 16); // from a post to the next block
        box(part("quarry_beam_end", "quarry_frame"), "#metal", 6, 6, 0, 10, 10, 6);
        box(part("quarry_post_top", "quarry_frame"), "#metal", 6, 6, 6, 10, 10, 16); // upright, it ends as high as the beams
        box(part("quarry_head", "machine_casing"), "#metal", 3, 4, 3, 13, 12, 13);
        glowingTop(ModBlocks.TELEPORTER.get(), "teleporter");
        glowingTop(ModBlocks.PROJECTOR.get(), "force_field_projector");
        simpleBlock(ModBlocks.URANIUM_ORE.get());
        simpleBlock(ModBlocks.SULPHUR_ORE.get());
        simpleBlock(ModBlocks.VOLCANIC_SOIL.get(), models().cubeTop("volcanic_soil", modLoc("block/volcanic_soil"), modLoc("block/volcanic_soil_top")));
        simpleBlock(ModBlocks.VOLCANIC_VENT.get());
        simpleBlock(ModBlocks.SINTER.get());
        simpleBlock(ModBlocks.SMOKER_STONE.get());
        simpleBlock(ModBlocks.GAS_SEAM.get());
        simpleBlock(ModBlocks.THERMOPILE.get());
        ModelFile relay = cubeAll(ModBlocks.RELAY.get()), relayLinked = models().cubeAll("relay_linked", modLoc("block/relay_linked"));
        getVariantBuilder(ModBlocks.RELAY.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(RelayBlock.LINKED) ? relayLinked : relay).build());
        simpleBlock(ModBlocks.SMOKER_VENT.get(), models().cubeBottomTop("smoker_vent", modLoc("block/smoker_stone"), modLoc("block/smoker_stone"), modLoc("block/smoker_vent")));
        simpleBlock(ModBlocks.SALT_CRUST.get());
        simpleBlock(ModBlocks.PEAT.get());
        simpleBlock(ModBlocks.DRIED_PEAT.get());
        simpleBlock(ModBlocks.BAUXITE.get());
        simpleBlock(ModBlocks.ALUMINIUM_BLOCK.get());
        simpleBlock(ModBlocks.STEAM_VENT.get());
        steamHood();
        simpleBlock(ModBlocks.DEEPSLATE_URANIUM_ORE.get());
        simpleBlock(ModBlocks.REACTOR_CASING.get());
        simpleBlock(ModBlocks.REINFORCED_STONE.get());
        factory();
        gauge();
        board(ModBlocks.DISPLAY_BOARD.get(), "display_board");
        board(ModBlocks.MAP_BOARD.get(), "map_board");
        board(ModBlocks.NOTICE_BOARD.get(), "notice_board", mcLoc("block/oak_planks"));
        chargingPad();
        alarm();
        speaker();
        simpleBlock(ModBlocks.MIRROR.get());
        ModelFile exchanger = models().cubeBottomTop("heat_exchanger", modLoc("block/heat_exchanger"), modLoc("block/bronze_casing"), modLoc("block/heat_exchanger_top"));
        horizontalBlock(ModBlocks.HEAT_EXCHANGER.get(), state -> exchanger);
        BlockModelBuilder wellPipe = part("well_pipe", "well_pipe");
        box(wellPipe, "#metal", 5, 0, 5, 11, 16, 11);
        box(wellPipe, "#metal", 4, 0, 4, 12, 3, 12);
        simpleBlock(ModBlocks.WELL_PIPE.get(), wellPipe);
        skySign();
        radio();
        hotAirBalloon();
        airship();
        balloon();
        kite();
        steamboat();
        stationClock();
        racePost();
        toyTrain();
        gallery();
        hotTub();
        keypad();
        doorBlockWithRenderType(ModBlocks.STEEL_DOOR.get(), modLoc("block/steel_door_bottom"), modLoc("block/steel_door_top"), "cutout");
        trapdoorBlockWithRenderType(ModBlocks.STEEL_TRAPDOOR.get(), modLoc("block/steel_trapdoor"), true, "cutout");
        logicPlate();
        zipPost();
        telegraph();
        cableCar();
        garlands();
        redstoneCables();
        neonTubes();
        simpleBlock(ModBlocks.BARBED_WIRE.get(), models().cross("barbed_wire", modLoc("block/barbed_wire")).renderType("cutout"));
        landMine();
        sentryGun();
        searchlight();
        heliostat();
        steamCannon();
        simpleBlock(ModBlocks.INDUSTRIAL_TNT.get(), models().cubeBottomTop("industrial_tnt", modLoc("block/industrial_tnt_side"), modLoc("block/industrial_tnt_bottom"), modLoc("block/industrial_tnt_top")));
        simpleBlock(ModBlocks.SEALED_CHARGE.get(), models().cubeBottomTop("sealed_charge", modLoc("block/sealed_charge_side"), modLoc("block/sealed_charge_bottom"), modLoc("block/sealed_charge_top")));
        simpleBlock(ModBlocks.THERMITE.get(), models().cubeBottomTop("thermite", modLoc("block/thermite_side"), modLoc("block/thermite_bottom"), modLoc("block/thermite_top")));
        simpleBlock(ModBlocks.NUKE.get(), models().cubeBottomTop("nuke", modLoc("block/nuke_side"), modLoc("block/machine_casing"), modLoc("block/nuke_top")));
        simpleBlock(ModBlocks.REINFORCED_GLASS.get(), models().cubeAll("reinforced_glass", modLoc("block/reinforced_glass")).renderType("cutout"));
        hardenedGlass();
        greenhouse();
        ModelFile anchor = models().cubeAll("world_anchor", modLoc("block/world_anchor")), holding = models().cubeAll("world_anchor_on", modLoc("block/world_anchor_on"));
        getVariantBuilder(ModBlocks.WORLD_ANCHOR.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(BlockStateProperties.LIT) ? holding : anchor).build());
        ResourceLocation wall = modLoc("block/reactor_casing");
        ModelFile reactor = models().orientable("nuclear_reactor", wall, modLoc("block/reactor_front"), wall), running = models().orientable("nuclear_reactor_on", wall, modLoc("block/reactor_front_on"), wall);
        horizontalBlock(ModBlocks.REACTOR.get(), state -> state.getValue(ReactorBlock.LIT) ? running : reactor);
        ModelFile turbine = electricMachine("steam_turbine", "steam_turbine_front");
        horizontalBlock(ModBlocks.STEAM_TURBINE.get(), state -> turbine);
        ModelFile waterTurbine = electricMachine("water_turbine", "water_turbine_front");
        horizontalBlock(ModBlocks.WATER_TURBINE.get(), state -> waterTurbine);
        ModelFile voidWheel = electricMachine("void_wheel", "void_wheel_front");
        horizontalBlock(ModBlocks.VOID_WHEEL.get(), state -> voidWheel);
        ModelFile lavaWheel = electricMachine("lava_wheel", "lava_wheel_front");
        horizontalBlock(ModBlocks.LAVA_WHEEL.get(), state -> lavaWheel);
        voidWheelParts();
        BlockModelBuilder crystal = part("crystal_vat_crystal", "crystal"); // eight sides and a point, in the colour of what grows
        for (int turn = 0; turn <= 45; turn += 45) {
            for (float[] box : new float[][] {{5, 0, 11}, {6, 12, 14}, {7, 14, 16}}) { // half of it, from, to
                float from = box[0] + turn / 450F;
                crystal.element().from(from, box[1], from).to(16 - from, box[1] == 0 ? 12 - turn / 450F : box[2] - turn / 450F, 16 - from).rotation().origin(8, 8, 8).axis(Direction.Axis.Y).angle(turn).end()
                        .allFaces((side, face) -> face.texture("#metal").tintindex(0)).end();
            }
        }
        ResourceLocation planks = modLoc("block/treated_planks");
        ModelFile dredge = models().orientable("dredge", planks, modLoc("block/dredge_front"), planks);
        horizontalBlock(ModBlocks.DREDGE.get(), state -> dredge);
        BlockModelBuilder ladder = part("dredge_ladder", "bronze_casing"), roller = part("dredge_roller", "steel_block"); // a ladder is drawn as long as it must be
        box(ladder, "#metal", 5, 0, 5, 11, 16, 6.5F);
        box(ladder, "#metal", 5, 0, 9.5F, 11, 16, 11);
        box(ladder, "#metal", 6, 7, 6.5F, 10, 9, 9.5F);
        box(roller, "#metal", 3, 3, 5.5F, 13, 13, 10.5F);
        box(roller, "#metal", 6.5F, 6.5F, 0, 9.5F, 9.5F, 16);
        models().withExistingParent("dredge_load", modLoc("block/void_wheel_load")).texture("stone", mcLoc("block/clay"));
        BlockModelBuilder bucket = part("water_turbine_bucket", "steel_block").texture("blade", mcLoc("block/iron_block")); // one of 16, with its piece of the wheel
        for (int z : new int[] {-14, 28}) {
            largeBox(bucket, "#metal", -3, -2, z, 19, 9, z + 2);
            largeBox(bucket, "#metal", -5.5F, 9, z, 21.5F, 21, z + 2);
        }
        largeBox(bucket, "#metal", -1.5F, -2, -12, 17.5F, 0, 28);
        largeBox(bucket, "#blade", 7, 0, -12, 9, 20, 28);
        largeBox(bucket, "#blade", 9, 18, -12, 14, 20, 28);
        BlockModelBuilder spokes = part("water_turbine_spokes", "steel_block"); // on both sides
        largeBox(spokes, "#metal", 5, -14, -13, 11, 28, -10);
        largeBox(spokes, "#metal", 5, -14, 26, 11, 28, 29);
        largeBox(part("water_turbine_axle", "steel_block"), "#metal", 2, 2, -16, 14, 14, 32);
        windTurbine();
        for (String part : new String[] {"reactor_fuel_rod", "reactor_channel", "reactor_reflector"}) {
            box(part(part, part), "#metal", 5, 0, 5, 11, 16, 11);
        }
        for (String metal : new String[] {"bronze", "steel", "titanium"}) {
            BlockModelBuilder blades = part(metal + "_turbine_blades", metal.equals("bronze") ? "bronze_casing" : metal + "_block").texture("hub", mcLoc("block/iron_block"));
            box(blades, "#hub", 6, 6, 4, 10, 10, 12);
            box(blades, "#metal", 0.5F, 6.5F, 7, 15.5F, 9.5F, 9);
            box(blades, "#metal", 6.5F, 0.5F, 7.1F, 9.5F, 15.5F, 8.9F);
        }
        ModelFile alternator = electricMachine("alternator", "alternator_front");
        horizontalBlock(ModBlocks.ALTERNATOR.get(), state -> alternator);
        ModelFile[] transformer = Stream.of("transformer", "transformer_up").map(name -> models().cube(name, modLoc("block/" + name), modLoc("block/" + name), modLoc("block/transformer_front"),
                modLoc("block/machine_casing"), modLoc("block/" + name), modLoc("block/" + name)).texture("particle", modLoc("block/machine_casing"))).toArray(ModelFile[]::new);
        directional(ModBlocks.TRANSFORMER.get(), state -> transformer[state.getValue(TransformerBlock.POWERED) ? 1 : 0]);
        ModelFile meter = electricMachine("electricity_meter", "electricity_meter_front");
        horizontalBlock(ModBlocks.ELECTRICITY_METER.get(), state -> meter);
        ModelFile[] lineTransformer = Stream.of("line_transformer", "line_transformer_up").map(name -> models().cubeBottomTop(name, modLoc("block/" + name), modLoc("block/machine_casing"),
                modLoc("block/line_transformer_top"))).toArray(ModelFile[]::new);
        horizontalBlock(ModBlocks.LINE_TRANSFORMER.get(), state -> lineTransformer[state.getValue(TransformerBlock.POWERED) ? 1 : 0]);
        simpleBlock(ModBlocks.MACHINE_CASING.get());
        for (DeferredBlock<ElectricMachineBlock> machine : List.of(ModBlocks.MACERATOR, ModBlocks.ELECTRIC_FURNACE, ModBlocks.PLATE_PRESS, ModBlocks.ELECTROLYZER, ModBlocks.RECYCLER)) {
            String name = machine.getId().getPath();
            ModelFile off = electricMachine(name, name + "_front"), on = electricMachine(name + "_on", name + "_front_on");
            horizontalBlock(machine.get(), state -> state.getValue(ElectricMachineBlock.LIT) ? on : off);
        }
        ModelFile[] charges = IntStream.rangeClosed(0, AccumulatorBlock.FULL).mapToObj(i -> electricMachine(i == 0 ? "accumulator" : "accumulator_" + i, "accumulator_front_" + i))
                .toArray(ModelFile[]::new);
        horizontalBlock(ModBlocks.ACCUMULATOR.get(), state -> charges[state.getValue(AccumulatorBlock.CHARGE)]);
        for (DeferredBlock<DynamoBlock> dynamo : List.of(ModBlocks.DYNAMO, ModBlocks.COBALT_DYNAMO, ModBlocks.NEODYMIUM_DYNAMO)) {
            String name = dynamo.getId().getPath();
            ResourceLocation side = modLoc("block/" + name + "_side"), front = modLoc("block/" + name + "_front");
            horizontalBlock(dynamo.get(), models().cube(name, side, side, front, front, side, side).texture("particle", modLoc("block/machine_casing")));
        }
        ModelFile dark = models().cubeAll("electric_lamp", modLoc("block/electric_lamp")), light = models().cubeAll("electric_lamp_on", modLoc("block/electric_lamp_on"));
        getVariantBuilder(ModBlocks.LAMP.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(LampBlock.LIT) ? light : dark).build());
        pipe(ModBlocks.FLUID_PIPE.get(), "fluid_pipe");
        pipe(ModBlocks.FLUID_EXTRACTOR_PIPE.get(), "wooden_fluid_pipe");
        simpleBlock(ModBlocks.PUMP.get(), models().cubeBottomTop("pump", modLoc("block/pump_side"), modLoc("block/boiler_top"), modLoc("block/boiler_top")));
        drill();
    }

    /** Which of the textures each age shows. */
    private void crop(Block block, String name, IntegerProperty age, int... stages) {
        getVariantBuilder(block).forAllStates(state -> {
            String stage = name + "_stage" + stages[state.getValue(age)];
            return ConfiguredModel.builder().modelFile(models().crop(stage, modLoc("block/" + stage)).renderType("cutout")).build();
        });
    }

    private BlockModelBuilder hearth(String name, String front, String walls) {
        return models().orientable(name, modLoc("block/" + walls), modLoc("block/" + front), modLoc("block/" + walls));
    }

    private void cokeOven() {
        ModelFile off = hearth("coke_oven", "coke_oven_front", "kiln_bricks"), on = hearth("coke_oven_on", "coke_oven_front_on", "kiln_bricks");
        horizontalBlock(ModBlocks.COKE_OVEN.get(), state -> state.getValue(FireboxBlock.LIT) ? on : off);
    }

    private void bloomery(Block block, String name, String walls) {
        ModelFile off = hearth(name, name + "_front", walls), on = hearth(name + "_on", name + "_front_on", walls);
        horizontalBlock(block, state -> state.getValue(HearthBlock.LIT) ? on : off);
    }

    /** While hot, the controller's model also has the molten metal in the lining, one block behind and above it. */
    private void crucible(Block block, String name, String walls) {
        ModelFile off = hearth(name, name + "_front", walls), on = hearth(name + "_on", name + "_front_on", walls);
        BlockModelBuilder hot = models().withExistingParent(name + "_hot", mcLoc("block/block"))
                .texture("walls", modLoc("block/" + walls)).texture("particle", "#walls").texture("front", modLoc("block/" + name + "_front_on"))
                .texture("metal", mcLoc("block/lava_still"));
        hot.element().from(0, 0, 0).to(16, 16, 16).allFaces((face, builder) ->
                builder.texture(face == Direction.NORTH ? "#front" : "#walls").cullface(face)).end();
        hot.element().from(2, 28, 18).to(14, 28, 30).shade(false).face(Direction.UP).uvs(2, 2, 14, 14).texture("#metal").emissivity(15, 15).end().end();
        horizontalBlock(block, state -> !state.getValue(HearthBlock.LIT) ? off : state.getValue(CrucibleBlock.HOT) ? hot : on);
    }

    private void crucibleLining() {
        BlockModelBuilder lining = models().withExistingParent("crucible_lining", mcLoc("block/block")).texture("iron", modLoc("block/crucible_lining"))
                .texture("particle", "#iron");
        int[][] boxes = {{0, 0, 0, 16, 2, 16}, {0, 2, 0, 16, 16, 2}, {0, 2, 14, 16, 16, 16}, {0, 2, 2, 2, 16, 14}, {14, 2, 2, 16, 16, 14}};
        for (int[] b : boxes) {
            lining.element().from(b[0], b[1], b[2]).to(b[3], b[4], b[5]).textureAll("#iron").end();
        }
        simpleBlock(ModBlocks.CRUCIBLE_LINING.get(), lining);
    }

    private void shaft(KineticMaterial material) {
        String name = material.prefix + "_shaft";
        ModelFile still = shaftModel(name, name, name + "_end"), turning = shaftModel(name + "_turning", name + "_turning", name + "_end");
        getVariantBuilder(ModBlocks.SHAFTS.get(material).get()).forAllStatesExcept(state ->
                along(state.getValue(BlockStateProperties.AXIS), state.getValue(KineticPart.TURNING) ? turning : still), BlockStateProperties.WATERLOGGED);
    }

    private BlockModelBuilder shaftModel(String name, String side, String end) {
        return shaftElement(models().withExistingParent(name, mcLoc("block/block")).texture("particle", modLoc("block/" + side)), side, end);
    }

    /** An upright shaft; the texture runs the same way around on all four sides. */
    private BlockModelBuilder shaftElement(BlockModelBuilder model, String side, String end) {
        return model.texture("shaft", modLoc("block/" + side)).texture("shaft_end", modLoc("block/" + end))
                .element().from(5, 0, 5).to(11, 16, 11).allFaces((face, builder) -> {
                    if (face.getAxis() == Direction.Axis.Y) {
                        builder.uvs(5, 5, 11, 11).texture("#shaft_end").cullface(face);
                    } else {
                        builder.uvs(5, 0, 11, 16).texture("#shaft");
                    }
                }).end();
    }

    /** Turns an upright model along the axis. */
    private static ConfiguredModel[] along(Direction.Axis axis, ModelFile model) {
        return ConfiguredModel.builder().modelFile(model).rotationX(axis == Direction.Axis.Y ? 0 : 90).rotationY(axis == Direction.Axis.X ? 90 : 0).build();
    }

    private void gearbox(KineticMaterial material) {
        String name = material.prefix + "_gearbox";
        ModelFile still = models().cubeAll(name, modLoc("block/" + name)), turning = models().cubeAll(name + "_turning", modLoc("block/" + name + "_turning"));
        getVariantBuilder(ModBlocks.GEARBOXES.get(material).get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(state.getValue(KineticPart.TURNING) ? turning : still).build());
    }

    /** Two plates on a shaft: together when engaged, apart when not. */
    private void clutch(KineticMaterial material) {
        String name = material.prefix + "_clutch", shaft = material.prefix + "_shaft";
        ModelFile engaged = clutchModel(name, shaft, shaft + "_end", name, 4, 8, 8, 12);
        ModelFile turning = clutchModel(name + "_turning", shaft + "_turning", shaft + "_end", name, 4, 8, 8, 12);
        ModelFile apart = clutchModel(name + "_apart", shaft, shaft + "_end", name, 1, 5, 11, 15);
        getVariantBuilder(ModBlocks.CLUTCHES.get(material).get()).forAllStates(state -> along(state.getValue(BlockStateProperties.AXIS),
                !state.getValue(ClutchBlock.ENGAGED) ? apart : state.getValue(KineticPart.TURNING) ? turning : engaged));
    }

    private ModelFile clutchModel(String name, String shaft, String end, String plate, int from1, int to1, int from2, int to2) {
        BlockModelBuilder model = shaftModel(name, shaft, end).texture("plate", modLoc("block/" + plate));
        plate(model, from1, to1);
        plate(model, from2, to2);
        return model;
    }

    private static void plate(BlockModelBuilder model, int from, int to) {
        model.element().from(2, from, 2).to(14, to, 14).allFaces((face, builder) -> {
            if (face.getAxis() == Direction.Axis.Y) {
                builder.uvs(2, 2, 14, 14).texture("#plate");
            } else {
                builder.uvs(2, 16 - to, 14, 16 - from).texture("#plate");
            }
        }).end();
    }

    private void horseMill() {
        BlockModelBuilder post = horseMillPost("horse_mill"), item = horseMillPost("horse_mill_item");
        simpleBlock(ModBlocks.HORSE_MILL.get(), post);
        beam(item, -4, 12);
        beam(item, 12, 20);
        // drawn half a block out, so that it ends where the animal's side is
        BlockModelBuilder beam = models().withExistingParent("horse_mill_beam", mcLoc("block/block")).texture("particle", mcLoc("block/spruce_planks")).texture("beam", mcLoc("block/spruce_planks"));
        beam(beam, -10, 6);
        beam(beam, 6, 22);
        beam(beam, 22, 32);
        beam.element().from(29, 9.5F, 2).to(32, 13.5F, 14).allFaces((side, face) -> face.texture("#beam").uvs(0, 0, side.getAxis() == Direction.Axis.X ? 12 : 3, side.getAxis() == Direction.Axis.Y ? 12 : 4)).end();
    }

    /** A piece of the beam, up to 16 long. Outside the block a face has to be told which part of the texture it shows. */
    private static void beam(BlockModelBuilder model, float from, float to) {
        model.element().from(from, 10, 6.5F).to(to, 13, 9.5F).allFaces((side, face) -> face.texture("#beam").uvs(0, 5, side.getAxis() == Direction.Axis.X ? 3 : to - from, 8)).end();
    }

    private BlockModelBuilder horseMillPost(String name) {
        BlockModelBuilder post = models().withExistingParent(name, mcLoc("block/block")).texture("particle", mcLoc("block/oak_planks")).texture("wood", mcLoc("block/oak_planks"))
                .texture("post", mcLoc("block/oak_log")).texture("iron", mcLoc("block/iron_block")).texture("beam", mcLoc("block/spruce_planks"));
        box(post, "#wood", 2, 0, 2, 14, 2, 14);
        box(post, "#post", 5, 2, 5, 11, 16, 11);
        box(post, "#iron", 4.5F, 13, 4.5F, 11.5F, 14, 11.5F);
        box(post, "#iron", 4.5F, 9, 4.5F, 11.5F, 10, 11.5F);
        return post;
    }

    private void waterWheel() {
        rotorAxle(ModBlocks.WATER_WHEEL.get());

        // around the X axis, middle at 8 8 8, radius 23 of the 24 pixels that 3x3 blocks give
        BlockModelBuilder rotor = models().withExistingParent("water_wheel_rotor", mcLoc("block/block")).renderType("cutout")
                .texture("particle", mcLoc("block/oak_planks")).texture("frame", mcLoc("block/oak_planks")).texture("paddle", mcLoc("block/spruce_planks"));
        box(rotor, 0, "#frame", 3, 4, 4, 13, 12, 12);
        for (int angle : new int[] {0, 45}) {
            for (int side = 0; side < 4; side++) {
                spin(rotor, angle, side, "#frame", 6, 12, 7, 10, 24, 9); // spoke
                spin(rotor, angle, side, "#paddle", 1, 21, 7.5F, 15, 31, 8.5F);
                spin(rotor, angle, side, "#frame", 2.5F, 23, 1, 4.5F, 25, 15); // rim, on both sides
                spin(rotor, angle, side, "#frame", 11.5F, 23, 1, 13.5F, 25, 15);
            }
        }
        rotorItem(rotor);
    }

    /** A drum of 16 boards between two rims, open at the sides. As big as a model may be; the renderer makes it larger. */
    private void treadwheel() {
        rotorAxle(ModBlocks.TREADWHEEL.get());
        BlockModelBuilder rotor = models().withExistingParent("treadwheel_rotor", mcLoc("block/block")).renderType("cutout")
                .texture("particle", mcLoc("block/oak_planks")).texture("frame", mcLoc("block/oak_planks")).texture("board", mcLoc("block/spruce_planks"));
        box(rotor, 0, "#frame", 1.5F, 6, 6, 14.5F, 10, 10);
        for (int side = 0; side < 4; side++) {
            for (float angle : new float[] {-22.5F, 0, 22.5F, 45}) {
                spin(rotor, angle, side, "#board", 1, 29.5F, 3.8F, 15, 30.5F, 12.2F);
                spin(rotor, angle, side, "#frame", 0, 28.5F, 3.6F, 1, 31.5F, 12.4F);
                spin(rotor, angle, side, "#frame", 15, 28.5F, 3.6F, 16, 31.5F, 12.4F);
            }
            for (int x : new int[] {0, 15}) {
                for (int y : new int[] {8, 18}) { // in two pieces: no box may be longer than its texture
                    spin(rotor, 0, side, "#frame", x + 0.1F, y, 7.4F, x + 0.9F, y + 10.5F, 8.6F);
                }
            }
        }
        rotorItem(rotor);
    }

    /** Three models: the arms near the hub, one sail (the renderer draws it four times, 3 blocks further out), and all of it smaller as an item. */
    private void windmill() {
        rotorAxle(ModBlocks.WINDMILL.get());
        BlockModelBuilder hub = windmillModel("windmill_hub"), sail = windmillModel("windmill_sail"), item = windmillModel("windmill_item");
        for (BlockModelBuilder arms : new BlockModelBuilder[] {hub, item}) {
            box(arms, 0, "#frame", 3, 4, 4, 13, 12, 12);
            for (int side = 0; side < 4; side++) {
                spin(arms, 0, side, "#frame", 7, 12, 7, 9, 24, 9);
                spin(arms, 0, side, "#frame", 7, 24, 7, 9, 32, 9);
            }
        }
        for (int side = 0; side < 4; side++) {
            spin(item, 0, side, "#sail", 7.5F, 14, 9, 8.5F, 30, 16);
        }
        for (int y = -16; y < 32; y += 16) {
            box(sail, 0, "#frame", 7, y, 7, 9, y + 16, 9);
        }
        for (int y : new int[] {-14, 0, 14}) {
            box(sail, 0, "#sail", 7.5F, y, 9, 8.5F, y + 13, 22);
        }
        for (int y : new int[] {-15, -1, 13, 26}) { // laths between the pieces of cloth
            box(sail, 0, "#frame", 7, y, 9, 9, y + 1, 22);
        }
        rotorItem(item);
    }

    /** The hub, and one blade in three pieces, which the renderer draws one above the other. */
    private void windTurbine() {
        ModelFile foot = electricMachine("wind_turbine", "wind_turbine_front");
        horizontalBlock(ModBlocks.WIND_TURBINE.get(), state -> foot);
        BlockModelBuilder hub = blade("wind_turbine_hub");
        box(hub, "#blade", 4, 4, 5, 12, 12, 16);
        box(hub, "#blade", 5, 5, 3, 11, 11, 5);
        BlockModelBuilder root = blade("wind_turbine_root"), middle = blade("wind_turbine_middle"), tip = blade("wind_turbine_tip");
        largeBox(root, "#blade", 6.5F, -8, 8, 9.5F, 2, 11);
        largeBox(root, "#blade", 4, 2, 9, 12, 24, 10);
        largeBox(middle, "#blade", 5, -8, 9, 12, 24, 10);
        largeBox(tip, "#blade", 6, -8, 9, 11, 14, 10);
        box(tip, "#end", 6, 14, 9, 11, 22, 10);
        box(tip, "#blade", 7, 22, 9, 10, 24, 10);
    }

    private BlockModelBuilder blade(String name) {
        return models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#blade").texture("blade", mcLoc("block/white_concrete")).texture("end", mcLoc("block/red_concrete"));
    }

    private BlockModelBuilder windmillModel(String name) {
        return models().withExistingParent(name, mcLoc("block/block")).renderType("cutout").texture("particle", mcLoc("block/oak_planks"))
                .texture("frame", mcLoc("block/oak_planks")).texture("sail", modLoc("block/windmill_sail"));
    }

    private void rotorAxle(Block block) {
        ModelFile still = models().getExistingFile(modLoc("block/wooden_shaft")), turning = models().getExistingFile(modLoc("block/wooden_shaft_turning"));
        getVariantBuilder(block).forAllStatesExcept(state ->
                along(state.getValue(RotorBlock.AXIS), state.getValue(KineticPart.TURNING) ? turning : still), KineticPart.REVERSED);
    }

    /** Three blocks big, in the hand and in the inventory. */
    private static void rotorItem(BlockModelBuilder rotor) {
        rotor.transforms()
                .transform(ItemDisplayContext.GUI).rotation(20, 65, 0).scale(0.32F).end()
                .transform(ItemDisplayContext.GROUND).translation(0, 3, 0).scale(0.2F).end()
                .transform(ItemDisplayContext.FIXED).rotation(0, 90, 0).scale(0.33F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.2F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 45, 0).scale(0.25F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0, 225, 0).scale(0.25F).end();
    }

    /** A box above the axle, turned around it by side * 90 + angle degrees. Models only allow 45 themselves. */
    private static void spin(BlockModelBuilder model, float angle, int side, String texture, float x1, float y1, float z1, float x2, float y2, float z2) {
        switch (side) {
            case 0 -> box(model, angle, texture, x1, y1, z1, x2, y2, z2);
            case 1 -> box(model, angle, texture, x1, 16 - z2, y1, x2, 16 - z1, y2);
            case 2 -> box(model, angle, texture, x1, 16 - y2, 16 - z2, x2, 16 - y1, 16 - z1);
            default -> box(model, angle, texture, x1, z1, 16 - y2, x2, z2, 16 - y1);
        }
    }

    private static void box(BlockModelBuilder model, float angle, String texture, float x1, float y1, float z1, float x2, float y2, float z2) {
        var element = model.element().from(x1, y1, z1).to(x2, y2, z2);
        if (angle != 0) {
            element.rotation().origin(8, 8, 8).axis(Direction.Axis.X).angle(angle).end();
        }
        float x = x2 - x1, y = y2 - y1, z = z2 - z1;
        element.allFaces((face, builder) -> { // one pixel of texture to a pixel of the model
            float u = face.getAxis() == Direction.Axis.X ? z : x, v = face.getAxis() == Direction.Axis.Y ? z : y;
            builder.uvs(0, 0, u, v).texture(texture);
        }).end();
    }

    private void saw() {
        ModelFile still = sawModel("saw", ""), turning = sawModel("saw_turning", "_turning");
        horizontalBlock(ModBlocks.SAW.get(), state -> state.getValue(KineticPart.TURNING) ? turning : still);
    }

    private ModelFile sawModel(String name, String suffix) {
        return models().withExistingParent(name, mcLoc("block/block")).renderType("cutout")
                .texture("particle", mcLoc("block/oak_planks")).texture("side", modLoc("block/saw_side" + suffix))
                .texture("front", modLoc("block/saw_front")).texture("top", modLoc("block/saw_top")).texture("blade", modLoc("block/saw_blade" + suffix))
                .element().from(0, 0, 0).to(16, 16, 16).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).cullface(face)
                        .texture(face == Direction.NORTH ? "#front" : face == Direction.UP ? "#top" : "#side")).end()
                .element().from(8, 8, 0).to(8, 24, 16).face(Direction.EAST).uvs(0, 0, 16, 16).texture("#blade").end()
                .face(Direction.WEST).uvs(16, 0, 0, 16).texture("#blade").end().end();
    }

    private void millstone() {
        ModelFile still = millstoneModel("millstone", ""), turning = millstoneModel("millstone_turning", "_turning");
        horizontalBlock(ModBlocks.MILLSTONE.get(), state -> state.getValue(KineticPart.TURNING) ? turning : still);
    }

    private ModelFile millstoneModel(String name, String suffix) {
        ResourceLocation side = modLoc("block/millstone_side" + suffix);
        return models().cube(name, side, modLoc("block/millstone_top" + suffix), modLoc("block/millstone_front"), side, side, side)
                .texture("particle", mcLoc("block/stone"));
    }

    private void boiler(Block block, String name, String side, String top) {
        ResourceLocation casing = modLoc("block/" + side), above = modLoc("block/" + top);
        ModelFile off = models().orientable(name, casing, modLoc("block/" + name + "_front"), above),
                on = models().orientable(name + "_on", casing, modLoc("block/" + name + "_front_on"), above);
        horizontalBlock(block, state -> state.getValue(BoilerBlock.LIT) ? on : off);
    }

    /** The shaft comes out at the north. The renderer draws the flywheel. */
    private void steamEngine() {
        ModelFile still = steamEngine("steam_engine", "bronze_shaft"), turning = steamEngine("steam_engine_turning", "bronze_shaft_turning");
        horizontalBlock(ModBlocks.STEAM_ENGINE.get(), state -> state.getValue(KineticPart.TURNING) ? turning : still);
        flywheel(models().withExistingParent("steam_engine_flywheel", mcLoc("block/block")).texture("particle", modLoc("block/flywheel")));
        flywheel(steamEngine("steam_engine_item", "bronze_shaft"));
    }

    private BlockModelBuilder steamEngine(String name, String shaft) {
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#casing").texture("casing", modLoc("block/bronze_casing"))
                .texture("shaft", modLoc("block/" + shaft)).texture("shaft_end", modLoc("block/bronze_shaft_end"));
        box(model, "#casing", 2, 0, 1, 14, 2, 16);
        box(model, "#casing", 3, 3, 7, 13, 13, 16);
        box(model, "#casing", 4, 2, 8, 12, 3, 15);
        return model.element().from(5, 5, 0).to(11, 11, 7).allFaces((face, builder) -> {
            switch (face.getAxis()) {
                case Z -> builder.uvs(5, 5, 11, 11).texture("#shaft_end");
                case Y -> builder.uvs(5, 0, 11, 7).texture("#shaft");
                case X -> builder.uvs(5, 0, 11, 7).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).texture("#shaft");
            }
        }).end();
    }

    /** A solid rim with eight sides, four spokes and a hub. Every second side is a bit thinner, so that no two faces lie in each other. */
    private static void flywheel(BlockModelBuilder model) {
        model.texture("wheel", RTTC.id("block/flywheel"));
        for (int turned = 0; turned < 2; turned++) {
            float z1 = 2.5F + 0.05F * turned, z2 = 5.5F - 0.05F * turned, angle = 45 * turned;
            turnedBox(model, angle, "#wheel", 5, 13, z1, 11, 15, z2);
            turnedBox(model, angle, "#wheel", 5, 1, z1, 11, 3, z2);
            turnedBox(model, angle, "#wheel", 13, 5, z1, 15, 11, z2);
            turnedBox(model, angle, "#wheel", 1, 5, z1, 3, 11, z2);
        }
        turnedBox(model, 0, "#wheel", 7, 2, 3.5F, 9, 14, 4.5F);
        turnedBox(model, 0, "#wheel", 2, 7, 3.55F, 14, 9, 4.45F);
        turnedBox(model, 0, "#wheel", 6, 6, 2.7F, 10, 10, 5.3F);
    }

    /** Turned around the block's middle, for things that are nearly round. */
    private static void turnedBox(BlockModelBuilder model, float angle, String texture, float x1, float y1, float z1, float x2, float y2, float z2) {
        var element = model.element().from(x1, y1, z1).to(x2, y2, z2);
        if (angle != 0) {
            element.rotation().origin(8, 8, 8).axis(Direction.Axis.Z).angle(angle).end();
        }
        float dx = Math.min(16, x2 - x1), dy = Math.min(16, y2 - y1), dz = Math.min(16, z2 - z1);
        element.allFaces((face, builder) -> builder.uvs(0, 0, face.getAxis() == Direction.Axis.X ? dz : dx, face.getAxis() == Direction.Axis.Y ? dz : dy).texture(texture)).end();
    }

    /** Facing north. The faster ones only have a faster texture. */
    private void conveyorBelt() {
        ModelFile still = conveyorBelt("conveyor_belt", "conveyor_belt_top");
        ModelFile slow = conveyorBelt("conveyor_belt_slow", "conveyor_belt_top_slow"), medium = conveyorBelt("conveyor_belt_medium", "conveyor_belt_top_medium"),
                fast = conveyorBelt("conveyor_belt_fast", "conveyor_belt_top_fast");
        horizontalBlock(ModBlocks.CONVEYOR_BELT.get(), state -> !state.getValue(KineticPart.TURNING) ? still : switch (state.getValue(KineticPart.SPEED)) {
            case 1 -> slow;
            case 2 -> medium;
            default -> fast;
        });
    }

    private void inclinedBelt() {
        String[] speeds = {"", "_slow", "_medium", "_fast"};
        horizontalBlock(ModBlocks.INCLINED_BELT.get(), state -> {
            String speed = state.getValue(KineticPart.TURNING) ? speeds[Math.min(3, state.getValue(KineticPart.SPEED))] : "";
            return inclinedBelt("inclined_belt" + speed, "conveyor_belt_top" + speed, state.getValue(InclinedBeltBlock.DOWN));
        });
    }

    /** One plank of belt at 45 degrees, a bit longer than the block, as {@code rescale} makes it. */
    private ModelFile inclinedBelt(String name, String top, boolean down) {
        return models().withExistingParent(down ? name + "_down" : name, mcLoc("block/block"))
                .texture("particle", modLoc("block/treated_planks")).texture("top", modLoc("block/" + top)).texture("side", modLoc("block/conveyor_belt_side"))
                .texture("end", modLoc("block/conveyor_belt_end"))
                .element().from(0, 5, 0).to(16, 8.7F, 16).rotation().origin(8, 8, 8).axis(Direction.Axis.X).angle(45).rescale(true).end().allFaces((face, builder) -> {
                    switch (face.getAxis()) {
                        case Y -> builder.texture("#top").uvs(0, 0, 16, 16).rotation(down ? ModelBuilder.FaceRotation.UPSIDE_DOWN : ModelBuilder.FaceRotation.ZERO);
                        case X -> builder.texture("#side").uvs(0, 8, 16, 12);
                        case Z -> builder.texture("#end").uvs(0, 8, 16, 12);
                    }
                }).end()
                .transforms().transform(ItemDisplayContext.GUI).rotation(30, 135, 0).scale(0.55F).end().end();
    }

    private ModelFile conveyorBelt(String name, String top) {
        return models().withExistingParent(name, mcLoc("block/block"))
                .texture("particle", modLoc("block/treated_planks")).texture("top", modLoc("block/" + top)).texture("side", modLoc("block/conveyor_belt_side"))
                .texture("end", modLoc("block/conveyor_belt_end"))
                .element().from(0, 0, 0).to(16, 8, 16).allFaces((face, builder) -> {
                    switch (face.getAxis()) {
                        case Y -> builder.texture("#top").uvs(0, 0, 16, 16);
                        case X -> builder.texture("#side").uvs(0, 8, 16, 16).cullface(face);
                        case Z -> builder.texture("#end").uvs(0, 8, 16, 16).cullface(face);
                    }
                }).end();
    }

    /** The renderer draws everything that moves. Their middle is where they turn, so they reach far out of the block. */
    private void beamEngine() {
        ModelFile still = beamEngine("beam_engine", "steel_gearbox"), turning = beamEngine("beam_engine_turning", "steel_gearbox_turning");
        horizontalBlock(ModBlocks.BEAM_ENGINE.get(), state -> state.getValue(KineticPart.TURNING) ? turning : still);
        BlockModelBuilder beam = part("beam_engine_beam", "steel_block").texture("iron", mcLoc("block/iron_block"));
        largeBox(beam, "#metal", 5, 6, -11, 11, 10, 27);
        largeBox(beam, "#metal", 5, 4, -5, 11, 12, 21);
        box(beam, "#metal", 4, 3, 2, 12, 13, 14);
        largeBox(beam, "#iron", 4, 5, -11, 12, 11, -6); // where the rods hang
        largeBox(beam, "#iron", 4, 5, 22, 12, 11, 27);
        box(beam, "#iron", 0, 6, 6, 16, 10, 10); // what it turns on
        box(part("beam_engine_rod", "steel_block").texture("metal", mcLoc("block/iron_block")), "#metal", 6, 0, 6, 10, 16, 10);
        BlockModelBuilder crank = part("beam_engine_crank", "steel_block").texture("iron", mcLoc("block/iron_block"));
        largeBox(crank, "#iron", -14, 6, 6, 4, 10, 10); // the axle of the flywheel
        largeBox(crank, "#iron", 12, 6, 6, 21, 10, 10);
        for (int x : new int[] {2, 11}) {
            box(crank, "#metal", x, 4, 5, x + 3, 16, 11);
        }
        box(crank, "#iron", 5, 11.6F, 6, 11, 15.6F, 10);
        BlockModelBuilder bearing = part("beam_engine_bearing", "bronze_casing");
        largeBox(bearing, "#metal", 6, 0, 1, 10, 6, 15);
        largeBox(bearing, "#metal", 6, 6, 3, 10, 14, 13);
        largeBox(bearing, "#metal", 6, 14, 5, 10, 20, 11);
        BlockModelBuilder pivot = part("beam_engine_pivot", "steel_block");
        for (int x : new int[] {0, 13}) {
            box(pivot, "#metal", x, 0, 2, x + 3, 5, 14);
            box(pivot, "#metal", x, 5, 5, x + 3, 13, 11);
        }
    }

    private ModelFile beamEngine(String name, String front) {
        return models().orientable(name, modLoc("block/bronze_casing"), modLoc("block/" + front), modLoc("block/bronze_casing"));
    }

    private BlockModelBuilder part(String name, String texture) {
        return models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#metal").texture("metal", modLoc("block/" + texture));
    }

    /** The renderer draws the head, which hits the anvil. */
    private void tripHammer() {
        BlockModelBuilder frame = hammerFrame("trip_hammer");
        horizontalBlock(ModBlocks.TRIP_HAMMER.get(), state -> frame);
        BlockModelBuilder head = models().withExistingParent("trip_hammer_head", mcLoc("block/block")).texture("particle", "#iron").texture("iron", mcLoc("block/iron_block"));
        largeBox(head, "#iron", 2, 12, 2, 14, 22, 14);
        largeBox(head, "#iron", 6, 22, 6, 10, 32, 10);
        BlockModelBuilder item = hammerFrame("trip_hammer_item").texture("iron", mcLoc("block/iron_block"));
        box(item, "#iron", 4, 13, 4, 12, 18, 12);
    }

    /** The box the stamps fall into, with a chute at its front. */
    private void stampMill() {
        BlockModelBuilder box = models().withExistingParent("stamp_mill", mcLoc("block/block")).texture("particle", "#wood").texture("wood", modLoc("block/treated_planks"))
                .texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"));
        box(box, "#wood", 0, 0, 0, 16, 5, 16);
        box(box, "#iron", 0, 5, 3, 16, 16, 16);
        box(box, "#iron", 3, 5, 0, 13, 7, 3);
        box(box, "#iron", 3, 7, 0, 5, 11, 3);
        box(box, "#iron", 11, 7, 0, 13, 11, 3);
        box(box, "#dark", 5, 7, 2, 11, 12, 3);
        horizontalBlock(ModBlocks.STAMP_MILL.get(), state -> box);
        BlockModelBuilder stamp = part("stamp_mill_stamp", "treated_planks").texture("iron", mcLoc("block/iron_block"));
        box(stamp, "#iron", 2, 0, 2, 14, 8, 14);
        largeBox(stamp, "#metal", 5, 8, 5, 11, 32, 11); // up to the beam on top
        box(stamp, "#iron", 6, 13, 11, 10, 16, 15); // the cam lifts it here
        BlockModelBuilder cam = part("stamp_mill_cam", "treated_planks").texture("iron", mcLoc("block/iron_block"));
        box(cam, "#metal", 0, 5, 5, 16, 11, 11);
        box(cam, "#iron", 5, 4, 4, 11, 12, 12);
        box(cam, "#iron", 6, 12, 5, 10, 16, 11);
        BlockModelBuilder guide = part("stamp_mill_guide", "treated_planks");
        box(guide, "#metal", 0, 0, 2, 16, 4, 6);
        box(guide, "#metal", 0, 0, 10, 16, 4, 14);
    }

    /** The anvil on its base. */
    private BlockModelBuilder hammerFrame(String name) {
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#casing").texture("casing", modLoc("block/bronze_casing"))
                .texture("anvil", mcLoc("block/anvil"));
        box(model, "#casing", 0, 0, 0, 16, 5, 16);
        box(model, "#anvil", 4, 5, 4, 12, 8, 12);
        box(model, "#anvil", 2, 8, 2, 14, 12, 14);
        return model;
    }

    private void pipe(Block block, String name) {
        ResourceLocation texture = modLoc("block/" + name);
        BlockModelBuilder end = pipeModel(name + "_end", texture), item = pipeModel(name + "_item", texture);
        pane(end, Direction.Axis.Z, 4, 4, 4, 12, 12, 4);
        pipeSides(item, 0, 16);
        MultiPartBlockStateBuilder pipe = getMultipartBuilder(block);
        for (Direction side : Direction.values()) {
            int x = side == Direction.UP ? 270 : side == Direction.DOWN ? 90 : 0, y = side.getAxis().isVertical() ? 0 : ((int) side.toYRot() + 180) % 360;
            BooleanProperty connected = PipeBlock.PROPERTY_BY_DIRECTION.get(side);
            pipe.part().modelFile(end).rotationX(x).rotationY(y).addModel().condition(connected, false).end();
            if (block instanceof OneWayPipeBlock) {
                Direction[] others = Arrays.stream(Direction.values()).filter(d -> d != side).toArray(Direction[]::new);
                pipe.part().modelFile(itemPipeArm(name)).rotationX(x).rotationY(y).addModel().condition(connected, true).condition(OneWayPipeBlock.OUT, others).end()
                        .part().modelFile(itemPipeArm(name + "_out")).rotationX(x).rotationY(y).addModel().condition(connected, true).condition(OneWayPipeBlock.OUT, side).end();
            } else {
                String arm = block instanceof SortingPipeBlock ? name + "_" + side.getSerializedName() : name;
                pipe.part().modelFile(block instanceof ItemPipeBlock ? itemPipeArm(arm) : pipeArm(arm)).rotationX(x).rotationY(y).addModel().condition(connected, true).end();
            }
        }
    }

    /** A pipe or cable of ours in a block of greenhouse glass. */
    private void inGlass(Block block, ModelFile glass, String pipe, BlockModelBuilder item) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        boolean cable = block instanceof CableBlock;
        MultiPartBlockStateBuilder parts = getMultipartBuilder(block).part().modelFile(glass).addModel().end();
        ModelFile arm = new ModelFile.UncheckedModelFile(modLoc("block/" + pipe + "_arm"));
        if (cable) {
            arms(parts.part().modelFile(new ModelFile.UncheckedModelFile(modLoc("block/" + pipe))).addModel().end(), arm);
        } else {
            for (Direction side : Direction.values()) {
                int x = side == Direction.UP ? 270 : side == Direction.DOWN ? 90 : 0, y = side.getAxis().isVertical() ? 0 : ((int) side.toYRot() + 180) % 360;
                BooleanProperty connected = PipeBlock.PROPERTY_BY_DIRECTION.get(side);
                parts.part().modelFile(new ModelFile.UncheckedModelFile(modLoc("block/" + pipe + "_end"))).rotationX(x).rotationY(y).addModel().condition(connected, false).end()
                        .part().modelFile(arm).rotationX(x).rotationY(y).addModel().condition(connected, true).end();
            }
        }
        item.texture("glass", modLoc("block/greenhouse_glass"));
        box(item, "#glass", 0, 0, 0, 16, 16, 16);
        itemModels().withExistingParent(name, item.getLocation());
    }

    private void greenhouse() {
        ModelFile glass = models().cubeAll("greenhouse_glass", modLoc("block/greenhouse_glass")).renderType("cutout");
        simpleBlock(ModBlocks.GREENHOUSE_GLASS.get(), glass);
        for (var pipe : List.of(ModBlocks.GLASS_FLUID_PIPE, ModBlocks.GLASS_ITEM_PIPE)) {
            String name = pipe == ModBlocks.GLASS_FLUID_PIPE ? "fluid_pipe" : "item_pipe";
            BlockModelBuilder item = pipeModel(name + "_in_glass_item", modLoc("block/" + name));
            pipeSides(item, 0, 16);
            inGlass(pipe.get(), glass, name, item);
        }
        BlockModelBuilder cable = part("cable_in_glass_item", "insulated_copper_cable").renderType("cutout");
        box(cable, "#metal", 5, 5, 0, 11, 11, 16);
        inGlass(ModBlocks.GLASS_CABLE.get(), glass, "insulated_copper_cable", cable);
    }

    /** With other sides and another top while it is lit. */
    private void glowingTop(Block block, String name) {
        ModelFile off = casingWithTop(name), on = casingWithTop(name + "_on");
        getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(BlockStateProperties.LIT) ? on : off).build());
    }

    private ModelFile casingWithTop(String name) {
        return models().cubeBottomTop(name, modLoc("block/" + name + "_side"), modLoc("block/machine_casing"), modLoc("block/" + name + "_top"));
    }

    private ModelFile electricMachine(String name, String front) {
        ResourceLocation casing = modLoc("block/machine_casing");
        return models().orientable(name, casing, modLoc("block/" + front), casing);
    }

    /** One model for the pieces of each kind of planks, and both together are the block. */
    private void parquet(ParquetPattern pattern, DeferredBlock<TwoWoodsBlock> block) {
        MultiPartBlockStateBuilder parts = getMultipartBuilder(block.get());
        for (EnumProperty<Wood> which : List.of(TwoWoodsBlock.FIRST, TwoWoodsBlock.SECOND)) {
            boolean first = which == TwoWoodsBlock.FIRST;
            String name = "block/parquet/" + pattern.id() + "_" + which.getName();
            BlockModelBuilder pieces = models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#wood");
            for (ParquetPattern.Rectangle r : pattern.parts(first)) {
                for (Direction side : Direction.values()) {
                    piece(pieces, side, r, !first && pattern.across);
                }
            }
            inEveryWood(name, (wood, model) -> parts.part().modelFile(model).addModel().condition(which, wood).end());
        }
    }

    /** The model with this name has a texture "wood". */
    private void inEveryWood(String name, BiConsumer<Wood, ModelFile> use) {
        for (Wood wood : Wood.values()) {
            use.accept(wood, models().withExistingParent(name + "_" + wood.getSerializedName(), modLoc(name)).texture("wood", wood.texture()));
        }
    }

    private BlockModelBuilder wooden(String name) {
        return models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#wood");
    }

    /** Out of two kinds of planks each, all with their front to the north. */
    private void furniture() {
        BlockModelBuilder frame = wooden("block/furniture/chair_first"), seat = wooden("block/furniture/chair_second");
        for (int x : new int[] {2, 12}) {
            box(frame, "#wood", x, 0, 2, x + 2, 7, 4);
            largeBox(frame, "#wood", x, 0, 12, x + 2, 20, 14); // higher than its texture
        }
        box(seat, "#wood", 2, 7, 2, 14, 9, 14);
        box(seat, "#wood", 4, 12, 12.5F, 12, 14, 13.5F);
        largeBox(seat, "#wood", 4, 16, 12.5F, 12, 19, 13.5F);
        turned(ModBlocks.CHAIR.get(), "block/furniture/chair");

        BlockModelBuilder body = wooden("block/furniture/cupboard_first"), doors = wooden("block/furniture/cupboard_second");
        box(body, "#wood", 0, 0, 1, 16, 16, 16);
        largeBox(body, "#wood", 6, 7, -0.5F, 7, 9, 0);
        largeBox(body, "#wood", 9, 7, -0.5F, 10, 9, 0);
        box(doors, "#wood", 1, 1, 0, 7.75F, 15, 1);
        box(doors, "#wood", 8.25F, 1, 0, 15, 15, 1);
        turned(ModBlocks.CUPBOARD.get(), "block/furniture/cupboard");

        MultiPartBlockStateBuilder table = getMultipartBuilder(ModBlocks.TABLE.get());
        box(wooden("block/furniture/table_top"), "#wood", 0, 13, 0, 16, 16, 16);
        box(wooden("block/furniture/table_leg"), "#wood", 1, 0, 1, 3, 13, 3); // in the north-west
        inEveryWood("block/furniture/table_top", (wood, top) -> table.part().modelFile(top).addModel().condition(TwoWoodsBlock.FIRST, wood).end());
        inEveryWood("block/furniture/table_leg", (wood, leg) -> {
            for (Direction side : Direction.Plane.HORIZONTAL) { // it and the next one against the clock
                table.part().modelFile(leg).rotationY(((int) side.toYRot() + 180) % 360).uvLock(true).addModel().condition(TwoWoodsBlock.SECOND, wood)
                        .condition(TableBlock.SIDES.get(side), false).condition(TableBlock.SIDES.get(side.getCounterClockWise()), false).end();
            }
        });
    }

    /** name_first and name_second, each in every wood and every direction. */
    private void turned(TwoWoodsBlock block, String name) {
        MultiPartBlockStateBuilder parts = getMultipartBuilder(block);
        for (EnumProperty<Wood> which : List.of(TwoWoodsBlock.FIRST, TwoWoodsBlock.SECOND)) {
            inEveryWood(name + "_" + which.getName(), (wood, model) -> {
                for (Direction facing : Direction.Plane.HORIZONTAL) {
                    parts.part().modelFile(model).rotationY(((int) facing.toYRot() + 180) % 360).addModel().condition(which, wood).condition(BlockStateProperties.HORIZONTAL_FACING, facing).end();
                }
            });
        }
    }

    private void present() {
        BlockModelBuilder present = cloth("present", "rttc:block/present");
        box(present, "#cloth", 2.5F, 0, 2.5F, 13.5F, 8, 13.5F);
        box(present, "#cloth", 2, 8, 2, 14, 11, 14);
        tint(present);
        present.texture("ribbon", mcLoc("block/yellow_wool"));
        for (float[] strip : new float[][] {{2.3F, 0, 7, 13.7F, 8, 9}, {7, 0, 2.3F, 9, 8, 13.7F}, {1.8F, 8, 7, 14.2F, 11.2F, 9}, {7, 8, 1.8F, 9, 11.2F, 14.2F}, {4.5F, 11.2F, 7, 7.5F, 13, 9}, {8.5F, 11.2F, 7, 11.5F, 13, 9}, {7.2F, 11.2F, 7.2F, 8.8F, 12.4F, 8.8F}}) {
            box(present, "#ribbon", strip[0], strip[1], strip[2], strip[3], strip[4], strip[5]);
        }
        getVariantBuilder(ModBlocks.PRESENT.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(present).build(), DyedBlock.COLOUR);
    }

    /** A bottle between a foot and a cap of metal. */
    private void lavaLamp() {
        ModelFile[] lamps = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder lamp = cloth(lit == 0 ? "lava_lamp" : "lava_lamp_on", lit == 0 ? "rttc:block/lava_lamp_off" : "rttc:block/lava_lamp");
            box(lamp, "#cloth", 5, 4, 5, 11, 9, 11);
            box(lamp, "#cloth", 6, 9, 6, 10, 13, 10);
            tint(lamp);
            for (int i = 0; lit == 1 && i < lamp.getElementCount(); i++) {
                lamp.element(i).emissivity(15, 15).shade(false);
            }
            lamp.texture("metal", mcLoc("block/iron_block"));
            box(lamp, "#metal", 5, 0, 5, 11, 1, 11);
            box(lamp, "#metal", 6, 1, 6, 10, 3, 10);
            box(lamp, "#metal", 4.5F, 3, 4.5F, 11.5F, 4, 11.5F);
            box(lamp, "#metal", 6.5F, 13, 6.5F, 9.5F, 15, 9.5F);
            lamps[lit] = lamp;
        }
        getVariantBuilder(ModBlocks.LAVA_LAMP.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(lamps[state.getValue(TableLampBlock.LIT) ? 1 : 0]).build(), DyedBlock.COLOUR, TableLampBlock.POWERED);
    }

    private void tableLamp() {
        ModelFile[] lamps = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder lamp = cloth(lit == 0 ? "table_lamp" : "table_lamp_on", "minecraft:block/white_wool");
            box(lamp, "#cloth", 3, 6, 3, 13, 7, 13);
            box(lamp, "#cloth", 4, 7, 4, 12, 14, 12);
            tint(lamp);
            for (int i = 0; lit == 1 && i < lamp.getElementCount(); i++) {
                lamp.element(i).emissivity(15, 15).shade(false);
            }
            lamp.texture("wood", mcLoc("block/spruce_planks"));
            box(lamp, "#wood", 5, 0, 5, 11, 1, 11);
            box(lamp, "#wood", 7, 1, 7, 9, 6, 9);
            lamps[lit] = lamp;
        }
        getVariantBuilder(ModBlocks.TABLE_LAMP.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(lamps[state.getValue(TableLampBlock.LIT) ? 1 : 0]).build(), DyedBlock.COLOUR, TableLampBlock.POWERED);
    }

    /** Along x: three boards with gaps, and for each side a rope with a post. */
    private void ropeBridge() {
        MultiPartBlockStateBuilder bridge = getMultipartBuilder(ModBlocks.ROPE_BRIDGE.get());
        for (int height = 0; height < RopeBridgeBlock.STEPS; height++) {
            int top = 2 * (height + 1), rope = top + RopeBridgeBlock.ROPE;
            BlockModelBuilder boards = part("rope_bridge_" + height, "treated_planks").texture("metal", mcLoc("block/oak_planks")).texture("rope", mcLoc("block/hay_block_side"));
            for (int board = 0; board < 3; board++) {
                box(boards, "#metal", 0.5F + 5.5F * board, top - 1.5F, 0.5F, 4.5F + 5.5F * board, top, 15.5F);
            }
            box(boards, "#rope", 0, top - 2, 2, 16, top - 1.5F, 3);
            box(boards, "#rope", 0, top - 2, 13, 16, top - 1.5F, 14);
            BlockModelBuilder near = part("rope_bridge_rope_" + height, "treated_planks").texture("metal", mcLoc("block/hay_block_side")).texture("wood", mcLoc("block/oak_log"));
            largeBox(near, "#metal", 0, rope - 1, 0, 16, rope, 1);
            largeBox(near, "#metal", 0, top + 5, 0.25F, 16, top + 5.5F, 0.75F);
            largeBox(near, "#wood", 7.5F, top - 2, 0, 8.5F, rope + 1, 1);
            for (Direction.Axis axis : List.of(Direction.Axis.X, Direction.Axis.Z)) {
                int turn = axis == Direction.Axis.X ? 0 : 90;
                bridge.part().modelFile(boards).rotationY(turn).addModel().condition(RopeBridgeBlock.AXIS, axis).condition(RopeBridgeBlock.HEIGHT, height);
                // turned once, north becomes east
                bridge.part().modelFile(near).rotationY(turn).addModel().condition(RopeBridgeBlock.AXIS, axis).condition(RopeBridgeBlock.HEIGHT, height).condition(turn == 0 ? RopeBridgeBlock.NEAR : RopeBridgeBlock.FAR, true);
                bridge.part().modelFile(near).rotationY(turn + 180).addModel().condition(RopeBridgeBlock.AXIS, axis).condition(RopeBridgeBlock.HEIGHT, height).condition(turn == 0 ? RopeBridgeBlock.FAR : RopeBridgeBlock.NEAR, true);
            }
        }
    }

    /** All of it in the lower half. */
    private void scarecrow() {
        BlockModelBuilder model = cloth("scarecrow", "minecraft:block/white_wool");
        box(model, "#cloth", 4, 10, 6, 12, 15.5F, 10);
        largeBox(model, "#cloth", 4, 15.5F, 6, 12, 21, 10);
        largeBox(model, "#cloth", -1, 17, 6.5F, 4, 21, 9.5F);
        largeBox(model, "#cloth", 12, 17, 6.5F, 17, 21, 9.5F);
        tint(model);
        model.texture("wood", mcLoc("block/oak_log")).texture("trousers", mcLoc("block/blue_wool")).texture("straw", mcLoc("block/hay_block_side")).texture("hat", mcLoc("block/brown_wool"))
                .texture("face", mcLoc("block/carved_pumpkin")).texture("head", mcLoc("block/pumpkin_side")).texture("top", mcLoc("block/pumpkin_top"));
        box(model, "#wood", 7, 0, 7, 9, 10, 9);
        box(model, "#trousers", 4, 5, 6, 7, 10, 10);
        box(model, "#trousers", 9, 5, 6, 12, 10, 10);
        box(model, "#straw", 4.5F, 3.5F, 6.5F, 6.5F, 5, 9.5F);
        box(model, "#straw", 9.5F, 3.5F, 6.5F, 11.5F, 5, 9.5F);
        largeBox(model, "#straw", -3, 17.5F, 7, -1, 20.5F, 9);
        largeBox(model, "#straw", 17, 17.5F, 7, 19, 20.5F, 9);
        model.element().from(4, 21, 4).to(12, 28.5F, 12).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).texture(face == Direction.NORTH ? "#face" : face.getAxis().isVertical() ? "#top" : "#head")).end();
        largeBox(model, "#hat", 2, 28.5F, 2, 14, 29.5F, 14);
        largeBox(model, "#hat", 5, 29.5F, 5, 11, 32, 11);
        BlockModelBuilder upper = models().getBuilder("scarecrow_upper").texture("particle", mcLoc("block/hay_block_side"));
        getVariantBuilder(ModBlocks.SCARECROW.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(TwoHigh.isUpper(state) ? upper : model)
                .rotationY((int) state.getValue(ScarecrowBlock.FACING).getOpposite().toYRot()).build(), DyedBlock.COLOUR);
    }

    /** A ring with eight corners, a small one above it, and drops of crystal. */
    private void chandelier() {
        ModelFile[] models = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder model = cloth(lit == 0 ? "chandelier" : "chandelier_on", "minecraft:block/white_wool");
            for (int[] candle : ChandelierBlock.CANDLES) {
                float x = 8 + candle[0], y = candle[1], z = 8 + candle[2];
                largeBox(model, "#cloth", x - 1, y, z - 1, x + 1, y + 4, z + 1);
            }
            tint(model);
            model.texture("gold", mcLoc("block/gold_block")).texture("flame", mcLoc("block/yellow_wool")).texture("crystal", mcLoc("block/diamond_block"));
            for (int[] candle : ChandelierBlock.CANDLES) {
                float x = 8 + candle[0], y = candle[1], z = 8 + candle[2];
                if (lit == 1) {
                    largeBox(model, "#flame", x - 0.5F, y + 4, z - 0.5F, x + 0.5F, y + 6, z + 0.5F);
                    model.element(model.getElementCount() - 1).emissivity(15, 15).shade(false);
                }
                largeBox(model, "#gold", x - 1.5F, y - 1, z - 1.5F, x + 1.5F, y, z + 1.5F);
                largeBox(model, "#crystal", x - 0.5F, y - 6, z - 0.5F, x + 0.5F, y - 3, z + 0.5F);
            }
            for (int side = -1; side <= 1; side += 2) {
                float middle = 8 + side * 17;
                largeBox(model, "#gold", 0, 0, middle - 1, 16, 2, middle + 1);
                largeBox(model, "#gold", middle - 1, 0, 0, middle + 1, 2, 16);
                largeBox(model, "#gold", 2, 8, 8 + side * 5 - 1, 14, 10, 8 + side * 5 + 1);
                largeBox(model, "#gold", 8 + side * 5 - 1, 8, 4, 8 + side * 5 + 1, 10, 12);
                for (int front = -1; front <= 1; front += 2) {
                    float x = 8 + side * 12.5F, z = 8 + front * 12.5F;
                    model.element().from(x - 6.4F, 0, z - 1).to(x + 6.4F, 2, z + 1).rotation().angle(side * front < 0 ? -45 : 45).axis(Direction.Axis.Y).origin(x, 1, z).end()
                            .allFaces((face, builder) -> builder.uvs(0, 0, face.getAxis() == Direction.Axis.X ? 2 : 13, 2).texture("#gold")).end();
                }
            }
            largeBox(model, "#gold", -8, 0.5F, 7.5F, 24, 1.5F, 8.5F); // the spokes
            largeBox(model, "#gold", 7.5F, 0.5F, -8, 8.5F, 1.5F, 24);
            box(model, "#gold", 2, 8.5F, 7.5F, 14, 9.5F, 8.5F);
            box(model, "#gold", 7.5F, 8.5F, 2, 8.5F, 9.5F, 14);
            largeBox(model, "#gold", 7, -2, 7, 9, 16, 9);
            largeBox(model, "#gold", 6, -1, 6, 10, 3, 10);
            largeBox(model, "#crystal", 6.5F, -5, 6.5F, 9.5F, -2, 9.5F);
            models[lit] = model;
        }
        getVariantBuilder(ModBlocks.CHANDELIER.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(models[state.getValue(TableLampBlock.LIT) ? 1 : 0]).build(), DyedBlock.COLOUR, TableLampBlock.POWERED);
    }

    /** Folds of cloth at a rod. North is into the room, so the end on the left is in the east. */
    private void curtain() {
        BlockModelBuilder closed = cloth("curtain_closed", "minecraft:block/white_wool"), left = cloth("curtain_left", "minecraft:block/white_wool"), right = cloth("curtain_right", "minecraft:block/white_wool");
        BlockModelBuilder rod = cloth("curtain_rod", "minecraft:block/spruce_planks"), item = cloth("curtain", "minecraft:block/white_wool");
        for (BlockModelBuilder model : List.of(closed, item)) {
            for (int x = 0; x < 16; x += 4) {
                box(model, "#cloth", x, 0, 14, x + 2, 16, 15);
                box(model, "#cloth", x + 2, 0, 14.5F, x + 4, 16, 15.5F);
            }
        }
        for (int x = 0; x < 4; x += 2) {
            box(left, "#cloth", 15 - x, 0, 13.5F, 16 - x, 16, 15.5F);
            box(left, "#cloth", 14 - x, 0, 14, 15 - x, 16, 15);
            box(right, "#cloth", x, 0, 13.5F, x + 1, 16, 15.5F);
            box(right, "#cloth", x + 1, 0, 14, x + 2, 16, 15);
        }
        Stream.of(closed, left, right, item).forEach(ModBlockStateProvider::tint);
        box(rod, "#cloth", 0, 14.5F, 13, 16, 15.5F, 14);
        item.texture("rod", mcLoc("block/spruce_planks"));
        box(item, "#rod", 0, 14.5F, 13, 16, 15.5F, 14);
        MultiPartBlockStateBuilder curtain = getMultipartBuilder(ModBlocks.CURTAIN.get());
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            int turn = ((int) facing.toYRot() + 180) % 360;
            curtain.part().modelFile(closed).rotationY(turn).addModel().condition(CurtainBlock.FACING, facing).condition(CurtainBlock.OPEN, false).end();
            curtain.part().modelFile(left).rotationY(turn).addModel().condition(CurtainBlock.FACING, facing).condition(CurtainBlock.OPEN, true).condition(CurtainBlock.LEFT, true).end();
            curtain.part().modelFile(right).rotationY(turn).addModel().condition(CurtainBlock.FACING, facing).condition(CurtainBlock.OPEN, true).condition(CurtainBlock.RIGHT, true).end();
            curtain.part().modelFile(rod).rotationY(turn).addModel().condition(CurtainBlock.FACING, facing).condition(CurtainBlock.TOP, true).end();
        }
    }

    /** A cup with two handles on a foot of dark wood. */
    private ModelFile trophy(String name, ResourceLocation metal) {
        BlockModelBuilder cup = models().withExistingParent(name, mcLoc("block/block")).texture("metal", metal).texture("particle", metal).texture("wood", mcLoc("block/dark_oak_planks"));
        box(cup, "#wood", 4, 0, 4, 12, 3, 12);
        box(cup, "#metal", 6, 3, 6, 10, 4, 10);
        box(cup, "#metal", 7, 4, 7, 9, 7, 9);
        box(cup, "#metal", 5, 7, 5, 11, 9, 11);
        box(cup, "#metal", 4, 9, 4, 12, 14, 5);
        box(cup, "#metal", 4, 9, 11, 12, 14, 12);
        box(cup, "#metal", 4, 9, 5, 5, 14, 11);
        box(cup, "#metal", 11, 9, 5, 12, 14, 11);
        for (int x : new int[] {2, 12}) {
            box(cup, "#metal", x, 12, 7.5F, x + 2, 13, 8.5F);
            box(cup, "#metal", x, 9, 7.5F, x + 2, 10, 8.5F);
            box(cup, "#metal", x == 2 ? 2 : 13, 10, 7.5F, x == 2 ? 3 : 14, 12, 8.5F);
        }
        return cup;
    }

    /** Flat, on one side of the block. */
    private static void piece(BlockModelBuilder model, Direction side, ParquetPattern.Rectangle r, boolean across) {
        float left = r.x1(), right = r.x2(), top = r.y1(), bottom = r.y2(), mirroredLeft = 16 - right, mirroredRight = 16 - left, low = 16 - bottom, high = 16 - top;
        var element = switch (side) {
            case NORTH -> model.element().from(mirroredLeft, low, 0).to(mirroredRight, high, 0);
            case SOUTH -> model.element().from(left, low, 16).to(right, high, 16);
            case WEST -> model.element().from(0, low, left).to(0, high, right);
            case EAST -> model.element().from(16, low, mirroredLeft).to(16, high, mirroredRight);
            case UP -> model.element().from(left, 16, top).to(right, 16, bottom);
            case DOWN -> model.element().from(left, 0, low).to(right, 0, high);
        };
        var face = element.face(side).texture("#wood").cullface(side);
        if (across) {
            face.uvs(top, left, bottom, right).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90);
        } else {
            face.uvs(left, top, right, bottom);
        }
    }

    /** An insulated cable through a box with a lamp. */
    private void powerSwitch() {
        BlockModelBuilder on = part("power_switch", "power_switch"), off = part("power_switch_off", "power_switch_off");
        box(on, "#metal", 3, 3, 3, 13, 13, 13);
        box(off, "#metal", 3, 3, 3, 13, 13, 13);
        MultiPartBlockStateBuilder box = getMultipartBuilder(ModBlocks.SWITCH.get()).part().modelFile(on).addModel().condition(SwitchBlock.OPEN, false).condition(SwitchBlock.POWERED, false).end()
                .part().modelFile(off).addModel().condition(SwitchBlock.OPEN, true).end()
                .part().modelFile(off).addModel().condition(SwitchBlock.OPEN, false).condition(SwitchBlock.POWERED, true).end();
        arms(box, models().getExistingFile(modLoc("block/insulated_copper_cable_arm")));
    }

    /** radius is half of how thick it is. */
    /** The alloy, with glass around it. */
    private void superconductingCable() {
        BlockModelBuilder middle = part("superconducting_cable", "superconducting_cable"), arm = part("superconducting_cable_arm", "superconducting_cable");
        for (BlockModelBuilder glass : List.of(middle, arm)) {
            glass.renderType("cutout").texture("glass", modLoc("block/superconducting_cable_glass"));
        }
        box(middle, "#metal", 6.5F, 6.5F, 6.5F, 9.5F, 9.5F, 9.5F);
        box(middle, "#glass", 5, 5, 5, 11, 11, 11);
        box(arm, "#metal", 6.5F, 6.5F, 0, 9.5F, 9.5F, 6.5F);
        box(arm, "#glass", 5, 5, 0, 11, 11, 5);
        arms(getMultipartBuilder(ModBlocks.SUPERCONDUCTING_CABLE.get()).part().modelFile(middle).addModel().end(), arm);
    }

    private void cable(Block block, String name, int radius) {
        int from = 8 - radius, to = 8 + radius;
        BlockModelBuilder middle = part(name, name), arm = part(name + "_arm", name);
        box(middle, "#metal", from, from, from, to, to, to);
        box(arm, "#metal", from, from, 0, to, to, from);
        arms(getMultipartBuilder(block).part().modelFile(middle).addModel().end(), arm);
    }

    private void levelCrossing() {
        BlockModelBuilder post = part("level_crossing", "machine_casing").texture("lamp", modLoc("block/level_crossing_lamp")).texture("cross", modLoc("block/level_crossing_arm"));
        box(post, "#metal", 5, 0, 5, 11, 2, 11);
        largeBox(post, "#metal", 7, 2, 7, 9, 27, 9);
        box(post, "#metal", 7, 9, 6, 11, 13, 10); // where the arm turns
        largeBox(post, "#metal", 7.5F, 16, 5, 8.5F, 18, 11);
        for (int z : new int[] {1, 11}) {
            largeBox(post, "#metal", 7, 15, z, 9, 19, z + 4);
            largeBox(post, "#lamp", 6.5F, 15.5F, z + 0.5F, 9.5F, 18.5F, z + 3.5F);
        }
        for (float angle : new float[] {-45, 45}) {
            float x = angle < 0 ? 6.4F : 9;
            post.element().from(x, 24, 1).to(x + 0.6F, 26, 15).rotation().origin(8, 25, 8).axis(Direction.Axis.X).angle(angle).end()
                    .allFaces((face, builder) -> builder.uvs(0, 0, 14, 2).texture("#cross")).end();
        }
        getVariantBuilder(ModBlocks.LEVEL_CROSSING.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(post)
                .rotationY(((int) state.getValue(LevelCrossingBlock.FACING).toYRot() + 180) % 360).build());
        BlockModelBuilder arm = part("level_crossing_arm", "level_crossing_arm");
        largeBox(arm, "#metal", 11, 7, -15, 12, 9, 7);
        largeBox(arm, "#metal", 10.5F, 6, 9, 12.5F, 10, 11); // the weight
        largeBox(arm, "#metal", 11, 7, 7, 12, 9, 9);
        box(part("level_crossing_lamp", "level_crossing_lamp_on"), "#metal", 6.4F, 15.4F, 6.4F, 9.6F, 18.6F, 9.6F);
    }

    private void launchPad() {
        ModelFile pad = models().withExistingParent("launch_pad", mcLoc("block/block")).texture("particle", modLoc("block/launch_pad")).texture("top", modLoc("block/launch_pad")).texture("side", modLoc("block/hazard_block"))
                .element().from(0, 0, 0).to(16, 4, 16).allFaces((face, builder) -> builder.texture(face == Direction.UP ? "#top" : "#side")).end();
        getVariantBuilder(ModBlocks.LAUNCH_PAD.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(pad)
                .rotationY(((int) state.getValue(LaunchPadBlock.FACING).toYRot() + 180) % 360).build(), LaunchPadBlock.STRENGTH);
    }

    private void bees() {
        Map<BeeBreed, ModelFile> nests = new EnumMap<>(BeeBreed.class);
        for (BeeBreed breed : BeeBreed.WILD) {
            BlockModelBuilder nest = part("wild_nest_" + breed.id, "wild_nest_" + breed.id).texture("hole", modLoc("block/hive_hole"));
            if (breed == BeeBreed.DUNE) { // a mound
                box(nest, "#metal", 2, 0, 2, 14, 5, 14);
                box(nest, "#metal", 3, 5, 3, 13, 9, 13);
                box(nest, "#metal", 5, 9, 5, 11, 12, 11);
                box(nest, "#hole", 6, 2, 1.9F, 10, 5, 2);
            } else {
                box(nest, "#metal", 5, 14, 5, 11, 16, 11);
                box(nest, "#metal", 3, 11, 3, 13, 14, 13);
                box(nest, "#metal", 2, 5, 2, 14, 11, 14);
                box(nest, "#metal", 4, 2, 4, 12, 5, 12);
                box(nest, "#hole", 6, 6, 1.9F, 10, 9, 2);
            }
            nests.put(breed, nest);
        }
        getVariantBuilder(ModBlocks.WILD_NEST.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(nests.get(state.getValue(WildNestBlock.BREED))).build(), WildNestBlock.CALM);
        ModelFile house = beehouse(), apiary = apiary();
        horizontalBlock(ModBlocks.BEEHOUSE.get(), state -> house);
        horizontalBlock(ModBlocks.APIARY.get(), state -> apiary);
        ModelFile grand = models().orientable("grand_apiary", modLoc("block/treated_planks"), modLoc("block/grand_apiary_front"), modLoc("block/treated_planks"));
        horizontalBlock(ModBlocks.GRAND_APIARY.get(), state -> grand);
        BlockModelBuilder lower = hiveModel("bee_tower"), upper = hiveModel("bee_tower_top"), whole = hiveModel("bee_tower_whole");
        towerBottom(lower);
        towerTop(upper, 0);
        towerBottom(whole);
        towerTop(whole, 16);
        whole.transforms()
                .transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(0, -3, 0).scale(0.42F).end()
                .transform(ItemDisplayContext.GROUND).translation(0, 2, 0).scale(0.2F).end()
                .transform(ItemDisplayContext.FIXED).translation(0, -4, 0).scale(0.4F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0).translation(0, 1, 0).scale(0.28F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 45, 0).scale(0.3F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0, 225, 0).scale(0.3F).end();
        horizontalBlock(ModBlocks.BEE_TOWER.get(), state -> state.getValue(TwoHigh.HALF) == DoubleBlockHalf.LOWER ? lower : upper);
        printingPress();
        BlockModelBuilder centrifuge = centrifuge("centrifuge");
        horizontalBlock(ModBlocks.CENTRIFUGE.get(), state -> centrifuge);
        centrifugeFrame(part("centrifuge_frame", "beehouse"), 8);
        BlockModelBuilder inHand = centrifuge("centrifuge_with_frames"); // an item has no renderer
        centrifugeFrame(inHand, 8);
        centrifugeFrame(inHand, 2);
    }

    /** Wood and glass, with a tap at the front. The renderer draws the frames in it. */
    /** Two cheeks of iron on a table, and paper that goes from a stack at the back to one at the front. */
    private void printingPress() {
        BlockModelBuilder press = pressTable("printing_press"), inHand = pressTable("printing_press_with_rollers"); // an item has no renderer
        horizontalBlock(ModBlocks.PRINTING_PRESS.get(), state -> press);
        pressRoller(inHand, 13);
        pressRoller(inHand, 7);
        pressRoller(part("printing_press_roller", "newsprint").texture("paper", modLoc("block/newsprint")).texture("iron", mcLoc("block/iron_block")), 8);
    }

    private BlockModelBuilder pressTable(String name) {
        BlockModelBuilder press = part(name, "newsprint").texture("particle", mcLoc("block/oak_planks")).texture("wood", mcLoc("block/oak_planks")).texture("log", mcLoc("block/oak_log"))
                .texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block")).texture("paper", modLoc("block/newsprint"));
        box(press, "#wood", 0, 2, 0, 16, 4, 16);
        for (int x : new int[] {0, 14}) {
            for (int z : new int[] {0, 14}) {
                box(press, "#log", x, 0, z, x + 2, 2, z + 2);
            }
            box(press, "#iron", x, 4, 4, x + 2, 16, 12);
        }
        box(press, "#dark", 2, 15, 6, 14, 16, 10); // the ink
        box(press, "#paper", 3, 9.9F, 1, 13, 10.1F, 15);
        box(press, "#paper", 3, 4, 0.5F, 13, 6, 3.5F);
        box(press, "#paper", 3, 4, 12.5F, 13, 8, 15.5F);
        return press;
    }

    /** height is that of its axle. Round enough with two of them across each other. */
    private static void pressRoller(BlockModelBuilder model, float height) {
        for (int angle = 0; angle <= 45; angle += 45) {
            model.element().from(2.5F, height - 2, 6).to(13.5F, height + 2, 10).rotation().angle(angle).axis(Direction.Axis.X).origin(8, height, 8).end()
                    .allFaces((face, builder) -> builder.texture(face.getAxis() == Direction.Axis.X ? "#iron" : "#paper")).end();
        }
    }

    /** The renderer draws its parts; the whole one is the item. */
    private void hourglass() {
        BlockModelBuilder whole = hourglassPart("hourglass");
        hourglassFoot(whole);
        box(whole, "#sand", 5.6F, 9, 5.6F, 10.4F, 11, 10.4F);
        box(whole, "#sand", 5.6F, 2.6F, 5.6F, 10.4F, 5, 10.4F);
        hourglassBody(whole);
        simpleBlock(ModBlocks.HOURGLASS.get(), whole);
        hourglassBody(hourglassPart("hourglass_glass"));
        hourglassFoot(hourglassPart("hourglass_foot"));
        hourglassFoot(hourglassPart("hourglass_foot_on").texture("light", mcLoc("block/redstone_block")));
    }

    private BlockModelBuilder hourglassPart(String name) {
        return part(name, "steel_block").texture("metal", mcLoc("block/oak_planks")).texture("dark", mcLoc("block/spruce_planks")).texture("glass", mcLoc("block/glass")).texture("sand", mcLoc("block/sand"))
                .texture("light", mcLoc("block/coal_block"));
    }

    private void hourglassFoot(BlockModelBuilder model) {
        box(model, "#dark", 3, 0, 3, 13, 1, 13);
        box(model, "#light", 6.5F, 0.2F, 2.5F, 9.5F, 1.4F, 4); // where the signal comes out
    }

    private void hourglassBody(BlockModelBuilder model) {
        box(model, "#metal", 3.5F, 1, 3.5F, 12.5F, 2.5F, 12.5F);
        box(model, "#metal", 3.5F, 13.5F, 3.5F, 12.5F, 15, 12.5F);
        for (float x : new float[] {4, 11}) {
            for (float z : new float[] {4, 11}) {
                box(model, "#dark", x, 2.5F, z, x + 1, 13.5F, z + 1);
            }
        }
        box(model, "#glass", 5.2F, 2.5F, 5.2F, 10.8F, 7, 10.8F);
        box(model, "#glass", 5.2F, 9, 5.2F, 10.8F, 13.5F, 10.8F);
    }

    /** The board that the pipes hang on, and the clapper in their middle. */
    private BlockModelBuilder chimesTop(String name) {
        BlockModelBuilder top = part(name, "steel_block").texture("metal", mcLoc("block/copper_block")).texture("string", mcLoc("block/white_wool")).texture("wood", mcLoc("block/oak_planks")).texture("log", mcLoc("block/oak_log"));
        box(top, "#wood", 4, 13, 4, 12, 14, 12);
        box(top, "#string", 7.75F, 6, 7.75F, 8.25F, 16, 8.25F);
        box(top, "#log", 7, 6, 7, 9, 7, 9);
        return top;
    }

    private void chimesPipe(BlockModelBuilder model, float x, float bottom, float z) {
        box(model, "#string", x + 0.25F, 12, z + 0.25F, x + 0.75F, 13, z + 0.75F);
        box(model, "#metal", x, bottom, z, x + 1, 12, z + 1);
    }

    private BlockModelBuilder centrifuge(String name) {
        BlockModelBuilder centrifuge = hiveModel(name).texture("glass", mcLoc("block/glass")).texture("tap", modLoc("block/centrifuge_tap")).texture("log", mcLoc("block/oak_log")).renderType("cutout");
        box(centrifuge, "#oak", 0, 0, 0, 16, 4, 16);
        for (int x : new int[] {0, 14}) {
            for (int z : new int[] {0, 14}) {
                box(centrifuge, "#wood", x, 4, z, x + 2, 14, z + 2);
            }
        }
        for (int i : new int[] {0, 14}) { // the rim
            box(centrifuge, "#oak", 0, 14, i, 16, 16, i + 2);
            box(centrifuge, "#oak", i, 14, 2, i + 2, 16, 14);
        }
        centrifuge.element().from(1, 4, 1).to(15, 15, 15).allFaces((face, builder) -> {
            if (face != Direction.DOWN) {
                builder.texture("#glass");
            }
        }).end();
        box(centrifuge, "#log", 7.5F, 4, 7.5F, 8.5F, 14.5F, 8.5F);
        centrifuge.element().from(5, 0, -0.1F).to(11, 4, 0).face(Direction.NORTH).uvs(0, 0, 6, 4).texture("#tap").end().end();
        return centrifuge;
    }

    /** One of the frames, to the side of the axle that x is on: 8 to the right, 2 to the left. */
    private void centrifugeFrame(BlockModelBuilder model, float x) {
        String wood = "#metal";
        box(model, wood, x + 0.75F, 4, 7.6F, x + 5.5F, 5, 8.4F);
        box(model, wood, x + 0.75F, 13, 7.6F, x + 5.5F, 14, 8.4F);
        box(model, wood, x + 0.75F, 5, 7.6F, x + 1.5F, 13, 8.4F);
        box(model, wood, x + 4.75F, 5, 7.6F, x + 5.5F, 13, 8.4F);
    }

    private BlockModelBuilder hiveModel(String name) {
        return part(name, "beehouse").texture("hole", modLoc("block/hive_hole")).texture("wood", modLoc("block/treated_planks")).texture("white", modLoc("block/hive_white"))
                .texture("comb", modLoc("block/hive_frames")).texture("oak", mcLoc("block/oak_planks"));
    }

    /** A box with a gabled roof. */
    private ModelFile beehouse() {
        BlockModelBuilder house = hiveModel("beehouse");
        for (int x : new int[] {1, 12}) {
            for (int z : new int[] {1, 12}) {
                box(house, "#oak", x, 0, z, x + 3, 2, z + 3);
            }
        }
        box(house, "#metal", 1, 2, 1, 15, 11, 15);
        gable(house, "#oak", 11);
        box(house, "#oak", 3, 3, 0, 13, 4, 1); // where they land
        box(house, "#hole", 4, 4, 0.9F, 12, 6, 1);
        return house;
    }

    /** The roof of all of them, 5 high. */
    private void gable(BlockModelBuilder hive, String wood, int y) {
        largeBox(hive, wood, 0, y, 0, 16, y + 2, 16);
        largeBox(hive, wood, 2, y + 2, 0, 14, y + 4, 16);
        largeBox(hive, wood, 5, y + 4, 0, 11, y + 5, 16);
    }

    /** Two boxes on each other, painted white, with the ends of the frames at the back. */
    private ModelFile apiary() {
        BlockModelBuilder apiary = hiveModel("apiary");
        box(apiary, "#wood", 0, 0, 0, 16, 2, 16);
        box(apiary, "#white", 1, 2, 1, 15, 6, 15);
        box(apiary, "#wood", 0.5F, 6, 0.5F, 15.5F, 7, 15.5F);
        box(apiary, "#white", 1, 7, 1, 15, 11, 15);
        gable(apiary, "#wood", 11);
        box(apiary, "#hole", 3, 2, 0.9F, 13, 4, 1);
        for (int x : new int[] {0, 15}) { // handles
            box(apiary, "#wood", x, 9, 5, x + 1, 10, 11);
        }
        box(apiary, "#comb", 3, 7, 15, 13, 10, 15.1F);
        return apiary;
    }

    private void towerBottom(BlockModelBuilder tower) {
        box(tower, "#wood", 0, 0, 0, 16, 2, 16);
        box(tower, "#white", 1, 2, 1, 15, 9, 15);
        box(tower, "#oak", 0.5F, 9, 0.5F, 15.5F, 10, 15.5F);
        box(tower, "#white", 1, 10, 1, 15, 16, 15);
        box(tower, "#hole", 3, 2, 0.9F, 13, 4, 1);
        box(tower, "#comb", 3, 11, 0.9F, 13, 15, 1);
        towerPosts(tower, 2, 16);
    }

    private void towerTop(BlockModelBuilder tower, int up) {
        largeBox(tower, "#oak", 0.5F, up, 0.5F, 15.5F, up + 1, 15.5F);
        largeBox(tower, "#white", 1, up + 1, 1, 15, up + 11, 15);
        largeBox(tower, "#hole", 3, up + 1, 0.9F, 13, up + 3, 1);
        largeBox(tower, "#comb", 3, up + 5, 0.9F, 13, up + 9, 1);
        gable(tower, "#wood", up + 11);
        towerPosts(tower, up, up + 11);
    }

    private void towerPosts(BlockModelBuilder tower, int from, int to) {
        for (int x : new int[] {0, 14}) {
            for (int z : new int[] {0, 14}) {
                largeBox(tower, "#wood", x, from, z, x + 2, to, z + 2);
            }
        }
    }

    private void livestock() {
        ModelFile[] troughs = new ModelFile[2];
        for (int filled = 0; filled < 2; filled++) {
            BlockModelBuilder trough = models().withExistingParent(filled == 1 ? "feeding_trough_filled" : "feeding_trough", mcLoc("block/block")).texture("particle", mcLoc("block/oak_planks")).texture("wood", mcLoc("block/oak_planks")).texture("log", mcLoc("block/oak_log"));
            box(trough, "#wood", 0, 2, 0, 16, 4, 16);
            box(trough, "#wood", 0, 4, 0, 16, 10, 2);
            box(trough, "#wood", 0, 4, 14, 16, 10, 16);
            box(trough, "#wood", 0, 4, 2, 2, 10, 14);
            box(trough, "#wood", 14, 4, 2, 16, 10, 14);
            for (int x : new int[] {1, 12}) {
                for (int z : new int[] {1, 12}) {
                    box(trough, "#log", x, 0, z, x + 3, 2, z + 3);
                }
            }
            if (filled == 1) {
                box(trough.texture("feed", mcLoc("block/hay_block_side")), "#feed", 2, 4, 2, 14, 8, 14);
            }
            troughs[filled] = trough;
        }
        BlockModelBuilder bait = models().withExistingParent("bait_post", mcLoc("block/block")).texture("particle", mcLoc("block/oak_planks")).texture("wood", mcLoc("block/oak_planks")).texture("log", mcLoc("block/oak_log"));
        bait.element().from(4, 0, 4).to(12, 2, 12).allFaces((face, builder) -> builder.texture("#wood"));
        bait.element().from(6, 2, 6).to(10, 10, 10).allFaces((face, builder) -> builder.texture("#log"));
        bait.element().from(3, 10, 3).to(13, 11, 13).allFaces((face, builder) -> builder.texture("#wood"));
        for (int[] rim : new int[][] {{3, 3, 13, 4}, {3, 12, 13, 13}, {3, 4, 4, 12}, {12, 4, 13, 12}}) {
            bait.element().from(rim[0], 11, rim[1]).to(rim[2], 12, rim[3]).allFaces((face, builder) -> builder.texture("#wood"));
        }
        simpleBlock(ModBlocks.BAIT_POST.get(), bait);
        getVariantBuilder(ModBlocks.FEEDING_TROUGH.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(troughs[state.getValue(FeedingTroughBlock.FILLED) ? 1 : 0]).build());
        BlockModelBuilder shearer = shearerFrame("shearer");
        shearerRoller(part("shearer_roller", "treated_planks")); // the renderer turns it
        shearerRoller(shearerFrame("shearer_item"));
        horizontalBlock(ModBlocks.SHEARER.get(), state -> shearer);
    }

    /** A box, open at the front. */
    private BlockModelBuilder shearerFrame(String name) {
        BlockModelBuilder frame = part(name, "treated_planks").texture("dark", mcLoc("block/coal_block"));
        box(frame, "#metal", 0, 0, 11, 16, 16, 16);
        box(frame, "#metal", 0, 0, 0, 16, 3, 11);
        box(frame, "#metal", 0, 13, 0, 16, 16, 11);
        box(frame, "#metal", 0, 3, 0, 2, 13, 11);
        box(frame, "#metal", 14, 3, 0, 16, 13, 11);
        box(frame, "#dark", 2, 3, 10.5F, 14, 13, 11);
        return frame;
    }

    /** Round, with eight blades. */
    private void shearerRoller(BlockModelBuilder model) {
        model.texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"));
        for (float angle : new float[] {0, 45}) {
            box(model, angle, "#dark", 2, 6.4F, 4.2F, 14, 9.6F, 11.8F);
            box(model, angle, "#dark", 2, 4.2F, 6.4F, 14, 11.8F, 9.6F);
            box(model, angle, "#iron", 2.5F, 3.5F, 7.5F, 13.5F, 12.5F, 8.5F);
            box(model, angle, "#iron", 2.5F, 7.5F, 3.5F, 13.5F, 8.5F, 12.5F);
        }
    }

    private void phonograph() {
        ModelFile[] phonographs = new ModelFile[2];
        for (int record = 0; record < 2; record++) {
            BlockModelBuilder model = part(record == 1 ? "phonograph_playing" : "phonograph", "treated_planks").texture("horn", mcLoc("block/gold_block")).texture("dark", mcLoc("block/coal_block")).texture("label", mcLoc("block/red_wool")).texture("inside", mcLoc("block/orange_terracotta"));
            box(model, "#metal", 1, 0, 1, 15, 5, 15);
            box(model, "#dark", 2, 5, 2, 12, 5.5F, 12); // the plate
            box(model, "#horn", 12.5F, 5, 12.5F, 13.5F, 11, 13.5F);
            box(model, "#horn", 7, 10, 12, 13.5F, 11, 13.5F);
            box(model, "#horn", 6.5F, 6, 7, 7.5F, 6.5F, 13); // the arm with the needle
            box(model, "#horn", 6, 9, 8, 10, 13, 12);
            box(model, "#horn", 5, 8, 5, 11, 14, 8);
            // the mouth: round, as far as boxes can be, and hollow
            box(model, "#horn", 4.5F, 6.5F, 3, 11.5F, 15.5F, 5);
            box(model, "#horn", 3.5F, 7.5F, 3, 12.5F, 14.5F, 5);
            box(model, "#horn", 5, 6, 2, 11, 7, 3);
            box(model, "#horn", 5, 15, 2, 11, 16, 3);
            box(model, "#horn", 3, 8, 2, 4, 14, 3);
            box(model, "#horn", 12, 8, 2, 13, 14, 3);
            for (int x : new int[] {4, 11}) {
                box(model, "#horn", x, 7, 2, x + 1, 8, 3);
                box(model, "#horn", x, 14, 2, x + 1, 15, 3);
            }
            box(model, "#inside", 4, 8, 2.8F, 12, 14, 3);
            box(model, "#inside", 5, 7, 2.8F, 11, 15, 3);
            box(model, "#dark", 6.5F, 9.5F, 2.7F, 9.5F, 12.5F, 2.8F);
            if (record == 1) {
                box(model, "#dark", 2.5F, 5.5F, 2.5F, 11.5F, 6, 11.5F);
                box(model, "#label", 5.5F, 6, 5.5F, 8.5F, 6.1F, 8.5F);
            }
            phonographs[record] = model;
        }
        horizontalBlock(ModBlocks.PHONOGRAPH.get(), state -> phonographs[state.getValue(PhonographBlock.HAS_RECORD) ? 1 : 0]);
        ModelFile[] sequencers = Stream.of("sequencer", "sequencer_on").map(name -> (ModelFile) models().orientable(name, modLoc("block/sequencer_side"), modLoc("block/" + name), modLoc("block/sequencer_side"))).toArray(ModelFile[]::new);
        horizontalBlock(ModBlocks.SEQUENCER.get(), state -> sequencers[state.getValue(SequencerBlock.LIT) ? 1 : 0]);
        ModelFile[] controllers = Stream.of("step_controller", "step_controller_on").map(name -> (ModelFile) models().orientable(name, modLoc("block/machine_casing"), modLoc("block/" + name), modLoc("block/machine_casing"))).toArray(ModelFile[]::new);
        horizontalBlock(ModBlocks.STEP_CONTROLLER.get(), state -> controllers[state.getValue(StepControllerBlock.LIT) ? 1 : 0]);
        ModelFile[] watchers = Stream.of("", "_on").map(on -> (ModelFile) models().cubeBottomTop("watcher" + on, modLoc("block/watcher_side" + on), modLoc("block/watcher_back" + on), modLoc("block/watcher_front" + on))).toArray(ModelFile[]::new);
        directionalBlock(ModBlocks.WATCHER.get(), state -> watchers[state.getValue(WatcherBlock.POWERED) ? 1 : 0]);
    }

    /** Like a cart at a fair: striped, with a kettle in a box of glass. */
    private void popcornMachine() {
        BlockModelBuilder[] models = new BlockModelBuilder[2];
        for (int full = 0; full < models.length; full++) {
            BlockModelBuilder model = part("popcorn_machine" + (full == 1 ? "_full" : ""), "bronze_casing").renderType("cutout").texture("red", mcLoc("block/red_wool")).texture("white", mcLoc("block/white_wool"))
                    .texture("gold", mcLoc("block/gold_block")).texture("iron", mcLoc("block/iron_block")).texture("glass", mcLoc("block/glass")).texture("popcorn", modLoc("block/popcorn"));
            box(model, "#red", 1, 0, 1, 15, 5, 15);
            box(model, "#white", 3, 1, 0.8F, 13, 4, 1); // where the name would be
            box(model, "#gold", 0.5F, 5, 0.5F, 15.5F, 6, 15.5F);
            box(model, "#glass", 2, 6, 2, 14, 13, 14);
            for (int corner = 0; corner < 4; corner++) {
                float x = corner % 2 == 0 ? 1 : 14, z = corner / 2 == 0 ? 1 : 14;
                box(model, "#gold", x, 6, z, x + 1, 13, z + 1);
            }
            for (int stripe = 0; stripe < 8; stripe++) {
                box(model, stripe % 2 == 0 ? "#red" : "#white", 2 * stripe, 13, 0, 2 * stripe + 2, 15, 16);
            }
            box(model, "#gold", 5, 15, 5, 11, 16, 11);
            box(model, "#iron", 5.5F, 9.5F, 5.5F, 10.5F, 11.5F, 10.5F);
            box(model, "#iron", 7.5F, 11.5F, 7.5F, 8.5F, 13, 8.5F);
            if (full == 1) {
                box(model, "#popcorn", 2.5F, 6, 2.5F, 13.5F, 8, 13.5F);
                box(model, "#popcorn", 4, 8, 4, 12, 9, 12);
            }
            models[full] = model;
        }
        horizontalBlock(ModBlocks.POPCORN_MACHINE.get(), state -> models[state.getValue(PopcornMachineBlock.POPS) ? 1 : 0]);
    }

    private void coffeeMachine() {
        BlockModelBuilder model = part("coffee_machine", "bronze_casing").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block")).texture("cup", mcLoc("block/white_terracotta"));
        box(model, "#metal", 1, 0, 1, 15, 3, 15);
        box(model, "#metal", 1, 3, 8, 15, 15, 15);
        box(model, "#metal", 1, 10, 2, 15, 15, 8);
        box(model, "#dark", 3, 3, 2, 13, 3.2F, 8); // the grid under the cup
        box(model, "#iron", 7, 8, 4, 9, 10, 6);
        box(model, "#dark", 4, 11.5F, 1.8F, 6, 13.5F, 2);
        box(model, "#iron", 9, 11, 1.8F, 13, 14, 2);
        box(model, "#iron", 3, 15, 4, 13, 16, 13);
        box(model, "#cup", 6.5F, 3.2F, 3.5F, 9.5F, 6.2F, 6.5F);
        horizontalBlock(ModBlocks.COFFEE_MACHINE.get(), state -> model);
    }

    /** A wall of glass on every side that leads nowhere, but the end of a tube is open. */
    private void passengerTube() {
        ModelFile wall = models().withExistingParent("passenger_tube_wall", mcLoc("block/block")).texture("particle", modLoc("block/passenger_tube")).texture("glass", modLoc("block/passenger_tube")).renderType("cutout")
                .element().from(0, 0, 0).to(16, 16, 1).face(Direction.NORTH).texture("#glass").end().face(Direction.SOUTH).texture("#glass").end().end();
        MultiPartBlockStateBuilder tube = getMultipartBuilder(ModBlocks.PASSENGER_TUBE.get());
        for (Direction side : Direction.values()) {
            var or = tube.part().modelFile(wall).rotationX(side == Direction.UP ? 270 : side == Direction.DOWN ? 90 : 0).rotationY(side.getAxis().isVertical() ? 0 : ((int) side.toYRot() + 180) % 360).addModel()
                    .nestedGroup().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(side), false).end().nestedGroup().useOr().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(side.getOpposite()), false);
            for (Direction other : Direction.values()) {
                if (other.getAxis() != side.getAxis()) {
                    or.condition(PipeBlock.PROPERTY_BY_DIRECTION.get(other), true);
                }
            }
            or.end().end();
        }
    }

    /** Only what holds the letters. */
    private void neonSign() {
        BlockModelBuilder model = part("neon_sign", "machine_casing");
        box(model, "#metal", 0, 0, 15, 16, 1, 16);
        box(model, "#metal", 0, 15, 15, 16, 16, 16);
        directional(ModBlocks.NEON_SIGN.get(), state -> model);
    }

    private void draftingTable() {
        BlockModelBuilder model = part("drafting_table", "treated_planks").texture("paper", modLoc("block/drafting_table_top"));
        for (int x : new int[] {1, 13}) {
            for (int z : new int[] {1, 13}) {
                box(model, "#metal", x, 0, z, x + 2, 11, z + 2);
            }
        }
        box(model, "#metal", 0, 11, 0, 16, 13, 16);
        model.element().from(1, 13, 1).to(15, 13.5F, 15).allFaces((side, face) -> face.texture("#paper").uvs(1, side == Direction.UP ? 1 : 0, 15, side == Direction.UP ? 15 : 0.5F)).end();
        box(model, "#metal", 0, 13, 14, 16, 14, 16);
        horizontalBlock(ModBlocks.DRAFTING_TABLE.get(), state -> model);
    }

    /** Each part is a block high; the renderer puts them on top of each other. */
    private void moonRocket() {
        rocket("moon_rocket_", "rocket_hull", "rocket_hull", "rocket_red");
        rocket("large_rocket_", "rocket_hull", "rocket_titanium", "rocket_orange");
    }

    private void rocket(String prefix, String hull, String lower, String trim) {
        BlockModelBuilder engine = rocketPart(prefix, "engine", hull, lower, trim);
        largeBox(engine, "#dark", 1, 0, 1, 15, 5, 15);
        largeBox(engine, "#dark", 3, 5, 3, 13, 8, 13);
        largeBox(engine, "#lower", -3, 8, -3, 19, 16, 19);
        for (int side = -1; side <= 1; side += 2) { // four fins that it stands on
            for (int step = 0; step < 3; step++) {
                float near = 11 + 3 * step, from = 8 + side * near, to = from + side * 3, low = Math.min(from, to), high = Math.max(from, to), top = 16 - 4 * step;
                largeBox(engine, "#trim", low, 0, 7, high, top, 9);
                largeBox(engine, "#trim", 7, 0, low, 9, top, high);
            }
        }
        largeBox(rocketPart(prefix, "lower", hull, lower, trim), "#lower", -3, 0, -3, 19, 16, 19);
        largeBox(rocketPart(prefix, "hull", hull, lower, trim), "#hull", -3, 0, -3, 19, 16, 19);
        BlockModelBuilder window = rocketPart(prefix, "window", hull, lower, trim);
        largeBox(window, "#trim", -3, 0, -3, 19, 2, 19);
        largeBox(window, "#hull", -3, 2, -3, 19, 16, 19);
        largeBox(window, "#dark", 3, 4, -3.5F, 13, 14, -3);
        largeBox(window, "#glass", 4, 5, -3.75F, 12, 13, -3.5F);
        BlockModelBuilder nose = rocketPart(prefix, "nose", hull, lower, trim);
        largeBox(nose, "#trim", -2, 0, -2, 18, 4, 18);
        largeBox(nose, "#trim", 0, 4, 0, 16, 8, 16);
        largeBox(nose, "#trim", 3, 8, 3, 13, 12, 13);
        largeBox(nose, "#trim", 6, 12, 6, 10, 16, 10);
        largeBox(nose, "#dark", 7.5F, 16, 7.5F, 8.5F, 24, 8.5F);
    }

    private BlockModelBuilder rocketPart(String prefix, String name, String hull, String lower, String trim) {
        return part(prefix + name, hull).texture("hull", modLoc("block/" + hull)).texture("lower", modLoc("block/" + lower)).texture("trim", modLoc("block/" + trim))
                .texture("dark", modLoc("block/machine_casing")).texture("glass", mcLoc("block/light_blue_concrete"));
    }

    /** Glass on the outside, gravel and plants on the ground, and a rim along every outer edge. */
    private void aquarium() {
        Block block = ModBlocks.AQUARIUM.get();
        BlockModelBuilder glass = models().withExistingParent("aquarium", mcLoc("block/block")).renderType("translucent").texture("particle", "#glass").texture("glass", modLoc("block/aquarium_glass"));
        glass.element().from(0, 0, 0).to(16, 16, 16).allFaces((face, builder) -> builder.texture("#glass").cullface(face)).end();
        BlockModelBuilder gravel = part("aquarium_gravel", "aquarium_glass").texture("gravel", mcLoc("block/gravel"));
        box(gravel, "#gravel", 0.02F, 0.02F, 0.02F, 15.98F, 2, 15.98F);
        BlockModelBuilder low = part("aquarium_rim_low", "aquarium_glass").texture("rim", mcLoc("block/iron_block")), high = part("aquarium_rim_high", "aquarium_glass").texture("rim", mcLoc("block/iron_block"));
        box(low, "#rim", -0.25F, 0, -0.25F, 16.25F, 1, 0.75F);
        box(high, "#rim", -0.25F, 15, -0.25F, 16.25F, 16, 0.75F);
        MultiPartBlockStateBuilder tank = getMultipartBuilder(block).part().modelFile(glass).addModel().end().part().modelFile(gravel).addModel().condition(PipeBlock.DOWN, false).end();
        // all three in the same layer: which one it is gets rolled again for every layer
        ModelFile nothing = models().withExistingParent("aquarium_bare", mcLoc("block/block")).texture("particle", mcLoc("block/gravel")).renderType("cutout");
        ModelFile grass = models().cross("aquarium_grass", mcLoc("block/seagrass")).renderType("cutout"), coral = models().cross("aquarium_coral", mcLoc("block/brain_coral")).renderType("cutout");
        tank.part().modelFile(grass).nextModel().modelFile(coral).nextModel().modelFile(nothing).weight(2).addModel().condition(PipeBlock.DOWN, false).end();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            int y = ((int) side.toYRot() + 180) % 360;
            tank.part().modelFile(low).rotationY(y).addModel().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(side), false).condition(PipeBlock.DOWN, false).end();
            tank.part().modelFile(high).rotationY(y).addModel().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(side), false).condition(PipeBlock.UP, false).end();
        }
        BlockModelBuilder item = models().withExistingParent("aquarium_item", mcLoc("block/block")).renderType("translucent").texture("particle", "#glass").texture("glass", modLoc("block/aquarium_glass")).texture("gravel", mcLoc("block/gravel"))
                .texture("rim", mcLoc("block/iron_block"));
        box(item, "#gravel", 0.1F, 0.1F, 0.1F, 15.9F, 2, 15.9F);
        for (int y : new int[] {0, 15}) {
            box(item, "#rim", -0.25F, y, -0.25F, 16.25F, y + 1, 0.75F);
            box(item, "#rim", -0.25F, y, 15.25F, 16.25F, y + 1, 16.25F);
            box(item, "#rim", -0.25F, y, 0.75F, 0.75F, y + 1, 15.25F);
            box(item, "#rim", 15.25F, y, 0.75F, 16.25F, y + 1, 15.25F);
        }
        box(item, "#glass", 0, 0, 0, 16, 16, 16);
    }

    private void showcase() {
        BlockModelBuilder model = part("showcase", "treated_planks").renderType("cutout").texture("glass", mcLoc("block/glass"));
        box(model, "#metal", 0, 0, 0, 16, 2, 16);
        model.element().from(0.5F, 2, 0.5F).to(15.5F, 16, 15.5F).allFaces((face, builder) -> {
            if (face != Direction.DOWN) {
                builder.uvs(0, 0, 16, face == Direction.UP ? 16 : 14).texture("#glass");
            }
        }).end();
        simpleBlock(ModBlocks.SHOWCASE.get(), model);
    }

    /** A barrel on its side, with a tap at the front. */
    private void keg() {
        BlockModelBuilder model = part("keg", "steel_beam").texture("metal", mcLoc("block/copper_block")).texture("side", mcLoc("block/barrel_side")).texture("end", mcLoc("block/barrel_top")).texture("wood", mcLoc("block/oak_planks"))
                .texture("hoop", mcLoc("block/anvil")).texture("particle", mcLoc("block/barrel_side"));
        staves(model, 3, 1, 13, 15);
        staves(model, 1, 3, 15, 13);
        for (float z : new float[] {3, 12}) {
            box(model, "#hoop", 2.7F, 0.8F, z, 13.3F, 15, z + 1);
            box(model, "#hoop", 0.8F, 2.8F, z, 15.2F, 13.2F, z + 1);
            box(model, "#wood", 2, 0, z - 0.5F, 14, 2, z + 1.5F);
        }
        box(model, "#metal", 7.3F, 4, -1, 8.7F, 5.4F, 1);
        box(model, "#metal", 7.5F, 2.8F, -0.9F, 8.5F, 4, 0.1F);
        box(model, "#wood", 6.5F, 5.4F, -0.7F, 9.5F, 6.2F, 0);
        horizontalBlock(ModBlocks.KEG.get(), model);
    }

    private static void staves(BlockModelBuilder model, float x1, float y1, float x2, float y2) {
        model.element().from(x1, y1, 1).to(x2, y2, 15).allFaces((face, builder) -> builder.texture(face.getAxis() == Direction.Axis.Z ? "#end" : "#side")
                .rotation(face.getAxis() == Direction.Axis.X ? ModelBuilder.FaceRotation.CLOCKWISE_90 : ModelBuilder.FaceRotation.ZERO)).end();
    }

    /** Nothing but what the renderer puts there. */
    private void laidTable() {
        simpleBlock(ModBlocks.LAID_TABLE.get(), models().getBuilder("laid_table").texture("particle", mcLoc("block/oak_planks")));
        BlockModelBuilder cup = models().withExistingParent("cup", mcLoc("block/block")).texture("cup", mcLoc("block/quartz_block_bottom")).texture("particle", mcLoc("block/quartz_block_bottom"));
        box(cup, "#cup", 6, 0, 6, 10, 0.5F, 10);
        box(cup, "#cup", 6, 0.5F, 6, 6.6F, 4.5F, 10);
        box(cup, "#cup", 9.4F, 0.5F, 6, 10, 4.5F, 10);
        box(cup, "#cup", 6.6F, 0.5F, 6, 9.4F, 4.5F, 6.6F);
        box(cup, "#cup", 6.6F, 0.5F, 9.4F, 9.4F, 4.5F, 10);
        box(cup, "#cup", 10, 3.2F, 7.6F, 11.4F, 3.8F, 8.4F);
        box(cup, "#cup", 10.8F, 1.6F, 7.6F, 11.4F, 3.2F, 8.4F);
        box(cup, "#cup", 10, 1, 7.6F, 11.4F, 1.6F, 8.4F);
        BlockModelBuilder drink = models().getBuilder("cup_drink").texture("drink", mcLoc("block/white_concrete")).texture("particle", mcLoc("block/white_concrete"));
        drink.element().from(6.6F, 3.7F, 6.6F).to(9.4F, 3.8F, 9.4F).face(Direction.UP).texture("#drink").tintindex(0).end().end();
    }

    /** The renderer turns the cups. */
    private void weatherStation() {
        BlockModelBuilder model = part("weather_station", "machine_casing").texture("iron", mcLoc("block/iron_block")).texture("dial", modLoc("block/weather_station_dial"));
        model.element().from(3, 0, 3).to(13, 8, 13).allFaces((face, builder) -> builder.uvs(3, face.getAxis() == Direction.Axis.Y ? 3 : 8, 13, face.getAxis() == Direction.Axis.Y ? 13 : 16).texture(face.getAxis() == Direction.Axis.Y ? "#metal" : "#dial")).end();
        box(model, "#iron", 7.5F, 8, 7.5F, 8.5F, 13, 8.5F);
        simpleBlock(ModBlocks.WEATHER_STATION.get(), model);
        BlockModelBuilder cups = part("weather_station_cups", "bronze_casing").texture("iron", mcLoc("block/iron_block"));
        box(cups, "#iron", 7, 12, 7, 9, 14, 9);
        box(cups, "#iron", 1, 12.5F, 7.5F, 15, 13.5F, 8.5F);
        box(cups, "#iron", 7.5F, 12.5F, 1, 8.5F, 13.5F, 15);
        box(cups, "#metal", 0, 11.5F, 8.5F, 3, 14.5F, 11);
        box(cups, "#metal", 13, 11.5F, 5, 16, 14.5F, 7.5F);
        box(cups, "#metal", 5, 11.5F, 0, 7.5F, 14.5F, 3);
        box(cups, "#metal", 8.5F, 11.5F, 13, 11, 14.5F, 16);
    }

    /** Its front to the north, its wheels on their own. */
    private void sledge() {
        BlockModelBuilder sledge = part("sledge", "rocket_hull").texture("wood", mcLoc("block/spruce_planks")).texture("iron", mcLoc("block/iron_block")).texture("rope", mcLoc("block/coal_block")).texture("seat", mcLoc("block/white_wool"));
        largeBox(sledge, "#seat", 3, 5, -1, 13, 6.5F, 21); // the cushion
        for (int i = sledge.getElementCount() - 1; i >= 0; i--) {
            sledge.element(i).faces((side, face) -> face.tintindex(0));
        }
        for (int x : new int[] {2, 12}) {
            largeBox(sledge, "#iron", x, 0, -5, x + 2, 1, 23); // runners, bent up in front
            box(sledge, "#iron", x, 0, -7, x + 2, 3, -5);
            box(sledge, "#iron", x, 2, -8.8F, x + 2, 6, -7);
            for (int z : new int[] {0, 17}) {
                box(sledge, "#wood", x, 1, z, x + 2, 4, z + 2);
            }
        }
        for (int x : new int[] {1, 6, 11}) {
            largeBox(sledge, "#wood", x, 4, -3, x + 4, 5, 23); // slats
        }
        box(sledge, "#wood", 1, 6, -9, 15, 7.5F, -7.5F);
        box(sledge, "#rope", 4, 7, -7.5F, 5, 8, -1);
        box(sledge, "#rope", 11, 7, -7.5F, 12, 8, -1);
    }

    private void roadCar() {
        BlockModelBuilder body = part("road_car_body", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block")).texture("seat", mcLoc("block/brown_wool"))
                .texture("light", mcLoc("block/yellow_wool")).texture("red", mcLoc("block/red_wool"));
        largeBox(body, "#dark", -1, 3, -12, 17, 6, 28); // the frame
        largeBox(body, "#paint", 0, 6, -12, 16, 12, 2); // the bonnet
        largeBox(body, "#paint", -2, 5, 2, 0, 12, 20); // doors
        largeBox(body, "#paint", 16, 5, 2, 18, 12, 20);
        largeBox(body, "#paint", -2, 6, 20, 18, 12, 28); // the boot
        for (int x : new int[] {-4, 16}) { // mudguards over the wheels
            largeBox(body, "#paint", x, 10, -11, x + 4, 11.5F, 1);
            largeBox(body, "#paint", x, 10, 16, x + 4, 11.5F, 28);
        }
        for (int i = body.getElementCount() - 1; i > 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        for (int x : new int[] {1, 9}) {
            box(body, "#seat", x, 6, 9, x + 6, 8, 16);
            box(body, "#seat", x, 8, 16, x + 6, 17, 18);
        }
        largeBox(body, "#iron", -1, 12, 1.5F, 0, 19, 2.5F); // the windscreen, without glass
        largeBox(body, "#iron", 16, 12, 1.5F, 17, 19, 2.5F);
        largeBox(body, "#iron", -1, 19, 1.5F, 17, 20, 2.5F);
        box(body, "#dark", 2, 11, 5, 6, 15, 6); // the steering wheel
        largeBox(body, "#iron", 4, 6.5F, -12.5F, 12, 11, -12); // the grille
        largeBox(body, "#light", 0.5F, 7.5F, -12.75F, 3.5F, 10.5F, -12);
        largeBox(body, "#light", 12.5F, 7.5F, -12.75F, 15.5F, 10.5F, -12);
        largeBox(body, "#iron", -2, 3.5F, -14, 18, 5.5F, -12);
        largeBox(body, "#iron", -2, 3.5F, 28, 18, 5.5F, 30);
        largeBox(body, "#red", -1, 8, 28, 2, 10, 28.5F);
        largeBox(body, "#red", 14, 8, 28, 17, 10, 28.5F);
        BlockModelBuilder wheel = part("road_car_wheel", "rocket_hull").texture("tyre", mcLoc("block/coal_block")).texture("iron", mcLoc("block/iron_block"));
        for (int angle : new int[] {0, 45}) { // round enough
            box(wheel, angle, "#tyre", 6, 6, 3.2F, 10, 10, 12.8F);
            box(wheel, angle, "#tyre", 6, 3.2F, 6, 10, 12.8F, 10);
        }
        box(wheel, "#iron", 5.6F, 6.5F, 6.5F, 10.4F, 9.5F, 9.5F);
    }

    /** A ring of rubber around it, and a pole at the back. */
    private void bumperCar() {
        BlockModelBuilder car = part("bumper_car", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("rubber", mcLoc("block/coal_block")).texture("seat", mcLoc("block/brown_wool"))
                .texture("light", mcLoc("block/yellow_wool"));
        largeBox(car, "#paint", -2, 4, -3, 18, 9, 4); // the front
        largeBox(car, "#paint", -2, 4, 4, 1, 9, 18);
        largeBox(car, "#paint", 15, 4, 4, 18, 9, 18);
        largeBox(car, "#paint", 1, 4, 14, 15, 11, 18);
        largeBox(car, "#paint", 1, 2, 4, 15, 4, 14);
        for (int i = car.getElementCount() - 1; i >= 0; i--) {
            car.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(car, "#rubber", -3, 1, -4, 19, 4, 19);
        box(car, "#seat", 3, 4, 8, 13, 5, 14);
        box(car, "#seat", 3, 5, 12, 13, 14, 14);
        box(car, "#rubber", 5, 8, 4, 11, 12, 5); // the steering wheel
        box(car, "#iron", 7.5F, 11, 16, 8.5F, 30, 17);
        box(car, "#light", 7, 30, 15.5F, 9, 32, 17.5F);
        largeBox(car, "#light", 1, 5, -3.5F, 4, 7.5F, -3);
        largeBox(car, "#light", 12, 5, -3.5F, 15, 7.5F, -3);
    }

    /** The wheels in its tracks are the car's. The blade is drawn 16 further ahead, where a model may not reach. */
    private void bulldozer() {
        BlockModelBuilder body = part("bulldozer_body", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block")).texture("seat", mcLoc("block/brown_wool"))
                .texture("light", mcLoc("block/yellow_wool"));
        largeBox(body, "#paint", 0, 6, -12, 16, 16, 8); // the engine
        largeBox(body, "#paint", 0, 5, 8, 16, 7, 26);
        largeBox(body, "#paint", 0, 7, 22, 16, 15, 26);
        largeBox(body, "#paint", -3, 30, 6, 19, 31.5F, 26); // the roof
        for (int i = body.getElementCount() - 1; i >= 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        for (int x : new int[] {-9, 17}) { // tracks: above and below the wheels, and around the ends
            largeBox(body, "#dark", x, 0, -13, x + 8, 1, 29);
            largeBox(body, "#dark", x, 11, -13, x + 8, 12, 29);
            largeBox(body, "#dark", x, 1, -15, x + 8, 11, -13);
            largeBox(body, "#dark", x, 1, 29, x + 8, 11, 31);
            largeBox(body, "#iron", x == -9 ? -3 : 17, 4, -12, x == -9 ? -1 : 19, 8, 28);
        }
        for (int x : new int[] {-2, 17}) { // the posts of the roof
            largeBox(body, "#iron", x, 12, 7, x + 1, 30, 8);
            largeBox(body, "#iron", x, 12, 24, x + 1, 30, 25);
        }
        box(body, "#seat", 4, 7, 11, 12, 8, 19);
        largeBox(body, "#seat", 4, 8, 18, 12, 19, 20);
        box(body, "#dark", 5, 16, 5, 11, 20, 6); // the wheel
        largeBox(body, "#iron", 3, 7.5F, -12.5F, 13, 14, -12); // the grille
        largeBox(body, "#dark", 11, 16, -6, 13, 25, -4); // the exhaust
        largeBox(body, "#light", 0, 27, 5.5F, 3, 30, 6);
        largeBox(body, "#light", 13, 27, 5.5F, 16, 30, 6);
        BlockModelBuilder blade = part("bulldozer_blade", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block"));
        largeBox(blade, "#paint", -13, 2, -5, 29, 13, -3);
        largeBox(blade, "#paint", -13, 11, -6.5F, 29, 14, -4.5F);
        for (int i = blade.getElementCount() - 1; i >= 0; i--) {
            blade.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(blade, "#iron", -13, 0, -6, 29, 2, -4); // its edge
        largeBox(blade, "#iron", -12, 5, -3, -10, 7, 22); // arms
        largeBox(blade, "#iron", 26, 5, -3, 28, 7, 22);
    }

    /** The wheels are the car's, and the deck goes up and down. */
    /** The bar ends on the hook, and each load goes on top of the one before. */
    private void trailer() {
        BlockModelBuilder body = part("trailer_body", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("floor", modLoc("block/treated_planks"));
        largeBox(body, "#paint", -1, 5, -5, 0, 13, 23);
        largeBox(body, "#paint", 16, 5, -5, 17, 13, 23);
        largeBox(body, "#paint", 0, 5, -5, 16, 13, -4);
        largeBox(body, "#paint", 0, 5, 22, 16, 13, 23);
        for (int i = body.getElementCount() - 1; i >= 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(body, "#floor", 0, 4, -4, 16, 6, 22);
        largeBox(body, "#iron", 7, 4, -16, 9, 6, -4); // the bar
        box(body, "#iron", 7, 0, -9, 9, 4, -7); // what it stands on
        largeBox(body, "#iron", 7, 4, 23, 9, 6, 25);
        BlockModelBuilder first = part("trailer_load_1", "wooden_crate"), second = part("trailer_load_2", "wooden_crate"), third = part("trailer_load_3", "wooden_crate");
        box(first, "#metal", 1, 6, -3, 12, 15, 8);
        largeBox(second, "#metal", 3, 6, 9, 15, 17, 21);
        box(third, "#metal", 2, 15, -2, 11, 23, 7);
    }

    /** The renderer draws the propeller in its ring. */
    private void hovercraft() {
        BlockModelBuilder body = part("hovercraft_body", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("seat", mcLoc("block/brown_wool")).texture("light", mcLoc("block/yellow_wool"));
        largeBox(body, "#paint", -6, 5, -13, 22, 8, 29);
        largeBox(body, "#paint", -4, 8, -11, 20, 11, -3); // the nose
        largeBox(body, "#paint", -6, 8, -3, -4, 11, 16);
        largeBox(body, "#paint", 20, 8, -3, 22, 11, 16);
        largeBox(body, "#paint", 1, 11, 27, 2, 28, 31); // two rudders
        largeBox(body, "#paint", 14, 11, 27, 15, 28, 31);
        for (int i = body.getElementCount() - 1; i >= 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(body, "#dark", -7, 0, -14, 23, 5, 30); // the skirt
        box(body, "#light", -3, 8.5F, -11.5F, 0, 10.5F, -11);
        box(body, "#light", 16, 8.5F, -11.5F, 19, 10.5F, -11);
        box(body, "#iron", -4, 11, -4, -3, 17, -3); // the windscreen's frame
        box(body, "#iron", 19, 11, -4, 20, 17, -3);
        largeBox(body, "#iron", -4, 17, -4, 20, 18, -3);
        for (int x : new int[] {-1, 9}) {
            box(body, "#seat", x, 8, 5, x + 8, 10, 13);
            box(body, "#seat", x, 10, 12, x + 8, 17, 14);
        }
        largeBox(body, "#iron", -4, 8, 22, -2, 30, 27); // the ring around the propeller
        largeBox(body, "#iron", 18, 8, 22, 20, 30, 27);
        largeBox(body, "#iron", -2, 28, 22, 18, 30, 27);
        largeBox(body, "#dark", 3, 8, 17, 13, 14, 23); // the engine
        largeBox(body, "#dark", 7, 14, 21, 9, 19, 23);
    }

    private BlockModelBuilder planeModel(String name) {
        return part(name, "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block")).texture("seat", mcLoc("block/brown_wool"))
                .texture("wood", modLoc("block/treated_planks")).texture("white", mcLoc("block/white_wool"));
    }

    /** An old one, open to the wind. The renderer adds the wheels, the lights and the cannon on its post. */
    private void fireEngine() {
        BlockModelBuilder body = planeModel("fire_engine_body").texture("gold", mcLoc("block/gold_block")).texture("light", mcLoc("block/yellow_wool")).texture("red", mcLoc("block/red_wool"));
        largeBox(body, "#paint", 1, 6, -14, 15, 14, -3); // the bonnet
        largeBox(body, "#paint", -1, 5, -3, 17, 7, 10);
        largeBox(body, "#paint", -1, 7, -3, 0, 12, 1);
        largeBox(body, "#paint", 16, 7, -3, 17, 12, 1);
        largeBox(body, "#paint", -1, 6, 10, 17, 20, 32); // the tank
        for (int x : new int[] {-3, 15}) {
            largeBox(body, "#paint", x, 10.5F, -13, x + 4, 12, -2); // mudguards
        }
        for (int i = body.getElementCount() - 1; i >= 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(body, "#dark", 0, 3, -14, 16, 6, 31);
        largeBox(body, "#gold", 3, 6.5F, -14.5F, 13, 13, -14); // the grille
        for (int x : new int[] {-2, 14}) {
            largeBox(body, "#light", x, 7, -14.8F, x + 4, 10, -13);
            largeBox(body, "#red", x, 7, 32, x + 4, 9, 32); // flat: there is no room behind it
        }
        largeBox(body, "#iron", -2, 3.5F, -16, 18, 5.5F, -14);
        largeBox(body, "#gold", 6.5F, 14, -11, 9.5F, 17, -8); // the bell
        largeBox(body, "#iron", -1, 12, -3, 0, 22, -2);
        largeBox(body, "#iron", 16, 12, -3, 17, 22, -2);
        largeBox(body, "#iron", -1, 22, -3, 17, 23, -2);
        for (int x : new int[] {1, 9}) {
            box(body, "#seat", x, 7, 1, x + 6, 9, 8);
            box(body, "#seat", x, 9, 7, x + 6, 18, 9);
        }
        box(body, "#dark", 2, 12, 1, 6, 16, 1.5F); // the steering wheel
        for (float x : new float[] {-1.5F, 17}) {
            largeBox(body, "#gold", x, 12, 10, x + 0.5F, 13, 32);
            for (int y : new int[] {15, 18}) { // a ladder on each side
                largeBox(body, "#white", x < 0 ? -2.5F : 17.5F, y, 10, x < 0 ? -1.5F : 18.5F, y + 1, 32);
            }
            for (int z = 12; z < 32; z += 4) {
                largeBox(body, "#white", x < 0 ? -2.3F : 17.7F, 16, z, x < 0 ? -1.7F : 18.3F, 18, z + 1);
            }
        }
        box(body, "#iron", 5, 20, 10.5F, 11, 22, 16); // what the cannon stands on
        largeBox(body, "#dark", 7, 22, 12.5F, 9, 28, 14.5F);
        largeBox(body, "#white", 3, 20, 20, 13, 24, 28); // the hose
        largeBox(body, "#dark", 2, 20, 23, 3, 25, 25);
        largeBox(body, "#dark", 13, 20, 23, 14, 25, 25);
        BlockModelBuilder cannon = planeModel("fire_engine_cannon").texture("gold", mcLoc("block/gold_block"));
        box(cannon, "#iron", 6.5F, 6.5F, 1, 9.5F, 9.5F, 11);
        box(cannon, "#gold", 6, 6, 0, 10, 10, 2);
        box(cannon, "#gold", 6, 6, 9, 10, 10, 11);
        BlockModelBuilder lamp = planeModel("fire_engine_lamp").texture("paint", mcLoc("block/white_wool"));
        box(lamp, "#paint", 7, 8, 7, 9, 10.5F, 9);
        for (int i = lamp.getElementCount() - 1; i >= 0; i--) {
            lamp.element(i).faces((side, face) -> face.tintindex(0));
        }
    }

    /** The renderer turns the rotor, a big one on top and a small one at the tail. */
    private void helicopter() {
        BlockModelBuilder body = planeModel("helicopter_body").texture("glass", mcLoc("block/glass"));
        largeBox(body, "#paint", 0, 3, -12, 16, 5, 13);
        largeBox(body, "#paint", 1, 5, -14, 15, 8, -10);
        largeBox(body, "#paint", 1, 5, 6, 15, 22, 14);
        largeBox(body, "#paint", 0, 22, -7, 16, 24, 13);
        largeBox(body, "#paint", 6, 13, 14, 10, 17, 32);
        largeBox(body, "#paint", 1, 14, 24, 15, 15, 28);
        for (int i = body.getElementCount() - 1; i >= 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(body, "#white", 7.5F, 17, 27, 8.5F, 24, 32); // the fin
        largeBox(body, "#white", 6.5F, 4, -14.2F, 9.5F, 7, -14); // the light
        largeBox(body, "#glass", 1, 8, -11.5F, 15, 22, -11);
        for (int x : new int[] {0, 15}) {
            largeBox(body, "#iron", x, 5, -12, x + 1, 24, -11);
            largeBox(body, "#iron", x, 5, 5, x + 1, 22, 6);
        }
        largeBox(body, "#iron", 1, 22, -12, 15, 24, -11);
        largeBox(body, "#glass", 1, 23, -11, 15, 23.5F, -7);
        largeBox(body, "#dark", 3, 8, -10, 13, 11, -8); // the instruments
        for (int x : new int[] {1, 9}) {
            box(body, "#seat", x, 5, 0, x + 6, 7, 5);
            box(body, "#seat", x, 7, 4, x + 6, 15, 6);
        }
        for (int x : new int[] {-2, 16}) {
            largeBox(body, "#iron", x, 0, -13, x + 2, 1.5F, 13); // the skids
            for (int z : new int[] {-7, 7}) {
                largeBox(body, "#iron", x < 0 ? -1.5F : 15, 1, z, x < 0 ? 1 : 17.5F, 4, z + 1);
            }
        }
        largeBox(body, "#dark", 4, 24, 0, 12, 26, 10); // the engine
        largeBox(body, "#iron", 7, 26, 2, 9, 28, 4);
        BlockModelBuilder rotor = planeModel("helicopter_rotor").texture("tip", mcLoc("block/yellow_wool"));
        box(rotor, "#iron", 6.5F, 7, 6.5F, 9.5F, 9.5F, 9.5F);
        largeBox(rotor, "#dark", -14, 8, 7, 30, 8.6F, 9);
        largeBox(rotor, "#dark", 7, 8.1F, -14, 9, 8.7F, 30);
        for (int end : new int[] {-16, 30}) {
            largeBox(rotor, "#tip", end, 8, 7, end + 2, 8.6F, 9);
            largeBox(rotor, "#tip", 7, 8.1F, end, 9, 8.7F, end + 2);
        }
    }

    /** The renderer draws the wings on both sides and the propeller. */
    private void biplane() {
        BlockModelBuilder body = planeModel("biplane_body");
        largeBox(body, "#paint", 2, 6, -12, 14, 9, 14);
        largeBox(body, "#paint", 2, 9, -12, 14, 16, -5); // before the seats
        largeBox(body, "#paint", 2, 9, -5, 3, 15, 14);
        largeBox(body, "#paint", 13, 9, -5, 14, 15, 14);
        largeBox(body, "#paint", 3, 9, 12, 13, 15, 14);
        largeBox(body, "#paint", 4, 7, 14, 12, 14, 23);
        largeBox(body, "#paint", 6, 9, 23, 10, 13, 32);
        largeBox(body, "#paint", -4, 12, 25, 20, 13, 32);
        for (int i = body.getElementCount() - 1; i >= 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(body, "#white", 7.5F, 13, 25, 8.5F, 23, 32); // the fin
        largeBox(body, "#dark", 3, 7, -15, 13, 16, -12); // the engine
        largeBox(body, "#iron", 6, 9.5F, -16, 10, 13.5F, -15);
        largeBox(body, "#iron", 4, 16, -6, 12, 19, -5.5F); // the windscreen
        for (int z : new int[] {0, 9}) {
            largeBox(body, "#seat", 4, 9, z - 4, 12, 10, z + 2);
            largeBox(body, "#seat", 4, 10, z + 1, 12, 16, z + 2);
        }
        for (int x : new int[] {0, 14}) {
            largeBox(body, "#dark", x, 0, -10, x + 2, 6, -4);
            largeBox(body, "#iron", x == 0 ? 2 : 13, 2.5F, -7.5F, x == 0 ? 3 : 14, 6, -6.5F);
        }
        largeBox(body, "#iron", 2, 2.5F, -7.5F, 14, 3.5F, -6.5F);
        largeBox(body, "#iron", 7.5F, 4, 29, 8.5F, 9, 30);
        BlockModelBuilder wings = planeModel("biplane_wings"); // from the middle of the plane at -10 to the tip
        largeBox(wings, "#paint", -10, 26, 2, 26, 27.5F, 14);
        largeBox(wings, "#paint", -4, 7, 2, 26, 8.5F, 14);
        for (int i = wings.getElementCount() - 1; i >= 0; i--) {
            wings.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(wings, "#white", 26, 26, 2, 32, 27.5F, 14);
        largeBox(wings, "#white", 26, 7, 2, 32, 8.5F, 14);
        for (int z : new int[] {3, 12}) {
            largeBox(wings, "#wood", 21, 8.5F, z, 22, 26, z + 1);
        }
        largeBox(wings, "#wood", -5, 15, 7.5F, -4, 26, 8.5F);
    }

    private void mower() {
        BlockModelBuilder lift = part("forklift_body", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("seat", mcLoc("block/brown_wool")).texture("light", mcLoc("block/yellow_wool"));
        largeBox(lift, "#paint", 0, 3, -8, 16, 7, 18);
        largeBox(lift, "#paint", 1, 7, 9, 15, 14, 20); // the engine, and a weight for the balance
        for (int i = lift.getElementCount() - 1; i >= 0; i--) {
            lift.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(lift, "#seat", 4, 7, 2, 12, 10, 9);
        largeBox(lift, "#seat", 4, 10, 8, 12, 17, 10);
        box(lift, "#dark", 7, 7, -5, 9, 14, -4); // the wheel
        box(lift, "#dark", 5, 14, -5, 11, 15, -1);
        for (int x : new int[] {1, 13}) {
            largeBox(lift, "#dark", x, 1, -11, x + 2, 30, -9); // the mast
            box(lift, "#light", x, 7, -8.5F, x + 2, 9, -8);
            largeBox(lift, "#dark", x, 14, 17, x + 1, 30, 18); // the roof
            largeBox(lift, "#dark", x, 29, -9, x + 2, 30, 18);
        }
        for (int z = -9; z < 18; z += 5) {
            largeBox(lift, "#dark", 3, 29, z, 13, 30, z + 1);
        }
        BlockModelBuilder fork = part("forklift_fork", "rocket_hull").texture("iron", mcLoc("block/iron_block"));
        // a block too far back, because models end at -16
        largeBox(fork, "#iron", 1, 1, 4, 15, 3, 5);
        largeBox(fork, "#iron", 1, 6, 4, 15, 8, 5);
        for (int x : new int[] {3, 11}) {
            largeBox(fork, "#iron", x, 1, 3.5F, x + 2, 9, 4.5F);
            largeBox(fork, "#iron", x, 1, -12, x + 2, 2, 4);
        }
        BlockModelBuilder body = part("mower_body", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("seat", mcLoc("block/brown_wool")).texture("light", mcLoc("block/yellow_wool"));
        largeBox(body, "#paint", 3, 6, -8, 13, 13, 3); // the engine
        for (int i = body.getElementCount() - 1; i >= 0; i--) {
            body.element(i).faces((side, face) -> face.tintindex(0));
        }
        box(body, "#iron", 5, 7, -8.5F, 11, 11, -8); // the grille
        box(body, "#light", 3.5F, 11, -8.5F, 5.5F, 12.5F, -8);
        box(body, "#light", 10.5F, 11, -8.5F, 12.5F, 12.5F, -8);
        largeBox(body, "#dark", 2, 6, 3, 14, 7, 18);
        box(body, "#dark", 7, 7, 3, 9, 14, 4); // the wheel
        box(body, "#dark", 5, 14, 2, 11, 15, 6);
        largeBox(body, "#seat", 4, 7, 11, 12, 10, 18);
        largeBox(body, "#seat", 4, 10, 17, 12, 17, 19);
        largeBox(body, "#dark", 0, 6, 20, 16, 16, 30); // what it has cut
        largeBox(body, "#iron", 0, 16, 19.5F, 16, 17, 30.5F);
        largeBox(body, "#iron", 6, 7, 18, 10, 9, 20);
        BlockModelBuilder deck = part("mower_deck", "rocket_hull").texture("paint", modLoc("block/car_paint")).texture("iron", mcLoc("block/iron_block"));
        largeBox(deck, "#paint", -6, 2, 1, 22, 5, 13);
        for (int i = deck.getElementCount() - 1; i >= 0; i--) {
            deck.element(i).faces((side, face) -> face.tintindex(0));
        }
        largeBox(deck, "#iron", -6.5F, 1, 0.5F, 22.5F, 2, 13.5F);
    }

    /** One box for each slice, in the order of the shapes in PizzaBlock. */
    private void pizza() {
        int[][] corners = {{1, 1}, {8, 1}, {8, 8}, {1, 8}};
        getVariantBuilder(ModBlocks.PIZZA.get()).forAllStates(state -> {
            int slices = state.getValue(PizzaBlock.SLICES);
            BlockModelBuilder model = part("pizza_" + slices, "pizza_side").texture("top", modLoc("block/pizza_top")).texture("side", modLoc("block/pizza_side")).texture("inside", modLoc("block/pizza_inside"));
            for (int i = 0; i < slices; i++) {
                int x = corners[i][0], z = corners[i][1];
                model.element().from(x, 0, z).to(x + 7, 2, z + 7).allFaces((face, builder) -> {
                    if (face.getAxis().isVertical()) {
                        builder.uvs(x, z, x + 7, z + 7).texture(face == Direction.UP ? "#top" : "#side");
                    } else {
                        boolean cut = switch (face) {
                            case WEST -> x == 8;
                            case EAST -> x == 1;
                            case NORTH -> z == 8;
                            default -> z == 1;
                        };
                        builder.uvs(0, 14, 7, 16).texture(cut ? "#inside" : "#side");
                    }
                }).end();
            }
            return ConfiguredModel.builder().modelFile(model).build();
        });
    }

    /** Two halves of cloth on a frame; its middle hangs above the player. */
    private void hangGlider() {
        hourglass();
        BlockModelBuilder chimes = chimesTop("wind_chimes"), whole = chimesTop("wind_chimes_whole"); // an item has no renderer
        simpleBlock(ModBlocks.WIND_CHIMES.get(), chimes);
        int[][] pipes = {{7, 10, 2}, {10, 9, 3}, {10, 6, 4}, {7, 5, 5}, {5, 6, 6}, {5, 9, 7}};
        for (int[] pipe : pipes) {
            chimesPipe(whole, pipe[0], pipe[2], pipe[1]);
        }
        chimesPipe(part("wind_chimes_pipe", "steel_block").texture("metal", mcLoc("block/copper_block")).texture("string", mcLoc("block/white_wool")), 7.5F, 2, 7.5F);
        BlockModelBuilder pogo = part("pogo_stick", "steel_block").texture("metal", mcLoc("block/iron_block")).texture("red", mcLoc("block/red_wool"));
        box(pogo, "#metal", 7, 5, 7, 9, 16, 9);
        box(pogo, "#red", 3, 14, 7, 7, 16, 9);
        box(pogo, "#red", 9, 14, 7, 13, 16, 9);
        box(pogo, "#red", 4, 5, 7, 7, 6, 11);
        box(pogo, "#red", 9, 5, 7, 12, 6, 11);
        BlockModelBuilder pogoFoot = part("pogo_stick_foot", "steel_block").texture("metal", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"));
        box(pogoFoot, "#metal", 7.5F, 2, 7.5F, 8.5F, 10, 8.5F);
        box(pogoFoot, "#dark", 7, 0, 7, 9, 2, 9);
        BlockModelBuilder glider = part("hang_glider", "hang_glider").texture("cloth", modLoc("block/hang_glider")).texture("wood", mcLoc("block/oak_planks"));
        for (int side = -1; side <= 1; side += 2) {
            int from = side < 0 ? -14 : 8;
            glider.element().from(from, 8, 0).to(from + 22, 8.5F, 16).rotation().angle(side < 0 ? 22.5F : -22.5F).axis(Direction.Axis.Z).origin(8, 8, 8).end()
                    .allFaces((face, builder) -> builder.uvs(0, 0, 16, face.getAxis().isVertical() ? 16 : 1).texture("#cloth")).end();
        }
        glider.element().from(7.5F, 7.5F, -1).to(8.5F, 8.5F, 17).allFaces((face, builder) -> builder.uvs(0, 0, 1, 16).texture("#wood")).end();
        for (int x = 4; x <= 11; x += 7) {
            glider.element().from(x, -4, 7.5F).to(x + 1, 7, 8.5F).allFaces((face, builder) -> builder.uvs(0, 0, 1, 11).texture("#wood")).end();
        }
        glider.element().from(3, -5, 7.5F).to(13, -4, 8.5F).allFaces((face, builder) -> builder.uvs(0, 0, 10, 1).texture("#wood")).end();
    }

    /** Facing north. The screen is in between two side walls and shines. */
    /** A box of glass on a chest with a flap; the renderer draws the claw and the prizes. */
    private void clawMachine() {
        BlockModelBuilder[] halves = new BlockModelBuilder[2];
        for (int i = 0; i < halves.length; i++) {
            halves[i] = part(i == 0 ? "claw_machine" : "claw_machine_upper", "machine_casing").renderType("cutout").texture("metal", mcLoc("block/purple_wool")).texture("gold", mcLoc("block/gold_block"))
                    .texture("glass", mcLoc("block/glass")).texture("white", mcLoc("block/white_wool")).texture("dark", mcLoc("block/coal_block")).texture("red", mcLoc("block/redstone_block")).texture("lamp", mcLoc("block/glowstone"));
            for (int corner = 0; corner < 4; corner++) {
                int x = corner % 2 * 15, z = corner / 2 * 15;
                box(halves[i], "#gold", x, i == 0 ? 14 : 0, z, x + 1, i == 0 ? 16 : 13, z + 1);
            }
        }
        BlockModelBuilder lower = halves[0], upper = halves[1];
        box(lower, "#metal", 0, 0, 1, 16, 13, 16);
        box(lower, "#gold", 0, 13, 0, 16, 14, 16);
        box(lower, "#white", 1, 14, 1, 15, 14.2F, 15);
        box(lower, "#gold", 1, 2, 0.5F, 7, 9, 1);
        box(lower, "#dark", 2, 3, 0.3F, 6, 8, 0.5F); // the flap that prizes come out of
        largeBox(lower, "#gold", 8, 9, -1.5F, 15, 10.5F, 1);
        largeBox(lower, "#red", 9, 10.5F, -1, 11, 11.5F, 0.8F);
        largeBox(lower, "#dark", 12.7F, 10.5F, -0.5F, 13.3F, 12.5F, 0);
        largeBox(lower, "#red", 12.3F, 12.5F, -0.9F, 13.7F, 13.9F, 0.4F);
        glass(lower, 14, 16);
        glass(upper, 0, 13);
        box(upper, "#metal", 0, 13, 0, 16, 16, 16);
        box(upper, "#lamp", 2, 12.7F, 2, 14, 13, 14);
        for (int bulb = 0; bulb < 4; bulb++) {
            largeBox(upper, "#lamp", 1.5F + 4 * bulb, 14, -0.4F, 2.5F + 4 * bulb, 15, 0);
        }
        horizontalBlock(ModBlocks.CLAW_MACHINE.get(), state -> TwoHigh.isUpper(state) ? upper : lower);
        BlockModelBuilder claw = part("claw_machine_claw", "machine_casing").texture("metal", mcLoc("block/iron_block"));
        box(claw, "#metal", 6.8F, 7.5F, 6.8F, 9.2F, 9.5F, 9.2F);
        BlockModelBuilder finger = part("claw_machine_finger", "machine_casing").texture("metal", mcLoc("block/iron_block"));
        box(finger, "#metal", 7.6F, 3.5F, 7.8F, 8.4F, 8, 8.4F);
        box(finger, "#metal", 7.6F, 3, 6.6F, 8.4F, 3.6F, 8.4F);
        box(part("claw_machine_rope", "machine_casing").texture("metal", mcLoc("block/coal_block")), "#metal", 7.8F, 0, 7.8F, 8.2F, 16, 8.2F);
        box(part("claw_machine_rail", "machine_casing").texture("metal", mcLoc("block/iron_block")), "#metal", 1, 7.5F, 7.5F, 15, 8.5F, 8.5F);
    }

    /** Four thin panes between the corners. */
    private static void glass(BlockModelBuilder model, float from, float to) {
        box(model, "#glass", 1, from, 0.4F, 15, to, 0.6F);
        box(model, "#glass", 1, from, 15.4F, 15, to, 15.6F);
        box(model, "#glass", 0.4F, from, 1, 0.6F, to, 15);
        box(model, "#glass", 15.4F, from, 1, 15.6F, to, 15);
    }

    private void arcadeMachine() {
        BlockModelBuilder lower = part("arcade_machine", "arcade_side").texture("front", modLoc("block/arcade_front")).texture("deck", modLoc("block/arcade_deck")).texture("red", mcLoc("block/redstone_block")).texture("dark", mcLoc("block/coal_block"));
        lower.element().from(0, 0, 3).to(16, 16, 16).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).texture(face == Direction.NORTH ? "#front" : "#metal")).end();
        lower.element().from(0, 11, 0).to(16, 14, 3).allFaces((face, builder) -> builder.texture(face == Direction.UP ? "#deck" : "#metal")).end();
        box(lower, "#dark", 4, 14, 1, 5, 16, 2);
        box(lower, "#red", 3.5F, 16, 0.5F, 5.5F, 18, 2.5F);
        BlockModelBuilder upper = part("arcade_machine_upper", "arcade_side").texture("screen", modLoc("block/arcade_screen")).texture("sign", modLoc("block/arcade_sign"));
        box(upper, "#metal", 0, 0, 7, 16, 16, 16);
        box(upper, "#metal", 0, 0, 3, 1, 16, 7);
        box(upper, "#metal", 15, 0, 3, 16, 16, 7);
        upper.element().from(1, 0, 6.9F).to(15, 12, 7).shade(false).face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#screen").emissivity(15, 15).end().end();
        upper.element().from(0, 12, 2).to(16, 16, 7).allFaces((face, builder) -> builder.texture(face == Direction.NORTH ? "#sign" : "#metal")).end();
        upper.element().from(0, 12, 1.9F).to(16, 16, 2).shade(false).face(Direction.NORTH).uvs(0, 0, 16, 4).texture("#sign").emissivity(15, 15).end().end();
        horizontalBlock(ModBlocks.ARCADE_MACHINE.get(), state -> TwoHigh.isUpper(state) ? upper : lower);
    }

    private BlockModelBuilder cloth(String name, String texture) {
        return models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#cloth").texture("cloth", texture);
    }

    /** A pad along each edge that isn't shared with another one, and a leg in each corner between two of those. */
    /** The renderer draws the pins and the ball. */
    private void games() {
        BlockModelBuilder board = part("dart_board", "dart_board_side").texture("front", modLoc("block/dart_board"));
        board.element().from(1, 1, 14).to(15, 15, 16).allFaces((face, builder) -> builder.texture(face == Direction.NORTH ? "#front" : "#metal")).end();
        directional(ModBlocks.DART_BOARD.get(), board);
        BlockModelBuilder mat = part("bowling_pins", "treated_planks");
        box(mat, "#metal", 0, 0, 0, 16, 0.5F, 16);
        horizontalBlock(ModBlocks.BOWLING_PINS.get(), state -> mat);
        pin(models().withExistingParent("bowling_pin", mcLoc("block/block")), 8, 8);
        BlockModelBuilder item = part("bowling_pins_item", "treated_planks");
        box(item, "#metal", 0, 0, 0, 16, 0.5F, 16);
        for (int row = 0; row < BowlingPinsBlockEntity.ROWS; row++) {
            for (int pin = 0; pin <= row; pin++) {
                pin(item, 8 + (float) BowlingPinsBlockEntity.across(row, pin) * 16, (float) BowlingPinsBlockEntity.deep(row) * 16);
            }
        }
        BlockModelBuilder ball = part("bowling_ball", "bowling_ball");
        box(ball, "#metal", 4, 5, 5, 12, 11, 11);
        box(ball, "#metal", 5, 4, 5, 11, 12, 11);
        box(ball, "#metal", 5, 5, 4, 11, 11, 12);
    }

    /** A green, and one with a cup and a flag. */
    private void golf() {
        simpleBlockWithItem(ModBlocks.GOLF_GREEN.get(), models().cubeBottomTop("golf_green", mcLoc("block/dirt"), mcLoc("block/dirt"), modLoc("block/golf_green")));
        ModelFile hole = golfHole("golf_hole", 32), item = golfHole("golf_hole_item", 28);
        getVariantBuilder(ModBlocks.GOLF_HOLE.get()).partialState().setModels(new ConfiguredModel(hole));
        BlockModelBuilder ball = part("golf_ball", "golf_cup").texture("metal", mcLoc("block/white_wool"));
        box(ball, "#metal", 6.8F, 6.4F, 6.8F, 9.2F, 9.6F, 9.2F);
        box(ball, "#metal", 6.4F, 6.8F, 6.8F, 9.6F, 9.2F, 9.2F);
        box(ball, "#metal", 6.8F, 6.8F, 6.4F, 9.2F, 9.2F, 9.6F);
        tint(ball);
    }

    /** With a flag that ends here. */
    private BlockModelBuilder golfHole(String name, float top) {
        BlockModelBuilder hole = part(name, "golf_green").ao(false).texture("dirt", mcLoc("block/dirt")).texture("cup", modLoc("block/golf_cup")).texture("pole", mcLoc("block/iron_block")).texture("flag", mcLoc("block/white_wool"));
        hole.element().from(0, 0, 0).to(16, 8, 16).allFaces((face, builder) -> builder.texture(face == Direction.UP ? "#cup" : "#dirt")).end();
        for (int[] side : new int[][] {{0, 0, 16, 4}, {0, 12, 16, 16}, {0, 4, 4, 12}, {12, 4, 16, 12}}) {
            hole.element().from(side[0], 8, side[1]).to(side[2], 16, side[3]).allFaces((face, builder) -> {
                boolean outside = switch (face) {
                    case NORTH -> side[1] == 0;
                    case SOUTH -> side[3] == 16;
                    case WEST -> side[0] == 0;
                    case EAST -> side[2] == 16;
                    default -> false;
                };
                builder.texture(face == Direction.UP ? "#metal" : outside || face == Direction.DOWN ? "#dirt" : "#cup");
                if (face.getAxis().isHorizontal() && !outside) {
                    builder.uvs(0, 0, 8, 8);
                }
            }).end();
        }
        largeBox(hole, "#pole", 7.5F, 8, 7.5F, 8.5F, top, 8.5F);
        hole.element().from(8.5F, top - 6, 7.8F).to(15.5F, top, 8.2F).allFaces((face, builder) -> builder.uvs(0, 0, 7, 6).texture("#flag").tintindex(0)).end();
        return hole;
    }

    /** Standing here, 9 pixels high. */
    private void pin(BlockModelBuilder model, float x, float z) {
        model.texture("white", mcLoc("block/white_wool")).texture("red", mcLoc("block/red_wool")).texture("particle", "#white");
        box(model, "#white", x - 1.25F, 0, z - 1.25F, x + 1.25F, 5, z + 1.25F);
        box(model, "#red", x - 0.75F, 5, z - 0.75F, x + 0.75F, 6.5F, z + 0.75F);
        box(model, "#white", x - 1, 6.5F, z - 1, x + 1, 9, z + 1);
    }

    private void trampoline() {
        BlockModelBuilder mat = part("trampoline_mat", "trampoline_mat"), pad = cloth("trampoline_pad", RTTC.MODID + ":block/trampoline_pad"), leg = part("trampoline_leg", "machine_casing");
        BlockModelBuilder all = cloth("trampoline", RTTC.MODID + ":block/trampoline_pad");
        box(mat, "#metal", 0, 7, 0, 16, 8, 16);
        box(pad, "#cloth", 0, 6, 0, 16, 8.5F, 2);
        tint(pad);
        box(leg, "#metal", 0, 0, 0, 2, 6, 2);
        box(all, "#cloth", 0, 6, 0, 16, 8.5F, 2);
        box(all, "#cloth", 0, 6, 14, 16, 8.5F, 16);
        box(all, "#cloth", 0, 6, 2, 2, 8.5F, 14);
        box(all, "#cloth", 14, 6, 2, 16, 8.5F, 14);
        tint(all);
        all.texture("mat", modLoc("block/trampoline_mat")).texture("leg", modLoc("block/machine_casing"));
        box(all, "#mat", 2, 7, 2, 14, 8, 14);
        for (int corner = 0; corner < 4; corner++) {
            int x = corner % 2 * 14, z = corner / 2 * 14;
            box(all, "#leg", x, 0, z, x + 2, 6, z + 2);
        }
        MultiPartBlockStateBuilder block = getMultipartBuilder(ModBlocks.TRAMPOLINE.get()).part().modelFile(mat).addModel().end();
        Direction[] sides = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (int i = 0; i < sides.length; i++) {
            BooleanProperty side = PipeBlock.PROPERTY_BY_DIRECTION.get(sides[i]), before = PipeBlock.PROPERTY_BY_DIRECTION.get(sides[(i + 3) % 4]);
            block.part().modelFile(pad).rotationY(90 * i).addModel().condition(side, false).end();
            block.part().modelFile(leg).rotationY(90 * i).addModel().condition(side, false).condition(before, false).end();
        }
    }

    /** The head is in the north. */
    private void sleepingBag() {
        BlockModelBuilder foot = cloth("sleeping_bag_foot", "minecraft:block/green_wool"), head = cloth("sleeping_bag_head", "minecraft:block/green_wool").texture("pillow", mcLoc("block/white_wool"));
        box(foot, "#cloth", 1, 0, 0, 15, 3, 15);
        box(head, "#cloth", 1, 0, 9, 15, 3, 16);
        box(head, "#cloth", 1, 0, 1, 15, 1, 9);
        box(head, "#pillow", 3, 1, 2, 13, 3, 8);
        box(head, "#pillow", 1, 3, 9, 15, 3.5F, 11); // turned down
        getVariantBuilder(ModBlocks.SLEEPING_BAG.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(state.getValue(BedBlock.PART) == BedPart.HEAD ? head : foot)
                .rotationY(((int) state.getValue(BedBlock.FACING).toYRot() + 180) % 360).build(), BedBlock.OCCUPIED);
    }

    /** Striped, and lower in the middle. The head is in the north. */
    private void hammock() {
        BlockModelBuilder foot = hammockHalf("hammock_foot", false), head = hammockHalf("hammock_head", true);
        box(head, "#white", 3, 8, 4.5F, 13, 9.5F, 8);
        getVariantBuilder(ModBlocks.HAMMOCK.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(state.getValue(BedBlock.PART) == BedPart.HEAD ? head : foot)
                .rotationY(((int) state.getValue(BedBlock.FACING).toYRot() + 180) % 360).build(), BedBlock.OCCUPIED);
    }

    private BlockModelBuilder hammockHalf(String name, boolean north) {
        BlockModelBuilder model = cloth(name, "minecraft:block/red_wool").texture("white", mcLoc("block/white_wool")).texture("wood", mcLoc("block/oak_log")).texture("rope", mcLoc("block/hay_block_side"));
        float[][] pieces = {{3, 5, 8}, {5, 9, 7}, {9, 16, 6}}; // from the end to the middle: from, to, height
        for (float[] piece : pieces) {
            for (int stripe = 0; stripe < 7; stripe++) {
                hammockBox(model, stripe % 2 == 0 ? "#cloth" : "#white", 1 + 2 * stripe, piece[2] - 1, piece[0], 3 + 2 * stripe, piece[2], piece[1], north);
            }
        }
        hammockBox(model, "#wood", 0.5F, 7, 2.5F, 15.5F, 8.5F, 3.5F, north);
        hammockBox(model, "#wood", 7, 0, 0, 9, 12, 1.5F, north);
        hammockBox(model, "#wood", 3, 0, 0, 13, 1, 2, north);
        for (int side : new int[] {-1, 1}) {
            hammockBox(model, "#rope", 8 + side * 3 - 3.5F, 8.5F, 2, 8 + side * 3 + 3.5F, 9, 2.5F, north);
        }
        hammockBox(model, "#rope", 7.5F, 8.5F, 1.5F, 8.5F, 10.5F, 2.5F, north);
        return model;
    }

    /** Its end is in the north or in the south. */
    private static void hammockBox(BlockModelBuilder model, String texture, float x1, float y1, float z1, float x2, float y2, float z2, boolean north) {
        box(model, texture, x1, y1, north ? z1 : 16 - z2, x2, y2, north ? z2 : 16 - z1);
    }

    /** Whoever sits on it looks north. */
    private void sofa() {
        BlockModelBuilder seat = sofaSeat("sofa_seat"), left = cloth("sofa_left", "minecraft:block/white_wool"), right = cloth("sofa_right", "minecraft:block/white_wool"), all = sofaSeat("sofa");
        box(left, "#cloth", 0, 2, 0, 2, 11, 12);
        box(right, "#cloth", 14, 2, 0, 16, 11, 12);
        box(all, "#cloth", 0, 2, 0, 2, 11, 12);
        box(all, "#cloth", 14, 2, 0, 16, 11, 12);
        Stream.of(seat, left, right, all).forEach(ModBlockStateProvider::tint);
        for (BlockModelBuilder model : List.of(seat, all)) {
            model.texture("wood", mcLoc("block/oak_planks"));
            box(model, "#wood", 1, 0, 1, 15, 2, 15);
        }
        MultiPartBlockStateBuilder block = getMultipartBuilder(ModBlocks.SOFA.get());
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            int turn = ((int) facing.toYRot() + 180) % 360;
            block.part().modelFile(seat).rotationY(turn).addModel().condition(SofaBlock.FACING, facing).end();
            block.part().modelFile(left).rotationY(turn).addModel().condition(SofaBlock.FACING, facing).condition(SofaBlock.LEFT, true).end();
            block.part().modelFile(right).rotationY(turn).addModel().condition(SofaBlock.FACING, facing).condition(SofaBlock.RIGHT, true).end();
        }
    }

    private BlockModelBuilder sofaSeat(String name) {
        BlockModelBuilder seat = cloth(name, "minecraft:block/white_wool");
        box(seat, "#cloth", 0, 2, 0, 16, 5, 12);
        box(seat, "#cloth", 0.5F, 5, 0.5F, 15.5F, 8, 12); // the cushion
        box(seat, "#cloth", 0, 2, 12, 16, 16, 16);
        return seat;
    }

    /** The emitters point with their top, and what they lay is only light. */
    private void lights() {
        for (Block emitter : List.of(ModBlocks.LIGHT_BRIDGE.get(), ModBlocks.AIR_CURTAIN.get())) {
            String name = BuiltInRegistries.BLOCK.getKey(emitter).getPath();
            ModelFile off = models().cubeBottomTop(name, modLoc("block/light_emitter_side"), modLoc("block/machine_casing"), modLoc("block/" + name));
            ModelFile on = models().cubeBottomTop(name + "_on", modLoc("block/light_emitter_side"), modLoc("block/machine_casing"), modLoc("block/" + name + "_on"));
            directionalBlock(emitter, state -> state.getValue(LightEmitterBlock.LIT) ? on : off);
        }
        ModelFile curtain = models().cubeAll("air_curtain_light", modLoc("block/air_curtain_light")).renderType("translucent");
        simpleBlock(ModBlocks.CURTAIN_LIGHT.get(), curtain);
        BlockModelBuilder plate = models().getBuilder("light_bridge_light").renderType("translucent").texture("light", modLoc("block/light_bridge_light")).texture("particle", "#light");
        plate.element().from(0, 14, 0).to(16, 16, 16).allFaces((face, builder) -> builder.uvs(0, 0, 16, face.getAxis().isVertical() ? 16 : 2).texture("#light").cullface(face == Direction.DOWN ? null : face)).end();
        getVariantBuilder(ModBlocks.BRIDGE_LIGHT.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(plate).rotationY(((int) state.getValue(LightBlock.FACING).toYRot() + 180) % 360).build(), LightBlock.DISTANCE);
    }

    private void laserProjector() {
        BlockModelBuilder model = part("laser_projector", "machine_casing").renderType("cutout").texture("front", modLoc("block/laser_projector")).texture("lens", modLoc("block/laser_projector_lens"));
        model.element().from(0, 0, 0).to(16, 16, 16).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).texture(face == Direction.NORTH ? "#front" : "#metal").cullface(face)).end();
        model.element().from(0, 0, 0).to(16, 16, 16).face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#lens").tintindex(0).cullface(Direction.NORTH).end().end();
        directional(ModBlocks.LASER_PROJECTOR.get(), state -> model, LaserProjectorBlock.COLOUR, LaserProjectorBlock.POWERED);
    }

    private void timber() {
        ModBlocks.TIMBER.forEach((timber, parts) -> {
            ResourceLocation planks = modLoc("block/" + timber.id + "_planks"), bark = modLoc("block/" + timber.id + "_log"), stripped = modLoc("block/stripped_" + timber.id + "_log"), door = modLoc("block/" + timber.id + "_door");
            logBlock(parts.log().get());
            logBlock(parts.strippedLog().get());
            axisBlock(parts.wood().get(), bark, bark);
            axisBlock(parts.strippedWood().get(), stripped, stripped);
            simpleBlock(parts.planks().get());
            stairsBlock(parts.stairs().get(), planks);
            slabBlock(parts.slab().get(), planks, planks);
            fenceBlock(parts.fence().get(), planks);
            fenceGateBlock(parts.gate().get(), planks);
            doorBlockWithRenderType(parts.door().get(), door.withSuffix("_bottom"), door.withSuffix("_top"), "cutout");
            trapdoorBlockWithRenderType(parts.trapdoor().get(), modLoc("block/" + timber.id + "_trapdoor"), true, "cutout");
            pressurePlateBlock(parts.plate().get(), planks);
            buttonBlock(parts.button().get(), planks);
        });
        simpleBlock(ModBlocks.MAPLE_LEAVES.get(), models().cubeAll("maple_leaves", modLoc("block/maple_leaves")).renderType("cutout_mipped"));
        simpleBlock(ModBlocks.MAPLE_SAPLING.get(), models().cross("maple_sapling", modLoc("block/maple_sapling")).renderType("cutout"));
        BlockModelBuilder[] taps = new BlockModelBuilder[TreeTapBlock.FULL + 1];
        for (int syrup = 0; syrup < taps.length; syrup++) { // a pail under a spout
            BlockModelBuilder tap = models().withExistingParent("tree_tap" + (syrup == 0 ? "" : "_" + syrup), mcLoc("block/block")).texture("particle", "#metal").texture("metal", modLoc("block/tree_tap")).texture("syrup", modLoc("block/maple_syrup"));
            box(tap, "#metal", 7, 11, 11, 9, 13, 16);
            box(tap, "#metal", 5, 2, 9, 11, 3, 15);
            box(tap, "#metal", 5, 3, 9, 11, 9, 10);
            box(tap, "#metal", 5, 3, 14, 11, 9, 15);
            box(tap, "#metal", 5, 3, 10, 6, 9, 14);
            box(tap, "#metal", 10, 3, 10, 11, 9, 14);
            if (syrup > 0) {
                box(tap, "#syrup", 6, 3, 10, 10, 2 + 2 * syrup, 14);
            }
            taps[syrup] = tap;
        }
        directional(ModBlocks.TREE_TAP.get(), state -> taps[state.getValue(TreeTapBlock.SYRUP)]);
    }

    private void discoFloor() {
        ConfiguredModel[] tiles = IntStream.range(0, 4).mapToObj(i -> new ConfiguredModel(models().cubeAll("disco_floor_" + i, modLoc("block/disco_floor_" + i)))).toArray(ConfiguredModel[]::new);
        ModelFile dark = models().cubeAll("disco_floor", modLoc("block/disco_floor"));
        getVariantBuilder(ModBlocks.DISCO_FLOOR.get()).partialState().with(DiscoFloorBlock.LIT, true).setModels(tiles).partialState().with(DiscoFloorBlock.LIT, false).setModels(new ConfiguredModel(dark));
    }

    /** With a band in its colour around it. */
    private void dyedBlock(DeferredBlock<? extends Block> block, String side, String top) {
        String name = block.getId().getPath();
        BlockModelBuilder model = part(name, top).renderType("cutout").texture("side", modLoc("block/" + side)).texture("band", modLoc("block/" + name + "_band"));
        model.element().from(0, 0, 0).to(16, 16, 16).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).texture(face.getAxis().isVertical() ? "#metal" : "#side").cullface(face)).end();
        ModelBuilder<BlockModelBuilder>.ElementBuilder band = model.element().from(0, 0, 0).to(16, 16, 16);
        Direction.Plane.HORIZONTAL.forEach(face -> band.face(face).uvs(0, 0, 16, 16).texture("#band").tintindex(0).cullface(face).end());
        simpleBlock(block.get(), model);
    }

    private void auraBlock(DeferredBlock<AuraBlock> machine) {
        String name = machine.getId().getPath();
        ModelFile off = models().cubeBottomTop(name, modLoc("block/" + name), modLoc("block/machine_casing"), modLoc("block/life_support_top"));
        ModelFile on = models().cubeBottomTop(name + "_on", modLoc("block/" + name + "_on"), modLoc("block/machine_casing"), modLoc("block/life_support_top"));
        getVariantBuilder(machine.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(AuraBlock.LIT) ? on : off).build());
    }

    private void returnCapsule() {
        BlockModelBuilder capsule = part("return_capsule", "rocket_hull").texture("hull", modLoc("block/rocket_hull")).texture("red", modLoc("block/rocket_red")).texture("dark", modLoc("block/machine_casing")).texture("glass", mcLoc("block/light_blue_concrete"));
        for (int x = 1; x <= 12; x += 11) {
            for (int z = 1; z <= 12; z += 11) { // legs
                largeBox(capsule, "#dark", x, 0, z, x + 3, 3, z + 3);
            }
        }
        largeBox(capsule, "#hull", 1, 2, 1, 15, 9, 15);
        largeBox(capsule, "#hull", 3, 9, 3, 13, 13, 13);
        largeBox(capsule, "#red", 5, 13, 5, 11, 16, 11);
        for (int side = 0; side <= 1; side++) { // windows
            largeBox(capsule, "#glass", 5, 4, side == 0 ? 0.75F : 15, 11, 8, side == 0 ? 1 : 15.25F);
            largeBox(capsule, "#glass", side == 0 ? 0.75F : 15, 4, 5, side == 0 ? 1 : 15.25F, 8, 11);
        }
        simpleBlock(ModBlocks.RETURN_CAPSULE.get(), capsule);
    }

    /** The screens stay upright, wherever its front is. */
    private void inverter() {
        ResourceLocation casing = modLoc("block/machine_casing"), screen = modLoc("block/inverter"), front = modLoc("block/power_terminal");
        ModelFile side = models().cube("inverter", casing, casing, front, screen, screen, screen).texture("particle", casing);
        ModelFile up = models().cube("inverter_up", casing, front, screen, screen, screen, screen).texture("particle", casing);
        ModelFile down = models().cube("inverter_down", front, casing, screen, screen, screen, screen).texture("particle", casing);
        getVariantBuilder(ModBlocks.INVERTER.get()).forAllStates(state -> {
            Direction facing = state.getValue(InverterBlock.FACING);
            return ConfiguredModel.builder().modelFile(facing == Direction.UP ? up : facing == Direction.DOWN ? down : side)
                    .rotationY(facing.getAxis().isVertical() ? 0 : ((int) facing.toYRot() + 180) % 360).build();
        });
    }

    /** A bell of three ceramic rings around a piece of cable. */
    private void powerPole() {
        BlockModelBuilder model = part("power_pole", "machine_casing").texture("ceramic", mcLoc("block/brown_terracotta")).texture("iron", mcLoc("block/iron_block"));
        box(model, "#metal", 5, 5, 5, 11, 9, 11);
        for (int ring = 0; ring < 3; ring++) {
            box(model, "#ceramic", 3 + ring, 9 + 2 * ring, 3 + ring, 13 - ring, 10 + 2 * ring, 13 - ring);
        }
        box(model, "#ceramic", 6, 9, 6, 10, 14, 10);
        box(model, "#iron", 7, 14, 7, 9, 16, 9);
        arms(getMultipartBuilder(ModBlocks.POWER_POLE.get()).part().modelFile(model).addModel().end(), models().getExistingFile(modLoc("block/insulated_copper_cable_arm")));
        box(part("power_wire", "copper_cable"), "#metal", 7, 0, 7, 9, 16, 9);
        box(part("aluminium_wire", "aluminium_block"), "#metal", 7, 0, 7, 9, 16, 9);
    }

    private static void arms(MultiPartBlockStateBuilder cable, ModelFile arm) {
        for (Direction side : Direction.values()) {
            int x = side == Direction.UP ? 270 : side == Direction.DOWN ? 90 : 0, y = side.getAxis().isVertical() ? 0 : ((int) side.toYRot() + 180) % 360;
            cable.part().modelFile(arm).rotationX(x).rotationY(y).addModel().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(side), true).end();
        }
    }

    /** With a sleeve, which the renderer puts into the gap in front of a chest. */
    private BlockModelBuilder itemPipeArm(String texture) {
        pipeSides(pipeModel(texture + "_sleeve", modLoc("block/" + texture)), 14, 16);
        return pipeArm(texture);
    }

    private BlockModelBuilder pipeArm(String texture) {
        BlockModelBuilder arm = pipeModel(texture + "_arm", modLoc("block/" + texture));
        pipeSides(arm, 0, 4);
        return arm;
    }

    private void actuator() {
        BlockModelBuilder body = actuatorBody("mechanical_actuator");
        collar(models().withExistingParent("mechanical_actuator_collar", mcLoc("block/block")).texture("particle", mcLoc("block/iron_block")));
        collar(actuatorBody("mechanical_actuator_item"));
        directional(ModBlocks.ACTUATOR.get(), body);
    }

    private void straightRail(Block block, String name) {
        straightRail(block, state -> name, state -> railModel(name, "", "rail_flat"));
    }

    private ModelFile railModel(String name, String suffix, String parent) {
        return models().withExistingParent(name + suffix, mcLoc("block/" + parent)).texture("rail", modLoc("block/" + name)).renderType("cutout");
    }

    /** names: of the texture, and of its models. */
    private void straightRail(Block block, Function<BlockState, String> names, Function<BlockState, ModelFile> flat) {
        getVariantBuilder(block).forAllStatesExcept(state -> {
            RailShape shape = state.getValue(StraightRailBlock.SHAPE);
            String name = names.apply(state);
            boolean alongX = shape == RailShape.EAST_WEST || shape == RailShape.ASCENDING_EAST || shape == RailShape.ASCENDING_WEST;
            boolean up = shape == RailShape.ASCENDING_NORTH || shape == RailShape.ASCENDING_EAST;
            ModelFile model = !shape.isAscending() ? flat.apply(state) : railModel(name, up ? "_raised_ne" : "_raised_sw", up ? "template_rail_raised_ne" : "template_rail_raised_sw");
            return ConfiguredModel.builder().modelFile(model).rotationY(alongX ? 90 : 0).build();
        }, StraightRailBlock.WATERLOGGED);
    }

    /** A closed cart of bronze, as long as vanilla's, with its boiler inside. Its front is north. The driver looks out of the hatch behind. */
    private void locomotive() {
        BlockModelBuilder model = part("locomotive", "bronze_casing").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("gold", mcLoc("block/gold_block"));
        cartFrame(model);
        largeBox(model, "#dark", 5, 12, 0, 11, 17, 6); // the chimney
        largeBox(model, "#metal", 4, 16, 0, 12, 18, 7);
        largeBox(model, "#dark", 6, 18, 2, 10, 18.1F, 5);
        largeBox(model, "#gold", 7, 12, 8, 9, 15, 10); // the whistle
        largeBox(model, "#gold", 6, 7, -3, 10, 11, -2); // the lamp
        largeBox(model, "#dark", 4, 12, 11, 12, 12.1F, 16); // the hatch
        cartBody(part("locomotive_body", "bronze_casing"));
        paintedCart("locomotive_painted", "bronze_casing");
    }

    /** Wheels and buffers, for a body from {@link #cartBody}. */
    private static void cartFrame(BlockModelBuilder model) {
        largeBox(model, "#dark", 2, 1, -1, 14, 3, 17);
        for (int z : new int[] {0, 11}) {
            box(model, "#iron", 1, 0, z, 3, 4, z + 5);
            box(model, "#iron", 13, 0, z, 15, 4, z + 5);
        }
        for (int x : new int[] {2, 11}) {
            largeBox(model, "#iron", x, 4, -3, x + 3, 6, -2);
            largeBox(model, "#iron", x, 4, 18, x + 3, 6, 19);
        }
    }

    /** As long and as wide as vanilla's minecart, but closed: a tub in two plates with a thick edge and a lid. */
    private static void cartBody(BlockModelBuilder model) {
        for (int z : new int[] {-2, 8}) {
            largeBox(model, "#metal", 0.5F, 3, z, 15.5F, 10, z + 10);
            largeBox(model, "#metal", 0, 9, z == 8 ? 8 : -2.5F, 16, 11, z == 8 ? 18.5F : 8);
            largeBox(model, "#metal", 1.5F, 11, z == 8 ? 8 : -1, 14.5F, 12, z == 8 ? 17 : 8);
        }
    }

    /** The same out of plain metal, for a colour. */
    private void paintedCart(String name, String particle) {
        BlockModelBuilder painted = part(name, particle).texture("metal", mcLoc("block/iron_block"));
        cartBody(painted);
        tint(painted);
    }

    private static void tint(BlockModelBuilder painted) {
        for (int i = 0; i < painted.getElementCount(); i++) {
            painted.element(i).faces((side, face) -> face.tintindex(0));
        }
    }

    /** The same cart with its engine on top. */
    private void dieselLocomotive() {
        BlockModelBuilder model = part("diesel_locomotive", "machine_casing").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("grille", modLoc("block/diesel_grille")).texture("gold", mcLoc("block/gold_block"));
        cartFrame(model);
        largeBox(model, "#grille", 4, 4, -2.1F, 12, 9, -2);
        largeBox(model, "#metal", 3, 12, 0, 13, 15, 10); // the engine
        largeBox(model, "#grille", 2.9F, 12.5F, 1, 13.1F, 14.5F, 9);
        largeBox(model, "#dark", 4, 15, 6, 6, 18, 8);
        largeBox(model, "#dark", 10, 15, 6, 12, 18, 8);
        largeBox(model, "#gold", 7, 12.5F, -0.5F, 9, 14.5F, 0);
        largeBox(model, "#dark", 4, 12, 11, 12, 12.1F, 16);
        cartBody(part("diesel_locomotive_body", "diesel_paint"));
        paintedCart("diesel_locomotive_painted", "machine_casing");
    }

    private void passengerCarriage() {
        carriage("passenger_carriage");
        BlockModelBuilder dining = carriage("dining_car").texture("cloth", mcLoc("block/white_wool")).texture("stripe", mcLoc("block/red_wool")).texture("food", mcLoc("block/hay_block_side"));
        largeBox(dining, "#cloth", 1.5F, 8.5F, -2.5F, 14.5F, 9, 2.5F); // a laid table in front
        largeBox(dining, "#wood", 7, 4, -1, 9, 8.5F, 1);
        for (int x : new int[] {3, 10}) {
            largeBox(dining, "#iron", x, 9, -1.5F, x + 3, 9.3F, 1.5F);
            largeBox(dining, "#food", x + 0.5F, 9.3F, -1, x + 2.5F, 10.3F, 1);
        }
        for (int stripe = 0; stripe < 8; stripe++) { // an awning at each side
            for (float x : new float[] {-1.3F, 16.3F}) {
                largeBox(dining, stripe % 2 == 0 ? "#stripe" : "#cloth", x, 27, -5 + 3.25F * stripe, x + 1, 30, -1.75F + 3.25F * stripe);
            }
        }
        largeBox(dining, "#dark", 11, 31, 14, 13, 32, 16); // the chimney of the galley
    }

    /** An open one: two benches that look to the front, and a roof on four posts. */
    private BlockModelBuilder carriage(String name) {
        BlockModelBuilder model = part(name, "carriage_paint").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("gold", mcLoc("block/gold_block")).texture("wood", mcLoc("block/oak_planks"));
        cartFrame(model);
        largeBox(model, "#wood", 0.5F, 3, -3.5F, 15.5F, 4, 8);
        largeBox(model, "#wood", 0.5F, 3, 8, 15.5F, 4, 19.5F);
        for (int z : new int[] {4, 13}) {
            largeBox(model, "#wood", 1, 7, z, 15, 8, z + 5);
            largeBox(model, "#dark", 1, 4, z + 1, 15, 7, z + 4);
            largeBox(model, "#wood", 1, 8, z + 5, 15, 14, z + 6);
        }
        for (float x : new float[] {0.2F, 14.8F}) {
            for (float z : new float[] {-3.8F, 18.8F}) {
                largeBox(model, "#gold", x, 4, z, x + 1, 30, z + 1);
            }
        }
        largeBox(model, "#gold", 7, 27, 7, 9, 30, 9); // the lamp
        carriageBody(part(name + "_body", "carriage_paint"));
        BlockModelBuilder painted = part(name + "_painted", "carriage_paint").texture("metal", mcLoc("block/iron_block"));
        carriageBody(painted);
        tint(painted);
        return model;
    }

    /** A hut full of ballast behind a blade like a ship's bow. */
    private void snowPlough() {
        BlockModelBuilder model = part("snow_plough", "carriage_paint").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("gold", mcLoc("block/gold_block")).texture("wood", mcLoc("block/oak_planks"));
        cartFrame(model);
        largeBox(model, "#wood", 1, 3, 2, 15, 15, 18);
        largeBox(model, "#dark", 0.5F, 15, 1.5F, 15.5F, 16, 18.5F);
        largeBox(model, "#gold", 6.5F, 16, 2, 9.5F, 19, 5); // the lamp
        largeBox(model, "#dark", 6, 19, 1.5F, 10, 20, 5.5F);
        for (float x : new float[] {0.5F, 14.5F}) {
            largeBox(model, "#dark", x, 8, 8, x + 1, 12, 13); // windows
        }
        snowPloughBody(part("snow_plough_body", "carriage_paint"));
        BlockModelBuilder painted = part("snow_plough_painted", "carriage_paint").texture("metal", mcLoc("block/iron_block"));
        snowPloughBody(painted);
        tint(painted);
    }

    /** Wider and higher from one slice to the next. */
    private static void snowPloughBody(BlockModelBuilder model) {
        for (int i = 0; i < 9; i++) {
            largeBox(model, "#metal", 7 - i, 0.5F, -12 + 1.5F * i, 9 + i, 9 + 0.8F * i, -10.5F + 1.5F * i);
        }
    }

    /** A platform with a stool at each end, and a stand in the middle for the lever. */
    private void handcar() {
        BlockModelBuilder model = part("handcar", "carriage_paint").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("gold", mcLoc("block/gold_block")).texture("wood", mcLoc("block/oak_planks"));
        cartFrame(model);
        largeBox(model, "#wood", 0.5F, 3, -4, 15.5F, 4, 8);
        largeBox(model, "#wood", 0.5F, 3, 8, 15.5F, 4, 20);
        for (int z : new int[] {-4, 16}) {
            largeBox(model, "#dark", 4, 4, z, 12, 6, z + 4);
        }
        largeBox(model, "#iron", 3, 15, 7, 13, 17, 9); // the pivot
        handcarBody(part("handcar_body", "carriage_paint"));
        BlockModelBuilder painted = part("handcar_painted", "carriage_paint").texture("metal", mcLoc("block/iron_block"));
        handcarBody(painted);
        tint(painted);
        BlockModelBuilder lever = part("handcar_lever", "carriage_paint").texture("iron", mcLoc("block/iron_block")).texture("wood", mcLoc("block/oak_planks"));
        largeBox(lever, "#iron", 7, 7, -1, 9, 9, 17);
        largeBox(lever, "#wood", 2, 7, -3, 14, 9, -1);
        largeBox(lever, "#wood", 2, 7, 17, 14, 9, 19);
    }

    private static void handcarBody(BlockModelBuilder model) {
        largeBox(model, "#metal", 0, 2, -5, 16, 5, -4);
        largeBox(model, "#metal", 0, 2, 20, 16, 5, 21);
        for (float x : new float[] {4, 11}) {
            largeBox(model, "#metal", x, 4, 4, x + 1, 6, 12);
            largeBox(model, "#metal", x, 6, 5.5F, x + 1, 11, 10.5F);
            largeBox(model, "#metal", x, 11, 6.5F, x + 1, 17.5F, 9.5F);
        }
    }

    /** Low walls with a door between them, and the roof. */
    private static void carriageBody(BlockModelBuilder model) {
        for (float x : new float[] {0, 15}) {
            largeBox(model, "#metal", x, 3, -4, x + 1, 11, 8.5F);
            largeBox(model, "#metal", x, 3, 13, x + 1, 11, 20);
        }
        largeBox(model, "#metal", 1, 3, -4, 15, 11, -3);
        largeBox(model, "#metal", 1, 3, 19, 15, 11, 20);
        for (int z : new int[] {-5, 8}) {
            largeBox(model, "#metal", -1, 30, z, 17, 31, z + 13);
            largeBox(model, "#metal", 2, 31, z == 8 ? 8 : -4, 14, 32, z == 8 ? 20 : 8);
        }
    }

    /** 3 blocks wide: a cross and a ring, with teeth. It turns around z. */
    private void tunnelBoreHead() {
        BlockModelBuilder head = part("tunnel_bore_head", "steel_block").texture("dark", mcLoc("block/coal_block")).texture("tooth", mcLoc("block/iron_block"));
        for (int turned = 0; turned < 2; turned++) { // the second time a bit thinner, so that no two faces lie in each other
            float angle = 45 * turned, less = 0.05F * turned;
            turnedBox(head, angle, "#metal", -1.5F, 26.5F, 3 + less, 17.5F, 31, 13 - less); // the rim
            turnedBox(head, angle, "#metal", -1.5F, -15, 3 + less, 17.5F, -10.5F, 13 - less);
            turnedBox(head, angle, "#metal", 26.5F, -1.5F, 3 + less, 31, 17.5F, 13 - less);
            turnedBox(head, angle, "#metal", -15, -1.5F, 3 + less, -10.5F, 17.5F, 13 - less);
            turnedBox(head, angle, "#dark", -10, -10, 8 + less, 26, 26, 12 - less); // the plate behind the arms
            turnedBox(head, angle, "#metal", 5, -11, 4 + less, 11, 27, 8);
            turnedBox(head, angle, "#metal", -11, 5, 4.1F + less, 27, 11, 8);
            for (int at : new int[] {-14, -8, -2, 14, 20, 26}) {
                turnedBox(head, angle, "#tooth", 6, at, 1, 10, at + 4, 4 + less);
                turnedBox(head, angle, "#tooth", at, 6, 1, at + 4, 10, 4 + less);
            }
        }
        turnedBox(head, 0, "#metal", 2, 2, 1, 14, 14, 8);
        turnedBox(head, 0, "#tooth", 4, 4, -2, 12, 12, 1);
        turnedBox(head, 0, "#tooth", 6, 6, -5, 10, 10, -2);
    }

    /** Fills most of the tunnel behind its head. */
    private void tunnelBore() {
        BlockModelBuilder model = part("tunnel_bore", "bronze_casing").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("steel", modLoc("block/steel_block")).texture("gold", mcLoc("block/gold_block")).texture("grille", modLoc("block/diesel_grille"));
        cartFrame(model);
        largeBox(model, "#steel", -9, 5, -7, 25, 29, -2); // the bearing of the head
        largeBox(model, "#dark", 2, 8, -9, 14, 24, -7);
        for (int x : new int[] {-6, 8}) { // tanks and engines at both sides
            largeBox(model, "#grille", x == 8 ? 22 : -6.1F, 10, 1, x == 8 ? 22.1F : -6, 18, 9);
        }
        largeBox(model, "#dark", 0, 26, 1, 5, 31, 6);
        largeBox(model, "#dark", 11, 26, 1, 16, 31, 6);
        largeBox(model, "#iron", -1, 30, 0, 6, 32, 7);
        largeBox(model, "#iron", 10, 30, 0, 17, 32, 7);
        largeBox(model, "#gold", 7, 26, 3, 9, 30, 5);
        largeBox(model, "#dark", 3, 26, 10, 13, 26.1F, 16);
        boreBody(part("tunnel_bore_body", "bronze_casing"));
        BlockModelBuilder painted = part("tunnel_bore_painted", "bronze_casing").texture("metal", mcLoc("block/iron_block"));
        boreBody(painted);
        tint(painted);
    }

    private static void boreBody(BlockModelBuilder model) {
        for (int x : new int[] {-6, 8}) {
            for (int z : new int[] {-2, 8}) {
                largeBox(model, "#metal", x, 4, z, x + 14, 15, z + 10);
                largeBox(model, "#metal", x, 15, z, x + 14, 26, z + 10);
            }
        }
    }

    /** Like the others, with a plate in its colour. On a slope the plate has none. */
    private void routingRail() {
        ModelFile[] flat = new ModelFile[2];
        for (int on = 0; on < 2; on++) {
            BlockModelBuilder model = models().withExistingParent(on == 0 ? "routing_rail" : "routing_rail_on", mcLoc("block/rail_flat")).texture("rail", modLoc("block/routing_rail"))
                    .texture("plate", modLoc("block/routing_rail_plate" + (on == 0 ? "" : "_on"))).renderType("cutout");
            model.element().from(0, 1, 0).to(16, 1, 16).face(Direction.DOWN).uvs(0, 16, 16, 0).texture("#rail").end().face(Direction.UP).uvs(0, 0, 16, 16).texture("#rail").end();
            model.element().from(4, 1.05F, 4).to(12, 1.05F, 12).face(Direction.UP).uvs(4, 4, 12, 12).texture("#plate").tintindex(0).end();
            flat[on] = model;
        }
        straightRail(ModBlocks.ROUTING_RAIL.get(), state -> "routing_rail", state -> flat[state.getValue(RoutingRailBlock.POWERED) ? 1 : 0]);
    }

    private void steamHood() {
        BlockModelBuilder model = part("steam_hood", "bronze_casing");
        box(model, "#metal", 0, 0, 0, 16, 4, 16);
        box(model, "#metal", 2, 4, 2, 14, 9, 14);
        box(model, "#metal", 5, 9, 5, 11, 14, 11);
        box(model, "#metal", 4, 14, 4, 12, 16, 12);
        simpleBlock(ModBlocks.STEAM_HOOD.get(), model);
        BlockModelBuilder trap = part("mineral_trap", "bronze_casing").texture("filter", modLoc("block/mineral_filter"));
        box(trap, "#metal", 0, 0, 0, 16, 3, 16);
        box(trap, "#filter", 1, 3, 1, 15, 13, 15);
        box(trap, "#metal", 0, 13, 0, 16, 16, 16);
        simpleBlock(ModBlocks.MINERAL_TRAP.get(), trap);
    }

    private void whistle() {
        BlockModelBuilder model = part("whistle", "bronze_casing").texture("gold", mcLoc("block/gold_block"));
        box(model, "#metal", 7, 0, 7, 9, 7, 9);
        box(model, "#gold", 6, 3, 6, 10, 5, 10);
        box(model, "#gold", 5, 7, 5, 11, 8, 11);
        box(model, "#metal", 7, 8, 7, 9, 10, 9);
        box(model, "#gold", 5, 10, 5, 11, 15, 11);
        box(model, "#metal", 7, 15, 7, 9, 16, 9);
        simpleBlock(ModBlocks.WHISTLE.get(), model);
    }

    /** The higher the note, the shorter the pipe. */
    private void calliope() {
        ModelFile[] models = new ModelFile[3];
        for (int i = 0; i < models.length; i++) {
            float top = 16 - 3 * i;
            BlockModelBuilder model = part("calliope_" + i, "bronze_casing").texture("gold", mcLoc("block/gold_block")).texture("dark", mcLoc("block/coal_block"));
            models[i] = model;
            box(model, "#metal", 5, 0, 5, 11, 2, 11);
            box(model, "#gold", 7, 2, 7, 9, 4, 9);
            box(model, "#gold", 6, 4, 6, 10, top, 10);
            box(model, "#dark", 7, 5, 5.9F, 9, 7, 6);
            box(model, "#metal", 5.5F, top - 2, 5.5F, 10.5F, top - 1, 10.5F);
        }
        getVariantBuilder(ModBlocks.CALLIOPE.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(models[state.getValue(CalliopeBlock.NOTE) / 9]).build(), CalliopeBlock.POWERED);
    }

    private void sprinkler() {
        BlockModelBuilder model = part("sprinkler", "bronze_casing").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block"));
        box(model, "#metal", 6, 0, 6, 10, 12, 10);
        box(model, "#iron", 5, 12, 5, 11, 14, 11);
        box(model, "#iron", 4, 14, 7, 12, 16, 9);
        box(model, "#iron", 7, 14, 4, 9, 16, 12);
        box(model, "#dark", 7, 15.9F, 7, 9, 16.05F, 9);
        simpleBlock(ModBlocks.SPRINKLER.get(), model);
    }

    /** The controller, and what is in the walls. */
    private void cultivator() {
        ResourceLocation bricks = modLoc("block/waxed_adobe_bricks");
        ModelFile off = models().orientable("cultivator", bricks, modLoc("block/cultivator_front"), bricks), on = models().orientable("cultivator_on", bricks, modLoc("block/cultivator_front_on"), bricks);
        horizontalBlock(ModBlocks.CULTIVATOR.get(), state -> state.getValue(CultivatorBlock.LIT) ? on : off);
        simpleBlock(ModBlocks.WAXED_ADOBE_BRICKS.get());
        simpleBlock(ModBlocks.ENERGY_HATCH.get());
        simpleBlock(ModBlocks.ITEM_HATCH.get());
        for (var block : List.of(ModBlocks.DIFFUSER, ModBlocks.HYGROMETER, ModBlocks.ACIDITY_SENSOR, ModBlocks.CULTIVATOR_MOTOR)) {
            String name = block.getId().getPath();
            simpleBlock(block.get(), models().cubeColumn(name, modLoc("block/" + name), bricks));
        }
    }

    /** A drum of rope in a wooden box; and the cage that hangs on it, which an entity renderer draws. */
    private void weightDrum() {
        BlockModelBuilder drum = part("weight_drum", "treated_planks").texture("rope", modLoc("block/rope")).texture("iron", mcLoc("block/iron_block"));
        box(drum, "#iron", 0, 13, 0, 16, 16, 16);
        for (float x : new float[] {0, 13}) {
            for (float z : new float[] {0, 13}) {
                box(drum, "#metal", x, 0, z, x + 3, 13, z + 3);
            }
        }
        box(drum, "#rope", 3, 2, 3, 13, 12, 13);
        box(drum, "#iron", 1, 5, 6, 3, 9, 10);
        box(drum, "#iron", 13, 5, 6, 15, 9, 10);
        box(drum, "#iron", 6, 5, 1, 10, 9, 3);
        box(drum, "#iron", 6, 5, 13, 10, 9, 15);
        simpleBlock(ModBlocks.WEIGHT_DRUM.get(), drum);
        ModelFile[] models = new ModelFile[2];
        for (int turning = 0; turning < 2; turning++) { // the anchor tips from one side to the other
            BlockModelBuilder model = part(turning == 0 ? "escapement" : "escapement_on", "treated_planks").texture("iron", mcLoc("block/iron_block")).texture("wheel", modLoc(turning == 0 ? "block/escapement_wheel" : "block/escapement_wheel_on"));
            box(model, "#metal", 0, 0, 0, 16, 2, 16);
            box(model, "#metal", 0, 14, 0, 16, 16, 16);
            box(model, "#metal", 0, 2, 0, 2, 14, 16);
            box(model, "#metal", 14, 2, 0, 16, 14, 16);
            box(model, "#wheel", 2, 2, 5, 14, 14, 7);
            box(model, "#wheel", 2, 2, 9, 14, 14, 11);
            box(model, "#iron", 6, 6, 0, 10, 10, 16);
            models[turning] = model;
        }
        horizontalBlock(ModBlocks.ESCAPEMENT.get(), state -> models[state.getValue(KineticPart.TURNING) ? 1 : 0]);
    }

    private void winch() {
        BlockModelBuilder model = part("winch", "treated_planks").texture("rope", modLoc("block/rope")).texture("iron", mcLoc("block/iron_block"));
        box(model, "#metal", 0, 12, 0, 16, 16, 16);
        box(model, "#metal", 0, 0, 0, 2, 12, 16);
        box(model, "#metal", 14, 0, 0, 16, 12, 16);
        box(model, "#rope", 2, 3, 4, 14, 11, 12);
        box(model, "#rope", 7.25F, 0, 7.25F, 8.75F, 3, 8.75F);
        box(model, "#iron", 2, 5, 0, 14, 7, 2);
        box(model, "#iron", 2, 5, 14, 14, 7, 16);
        simpleBlock(ModBlocks.WINCH.get(), model);
        box(part("lift_rope", "rope"), "#metal", 7.25F, 0, 7.25F, 8.75F, 16, 8.75F);
        BlockModelBuilder cage = part("lift_cage", "treated_planks").texture("iron", mcLoc("block/iron_block"));
        box(cage, "#metal", 0.5F, 0, 0.5F, 15.5F, 1, 15.5F);
        for (float x : new float[] {0.5F, 14}) {
            for (float z : new float[] {0.5F, 14}) {
                largeBox(cage, "#metal", x, 1, z, x + 1.5F, 31, z + 1.5F);
            }
            largeBox(cage, "#iron", x + 0.25F, 14, 2, x + 1.25F, 15, 14); // rails at two sides
        }
        largeBox(cage, "#metal", 0.5F, 31, 0.5F, 15.5F, 32, 15.5F);
    }

    /** Facing north. */
    private void arm(Block block, String name) {
        ResourceLocation side = modLoc("block/arm_side"), front = modLoc("block/" + name + "_front");
        directional(block, models().cube(name, side, side, front, modLoc("block/arm_back"), side, side).texture("particle", side));
    }

    private void fan() {
        BlockModelBuilder frame = fanFrame("fan");
        fanBlades(part("fan_blades", "treated_planks").texture("iron", mcLoc("block/iron_block")));
        fanBlades(fanFrame("fan_item"));
        directional(ModBlocks.FAN.get(), frame);
    }

    /** Facing north: a box that is open at its front. */
    private BlockModelBuilder fanFrame(String name) {
        BlockModelBuilder model = part(name, "treated_planks").texture("iron", mcLoc("block/iron_block"));
        box(model, "#metal", 0, 0, 10, 16, 16, 16);
        box(model, "#metal", 0, 0, 0, 16, 2, 10);
        box(model, "#metal", 0, 14, 0, 16, 16, 10);
        box(model, "#metal", 0, 2, 0, 2, 14, 10);
        box(model, "#metal", 14, 2, 0, 16, 14, 10);
        return model;
    }

    private static void fanBlades(BlockModelBuilder model) {
        box(model, "#iron", 6, 6, 3, 10, 10, 10);
        box(model, "#iron", 6.5F, 2.6F, 5, 9.5F, 6, 6);
        box(model, "#iron", 6.5F, 10, 5, 9.5F, 13.4F, 6);
        box(model, "#iron", 2.6F, 6.5F, 5, 6, 9.5F, 6);
        box(model, "#iron", 10, 6.5F, 5, 13.4F, 9.5F, 6);
    }

    /** For a model that faces north. */
    private void directional(Block block, ModelFile model) {
        directional(block, state -> model);
    }

    private void directional(Block block, Function<BlockState, ModelFile> models, Property<?>... same) {
        getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction facing = state.getValue(DirectionalMachineBlock.FACING);
            return ConfiguredModel.builder().modelFile(models.apply(state)).rotationX(facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0)
                    .rotationY(facing.getAxis().isVertical() ? 0 : ((int) facing.toYRot() + 180) % 360).build();
        }, same);
    }

    /** Facing north: the mouth, and behind it the box with the crank. */
    private BlockModelBuilder actuatorBody(String name) {
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#side").texture("side", modLoc("block/actuator_side"))
                .texture("end", modLoc("block/actuator_end"));
        model.element().from(0, 0, 6).to(16, 16, 16).allFaces((face, builder) -> builder.texture(face.getAxis() == Direction.Axis.Z ? "#end" : "#side")).end();
        box(model, "#end", 3, 3, 0, 13, 13, 6);
        return model;
    }

    private static void collar(BlockModelBuilder model) {
        model.texture("iron", ResourceLocation.withDefaultNamespace("block/iron_block"));
        box(model, "#iron", 1, 1, 1, 15, 15, 3);
    }

    private BlockModelBuilder pipeModel(String name, ResourceLocation texture) {
        return models().withExistingParent(name, mcLoc("block/block")).renderType("cutout").texture("pipe", texture).texture("particle", texture);
    }

    private static void pipeSides(BlockModelBuilder model, int from, int to) {
        pane(model, Direction.Axis.X, 4, 4, from, 4, 12, to);
        pane(model, Direction.Axis.X, 12, 4, from, 12, 12, to);
        pane(model, Direction.Axis.Y, 4, 4, from, 12, 4, to);
        pane(model, Direction.Axis.Y, 4, 12, from, 12, 12, to);
    }

    /** Without thickness, seen from both sides. */
    private static void pane(BlockModelBuilder model, Direction.Axis axis, float x1, float y1, float z1, float x2, float y2, float z2) {
        model.element().from(x1, y1, z1).to(x2, y2, z2).face(Direction.get(Direction.AxisDirection.POSITIVE, axis)).texture("#pipe").end()
                .face(Direction.get(Direction.AxisDirection.NEGATIVE, axis)).texture("#pipe").end().end();
    }

    /** The renderer draws the rods and the bit. */
    private void drill() {
        ModelFile model = models().orientableWithBottom("drill", modLoc("block/bronze_casing"), modLoc("block/drill_front"), modLoc("block/boiler_top"), modLoc("block/boiler_top"));
        horizontalBlock(ModBlocks.DRILL.get(), state -> model);
        BlockModelBuilder bit = models().withExistingParent("drill_bit", mcLoc("block/block")).texture("particle", modLoc("block/drill_bit")).texture("iron", modLoc("block/drill_bit"));
        box(bit, "#iron", 1, 10, 1, 15, 16, 15);
        box(bit, "#iron", 4, 5, 4, 12, 10, 12);
        box(bit, "#iron", 6, 0, 6, 10, 5, 10);
    }

    private static void box(BlockModelBuilder model, String texture, float x1, float y1, float z1, float x2, float y2, float z2) {
        model.element().from(x1, y1, z1).to(x2, y2, z2).allFaces((face, builder) -> builder.texture(texture)).end();
    }

    /** One that reaches out of the block, where a texture has nothing: it starts at the texture's corner. */
    /** They lie on the right of the axle, where the wheel's edge goes up. */
    private void voidWheelParts() {
        BlockModelBuilder hotRim = part("lava_wheel_rim", "steel_block").texture("brick", mcLoc("block/nether_bricks")); // with a paddle
        for (int z : new int[] {-14, 27}) {
            largeBox(hotRim, "#metal", 4, -7.5F, z, 12, 23.5F, z + 3);
        }
        largeBox(hotRim, "#brick", 2, 6, -11, 23, 10, 27);
        BlockModelBuilder rim = part("void_wheel_rim", "steel_block"), spoke = part("void_wheel_spoke", "steel_block"), link = part("bucket_chain_link", "steel_block").texture("chain", mcLoc("block/iron_block"));
        for (int z : new int[] {-14, 27}) { // on both sides
            largeBox(rim, "#metal", 4, -7.5F, z, 12, 23.5F, z + 3);
            largeBox(spoke, "#metal", -16, 5, z + 0.5F, 32, 11, z + 2.5F);
        }
        models().withExistingParent("lava_wheel_spoke", modLoc("block/void_wheel_spoke")).texture("metal", mcLoc("block/nether_bricks"));
        for (int z : new int[] {-10, 24}) {
            largeBox(link, "#chain", 6.5F, -4, z, 9.5F, 7, z + 2);
            largeBox(link, "#chain", 7, 7, z + 0.5F, 9, 28, z + 1.5F);
        }
        BlockModelBuilder bucket = part("bucket_chain_bucket", "bronze_casing"); // its opening is below, because it is full on the other side
        largeBox(bucket, "#metal", 0, 14, -8, 15, 16, 24);
        largeBox(bucket, "#metal", 0, 1, -8, 2, 14, 24);
        largeBox(bucket, "#metal", 13, 1, -8, 15, 14, 24);
        largeBox(bucket, "#metal", 2, 1, -8, 13, 14, -6);
        largeBox(bucket, "#metal", 2, 1, 22, 13, 14, 24);
        BlockModelBuilder load = models().withExistingParent("void_wheel_load", mcLoc("block/block")).texture("particle", "#stone").texture("stone", mcLoc("block/end_stone"));
        largeBox(load, "#stone", 2, 3, -6, 13, 14, 22);
        largeBox(load, "#stone", 4, -1, -3, 11, 3, 6);
        largeBox(load, "#stone", 3, 0, 9, 10, 3, 18);
    }

    private static void largeBox(BlockModelBuilder model, String texture, float x1, float y1, float z1, float x2, float y2, float z2) {
        float dx = Math.min(16, x2 - x1), dy = Math.min(16, y2 - y1), dz = Math.min(16, z2 - z1);
        model.element().from(x1, y1, z1).to(x2, y2, z2).allFaces((face, builder) -> {
            switch (face.getAxis()) {
                case X -> builder.uvs(0, 0, dz, dy).texture(texture);
                case Y -> builder.uvs(0, 0, dx, dz).texture(texture);
                case Z -> builder.uvs(0, 0, dx, dy).texture(texture);
            }
        }).end();
    }

    /** The renderer draws the propeller and what is in it. */
    private void agitatedVat() {
        ModelFile open = vatModel("agitated_vat").end();
        ModelFile sealed = vatModel("agitated_vat_sealed").end()
                .element().from(2, 13, 2).to(14, 15, 14).allFaces((face, builder) -> builder.texture("#planks")).end();
        getVariantBuilder(ModBlocks.AGITATED_VAT.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(state.getValue(AgitatedVatBlock.SEALED) ? sealed : open).build());
        propeller(models().withExistingParent("agitated_vat_propeller", mcLoc("block/block")).texture("iron", mcLoc("block/iron_block")).texture("particle", "#iron"));
        propeller(vatModel("agitated_vat_item").end());
    }

    private static void propeller(BlockModelBuilder model) {
        model.element().from(7, 2, 7).to(9, 7, 9).allFaces((face, builder) -> builder.uvs(0, 0, 2, 5).texture("#iron")).end()
                .element().from(3, 4, 7).to(13, 5, 9).allFaces((face, builder) -> builder.uvs(0, 0, 10, 2).texture("#iron")).end()
                .element().from(7, 3, 3).to(9, 4, 13).allFaces((face, builder) -> builder.uvs(0, 0, 10, 2).texture("#iron")).end();
    }

    private BlockModelBuilder.ElementBuilder vatModel(String name) {
        BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("side", modLoc("block/agitated_vat_side"))
                .texture("planks", modLoc("block/agitated_vat_planks")).texture("iron", mcLoc("block/iron_block")).texture("particle", "#planks");
        int[][] boxes = {{0, 2, 0, 16, 16, 2}, {0, 2, 14, 16, 16, 16}, {0, 2, 2, 2, 16, 14}, {14, 2, 2, 16, 16, 14}};
        for (int[] b : boxes) {
            model.element().from(b[0], b[1], b[2]).to(b[3], b[4], b[5])
                    .allFaces((face, builder) -> builder.texture(face.getAxis() == Direction.Axis.Y ? "#planks" : "#side")).end();
        }
        return model.element().from(0, 0, 0).to(16, 2, 16).allFaces((face, builder) -> builder.texture(face.getAxis() == Direction.Axis.Y ? "#planks" : "#side"));
    }

    /** The nozzle points north. The renderer draws the leather and the upper board. */
    private void bellows() {
        ModelFile base = bellowsNozzle(bellowsBoard("bellows", 0));
        horizontalBlock(ModBlocks.BELLOWS.get(), state -> base);
        bellowsBoard("bellows_board", 0);
        bellowsLeather(models().withExistingParent("bellows_leather", mcLoc("block/block")), 0, 1);
        bellowsLeather(bellowsNozzle(bellowsBoard("bellows_item", 0)), 2, 12)
                .element().from(0, 12, 0).to(16, 14, 16).allFaces((face, builder) -> builder.texture("#board")).end();
    }

    private BlockModelBuilder bellowsBoard(String name, int from) {
        return models().withExistingParent(name, mcLoc("block/block")).texture("particle", mcLoc("block/oak_planks")).texture("board", mcLoc("block/oak_planks"))
                .element().from(0, from, 0).to(16, from + 2, 16).allFaces((face, builder) -> builder.texture("#board")).end();
    }

    private BlockModelBuilder bellowsNozzle(BlockModelBuilder model) {
        return model.texture("nozzle", modLoc("block/bellows_nozzle"))
                .element().from(6, 2, 0).to(10, 6, 2).allFaces((face, builder) -> builder.texture("#nozzle")).end();
    }

    private BlockModelBuilder bellowsLeather(BlockModelBuilder model, int from, int to) {
        return model.texture("particle", modLoc("block/bellows_leather")).texture("leather", modLoc("block/bellows_leather"))
                .element().from(2, from, 2).to(14, to, 15).allFaces((face, builder) -> {
                    if (face.getAxis() != Direction.Axis.Y) {
                        builder.uvs(2, 0, 14, 16);
                    }
                    builder.texture("#leather");
                }).end();
    }

    /** The needle is part of the texture, because models turn only in steps of 22.5 degrees. */
    private void gauge() {
        var gauge = getMultipartBuilder(ModBlocks.GAUGE.get());
        for (int i = 0; i < 16; i++) {
            BlockModelBuilder dial = part("gauge_" + i, "bronze_casing").texture("dial", modLoc("block/gauge_" + i));
            dial.element().from(2, 2, 14).to(14, 14, 16).allFaces((face, builder) -> builder.texture(face == Direction.NORTH ? "#dial" : "#metal")).end();
            everyWay(gauge, dial, GaugeBlock.LEVEL, i);
        }
        for (int i = 1; i <= 4; i++) {
            BlockModelBuilder mark = models().withExistingParent("gauge_mark_" + i, mcLoc("block/block")).texture("mark", modLoc("block/gauge_mark_" + i)).texture("particle", "#mark").renderType("cutout");
            mark.element().from(2, 2, 13.98F).to(14, 14, 13.98F).face(Direction.NORTH).texture("#mark").end().end();
            everyWay(gauge, mark, GaugeBlock.MARK, i);
        }
    }

    private void chargingPad() {
        ModelFile off = chargingPad("charging_pad"), on = chargingPad("charging_pad_on");
        getVariantBuilder(ModBlocks.CHARGING_PAD.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(state.getValue(BlockStateProperties.LIT) ? on : off).build());
    }

    private ModelFile chargingPad(String name) {
        BlockModelBuilder model = part(name, "machine_casing").texture("top", modLoc("block/" + name));
        model.element().from(0, 0, 0).to(16, 3, 16).allFaces((face, builder) -> builder.texture(face == Direction.UP ? "#top" : "#metal")).end();
        return model;
    }

    private void board(HangingBlock block, String name) {
        board(block, name, modLoc("block/machine_casing"));
    }

    private void board(HangingBlock block, String name, ResourceLocation sides) {
        BlockModelBuilder model = part(name, "machine_casing").texture("metal", sides).texture("front", modLoc("block/" + name));
        model.element().from(0, 0, 14).to(16, 16, 16).allFaces((face, builder) -> builder.texture(face == Direction.NORTH ? "#front" : "#metal")).end();
        directional(block, model);
    }

    /** With the same pixels as the blocks around it, however large it is. */
    private static void tiled(BlockModelBuilder model, String texture, float x1, float y1, float z1, float x2, float y2, float z2) {
        for (float x = x1; x < x2; x = 16 * (float) Math.floor(x / 16) + 16) {
            for (float y = y1; y < y2; y = 16 * (float) Math.floor(y / 16) + 16) {
                float tileX = 16 * (float) Math.floor(x / 16), tileY = 16 * (float) Math.floor(y / 16), endX = Math.min(x2, tileX + 16), endY = Math.min(y2, tileY + 16);
                float left = x - tileX, right = endX - tileX, bottom = y - tileY, top = endY - tileY;
                model.element().from(x, y, z1).to(endX, endY, z2).allFaces((face, builder) -> {
                    switch (face.getAxis()) {
                        case X -> builder.uvs(z1, 16 - top, z2, 16 - bottom).texture(texture);
                        case Y -> builder.uvs(left, z1, right, z2).texture(texture);
                        case Z -> builder.uvs(left, 16 - top, right, 16 - bottom).texture(texture);
                    }
                }).end();
            }
        }
    }

    /** Half as wide as a circle of 20 pixels is here, which is the hole. */
    private static float vaultHole(int y) {
        return Math.round(Math.sqrt(20.5 * 20.5 - (y + 2) * (y + 2)));
    }

    private static void vaultFrame(BlockModelBuilder model) {
        for (int y = -24; y < 24; y += 4) {
            float hole = y < -20 || y >= 20 ? 0 : vaultHole(y);
            if (hole == 0) {
                tiled(model, "#frame", -16, 8 + y, 2, 32, 12 + y, 14);
            } else {
                tiled(model, "#frame", -16, 8 + y, 2, 8 - hole, 12 + y, 14);
                tiled(model, "#frame", 8 + hole, 8 + y, 2, 32, 12 + y, 14);
            }
        }
        for (int y : new int[] {-10, 6}) {
            tiled(model, "#dark", -15, 8 + y, 0, -9, 12 + y, 2); // the hinges
        }
    }

    private static void vaultLeaf(BlockModelBuilder model) {
        for (int y = -20; y < 20; y += 4) {
            float half = vaultHole(y);
            tiled(model, "#metal", 8 - half, 8 + y, 4, 8 + half, 12 + y, 12);
            if (y >= -16 && y < 16) {
                float inner = Math.round(Math.sqrt(16.5 * 16.5 - (y + 2) * (y + 2)));
                tiled(model, "#frame", 8 - inner, 8 + y, 3, 8 + inner, 12 + y, 13);
            }
        }
        for (int i = 0; i < 8; i++) { // bolts
            float x = 8 + Math.round(13 * Math.cos(Math.PI * (i + 0.5) / 4)), y = 8 + Math.round(13 * Math.sin(Math.PI * (i + 0.5) / 4));
            tiled(model, "#dark", x - 1, y - 1, 2, x + 1, y + 1, 14);
        }
    }

    private static void vaultWheel(BlockModelBuilder model, float z) {
        for (int[] bar : new int[][] {{4, 14, 12, 16}, {4, 0, 12, 2}, {0, 4, 2, 12}, {14, 4, 16, 12}, {2, 12, 4, 14}, {12, 12, 14, 14}, {2, 2, 4, 4}, {12, 2, 14, 4}, {2, 7, 14, 9}, {7, 2, 9, 14}}) {
            tiled(model, "#wheel", bar[0], bar[1], z + 7.5F, bar[2], bar[3], z + 8.5F);
        }
        tiled(model, "#dark", 6, 6, z + 7, 10, 10, z + 9);
    }

    private BlockModelBuilder vaultPart(String name) {
        return part(name, "steel_block").texture("metal", mcLoc("block/iron_block")).texture("frame", modLoc("block/steel_block")).texture("dark", mcLoc("block/gray_concrete")).texture("wheel", mcLoc("block/red_concrete"));
    }

    private void vaultDoor() {
        BlockModelBuilder frame = vaultPart("vault_door"), leaf = vaultPart("vault_door_leaf"), wheel = vaultPart("vault_door_wheel"), item = vaultPart("vault_door_item");
        vaultFrame(frame);
        vaultLeaf(leaf);
        vaultWheel(wheel, 0);
        vaultFrame(item);
        vaultLeaf(item);
        vaultWheel(item, -7.5F);
        item.transforms().transform(ItemDisplayContext.GUI).rotation(15, 205, 0).scale(0.31F).end()
                .transform(ItemDisplayContext.GROUND).translation(0, 3, 0).scale(0.2F).end()
                .transform(ItemDisplayContext.FIXED).rotation(0, 0, 0).scale(0.33F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.2F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 200, 0).scale(0.22F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0, 160, 0).scale(0.22F).end();
        horizontalBlock(ModBlocks.VAULT_DOOR.get(), frame);
        simpleBlockItem(ModBlocks.VAULT_DOOR.get(), item);
    }

    /** A radio-like box with a rod for the notes and a loop for the loudness. */
    private void theremin() {
        BlockModelBuilder[] models = new BlockModelBuilder[2];
        for (int on = 0; on < 2; on++) {
            BlockModelBuilder box = models[on] = part(on == 1 ? "theremin_on" : "theremin", "steel_block").texture("metal", mcLoc("block/copper_block")).texture("wood", mcLoc("block/dark_oak_planks"))
                    .texture("lamp", mcLoc(on == 1 ? "block/redstone_block" : "block/black_concrete")).texture("front", mcLoc("block/black_wool")).texture("particle", "#wood");
            box(box, "#wood", 2, 1, 5, 14, 9, 11);
            for (int x : new int[] {2, 12}) {
                box(box, "#front", x, 0, 5, x + 2, 1, 7);
                box(box, "#front", x, 0, 9, x + 2, 1, 11);
            }
            box(box, "#front", 5, 3, 4.6F, 13, 7, 5);
            box(box, "#lamp", 3, 5, 4.4F, 4, 6, 5);
            box(box, "#metal", 3, 3, 4.4F, 4, 4, 5);
            box(box, "#metal", 3, 9, 7.5F, 4, 16, 8.5F); // north is the front, so this is at the player's right
            box(box, "#metal", 14, 4, 7.5F, 16, 5, 8.5F);
            box(box, "#metal", 14, 7, 7.5F, 16, 8, 8.5F);
            box(box, "#metal", 15, 5, 7.5F, 16, 7, 8.5F);
        }
        horizontalBlock(ModBlocks.THEREMIN.get(), state -> models[state.getValue(ThereminBlock.ON) ? 1 : 0]);
        simpleBlockItem(ModBlocks.THEREMIN.get(), models[0]);
    }

    private void saunaStove() {
        BlockModelBuilder stove = part("sauna_stove", "sauna_stove").texture("stone", mcLoc("block/cobblestone"));
        box(stove, "#metal", 0, 0, 0, 16, 10, 16);
        box(stove, "#metal", 0, 10, 0, 16, 12, 1);
        box(stove, "#metal", 0, 10, 15, 16, 12, 16);
        box(stove, "#metal", 0, 10, 1, 1, 12, 15);
        box(stove, "#metal", 15, 10, 1, 16, 12, 15);
        int[][] stones = {{1, 1, 5, 5, 13}, {6, 1, 5, 4, 14}, {11, 2, 4, 5, 12}, {1, 6, 4, 5, 14}, {5, 5, 6, 6, 16}, {11, 7, 4, 4, 14}, {1, 11, 5, 4, 12}, {6, 11, 4, 4, 14}, {10, 11, 5, 4, 13}};
        for (int[] stone : stones) {
            box(stove, "#stone", stone[0], 10, stone[1], stone[0] + stone[2], stone[4], stone[1] + stone[3]);
        }
        simpleBlockWithItem(ModBlocks.SAUNA_STOVE.get(), stove);
    }

    /** A small one, and nine parts of a big one. */
    private void hotTub() {
        saunaStove();
        theremin();
        vaultDoor();
        BlockModelBuilder floor = part("hot_tub_floor", "hot_tub"), wall = part("hot_tub_wall", "hot_tub"), all = part("hot_tub", "hot_tub");
        BlockModelBuilder water = models().getBuilder("hot_tub_water").ao(false).renderType("translucent").texture("water", mcLoc("block/water_still")).texture("particle", "#water");
        water.element().from(0, 12, 0).to(16, 12, 16).face(Direction.UP).uvs(0, 0, 16, 16).texture("#water").tintindex(0).end().end();
        for (BlockModelBuilder model : List.of(floor, all)) {
            box(model, "#metal", 0, 0, 0, 16, 2, 16);
        }
        box(wall, "#metal", 0, 2, 0, 16, 14, 2); // in the north
        box(all, "#metal", 0, 2, 0, 16, 14, 2);
        box(all, "#metal", 0, 2, 14, 16, 14, 16);
        box(all, "#metal", 0, 2, 2, 2, 14, 14);
        box(all, "#metal", 14, 2, 2, 16, 14, 14);
        MultiPartBlockStateBuilder tub = getMultipartBuilder(ModBlocks.HOT_TUB.get()).part().modelFile(floor).addModel().end().part().modelFile(water).addModel().condition(HotTubBlock.FILLED, true).end();
        for (Direction side : Direction.Plane.HORIZONTAL) {
            tub.part().modelFile(wall).rotationY((int) side.getOpposite().toYRot()).uvLock(true).addModel().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(side), false);
        }
    }

    private void gallery() {
        horizontalBlock(ModBlocks.GALLERY.get(), models().orientableWithBottom("gallery", modLoc("block/gallery_side"), modLoc("block/gallery_front"), mcLoc("block/spruce_planks"), mcLoc("block/spruce_planks")));
        draughts();
        telescope();
        periscope();
        orrery();
        streetLamp();
        lighthouse();
        BlockModelBuilder[] ducks = new BlockModelBuilder[2];
        for (int up = 0; up < 2; up++) {
            BlockModelBuilder duck = part(up == 1 ? "pop_up_target_up" : "pop_up_target", "rocket_hull").texture("metal", mcLoc("block/spruce_planks")).texture("duck", modLoc("block/pop_up_target")).renderType("cutout");
            if (up == 1) {
                box(duck, "#metal", 1, 0, 6, 15, 2, 10);
                duck.element().from(0, 1, 7.5F).to(16, 16, 8.5F).face(Direction.NORTH).uvs(16, 0, 0, 15).texture("#duck").end().face(Direction.SOUTH).uvs(0, 0, 16, 15).texture("#duck").end().end();
            } else {
                box(duck, "#metal", 1, 0, 1, 15, 1, 15);
                duck.element().from(0, 1.2F, 0).to(16, 1.2F, 16).face(Direction.UP).uvs(16, 16, 0, 0).texture("#duck").end().end();
            }
            ducks[up] = duck;
        }
        horizontalBlock(ModBlocks.POP_UP_TARGET.get(), state -> ducks[state.getValue(PopUpTargetBlock.UP) ? 1 : 0]);
    }

    private void toyTrain() {
        ModelFile[] rails = new ModelFile[3];
        String[] names = {"toy_rails", "toy_rails_curve", "toy_rails_cross"};
        for (int i = 0; i < rails.length; i++) {
            rails[i] = models().getBuilder(names[i]).ao(false).renderType("cutout").texture("rails", modLoc("block/" + names[i])).texture("particle", "#rails")
                    .element().from(0, 0.3F, 0).to(16, 0.3F, 16).face(Direction.UP).uvs(0, 0, 16, 16).texture("#rails").end().end();
        }
        BlockModelBuilder home = part("toy_rails_home", "rocket_hull").texture("metal", mcLoc("block/red_concrete"));
        box(home, "#metal", 7, 0, 7, 9, 0.7F, 9); // where the train belongs
        MultiPartBlockStateBuilder parts = getMultipartBuilder(ModBlocks.TOY_RAILS.get());
        for (ToyRailsBlock.Track track : ToyRailsBlock.Track.values()) {
            int model = switch (track) {
                case NORTH_SOUTH, EAST_WEST -> 0;
                case CROSS -> 2;
                default -> 1;
            };
            int turn = switch (track) {
                case EAST_WEST, SOUTH_WEST -> 90;
                case NORTH_WEST -> 180;
                case NORTH_EAST -> 270;
                default -> 0;
            };
            parts.part().modelFile(rails[model]).rotationY(turn).addModel().condition(ToyRailsBlock.TRACK, track);
        }
        parts.part().modelFile(home).addModel().condition(ToyRailsBlock.TRAIN, true);
        BlockModelBuilder engine = part("toy_engine", "rocket_hull").texture("paint", mcLoc("block/white_wool")).texture("iron", mcLoc("block/iron_block")).texture("coal", mcLoc("block/coal_block"));
        BlockModelBuilder wagon = part("toy_wagon", "rocket_hull").texture("paint", mcLoc("block/white_wool")).texture("iron", mcLoc("block/iron_block")).texture("coal", mcLoc("block/coal_block"));
        box(engine, "#paint", 6, 2, 4.5F, 10, 5, 9); // boiler
        box(engine, "#paint", 5.5F, 2, 9, 10.5F, 7, 11.5F); // cab
        box(wagon, "#paint", 5.5F, 2, 4.6F, 10.5F, 4.5F, 11.4F);
        for (BlockModelBuilder car : List.of(engine, wagon)) {
            for (int i = car.getElementCount() - 1; i >= 0; i--) {
                car.element(i).faces((side, face) -> face.tintindex(0));
            }
            box(car, "#coal", 6, 1, 4.6F, 10, 2, 11.4F);
            for (float z : new float[] {5, 9}) {
                box(car, "#iron", 5.5F, 0.4F, z, 6, 2.2F, z + 1.8F);
                box(car, "#iron", 10, 0.4F, z, 10.5F, 2.2F, z + 1.8F);
            }
        }
        box(engine, "#coal", 7.2F, 5, 5.2F, 8.8F, 7.5F, 6.8F); // chimney
        box(engine, "#coal", 5.2F, 7, 8.7F, 10.8F, 7.6F, 11.8F); // roof
        box(wagon, "#coal", 6.2F, 4.5F, 5.4F, 9.8F, 5.1F, 10.6F); // what it carries
    }

    /** Two blocks tall, though only the lower one is there. */
    private void racePost() {
        ModelFile[] models = new ModelFile[RacePostBlock.Lamp.values().length];
        for (RacePostBlock.Lamp lamp : RacePostBlock.Lamp.values()) {
            BlockModelBuilder model = part("race_post" + (lamp == RacePostBlock.Lamp.OFF ? "" : "_" + lamp.getSerializedName()), "machine_casing").texture("chequer", modLoc("block/race_post")).texture("lamp", modLoc("block/race_lamp_" + lamp.getSerializedName()));
            largeBox(model, "#metal", 4, 0, 4, 12, 2, 12);
            largeBox(model, "#chequer", 6, 2, 6, 10, 18, 10);
            largeBox(model, "#chequer", 6, 18, 6, 10, 20, 10);
            largeBox(model, "#lamp", 3, 20, 3, 13, 30, 13);
            largeBox(model, "#metal", 2, 30, 2, 14, 32, 14);
            models[lamp.ordinal()] = model;
        }
        horizontalBlock(ModBlocks.RACE_POST.get(), state -> models[state.getValue(RacePostBlock.LAMP).ordinal()]);
    }

    private void stationClock() {
        ModelFile[] parts = new ModelFile[10];
        for (int i = 0; i < parts.length; i++) {
            int part = i;
            float third = 16 / 3F, left = part == 0 ? 0 : (part - 1) % 3 * third, top = part == 0 ? 0 : (part - 1) / 3 * third, size = part == 0 ? 16 : third;
            BlockModelBuilder model = part(part == 0 ? "station_clock" : "station_clock_" + part, "machine_casing").texture("front", modLoc(part == 0 ? "block/station_clock" : "block/station_clock_big"));
            model.element().from(0, 0, 14).to(16, 16, 16).allFaces((face, builder) -> {
                if (face == Direction.NORTH) {
                    builder.uvs(left, top, left + size, top + size).texture("#front");
                } else {
                    builder.texture("#metal");
                }
            }).end();
            parts[i] = model;
        }
        directional(ModBlocks.STATION_CLOCK.get(), state -> parts[state.getValue(StationClockBlock.PART)]);
    }

    private void keypad() {
        ModelFile[] models = new ModelFile[2];
        for (int i = 0; i < models.length; i++) {
            BlockModelBuilder model = part(i == 0 ? "keypad" : "keypad_on", "machine_casing").texture("front", modLoc(i == 0 ? "block/keypad" : "block/keypad_on"));
            model.element().from(4, 4, 14).to(12, 12, 16).allFaces((face, builder) -> builder.texture(face == Direction.NORTH ? "#front" : "#metal")).end();
            models[i] = model;
        }
        directional(ModBlocks.KEYPAD.get(), state -> models[state.getValue(KeypadBlock.POWERED) ? 1 : 0]);
    }

    /** The renderer draws the rope, one block long and stretched, and the airship. */
    private void skySign() {
        BlockModelBuilder winch = part("sky_sign", "treated_planks").texture("rope", mcLoc("block/brown_wool")).texture("iron", mcLoc("block/iron_block"));
        box(winch, "#metal", 2, 0, 2, 14, 2, 14);
        box(winch, "#metal", 2, 2, 5, 4, 11, 11);
        box(winch, "#metal", 12, 2, 5, 14, 11, 11);
        box(winch, "#rope", 4, 4, 5, 12, 10, 11);
        box(winch, "#iron", 1, 6, 7, 2, 8, 9);
        box(winch, "#iron", 14, 6, 7, 15, 8, 9);
        horizontalBlock(ModBlocks.SKY_SIGN.get(), state -> winch);
        box(part("sky_sign_rope", "treated_planks").texture("rope", mcLoc("block/brown_wool")), "#rope", 7.5F, 0, 7.5F, 8.5F, 16, 8.5F);
    }

    private void speaker() {
        BlockModelBuilder model = part("speaker", "treated_planks").texture("front", modLoc("block/speaker"));
        model.element().from(2, 2, 11).to(14, 14, 16).allFaces((face, builder) -> builder.texture(face == Direction.NORTH ? "#front" : "#metal")).end();
        directional(ModBlocks.SPEAKER.get(), state -> model);
    }

    private void alarm() {
        ModelFile off = alarm("alarm"), on = alarm("alarm_on");
        directional(ModBlocks.ALARM.get(), state -> state.getValue(AlarmBlock.POWERED) ? on : off);
    }

    /** A steel foot with a lens on it. */
    private ModelFile alarm(String name) {
        BlockModelBuilder model = part(name, "machine_casing").texture("lens", modLoc("block/" + name));
        box(model, "#metal", 4, 4, 13, 12, 12, 16);
        box(model, "#lens", 5, 5, 10, 11, 11, 13);
        box(model, "#lens", 6, 6, 9, 10, 10, 10);
        return model;
    }

    private static void everyWay(MultiPartBlockStateBuilder block, ModelFile model, IntegerProperty property, int value) {
        for (Direction facing : Direction.values()) {
            block.part().modelFile(model).rotationX(facing == Direction.UP ? 270 : facing == Direction.DOWN ? 90 : 0)
                    .rotationY(facing.getAxis().isVertical() ? 0 : (int) facing.getOpposite().toYRot()).addModel()
                    .condition(GaugeBlock.FACING, facing).condition(property, value).end();
        }
    }

    private void radio() {
        ModelFile off = radio("radio", "radio_front"), on = radio("radio_on", "radio_front_on");
        horizontalBlock(ModBlocks.RADIO.get(), state -> state.getValue(RadioBlock.POWER) > 0 ? on : off);
    }

    /** The knobs are tinted, each with an index of its own. */
    private ModelFile radio(String name, String front) {
        BlockModelBuilder model = part(name, "radio_side").texture("front", modLoc("block/" + front)).texture("knob", modLoc("block/radio_knob")).texture("iron", mcLoc("block/iron_block"));
        model.element().from(1, 0, 4).to(15, 10, 12).allFaces((face, builder) -> {
            if (face == Direction.NORTH) {
                builder.uvs(1, 6, 15, 16);
            }
            builder.texture(face == Direction.NORTH ? "#front" : "#metal");
        }).end();
        box(model, "#iron", 12, 10, 9, 13, 16, 10); // the aerial
        for (int i = 0; i < RadioBlock.KNOBS; i++) {
            int knob = i;
            float x = 11 - 4 * i;
            model.element().from(x, 1, 3).to(x + 2, 3, 4).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).texture("#knob").tintindex(knob)).end();
        }
        return model;
    }

    /** Models turn in steps of 22.5 degrees up to 45, so the flattest barrel is one that lies, and the others stand. */
    private void steamCannon() {
        ModelFile[] models = new ModelFile[5];
        for (int aim = 1; aim <= 4; aim++) {
            BlockModelBuilder model = part("steam_cannon_" + aim, "bronze_casing").texture("dark", mcLoc("block/coal_block"));
            box(model, "#metal", 1, 0, 1, 15, 3, 15);
            box(model, "#metal", 2, 3, 5, 4, 11, 11);
            box(model, "#metal", 12, 3, 5, 14, 11, 11);
            float angle = aim == 1 ? 22.5F : 22.5F * (aim - 4);
            if (aim == 1) {
                box(model, angle, "#metal", 4, 4, -5, 12, 12, 13);
                box(model, angle, "#metal", 3.5F, 3.5F, -6, 12.5F, 12.5F, -3);
                box(model, angle, "#dark", 5.5F, 5.5F, -6.1F, 10.5F, 10.5F, -5.9F);
            } else {
                box(model, angle, "#metal", 4, 3, 4, 12, 21, 12);
                box(model, angle, "#metal", 3.5F, 19, 3.5F, 12.5F, 22, 12.5F);
                box(model, angle, "#dark", 5.5F, 21.9F, 5.5F, 10.5F, 22.1F, 10.5F);
            }
            models[aim] = model;
        }
        getVariantBuilder(ModBlocks.STEAM_CANNON.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(models[state.getValue(SteamCannonBlock.AIM)])
                .rotationY((int) state.getValue(SteamCannonBlock.FACING).getOpposite().toYRot()).build(), SteamCannonBlock.POWERED);
    }

    /** The renderer hangs lights and flags on the strings, white until it colours them. */
    private void garlands() {
        BlockModelBuilder hook = models().withExistingParent("garland_hook", mcLoc("block/block")).texture("particle", "#iron").texture("iron", mcLoc("block/iron_block"));
        box(hook, "#iron", 6, 6, 15, 10, 10, 16);
        box(hook, "#iron", 7.5F, 7.5F, 8, 8.5F, 8.5F, 15);
        box(hook, "#iron", 7.5F, 8.5F, 7.5F, 8.5F, 9.5F, 8.5F);
        directional(ModBlocks.GARLAND_HOOK.get(), state -> hook, GarlandHookBlock.LIT, GarlandHookBlock.POWERED);
        box(models().withExistingParent("garland_string", mcLoc("block/block")).texture("particle", "#dark").texture("dark", mcLoc("block/black_wool")), "#dark", 7.6F, 0, 7.6F, 8.4F, 16, 8.4F);
        BlockModelBuilder bulb = models().withExistingParent("garland_bulb", mcLoc("block/block")).texture("particle", "#white").texture("white", mcLoc("block/white_concrete"));
        box(bulb, "#white", 6, 3, 6, 10, 7, 10);
        tint(bulb);
        bulb.texture("cap", mcLoc("block/coal_block"));
        box(bulb, "#cap", 7, 7, 7, 9, 8.5F, 9);
        BlockModelBuilder flag = models().withExistingParent("garland_flag", mcLoc("block/block")).texture("particle", "#flag").texture("flag", modLoc("block/garland_flag"));
        flag.element().from(3, -2, 8).to(13, 8, 8).face(Direction.NORTH).uvs(3, 0, 13, 10).texture("#flag").end().face(Direction.SOUTH).uvs(3, 0, 13, 10).texture("#flag").end().end();
        tint(flag);
    }

    /** The renderer draws the wheel, the arm, the ropes and the cabin, which is 13 pixels too low here: a model ends at 32. */
    private void cableCar() {
        BlockModelBuilder station = part("cable_car_station", "steel_block");
        box(station, "#metal", 0, 0, 0, 16, 9, 16);
        box(station, "#metal", 3, 9, 3, 13, 11, 13);
        box(station, "#metal", 6, 11, 6, 10, 13, 10);
        simpleBlock(ModBlocks.CABLE_CAR_STATION.get(), station);
        BlockModelBuilder pylon = part("cable_pylon", "steel_block");
        box(pylon, "#metal", 5, 0, 5, 11, 16, 11);
        simpleBlock(ModBlocks.CABLE_PYLON.get(), pylon);
        BlockModelBuilder arm = part("cable_pylon_arm", "steel_block").texture("iron", mcLoc("block/iron_block"));
        largeBox(arm, "#metal", -16, 15.5F, 6, 32, 18.5F, 10);
        largeBox(arm, "#iron", -16, 14, 4, -14, 16, 12);
        largeBox(arm, "#iron", 30, 14, 4, 32, 16, 12);
        box(part("steel_rope", "steel_block"), "#metal", 7.5F, 0, 7.5F, 8.5F, 16, 8.5F);
        BlockModelBuilder wheel = part("cable_car_wheel", "steel_block").texture("iron", mcLoc("block/iron_block")).texture("red", mcLoc("block/red_wool"));
        largeBox(wheel, "#red", -14, 13.5F, 7, 30, 15.5F, 9);
        largeBox(wheel, "#red", 7, 13.5F, -14, 9, 15.5F, 30);
        for (int angle : new int[] {0, 45}) { // the rim, with eight sides
            for (float[] side : new float[][] {{-16, -1.5F, -13.5F, 17.5F}, {29.5F, -1.5F, 32, 17.5F}, {-1.5F, -16, 17.5F, -13.5F}, {-1.5F, 29.5F, 17.5F, 32}}) {
                wheel.element().from(side[0], 13, side[1]).to(side[2], 16, side[3]).rotation().origin(8, 8, 8).axis(Direction.Axis.Y).angle(angle).end()
                        .allFaces((face, builder) -> builder.uvs(0, 0, 16, 3).texture("#iron")).end();
            }
        }
        BlockModelBuilder cabin = part("cable_car", "steel_block").texture("wood", mcLoc("block/oak_planks")).texture("iron", mcLoc("block/iron_block")).texture("floor", modLoc("block/treated_planks"))
                .texture("glass", mcLoc("block/glass"));
        largeBox(cabin, "#floor", -7, -13, -7, 23, -11.5F, 23);
        largeBox(cabin, "#metal", -7, 18, -7, 23, 20.5F, 23);
        largeBox(cabin, "#iron", -3, 20.5F, -3, 19, 21.5F, 19);
        for (int far : new int[] {-7, 22}) {
            largeBox(cabin, "#wood", far, -11.5F, -6, far + 1, 0, 22);
            largeBox(cabin, "#wood", -6, -11.5F, far, 22, 0, far + 1);
            largeBox(cabin, "#iron", far, 0, -6, far + 1, 1, 22);
            largeBox(cabin, "#iron", -6, 0, far, 22, 1, far + 1);
            largeBox(cabin, "#iron", far, 0, 7.5F, far + 1, 18, 8.5F);
            largeBox(cabin, "#iron", 7.5F, 0, far, 8.5F, 18, far + 1);
            for (int other : new int[] {-7, 22}) {
                largeBox(cabin, "#iron", far, -11.5F, other, far + 1, 18, other + 1);
            }
        }
        largeBox(cabin, "#metal", 7, 21.5F, 6, 9, 31, 10);
        largeBox(cabin, "#iron", 6.5F, 30, 3, 9.5F, 32, 13);
    }

    /** Wires end 14.4 above the ground: in the middle of a telegraph, and at both ends of the arm of a pole. */
    private void telegraph() {
        box(part("telegraph_wire", "copper_cable"), "#metal", 7.5F, 0, 7.5F, 8.5F, 16, 8.5F);
        BlockModelBuilder pole = part("telegraph_pole", "treated_planks").texture("wood", mcLoc("block/oak_log")).texture("white", mcLoc("block/quartz_block_side"));
        box(pole, "#wood", 6.5F, 0, 6.5F, 9.5F, 16, 9.5F);
        box(pole, "#metal", 0.5F, 10, 7, 15.5F, 12, 9);
        for (int x : new int[] {2, 14}) {
            box(pole, "#white", x - 1, 12, 7, x + 1, 14, 9);
            box(pole, "#white", x - 0.5F, 14, 7.5F, x + 0.5F, 15, 8.5F);
        }
        getVariantBuilder(ModBlocks.TELEGRAPH_POLE.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(pole).rotationY(state.getValue(TelegraphPoleBlock.AXIS) == Direction.Axis.X ? 0 : 90).build());
        ModelFile[] models = new ModelFile[4];
        for (int i = 0; i < models.length; i++) {
            boolean sends = (i & 1) != 0, hears = (i & 2) != 0;
            BlockModelBuilder model = part("telegraph" + (sends ? "_sends" : "") + (hears ? "_hears" : ""), "treated_planks").texture("brass", mcLoc("block/gold_block")).texture("iron", mcLoc("block/iron_block"))
                    .texture("white", mcLoc("block/quartz_block_side")).texture("black", mcLoc("block/black_wool")).texture("coil", mcLoc("block/red_wool")).texture("lamp", mcLoc(hears ? "block/redstone_block" : "block/red_nether_bricks"));
            box(model, "#metal", 1, 0, 1, 15, 2, 15);
            box(model, "#brass", 10.5F, 2, 4, 12.5F, 4, 6); // the key
            float down = sends ? 1 : 0;
            box(model, "#brass", 11, 4 - down, 2, 12, 4.5F - down, 9);
            box(model, "#black", 10.5F, 4.5F - down, 1.5F, 12.5F, 5.5F - down, 3.5F);
            box(model, "#coil", 3, 2, 3, 5, 5, 5); // the sounder
            box(model, "#coil", 3, 2, 6, 5, 5, 8);
            box(model, "#iron", 3.5F, hears ? 5 : 5.5F, 2.5F, 4.5F, hears ? 5.5F : 6, 9.5F);
            box(model, "#brass", 3.5F, 2, 9, 4.5F, 6.5F, 10);
            box(model, "#lamp", 7, 2, 2.5F, 9, 3.5F, 4.5F);
            box(model, "#metal", 7, 2, 7, 9, 12, 9); // the mast
            box(model, "#white", 7, 12, 7, 9, 14, 9);
            box(model, "#white", 7.5F, 14, 7.5F, 8.5F, 15, 8.5F);
            models[i] = model;
        }
        horizontalBlock(ModBlocks.TELEGRAPH.get(), state -> models[(state.getValue(TelegraphBlock.SENDS) ? 1 : 0) + (state.getValue(TelegraphBlock.POWERED) ? 2 : 0)]);
    }

    private void zipPost() {
        BlockModelBuilder model = part("zip_post", "treated_planks").texture("iron", mcLoc("block/iron_block")).texture("rope", modLoc("block/rope"));
        box(model, "#metal", 6, 0, 6, 10, 16, 10);
        box(model, "#iron", 5.5F, 11, 5.5F, 10.5F, 12, 10.5F);
        box(model, "#rope", 5.25F, 13.25F, 5.25F, 10.75F, 15.5F, 10.75F);
        simpleBlock(ModBlocks.ZIP_POST.get(), model);
    }

    /** White, the game colours them. The item is a piece that goes on at both ends, with the red inside showing. */
    private void redstoneCables() {
        BlockModelBuilder middle = part("redstone_cable", "redstone_cable"), arm = part("redstone_cable_arm", "redstone_cable"), item = part("redstone_cable_item", "redstone_cable");
        box(middle, "#metal", 6, 6, 6, 10, 10, 10);
        box(arm, "#metal", 6, 6, 0, 10, 10, 6);
        box(item, "#metal", 6, 6, 1, 10, 10, 15);
        Stream.of(middle, arm, item).forEach(ModBlockStateProvider::tint);
        item.texture("core", mcLoc("block/redstone_block"));
        box(item, "#core", 7, 7, 0, 9, 9, 16);
        ModBlocks.REDSTONE_CABLES.values().forEach(cable -> arms(getMultipartBuilder(cable.get()).part().modelFile(middle).addModel().end(), arm));
    }

    private void neonTubes() {
        Map<Boolean, ModelFile> lit = Map.of(false, neonTube("neon_tube", false, true), true, neonTube("neon_tube_turned", true, true)),
                dark = Map.of(false, neonTube("neon_tube_off", false, false), true, neonTube("neon_tube_turned_off", true, false));
        ModBlocks.NEON_TUBES.values().forEach(tube -> directional(tube.get(), state -> (state.getValue(NeonTubeBlock.LIT) ? lit : dark).get(state.getValue(NeonTubeBlock.TURNED))));
    }

    /** White, the game colours it; only the line in the middle stays white. */
    private ModelFile neonTube(String name, boolean upright, boolean lit) {
        BlockModelBuilder model = part(name, lit ? "neon_tube" : "neon_tube_off");
        if (upright) {
            model.element().from(6, 0, 13).to(10, 16, 16).allFaces((face, builder) -> builder.uvs(0, 6, 16, 10).rotation(ModelBuilder.FaceRotation.CLOCKWISE_90).texture("#metal")).end();
        } else {
            box(model, "#metal", 0, 6, 13, 16, 10, 16);
        }
        tint(model);
        if (lit) {
            model.texture("core", mcLoc("block/white_concrete"));
            model.element().from(upright ? 7.5F : 0, upright ? 0 : 7.5F, 12.9F).to(upright ? 8.5F : 16, upright ? 16 : 8.5F, 13).face(Direction.NORTH).texture("#core").end().end();
        }
        return model;
    }

    /** The renderer draws the gun, with its middle on the foot. The item shows both. */
    /** Two horns on a post, with a lamp that is on during a raid. */
    private void raidSiren() {
        ModelFile off = raidSiren("raid_siren", "redstone_lamp"), on = raidSiren("raid_siren_on", "redstone_lamp_on");
        horizontalBlock(ModBlocks.RAID_SIREN.get(), state -> state.getValue(RaidSirenBlock.LIT) ? on : off);
    }

    private ModelFile raidSiren(String name, String lamp) {
        BlockModelBuilder model = part(name, "raid_siren").texture("mouth", modLoc("block/raid_siren_mouth")).texture("post", mcLoc("block/anvil")).texture("lamp", mcLoc("block/" + lamp));
        box(model, "#post", 2, 0, 2, 14, 2, 14);
        box(model, "#metal", 4, 2, 4, 12, 3, 12);
        box(model, "#post", 6.5F, 3, 6.5F, 9.5F, 10, 9.5F);
        box(model, "#metal", 5, 9, 5, 11, 14, 11);
        box(model, "#metal", 3, 9.5F, 5.5F, 13, 13.5F, 10.5F);
        for (float x : new float[] {0, 13}) {
            model.element().from(x, 7.5F, 3.5F).to(x + 3, 15.5F, 12.5F).allFaces((face, builder) -> builder.uvs(0, 0, face.getAxis() == Direction.Axis.X ? 16 : 5, 16)
                    .texture(face == (x == 0 ? Direction.WEST : Direction.EAST) ? "#mouth" : "#metal")).end();
        }
        box(model, "#lamp", 6.5F, 14, 6.5F, 9.5F, 16, 9.5F);
        return model;
    }

    private void sentryGun() {
        BlockModelBuilder foot = part("sentry_gun", "machine_casing"), gun = part("sentry_gun_top", "machine_casing"), item = part("sentry_gun_item", "machine_casing");
        for (BlockModelBuilder model : List.of(foot, item)) {
            box(model, "#metal", 2, 0, 2, 14, 3, 14);
            box(model, "#metal", 6, 3, 6, 10, 9, 10);
        }
        simpleBlock(ModBlocks.SENTRY_GUN.get(), foot);
        for (BlockModelBuilder model : List.of(gun, item)) {
            int up = model == gun ? 0 : 3;
            model.texture("dark", mcLoc("block/coal_block")).texture("light", mcLoc("block/redstone_block"));
            box(model, "#metal", 5, 5 + up, 4, 11, 11 + up, 12);
            largeBox(model, "#dark", 7, 7 + up, -4, 9, 9 + up, 4);
            largeBox(model, "#dark", 6.5F, 6.5F + up, -5, 9.5F, 9.5F + up, -3);
            box(model, "#dark", 11, 5 + up, 6, 13, 10 + up, 11);
            box(model, "#light", 7, 11 + up, 5, 9, 12 + up, 7);
        }
    }

    /** The renderer turns the lamp around the middle of its model. */
    /** The renderer draws the mirror, which turns around the top of the post. */
    private void heliostat() {
        BlockModelBuilder post = part("heliostat", "machine_casing"), item = part("heliostat_item", "machine_casing");
        for (BlockModelBuilder model : List.of(post, item)) {
            box(model, "#metal", 4, 0, 4, 12, 2, 12);
            box(model, "#metal", 7, 2, 7, 9, 13, 9);
        }
        simpleBlock(ModBlocks.HELIOSTAT.get(), post);
        mirror(part("heliostat_mirror", "aluminium_block"), 8);
        mirror(item, 13);
    }

    private void mirror(BlockModelBuilder model, int y) {
        model.texture("frame", modLoc("block/aluminium_block")).texture("mirror", modLoc("block/mirror"));
        box(model, "#frame", 1, y - 1, 1, 15, y, 15);
        model.element().from(1.5F, y, 1.5F).to(14.5F, y + 0.25F, 14.5F).face(Direction.UP).texture("#mirror").end().end();
    }

    private void searchlight() {
        BlockModelBuilder foot = part("searchlight", "machine_casing"), item = part("searchlight_item", "machine_casing");
        for (BlockModelBuilder model : List.of(foot, item)) {
            box(model, "#metal", 3, 0, 3, 13, 2, 13);
            box(model, "#metal", 6, 2, 6, 10, 5, 10);
        }
        simpleBlock(ModBlocks.SEARCHLIGHT.get(), foot);
        searchlightLamp(part("searchlight_lamp", "machine_casing"), false);
        searchlightLamp(part("searchlight_lamp_lit", "machine_casing"), true);
        searchlightLamp(item, true);
    }

    private void searchlightLamp(BlockModelBuilder lamp, boolean lit) {
        lamp.texture("dark", mcLoc("block/coal_block")).texture("lens", mcLoc(lit ? "block/sea_lantern" : "block/light_gray_wool"));
        box(lamp, "#dark", 3, 5, 3, 13, 13, 11);
        box(lamp, "#dark", 4, 4, 4, 12, 14, 10);
        box(lamp, "#metal", 5, 6, 11, 11, 12, 13);
        box(lamp, "#metal", 2, 4, 1, 14, 5, 3); // the ring around the lens
        box(lamp, "#metal", 2, 13, 1, 14, 14, 3);
        box(lamp, "#metal", 2, 5, 1, 3, 13, 3);
        box(lamp, "#metal", 13, 5, 1, 14, 13, 3);
        ModelBuilder<BlockModelBuilder>.ElementBuilder lens = lamp.element().from(3, 5, 2).to(13, 13, 3);
        if (lit) {
            lens.emissivity(15, 15).shade(false);
        }
        lens.face(Direction.NORTH).texture("#lens").end().end();
    }

    private void landMine() {
        BlockModelBuilder model = part("land_mine", "land_mine");
        box(model, "#metal", 3, 0, 3, 13, 1, 13);
        box(model, "#metal", 6, 1, 6, 10, 2, 10);
        simpleBlock(ModBlocks.LAND_MINE.get(), model);
    }

    /** Its front, where the signal comes out, is north. */
    private void logicPlate() {
        getVariantBuilder(ModBlocks.LOGIC_PLATE.get()).forAllStatesExcept(state -> {
            String name = "logic_plate_" + state.getValue(LogicPlateBlock.MODE).getSerializedName() + (state.getValue(LogicPlateBlock.POWERED) ? "_on" : "");
            BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("particle", "#top").texture("top", modLoc("block/" + name)).texture("side", mcLoc("block/smooth_stone"));
            if (model.getElementCount() == 0) {
                model.element().from(0, 0, 0).to(16, 2, 16).allFaces((face, builder) -> builder.texture(face == Direction.UP ? "#top" : "#side").cullface(face == Direction.UP ? null : face)).end();
            }
            return ConfiguredModel.builder().modelFile(model).rotationY((int) state.getValue(LogicPlateBlock.FACING).toYRot()).build();
        }, LogicPlateBlock.INPUT, LogicPlateBlock.TIME);
    }

    /** Only a bar along every edge that isn't shared with more of the same glass. */
    private void hardenedGlass() {
        BlockModelBuilder all = glassEdges("hardened_glass");
        MultiPartBlockStateBuilder glass = getMultipartBuilder(ModBlocks.HARDENED_GLASS.get());
        Direction[] sides = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (Direction upright : new Direction[] {Direction.DOWN, Direction.UP}) {
            int y = upright == Direction.DOWN ? 0 : 15;
            ModelFile edge = box(glassEdges("hardened_glass_" + upright.getSerializedName()), 0, y, 0, 16, y + 1, 1);
            for (int i = 0; i < sides.length; i++) {
                glass.part().modelFile(edge).rotationY(90 * i).addModel().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(sides[i]), false).condition(PipeBlock.PROPERTY_BY_DIRECTION.get(upright), false).end();
            }
            box(all, 0, y, 0, 16, y + 1, 1);
            box(all, 0, y, 15, 16, y + 1, 16);
            box(all, 0, y, 1, 1, y + 1, 15);
            box(all, 15, y, 1, 16, y + 1, 15);
        }
        ModelFile corner = box(glassEdges("hardened_glass_corner"), 0, 0, 0, 1, 16, 1); // of north and west
        for (int i = 0; i < sides.length; i++) {
            glass.part().modelFile(corner).rotationY(90 * i).addModel().condition(PipeBlock.PROPERTY_BY_DIRECTION.get(sides[i]), false)
                    .condition(PipeBlock.PROPERTY_BY_DIRECTION.get(sides[(i + 3) % 4]), false).end();
        }
        for (int x : new int[] {0, 15}) {
            for (int z : new int[] {0, 15}) {
                box(all, x, 1, z, x + 1, 15, z + 1);
            }
        }
    }

    private BlockModelBuilder glassEdges(String name) {
        return models().withExistingParent(name, mcLoc("block/block")).texture("particle", modLoc("block/hardened_glass")).texture("rim", modLoc("block/hardened_glass"));
    }

    private static BlockModelBuilder box(BlockModelBuilder model, float x1, float y1, float z1, float x2, float y2, float z2) {
        box(model, "#rim", x1, y1, z1, x2, y2, z2);
        return model;
    }

    /** The renderer draws both, and makes the cloth bigger. */
    private void steamboat() {
        BlockModelBuilder hull = part("steamboat_hull", "treated_planks").texture("iron", mcLoc("block/iron_block")).texture("copper", mcLoc("block/copper_block")).texture("dark", mcLoc("block/coal_block"))
                .texture("deck", mcLoc("block/oak_planks")).texture("red", mcLoc("block/red_wool")).texture("white", mcLoc("block/white_wool"));
        int[][] outline = {{-4, -6, 20, 24}, {-2, -10, 18, -6}, {1, -13, 15, -10}, {5, -16, 11, -13}, {-2, 24, 18, 28}}; // round at the bow
        for (int[] o : outline) {
            largeBox(hull, "#red", o[0] + 1, 0, o[1], o[2] - 1, 4, o[3]);
            largeBox(hull, "#metal", o[0], 4, o[1], o[2], 7, o[3]);
            largeBox(hull, "#deck", o[0], 7, o[1], o[2], 8, o[3]);
            for (int x : new int[] {o[0], o[2] - 1}) { // the side, with a white edge
                largeBox(hull, "#metal", x, 8, o[1], x + 1, 11, o[3]);
                largeBox(hull, "#white", x == o[0] ? x - 0.5F : x, 11, o[1], x == o[0] ? x + 1 : x + 1.5F, 12, o[3]);
            }
        }
        for (int[] o : new int[][] {{5, -16, 11, -15}, {1, -13, 5, -12}, {11, -13, 15, -12}, {-2, -10, 1, -9}, {15, -10, 18, -9}, {-4, -6, -2, -5}, {18, -6, 20, -5}, {-4, 23, -2, 24}, {18, 23, 20, 24}, {-2, 27, 18, 28}}) {
            largeBox(hull, "#metal", o[0], 8, o[1], o[2], 11, o[3]); // and across, where it gets narrower
            largeBox(hull, "#white", o[0], 11, o[1], o[2], 12, o[3]);
        }
        largeBox(hull, "#copper", 3, 9, -8, 13, 18, 5); // the boiler, lying
        for (int z : new int[] {-7, 3}) {
            largeBox(hull, "#iron", 2.5F, 8, z, 13.5F, 18.5F, z + 1);
        }
        largeBox(hull, "#dark", 5, 9.5F, 5, 11, 13.5F, 5.2F); // its door
        largeBox(hull, "#dark", 5, 18, -5, 11, 32, 1); // the funnel, with a red ring
        largeBox(hull, "#red", 4.5F, 25, -5.5F, 11.5F, 28, 1.5F);
        largeBox(hull, "#deck", 3, 8, 14, 13, 12, 20); // the bench
        for (int x : new int[] {-3, 18}) { // the roof over it
            for (int z : new int[] {9, 25}) {
                largeBox(hull, "#metal", Math.min(x, 17), 8, z, Math.min(x, 17) + 1, 31, z + 1);
            }
        }
        largeBox(hull, "#white", -4, 31, 7, 20, 32, 28);
        for (int x : new int[] {-10, 20}) { // the boxes over the wheels
            largeBox(hull, "#metal", x, 12, -1, x + 6, 16, 17);
            largeBox(hull, "#white", x, 16, 2, x + 6, 17, 14);
        }
        BlockModelBuilder wheel = part("steamboat_wheel", "treated_planks").texture("iron", mcLoc("block/iron_block"));
        box(wheel, "#iron", 5, 7, 7, 11, 9, 9);
        for (int angle : new int[] {0, 45}) {
            box(wheel, angle, "#metal", 6, 0, 7.5F, 10, 16, 8.5F);
            box(wheel, angle, "#metal", 6, 7.5F, 0, 10, 8.5F, 16);
        }
    }

    /** A lamp in glass under a small roof. The renderer adds the beam. */
    private void lighthouse() {
        ModelFile[] models = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder lamp = part(lit == 1 ? "lighthouse_on" : "lighthouse", "machine_casing").renderType("cutout").texture("roof", mcLoc("block/red_wool")).texture("glass", mcLoc("block/glass"))
                    .texture("lamp", mcLoc(lit == 1 ? "block/redstone_lamp_on" : "block/redstone_lamp")).texture("lens", mcLoc("block/white_wool"));
            box(lamp, "#metal", 0, 0, 0, 16, 3, 16);
            box(lamp, "#lens", 4, 5, 4, 12, 11, 12);
            lamp.element(1).faces((side, face) -> face.tintindex(0));
            box(lamp, "#lamp", 5, 3, 5, 11, 13, 11);
            box(lamp, "#glass", 1, 3, 1, 15, 13, 15);
            box(lamp, "#roof", 0, 13, 0, 16, 14.5F, 16);
            box(lamp, "#roof", 4, 14.5F, 4, 12, 16, 12);
            models[lit] = lamp;
        }
        getVariantBuilder(ModBlocks.LIGHTHOUSE.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(models[state.getValue(LighthouseBlock.LIT) ? 1 : 0]).build(), DyedBlock.COLOUR);
    }

    /** The lamp hangs over the road in front of its post. */
    private void streetLamp() {
        ModelFile[] models = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder lamp = part(lit == 1 ? "street_lamp_on" : "street_lamp", "steel_beam").texture("dark", mcLoc("block/iron_block")).texture("lamp", mcLoc(lit == 1 ? "block/redstone_lamp_on" : "block/redstone_lamp"));
            box(lamp, "#metal", 6, 0, 6, 10, 13, 10);
            largeBox(lamp, "#metal", 7, 13, -9, 9, 15, 10);
            largeBox(lamp, "#dark", 4, 12, -15, 12, 15, -5);
            largeBox(lamp, "#lamp", 5, 11, -14, 11, 12, -6);
            models[lit] = lamp;
        }
        BlockModelBuilder post = part("street_lamp_post", "steel_beam");
        box(post, "#metal", 6, 0, 6, 10, 16, 10);
        horizontalBlock(ModBlocks.STREET_LAMP.get(), state -> state.getValue(StreetLampBlock.POST) ? post : models[state.getValue(StreetLampBlock.LIT) ? 1 : 0]);
    }

    /** A tube on three legs. Its eyepiece is at the front. */
    /** The renderer draws all that moves: arms from the middle to the right, and what is at their ends from the middle. */
    /** The beam is the block, the renderer draws the bell, and in the hand there are both. */
    /** Square, with a rim at the top; inside it is black. */
    private void smokestack() {
        BlockModelBuilder shaft = part("smokestack", "bronze_casing"), plinth = part("smokestack_foot", "bronze_casing"), rim = part("smokestack_top", "bronze_casing"), item = part("smokestack_item", "bronze_casing");
        for (BlockModelBuilder model : List.of(shaft, plinth, rim, item)) {
            model.texture("particle", mcLoc("block/bricks")).texture("brick", mcLoc("block/bricks")).texture("soot", mcLoc("block/coal_block")).texture("band", mcLoc("block/iron_block"));
        }
        for (BlockModelBuilder model : List.of(shaft, item)) {
            box(model, "#brick", 2, 0, 2, 14, 16, 14);
        }
        box(plinth, "#brick", 0, 0, 0, 16, 5, 16);
        box(plinth, "#band", 1, 5, 1, 15, 6, 15);
        for (BlockModelBuilder model : List.of(rim, item)) {
            box(model, "#band", 1.5F, 10, 1.5F, 14.5F, 11, 14.5F);
            box(model, "#brick", 1, 12, 1, 15, 16, 4);
            box(model, "#brick", 1, 12, 12, 15, 16, 15);
            box(model, "#brick", 1, 12, 4, 4, 16, 12);
            box(model, "#brick", 12, 12, 4, 15, 16, 12);
        }
        getMultipartBuilder(ModBlocks.SMOKESTACK.get()).part().modelFile(shaft).addModel().end()
                .part().modelFile(plinth).addModel().condition(SmokestackBlock.FOOT, true).end()
                .part().modelFile(rim).addModel().condition(SmokestackBlock.TOP, true).end();
        simpleBlockItem(ModBlocks.SMOKESTACK.get(), item);
    }

    private void towerBell() {
        BlockModelBuilder beam = part("tower_bell", "bronze_casing"), bell = part("tower_bell_bell", "bronze_casing"), item = part("tower_bell_item", "bronze_casing");
        for (BlockModelBuilder model : List.of(beam, bell, item)) {
            model.texture("wood", modLoc("block/treated_planks")).texture("bell", modLoc("block/tower_bell")).texture("iron", mcLoc("block/iron_block"));
        }
        for (BlockModelBuilder model : List.of(beam, item)) {
            box(model, "#wood", 0, 12, 5, 16, 16, 11);
            box(model, "#iron", 3, 11, 4, 5, 16, 12);
            box(model, "#iron", 11, 11, 4, 13, 16, 12);
        }
        for (BlockModelBuilder model : List.of(bell, item)) {
            largeBox(model, "#iron", 6, 9, 6, 10, 13, 10);
            largeBox(model, "#bell", 3, 5, 3, 13, 9, 13);
            largeBox(model, "#bell", 1, -5, 1, 15, 5, 15);
            largeBox(model, "#bell", -2, -9, -2, 18, -5, 18);
            largeBox(model, "#bell", -4, -12, -4, 20, -9, 20);
            largeBox(model, "#iron", 6, -15, 6, 10, -12, 10);
        }
        item.transforms().transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(0, 3.5F, 0).scale(0.42F).end().transform(ItemDisplayContext.GROUND).translation(0, 4, 0).scale(0.2F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0).translation(0, 4, 0).scale(0.25F).end().transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 45, 0).translation(0, 4, 0).scale(0.3F).end()
                .transform(ItemDisplayContext.FIXED).translation(0, 3, 0).scale(0.4F).end().end();
        getVariantBuilder(ModBlocks.TOWER_BELL.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(beam).rotationY(state.getValue(TowerBellBlock.AXIS) == Direction.Axis.X ? 0 : 90).build(),
                TowerBellBlock.POWERED, TowerBellBlock.STRIKES);
    }

    private void fountainJet() {
        BlockModelBuilder model = part("fountain_jet", "bronze_casing").texture("copper", mcLoc("block/copper_block"));
        box(model, "#copper", 4, 0, 4, 12, 3, 12);
        box(model, "#copper", 6, 3, 6, 10, 9, 10);
        simpleBlock(ModBlocks.FOUNTAIN_JET.get(), model);
    }

    private void hologramTable() {
        ModelFile[] models = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder model = part(lit == 0 ? "hologram_table" : "hologram_table_on", "machine_casing").texture("top", modLoc(lit == 0 ? "block/hologram_table_top" : "block/hologram_table_top_on"))
                    .texture("dark", mcLoc("block/coal_block"));
            box(model, "#metal", 2, 0, 2, 14, 2, 14);
            box(model, "#dark", 5, 2, 5, 11, 9, 11);
            model.element().from(0, 9, 0).to(16, 13, 16).allFaces((side, face) -> {
                if (side.getAxis().isVertical()) {
                    face.uvs(0, 0, 16, 16).texture(side == Direction.UP ? "#top" : "#metal");
                } else {
                    face.uvs(0, 0, 16, 4).texture("#metal");
                }
            }).end();
            models[lit] = model;
        }
        getVariantBuilder(ModBlocks.HOLOGRAM_TABLE.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(models[state.getValue(HologramTableBlock.LIT) ? 1 : 0]).build(), HologramTableBlock.ZOOM);
    }

    private void waterSlide() {
        Map<WaterSlideBlock.Shape, ModelFile> models = new EnumMap<>(WaterSlideBlock.Shape.class);
        for (WaterSlideBlock.Shape shape : WaterSlideBlock.Shape.values()) {
            models.put(shape, waterSlide(shape));
        }
        getVariantBuilder(ModBlocks.WATER_SLIDE.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(models.get(state.getValue(WaterSlideBlock.SHAPE)))
                .rotationY(((int) state.getValue(WaterSlideBlock.FACING).toYRot() + 180) % 360).build(), WaterSlideBlock.COLOUR);
    }

    /** Flowing north. The slope is a flat one, half as high because {@code rescale} and the angle make it twice as high again. */
    private ModelFile waterSlide(WaterSlideBlock.Shape shape) {
        BlockModelBuilder slide = models().withExistingParent("water_slide_" + shape.getSerializedName(), mcLoc("block/block")).renderType("translucent").texture("particle", modLoc("block/car_paint"))
                .texture("paint", modLoc("block/car_paint")).texture("water", mcLoc("block/water_flow"));
        boolean slope = shape == WaterSlideBlock.Shape.SLOPE, left = shape == WaterSlideBlock.Shape.LEFT, right = shape == WaterSlideBlock.Shape.RIGHT;
        float base = slope ? 8 : 0, high = slope ? 0.5F : 1;
        slidePart(slide, slope, 0, base, 0, 16, base + 2 * high, 16);
        float from = base + 2 * high, to = base + 9 * high;
        if (!left) {
            slidePart(slide, slope, 0, from, 0, 2, to, 16);
        }
        if (!right) {
            slidePart(slide, slope, 14, from, 0, 16, to, 16);
        }
        if (left || right) {
            slidePart(slide, false, left ? 0 : 2, from, 14, left ? 14 : 16, to, 16);
            slidePart(slide, false, left ? 0 : 14, from, 0, left ? 2 : 16, to, 2); // the inner corner
            float x = left ? 12 : 4;
            slide.element().from(x - 3.5F, from, 12).to(x + 3.5F, to - 0.1F, 13).rotation().origin(x, 8, 12).axis(Direction.Axis.Y).angle(left ? 45 : -45).end()
                    .allFaces((face, builder) -> builder.texture("#paint").tintindex(0)); // and the outer one, cut off
        }
        ModelBuilder<BlockModelBuilder>.ElementBuilder water = slide.element().from(left ? 0 : 2, from, 0).to(right ? 16 : 14, from + high, left || right ? 14 : 16);
        if (slope) {
            water.rotation().origin(8, 8, 8).axis(Direction.Axis.X).angle(-45).rescale(true).end();
        }
        water.face(Direction.UP).texture("#water").uvs(0, 0, 8, 8).rotation(ModelBuilder.FaceRotation.UPSIDE_DOWN).tintindex(1).end().end();
        return slide;
    }

    private static void slidePart(BlockModelBuilder slide, boolean slope, float x0, float y0, float z0, float x1, float y1, float z1) {
        ModelBuilder<BlockModelBuilder>.ElementBuilder part = slide.element().from(x0, y0, z0).to(x1, y1, z1);
        if (slope) {
            part.rotation().origin(8, 8, 8).axis(Direction.Axis.X).angle(-45).rescale(true).end();
        }
        part.allFaces((face, builder) -> builder.texture("#paint").tintindex(0)).end();
    }

    /** A little house with a dial; the renderer draws the hands and the pendulum. */
    private void cuckooClock() {
        BlockModelBuilder[] models = new BlockModelBuilder[2];
        for (int open = 0; open <= 1; open++) {
            BlockModelBuilder model = models().withExistingParent(open == 1 ? "cuckoo_clock_open" : "cuckoo_clock", mcLoc("block/block")).texture("particle", mcLoc("block/spruce_planks")).texture("wood", mcLoc("block/oak_planks"))
                    .texture("roof", mcLoc("block/spruce_planks")).texture("door", mcLoc("block/red_wool")).texture("dial", mcLoc("block/white_wool")).texture("rim", mcLoc("block/gold_block")).texture("iron", mcLoc("block/iron_block")).texture("hole", mcLoc("block/coal_block"));
            box(model, "#wood", 4, 4, 10, 12, 11, 16);
            box(model, "#wood", 5, 11, 10, 11, 12.5F, 16);
            box(model, "#wood", 6, 12.5F, 10, 10, 13.7F, 16);
            box(model, "#roof", 3.5F, 3.3F, 9.5F, 12.5F, 4.3F, 16);
            for (int side = -1; side <= 1; side += 2) { // from the ridge down
                float from = side < 0 ? 0 : 7.5F;
                model.element().from(from, 14, 8.5F).to(from + 8.5F, 15, 16).rotation().origin(8, 15, 8).axis(Direction.Axis.Z).angle(-45 * side).end().allFaces((face, builder) -> builder.texture("#roof")).end();
            }
            box(model, "#rim", 5, 5, 9.8F, 11, 10, 10);
            box(model, "#dial", 5.5F, 5.3F, 9.6F, 10.5F, 9.7F, 10);
            box(model, "#hole", 6.6F, 10.4F, 9.8F, 9.4F, 13, 10);
            for (float x : new float[] {5, 10.2F}) { // the weights
                box(model, "#iron", x + 0.2F, 1.5F, 11.8F, x + 0.4F, 3.5F, 12);
                box(model, "#roof", x - 0.2F, 0, 11.4F, x + 0.8F, 2, 12.4F);
            }
            if (open == 0) {
                box(model, "#door", 6.6F, 10.4F, 9.6F, 7.9F, 13, 9.8F);
                box(model, "#door", 8.1F, 10.4F, 9.6F, 9.4F, 13, 9.8F);
            } else {
                model.texture("bird", mcLoc("block/light_blue_wool")).texture("belly", mcLoc("block/yellow_wool")).texture("beak", mcLoc("block/orange_wool"));
                box(model, "#door", 6.3F, 10.4F, 8.3F, 6.6F, 13, 9.8F);
                box(model, "#door", 9.4F, 10.4F, 8.3F, 9.7F, 13, 9.8F);
                box(model, "#iron", 7.7F, 10.5F, 7, 8.3F, 10.8F, 9.8F); // what it stands on
                box(model, "#belly", 7.2F, 10.8F, 6.4F, 8.8F, 11.5F, 8.8F);
                box(model, "#bird", 7.2F, 11.5F, 6.4F, 8.8F, 12.2F, 9.4F);
                box(model, "#bird", 7.3F, 12.2F, 5.8F, 8.7F, 13.4F, 7.2F);
                box(model, "#beak", 7.7F, 12.5F, 4.8F, 8.3F, 12.9F, 5.8F);
                box(model, "#hole", 7.2F, 12.8F, 6.1F, 7.3F, 13.1F, 6.4F); // eyes
                box(model, "#hole", 8.7F, 12.8F, 6.1F, 8.8F, 13.1F, 6.4F);
            }
            models[open] = model;
        }
        directional(ModBlocks.CUCKOO_CLOCK.get(), state -> models[state.getValue(CuckooClockBlock.OPEN) ? 1 : 0]);
        BlockModelBuilder pendulum = models().withExistingParent("cuckoo_clock_pendulum", mcLoc("block/block")).texture("particle", mcLoc("block/gold_block")).texture("gold", mcLoc("block/gold_block"));
        box(pendulum, "#gold", 7.8F, 1.5F, 13, 8.2F, 4.5F, 13.3F);
        box(pendulum, "#gold", 7, 0.3F, 12.8F, 9, 2.3F, 13.5F);
    }

    /** The post; the renderer draws the rest. */
    private void carousel() {
        BlockModelBuilder post = models().withExistingParent("carousel", mcLoc("block/block")).texture("particle", mcLoc("block/oak_planks")).texture("gold", mcLoc("block/gold_block")).texture("white", mcLoc("block/white_wool"));
        box(post, "#gold", 3, 1, 3, 13, 3, 13);
        box(post, "#white", 4.8F, 3, 4.8F, 11.2F, 14, 11.2F);
        box(post, "#gold", 4, 14, 4, 12, 16, 12);
        simpleBlock(ModBlocks.CAROUSEL.get(), post);
    }

    /** The foot; the renderer draws the arm. */
    private void robotArm() {
        BlockModelBuilder foot = armModel("robot_arm");
        box(foot, "#metal", 1, 0, 1, 15, 4, 15);
        box(foot, "#paint", 4, 4, 4, 12, 13, 12);
        box(foot, "#dark", 5, 13, 5, 11, 15, 11);
        horizontalBlock(ModBlocks.ROBOT_ARM.get(), state -> foot);
        BlockModelBuilder link = armModel("robot_arm_link");
        box(link, "#paint", 6.5F, 1, 6.5F, 9.5F, 15, 9.5F);
        box(link, "#dark", 6, 0, 6, 10, 1.5F, 10);
        box(link, "#dark", 6, 14.5F, 6, 10, 16, 10);
        claw(armModel("robot_arm_claw"), 0, 0);
        BlockModelBuilder item = armModel("robot_arm_item");
        box(item, "#metal", 3, 0, 5, 13, 3, 15);
        box(item, "#paint", 6, 3, 8, 10, 7, 12);
        box(item, "#paint", 7, 7, 9, 9, 15, 11);
        box(item, "#paint", 7, 13, 1, 9, 15, 9);
        claw(item, 3, -6);
    }

    private BlockModelBuilder armModel(String name) {
        return part(name, "machine_casing").texture("paint", modLoc("block/robot_arm")).texture("dark", mcLoc("block/coal_block"));
    }

    private static void claw(BlockModelBuilder model, float up, float back) {
        box(model, "#dark", 5, up + 7, back + 7, 11, up + 9, back + 9);
        box(model, "#dark", 5, up + 3, back + 7, 6, up + 7, back + 9);
        box(model, "#dark", 10, up + 3, back + 7, 11, up + 7, back + 9);
    }

    /** The renderer draws all of it. */
    private void swing() {
        BlockModelBuilder seat = swingSeat("swing", 7), item = swingSeat("swing_item", 1);
        for (int x : new int[] {1, 14}) {
            item.element().from(x, 3, 7.5F).to(x + 1, 16, 8.5F).allFaces((face, builder) -> builder.uvs(0, 0, 1, face.getAxis().isVertical() ? 1 : 13).texture("#rope")).end();
        }
        horizontalBlock(ModBlocks.SWING.get(), state -> seat);
    }

    private BlockModelBuilder swingSeat(String name, float bottom) {
        BlockModelBuilder seat = models().withExistingParent(name, mcLoc("block/block")).texture("particle", mcLoc("block/oak_planks")).texture("wood", mcLoc("block/oak_planks"))
                .texture("rope", modLoc("block/rope"));
        box(seat, "#wood", 0.5F, bottom, 5, 15.5F, bottom + 2, 11);
        return seat;
    }

    /** Two for each step of their fall, leaning about their front edge. */
    private void dominoes() {
        float[][] angles = {{0, 0}, {22.5F, 0}, {45, 22.5F}, {45, 45}, {45, FLAT}, {45, 22.5F}};
        ModelFile[] models = new ModelFile[angles.length];
        for (int i = 0; i < models.length; i++) {
            BlockModelBuilder model = dominoModel("domino_" + i);
            domino(model, 11, angles[i][0]);
            domino(model, 3, angles[i][1]);
            models[i] = model;
        }
        horizontalBlock(ModBlocks.DOMINO.get(), state -> models[state.getValue(DominoBlock.FALLEN)]);
        domino(dominoModel("domino_item"), 7, 0);
    }

    private static final float FLAT = 90;

    private BlockModelBuilder dominoModel(String name) {
        return models().withExistingParent(name, mcLoc("block/block")).texture("particle", modLoc("block/domino")).texture("domino", modLoc("block/domino"));
    }

    private static void domino(BlockModelBuilder model, float front, float angle) {
        boolean flat = angle == FLAT;
        var element = flat ? model.element().from(4, 0, front - 12).to(12, 2, front) : model.element().from(4, 0, front).to(12, 12, front + 2);
        if (!flat && angle != 0) {
            element.rotation().origin(8, 0, front).axis(Direction.Axis.X).angle(-angle).end();
        }
        element.allFaces((face, builder) -> {
            builder.texture("#domino").tintindex(0);
            Direction side = !flat || face.getAxis() == Direction.Axis.X ? face : switch (face) { // what is above when it lies was behind
                case UP -> Direction.SOUTH;
                case DOWN -> Direction.NORTH;
                case NORTH -> Direction.UP;
                default -> Direction.DOWN;
            };
            if (side.getAxis() == Direction.Axis.Z) {
                builder.uvs(0, 0, 8, 12);
            } else if (side.getAxis() == Direction.Axis.Y) {
                builder.uvs(0, 12, 8, 14);
            } else {
                builder.uvs(8, 0, 10, 12);
                if (flat) {
                    builder.rotation(ModelBuilder.FaceRotation.CLOCKWISE_90);
                }
            }
        }).end();
    }

    private static void shining(BlockModelBuilder model, String texture, float x1, float y1, float z1, float x2, float y2, float z2) {
        model.element().from(x1, y1, z1).to(x2, y2, z2).allFaces((face, builder) -> builder.texture(texture)).emissivity(15, 15).shade(false).end();
    }

    /** A ball with holes on a stand, and light in them. */
    private void starProjector() {
        ModelFile[] models = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder model = part(lit == 0 ? "star_projector" : "star_projector_on", "machine_casing").texture("ball", modLoc("block/star_projector"));
            box(model, "#metal", 4, 0, 4, 12, 2, 12);
            box(model, "#metal", 6, 2, 6, 10, 5, 10);
            box(model, "#ball", 4, 5, 4, 12, 15, 12);
            box(model, "#ball", 3, 6, 4, 13, 14, 12);
            box(model, "#ball", 4, 6, 3, 12, 14, 13);
            if (lit == 1) {
                model.renderType("cutout").texture("holes", modLoc("block/star_projector_holes"));
                shining(model, "#holes", 3.98F, 4.98F, 3.98F, 12.02F, 15.02F, 12.02F);
                shining(model, "#holes", 2.98F, 5.98F, 3.98F, 13.02F, 14.02F, 12.02F);
                shining(model, "#holes", 3.98F, 5.98F, 2.98F, 12.02F, 14.02F, 13.02F);
            }
            models[lit] = model;
        }
        getVariantBuilder(ModBlocks.STAR_PROJECTOR.get()).forAllStatesExcept(state -> ConfiguredModel.builder().modelFile(models[state.getValue(StarProjectorBlock.LIT) ? 1 : 0]).build(), StarProjectorBlock.LINES);
    }

    private void orrery() {
        BlockModelBuilder base = orreryBase("orrery"), item = orreryBase("orrery_item").texture("sun", modLoc("block/orrery_sun")).texture("earth", modLoc("block/orrery_earth")).texture("mars", modLoc("block/mars_stone"));
        box(item, "#sun", 5.5F, 11, 5.5F, 10.5F, 16, 10.5F);
        box(item, "#metal", 1, 9, 7.5F, 15, 10, 8.5F);
        box(item, "#earth", 13, 10, 6.5F, 16, 13, 9.5F);
        box(item, "#mars", 0, 10, 7, 2, 12, 9);
        simpleBlock(ModBlocks.ORRERY.get(), base);
        box(part("orrery_sun", "bronze_casing").texture("sun", modLoc("block/orrery_sun")), "#sun", 5, 5, 5, 11, 11, 11);
        box(part("orrery_earth", "bronze_casing").texture("earth", modLoc("block/orrery_earth")), "#earth", 6, 6, 6, 10, 10, 10);
        BlockModelBuilder moon = part("orrery_moon", "bronze_casing").texture("moon", modLoc("block/moon_stone"));
        box(moon, "#moon", 12, 7, 7, 14, 9, 9);
        box(moon, "#metal", 8, 7.75F, 7.75F, 12, 8.25F, 8.25F);
        box(part("orrery_mars", "bronze_casing").texture("mars", modLoc("block/mars_stone")), "#mars", 6.5F, 6.5F, 6.5F, 9.5F, 9.5F, 9.5F);
        BlockModelBuilder earthArm = part("orrery_earth_arm", "bronze_casing"), marsArm = part("orrery_mars_arm", "bronze_casing"), belt = part("orrery_belt", "bronze_casing").texture("rock", modLoc("block/moon_stone"));
        largeBox(earthArm, "#metal", 8, 9, 7.5F, 20.5F, 10, 8.5F);
        largeBox(earthArm, "#metal", 19.5F, 10, 7.5F, 20.5F, 12, 8.5F);
        largeBox(marsArm, "#metal", 8, 7.5F, 7.5F, 26.5F, 8.5F, 8.5F);
        largeBox(marsArm, "#metal", 25.5F, 8.5F, 7.5F, 26.5F, 12.5F, 8.5F);
        largeBox(belt, "#metal", -14.5F, 6, 7.6F, 30.5F, 6.75F, 8.4F);
        for (float x : new float[] {-15, 30}) {
            largeBox(belt, "#rock", x, 6.75F, 7, x + 1.5F, 8.25F, 8.5F);
            largeBox(belt, "#rock", x + 0.5F, 7, 11, x + 1.5F, 8, 12);
            largeBox(belt, "#rock", x - 0.5F, 6, 3.5F, x + 0.5F, 7, 4.5F);
        }
    }

    private BlockModelBuilder orreryBase(String name) {
        BlockModelBuilder base = part(name, "bronze_casing").texture("wood", modLoc("block/treated_planks"));
        box(base, "#wood", 3, 0, 3, 13, 2, 13);
        box(base, "#wood", 4, 2, 4, 12, 3, 12);
        box(base, "#metal", 6, 3, 6, 10, 5, 10);
        box(base, "#metal", 7.25F, 5, 7.25F, 8.75F, 12, 8.75F);
        return base;
    }

    /** From inside its head, where one looks out, every box around that point is invisible. */
    private void periscope() {
        BlockModelBuilder[] parts = new BlockModelBuilder[3];
        for (int i = 0; i < parts.length; i++) {
            parts[i] = part(new String[] {"periscope", "periscope_tube", "periscope_head"}[i], "machine_casing").texture("metal", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block")).texture("glass", mcLoc("block/light_blue_wool"))
                    .texture("brass", mcLoc("block/gold_block"));
        }
        BlockModelBuilder lower = parts[0], tube = parts[1], head = parts[2];
        box(lower, "#metal", 5, 4, 5, 11, 16, 11);
        box(lower, "#brass", 4.5F, 13, 4.5F, 11.5F, 14, 11.5F);
        box(lower, "#metal", 4, 3, 4, 12, 11, 12);
        box(lower, "#dark", 4.5F, 8, 2, 7, 10.5F, 4); // to look into, one for each eye
        box(lower, "#dark", 9, 8, 2, 11.5F, 10.5F, 4);
        for (int x : new int[] {0, 12}) {
            box(lower, "#brass", x, 5, 7, x + 4, 6, 8); // the handles
        }
        for (int x : new int[] {0, 14}) {
            box(lower, "#dark", x, 4.5F, 2, x + 2, 6.5F, 8);
        }
        box(tube, "#metal", 5, 0, 5, 11, 16, 11);
        box(tube, "#dark", 4.8F, 7, 4.8F, 11.2F, 9, 11.2F);
        box(head, "#metal", 5, 0, 5, 11, 8, 11);
        box(head, "#dark", 4.5F, 8, 4.5F, 11.5F, 16, 11.5F);
        box(head, "#glass", 5.5F, 10.5F, 4.3F, 10.5F, 15, 11.7F);
        horizontalBlock(ModBlocks.PERISCOPE.get(), state -> lower);
        horizontalBlock(ModBlocks.PERISCOPE_TUBE.get(), state -> state.getValue(PeriscopeTubeBlock.HEAD) ? head : tube);
    }

    private void telescope() {
        BlockModelBuilder scope = part("telescope", "bronze_casing").texture("wood", modLoc("block/treated_planks")).texture("glass", mcLoc("block/light_blue_wool")).texture("dark", mcLoc("block/black_wool"));
        box(scope, "#wood", 7, 0, 11, 9, 8, 13);
        box(scope, "#wood", 3, 0, 4, 5, 8, 6);
        box(scope, "#wood", 11, 0, 4, 13, 8, 6);
        box(scope, "#metal", 3, 8, 4, 13, 9, 13);
        box(scope, "#metal", 7, 9, 7, 9, 11, 9);
        box(scope, -22.5F, "#metal", 6, 10, 2, 10, 14, 14);
        box(scope, -22.5F, "#dark", 5.5F, 9.5F, 12, 10.5F, 14.5F, 15.5F);
        box(scope, -22.5F, "#glass", 6.5F, 10.5F, 15.4F, 9.5F, 13.5F, 15.6F);
        box(scope, -22.5F, "#dark", 7, 11, 0, 9, 13, 2);
        horizontalBlock(ModBlocks.TELESCOPE.get(), state -> scope);
    }

    /** A table with one leg. The pieces are as wide as a pixel and a half, on fields of two. */
    private void draughts() {
        BlockModelBuilder table = part("draughts_table", "treated_planks").texture("board", modLoc("block/draughts_board"));
        box(table, "#metal", 6, 0, 6, 10, 13, 10);
        table.element().from(0, 13, 0).to(16, 16, 16).allFaces((face, builder) -> builder.texture(face == Direction.UP ? "#board" : "#metal")).end();
        horizontalBlock(ModBlocks.DRAUGHTS_TABLE.get(), table);
        for (String name : List.of("man", "king", "mark")) {
            BlockModelBuilder piece = part("draughts_" + name, "treated_planks").texture("metal", mcLoc("block/white_wool"));
            if (name.equals("mark")) {
                box(piece, "#metal", 7.6F, 0, 7.6F, 8.4F, 0.1F, 8.4F);
            } else {
                box(piece, "#metal", 7.3F, 0, 7.3F, 8.7F, 0.5F, 8.7F);
            }
            if (name.equals("king")) {
                box(piece, "#metal", 7.5F, 0.6F, 7.5F, 8.5F, 1.1F, 8.5F);
            }
            tint(piece);
        }
    }

    /** On a string. Stands on its knot. */
    private void kite() {
        BlockModelBuilder kite = models().withExistingParent("kite", mcLoc("block/block")).texture("cloth", modLoc("block/kite")).texture("frame", modLoc("block/kite_frame")).texture("particle", "#cloth");
        BlockModelBuilder bow = models().withExistingParent("kite_bow", mcLoc("block/block")).texture("cloth", modLoc("block/kite_bow")).texture("particle", "#cloth");
        for (Direction side : List.of(Direction.NORTH, Direction.SOUTH)) {
            kite.element().from(0, 0, 7.9F).to(16, 16, 8.1F).face(side).texture("#cloth").tintindex(0).end().end();
            bow.element().from(4, 4, 7.9F).to(12, 12, 8.1F).face(side).texture("#cloth").uvs(0, 0, 16, 16).tintindex(0).end().end();
        }
        kite.element().from(0, 0, 7.7F).to(16, 16, 7.7F).face(Direction.NORTH).texture("#frame").end().end(); // on its back
    }

    /** Thin planks: a body, a wing with coloured tips, and a tail. */
    private void balsaGlider() {
        BlockModelBuilder glider = models().withExistingParent("balsa_glider", mcLoc("block/block")).texture("wood", mcLoc("block/birch_planks")).texture("paint", mcLoc("block/white_concrete")).texture("nose", mcLoc("block/iron_block"))
                .texture("particle", "#wood");
        box(glider, "#wood", 7.6F, 7, 1, 8.4F, 8, 15);
        box(glider, "#nose", 7.4F, 6.8F, 0, 8.6F, 8.2F, 1.5F);
        box(glider, "#wood", 2, 8, 4, 14, 8.4F, 7.5F);
        box(glider, "#wood", 5.5F, 8, 13, 10.5F, 8.4F, 15);
        int plain = glider.getElementCount();
        box(glider, "#paint", 0, 8, 4, 2, 8.4F, 7.5F);
        box(glider, "#paint", 14, 8, 4, 16, 8.4F, 7.5F);
        box(glider, "#paint", 7.7F, 8.4F, 12.5F, 8.3F, 11.5F, 15);
        for (int i = plain; i < glider.getElementCount(); i++) {
            glider.element(i).faces((side, face) -> face.tintindex(0));
        }
    }

    private void balloon() {
        BlockModelBuilder balloon = models().withExistingParent("balloon", mcLoc("block/block")).texture("skin", modLoc("block/balloon")).texture("particle", "#skin");
        float[][] rings = {{1, 0, 1}, {2, 1, 3}, {4, 3, 5}, {5, 5, 11}, {4, 11, 12}, {2, 12, 13}}; // half as wide as, from and to
        for (float[] ring : rings) {
            balloon.element().from(8 - ring[0], ring[1], 8 - ring[0]).to(8 + ring[0], ring[2], 8 + ring[0]).allFaces((face, builder) -> builder.texture("#skin").tintindex(0)).end();
        }
    }

    /** Points north. The hull is one half, from the tip to the middle, which is at the end of the model. */
    private void airship() {
        BlockModelBuilder gondola = part("airship_gondola", "treated_planks").texture("iron", mcLoc("block/iron_block")).texture("dark", mcLoc("block/coal_block")).texture("seat", mcLoc("block/brown_wool"))
                .texture("crate", mcLoc("block/barrel_side"));
        largeBox(gondola, "#metal", -4, 1, -12, 20, 3, 28);
        largeBox(gondola, "#iron", 6, 0, -10, 10, 1, 26); // keel
        for (int side : new int[] {-4, 18}) {
            largeBox(gondola, "#metal", side, 3, -10, side + 2, 12, 26);
            largeBox(gondola, "#iron", side - 0.5F, 12, -10.5F, side + 2.5F, 13, 26.5F);
        }
        largeBox(gondola, "#metal", -2, 3, -14, 18, 10, -10); // bow
        largeBox(gondola, "#metal", 2, 4, -16, 14, 9, -14);
        largeBox(gondola, "#iron", -4, 10, -14, 20, 11, -10);
        largeBox(gondola, "#metal", -4, 3, 26, 20, 12, 28);
        for (int row : new int[] {-3, 10}) { // seats
            largeBox(gondola, "#seat", -1, 3, row, 7, 6, row + 7);
            largeBox(gondola, "#seat", 9, 3, row, 17, 6, row + 7);
            largeBox(gondola, "#seat", -1, 6, row + 6, 7, 13, row + 8);
            largeBox(gondola, "#seat", 9, 6, row + 6, 17, 13, row + 8);
        }
        largeBox(gondola, "#crate", -1, 3, 19, 17, 12, 26);
        for (int x : new int[] {-3, 18}) { // up to the hull
            for (int z : new int[] {-9, 24}) {
                largeBox(gondola, "#iron", x, 12, z, x + 1, 32, z + 1);
            }
        }
        for (int side : new int[] {-16, 26}) { // the engines
            largeBox(gondola, "#dark", side, 9, 20, side + 6, 15, 32);
            largeBox(gondola, "#iron", side + 1, 10, 19, side + 5, 14, 20);
        }
        largeBox(gondola, "#iron", -10, 11, 24, -4, 13, 26);
        largeBox(gondola, "#iron", 20, 11, 24, 26, 13, 26);
        BlockModelBuilder propeller = models().withExistingParent("airship_propeller", mcLoc("block/block")).texture("iron", mcLoc("block/iron_block")).texture("wood", modLoc("block/treated_planks")).texture("particle", "#wood");
        box(propeller, "#iron", 7, 7, 6, 9, 9, 10);
        largeBox(propeller, "#wood", 7, -3, 7.5F, 9, 7, 8.5F);
        largeBox(propeller, "#wood", 7, 9, 7.5F, 9, 19, 8.5F);

        BlockModelBuilder hull = models().withExistingParent("airship_hull", mcLoc("block/block")).texture("particle", mcLoc("block/white_wool")).texture("cloth", mcLoc("block/white_wool"));
        float[][] rings = {{5, -16, -14}, {9, -14, -10}, {13, -10, -4}, {17, -4, 5}, {20, 5, 16}, {22, 16, 32}}; // half as wide as, from and to
        for (float[] ring : rings) { // eight sides, every other one in its colour
            float far = ring[0], half = far * 0.414F;
            for (int part = 0; part < 4; part++) {
                float less = 0.02F * part, x = part % 2 == 0 ? far : half, y = part % 2 == 0 ? half : far, deep = Math.min(16, ring[2] - ring[1]);
                boolean slanted = part >= 2;
                var element = hull.element().from(8 - x, 8 - y, ring[1] + less).to(8 + x, 8 + y, ring[2] - (ring[2] == 32 ? 0 : less));
                if (slanted) {
                    element.rotation().origin(8, 8, 8).axis(Direction.Axis.Z).angle(45).end();
                }
                element.allFaces((face, builder) -> builder.uvs(0, 0, face.getAxis() == Direction.Axis.X ? deep : 16, face.getAxis() == Direction.Axis.Y ? deep : 16).texture("#cloth").tintindex(slanted ? -1 : 0)).end();
            }
        }
        BlockModelBuilder fins = models().withExistingParent("airship_fins", mcLoc("block/block")).texture("particle", mcLoc("block/white_wool")).texture("cloth", mcLoc("block/white_wool"));
        for (int step = 0; step < 2; step++) { // a cross at the end
            float out = step == 0 ? 20 : 24, from = step == 0 ? -14 : -10, to = step == 0 ? -10 : 2;
            fins.element().from(7, 8 - out, from).to(9, 8 + out, to).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).texture("#cloth").tintindex(0)).end();
            fins.element().from(8 - out, 7, from).to(8 + out, 9, to).allFaces((face, builder) -> builder.uvs(0, 0, 16, 16).texture("#cloth").tintindex(0)).end();
        }
    }

    private void hotAirBalloon() {
        BlockModelBuilder basket = part("hot_air_balloon_basket", "wicker").texture("iron", mcLoc("block/iron_block")).texture("pole", modLoc("block/treated_planks"));
        largeBox(basket, "#metal", -4, 0, -4, 20, 1, 20);
        for (int wall : new int[] {-4, 18}) {
            largeBox(basket, "#metal", -4, 1, wall, 20, 13, wall + 2);
            largeBox(basket, "#metal", wall, 1, -2, wall + 2, 13, 18);
            largeBox(basket, "#pole", -5, 13, wall - 0.5F, 21, 15, wall + 2.5F); // a thick rim
            largeBox(basket, "#pole", wall - 0.5F, 13, -1.5F, wall + 2.5F, 15, 17.5F);
        }
        basket.texture("sand", mcLoc("block/brown_wool"));
        for (int at : new int[] {0, 11}) { // sandbags
            for (int side : new int[] {-7, 20}) {
                largeBox(basket, "#sand", side, 5, at, side + 3, 11, at + 5);
                largeBox(basket, "#sand", at, 5, side, at + 5, 11, side + 3);
            }
        }
        for (int x : new int[] {-3, 18}) {
            for (int z : new int[] {-3, 18}) {
                largeBox(basket, "#pole", x, 15, z, x + 1, 32, z + 1);
            }
        }
        largeBox(basket, "#iron", -3, 31, 7, 19, 32, 9); // the burner hangs between the poles
        largeBox(basket, "#iron", 7, 31, -3, 9, 32, 19);
        largeBox(basket, "#iron", 5, 30, 5, 11, 32, 11); // above the pilot's eyes

        BlockModelBuilder flame = models().withExistingParent("hot_air_balloon_flame", mcLoc("block/block")).texture("particle", mcLoc("block/fire_0")).texture("fire", mcLoc("block/fire_0"));
        flame.element().from(4, 8, 8).to(12, 18, 8).shade(false).face(Direction.NORTH).uvs(0, 0, 16, 16).texture("#fire").end().face(Direction.SOUTH).uvs(0, 0, 16, 16).texture("#fire").end().end();
        flame.element().from(8, 8, 4).to(8, 18, 12).shade(false).face(Direction.WEST).uvs(0, 0, 16, 16).texture("#fire").end().face(Direction.EAST).uvs(0, 0, 16, 16).texture("#fire").end().end();

        BlockModelBuilder cloth = models().withExistingParent("hot_air_balloon_cloth", mcLoc("block/block")).texture("particle", mcLoc("block/white_wool")).texture("cloth", mcLoc("block/white_wool"));
        float[][] rings = {{6, -16, -12}, {10, -12, -8}, {15, -8, -2}, {19.5F, -2, 4}, {23, 4, 19}, {20, 19, 24}, {15, 24, 28}, {8, 28, 31}}; // half as wide as, from and to
        for (float[] ring : rings) { // eight sides, every other one in its colour
            float far = ring[0], half = far * 0.414F;
            for (int part = 0; part < 4; part++) {
                float less = 0.02F * part, x = part % 2 == 0 ? far : half, z = part % 2 == 0 ? half : far;
                boolean slanted = part >= 2;
                var element = cloth.element().from(8 - x, ring[1] + less, 8 - z).to(8 + x, ring[2] - less, 8 + z);
                if (slanted) {
                    element.rotation().origin(8, 8, 8).axis(Direction.Axis.Y).angle(45).end();
                }
                element.allFaces((face, builder) -> builder.uvs(0, 0, 16, Math.min(16, face.getAxis() == Direction.Axis.Y ? 16 : ring[2] - ring[1])).texture("#cloth").tintindex(slanted ? -1 : 0)).end();
            }
        }
    }

    /** A bowl on a foot, with a blue flame in it. */
    private void brazier() {
        ModelFile[] models = new ModelFile[2];
        for (int lit = 0; lit < 2; lit++) {
            BlockModelBuilder model = models().withExistingParent(lit == 1 ? "brazier_lit" : "brazier", mcLoc("block/block")).texture("particle", mcLoc("block/anvil")).texture("iron", mcLoc("block/anvil"))
                    .texture("inside", mcLoc(lit == 1 ? "block/magma" : "block/coal_block")).renderType("cutout");
            model.element().from(4, 0, 4).to(12, 2, 12).allFaces((side, face) -> face.texture("#iron")).end();
            model.element().from(6.5F, 2, 6.5F).to(9.5F, 7, 9.5F).allFaces((side, face) -> face.texture("#iron")).end();
            model.element().from(3, 7, 3).to(13, 9, 13).allFaces((side, face) -> face.texture("#iron")).end();
            model.element().from(1, 9, 1).to(15, 12, 3).allFaces((side, face) -> face.texture("#iron")).end();
            model.element().from(1, 9, 13).to(15, 12, 15).allFaces((side, face) -> face.texture("#iron")).end();
            model.element().from(1, 9, 3).to(3, 12, 13).allFaces((side, face) -> face.texture("#iron")).end();
            model.element().from(13, 9, 3).to(15, 12, 13).allFaces((side, face) -> face.texture("#iron")).end();
            model.element().from(3, 9, 3).to(13, 11, 13).face(Direction.UP).texture("#inside").end().end();
            if (lit == 1) {
                model.texture("flame", mcLoc("block/soul_campfire_fire"));
                for (int turn = -45; turn <= 45; turn += 90) {
                    model.element().from(1.5F, 10, 8).to(14.5F, 24, 8).shade(false).rotation().origin(8, 8, 8).axis(Direction.Axis.Y).angle(turn).end()
                            .face(Direction.NORTH).texture("#flame").uvs(0, 0, 16, 16).end().face(Direction.SOUTH).texture("#flame").uvs(0, 0, 16, 16).end().end();
                }
            }
            models[lit] = model;
        }
        getVariantBuilder(ModBlocks.BRAZIER.get()).forAllStates(state -> ConfiguredModel.builder().modelFile(models[state.getValue(BrazierBlock.LIT) ? 1 : 0]).build());
    }

    /** A tank on four legs, and a nozzle over the plate where things stand. */
    private void fluidSpout() {
        BlockModelBuilder model = models().withExistingParent("fluid_spout", mcLoc("block/block")).texture("particle", modLoc("block/fluid_spout")).texture("all", modLoc("block/fluid_spout"));
        model.element().from(0, 0, 0).to(16, 2, 16).allFaces((side, face) -> face.texture("#all").uvs(0, side.getAxis().isVertical() ? 8 : 9, 16, side.getAxis().isVertical() ? 16 : 11)).end();
        for (int x = 1; x <= 13; x += 12) {
            for (int z = 1; z <= 13; z += 12) {
                model.element().from(x, 2, z).to(x + 2, 9, z + 2).allFaces((side, face) -> face.texture("#all").uvs(0, 9, 2, 16)).end();
            }
        }
        model.element().from(1, 9, 1).to(15, 16, 15).allFaces((side, face) -> face.texture("#all").uvs(side.getAxis().isVertical() ? 11 : 1, 0, 15, side.getAxis().isVertical() ? 7 : 8)).end();
        model.element().from(6.5F, 6, 6.5F).to(9.5F, 9, 9.5F).allFaces((side, face) -> face.texture("#all").uvs(4, 10, 7, 13)).end();
        simpleBlock(ModBlocks.FLUID_SPOUT.get(), model);
    }

    /** Upright: the pipe through it, the body with an arrow, and a wheel in front that shows whether it is open. */
    private void fluidValve() {
        Map<String, ModelFile> models = new HashMap<>();
        for (String kind : List.of("", "_overflow")) {
            for (boolean open : new boolean[] {true, false}) {
                String name = "fluid_valve" + kind + (open ? "_open" : "_shut");
                BlockModelBuilder model = models().withExistingParent(name, mcLoc("block/block")).texture("particle", modLoc("block/fluid_valve")).texture("body", modLoc("block/fluid_valve" + kind))
                        .texture("wheel", modLoc("block/fluid_valve_" + (open ? "open" : "shut"))).renderType("cutout");
                model.element().from(4, 0, 4).to(12, 16, 12).allFaces((side, face) -> face.texture("#body").uvs(4, 0, 12, side.getAxis().isVertical() ? 4 : 5)).end();
                model.element().from(3, 4, 3).to(13, 12, 13).allFaces((side, face) -> face.texture("#body").uvs(3, side.getAxis().isVertical() ? 0 : 4, 13, side.getAxis().isVertical() ? 4 : 12)).end();
                model.element().from(7, 7, 13).to(9, 9, 15).allFaces((side, face) -> face.texture("#wheel").uvs(7, 7, 9, 9)).end();
                model.element().from(4, 4, 14.5F).to(12, 12, 14.5F).rotation().origin(8, 8, 8).axis(Direction.Axis.Z).angle(open ? 0 : 45).end()
                        .face(Direction.SOUTH).texture("#wheel").uvs(4, 4, 12, 12).end().face(Direction.NORTH).texture("#wheel").uvs(4, 4, 12, 12).end().end();
                models.put(kind + open, model);
            }
        }
        directionalBlock(ModBlocks.FLUID_VALVE.get(), state -> models.get((state.getValue(FluidValveBlock.OVERFLOW) ? "_overflow" : "") + FluidValveBlock.flows(state)));
    }

    /** Panes as in the game, once for each kind of creature. */
    private void sortingGate() {
        MultiPartBlockStateBuilder builder = getMultipartBuilder(ModBlocks.SORTING_GATE.get());
        ResourceLocation edge = modLoc("block/corrugated_iron");
        for (SortingGateBlock.Who who : SortingGateBlock.Who.values()) {
            String name = "sorting_gate_" + who.getSerializedName();
            ResourceLocation pane = modLoc("block/" + name);
            ModelFile post = models().panePost(name + "_post", pane, edge).renderType("cutout_mipped");
            ModelFile side = models().paneSide(name + "_side", pane, edge).renderType("cutout_mipped"), sideAlt = models().paneSideAlt(name + "_side_alt", pane, edge).renderType("cutout_mipped");
            ModelFile noSide = models().paneNoSide(name + "_noside", pane).renderType("cutout_mipped"), noSideAlt = models().paneNoSideAlt(name + "_noside_alt", pane).renderType("cutout_mipped");
            builder.part().modelFile(post).addModel().condition(SortingGateBlock.WHO, who).end();
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                BooleanProperty joined = PipeBlock.PROPERTY_BY_DIRECTION.get(dir);
                builder.part().modelFile(dir == Direction.SOUTH || dir == Direction.WEST ? sideAlt : side).rotationY(dir.getAxis() == Direction.Axis.X ? 90 : 0).addModel()
                        .condition(joined, true).condition(SortingGateBlock.WHO, who).end();
                builder.part().modelFile(dir == Direction.SOUTH || dir == Direction.EAST ? noSideAlt : noSide).rotationY(dir == Direction.WEST ? 270 : dir == Direction.SOUTH ? 90 : 0).addModel()
                        .condition(joined, false).condition(SortingGateBlock.WHO, who).end();
            }
        }
    }

    private void factory() {
        sortingGate();
        brazier();
        fluidValve();
        fluidSpout();
        simpleBlock(ModBlocks.HAZARD_BLOCK.get());
        simpleBlock(ModBlocks.FACTORY_WINDOW.get(), models().cubeAll("factory_window", modLoc("block/factory_window")).renderType("cutout"));
        paneBlockWithRenderType(ModBlocks.CHAIN_LINK_FENCE.get(), modLoc("block/chain_link_fence"), modLoc("block/corrugated_iron"), "cutout_mipped");
        for (ModBlocks.Cut sheet : ModBlocks.SHEETS) {
            ResourceLocation texture = blockTexture(sheet.block().get());
            simpleBlock(sheet.block().get());
            stairsBlock(sheet.stairs().get(), texture);
            slabBlock(sheet.slab().get(), texture, texture);
        }
        for (ModBlocks.Masonry stone : ModBlocks.MASONRY) {
            ResourceLocation texture = blockTexture(stone.block().get());
            stairsBlock(stone.stairs().get(), texture);
            slabBlock(stone.slab().get(), texture, texture);
            wallBlock(stone.wall().get(), texture);
        }
        BlockModelBuilder beam = part("steel_beam", "steel_beam");
        box(beam, "#metal", 0, 0, 0, 16, 16, 3);
        box(beam, "#metal", 0, 0, 13, 16, 16, 16);
        box(beam, "#metal", 6, 0, 3, 10, 16, 13);
        axisBlock(ModBlocks.STEEL_BEAM.get(), beam, beam);
        simpleBlock(ModBlocks.COPPER_SCAFFOLDING.get(), models().cubeAll("copper_scaffolding", modLoc("block/copper_scaffolding")).renderType("cutout"));

        BlockModelBuilder floor = part("catwalk_floor", "catwalk").renderType("cutout"), rail = part("catwalk_railing", "catwalk_railing").renderType("cutout");
        box(floor, "#metal", 0, 0, 0, 16, 2, 16);
        box(rail, "#metal", 0, 2, 0, 16, 16, 1);
        BlockModelBuilder both = part("catwalk", "catwalk").texture("rail", modLoc("block/catwalk_railing")).renderType("cutout");
        box(both, "#metal", 0, 0, 0, 16, 2, 16);
        box(both, "#rail", 0, 2, 0, 16, 16, 1);
        box(both, "#rail", 0, 2, 15, 16, 16, 16);
        var catwalk = getMultipartBuilder(ModBlocks.CATWALK.get()).part().modelFile(floor).addModel().end();
        CatwalkBlock.SIDES.forEach((side, property) -> catwalk.part().modelFile(rail).rotationY((int) side.getOpposite().toYRot()).addModel().condition(property, CatwalkBlock.Side.RAILING).end());

        BlockModelBuilder deck = part("drawbridge", "drawbridge"), axle = part("drawbridge_axle", "drawbridge"), hinge = part("drawbridge_hinge", "drawbridge");
        for (BlockModelBuilder model : List.of(deck, hinge)) {
            box(model, "#metal", 0, 12, 0, 16, 16, 16);
        }
        for (BlockModelBuilder model : List.of(axle, hinge)) {
            box(model.texture("iron", mcLoc("block/iron_block")), "#iron", 0, 9, 12, 16, 12, 16);
        }
        ModelFile up = models().getBuilder("drawbridge_up").texture("particle", modLoc("block/drawbridge"));
        getVariantBuilder(ModBlocks.DRAWBRIDGE.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(DrawbridgeBlock.TOP) ? DrawbridgeBlock.isUp(state) ? axle : hinge : DrawbridgeBlock.isUp(state) ? up : deck)
                .rotationY(((int) state.getValue(DrawbridgeBlock.FACING).toYRot() + 180) % 360).build(), DrawbridgeBlock.POWERED);

        BlockModelBuilder plate = part("roller_shutter", "roller_shutter"), top = part("roller_shutter_top", "roller_shutter"), roll = part("roller_shutter_roll", "roller_shutter");
        ModelFile open = models().getBuilder("roller_shutter_open").texture("particle", modLoc("block/roller_shutter"));
        box(plate, "#metal", 0, 0, 7, 16, 16, 9);
        box(top, "#metal", 0, 0, 7, 16, 8, 9);
        box(top, "#metal", 0, 8, 4, 16, 16, 12);
        box(roll, "#metal", 0, 8, 4, 16, 16, 12);
        getVariantBuilder(ModBlocks.SHUTTER.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(ShutterBlock.TOP) ? state.getValue(ShutterBlock.OPEN) ? roll : top : state.getValue(ShutterBlock.OPEN) ? open : plate)
                .rotationY(state.getValue(ShutterBlock.AXIS) == Direction.Axis.X ? 90 : 0).build(), ShutterBlock.POWERED);
    }
}
