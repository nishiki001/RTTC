package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.telegraph.TelegraphBlockEntity;
import io.github.nishiki001.rttc.content.rail.WaterTowerBlockEntity;
import io.github.nishiki001.rttc.content.gear.FlamethrowerItem;
import io.github.nishiki001.rttc.content.comfort.WindChimesBlockEntity;
import io.github.nishiki001.rttc.content.collider.ParticleColliderBlockEntity;
import io.github.nishiki001.rttc.content.news.PrintingPressBlockEntity;
import io.github.nishiki001.rttc.content.teleport.WarpGateBlockEntity;
import io.github.nishiki001.rttc.content.steam.SmokestackBlockEntity;
import io.github.nishiki001.rttc.content.gauge.CuckooClockBlockEntity;
import io.github.nishiki001.rttc.content.carousel.CarouselBlockEntity;
import io.github.nishiki001.rttc.content.defence.SearchlightBlockEntity;
import io.github.nishiki001.rttc.content.arm.RobotArmBlockEntity;
import io.github.nishiki001.rttc.content.anchor.WorldAnchorBlockEntity;
import io.github.nishiki001.rttc.content.arcade.ClawMachineBlockEntity;
import io.github.nishiki001.rttc.content.asteroid.AsteroidCatcherBlockEntity;
import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.BatteryBankBlockEntity;
import io.github.nishiki001.rttc.content.bees.CentrifugeBlockEntity;
import io.github.nishiki001.rttc.content.bees.GrandApiaryBlockEntity;
import io.github.nishiki001.rttc.content.bees.HiveBlock;
import io.github.nishiki001.rttc.content.bees.HiveBlockEntity;
import io.github.nishiki001.rttc.content.biofuel.BioRefineryBlockEntity;
import io.github.nishiki001.rttc.content.biofuel.FermenterBlockEntity;
import io.github.nishiki001.rttc.content.biofuel.SeedPressBlockEntity;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlockEntity;
import io.github.nishiki001.rttc.content.builder.BuilderBlockEntity;
import io.github.nishiki001.rttc.content.cablecar.CablePostBlockEntity;
import io.github.nishiki001.rttc.content.cannon.SupplyCannonBlockEntity;
import io.github.nishiki001.rttc.content.cannon.SupplyPodBlockEntity;
import io.github.nishiki001.rttc.content.carrier.CarrierMotorBlockEntity;
import io.github.nishiki001.rttc.content.climate.TerraformerBlockEntity;
import io.github.nishiki001.rttc.content.coffee.CoffeeMachineBlockEntity;
import io.github.nishiki001.rttc.content.comfort.AquariumBlockEntity;
import io.github.nishiki001.rttc.content.comfort.GraveBlockEntity;
import io.github.nishiki001.rttc.content.crystal.CrystalVatBlockEntity;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlockEntity;
import io.github.nishiki001.rttc.content.dam.WaterTurbineBlockEntity;
import io.github.nishiki001.rttc.content.defence.RadarBlockEntity;
import io.github.nishiki001.rttc.content.defence.SentryGunBlockEntity;
import io.github.nishiki001.rttc.content.door.KeypadBlockEntity;
import io.github.nishiki001.rttc.content.door.VaultDoorBlockEntity;
import io.github.nishiki001.rttc.content.dredge.DredgeBlockEntity;
import io.github.nishiki001.rttc.content.drinks.KegBlockEntity;
import io.github.nishiki001.rttc.content.drinks.LaidTableBlockEntity;
import io.github.nishiki001.rttc.content.electric.AccumulatorBlockEntity;
import io.github.nishiki001.rttc.content.electric.AlternatorBlockEntity;
import io.github.nishiki001.rttc.content.electric.ArcFurnaceBlockEntity;
import io.github.nishiki001.rttc.content.electric.ChargingPadBlockEntity;
import io.github.nishiki001.rttc.content.electric.DynamoBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectricFurnaceBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectricityMeterBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectrolysisHallBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectrolyzerBlockEntity;
import io.github.nishiki001.rttc.content.electric.FillerBlockEntity;
import io.github.nishiki001.rttc.content.electric.InverterBlock;
import io.github.nishiki001.rttc.content.electric.InverterBlockEntity;
import io.github.nishiki001.rttc.content.electric.LampBlockEntity;
import io.github.nishiki001.rttc.content.electric.LineTransformerBlockEntity;
import io.github.nishiki001.rttc.content.electric.MaceratorBlockEntity;
import io.github.nishiki001.rttc.content.electric.MotorBlockEntity;
import io.github.nishiki001.rttc.content.electric.PlatePressBlockEntity;
import io.github.nishiki001.rttc.content.electric.PowerPoleBlockEntity;
import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.electric.QuarryBlockEntity;
import io.github.nishiki001.rttc.content.electric.TeslaCoilBlockEntity;
import io.github.nishiki001.rttc.content.electric.TransformerBlockEntity;
import io.github.nishiki001.rttc.content.elevator.OrbitalDockBlockEntity;
import io.github.nishiki001.rttc.content.elevator.SpaceElevatorBlockEntity;
import io.github.nishiki001.rttc.content.ender.EnderBlock;
import io.github.nishiki001.rttc.content.ender.EnderChannels;
import io.github.nishiki001.rttc.content.experience.EngraverBlockEntity;
import io.github.nishiki001.rttc.content.experience.ExperienceDrainBlockEntity;
import io.github.nishiki001.rttc.content.export.ExportDepotBlockEntity;
import io.github.nishiki001.rttc.content.fabricator.MatterFabricatorBlockEntity;
import io.github.nishiki001.rttc.content.factory.DrawbridgeBlockEntity;
import io.github.nishiki001.rttc.content.factory.NeonSignBlockEntity;
import io.github.nishiki001.rttc.content.factory.ShowcaseBlockEntity;
import io.github.nishiki001.rttc.content.factory.SkySignBlockEntity;
import io.github.nishiki001.rttc.content.farming.SprinklerBlockEntity;
import io.github.nishiki001.rttc.content.fern.TremorFernBlockEntity;
import io.github.nishiki001.rttc.content.field.ProjectorBlockEntity;
import io.github.nishiki001.rttc.content.fluid.FloodGateBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import io.github.nishiki001.rttc.content.food.PopcornMachineBlockEntity;
import io.github.nishiki001.rttc.content.fountain.FountainJetBlockEntity;
import io.github.nishiki001.rttc.content.freezer.AirCompressorBlockEntity;
import io.github.nishiki001.rttc.content.freezer.CryostatBlockEntity;
import io.github.nishiki001.rttc.content.freezer.FreezerBlockEntity;
import io.github.nishiki001.rttc.content.freezer.MelterBlockEntity;
import io.github.nishiki001.rttc.content.fusion.FusionReactorBlockEntity;
import io.github.nishiki001.rttc.content.games.BowlingPinsBlockEntity;
import io.github.nishiki001.rttc.content.games.DartBoardBlockEntity;
import io.github.nishiki001.rttc.content.games.DraughtsTableBlockEntity;
import io.github.nishiki001.rttc.content.games.GalleryBlockEntity;
import io.github.nishiki001.rttc.content.games.GolfHoleBlockEntity;
import io.github.nishiki001.rttc.content.gauge.DisplayBoardBlockEntity;
import io.github.nishiki001.rttc.content.gauge.StationClockBlockEntity;
import io.github.nishiki001.rttc.content.gauge.TowerBellBlockEntity;
import io.github.nishiki001.rttc.content.gear.PoweredSuit;
import io.github.nishiki001.rttc.content.gear.RockDrillItem;
import io.github.nishiki001.rttc.content.geothermal.GeothermalWellBlockEntity;
import io.github.nishiki001.rttc.content.geothermal.SteamHoodBlockEntity;
import io.github.nishiki001.rttc.content.hologram.HologramTableBlockEntity;
import io.github.nishiki001.rttc.content.hologram.StarProjectorBlockEntity;
import io.github.nishiki001.rttc.content.ion.InductionSpireBlockEntity;
import io.github.nishiki001.rttc.content.jammer.TeleportJammerBlockEntity;
import io.github.nishiki001.rttc.content.swing.SwingBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.BellowsBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.BlockBreakerBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.BlockPlacerBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.FanBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.HorseMillBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.MechanicalHandBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.MillstoneBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.SawBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.TreadwheelBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.WaterWheelBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.WindmillBlockEntity;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlockEntity;
import io.github.nishiki001.rttc.content.lavawheel.LavaWheelBlockEntity;
import io.github.nishiki001.rttc.content.leaching.LeachingPlantBlockEntity;
import io.github.nishiki001.rttc.content.leather.AgitatedVatBlockEntity;
import io.github.nishiki001.rttc.content.lift.WinchBlockEntity;
import io.github.nishiki001.rttc.content.lighthouse.LighthouseBlockEntity;
import io.github.nishiki001.rttc.content.livestock.BaitPostBlockEntity;
import io.github.nishiki001.rttc.content.livestock.FeedingTroughBlockEntity;
import io.github.nishiki001.rttc.content.livestock.ShearerBlockEntity;
import io.github.nishiki001.rttc.content.logic.HourglassBlockEntity;
import io.github.nishiki001.rttc.content.logic.StepControllerBlockEntity;
import io.github.nishiki001.rttc.content.logic.WatcherBlockEntity;
import io.github.nishiki001.rttc.content.monster.MonsterMachineBlockEntity;
import io.github.nishiki001.rttc.content.moon.AtmosphereSpireBlockEntity;
import io.github.nishiki001.rttc.content.moon.GreenhouseBlockEntity;
import io.github.nishiki001.rttc.content.moon.LifeSupportBlockEntity;
import io.github.nishiki001.rttc.content.moon.MissionControlBlockEntity;
import io.github.nishiki001.rttc.content.moon.MixingTankBlockEntity;
import io.github.nishiki001.rttc.content.moon.MoonFieldBlockEntity;
import io.github.nishiki001.rttc.content.moon.OxygenVentBlock;
import io.github.nishiki001.rttc.content.moon.OxygenVentBlockEntity;
import io.github.nishiki001.rttc.content.moon.ReturnCapsuleBlockEntity;
import io.github.nishiki001.rttc.content.music.PhonographBlockEntity;
import io.github.nishiki001.rttc.content.music.SequencerBlockEntity;
import io.github.nishiki001.rttc.content.music.SpeakerBlockEntity;
import io.github.nishiki001.rttc.content.notice.NoticeBoardBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.CoolingTowerBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlockEntity;
import io.github.nishiki001.rttc.content.oil.DieselEngineBlockEntity;
import io.github.nishiki001.rttc.content.oil.DistillationTowerBlockEntity;
import io.github.nishiki001.rttc.content.oil.FluidGeneratorBlockEntity;
import io.github.nishiki001.rttc.content.oil.RefineryBlockEntity;
import io.github.nishiki001.rttc.content.parcel.ParcelOfficeBlockEntity;
import io.github.nishiki001.rttc.content.party.GarlandHookBlockEntity;
import io.github.nishiki001.rttc.content.party.LaserProjectorBlockEntity;
import io.github.nishiki001.rttc.content.party.PresentBlockEntity;
import io.github.nishiki001.rttc.content.pipe.ActuatorBlock;
import io.github.nishiki001.rttc.content.pipe.ActuatorBlockEntity;
import io.github.nishiki001.rttc.content.pipe.ExtractorPipeBlock;
import io.github.nishiki001.rttc.content.pipe.ExtractorPipeBlockEntity;
import io.github.nishiki001.rttc.content.pipe.FluidExtractorPipeBlockEntity;
import io.github.nishiki001.rttc.content.pipe.FluidPipeBlock;
import io.github.nishiki001.rttc.content.pipe.FluidPipeBlockEntity;
import io.github.nishiki001.rttc.content.pipe.FluidSpoutBlockEntity;
import io.github.nishiki001.rttc.content.pipe.FluidValveBlock;
import io.github.nishiki001.rttc.content.pipe.ItemPipeBlockEntity;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import io.github.nishiki001.rttc.content.pipe.SortingPipeBlock;
import io.github.nishiki001.rttc.content.pipe.SortingPipeBlockEntity;
import io.github.nishiki001.rttc.content.pocket.PocketRoomBlockEntity;
import io.github.nishiki001.rttc.content.pocket.RoomPortBlockEntity;
import io.github.nishiki001.rttc.content.potion.BrewingVatBlockEntity;
import io.github.nishiki001.rttc.content.potion.VaporizerBlockEntity;
import io.github.nishiki001.rttc.content.qsd.CraftingPortBlockEntity;
import io.github.nishiki001.rttc.content.qsd.ExportPortBlockEntity;
import io.github.nishiki001.rttc.content.qsd.QuantumStorageBlockEntity;
import io.github.nishiki001.rttc.content.race.RacePostBlockEntity;
import io.github.nishiki001.rttc.content.radio.RadioBlockEntity;
import io.github.nishiki001.rttc.content.raid.RaidSirenBlockEntity;
import io.github.nishiki001.rttc.content.rail.LevelCrossingBlockEntity;
import io.github.nishiki001.rttc.content.rail.LoadingStationBlockEntity;
import io.github.nishiki001.rttc.content.rail.MaglevFeederBlockEntity;
import io.github.nishiki001.rttc.content.rail.MapBoardBlockEntity;
import io.github.nishiki001.rttc.content.relay.RelayBlockEntity;
import io.github.nishiki001.rttc.content.road.FinishLineBlockEntity;
import io.github.nishiki001.rttc.content.road.FuelPumpBlockEntity;
import io.github.nishiki001.rttc.content.road.WorkVehicle;
import io.github.nishiki001.rttc.content.salt.EvaporatorBlockEntity;
import io.github.nishiki001.rttc.content.saucer.RadioTelescopeBlockEntity;
import io.github.nishiki001.rttc.content.scrap.RecyclerBlockEntity;
import io.github.nishiki001.rttc.content.seafloor.MineralTrapBlockEntity;
import io.github.nishiki001.rttc.content.solar.HeliostatBlockEntity;
import io.github.nishiki001.rttc.content.solar.SolarTowerBlockEntity;
import io.github.nishiki001.rttc.content.steam.BeamEngineBlockEntity;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.content.steam.DrillBlockEntity;
import io.github.nishiki001.rttc.content.steam.LargeBoilerBlockEntity;
import io.github.nishiki001.rttc.content.steam.PumpBlockEntity;
import io.github.nishiki001.rttc.content.steam.StampMillBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamBloomeryBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamCannonBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamCrucibleBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamEngineBlockEntity;
import io.github.nishiki001.rttc.content.steam.TripHammerBlockEntity;
import io.github.nishiki001.rttc.content.steam.WhistleBlockEntity;
import io.github.nishiki001.rttc.content.steel.BlastFurnaceBlockEntity;
import io.github.nishiki001.rttc.content.steel.CokeOvenBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.content.storage.CollectorBlockEntity;
import io.github.nishiki001.rttc.content.storage.CrateBlockEntity;
import io.github.nishiki001.rttc.content.storage.MetalChestBlockEntity;
import io.github.nishiki001.rttc.content.storm.LightningTowerBlockEntity;
import io.github.nishiki001.rttc.content.teleport.TeleporterBlockEntity;
import io.github.nishiki001.rttc.content.telescope.OrreryBlockEntity;
import io.github.nishiki001.rttc.content.thermal.ThermopileBlockEntity;
import io.github.nishiki001.rttc.content.toy.ToyTrainBlockEntity;
import io.github.nishiki001.rttc.content.trade.TradingPostBlockEntity;
import io.github.nishiki001.rttc.content.voidwheel.VoidWheelBlockEntity;
import io.github.nishiki001.rttc.content.volcano.VolcanicVentBlockEntity;
import io.github.nishiki001.rttc.content.ward.BrazierBlockEntity;
import io.github.nishiki001.rttc.content.weather.WeatherStationBlockEntity;
import io.github.nishiki001.rttc.content.weight.EscapementBlockEntity;
import io.github.nishiki001.rttc.content.weight.WeightDrumBlockEntity;
import io.github.nishiki001.rttc.content.windpower.WindTurbineBlockEntity;
import io.github.nishiki001.rttc.content.wood.CupboardBlockEntity;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity;
import io.github.nishiki001.rttc.content.zipline.ZipPostBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Block entity types. */
public final class ModBlockEntities {
    @SuppressWarnings("DataFlowIssue") // the data-fixer type may be null for mod block entities
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VolcanicVentBlockEntity>> VOLCANIC_VENT =
            ModRegistries.BLOCK_ENTITY_TYPES.register("volcanic_vent", () -> BlockEntityType.Builder.of(VolcanicVentBlockEntity::new, ModBlocks.VOLCANIC_VENT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BloomeryBlockEntity>> BLOOMERY =
            ModRegistries.BLOCK_ENTITY_TYPES.register("bloomery",
                    () -> BlockEntityType.Builder.of(BloomeryBlockEntity::new, ModBlocks.BLOOMERY.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> CRUCIBLE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("crucible",
                    () -> BlockEntityType.Builder.of(CrucibleBlockEntity::new, ModBlocks.CRUCIBLE.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterWheelBlockEntity>> WATER_WHEEL =
            ModRegistries.BLOCK_ENTITY_TYPES.register("water_wheel",
                    () -> BlockEntityType.Builder.of(WaterWheelBlockEntity::new, ModBlocks.WATER_WHEEL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CarouselBlockEntity>> CAROUSEL = ModRegistries.BLOCK_ENTITY_TYPES.register("carousel",
            () -> BlockEntityType.Builder.of(CarouselBlockEntity::new, ModBlocks.CAROUSEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TreadwheelBlockEntity>> TREADWHEEL = ModRegistries.BLOCK_ENTITY_TYPES.register("treadwheel",
            () -> BlockEntityType.Builder.of(TreadwheelBlockEntity::new, ModBlocks.TREADWHEEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HorseMillBlockEntity>> HORSE_MILL =
            ModRegistries.BLOCK_ENTITY_TYPES.register("horse_mill",
                    () -> BlockEntityType.Builder.of(HorseMillBlockEntity::new, ModBlocks.HORSE_MILL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindmillBlockEntity>> WINDMILL =
            ModRegistries.BLOCK_ENTITY_TYPES.register("windmill",
                    () -> BlockEntityType.Builder.of(WindmillBlockEntity::new, ModBlocks.WINDMILL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SawBlockEntity>> SAW =
            ModRegistries.BLOCK_ENTITY_TYPES.register("saw", () -> BlockEntityType.Builder.of(SawBlockEntity::new, ModBlocks.SAW.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BellowsBlockEntity>> BELLOWS =
            ModRegistries.BLOCK_ENTITY_TYPES.register("bellows",
                    () -> BlockEntityType.Builder.of(BellowsBlockEntity::new, ModBlocks.BELLOWS.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MillstoneBlockEntity>> MILLSTONE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("millstone",
                    () -> BlockEntityType.Builder.of(MillstoneBlockEntity::new, ModBlocks.MILLSTONE.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AgitatedVatBlockEntity>> AGITATED_VAT =
            ModRegistries.BLOCK_ENTITY_TYPES.register("agitated_vat",
                    () -> BlockEntityType.Builder.of(AgitatedVatBlockEntity::new, ModBlocks.AGITATED_VAT.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmokestackBlockEntity>> SMOKESTACK = ModRegistries.BLOCK_ENTITY_TYPES.register("smokestack",
            () -> BlockEntityType.Builder.of(SmokestackBlockEntity::new, ModBlocks.SMOKESTACK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamHoodBlockEntity>> STEAM_HOOD = ModRegistries.BLOCK_ENTITY_TYPES.register("steam_hood",
            () -> BlockEntityType.Builder.of(SteamHoodBlockEntity::new, ModBlocks.STEAM_HOOD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DredgeBlockEntity>> DREDGE = ModRegistries.BLOCK_ENTITY_TYPES.register("dredge",
            () -> BlockEntityType.Builder.of(DredgeBlockEntity::new, ModBlocks.DREDGE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MineralTrapBlockEntity>> MINERAL_TRAP = ModRegistries.BLOCK_ENTITY_TYPES.register("mineral_trap",
            () -> BlockEntityType.Builder.of(MineralTrapBlockEntity::new, ModBlocks.MINERAL_TRAP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoilerBlockEntity>> BOILER =
            ModRegistries.BLOCK_ENTITY_TYPES.register("boiler",
                    () -> BlockEntityType.Builder.of(BoilerBlockEntity::new, ModBlocks.BOILER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LargeBoilerBlockEntity>> LARGE_BOILER =
            ModRegistries.BLOCK_ENTITY_TYPES.register("large_boiler",
                    () -> BlockEntityType.Builder.of(LargeBoilerBlockEntity::new, ModBlocks.LARGE_BOILER.get(), ModBlocks.STEEL_BOILER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamEngineBlockEntity>> STEAM_ENGINE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("steam_engine",
                    () -> BlockEntityType.Builder.of(SteamEngineBlockEntity::new, ModBlocks.STEAM_ENGINE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TripHammerBlockEntity>> TRIP_HAMMER =
            ModRegistries.BLOCK_ENTITY_TYPES.register("trip_hammer",
                    () -> BlockEntityType.Builder.of(TripHammerBlockEntity::new, ModBlocks.TRIP_HAMMER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeamEngineBlockEntity>> BEAM_ENGINE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("beam_engine", () -> BlockEntityType.Builder.of(BeamEngineBlockEntity::new, ModBlocks.BEAM_ENGINE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FanBlockEntity>> FAN =
            ModRegistries.BLOCK_ENTITY_TYPES.register("fan", () -> BlockEntityType.Builder.of(FanBlockEntity::new, ModBlocks.FAN.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WinchBlockEntity>> WINCH =
            ModRegistries.BLOCK_ENTITY_TYPES.register("winch", () -> BlockEntityType.Builder.of(WinchBlockEntity::new, ModBlocks.WINCH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WeightDrumBlockEntity>> WEIGHT_DRUM =
            ModRegistries.BLOCK_ENTITY_TYPES.register("weight_drum", () -> BlockEntityType.Builder.of(WeightDrumBlockEntity::new, ModBlocks.WEIGHT_DRUM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EscapementBlockEntity>> ESCAPEMENT =
            ModRegistries.BLOCK_ENTITY_TYPES.register("escapement", () -> BlockEntityType.Builder.of(EscapementBlockEntity::new, ModBlocks.ESCAPEMENT.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WhistleBlockEntity>> WHISTLE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("whistle", () -> BlockEntityType.Builder.of(WhistleBlockEntity::new, ModBlocks.WHISTLE.get(), ModBlocks.CALLIOPE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FloodGateBlockEntity>> FLOOD_GATE = ModRegistries.BLOCK_ENTITY_TYPES.register("flood_gate",
            () -> BlockEntityType.Builder.of(FloodGateBlockEntity::new, ModBlocks.FLOOD_GATE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaultDoorBlockEntity>> VAULT_DOOR = ModRegistries.BLOCK_ENTITY_TYPES.register("vault_door",
            () -> BlockEntityType.Builder.of(VaultDoorBlockEntity::new, ModBlocks.VAULT_DOOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrawbridgeBlockEntity>> DRAWBRIDGE = ModRegistries.BLOCK_ENTITY_TYPES.register("drawbridge",
            () -> BlockEntityType.Builder.of(DrawbridgeBlockEntity::new, ModBlocks.DRAWBRIDGE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LevelCrossingBlockEntity>> LEVEL_CROSSING = ModRegistries.BLOCK_ENTITY_TYPES.register("level_crossing",
            () -> BlockEntityType.Builder.of(LevelCrossingBlockEntity::new, ModBlocks.LEVEL_CROSSING.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FeedingTroughBlockEntity>> FEEDING_TROUGH = ModRegistries.BLOCK_ENTITY_TYPES.register("feeding_trough",
            () -> BlockEntityType.Builder.of(FeedingTroughBlockEntity::new, ModBlocks.FEEDING_TROUGH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BaitPostBlockEntity>> BAIT_POST = ModRegistries.BLOCK_ENTITY_TYPES.register("bait_post",
            () -> BlockEntityType.Builder.of(BaitPostBlockEntity::new, ModBlocks.BAIT_POST.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrandApiaryBlockEntity>> GRAND_APIARY = ModRegistries.BLOCK_ENTITY_TYPES.register("grand_apiary",
            () -> BlockEntityType.Builder.of(GrandApiaryBlockEntity::new, ModBlocks.GRAND_APIARY.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HiveBlockEntity>> HIVE = ModRegistries.BLOCK_ENTITY_TYPES.register("hive",
            () -> BlockEntityType.Builder.of(HiveBlockEntity::new, ModBlocks.BEEHOUSE.get(), ModBlocks.APIARY.get(), ModBlocks.BEE_TOWER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PrintingPressBlockEntity>> PRINTING_PRESS = ModRegistries.BLOCK_ENTITY_TYPES.register("printing_press",
            () -> BlockEntityType.Builder.of(PrintingPressBlockEntity::new, ModBlocks.PRINTING_PRESS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HourglassBlockEntity>> HOURGLASS = ModRegistries.BLOCK_ENTITY_TYPES.register("hourglass",
            () -> BlockEntityType.Builder.of(HourglassBlockEntity::new, ModBlocks.HOURGLASS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindChimesBlockEntity>> WIND_CHIMES = ModRegistries.BLOCK_ENTITY_TYPES.register("wind_chimes",
            () -> BlockEntityType.Builder.of(WindChimesBlockEntity::new, ModBlocks.WIND_CHIMES.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CentrifugeBlockEntity>> CENTRIFUGE = ModRegistries.BLOCK_ENTITY_TYPES.register("centrifuge",
            () -> BlockEntityType.Builder.of(CentrifugeBlockEntity::new, ModBlocks.CENTRIFUGE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShearerBlockEntity>> SHEARER = ModRegistries.BLOCK_ENTITY_TYPES.register("shearer",
            () -> BlockEntityType.Builder.of(ShearerBlockEntity::new, ModBlocks.SHEARER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PhonographBlockEntity>> PHONOGRAPH = ModRegistries.BLOCK_ENTITY_TYPES.register("phonograph",
            () -> BlockEntityType.Builder.of(PhonographBlockEntity::new, ModBlocks.PHONOGRAPH.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpeakerBlockEntity>> SPEAKER = ModRegistries.BLOCK_ENTITY_TYPES.register("speaker",
            () -> BlockEntityType.Builder.of(SpeakerBlockEntity::new, ModBlocks.SPEAKER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ToyTrainBlockEntity>> TOY_TRAIN = ModRegistries.BLOCK_ENTITY_TYPES.register("toy_train",
            () -> BlockEntityType.Builder.of(ToyTrainBlockEntity::new, ModBlocks.TOY_RAILS.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SequencerBlockEntity>> SEQUENCER = ModRegistries.BLOCK_ENTITY_TYPES.register("sequencer",
            () -> BlockEntityType.Builder.of(SequencerBlockEntity::new, ModBlocks.SEQUENCER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WatcherBlockEntity>> WATCHER = ModRegistries.BLOCK_ENTITY_TYPES.register("watcher",
            () -> BlockEntityType.Builder.of(WatcherBlockEntity::new, ModBlocks.WATCHER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StepControllerBlockEntity>> STEP_CONTROLLER = ModRegistries.BLOCK_ENTITY_TYPES.register("step_controller",
            () -> BlockEntityType.Builder.of(StepControllerBlockEntity::new, ModBlocks.STEP_CONTROLLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HologramTableBlockEntity>> HOLOGRAM_TABLE = ModRegistries.BLOCK_ENTITY_TYPES.register("hologram_table",
            () -> BlockEntityType.Builder.of(HologramTableBlockEntity::new, ModBlocks.HOLOGRAM_TABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StarProjectorBlockEntity>> STAR_PROJECTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("star_projector",
            () -> BlockEntityType.Builder.of(StarProjectorBlockEntity::new, ModBlocks.STAR_PROJECTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SwingBlockEntity>> SWING = ModRegistries.BLOCK_ENTITY_TYPES.register("swing",
            () -> BlockEntityType.Builder.of(SwingBlockEntity::new, ModBlocks.SWING.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadarBlockEntity>> RADAR = ModRegistries.BLOCK_ENTITY_TYPES.register("radar",
            () -> BlockEntityType.Builder.of(RadarBlockEntity::new, ModBlocks.RADAR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PopcornMachineBlockEntity>> POPCORN_MACHINE = ModRegistries.BLOCK_ENTITY_TYPES.register("popcorn_machine",
            () -> BlockEntityType.Builder.of(PopcornMachineBlockEntity::new, ModBlocks.POPCORN_MACHINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoffeeMachineBlockEntity>> COFFEE_MACHINE = ModRegistries.BLOCK_ENTITY_TYPES.register("coffee_machine",
            () -> BlockEntityType.Builder.of(CoffeeMachineBlockEntity::new, ModBlocks.COFFEE_MACHINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AirCompressorBlockEntity>> AIR_COMPRESSOR = ModRegistries.BLOCK_ENTITY_TYPES.register("air_compressor",
            () -> BlockEntityType.Builder.of(AirCompressorBlockEntity::new, ModBlocks.AIR_COMPRESSOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CryostatBlockEntity>> CRYOSTAT = ModRegistries.BLOCK_ENTITY_TYPES.register("cryostat",
            () -> BlockEntityType.Builder.of(CryostatBlockEntity::new, ModBlocks.CRYOSTAT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectrolyzerBlockEntity>> ELECTROLYZER = ModRegistries.BLOCK_ENTITY_TYPES.register("electrolyzer",
            () -> BlockEntityType.Builder.of(ElectrolyzerBlockEntity::new, ModBlocks.ELECTROLYZER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryBankBlockEntity>> BATTERY_BANK = ModRegistries.BLOCK_ENTITY_TYPES.register("battery_bank",
            () -> BlockEntityType.Builder.of(BatteryBankBlockEntity::new, ModBlocks.BATTERY_BANK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CupboardBlockEntity>> CUPBOARD = ModRegistries.BLOCK_ENTITY_TYPES.register("cupboard",
            () -> BlockEntityType.Builder.of(CupboardBlockEntity::new, ModBlocks.CUPBOARD.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterTowerBlockEntity>> WATER_TOWER = ModRegistries.BLOCK_ENTITY_TYPES.register("water_tower",
            () -> BlockEntityType.Builder.of(WaterTowerBlockEntity::new, ModBlocks.WATER_TOWER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LoadingStationBlockEntity>> LOADING_STATION = ModRegistries.BLOCK_ENTITY_TYPES.register("loading_station",
            () -> BlockEntityType.Builder.of(LoadingStationBlockEntity::new, ModBlocks.LOADING_STATION.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SpaceElevatorBlockEntity>> SPACE_ELEVATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("space_elevator",
            () -> BlockEntityType.Builder.of(SpaceElevatorBlockEntity::new, ModBlocks.SPACE_ELEVATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrbitalDockBlockEntity>> ORBITAL_DOCK = ModRegistries.BLOCK_ENTITY_TYPES.register("orbital_dock",
            () -> BlockEntityType.Builder.of(OrbitalDockBlockEntity::new, ModBlocks.ORBITAL_DOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuantumStorageBlockEntity>> QUANTUM_STORAGE = ModRegistries.BLOCK_ENTITY_TYPES.register("quantum_storage",
            () -> BlockEntityType.Builder.of(QuantumStorageBlockEntity::new, ModBlocks.QUANTUM_STORAGE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CraftingPortBlockEntity>> CRAFTING_PORT = ModRegistries.BLOCK_ENTITY_TYPES.register("crafting_port",
            () -> BlockEntityType.Builder.of(CraftingPortBlockEntity::new, ModBlocks.CRAFTING_PORT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExportPortBlockEntity>> EXPORT_PORT = ModRegistries.BLOCK_ENTITY_TYPES.register("export_port",
            () -> BlockEntityType.Builder.of(ExportPortBlockEntity::new, ModBlocks.EXPORT_PORT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ArcFurnaceBlockEntity>> ARC_FURNACE = ModRegistries.BLOCK_ENTITY_TYPES.register("arc_furnace",
            () -> BlockEntityType.Builder.of(ArcFurnaceBlockEntity::new, ModBlocks.ARC_FURNACE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParticleColliderBlockEntity>> PARTICLE_COLLIDER = ModRegistries.BLOCK_ENTITY_TYPES.register("particle_collider",
            () -> BlockEntityType.Builder.of(ParticleColliderBlockEntity::new, ModBlocks.PARTICLE_COLLIDER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadioTelescopeBlockEntity>> RADIO_TELESCOPE = ModRegistries.BLOCK_ENTITY_TYPES.register("radio_telescope",
            () -> BlockEntityType.Builder.of(RadioTelescopeBlockEntity::new, ModBlocks.RADIO_TELESCOPE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TremorFernBlockEntity>> TREMOR_FERN = ModRegistries.BLOCK_ENTITY_TYPES.register("tremor_fern",
            () -> BlockEntityType.Builder.of(TremorFernBlockEntity::new, ModBlocks.TREMOR_FERN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrystalVatBlockEntity>> CRYSTAL_VAT = ModRegistries.BLOCK_ENTITY_TYPES.register("crystal_vat",
            () -> BlockEntityType.Builder.of(CrystalVatBlockEntity::new, ModBlocks.CRYSTAL_VAT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LeachingPlantBlockEntity>> LEACHING_PLANT = ModRegistries.BLOCK_ENTITY_TYPES.register("leaching_plant",
            () -> BlockEntityType.Builder.of(LeachingPlantBlockEntity::new, ModBlocks.LEACHING_PLANT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AtmosphereSpireBlockEntity>> ATMOSPHERE_SPIRE = ModRegistries.BLOCK_ENTITY_TYPES.register("atmosphere_spire",
            () -> BlockEntityType.Builder.of(AtmosphereSpireBlockEntity::new, ModBlocks.ATMOSPHERE_SPIRE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InductionSpireBlockEntity>> INDUCTION_SPIRE = ModRegistries.BLOCK_ENTITY_TYPES.register("induction_spire",
            () -> BlockEntityType.Builder.of(InductionSpireBlockEntity::new, ModBlocks.INDUCTION_SPIRE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AsteroidCatcherBlockEntity>> ASTEROID_CATCHER = ModRegistries.BLOCK_ENTITY_TYPES.register("asteroid_catcher",
            () -> BlockEntityType.Builder.of(AsteroidCatcherBlockEntity::new, ModBlocks.ASTEROID_CATCHER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectrolysisHallBlockEntity>> ELECTROLYSIS_HALL = ModRegistries.BLOCK_ENTITY_TYPES.register("electrolysis_hall",
            () -> BlockEntityType.Builder.of(ElectrolysisHallBlockEntity::new, ModBlocks.ELECTROLYSIS_HALL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WarpGateBlockEntity>> WARP_GATE = ModRegistries.BLOCK_ENTITY_TYPES.register("warp_gate",
            () -> BlockEntityType.Builder.of(WarpGateBlockEntity::new, ModBlocks.WARP_GATE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoreLaserBlockEntity>> CORE_LASER = ModRegistries.BLOCK_ENTITY_TYPES.register("core_laser",
            () -> BlockEntityType.Builder.of(CoreLaserBlockEntity::new, ModBlocks.CORE_LASER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExportDepotBlockEntity>> EXPORT_DEPOT = ModRegistries.BLOCK_ENTITY_TYPES.register("export_depot",
            () -> BlockEntityType.Builder.of(ExportDepotBlockEntity::new, ModBlocks.EXPORT_DEPOT.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FusionReactorBlockEntity>> FUSION_REACTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("fusion_reactor",
            () -> BlockEntityType.Builder.of(FusionReactorBlockEntity::new, ModBlocks.FUSION_REACTOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BankTerminalBlockEntity>> BANK_TERMINAL = ModRegistries.BLOCK_ENTITY_TYPES.register("bank_terminal",
            () -> BlockEntityType.Builder.of(BankTerminalBlockEntity::new, ModBlocks.BANK_TERMINAL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FreezerBlockEntity>> FREEZER = ModRegistries.BLOCK_ENTITY_TYPES.register("freezer",
            () -> BlockEntityType.Builder.of(FreezerBlockEntity::new, ModBlocks.FREEZER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MelterBlockEntity>> MELTER = ModRegistries.BLOCK_ENTITY_TYPES.register("melter",
            () -> BlockEntityType.Builder.of(MelterBlockEntity::new, ModBlocks.MELTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CarrierMotorBlockEntity>> CARRIER_MOTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("carrier_motor",
            () -> BlockEntityType.Builder.of(CarrierMotorBlockEntity::new, ModBlocks.CARRIER_MOTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MonsterMachineBlockEntity>> MONSTER_MACHINE = ModRegistries.BLOCK_ENTITY_TYPES.register("monster_machine",
            () -> BlockEntityType.Builder.of(MonsterMachineBlockEntity::new, ModBlocks.MONSTER_MACHINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExperienceDrainBlockEntity>> EXPERIENCE_DRAIN = ModRegistries.BLOCK_ENTITY_TYPES.register("experience_drain",
            () -> BlockEntityType.Builder.of(ExperienceDrainBlockEntity::new, ModBlocks.EXPERIENCE_DRAIN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EngraverBlockEntity>> ENGRAVER = ModRegistries.BLOCK_ENTITY_TYPES.register("engraver",
            () -> BlockEntityType.Builder.of(EngraverBlockEntity::new, ModBlocks.ENGRAVER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrewingVatBlockEntity>> BREWING_VAT = ModRegistries.BLOCK_ENTITY_TYPES.register("brewing_vat",
            () -> BlockEntityType.Builder.of(BrewingVatBlockEntity::new, ModBlocks.BREWING_VAT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TradingPostBlockEntity>> TRADING_POST = ModRegistries.BLOCK_ENTITY_TYPES.register("trading_post",
            () -> BlockEntityType.Builder.of(TradingPostBlockEntity::new, ModBlocks.TRADING_POST.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidSpoutBlockEntity>> FLUID_SPOUT = ModRegistries.BLOCK_ENTITY_TYPES.register("fluid_spout",
            () -> BlockEntityType.Builder.of(FluidSpoutBlockEntity::new, ModBlocks.FLUID_SPOUT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BrazierBlockEntity>> BRAZIER = ModRegistries.BLOCK_ENTITY_TYPES.register("brazier",
            () -> BlockEntityType.Builder.of(BrazierBlockEntity::new, ModBlocks.BRAZIER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RelayBlockEntity>> RELAY = ModRegistries.BLOCK_ENTITY_TYPES.register("relay",
            () -> BlockEntityType.Builder.of(RelayBlockEntity::new, ModBlocks.RELAY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThermopileBlockEntity>> THERMOPILE = ModRegistries.BLOCK_ENTITY_TYPES.register("thermopile",
            () -> BlockEntityType.Builder.of(ThermopileBlockEntity::new, ModBlocks.THERMOPILE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VaporizerBlockEntity>> VAPORIZER = ModRegistries.BLOCK_ENTITY_TYPES.register("vaporizer",
            () -> BlockEntityType.Builder.of(VaporizerBlockEntity::new, ModBlocks.VAPORIZER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeleportJammerBlockEntity>> TELEPORT_JAMMER = ModRegistries.BLOCK_ENTITY_TYPES.register("teleport_jammer",
            () -> BlockEntityType.Builder.of(TeleportJammerBlockEntity::new, ModBlocks.TELEPORT_JAMMER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PocketRoomBlockEntity>> POCKET_ROOM = ModRegistries.BLOCK_ENTITY_TYPES.register("pocket_room",
            () -> BlockEntityType.Builder.of(PocketRoomBlockEntity::new, ModBlocks.POCKET_ROOM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RoomPortBlockEntity>> ROOM_PORT = ModRegistries.BLOCK_ENTITY_TYPES.register("room_port",
            () -> BlockEntityType.Builder.of(RoomPortBlockEntity::new, ModBlocks.ROOM_PORT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NeonSignBlockEntity>> NEON_SIGN = ModRegistries.BLOCK_ENTITY_TYPES.register("neon_sign",
            () -> BlockEntityType.Builder.of(NeonSignBlockEntity::new, ModBlocks.NEON_SIGN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SkySignBlockEntity>> SKY_SIGN = ModRegistries.BLOCK_ENTITY_TYPES.register("sky_sign",
            () -> BlockEntityType.Builder.of(SkySignBlockEntity::new, ModBlocks.SKY_SIGN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CollectorBlockEntity>> COLLECTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("collector",
            () -> BlockEntityType.Builder.of(CollectorBlockEntity::new, ModBlocks.COLLECTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RobotArmBlockEntity>> ROBOT_ARM = ModRegistries.BLOCK_ENTITY_TYPES.register("robot_arm",
            () -> BlockEntityType.Builder.of(RobotArmBlockEntity::new, ModBlocks.ROBOT_ARM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ParcelOfficeBlockEntity>> PARCEL_OFFICE = ModRegistries.BLOCK_ENTITY_TYPES.register("parcel_office",
            () -> BlockEntityType.Builder.of(ParcelOfficeBlockEntity::new, ModBlocks.PARCEL_OFFICE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MissionControlBlockEntity>> MISSION_CONTROL = ModRegistries.BLOCK_ENTITY_TYPES.register("mission_control",
            () -> BlockEntityType.Builder.of(MissionControlBlockEntity::new, ModBlocks.MISSION_CONTROL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WeatherStationBlockEntity>> WEATHER_STATION = ModRegistries.BLOCK_ENTITY_TYPES.register("weather_station",
            () -> BlockEntityType.Builder.of(WeatherStationBlockEntity::new, ModBlocks.WEATHER_STATION.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KegBlockEntity>> KEG = ModRegistries.BLOCK_ENTITY_TYPES.register("keg",
            () -> BlockEntityType.Builder.of(KegBlockEntity::new, ModBlocks.KEG.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaidTableBlockEntity>> LAID_TABLE = ModRegistries.BLOCK_ENTITY_TYPES.register("laid_table",
            () -> BlockEntityType.Builder.of(LaidTableBlockEntity::new, ModBlocks.LAID_TABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShowcaseBlockEntity>> SHOWCASE = ModRegistries.BLOCK_ENTITY_TYPES.register("showcase",
            () -> BlockEntityType.Builder.of(ShowcaseBlockEntity::new, ModBlocks.SHOWCASE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AquariumBlockEntity>> AQUARIUM = ModRegistries.BLOCK_ENTITY_TYPES.register("aquarium",
            () -> BlockEntityType.Builder.of(AquariumBlockEntity::new, ModBlocks.AQUARIUM.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelPumpBlockEntity>> FUEL_PUMP = ModRegistries.BLOCK_ENTITY_TYPES.register("fuel_pump",
            () -> BlockEntityType.Builder.of(FuelPumpBlockEntity::new, ModBlocks.FUEL_PUMP.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LighthouseBlockEntity>> LIGHTHOUSE = ModRegistries.BLOCK_ENTITY_TYPES.register("lighthouse",
            () -> BlockEntityType.Builder.of(LighthouseBlockEntity::new, ModBlocks.LIGHTHOUSE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LifeSupportBlockEntity>> LIFE_SUPPORT = ModRegistries.BLOCK_ENTITY_TYPES.register("life_support",
            () -> BlockEntityType.Builder.of(LifeSupportBlockEntity::new, ModBlocks.LIFE_SUPPORT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TerraformerBlockEntity>> TERRAFORMER = ModRegistries.BLOCK_ENTITY_TYPES.register("terraformer",
            () -> BlockEntityType.Builder.of(TerraformerBlockEntity::new, ModBlocks.TERRAFORMER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GreenhouseBlockEntity>> GREENHOUSE = ModRegistries.BLOCK_ENTITY_TYPES.register("greenhouse_control",
            () -> BlockEntityType.Builder.of(GreenhouseBlockEntity::new, ModBlocks.GREENHOUSE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OxygenVentBlockEntity>> OXYGEN_VENT = ModRegistries.BLOCK_ENTITY_TYPES.register("oxygen_vent",
            () -> BlockEntityType.Builder.of(OxygenVentBlockEntity::new, ModBlocks.OXYGEN_VENT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GraveBlockEntity>> GRAVE = ModRegistries.BLOCK_ENTITY_TYPES.register("grave",
            () -> BlockEntityType.Builder.of(GraveBlockEntity::new, ModBlocks.GRAVE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReturnCapsuleBlockEntity>> RETURN_CAPSULE = ModRegistries.BLOCK_ENTITY_TYPES.register("return_capsule",
            () -> BlockEntityType.Builder.of(ReturnCapsuleBlockEntity::new, ModBlocks.RETURN_CAPSULE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MoonFieldBlockEntity>> MOON_FIELD = ModRegistries.BLOCK_ENTITY_TYPES.register("moon_field",
            () -> BlockEntityType.Builder.of(MoonFieldBlockEntity::new, ModBlocks.MOON_FIELD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LightningTowerBlockEntity>> LIGHTNING_TOWER = ModRegistries.BLOCK_ENTITY_TYPES.register("lightning_tower",
            () -> BlockEntityType.Builder.of(LightningTowerBlockEntity::new, ModBlocks.LIGHTNING_TOWER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidGeneratorBlockEntity>> FLUID_GENERATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("fluid_generator",
            () -> BlockEntityType.Builder.of(FluidGeneratorBlockEntity::new, ModBlocks.LAVA_GENERATOR.get(), ModBlocks.COMBUSTION_GENERATOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SeedPressBlockEntity>> SEED_PRESS = ModRegistries.BLOCK_ENTITY_TYPES.register("seed_press",
            () -> BlockEntityType.Builder.of(SeedPressBlockEntity::new, ModBlocks.SEED_PRESS.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FermenterBlockEntity>> FERMENTER = ModRegistries.BLOCK_ENTITY_TYPES.register("fermenter",
            () -> BlockEntityType.Builder.of(FermenterBlockEntity::new, ModBlocks.FERMENTER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BioRefineryBlockEntity>> BIO_REFINERY = ModRegistries.BLOCK_ENTITY_TYPES.register("bio_refinery",
            () -> BlockEntityType.Builder.of(BioRefineryBlockEntity::new, ModBlocks.BIO_REFINERY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SprinklerBlockEntity>> SPRINKLER = ModRegistries.BLOCK_ENTITY_TYPES.register("sprinkler",
            () -> BlockEntityType.Builder.of(SprinklerBlockEntity::new, ModBlocks.SPRINKLER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StampMillBlockEntity>> STAMP_MILL =
            ModRegistries.BLOCK_ENTITY_TYPES.register("stamp_mill", () -> BlockEntityType.Builder.of(StampMillBlockEntity::new, ModBlocks.STAMP_MILL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamBloomeryBlockEntity>> STEAM_BLOOMERY =
            ModRegistries.BLOCK_ENTITY_TYPES.register("steam_bloomery",
                    () -> BlockEntityType.Builder.of(SteamBloomeryBlockEntity::new, ModBlocks.STEAM_BLOOMERY.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamCrucibleBlockEntity>> STEAM_CRUCIBLE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("steam_crucible",
                    () -> BlockEntityType.Builder.of(SteamCrucibleBlockEntity::new, ModBlocks.STEAM_CRUCIBLE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidHatchBlockEntity>> FLUID_HATCH =
            ModRegistries.BLOCK_ENTITY_TYPES.register("fluid_hatch",
                    () -> BlockEntityType.Builder.of(FluidHatchBlockEntity::new, ModBlocks.FLUID_HATCH.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemHatchBlockEntity>> ITEM_HATCH = ModRegistries.BLOCK_ENTITY_TYPES.register("item_hatch",
            () -> BlockEntityType.Builder.of(ItemHatchBlockEntity::new, ModBlocks.ITEM_HATCH.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MaglevFeederBlockEntity>> MAGLEV_FEEDER = ModRegistries.BLOCK_ENTITY_TYPES.register("maglev_feeder",
            () -> BlockEntityType.Builder.of(MaglevFeederBlockEntity::new, ModBlocks.MAGLEV_FEEDER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnergyHatchBlockEntity>> ENERGY_HATCH = ModRegistries.BLOCK_ENTITY_TYPES.register("energy_hatch",
            () -> BlockEntityType.Builder.of(EnergyHatchBlockEntity::new, ModBlocks.ENERGY_HATCH.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBlockEntity>> PUMP =
            ModRegistries.BLOCK_ENTITY_TYPES.register("pump",
                    () -> BlockEntityType.Builder.of(PumpBlockEntity::new, ModBlocks.PUMP.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrillBlockEntity>> DRILL =
            ModRegistries.BLOCK_ENTITY_TYPES.register("drill",
                    () -> BlockEntityType.Builder.of(DrillBlockEntity::new, ModBlocks.DRILL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ItemPipeBlockEntity>> ITEM_PIPE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("item_pipe",
                    () -> BlockEntityType.Builder.of(ItemPipeBlockEntity::new,
                            Stream.concat(ModBlocks.ITEM_PIPES.values().stream(), Stream.of(ModBlocks.GLASS_ITEM_PIPE)).map(DeferredBlock::get).filter(p -> !(p instanceof SortingPipeBlock || p instanceof ExtractorPipeBlock)).toArray(Block[]::new)).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SortingPipeBlockEntity>> SORTING_PIPE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("sorting_pipe",
                    () -> BlockEntityType.Builder.of(SortingPipeBlockEntity::new, ModBlocks.ITEM_PIPES.get(PipeMaterial.DIAMOND).get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExtractorPipeBlockEntity>> EXTRACTOR_PIPE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("wooden_pipe",
                    () -> BlockEntityType.Builder.of(ExtractorPipeBlockEntity::new, ModBlocks.ITEM_PIPES.get(PipeMaterial.WOOD).get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidPipeBlockEntity>> FLUID_PIPE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("fluid_pipe", () -> BlockEntityType.Builder.of(FluidPipeBlockEntity::new, ModBlocks.FLUID_PIPE.get(), ModBlocks.GLASS_FLUID_PIPE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidExtractorPipeBlockEntity>> FLUID_EXTRACTOR_PIPE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("wooden_fluid_pipe",
                    () -> BlockEntityType.Builder.of(FluidExtractorPipeBlockEntity::new, ModBlocks.FLUID_EXTRACTOR_PIPE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ActuatorBlockEntity>> ACTUATOR =
            ModRegistries.BLOCK_ENTITY_TYPES.register("mechanical_actuator",
                    () -> BlockEntityType.Builder.of(ActuatorBlockEntity::new, ModBlocks.ACTUATOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CokeOvenBlockEntity>> COKE_OVEN =
            ModRegistries.BLOCK_ENTITY_TYPES.register("coke_oven", () -> BlockEntityType.Builder.of(CokeOvenBlockEntity::new, ModBlocks.COKE_OVEN.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlastFurnaceBlockEntity>> BLAST_FURNACE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("blast_furnace",
                    () -> BlockEntityType.Builder.of(BlastFurnaceBlockEntity::new, ModBlocks.BLAST_FURNACE.get()).build(null));

    /** All metal chests share it. */
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MetalChestBlockEntity>> METAL_CHEST =
            ModRegistries.BLOCK_ENTITY_TYPES.register("metal_chest", () -> BlockEntityType.Builder.of(MetalChestBlockEntity::new,
                    ModBlocks.METAL_CHESTS.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankBlockEntity>> TANK =
            ModRegistries.BLOCK_ENTITY_TYPES.register("tank", () -> BlockEntityType.Builder.of(TankBlockEntity::new,
                    ModBlocks.TANKS.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockBreakerBlockEntity>> BLOCK_BREAKER = ModRegistries.BLOCK_ENTITY_TYPES.register("block_breaker",
            () -> BlockEntityType.Builder.of(BlockBreakerBlockEntity::new, ModBlocks.BLOCK_BREAKER.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BlockPlacerBlockEntity>> BLOCK_PLACER = ModRegistries.BLOCK_ENTITY_TYPES.register("block_placer",
            () -> BlockEntityType.Builder.of(BlockPlacerBlockEntity::new, ModBlocks.BLOCK_PLACER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MechanicalHandBlockEntity>> MECHANICAL_HAND = ModRegistries.BLOCK_ENTITY_TYPES.register("mechanical_hand",
            () -> BlockEntityType.Builder.of(MechanicalHandBlockEntity::new, ModBlocks.MECHANICAL_HAND.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrateBlockEntity>> CRATE =
            ModRegistries.BLOCK_ENTITY_TYPES.register("crate", () -> BlockEntityType.Builder.of(CrateBlockEntity::new,
                    ModBlocks.CRATES.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    /** Lets pipes and other mods' machines reach our inventories, the way NeoForge does it for vanilla's. */
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DynamoBlockEntity>> DYNAMO = ModRegistries.BLOCK_ENTITY_TYPES.register("dynamo",
            () -> BlockEntityType.Builder.of(DynamoBlockEntity::new, ModBlocks.DYNAMO.get(), ModBlocks.COBALT_DYNAMO.get(), ModBlocks.NEODYMIUM_DYNAMO.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AccumulatorBlockEntity>> ACCUMULATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("accumulator",
            () -> BlockEntityType.Builder.of(AccumulatorBlockEntity::new, ModBlocks.ACCUMULATOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LampBlockEntity>> LAMP = ModRegistries.BLOCK_ENTITY_TYPES.register("electric_lamp",
            () -> BlockEntityType.Builder.of(LampBlockEntity::new, ModBlocks.LAMP.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MaceratorBlockEntity>> MACERATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("macerator",
            () -> BlockEntityType.Builder.of(MaceratorBlockEntity::new, ModBlocks.MACERATOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricFurnaceBlockEntity>> ELECTRIC_FURNACE = ModRegistries.BLOCK_ENTITY_TYPES.register("electric_furnace",
            () -> BlockEntityType.Builder.of(ElectricFurnaceBlockEntity::new, ModBlocks.ELECTRIC_FURNACE.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MatterFabricatorBlockEntity>> MATTER_FABRICATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("matter_fabricator",
            () -> BlockEntityType.Builder.of(MatterFabricatorBlockEntity::new, ModBlocks.MATTER_FABRICATOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupplyCannonBlockEntity>> SUPPLY_CANNON = ModRegistries.BLOCK_ENTITY_TYPES.register("supply_cannon",
            () -> BlockEntityType.Builder.of(SupplyCannonBlockEntity::new, ModBlocks.SUPPLY_CANNON.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SupplyPodBlockEntity>> SUPPLY_POD = ModRegistries.BLOCK_ENTITY_TYPES.register("supply_pod",
            () -> BlockEntityType.Builder.of(SupplyPodBlockEntity::new, ModBlocks.SUPPLY_POD.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RecyclerBlockEntity>> RECYCLER = ModRegistries.BLOCK_ENTITY_TYPES.register("recycler",
            () -> BlockEntityType.Builder.of(RecyclerBlockEntity::new, ModBlocks.RECYCLER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChargingPadBlockEntity>> CHARGING_PAD = ModRegistries.BLOCK_ENTITY_TYPES.register("charging_pad",
            () -> BlockEntityType.Builder.of(ChargingPadBlockEntity::new, ModBlocks.CHARGING_PAD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlatePressBlockEntity>> PLATE_PRESS = ModRegistries.BLOCK_ENTITY_TYPES.register("plate_press",
            () -> BlockEntityType.Builder.of(PlatePressBlockEntity::new, ModBlocks.PLATE_PRESS.get()).build(null));

    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerTerminalBlockEntity>> POWER_TERMINAL = ModRegistries.BLOCK_ENTITY_TYPES.register("power_terminal",
            () -> BlockEntityType.Builder.of(PowerTerminalBlockEntity::new, ModBlocks.POWER_TERMINAL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlternatorBlockEntity>> ALTERNATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("alternator",
            () -> BlockEntityType.Builder.of(AlternatorBlockEntity::new, ModBlocks.ALTERNATOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TransformerBlockEntity>> TRANSFORMER = ModRegistries.BLOCK_ENTITY_TYPES.register("transformer",
            () -> BlockEntityType.Builder.of(TransformerBlockEntity::new, ModBlocks.TRANSFORMER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricityMeterBlockEntity>> ELECTRICITY_METER = ModRegistries.BLOCK_ENTITY_TYPES.register("electricity_meter",
            () -> BlockEntityType.Builder.of(ElectricityMeterBlockEntity::new, ModBlocks.ELECTRICITY_METER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LineTransformerBlockEntity>> LINE_TRANSFORMER = ModRegistries.BLOCK_ENTITY_TYPES.register("line_transformer",
            () -> BlockEntityType.Builder.of(LineTransformerBlockEntity::new, ModBlocks.LINE_TRANSFORMER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RaidSirenBlockEntity>> RAID_SIREN = ModRegistries.BLOCK_ENTITY_TYPES.register("raid_siren",
            () -> BlockEntityType.Builder.of(RaidSirenBlockEntity::new, ModBlocks.RAID_SIREN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SentryGunBlockEntity>> SENTRY_GUN = ModRegistries.BLOCK_ENTITY_TYPES.register("sentry_gun",
            () -> BlockEntityType.Builder.of(SentryGunBlockEntity::new, ModBlocks.SENTRY_GUN.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SearchlightBlockEntity>> SEARCHLIGHT = ModRegistries.BLOCK_ENTITY_TYPES.register("searchlight",
            () -> BlockEntityType.Builder.of(SearchlightBlockEntity::new, ModBlocks.SEARCHLIGHT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeslaCoilBlockEntity>> TESLA_COIL = ModRegistries.BLOCK_ENTITY_TYPES.register("tesla_coil",
            () -> BlockEntityType.Builder.of(TeslaCoilBlockEntity::new, ModBlocks.TESLA_COIL.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MotorBlockEntity>> MOTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("electric_motor",
            () -> BlockEntityType.Builder.of(MotorBlockEntity::new, ModBlocks.MOTOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BuilderBlockEntity>> BUILDER = ModRegistries.BLOCK_ENTITY_TYPES.register("builder",
            () -> BlockEntityType.Builder.of(BuilderBlockEntity::new, ModBlocks.BUILDER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FillerBlockEntity>> FILLER = ModRegistries.BLOCK_ENTITY_TYPES.register("filler",
            () -> BlockEntityType.Builder.of(FillerBlockEntity::new, ModBlocks.FILLER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerPoleBlockEntity>> POWER_POLE = ModRegistries.BLOCK_ENTITY_TYPES.register("power_pole",
            () -> BlockEntityType.Builder.of(PowerPoleBlockEntity::new, ModBlocks.POWER_POLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RacePostBlockEntity>> RACE_POST = ModRegistries.BLOCK_ENTITY_TYPES.register("race_post",
            () -> BlockEntityType.Builder.of(RacePostBlockEntity::new, ModBlocks.RACE_POST.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FinishLineBlockEntity>> FINISH_LINE = ModRegistries.BLOCK_ENTITY_TYPES.register("finish_line",
            () -> BlockEntityType.Builder.of(FinishLineBlockEntity::new, ModBlocks.FINISH_LINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FountainJetBlockEntity>> FOUNTAIN_JET = ModRegistries.BLOCK_ENTITY_TYPES.register("fountain_jet",
            () -> BlockEntityType.Builder.of(FountainJetBlockEntity::new, ModBlocks.FOUNTAIN_JET.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LaserProjectorBlockEntity>> LASER_PROJECTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("laser_projector",
            () -> BlockEntityType.Builder.of(LaserProjectorBlockEntity::new, ModBlocks.LASER_PROJECTOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GarlandHookBlockEntity>> GARLAND_HOOK = ModRegistries.BLOCK_ENTITY_TYPES.register("garland_hook",
            () -> BlockEntityType.Builder.of(GarlandHookBlockEntity::new, ModBlocks.GARLAND_HOOK.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PresentBlockEntity>> PRESENT = ModRegistries.BLOCK_ENTITY_TYPES.register("present",
            () -> BlockEntityType.Builder.of(PresentBlockEntity::new, ModBlocks.PRESENT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DraughtsTableBlockEntity>> DRAUGHTS_TABLE = ModRegistries.BLOCK_ENTITY_TYPES.register("draughts_table",
            () -> BlockEntityType.Builder.of(DraughtsTableBlockEntity::new, ModBlocks.DRAUGHTS_TABLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GalleryBlockEntity>> GALLERY = ModRegistries.BLOCK_ENTITY_TYPES.register("gallery",
            () -> BlockEntityType.Builder.of(GalleryBlockEntity::new, ModBlocks.GALLERY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DartBoardBlockEntity>> DART_BOARD = ModRegistries.BLOCK_ENTITY_TYPES.register("dart_board",
            () -> BlockEntityType.Builder.of(DartBoardBlockEntity::new, ModBlocks.DART_BOARD.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GolfHoleBlockEntity>> GOLF_HOLE = ModRegistries.BLOCK_ENTITY_TYPES.register("golf_hole",
            () -> BlockEntityType.Builder.of(GolfHoleBlockEntity::new, ModBlocks.GOLF_HOLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BowlingPinsBlockEntity>> BOWLING_PINS = ModRegistries.BLOCK_ENTITY_TYPES.register("bowling_pins",
            () -> BlockEntityType.Builder.of(BowlingPinsBlockEntity::new, ModBlocks.BOWLING_PINS.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CablePostBlockEntity>> CABLE_POST = ModRegistries.BLOCK_ENTITY_TYPES.register("cable_post",
            () -> BlockEntityType.Builder.of(CablePostBlockEntity::create, ModBlocks.CABLE_CAR_STATION.get(), ModBlocks.CABLE_PYLON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TelegraphBlockEntity>> TELEGRAPH = ModRegistries.BLOCK_ENTITY_TYPES.register("telegraph",
            () -> BlockEntityType.Builder.of(TelegraphBlockEntity::new, ModBlocks.TELEGRAPH.get(), ModBlocks.TELEGRAPH_POLE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClawMachineBlockEntity>> CLAW_MACHINE = ModRegistries.BLOCK_ENTITY_TYPES.register("claw_machine",
            () -> BlockEntityType.Builder.of(ClawMachineBlockEntity::new, ModBlocks.CLAW_MACHINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ZipPostBlockEntity>> ZIP_POST = ModRegistries.BLOCK_ENTITY_TYPES.register("zip_post",
            () -> BlockEntityType.Builder.of(ZipPostBlockEntity::new, ModBlocks.ZIP_POST.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TowerBellBlockEntity>> TOWER_BELL = ModRegistries.BLOCK_ENTITY_TYPES.register("tower_bell",
            () -> BlockEntityType.Builder.of(TowerBellBlockEntity::new, ModBlocks.TOWER_BELL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CuckooClockBlockEntity>> CUCKOO_CLOCK = ModRegistries.BLOCK_ENTITY_TYPES.register("cuckoo_clock",
            () -> BlockEntityType.Builder.of(CuckooClockBlockEntity::new, ModBlocks.CUCKOO_CLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StationClockBlockEntity>> STATION_CLOCK = ModRegistries.BLOCK_ENTITY_TYPES.register("station_clock",
            () -> BlockEntityType.Builder.of(StationClockBlockEntity::new, ModBlocks.STATION_CLOCK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KeypadBlockEntity>> KEYPAD = ModRegistries.BLOCK_ENTITY_TYPES.register("keypad",
            () -> BlockEntityType.Builder.of(KeypadBlockEntity::new, ModBlocks.KEYPAD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DisplayBoardBlockEntity>> DISPLAY_BOARD = ModRegistries.BLOCK_ENTITY_TYPES.register("display_board",
            () -> BlockEntityType.Builder.of(DisplayBoardBlockEntity::new, ModBlocks.DISPLAY_BOARD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NoticeBoardBlockEntity>> NOTICE_BOARD = ModRegistries.BLOCK_ENTITY_TYPES.register("notice_board",
            () -> BlockEntityType.Builder.of(NoticeBoardBlockEntity::new, ModBlocks.NOTICE_BOARD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MapBoardBlockEntity>> MAP_BOARD = ModRegistries.BLOCK_ENTITY_TYPES.register("map_board",
            () -> BlockEntityType.Builder.of(MapBoardBlockEntity::new, ModBlocks.MAP_BOARD.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RadioBlockEntity>> RADIO = ModRegistries.BLOCK_ENTITY_TYPES.register("radio",
            () -> BlockEntityType.Builder.of(RadioBlockEntity::new, ModBlocks.RADIO.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamCannonBlockEntity>> STEAM_CANNON = ModRegistries.BLOCK_ENTITY_TYPES.register("steam_cannon",
            () -> BlockEntityType.Builder.of(SteamCannonBlockEntity::new, ModBlocks.STEAM_CANNON.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InverterBlockEntity>> INVERTER = ModRegistries.BLOCK_ENTITY_TYPES.register("inverter",
            () -> BlockEntityType.Builder.of(InverterBlockEntity::new, ModBlocks.INVERTER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuarryBlockEntity>> QUARRY = ModRegistries.BLOCK_ENTITY_TYPES.register("quarry",
            () -> BlockEntityType.Builder.of(QuarryBlockEntity::new, ModBlocks.QUARRY.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorBlockEntity>> REACTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("nuclear_reactor",
            () -> BlockEntityType.Builder.of(ReactorBlockEntity::new, ModBlocks.REACTOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SteamTurbineBlockEntity>> STEAM_TURBINE = ModRegistries.BLOCK_ENTITY_TYPES.register("steam_turbine",
            () -> BlockEntityType.Builder.of(SteamTurbineBlockEntity::new, ModBlocks.STEAM_TURBINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolingTowerBlockEntity>> COOLING_TOWER = ModRegistries.BLOCK_ENTITY_TYPES.register("cooling_tower",
            () -> BlockEntityType.Builder.of(CoolingTowerBlockEntity::new, ModBlocks.COOLING_TOWER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeothermalWellBlockEntity>> GEOTHERMAL_WELL = ModRegistries.BLOCK_ENTITY_TYPES.register("geothermal_well",
            () -> BlockEntityType.Builder.of(GeothermalWellBlockEntity::new, ModBlocks.GEOTHERMAL_WELL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EvaporatorBlockEntity>> EVAPORATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("evaporator",
            () -> BlockEntityType.Builder.of(EvaporatorBlockEntity::new, ModBlocks.EVAPORATOR.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarTowerBlockEntity>> SOLAR_TOWER = ModRegistries.BLOCK_ENTITY_TYPES.register("solar_tower",
            () -> BlockEntityType.Builder.of(SolarTowerBlockEntity::new, ModBlocks.SOLAR_TOWER.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeliostatBlockEntity>> HELIOSTAT = ModRegistries.BLOCK_ENTITY_TYPES.register("heliostat",
            () -> BlockEntityType.Builder.of(HeliostatBlockEntity::new, ModBlocks.HELIOSTAT.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterTurbineBlockEntity>> WATER_TURBINE = ModRegistries.BLOCK_ENTITY_TYPES.register("water_turbine",
            () -> BlockEntityType.Builder.of(WaterTurbineBlockEntity::new, ModBlocks.WATER_TURBINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LavaWheelBlockEntity>> LAVA_WHEEL = ModRegistries.BLOCK_ENTITY_TYPES.register("lava_wheel",
            () -> BlockEntityType.Builder.of(LavaWheelBlockEntity::new, ModBlocks.LAVA_WHEEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VoidWheelBlockEntity>> VOID_WHEEL = ModRegistries.BLOCK_ENTITY_TYPES.register("void_wheel",
            () -> BlockEntityType.Builder.of(VoidWheelBlockEntity::new, ModBlocks.VOID_WHEEL.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindTurbineBlockEntity>> WIND_TURBINE = ModRegistries.BLOCK_ENTITY_TYPES.register("wind_turbine",
            () -> BlockEntityType.Builder.of(WindTurbineBlockEntity::new, ModBlocks.WIND_TURBINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<OrreryBlockEntity>> ORRERY = ModRegistries.BLOCK_ENTITY_TYPES.register("orrery",
            () -> BlockEntityType.Builder.of(OrreryBlockEntity::new, ModBlocks.ORRERY.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CultivatorBlockEntity>> CULTIVATOR = ModRegistries.BLOCK_ENTITY_TYPES.register("cultivator",
            () -> BlockEntityType.Builder.of(CultivatorBlockEntity::new, ModBlocks.CULTIVATOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DistillationTowerBlockEntity>> DISTILLATION_TOWER = ModRegistries.BLOCK_ENTITY_TYPES.register("distillation_tower",
            () -> BlockEntityType.Builder.of(DistillationTowerBlockEntity::new, ModBlocks.DISTILLATION_TOWER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MixingTankBlockEntity>> MIXING_TANK = ModRegistries.BLOCK_ENTITY_TYPES.register("mixing_tank",
            () -> BlockEntityType.Builder.of(MixingTankBlockEntity::new, ModBlocks.MIXING_TANK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RefineryBlockEntity>> REFINERY = ModRegistries.BLOCK_ENTITY_TYPES.register("refinery",
            () -> BlockEntityType.Builder.of(RefineryBlockEntity::new, ModBlocks.REFINERY.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DieselEngineBlockEntity>> DIESEL_ENGINE = ModRegistries.BLOCK_ENTITY_TYPES.register("diesel_engine",
            () -> BlockEntityType.Builder.of(DieselEngineBlockEntity::new, ModBlocks.DIESEL_ENGINE.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TeleporterBlockEntity>> TELEPORTER = ModRegistries.BLOCK_ENTITY_TYPES.register("teleporter",
            () -> BlockEntityType.Builder.of(TeleporterBlockEntity::new, ModBlocks.TELEPORTER.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProjectorBlockEntity>> PROJECTOR = ModRegistries.BLOCK_ENTITY_TYPES.register("force_field_projector",
            () -> BlockEntityType.Builder.of(ProjectorBlockEntity::new, ModBlocks.PROJECTOR.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorkbenchBlockEntity>> WORKBENCH = ModRegistries.BLOCK_ENTITY_TYPES.register("automatic_workbench",
            () -> BlockEntityType.Builder.of(WorkbenchBlockEntity::new, ModBlocks.WORKBENCH.get()).build(null));
    @SuppressWarnings("DataFlowIssue")
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WorldAnchorBlockEntity>> WORLD_ANCHOR = ModRegistries.BLOCK_ENTITY_TYPES.register("world_anchor",
            () -> BlockEntityType.Builder.of(WorldAnchorBlockEntity::new, ModBlocks.WORLD_ANCHOR.get()).build(null));

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WORLD_ANCHOR.get(), (anchor, side) -> anchor.pearls);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WORKBENCH.get(), (workbench, side) -> workbench.grid);
        event.registerBlockEntity(ElectricPort.CAPABILITY, PROJECTOR.get(), (projector, side) -> projector.port);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PROJECTOR.get(), (projector, side) -> projector.inlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, MAGLEV_FEEDER.get(), (feeder, side) -> feeder.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, ENERGY_HATCH.get(), (hatch, side) -> hatch.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ITEM_HATCH.get(), (hatch, side) -> hatch.items);
        event.registerBlockEntity(ElectricPort.CAPABILITY, DISTILLATION_TOWER.get(), (tower, side) -> tower.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, MIXING_TANK.get(), (tank, side) -> tank.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, REFINERY.get(), (refinery, side) -> refinery.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, FERMENTER.get(), (fermenter, side) -> fermenter.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, BIO_REFINERY.get(), (refinery, side) -> refinery.port);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SEED_PRESS.get(), (press, side) -> press.outlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, TELEPORTER.get(), (teleporter, side) -> teleporter.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REACTOR.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CUPBOARD.get(), (cupboard, side) -> new InvWrapper(cupboard));
        event.registerBlockEntity(ElectricPort.CAPABILITY, MOTOR.get(), MotorBlockEntity::port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, FILLER.get(), (filler, side) -> filler.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, BUILDER.get(), (builder, side) -> builder.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, INVERTER.get(), (inverter, side) -> side == inverter.getBlockState().getValue(InverterBlock.FACING) ? inverter.port : null);
        event.registerBlockEntity(ElectricPort.CAPABILITY, QUARRY.get(), (quarry, side) -> quarry.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, POWER_TERMINAL.get(), (terminal, side) -> terminal.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, TRANSFORMER.get(), TransformerBlockEntity::port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, ELECTRICITY_METER.get(), ElectricityMeterBlockEntity::port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, LINE_TRANSFORMER.get(), (transformer, side) -> transformer.port(side, false));
        event.registerBlockEntity(ElectricPort.LINE, LINE_TRANSFORMER.get(), (transformer, side) -> transformer.port(side, true));
        event.registerBlockEntity(ElectricPort.SUPERCONDUCTING, LINE_TRANSFORMER.get(), (transformer, side) -> transformer.superPort(side));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, ModEntities.STEAMBOAT.get(), (boat, context) -> new InvWrapper(boat)); // as for vanilla's boat with a chest
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, ModEntities.STEAMBOAT.get(), (boat, side) -> new InvWrapper(boat));
        event.registerBlockEntity(ElectricPort.CAPABILITY, TESLA_COIL.get(), (coil, side) -> coil.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, HOLOGRAM_TABLE.get(), (table, side) -> table.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, STAR_PROJECTOR.get(), (projector, side) -> projector.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, RADAR.get(), (radar, side) -> radar.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, FREEZER.get(), (freezer, side) -> freezer.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, MELTER.get(), (melter, side) -> melter.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, CARRIER_MOTOR.get(), (motor, side) -> motor.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BRAZIER.get(), (brazier, side) -> brazier.fuel);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FLUID_SPOUT.get(), (spout, side) -> spout.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_SPOUT.get(), (spout, side) -> spout.tank());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MELTER.get(), (melter, side) -> melter.in);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, MELTER.get(), (melter, side) -> melter.outlet);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FREEZER.get(), (freezer, side) -> freezer.inlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, MONSTER_MACHINE.get(), (machine, side) -> machine.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MONSTER_MACHINE.get(), (machine, side) -> machine.bait);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, EXPERIENCE_DRAIN.get(), (drain, side) -> drain.tank);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SOLAR_TOWER.get(), (tower, side) -> tower.salt);
        event.registerBlockEntity(ElectricPort.CAPABILITY, ENGRAVER.get(), (machine, side) -> machine.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENGRAVER.get(), (machine, side) -> machine.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ENGRAVER.get(), (machine, side) -> machine.tank);
        event.registerBlockEntity(ElectricPort.CAPABILITY, BREWING_VAT.get(), (machine, side) -> machine.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, TRADING_POST.get(), (machine, side) -> machine.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, THERMOPILE.get(), (machine, side) -> machine.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, RELAY.get(), RelayBlockEntity::port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RELAY.get(), RelayBlockEntity::items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RELAY.get(), RelayBlockEntity::fluids);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TRADING_POST.get(), (machine, side) -> machine.items);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BREWING_VAT.get(), (machine, side) -> machine.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BREWING_VAT.get(), BrewingVatBlockEntity::tank);
        event.registerBlockEntity(ElectricPort.CAPABILITY, VAPORIZER.get(), (machine, side) -> machine.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, TELEPORT_JAMMER.get(), (machine, side) -> machine.port);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, VAPORIZER.get(), (machine, side) -> machine.inlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, POCKET_ROOM.get(), (block, side) -> block.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, POCKET_ROOM.get(), PocketRoomBlockEntity::items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, POCKET_ROOM.get(), PocketRoomBlockEntity::tank);
        event.registerBlockEntity(ElectricPort.CAPABILITY, ROOM_PORT.get(), (block, side) -> block.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ROOM_PORT.get(), (block, side) -> block.items());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ROOM_PORT.get(), (block, side) -> block.tank());
        event.registerBlockEntity(ElectricPort.CAPABILITY, COLLECTOR.get(), (collector, side) -> collector.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, ROBOT_ARM.get(), (arm, side) -> arm.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PARCEL_OFFICE.get(), (office, side) -> office.items);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SUPPLY_POD.get(), (pod, side) -> pod.outlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, MISSION_CONTROL.get(), (control, side) -> control.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MISSION_CONTROL.get(), (control, side) -> control.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FUEL_PUMP.get(), (pump, side) -> pump.tank);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.AIRSHIP.get(), (ship, side) -> ship.tanks);
        event.registerEntity(Capabilities.ItemHandler.ENTITY, ModEntities.AIRSHIP.get(), (ship, context) -> new InvWrapper(ship.cargo));
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, ModEntities.AIRSHIP.get(), (ship, side) -> new InvWrapper(ship.cargo));
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.ROAD_CAR.get(), (car, side) -> car.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.MOTORBIKE.get(), (bike, side) -> bike.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.MONSTER_TRUCK.get(), (truck, side) -> truck.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.WRECKING_CRANE.get(), (crane, side) -> crane.diesel);
        workVehicle(event, ModEntities.BULLDOZER.get());
        workVehicle(event, ModEntities.EXCAVATOR.get());
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.HOVERCRAFT.get(), (craft, side) -> craft.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.WALKER.get(), (walker, side) -> walker.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.BIPLANE.get(), (plane, side) -> plane.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.HELICOPTER.get(), (craft, side) -> craft.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.FIRE_ENGINE.get(), (engine, side) -> engine.inlet());
        workVehicle(event, ModEntities.MOWER.get());
        workVehicle(event, ModEntities.TRACTOR.get());
        event.registerEntity(Capabilities.ItemHandler.ENTITY, ModEntities.TRAILER.get(), (trailer, context) -> new InvWrapper(trailer.cargo));
        event.registerEntity(Capabilities.ItemHandler.ENTITY, ModEntities.CARAVAN.get(), (caravan, context) -> new InvWrapper(caravan.cargo));
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, ModEntities.CARAVAN.get(), (caravan, side) -> new InvWrapper(caravan.cargo));
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, ModEntities.TRAILER.get(), (trailer, side) -> new InvWrapper(trailer.cargo));
        event.registerBlockEntity(ElectricPort.CAPABILITY, LIFE_SUPPORT.get(), (support, side) -> support.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, LIGHTHOUSE.get(), (lamp, side) -> lamp.port);
        for (Supplier<? extends BlockEntityType<? extends OxygenVentBlockEntity>> type : List.<Supplier<? extends BlockEntityType<? extends OxygenVentBlockEntity>>>of(OXYGEN_VENT, GREENHOUSE)) {
            event.registerBlockEntity(ElectricPort.CAPABILITY, type.get(), (vent, side) -> vent.port);
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type.get(), (vent, side) -> side == vent.getBlockState().getValue(OxygenVentBlock.FACING) ? null : vent.inlet);
        }
        event.registerBlockEntity(ElectricPort.CAPABILITY, MOON_FIELD.get(), (field, side) -> field.port);
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, entity, side) -> level instanceof ServerLevel server ? new InvWrapper(EnderChannels.of(server).items(state.getValue(EnderBlock.COLOUR))) : null, ModBlocks.ENDER_CRATE.get());
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, entity, side) -> level instanceof ServerLevel server ? EnderChannels.of(server).fluid(state.getValue(EnderBlock.COLOUR)) : null, ModBlocks.ENDER_TANK.get());
        event.registerBlockEntity(ElectricPort.CAPABILITY, LIGHTNING_TOWER.get(), (tower, side) -> tower.port);
        event.registerBlockEntity(ElectricPort.SUPERCONDUCTING, LIGHTNING_TOWER.get(), (tower, side) -> tower.superPort);
        event.registerBlockEntity(ElectricPort.CAPABILITY, BANK_TERMINAL.get(), (terminal, side) -> terminal.port());
        event.registerBlockEntity(ElectricPort.SUPERCONDUCTING, BANK_TERMINAL.get(), (terminal, side) -> terminal.superPort());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CRYOSTAT.get(), (cryostat, side) -> cryostat.inlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, AIR_COMPRESSOR.get(), (compressor, side) -> compressor.port);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, AIR_COMPRESSOR.get(), (compressor, side) -> compressor.outlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, FLUID_GENERATOR.get(), (generator, side) -> generator.port);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_GENERATOR.get(), (generator, side) -> generator.inlet);
        event.registerBlockEntity(ElectricPort.CAPABILITY, SENTRY_GUN.get(), (gun, side) -> gun.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, SEARCHLIGHT.get(), (lamp, side) -> lamp.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SENTRY_GUN.get(), (gun, side) -> gun.bullets);
        event.registerBlockEntity(ElectricPort.CAPABILITY, DYNAMO.get(), DynamoBlockEntity::port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, ACCUMULATOR.get(), (accumulator, side) -> accumulator.port);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ACCUMULATOR.get(), SidedInvWrapper::new);
        event.registerBlockEntity(ElectricPort.CAPABILITY, CHARGING_PAD.get(), (pad, side) -> pad.port);
        event.registerBlockEntity(ElectricPort.CAPABILITY, LAMP.get(), (lamp, side) -> lamp.port);
        for (var machine : List.of(SEED_PRESS, MACERATOR, ELECTRIC_FURNACE, PLATE_PRESS, ELECTROLYZER, RECYCLER)) {
            event.registerBlockEntity(ElectricPort.CAPABILITY, machine.get(), (processor, side) -> processor.port);
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, machine.get(), SidedInvWrapper::new);
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ELECTROLYZER.get(), (electrolyzer, side) -> electrolyzer.fluids);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLOOMERY.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRUCIBLE.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEAM_BLOOMERY.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEAM_CRUCIBLE.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLUID_HATCH.get(), (hatch, side) -> hatch.tank);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COKE_OVEN.get(), (oven, side) -> oven.items);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLAST_FURNACE.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SAW.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MILLSTONE.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, METAL_CHEST.get(), (chest, side) -> new InvWrapper(chest));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TANK.get(), (tank, side) -> tank.tank);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BLOCK_PLACER.get(), (placer, side) -> placer.items);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MECHANICAL_HAND.get(), (hand, side) -> hand.items);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRATE.get(), (crate, side) -> crate.items);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AGITATED_VAT.get(), (vat, side) -> vat.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, AGITATED_VAT.get(), (vat, side) -> vat.tank);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BOILER.get(), (boiler, side) -> boiler.fuel);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LARGE_BOILER.get(), (boiler, side) -> boiler.fuel);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, BOILER.get(), (boiler, side) -> boiler.water);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_ENGINE.get(), (engine, side) -> engine.steamInlet(side));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_HOOD.get(), (hood, side) -> side == Direction.DOWN ? null : hood.outlet);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MINERAL_TRAP.get(), (trap, side) -> trap.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, PUMP.get(), // holds nothing, but pipes connect to it
                (pump, side) -> side == Direction.DOWN ? null : EmptyFluidHandler.INSTANCE);
        event.registerBlock(Capabilities.FluidHandler.BLOCK,
                (level, pos, state, blockEntity, side) -> side == null ? null : new FluidPipeBlock.Entrance(level, pos, side),
                ModBlocks.FLUID_PIPE.get(), ModBlocks.GLASS_FLUID_PIPE.get());
        event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, entity, side) -> FluidValveBlock.at(level, pos, state, side), ModBlocks.FLUID_VALVE.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TRIP_HAMMER.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STAMP_MILL.get(), SidedInvWrapper::new);
        for (var gatherer : List.of(DRILL, SHEARER)) { // they hold nothing for others, but pipes connect to their opening
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, gatherer.get(), (machine, side) -> side == machine.outlet() ? EmptyItemHandler.INSTANCE : null);
        }
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLOOD_GATE.get(), (gate, side) -> side == Direction.DOWN ? null : gate.inlet);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CENTRIFUGE.get(), SidedInvWrapper::new);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PRINTING_PRESS.get(), SidedInvWrapper::new);
        event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, entity, side) -> { // the upper half of a tower, too
            HiveBlockEntity hive = ((HiveBlock) state.getBlock()).hive(level, pos, state);
            return hive == null ? null : hive.outside;
        }, ModBlocks.BEEHOUSE.get(), ModBlocks.APIARY.get(), ModBlocks.BEE_TOWER.get(), ModBlocks.GRAND_APIARY.get());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FEEDING_TROUGH.get(), (trough, side) -> trough.feed);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PHONOGRAPH.get(), (phonograph, side) -> new InvWrapper(phonograph));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, COFFEE_MACHINE.get(), (machine, side) -> machine.inlet);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COFFEE_MACHINE.get(), (machine, side) -> machine.items);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CLAW_MACHINE.get(), (machine, side) -> machine.prizes);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, POPCORN_MACHINE.get(), (machine, side) -> machine.inlet);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, POPCORN_MACHINE.get(), (machine, side) -> machine.items);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, SPRINKLER.get(), (sprinkler, side) -> side == null || side.getAxis().isVertical() ? sprinkler.inlet : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WHISTLE.get(), (whistle, side) -> side == Direction.DOWN ? whistle.inlet : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, STEAM_CANNON.get(), (cannon, side) -> side == Direction.UP ? null : cannon.inlet);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, STEAM_CANNON.get(), (cannon, side) -> cannon.items);
        for (var locomotive : List.of(ModEntities.LOCOMOTIVE, ModEntities.TUNNEL_BORE)) {
            event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, locomotive.get(), (engine, side) -> engine.fuel);
            event.registerEntity(Capabilities.FluidHandler.ENTITY, locomotive.get(), (engine, side) -> engine.water);
        }
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.DIESEL_LOCOMOTIVE.get(), (engine, side) -> engine.diesel);
        event.registerEntity(Capabilities.FluidHandler.ENTITY, ModEntities.TANK_CART.get(), (cart, side) -> cart.tank);
        event.registerEntity(Capabilities.ItemHandler.ENTITY, ModEntities.DINING_CAR.get(), (car, context) -> car.items);
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, ModEntities.DINING_CAR.get(), (car, side) -> car.items);
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> RockDrillItem.tank(stack), ModItems.ROCK_DRILL);
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> FlamethrowerItem.tank(stack), ModItems.FLAMETHROWER);
        event.registerItem(Capabilities.FluidHandler.ITEM, (stack, context) -> PoweredSuit.oxygenTank(stack), ModItems.ECLIPSE_CHESTPLATE, ModItems.NOVA_CHESTPLATE, ModItems.ZERO_G_CHESTPLATE);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ITEM_PIPE.get(), ItemPipeBlockEntity::entrance);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SORTING_PIPE.get(), ItemPipeBlockEntity::entrance);
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ACTUATOR.get(), // these two hold nothing, but pipes connect to its end
                (actuator, side) -> side == actuator.getBlockState().getValue(ActuatorBlock.FACING).getOpposite() ? EmptyItemHandler.INSTANCE : null);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, ACTUATOR.get(),
                (actuator, side) -> side == actuator.getBlockState().getValue(ActuatorBlock.FACING).getOpposite() ? EmptyFluidHandler.INSTANCE : null);
    }

    private ModBlockEntities() {}

    static void init() {}

    private static <T extends WorkVehicle> void workVehicle(RegisterCapabilitiesEvent event, EntityType<T> type) {
        event.registerEntity(Capabilities.FluidHandler.ENTITY, type, (vehicle, side) -> vehicle.diesel);
        event.registerEntity(Capabilities.ItemHandler.ENTITY, type, (vehicle, context) -> new InvWrapper(vehicle.cargo));
        event.registerEntity(Capabilities.ItemHandler.ENTITY_AUTOMATION, type, (vehicle, side) -> new InvWrapper(vehicle.cargo));
    }
}
