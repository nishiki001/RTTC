package io.github.nishiki001.rttc.registry;

import com.google.common.collect.Maps;
import io.github.nishiki001.rttc.content.telegraph.TelegraphPoleBlock;
import io.github.nishiki001.rttc.content.telegraph.TelegraphBlock;
import io.github.nishiki001.rttc.content.comfort.HammockBlock;
import io.github.nishiki001.rttc.content.zipline.RopeBridgeBlock;
import io.github.nishiki001.rttc.content.farming.ScarecrowBlock;
import io.github.nishiki001.rttc.content.rail.WaterTowerBlock;
import io.github.nishiki001.rttc.content.comfort.ChandelierBlock;
import io.github.nishiki001.rttc.content.comfort.WindChimesBlock;
import io.github.nishiki001.rttc.content.collider.ParticleColliderBlock;
import io.github.nishiki001.rttc.content.news.PrintingPressBlock;
import io.github.nishiki001.rttc.content.comfort.LavaLampBlock;
import io.github.nishiki001.rttc.content.teleport.WarpGateBlock;
import io.github.nishiki001.rttc.content.steam.SmokestackBlock;
import io.github.nishiki001.rttc.content.gauge.CuckooClockBlock;
import io.github.nishiki001.rttc.content.carousel.CarouselBlock;
import io.github.nishiki001.rttc.content.defence.SearchlightBlock;
import io.github.nishiki001.rttc.content.slide.WaterSlideBlock;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.arm.RobotArmBlock;
import io.github.nishiki001.rttc.content.alarm.AlarmBlock;
import io.github.nishiki001.rttc.content.anchor.WorldAnchorBlock;
import io.github.nishiki001.rttc.content.arcade.ArcadeMachineBlock;
import io.github.nishiki001.rttc.content.arcade.ClawMachineBlock;
import io.github.nishiki001.rttc.content.asteroid.AsteroidCatcherBlock;
import io.github.nishiki001.rttc.content.bank.BankTerminalBlock;
import io.github.nishiki001.rttc.content.bank.BatteryBankBlock;
import io.github.nishiki001.rttc.content.bank.BatteryCellBlock;
import io.github.nishiki001.rttc.content.bees.BeeTowerBlock;
import io.github.nishiki001.rttc.content.bees.CentrifugeBlock;
import io.github.nishiki001.rttc.content.bees.GrandApiaryBlock;
import io.github.nishiki001.rttc.content.bees.HiveBlock;
import io.github.nishiki001.rttc.content.bees.HiveTier;
import io.github.nishiki001.rttc.content.bees.WildNestBlock;
import io.github.nishiki001.rttc.content.belt.ConveyorBeltBlock;
import io.github.nishiki001.rttc.content.belt.InclinedBeltBlock;
import io.github.nishiki001.rttc.content.biofuel.BioRefineryBlock;
import io.github.nishiki001.rttc.content.biofuel.FermenterBlock;
import io.github.nishiki001.rttc.content.biofuel.SeedPressBlockEntity;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlock;
import io.github.nishiki001.rttc.content.bronze.CrucibleLiningBlock;
import io.github.nishiki001.rttc.content.builder.BuilderBlock;
import io.github.nishiki001.rttc.content.cablecar.CableCarStationBlock;
import io.github.nishiki001.rttc.content.cablecar.CablePylonBlock;
import io.github.nishiki001.rttc.content.cannon.SupplyCannonBlock;
import io.github.nishiki001.rttc.content.cannon.SupplyPodBlock;
import io.github.nishiki001.rttc.content.carrier.CarrierMotorBlock;
import io.github.nishiki001.rttc.content.cavegas.GasSeamBlock;
import io.github.nishiki001.rttc.content.climate.TerraformerBlock;
import io.github.nishiki001.rttc.content.coffee.CoffeeBlock;
import io.github.nishiki001.rttc.content.coffee.CoffeeMachineBlock;
import io.github.nishiki001.rttc.content.comfort.AquariumBlock;
import io.github.nishiki001.rttc.content.comfort.CurtainBlock;
import io.github.nishiki001.rttc.content.comfort.GraveBlock;
import io.github.nishiki001.rttc.content.comfort.HotTubBlock;
import io.github.nishiki001.rttc.content.comfort.SaunaStoveBlock;
import io.github.nishiki001.rttc.content.comfort.SleepingBagBlock;
import io.github.nishiki001.rttc.content.comfort.SofaBlock;
import io.github.nishiki001.rttc.content.comfort.TableLampBlock;
import io.github.nishiki001.rttc.content.comfort.TrampolineBlock;
import io.github.nishiki001.rttc.content.crystal.CrystalVatBlock;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlock;
import io.github.nishiki001.rttc.content.dam.WaterTurbineBlock;
import io.github.nishiki001.rttc.content.defence.BarbedWireBlock;
import io.github.nishiki001.rttc.content.defence.LandMineBlock;
import io.github.nishiki001.rttc.content.defence.RadarBlock;
import io.github.nishiki001.rttc.content.defence.SentryGunBlock;
import io.github.nishiki001.rttc.content.desk.StorageCableBlock;
import io.github.nishiki001.rttc.content.desk.StorageInterfaceBlock;
import io.github.nishiki001.rttc.content.desk.StoreDeskBlock;
import io.github.nishiki001.rttc.content.door.KeypadBlock;
import io.github.nishiki001.rttc.content.door.VaultDoorBlock;
import io.github.nishiki001.rttc.content.dredge.DredgeBlock;
import io.github.nishiki001.rttc.content.drinks.KegBlock;
import io.github.nishiki001.rttc.content.drinks.LaidTableBlock;
import io.github.nishiki001.rttc.content.electric.AccumulatorBlock;
import io.github.nishiki001.rttc.content.electric.AlternatorBlock;
import io.github.nishiki001.rttc.content.electric.ArcFurnaceBlock;
import io.github.nishiki001.rttc.content.electric.ChargingPadBlock;
import io.github.nishiki001.rttc.content.electric.DynamoBlock;
import io.github.nishiki001.rttc.content.electric.DynamoMagnet;
import io.github.nishiki001.rttc.content.electric.ElectricFurnaceBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectricityMeterBlock;
import io.github.nishiki001.rttc.content.electric.ElectrolysisHallBlock;
import io.github.nishiki001.rttc.content.electric.ElectrolyzerBlockEntity;
import io.github.nishiki001.rttc.content.electric.FillerBlock;
import io.github.nishiki001.rttc.content.electric.InverterBlock;
import io.github.nishiki001.rttc.content.electric.LampBlock;
import io.github.nishiki001.rttc.content.electric.LineTransformerBlock;
import io.github.nishiki001.rttc.content.electric.MaceratorBlockEntity;
import io.github.nishiki001.rttc.content.electric.MotorBlock;
import io.github.nishiki001.rttc.content.electric.PlatePressBlockEntity;
import io.github.nishiki001.rttc.content.electric.PowerPoleBlock;
import io.github.nishiki001.rttc.content.electric.PowerTerminalBlock;
import io.github.nishiki001.rttc.content.electric.QuarryBlock;
import io.github.nishiki001.rttc.content.electric.SolarPanelBlock;
import io.github.nishiki001.rttc.content.electric.SwitchBlock;
import io.github.nishiki001.rttc.content.electric.TeslaCoilBlock;
import io.github.nishiki001.rttc.content.electric.TransformerBlock;
import io.github.nishiki001.rttc.content.electric.WindingBlock;
import io.github.nishiki001.rttc.content.elevator.OrbitalDockBlock;
import io.github.nishiki001.rttc.content.elevator.SpaceElevatorBlock;
import io.github.nishiki001.rttc.content.ender.EnderCrateBlock;
import io.github.nishiki001.rttc.content.ender.EnderTankBlock;
import io.github.nishiki001.rttc.content.experience.EngraverBlock;
import io.github.nishiki001.rttc.content.experience.ExperienceDrainBlock;
import io.github.nishiki001.rttc.content.export.ExportDepotBlock;
import io.github.nishiki001.rttc.content.export.TrophyBlock;
import io.github.nishiki001.rttc.content.fabricator.MatterFabricatorBlock;
import io.github.nishiki001.rttc.content.factory.CatwalkBlock;
import io.github.nishiki001.rttc.content.factory.DiscoFloorBlock;
import io.github.nishiki001.rttc.content.factory.DrawbridgeBlock;
import io.github.nishiki001.rttc.content.factory.HardenedGlassBlock;
import io.github.nishiki001.rttc.content.factory.NeonSignBlock;
import io.github.nishiki001.rttc.content.factory.NeonTubeBlock;
import io.github.nishiki001.rttc.content.factory.ShowcaseBlock;
import io.github.nishiki001.rttc.content.factory.ShutterBlock;
import io.github.nishiki001.rttc.content.factory.SkySignBlock;
import io.github.nishiki001.rttc.content.factory.SmokeMachineBlock;
import io.github.nishiki001.rttc.content.factory.SteelBeamBlock;
import io.github.nishiki001.rttc.content.farming.OddCropBlock;
import io.github.nishiki001.rttc.content.farming.RiceBlock;
import io.github.nishiki001.rttc.content.farming.RiceEarsBlock;
import io.github.nishiki001.rttc.content.farming.SeedCropBlock;
import io.github.nishiki001.rttc.content.farming.SprinklerBlock;
import io.github.nishiki001.rttc.content.fern.TremorFernBlock;
import io.github.nishiki001.rttc.content.field.LightBlock;
import io.github.nishiki001.rttc.content.field.LightEmitterBlock;
import io.github.nishiki001.rttc.content.field.ProjectorBlock;
import io.github.nishiki001.rttc.content.fluid.FloodGateBlock;
import io.github.nishiki001.rttc.content.fluid.TankBlock;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.food.PizzaBlock;
import io.github.nishiki001.rttc.content.food.PopcornMachineBlock;
import io.github.nishiki001.rttc.content.fountain.FountainJetBlock;
import io.github.nishiki001.rttc.content.freezer.AirCompressorBlock;
import io.github.nishiki001.rttc.content.freezer.CryostatBlock;
import io.github.nishiki001.rttc.content.freezer.FreezerBlock;
import io.github.nishiki001.rttc.content.freezer.MelterBlock;
import io.github.nishiki001.rttc.content.fusion.FusionReactorBlock;
import io.github.nishiki001.rttc.content.games.BowlingPinsBlock;
import io.github.nishiki001.rttc.content.games.DartBoardBlock;
import io.github.nishiki001.rttc.content.games.DraughtsTableBlock;
import io.github.nishiki001.rttc.content.games.GalleryBlock;
import io.github.nishiki001.rttc.content.games.GolfHoleBlock;
import io.github.nishiki001.rttc.content.games.PopUpTargetBlock;
import io.github.nishiki001.rttc.content.gauge.DisplayBoardBlock;
import io.github.nishiki001.rttc.content.gauge.GaugeBlock;
import io.github.nishiki001.rttc.content.gauge.StationClockBlock;
import io.github.nishiki001.rttc.content.gauge.TowerBellBlock;
import io.github.nishiki001.rttc.content.geothermal.GeothermalWellBlock;
import io.github.nishiki001.rttc.content.geothermal.HeatExchangerBlock;
import io.github.nishiki001.rttc.content.geothermal.SteamHoodBlock;
import io.github.nishiki001.rttc.content.geothermal.SteamVentBlock;
import io.github.nishiki001.rttc.content.geothermal.WellPipeBlock;
import io.github.nishiki001.rttc.content.hologram.HologramTableBlock;
import io.github.nishiki001.rttc.content.hologram.StarProjectorBlock;
import io.github.nishiki001.rttc.content.ion.InductionSpireBlock;
import io.github.nishiki001.rttc.content.jammer.TeleportJammerBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.BellowsBlock;
import io.github.nishiki001.rttc.content.kinetic.BlockBreakerBlock;
import io.github.nishiki001.rttc.content.kinetic.BlockPlacerBlock;
import io.github.nishiki001.rttc.content.kinetic.FanBlock;
import io.github.nishiki001.rttc.content.kinetic.HorseMillBlock;
import io.github.nishiki001.rttc.content.kinetic.MechanicalHandBlock;
import io.github.nishiki001.rttc.content.kinetic.MillstoneBlock;
import io.github.nishiki001.rttc.content.kinetic.SawBlock;
import io.github.nishiki001.rttc.content.kinetic.TreadwheelBlock;
import io.github.nishiki001.rttc.content.kinetic.WaterWheelBlock;
import io.github.nishiki001.rttc.content.kinetic.WindmillBlock;
import io.github.nishiki001.rttc.content.laser.CoreLaserBlock;
import io.github.nishiki001.rttc.content.laser.LaserLensBlock;
import io.github.nishiki001.rttc.content.launch.LaunchPadBlock;
import io.github.nishiki001.rttc.content.lavawheel.LavaWheelBlock;
import io.github.nishiki001.rttc.content.leaching.LeachingPlantBlock;
import io.github.nishiki001.rttc.content.leather.AgitatedVatBlock;
import io.github.nishiki001.rttc.content.lift.WinchBlock;
import io.github.nishiki001.rttc.content.lighthouse.LighthouseBlock;
import io.github.nishiki001.rttc.content.livestock.BaitPostBlock;
import io.github.nishiki001.rttc.content.livestock.FeedingTroughBlock;
import io.github.nishiki001.rttc.content.livestock.ShearerBlock;
import io.github.nishiki001.rttc.content.livestock.SortingGateBlock;
import io.github.nishiki001.rttc.content.logic.HourglassBlock;
import io.github.nishiki001.rttc.content.logic.LogicPlateBlock;
import io.github.nishiki001.rttc.content.logic.StepControllerBlock;
import io.github.nishiki001.rttc.content.logic.WatcherBlock;
import io.github.nishiki001.rttc.content.mischief.IndustrialTntBlock;
import io.github.nishiki001.rttc.content.mischief.NukeBlock;
import io.github.nishiki001.rttc.content.mischief.SealedChargeBlock;
import io.github.nishiki001.rttc.content.mischief.ThermiteBlock;
import io.github.nishiki001.rttc.content.monster.MonsterMachineBlock;
import io.github.nishiki001.rttc.content.moon.AtmosphereSpireBlock;
import io.github.nishiki001.rttc.content.moon.AuraBlock;
import io.github.nishiki001.rttc.content.moon.GreenhouseBlock;
import io.github.nishiki001.rttc.content.moon.LifeSupportBlockEntity;
import io.github.nishiki001.rttc.content.moon.MissionControlBlock;
import io.github.nishiki001.rttc.content.moon.MixingTankBlock;
import io.github.nishiki001.rttc.content.moon.MoonFieldBlockEntity;
import io.github.nishiki001.rttc.content.moon.OxygenVentBlock;
import io.github.nishiki001.rttc.content.moon.ReturnCapsuleBlock;
import io.github.nishiki001.rttc.content.music.PhonographBlock;
import io.github.nishiki001.rttc.content.music.SequencerBlock;
import io.github.nishiki001.rttc.content.music.SpeakerBlock;
import io.github.nishiki001.rttc.content.music.ThereminBlock;
import io.github.nishiki001.rttc.content.notice.NoticeBoardBlock;
import io.github.nishiki001.rttc.content.nuclear.CoolingTowerBlock;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlock;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlock;
import io.github.nishiki001.rttc.content.oil.DieselEngineBlock;
import io.github.nishiki001.rttc.content.oil.DistillationTowerBlock;
import io.github.nishiki001.rttc.content.oil.FluidGeneratorBlock;
import io.github.nishiki001.rttc.content.oil.RefineryBlock;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.orchard.FruitLeavesBlock;
import io.github.nishiki001.rttc.content.orchard.TeaBushBlock;
import io.github.nishiki001.rttc.content.orchard.Timber;
import io.github.nishiki001.rttc.content.orchard.TreeTapBlock;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.content.parcel.ParcelOfficeBlock;
import io.github.nishiki001.rttc.content.party.GarlandHookBlock;
import io.github.nishiki001.rttc.content.party.LaserProjectorBlock;
import io.github.nishiki001.rttc.content.party.PresentBlock;
import io.github.nishiki001.rttc.content.peat.PeatBlock;
import io.github.nishiki001.rttc.content.pipe.ActuatorBlock;
import io.github.nishiki001.rttc.content.pipe.ExtractorPipeBlock;
import io.github.nishiki001.rttc.content.pipe.FluidExtractorPipeBlock;
import io.github.nishiki001.rttc.content.pipe.FluidPipeBlock;
import io.github.nishiki001.rttc.content.pipe.FluidSpoutBlock;
import io.github.nishiki001.rttc.content.pipe.FluidValveBlock;
import io.github.nishiki001.rttc.content.pipe.ItemPipeBlock;
import io.github.nishiki001.rttc.content.pipe.OneWayPipeBlock;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.content.pipe.SortingPipeBlock;
import io.github.nishiki001.rttc.content.pocket.PocketRoomBlock;
import io.github.nishiki001.rttc.content.pocket.RoomExitBlock;
import io.github.nishiki001.rttc.content.pocket.RoomPortBlock;
import io.github.nishiki001.rttc.content.potion.BrewingVatBlock;
import io.github.nishiki001.rttc.content.potion.GlowcapBlock;
import io.github.nishiki001.rttc.content.potion.VaporizerBlockEntity;
import io.github.nishiki001.rttc.content.qsd.CraftingPortBlockEntity;
import io.github.nishiki001.rttc.content.qsd.ExportPortBlockEntity;
import io.github.nishiki001.rttc.content.qsd.PortBlock;
import io.github.nishiki001.rttc.content.qsd.QuantumStorageBlock;
import io.github.nishiki001.rttc.content.race.RacePostBlock;
import io.github.nishiki001.rttc.content.radio.RadioBlock;
import io.github.nishiki001.rttc.content.raid.RaidSirenBlock;
import io.github.nishiki001.rttc.content.rail.LevelCrossingBlock;
import io.github.nishiki001.rttc.content.rail.LoadingStationBlock;
import io.github.nishiki001.rttc.content.rail.MaglevFeederBlock;
import io.github.nishiki001.rttc.content.rail.MapBoardBlock;
import io.github.nishiki001.rttc.content.rail.RoutingRailBlock;
import io.github.nishiki001.rttc.content.rail.SignalRailBlock;
import io.github.nishiki001.rttc.content.rail.ChainLiftRailBlock;
import io.github.nishiki001.rttc.content.rail.StationRailBlock;
import io.github.nishiki001.rttc.content.rail.StraightRailBlock;
import io.github.nishiki001.rttc.content.redstone.RedstoneCableBlock;
import io.github.nishiki001.rttc.content.relay.RelayBlock;
import io.github.nishiki001.rttc.content.road.FinishLineBlock;
import io.github.nishiki001.rttc.content.road.FuelPumpBlock;
import io.github.nishiki001.rttc.content.road.LawnBlock;
import io.github.nishiki001.rttc.content.road.RoadMarkingBlock;
import io.github.nishiki001.rttc.content.road.StreetLampBlock;
import io.github.nishiki001.rttc.content.salt.EvaporatorBlock;
import io.github.nishiki001.rttc.content.saucer.RadioTelescopeBlock;
import io.github.nishiki001.rttc.content.scrap.RecyclerBlockEntity;
import io.github.nishiki001.rttc.content.seafloor.MineralTrapBlock;
import io.github.nishiki001.rttc.content.seafloor.SmokerVentBlock;
import io.github.nishiki001.rttc.content.solar.HeliostatBlock;
import io.github.nishiki001.rttc.content.solar.SolarTowerBlock;
import io.github.nishiki001.rttc.content.steam.BeamEngineBlock;
import io.github.nishiki001.rttc.content.steam.BoilerBlock;
import io.github.nishiki001.rttc.content.steam.BoilerTier;
import io.github.nishiki001.rttc.content.steam.CalliopeBlock;
import io.github.nishiki001.rttc.content.steam.DrillBlock;
import io.github.nishiki001.rttc.content.steam.LargeBoilerBlock;
import io.github.nishiki001.rttc.content.steam.PumpBlock;
import io.github.nishiki001.rttc.content.steam.StampMillBlock;
import io.github.nishiki001.rttc.content.steam.SteamBloomeryBlock;
import io.github.nishiki001.rttc.content.steam.SteamCannonBlock;
import io.github.nishiki001.rttc.content.steam.SteamCrucibleBlock;
import io.github.nishiki001.rttc.content.steam.SteamEngineBlock;
import io.github.nishiki001.rttc.content.steam.TripHammerBlock;
import io.github.nishiki001.rttc.content.steam.WhistleBlock;
import io.github.nishiki001.rttc.content.steel.BlastFurnaceBlock;
import io.github.nishiki001.rttc.content.steel.CokeOvenBlock;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlock;
import io.github.nishiki001.rttc.content.stoneage.SmoulderingLogPileBlock;
import io.github.nishiki001.rttc.content.storage.ChestMetal;
import io.github.nishiki001.rttc.content.storage.CollectorBlock;
import io.github.nishiki001.rttc.content.storage.CrateBlock;
import io.github.nishiki001.rttc.content.storage.CrateMaterial;
import io.github.nishiki001.rttc.content.storage.MetalChestBlock;
import io.github.nishiki001.rttc.content.storm.LightningTowerBlock;
import io.github.nishiki001.rttc.content.teleport.TeleporterBlock;
import io.github.nishiki001.rttc.content.telescope.OrreryBlock;
import io.github.nishiki001.rttc.content.telescope.TelescopeBlock;
import io.github.nishiki001.rttc.content.swing.SwingBlock;
import io.github.nishiki001.rttc.content.telescope.PeriscopeBlock;
import io.github.nishiki001.rttc.content.telescope.PeriscopeTubeBlock;
import io.github.nishiki001.rttc.content.thermal.ThermopileBlock;
import io.github.nishiki001.rttc.content.toy.DominoBlock;
import io.github.nishiki001.rttc.content.toy.ToyRailsBlock;
import io.github.nishiki001.rttc.content.trade.TradingPostBlock;
import io.github.nishiki001.rttc.content.tube.PassengerTubeBlock;
import io.github.nishiki001.rttc.content.village.DraftingTableBlock;
import io.github.nishiki001.rttc.content.voidwheel.VoidWheelBlock;
import io.github.nishiki001.rttc.content.volcano.VolcanicSoilBlock;
import io.github.nishiki001.rttc.content.volcano.VolcanicVentBlock;
import io.github.nishiki001.rttc.content.ward.BrazierBlock;
import io.github.nishiki001.rttc.content.weather.WeatherStationBlock;
import io.github.nishiki001.rttc.content.weight.EscapementBlock;
import io.github.nishiki001.rttc.content.weight.WeightDrumBlock;
import io.github.nishiki001.rttc.content.windpower.WindTurbineBlock;
import io.github.nishiki001.rttc.content.wood.ChairBlock;
import io.github.nishiki001.rttc.content.wood.CupboardBlock;
import io.github.nishiki001.rttc.content.wood.ParquetPattern;
import io.github.nishiki001.rttc.content.wood.TableBlock;
import io.github.nishiki001.rttc.content.wood.TwoWoodsBlock;
import io.github.nishiki001.rttc.content.wood.WoodworkingBenchBlock;
import io.github.nishiki001.rttc.content.workbench.WorkbenchBlock;
import io.github.nishiki001.rttc.content.zipline.ZipPostBlock;
import io.github.nishiki001.rttc.electric.CableBlock;
import io.github.nishiki001.rttc.electric.ElectricMachineBlock;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyHatchBlock;
import io.github.nishiki001.rttc.hearth.AirHatchBlock;
import io.github.nishiki001.rttc.kinetic.ClutchBlock;
import io.github.nishiki001.rttc.kinetic.GearboxBlock;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.ShaftBlock;
import io.github.nishiki001.rttc.multiblock.FluidHatchBlock;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlock;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Blocks (each with a block item registered in {@link ModItems}). */
public final class ModBlocks {
    /** As good as obsidian. */
    private static final float STEEL_DOOR_RESISTANCE = 1200;
    /** A log in a lit charcoal pit; glows faintly, drops nothing. */
    public static final DeferredBlock<SmoulderingLogPileBlock> SMOULDERING_LOG_PILE = ModRegistries.BLOCKS.register("smouldering_log_pile",
            () -> new SmoulderingLogPileBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(2.0F)
                    .sound(SoundType.WOOD).lightLevel(s -> 4)));
    /** What a charcoal pit leaves behind; drops 1-2 charcoal (loot table), quickest with an axe. */
    public static final DeferredBlock<Block> CHARCOAL_PILE = ModRegistries.BLOCKS.register("charcoal_pile",
            () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(1.0F).sound(SoundType.GRAVEL)));

    public static final DeferredBlock<Block> TIN_ORE = ModRegistries.BLOCKS.register("tin_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_ORE)));
    public static final DeferredBlock<Block> DEEPSLATE_TIN_ORE = ModRegistries.BLOCKS.register("deepslate_tin_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_COPPER_ORE)));
    public static final DeferredBlock<Block> URANIUM_ORE = ModRegistries.BLOCKS.register("uranium_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)));
    public static final DeferredBlock<Block> DEEPSLATE_URANIUM_ORE = ModRegistries.BLOCKS.register("deepslate_uranium_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE)));
    /** In the Nether, most of it near the lava. */
    public static final DeferredBlock<Block> SULPHUR_ORE = ModRegistries.BLOCKS.register("sulphur_ore",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.NETHER_QUARTZ_ORE)));
    /** Fired adobe: the walls of a bloomery or crucible. */
    public static final DeferredBlock<Block> ADOBE_BRICKS = ModRegistries.BLOCKS.register("adobe_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.SAND)));
    /** Lets the air of bellows into a bloomery or crucible. */
    public static final DeferredBlock<AirHatchBlock> AIR_HATCH = ModRegistries.BLOCKS.register("air_hatch",
            () -> new AirHatchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.SAND)));
    /** The bloomery's controller; glows while lit. */
    public static final DeferredBlock<BloomeryBlock> BLOOMERY = ModRegistries.BLOCKS.register("bloomery",
            () -> new BloomeryBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)
                    .lightLevel(s -> s.getValue(BloomeryBlock.LIT) ? 13 : 0)));

    /** The crucible's controller, and the iron pot in its middle. */
    public static final DeferredBlock<CrucibleBlock> CRUCIBLE = ModRegistries.BLOCKS.register("crucible",
            () -> new CrucibleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS)
                    .lightLevel(s -> s.getValue(CrucibleBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<CrucibleLiningBlock> CRUCIBLE_LINING = ModRegistries.BLOCKS.register("crucible_lining",
            () -> new CrucibleLiningBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CAULDRON)));

    public static final Map<KineticMaterial, DeferredBlock<ShaftBlock>> SHAFTS = perMaterial("shaft", ShaftBlock::new);
    public static final Map<KineticMaterial, DeferredBlock<GearboxBlock>> GEARBOXES = perMaterial("gearbox", GearboxBlock::new);
    public static final Map<KineticMaterial, DeferredBlock<ClutchBlock>> CLUTCHES = perMaterial("clutch", ClutchBlock::new);
    /** Counts as solid, or water would wash it away. */
    public static final DeferredBlock<WaterWheelBlock> WATER_WHEEL = ModRegistries.BLOCKS.register("water_wheel",
            () -> new WaterWheelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).forceSolidOn().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<TreadwheelBlock> TREADWHEEL = ModRegistries.BLOCKS.register("treadwheel",
            () -> new TreadwheelBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).forceSolidOn().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<HorseMillBlock> HORSE_MILL = ModRegistries.BLOCKS.register("horse_mill",
            () -> new HorseMillBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).forceSolidOn().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<CarouselBlock> CAROUSEL = ModRegistries.BLOCKS.register("carousel",
            () -> new CarouselBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).lightLevel(state -> state.getValue(KineticPart.TURNING) ? 14 : 0).noOcclusion().forceSolidOn().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<WindmillBlock> WINDMILL = ModRegistries.BLOCKS.register("windmill",
            () -> new WindmillBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).forceSolidOn().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<SawBlock> SAW = ModRegistries.BLOCKS.register("saw",
            () -> new SawBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(2.5F).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final DeferredBlock<BellowsBlock> BELLOWS = ModRegistries.BLOCKS.register("bellows",
            () -> new BellowsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<MillstoneBlock> MILLSTONE = ModRegistries.BLOCKS.register("millstone",
            () -> new MillstoneBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(2.5F, 6.0F).pushReaction(PushReaction.BLOCK)));

    public static final DeferredBlock<AgitatedVatBlock> AGITATED_VAT = ModRegistries.BLOCKS.register("agitated_vat",
            () -> new AgitatedVatBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final DeferredBlock<BoilerBlock> BOILER = ModRegistries.BLOCKS.register("boiler",
            () -> new BoilerBlock(steamMachine().lightLevel(s -> s.getValue(BoilerBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<LargeBoilerBlock> LARGE_BOILER = ModRegistries.BLOCKS.register("large_boiler",
            () -> new LargeBoilerBlock(BoilerTier.BRONZE, steamMachine().lightLevel(s -> s.getValue(LargeBoilerBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<LargeBoilerBlock> STEEL_BOILER = ModRegistries.BLOCKS.register("steel_boiler",
            () -> new LargeBoilerBlock(BoilerTier.STEEL, electricMachine().lightLevel(s -> s.getValue(LargeBoilerBlock.LIT) ? 13 : 0)));
    /** Hot springs: the steam comes out of the one, and the other is what the water leaves around the pool. */
    public static final DeferredBlock<SteamVentBlock> STEAM_VENT = ModRegistries.BLOCKS.register("steam_vent",
            () -> new SteamVentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).mapColor(MapColor.SAND).noLootTable()));
    public static final DeferredBlock<Block> SINTER = ModRegistries.BLOCKS.registerSimpleBlock("sinter", BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE));
    /** In the floor of deep caves. */
    public static final DeferredBlock<GasSeamBlock> GAS_SEAM = ModRegistries.BLOCKS.register("gas_seam",
            () -> new GasSeamBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).mapColor(MapColor.COLOR_BLACK).noLootTable()));
    public static final DeferredBlock<Block> SALT_CRUST = ModRegistries.BLOCKS.registerSimpleBlock("salt_crust", BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(0.6F).sound(SoundType.SAND));
    /** In patches in the ground of swamps. */
    public static final DeferredBlock<PeatBlock> PEAT = ModRegistries.BLOCKS.register("peat", () -> new PeatBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.MUD).randomTicks()));
    public static final DeferredBlock<Block> DRIED_PEAT = ModRegistries.BLOCKS.registerSimpleBlock("dried_peat", BlockBehaviour.Properties.ofFullCopy(Blocks.DIRT));
    public static final DeferredBlock<SteamHoodBlock> STEAM_HOOD = ModRegistries.BLOCKS.register("steam_hood", () -> new SteamHoodBlock(steamMachine().noOcclusion()));
    /** Black smokers on the floor of the deep sea. The vent glows, so that one finds it in the dark. */
    public static final DeferredBlock<SmokerVentBlock> SMOKER_VENT = ModRegistries.BLOCKS.register("smoker_vent",
            () -> new SmokerVentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK).mapColor(MapColor.COLOR_BLACK).lightLevel(state -> 12).noLootTable()));
    public static final DeferredBlock<Block> SMOKER_STONE = ModRegistries.BLOCKS.registerSimpleBlock("smoker_stone", BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.COLOR_BLACK));
    public static final DeferredBlock<MineralTrapBlock> MINERAL_TRAP = ModRegistries.BLOCKS.register("mineral_trap", () -> new MineralTrapBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<DredgeBlock> DREDGE = ModRegistries.BLOCKS.register("dredge", () -> new DredgeBlock(steamMachine()));
    public static final DeferredBlock<SmokestackBlock> SMOKESTACK = ModRegistries.BLOCKS.register("smokestack", () -> new SmokestackBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).noOcclusion()));
    public static final DeferredBlock<SteamEngineBlock> STEAM_ENGINE = ModRegistries.BLOCKS.register("steam_engine",
            () -> new SteamEngineBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<BeamEngineBlock> BEAM_ENGINE = ModRegistries.BLOCKS.register("beam_engine", () -> new BeamEngineBlock(steamMachine()));
    public static final DeferredBlock<ChainLiftRailBlock> CHAIN_LIFT_RAIL = ModRegistries.BLOCKS.register("chain_lift_rail",
            () -> new ChainLiftRailBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL)));
    /** Trains wait here. */
    public static final DeferredBlock<StationRailBlock> STATION_RAIL = ModRegistries.BLOCKS.register("station_rail",
            () -> new StationRailBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL)));
    public static final DeferredBlock<StraightRailBlock> STEEL_RAIL = ModRegistries.BLOCKS.register("steel_rail",
            () -> new StraightRailBlock(StraightRailBlock.FAST, BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL)));
    public static final DeferredBlock<StraightRailBlock> MAGLEV_RAIL = ModRegistries.BLOCKS.register("maglev_rail",
            () -> new StraightRailBlock(StraightRailBlock.FAST, BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL).lightLevel(state -> 4)));
    public static final DeferredBlock<MaglevFeederBlock> MAGLEV_FEEDER = ModRegistries.BLOCKS.register("maglev_feeder", () -> new MaglevFeederBlock(electricMachine()));
    public static final DeferredBlock<RoutingRailBlock> ROUTING_RAIL = ModRegistries.BLOCKS.register("routing_rail",
            () -> new RoutingRailBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL)));
    public static final DeferredBlock<SignalRailBlock> SIGNAL_RAIL = ModRegistries.BLOCKS.register("signal_rail",
            () -> new SignalRailBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.RAIL)));
    public static final DeferredBlock<SteamCannonBlock> STEAM_CANNON = ModRegistries.BLOCKS.register("steam_cannon", () -> new SteamCannonBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<CalliopeBlock> CALLIOPE = ModRegistries.BLOCKS.register("calliope", () -> new CalliopeBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<FloodGateBlock> FLOOD_GATE = ModRegistries.BLOCKS.register("flood_gate", () -> new FloodGateBlock(steamMachine()));
    public static final DeferredBlock<LevelCrossingBlock> LEVEL_CROSSING = ModRegistries.BLOCKS.register("level_crossing", () -> new LevelCrossingBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<LaunchPadBlock> LAUNCH_PAD = ModRegistries.BLOCKS.register("launch_pad", () -> new LaunchPadBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<FeedingTroughBlock> FEEDING_TROUGH = ModRegistries.BLOCKS.register("feeding_trough", () -> new FeedingTroughBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));
    public static final DeferredBlock<BaitPostBlock> BAIT_POST = ModRegistries.BLOCKS.register("bait_post", () -> new BaitPostBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));
    public static final DeferredBlock<SortingGateBlock> SORTING_GATE = ModRegistries.BLOCKS.register("sorting_gate", () -> new SortingGateBlock(sheetMetal().noOcclusion()));
    public static final DeferredBlock<WildNestBlock> WILD_NEST = ModRegistries.BLOCKS.register("wild_nest",
            () -> new WildNestBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.4F).sound(SoundType.WOOD).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<HiveBlock> BEEHOUSE = ModRegistries.BLOCKS.register("beehouse", () -> new HiveBlock(HiveTier.BEEHOUSE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));
    public static final DeferredBlock<HiveBlock> APIARY = ModRegistries.BLOCKS.register("apiary", () -> new HiveBlock(HiveTier.APIARY, treatedWood().noOcclusion()));
    public static final DeferredBlock<BeeTowerBlock> BEE_TOWER = ModRegistries.BLOCKS.register("bee_tower", () -> new BeeTowerBlock(treatedWood().noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<GrandApiaryBlock> GRAND_APIARY = ModRegistries.BLOCKS.register("grand_apiary", () -> new GrandApiaryBlock(treatedWood()));
    public static final DeferredBlock<PrintingPressBlock> PRINTING_PRESS = ModRegistries.BLOCKS.register("printing_press",
            () -> new PrintingPressBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<CentrifugeBlock> CENTRIFUGE = ModRegistries.BLOCKS.register("centrifuge",
            () -> new CentrifugeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<ShearerBlock> SHEARER = ModRegistries.BLOCKS.register("shearer", () -> new ShearerBlock(treatedWood().noOcclusion()));
    public static final DeferredBlock<PhonographBlock> PHONOGRAPH = ModRegistries.BLOCKS.register("phonograph", () -> new PhonographBlock(treatedWood().noOcclusion()));
    public static final DeferredBlock<SpeakerBlock> SPEAKER = ModRegistries.BLOCKS.register("speaker", () -> new SpeakerBlock(treatedWood().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<SequencerBlock> SEQUENCER = ModRegistries.BLOCKS.register("sequencer", () -> new SequencerBlock(treatedWood()));
    public static final DeferredBlock<WatcherBlock> WATCHER = ModRegistries.BLOCKS.register("watcher", () -> new WatcherBlock(electricMachine()));
    public static final DeferredBlock<StepControllerBlock> STEP_CONTROLLER = ModRegistries.BLOCKS.register("step_controller", () -> new StepControllerBlock(electricMachine()));
    public static final DeferredBlock<ToyRailsBlock> TOY_RAILS = ModRegistries.BLOCKS.register("toy_rails",
            () -> new ToyRailsBlock(BlockBehaviour.Properties.of().strength(0.2F).sound(SoundType.WOOD).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<HologramTableBlock> HOLOGRAM_TABLE = ModRegistries.BLOCKS.register("hologram_table",
            () -> new HologramTableBlock(electricMachine().noOcclusion().lightLevel(state -> state.getValue(HologramTableBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<StarProjectorBlock> STAR_PROJECTOR = ModRegistries.BLOCKS.register("star_projector",
            () -> new StarProjectorBlock(electricMachine().noOcclusion()));
    public static final DeferredBlock<RadarBlock> RADAR = ModRegistries.BLOCKS.register("radar", () -> new RadarBlock(electricMachine()));
    public static final DeferredBlock<CoffeeMachineBlock> COFFEE_MACHINE = ModRegistries.BLOCKS.register("coffee_machine", () -> new CoffeeMachineBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<PopcornMachineBlock> POPCORN_MACHINE = ModRegistries.BLOCKS.register("popcorn_machine", () -> new PopcornMachineBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<PassengerTubeBlock> PASSENGER_TUBE = ModRegistries.BLOCKS.register("passenger_tube", () -> new PassengerTubeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(0.8F)));
    public static final DeferredBlock<FreezerBlock> FREEZER = ModRegistries.BLOCKS.register("freezer", () -> new FreezerBlock(electricMachine()));
    public static final DeferredBlock<MelterBlock> MELTER = ModRegistries.BLOCKS.register("melter", () -> new MelterBlock(electricMachine()));
    public static final DeferredBlock<TransparentBlock> CARRIER_FRAME = ModRegistries.BLOCKS.register("carrier_frame",
            () -> new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.5F, 6).noOcclusion().isRedstoneConductor((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false)));
    public static final DeferredBlock<CarrierMotorBlock> CARRIER_MOTOR = ModRegistries.BLOCKS.register("carrier_motor", () -> new CarrierMotorBlock(electricMachine()));
    public static final DeferredBlock<MonsterMachineBlock> MONSTER_MACHINE = ModRegistries.BLOCKS.register("monster_machine", () -> new MonsterMachineBlock(electricMachine()));
    public static final DeferredBlock<ExperienceDrainBlock> EXPERIENCE_DRAIN = ModRegistries.BLOCKS.register("experience_drain", () -> new ExperienceDrainBlock(steamMachine()));
    public static final DeferredBlock<EngraverBlock> ENGRAVER = ModRegistries.BLOCKS.register("engraver", () -> new EngraverBlock(electricMachine()));
    public static final DeferredBlock<BrewingVatBlock> BREWING_VAT = ModRegistries.BLOCKS.register("brewing_vat", () -> new BrewingVatBlock(electricMachine()));
    public static final DeferredBlock<TradingPostBlock> TRADING_POST = ModRegistries.BLOCKS.register("trading_post", () -> new TradingPostBlock(electricMachine()));
    public static final DeferredBlock<PocketRoomBlock> POCKET_ROOM = ModRegistries.BLOCKS.register("pocket_room", () -> new PocketRoomBlock(electricMachine().explosionResistance(1200).lightLevel(state -> 7)));
    public static final DeferredBlock<Block> POCKET_WALL = ModRegistries.BLOCKS.register("pocket_wall", () -> new Block(pocketWall()));
    public static final DeferredBlock<RoomPortBlock> ROOM_PORT = ModRegistries.BLOCKS.register("room_port", () -> new RoomPortBlock(pocketWall()));
    public static final DeferredBlock<RoomExitBlock> ROOM_EXIT = ModRegistries.BLOCKS.register("room_exit", () -> new RoomExitBlock(pocketWall()));
    public static final DeferredBlock<AuraBlock> VAPORIZER = ModRegistries.BLOCKS.register("vaporizer", () -> new AuraBlock(VaporizerBlockEntity::new, () -> ParticleTypes.EFFECT, electricMachine()));
    public static final DeferredBlock<AuraBlock> TELEPORT_JAMMER = ModRegistries.BLOCKS.register("teleport_jammer", () -> new AuraBlock(TeleportJammerBlockEntity::new, () -> ParticleTypes.REVERSE_PORTAL, electricMachine()));
    public static final DeferredBlock<NeonSignBlock> NEON_SIGN = ModRegistries.BLOCKS.register("neon_sign", () -> new NeonSignBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.GLASS).noCollission().lightLevel(s -> s.getValue(NeonSignBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<SkySignBlock> SKY_SIGN = ModRegistries.BLOCKS.register("sky_sign", () -> new SkySignBlock(treatedWood().noOcclusion()));
    public static final DeferredBlock<RobotArmBlock> ROBOT_ARM = ModRegistries.BLOCKS.register("robot_arm", () -> new RobotArmBlock(electricMachine().noOcclusion()));
    public static final DeferredBlock<CollectorBlock> COLLECTOR = ModRegistries.BLOCKS.register("collector", () -> new CollectorBlock(electricMachine()));
    public static final DeferredBlock<ParcelOfficeBlock> PARCEL_OFFICE = ModRegistries.BLOCKS.register("parcel_office", () -> new ParcelOfficeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).ignitedByLava()));
    public static final DeferredBlock<DraftingTableBlock> DRAFTING_TABLE = ModRegistries.BLOCKS.register("drafting_table", () -> new DraftingTableBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.5F).sound(SoundType.WOOD).ignitedByLava().noOcclusion()));
    public static final DeferredBlock<Block> MOON_STONE = ModRegistries.BLOCKS.registerSimpleBlock("moon_stone", BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2, 6).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<Block> MOON_BRICKS = ModRegistries.BLOCKS.registerSimpleBlock("moon_bricks", BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(2, 6).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<Block> MOON_DUST = ModRegistries.BLOCKS.registerSimpleBlock("moon_dust", BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(0.5F).sound(SoundType.SAND));
    public static final DeferredBlock<Block> MOON_CHEESE_ORE = ModRegistries.BLOCKS.registerSimpleBlock("moon_cheese_ore", BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(3).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<Block> MOON_CRYSTAL_ORE = ModRegistries.BLOCKS.registerSimpleBlock("moon_crystal_ore", BlockBehaviour.Properties.of().mapColor(MapColor.SAND).strength(3).requiresCorrectToolForDrops().sound(SoundType.STONE));
    /** The ground of the dark plains, and the ore in it. */
    public static final DeferredBlock<Block> MARE_STONE = ModRegistries.BLOCKS.registerSimpleBlock("mare_stone", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2, 6).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<Block> ILMENITE_ORE = ModRegistries.BLOCKS.registerSimpleBlock("ilmenite_ore", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<Block> ASTEROID_STONE = ModRegistries.BLOCKS.registerSimpleBlock("asteroid_stone", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(2, 6).requiresCorrectToolForDrops().sound(SoundType.STONE));
    /** Glows, so that one sees it from the next rock. */
    public static final DeferredBlock<Block> STAR_CRYSTAL_ORE = ModRegistries.BLOCKS.registerSimpleBlock("star_crystal_ore", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> 7).emissiveRendering((state, level, pos) -> true));
    /** From the ion cloud. */
    public static final DeferredBlock<Block> ION_CRYSTAL_ORE = ModRegistries.BLOCKS.registerSimpleBlock("ion_crystal_ore", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GRAY).strength(3).requiresCorrectToolForDrops().sound(SoundType.STONE).lightLevel(state -> 7).emissiveRendering((state, level, pos) -> true));
    public static final DeferredBlock<Block> ION_CRYSTAL_BLOCK = ModRegistries.BLOCKS.registerSimpleBlock("ion_crystal_block", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(5, 6).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(state -> 12).emissiveRendering((state, level, pos) -> true));
    public static final DeferredBlock<Block> MARS_STONE = ModRegistries.BLOCKS.registerSimpleBlock("mars_stone", marsStone(2));
    public static final DeferredBlock<Block> BANDED_MARS_STONE = ModRegistries.BLOCKS.registerSimpleBlock("banded_mars_stone", marsStone(2));
    /** The ground around the volcanoes of Mars, and what their fumes leave on it. */
    public static final DeferredBlock<Block> VOLCANIC_STONE = ModRegistries.BLOCKS.registerSimpleBlock("volcanic_stone", marsStone(2).mapColor(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> SULPHUR_CRUST = ModRegistries.BLOCKS.registerSimpleBlock("sulphur_crust", marsStone(1).mapColor(MapColor.COLOR_YELLOW));
    public static final DeferredBlock<VolcanicSoilBlock> VOLCANIC_SOIL = ModRegistries.BLOCKS.register("volcanic_soil", () -> new VolcanicSoilBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(0.6F).sound(SoundType.GRAVEL).randomTicks()));
    public static final DeferredBlock<VolcanicVentBlock> VOLCANIC_VENT = ModRegistries.BLOCKS.register("volcanic_vent", () -> new VolcanicVentBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1, 3_600_000).noLootTable().sound(SoundType.STONE).lightLevel(s -> 15).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<Block> MARS_BRICKS = ModRegistries.BLOCKS.registerSimpleBlock("mars_bricks", marsStone(2));
    public static final DeferredBlock<Block> MARS_DUST = ModRegistries.BLOCKS.registerSimpleBlock("mars_dust", BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(0.5F).sound(SoundType.SAND));
    public static final DeferredBlock<Block> NIOBIUM_ORE = ModRegistries.BLOCKS.registerSimpleBlock("niobium_ore", marsStone(3));
    public static final DeferredBlock<Block> NIOBIUM_BLOCK = ModRegistries.BLOCKS.registerSimpleBlock("niobium_block", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_BLUE));
    /** Red earth of hot countries, with aluminium in it. */
    public static final DeferredBlock<Block> BAUXITE = ModRegistries.BLOCKS.registerSimpleBlock("bauxite", BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_RED).strength(1.5F, 3).requiresCorrectToolForDrops().sound(SoundType.STONE));
    public static final DeferredBlock<Block> ALUMINIUM_BLOCK = ModRegistries.BLOCKS.registerSimpleBlock("aluminium_block", BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.METAL));
    public static final DeferredBlock<MissionControlBlock> MISSION_CONTROL = ModRegistries.BLOCKS.register("mission_control", () -> new MissionControlBlock(electricMachine()));
    public static final DeferredBlock<SolarPanelBlock> MOON_PANEL = ModRegistries.BLOCKS.register("moon_panel", () -> new SolarPanelBlock(true, electricMachine().noOcclusion()));
    public static final DeferredBlock<WeatherStationBlock> WEATHER_STATION = ModRegistries.BLOCKS.register("weather_station", () -> new WeatherStationBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3, 6).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<ShowcaseBlock> SHOWCASE = ModRegistries.BLOCKS.register("showcase", () -> new ShowcaseBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F).sound(SoundType.GLASS).noOcclusion().isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<AquariumBlock> AQUARIUM = ModRegistries.BLOCKS.register("aquarium", () -> new AquariumBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).strength(1).sound(SoundType.GLASS).lightLevel(s -> 11).noOcclusion().isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<FuelPumpBlock> FUEL_PUMP = ModRegistries.BLOCKS.register("fuel_pump", () -> new FuelPumpBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3, 6).requiresCorrectToolForDrops().sound(SoundType.METAL)));
    public static final DeferredBlock<RoadMarkingBlock> ROAD_PARKING = ModRegistries.BLOCKS.register("road_parking", () -> new RoadMarkingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).instabreak().noCollission().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<RoadMarkingBlock> ROAD_CROSSING = ModRegistries.BLOCKS.register("road_crossing", () -> new RoadMarkingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).instabreak().noCollission().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<RoadMarkingBlock> ROAD_ARROW = ModRegistries.BLOCKS.register("road_arrow", () -> new RoadMarkingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).instabreak().noCollission().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<FinishLineBlock> FINISH_LINE = ModRegistries.BLOCKS.register("finish_line", () -> new FinishLineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).instabreak().noCollission().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<RacePostBlock> RACE_POST = ModRegistries.BLOCKS.register("race_post",
            () -> new RacePostBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.5F).noOcclusion().lightLevel(state -> state.getValue(RacePostBlock.LAMP) == RacePostBlock.Lamp.OFF ? 0 : 10)));
    public static final DeferredBlock<RoadMarkingBlock> ROAD_LINE = ModRegistries.BLOCKS.register("road_line", () -> new RoadMarkingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).instabreak().noCollission().sound(SoundType.STONE).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<AuraBlock> LIFE_SUPPORT = ModRegistries.BLOCKS.register("life_support", () -> new AuraBlock(LifeSupportBlockEntity::new, () -> ParticleTypes.CLOUD, electricMachine()));
    public static final DeferredBlock<GreenhouseBlock> GREENHOUSE = ModRegistries.BLOCKS.register("greenhouse_control", () -> new GreenhouseBlock(electricMachine()));
    public static final DeferredBlock<OxygenVentBlock> OXYGEN_VENT = ModRegistries.BLOCKS.register("oxygen_vent", () -> new OxygenVentBlock(electricMachine()));
    public static final DeferredBlock<AuraBlock> MOON_FIELD = ModRegistries.BLOCKS.register("moon_field", () -> new AuraBlock(MoonFieldBlockEntity::new, () -> ParticleTypes.END_ROD, electricMachine()));
    public static final DeferredBlock<Block> MOON_LAMP = ModRegistries.BLOCKS.registerSimpleBlock("moon_lamp", BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).strength(0.3F).sound(SoundType.GLASS).lightLevel(state -> 15));
    public static final DeferredBlock<ReturnCapsuleBlock> RETURN_CAPSULE = ModRegistries.BLOCKS.register("return_capsule", () -> new ReturnCapsuleBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(-1, 3_600_000).noLootTable().noOcclusion().pushReaction(PushReaction.BLOCK).lightLevel(state -> 10).sound(SoundType.METAL)));
    public static final DeferredBlock<EnderTankBlock> ENDER_TANK = ModRegistries.BLOCKS.register("ender_tank", () -> new EnderTankBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3, 1200).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 7)));
    public static final DeferredBlock<EnderCrateBlock> ENDER_CRATE = ModRegistries.BLOCKS.register("ender_crate", () -> new EnderCrateBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3, 1200).requiresCorrectToolForDrops().sound(SoundType.METAL).lightLevel(state -> 7)));
    public static final DeferredBlock<DiscoFloorBlock> DISCO_FLOOR = ModRegistries.BLOCKS.register("disco_floor", () -> new DiscoFloorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(0.5F).sound(SoundType.GLASS).lightLevel(state -> state.getValue(DiscoFloorBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<LightningTowerBlock> LIGHTNING_TOWER = ModRegistries.BLOCKS.register("lightning_tower", () -> new LightningTowerBlock(electricMachine()));
    public static final DeferredBlock<FluidGeneratorBlock> LAVA_GENERATOR = ModRegistries.BLOCKS.register("lava_generator", () -> new FluidGeneratorBlock(FluidGeneratorBlock.Kind.LAVA, electricMachine().lightLevel(state -> state.getValue(FluidGeneratorBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<ThermopileBlock> THERMOPILE = ModRegistries.BLOCKS.register("thermopile", () -> new ThermopileBlock(electricMachine()));
    public static final DeferredBlock<RelayBlock> RELAY = ModRegistries.BLOCKS.register("relay", () -> new RelayBlock(electricMachine()));
    public static final DeferredBlock<PizzaBlock> PIZZA = ModRegistries.BLOCKS.register("pizza", () -> new PizzaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.5F).sound(SoundType.WOOL).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<WaterSlideBlock> WATER_SLIDE = ModRegistries.BLOCKS.register("water_slide", () -> new WaterSlideBlock(BlockBehaviour.Properties.of().mapColor(MapColor.SNOW).strength(0.8F).sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<SwingBlock> SWING = ModRegistries.BLOCKS.register("swing",
            () -> new SwingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5F).sound(SoundType.WOOD).noCollission().noOcclusion()));
    public static final DeferredBlock<TrampolineBlock> TRAMPOLINE = ModRegistries.BLOCKS.register("trampoline", () -> new TrampolineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(0.8F).sound(SoundType.WOOL).noOcclusion()));
    public static final DeferredBlock<SleepingBagBlock> SLEEPING_BAG = ModRegistries.BLOCKS.register("sleeping_bag", () -> new SleepingBagBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.2F).sound(SoundType.WOOL).ignitedByLava().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<HammockBlock> HAMMOCK = ModRegistries.BLOCKS.register("hammock", () -> new HammockBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.2F).sound(SoundType.WOOL).ignitedByLava().noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<GraveBlock> GRAVE = ModRegistries.BLOCKS.register("grave", () -> new GraveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F, 3_600_000).sound(SoundType.STONE).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<SofaBlock> SOFA = ModRegistries.BLOCKS.register("sofa", () -> new SofaBlock(BlockBehaviour.Properties.of().mapColor(state -> state.getValue(SofaBlock.COLOUR).getMapColor()).strength(0.8F).sound(SoundType.WOOL).ignitedByLava().noOcclusion()));
    public static final DeferredBlock<HotTubBlock> HOT_TUB = ModRegistries.BLOCKS.register("hot_tub", () -> new HotTubBlock(treatedWood().strength(1).noOcclusion()));
    public static final DeferredBlock<SaunaStoveBlock> SAUNA_STOVE = ModRegistries.BLOCKS.register("sauna_stove", () -> new SaunaStoveBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3).requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()));
    public static final DeferredBlock<SmokeMachineBlock> SMOKE_MACHINE = ModRegistries.BLOCKS.register("smoke_machine", () -> new SmokeMachineBlock(electricMachine()));
    public static final DeferredBlock<DartBoardBlock> DART_BOARD = ModRegistries.BLOCKS.register("dart_board", () -> new DartBoardBlock(treatedWood().strength(1).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<GalleryBlock> GALLERY = ModRegistries.BLOCKS.register("gallery", () -> new GalleryBlock(treatedWood().strength(1)));
    public static final DeferredBlock<LighthouseBlock> LIGHTHOUSE = ModRegistries.BLOCKS.register("lighthouse", () -> new LighthouseBlock(sheetMetal().noOcclusion().lightLevel(state -> state.getValue(LighthouseBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<BrazierBlock> BRAZIER = ModRegistries.BLOCKS.register("brazier", () -> new BrazierBlock(sheetMetal().noOcclusion().lightLevel(state -> state.getValue(BrazierBlock.LIT) ? BrazierBlock.LIGHT : 0)));
    public static final DeferredBlock<StreetLampBlock> STREET_LAMP = ModRegistries.BLOCKS.register("street_lamp", () -> new StreetLampBlock(sheetMetal().noOcclusion().lightLevel(state -> state.getValue(StreetLampBlock.LIT) ? StreetLampBlock.LIGHT : 0)));
    public static final DeferredBlock<TelescopeBlock> TELESCOPE = ModRegistries.BLOCKS.register("telescope", () -> new TelescopeBlock(treatedWood().strength(1).noOcclusion()));
    public static final DeferredBlock<PeriscopeBlock> PERISCOPE = ModRegistries.BLOCKS.register("periscope", () -> new PeriscopeBlock(electricMachine().strength(1.5F).noOcclusion()));
    public static final DeferredBlock<PeriscopeTubeBlock> PERISCOPE_TUBE = ModRegistries.BLOCKS.register("periscope_tube", () -> new PeriscopeTubeBlock(electricMachine().strength(1.5F).noOcclusion()));
    public static final DeferredBlock<OrreryBlock> ORRERY = ModRegistries.BLOCKS.register("orrery", () -> new OrreryBlock(treatedWood().strength(1).noOcclusion().lightLevel(state -> 7)));
    public static final DeferredBlock<DraughtsTableBlock> DRAUGHTS_TABLE = ModRegistries.BLOCKS.register("draughts_table", () -> new DraughtsTableBlock(treatedWood().strength(1).noOcclusion()));
    public static final DeferredBlock<PopUpTargetBlock> POP_UP_TARGET = ModRegistries.BLOCKS.register("pop_up_target", () -> new PopUpTargetBlock(treatedWood().strength(0.5F).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<LawnBlock> LAWN = ModRegistries.BLOCKS.registerBlock("lawn", LawnBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).strength(0.6F).sound(SoundType.GRASS));
    public static final DeferredBlock<Block> GOLF_GREEN = ModRegistries.BLOCKS.registerSimpleBlock("golf_green", BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).strength(0.6F).sound(SoundType.GRASS));
    public static final DeferredBlock<GolfHoleBlock> GOLF_HOLE = ModRegistries.BLOCKS.registerBlock("golf_hole", GolfHoleBlock::new,
            BlockBehaviour.Properties.of().mapColor(MapColor.GRASS).strength(0.6F).sound(SoundType.GRASS).noOcclusion());
    public static final DeferredBlock<DominoBlock> DOMINO = ModRegistries.BLOCKS.register("domino",
            () -> new DominoBlock(BlockBehaviour.Properties.of().mapColor(state -> state.getValue(DominoBlock.COLOUR).getMapColor()).instabreak().noCollission().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<BowlingPinsBlock> BOWLING_PINS = ModRegistries.BLOCKS.register("bowling_pins", () -> new BowlingPinsBlock(treatedWood().strength(1).noOcclusion().noCollission()));
    public static final DeferredBlock<ArcadeMachineBlock> ARCADE_MACHINE = ModRegistries.BLOCKS.register("arcade_machine", () -> new ArcadeMachineBlock(electricMachine().noOcclusion().pushReaction(PushReaction.BLOCK).lightLevel(state -> 7)));
    public static final DeferredBlock<ClawMachineBlock> CLAW_MACHINE = ModRegistries.BLOCKS.register("claw_machine",
            () -> new ClawMachineBlock(electricMachine().noOcclusion().pushReaction(PushReaction.BLOCK).lightLevel(state -> 10)));
    public static final DeferredBlock<FountainJetBlock> FOUNTAIN_JET = ModRegistries.BLOCKS.register("fountain_jet",
            () -> new FountainJetBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(2).sound(SoundType.COPPER).noOcclusion().lightLevel(state -> FountainJetBlock.height(state) > 0 ? 12 : 0)));
    public static final DeferredBlock<LaserProjectorBlock> LASER_PROJECTOR = ModRegistries.BLOCKS.register("laser_projector", () -> new LaserProjectorBlock(electricMachine().lightLevel(state -> state.getValue(LaserProjectorBlock.POWERED) ? 7 : 0)));
    public static final DeferredBlock<SprinklerBlock> SPRINKLER = ModRegistries.BLOCKS.register("sprinkler", () -> new SprinklerBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<WhistleBlock> WHISTLE = ModRegistries.BLOCKS.register("whistle", () -> new WhistleBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<TripHammerBlock> TRIP_HAMMER = ModRegistries.BLOCKS.register("trip_hammer",
            () -> new TripHammerBlock(steamMachine().noOcclusion()));
    public static final DeferredBlock<StampMillBlock> STAMP_MILL = ModRegistries.BLOCKS.register("stamp_mill",
            () -> new StampMillBlock(steamMachine().noOcclusion()));

    /** The walls of a large boiler. */
    public static final DeferredBlock<Block> BRONZE_CASING = ModRegistries.BLOCKS.register("bronze_casing", () -> new Block(steamMachine()));
    /** The base of a steam bloomery or steam crucible. */
    public static final DeferredBlock<Block> ENCASED_FIRE_BRICKS = ModRegistries.BLOCKS.register("encased_fire_bricks", () -> new Block(electricMachine()));
    public static final DeferredBlock<Block> ENCASED_ADOBE_BRICKS = ModRegistries.BLOCKS.register("encased_adobe_bricks", () -> new Block(steamMachine()));
    public static final DeferredBlock<FluidHatchBlock> FLUID_HATCH = ModRegistries.BLOCKS.register("fluid_hatch", () -> new FluidHatchBlock(steamMachine()));
    public static final DeferredBlock<SteamBloomeryBlock> STEAM_BLOOMERY = ModRegistries.BLOCKS.register("steam_bloomery",
            () -> new SteamBloomeryBlock(steamMachine().lightLevel(s -> s.getValue(SteamBloomeryBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<SteamCrucibleBlock> STEAM_CRUCIBLE = ModRegistries.BLOCKS.register("steam_crucible",
            () -> new SteamCrucibleBlock(steamMachine().lightLevel(s -> s.getValue(SteamCrucibleBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<PumpBlock> PUMP = ModRegistries.BLOCKS.register("pump", () -> new PumpBlock(steamMachine()));
    public static final DeferredBlock<DrillBlock> DRILL = ModRegistries.BLOCKS.register("drill", () -> new DrillBlock(steamMachine()));

    /** Adobe bricks fired a second time: the walls of the coke oven. */
    public static final DeferredBlock<Block> KILN_BRICKS = ModRegistries.BLOCKS.register("kiln_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.TERRACOTTA_BROWN)));
    /** With something from the Nether in them: the walls of the blast furnace. */
    public static final DeferredBlock<Block> FIRE_BRICKS = ModRegistries.BLOCKS.register("fire_bricks",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.QUARTZ)));
    public static final DeferredBlock<CokeOvenBlock> COKE_OVEN = ModRegistries.BLOCKS.register("coke_oven",
            () -> new CokeOvenBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.TERRACOTTA_BROWN).lightLevel(s -> s.getValue(CokeOvenBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<BlastFurnaceBlock> BLAST_FURNACE = ModRegistries.BLOCKS.register("blast_furnace",
            () -> new BlastFurnaceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BRICKS).mapColor(MapColor.QUARTZ).lightLevel(s -> s.getValue(BlastFurnaceBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<Block> STEEL_BLOCK = ModRegistries.BLOCKS.register("steel_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)));
    public static final DeferredBlock<Block> TITANIUM_BLOCK = ModRegistries.BLOCKS.register("titanium_block",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_LIGHT_GRAY)));
    /** Wood soaked in creosote doesn't burn. */
    public static final DeferredBlock<Block> TREATED_PLANKS = ModRegistries.BLOCKS.register("treated_planks", () -> new Block(treatedWood()));
    public static final DeferredBlock<StairBlock> TREATED_STAIRS = ModRegistries.BLOCKS.register("treated_stairs",
            () -> new StairBlock(TREATED_PLANKS.get().defaultBlockState(), treatedWood()));
    public static final DeferredBlock<SlabBlock> TREATED_SLAB = ModRegistries.BLOCKS.register("treated_slab", () -> new SlabBlock(treatedWood()));

    public static final DeferredBlock<BlockBreakerBlock> BLOCK_BREAKER = ModRegistries.BLOCKS.register("block_breaker", () -> new BlockBreakerBlock(arm()));
    public static final DeferredBlock<BlockPlacerBlock> BLOCK_PLACER = ModRegistries.BLOCKS.register("block_placer", () -> new BlockPlacerBlock(arm()));
    public static final DeferredBlock<MechanicalHandBlock> MECHANICAL_HAND = ModRegistries.BLOCKS.register("mechanical_hand", () -> new MechanicalHandBlock(arm()));
    public static final DeferredBlock<FanBlock> FAN = ModRegistries.BLOCKS.register("fan", () -> new FanBlock(treatedWood().noOcclusion()));
    public static final DeferredBlock<WinchBlock> WINCH = ModRegistries.BLOCKS.register("winch", () -> new WinchBlock(treatedWood().noOcclusion()));
    public static final DeferredBlock<WeightDrumBlock> WEIGHT_DRUM = ModRegistries.BLOCKS.register("weight_drum", () -> new WeightDrumBlock(treatedWood().noOcclusion()));
    public static final DeferredBlock<EscapementBlock> ESCAPEMENT = ModRegistries.BLOCKS.register("escapement", () -> new EscapementBlock(treatedWood().noOcclusion()));
    public static final DeferredBlock<CultivatorBlock> CULTIVATOR = ModRegistries.BLOCKS.register("cultivator", () -> new CultivatorBlock(electricMachine()));
    public static final DeferredBlock<Block> WAXED_ADOBE_BRICKS = waxed("waxed_adobe_bricks"), DIFFUSER = waxed("diffuser"),
            HYGROMETER = waxed("hygrometer"), ACIDITY_SENSOR = waxed("acidity_sensor"), CULTIVATOR_MOTOR = waxed("cultivator_motor");
    public static final DeferredBlock<EnergyHatchBlock> ENERGY_HATCH = ModRegistries.BLOCKS.register("energy_hatch", () -> new EnergyHatchBlock(electricMachine()));
    public static final DeferredBlock<ItemHatchBlock> ITEM_HATCH = ModRegistries.BLOCKS.register("item_hatch", () -> new ItemHatchBlock(steamMachine()));

    /** The walls of a Cultivator, with or without something in them. */
    private static DeferredBlock<Block> waxed(String name) {
        return ModRegistries.BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.ofFullCopy(ADOBE_BRICKS.get())));
    }

    public static final DeferredBlock<ConveyorBeltBlock> CONVEYOR_BELT = ModRegistries.BLOCKS.register("conveyor_belt",
            () -> new ConveyorBeltBlock(treatedWood().strength(1.0F, 3.0F).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<InclinedBeltBlock> INCLINED_BELT = ModRegistries.BLOCKS.register("inclined_belt",
            () -> new InclinedBeltBlock(treatedWood().strength(1.0F, 3.0F).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final Map<PipeMaterial, DeferredBlock<ItemPipeBlock>> ITEM_PIPES = itemPipes();
    /** Takes things out of inventories and tanks, best with an extractor pipe. */
    public static final DeferredBlock<ActuatorBlock> ACTUATOR = ModRegistries.BLOCKS.register("mechanical_actuator",
            () -> new ActuatorBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5F, 6.0F).sound(SoundType.METAL).noOcclusion().pushReaction(PushReaction.BLOCK)));

    public static final DeferredBlock<FluidPipeBlock> FLUID_PIPE = ModRegistries.BLOCKS.register("fluid_pipe", () -> new FluidPipeBlock(pipe()));
    public static final DeferredBlock<FluidValveBlock> FLUID_VALVE = ModRegistries.BLOCKS.register("fluid_valve", () -> new FluidValveBlock(pipe()));
    public static final DeferredBlock<FluidSpoutBlock> FLUID_SPOUT = ModRegistries.BLOCKS.register("fluid_spout", () -> new FluidSpoutBlock(sheetMetal().noOcclusion()));
    public static final DeferredBlock<FluidExtractorPipeBlock> FLUID_EXTRACTOR_PIPE = ModRegistries.BLOCKS.register("wooden_fluid_pipe", () -> new FluidExtractorPipeBlock(pipe()));

    public static final DeferredBlock<CableBlock> COPPER_CABLE = ModRegistries.BLOCKS.register("copper_cable", () -> new CableBlock(false, cable().sound(SoundType.COPPER)));
    public static final DeferredBlock<CableBlock> INSULATED_COPPER_CABLE = ModRegistries.BLOCKS.register("insulated_copper_cable",
            () -> new CableBlock(true, cable().sound(SoundType.WOOL)));
    /** What electric machines are built into. */
    public static final DeferredBlock<Block> MACHINE_CASING = ModRegistries.BLOCKS.register("machine_casing", () -> new Block(electricMachine()));
    public static final DeferredBlock<WindingBlock> WINDING = ModRegistries.BLOCKS.register("copper_winding", () -> new WindingBlock(WindingBlock.COPPER, 0.95, electricMachine().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.COPPER)));
    public static final DeferredBlock<WindingBlock> GOLD_WINDING = ModRegistries.BLOCKS.register("gold_winding", () -> new WindingBlock(WindingBlock.GOLD, 0.97, electricMachine().mapColor(MapColor.GOLD).sound(SoundType.COPPER)));
    public static final DeferredBlock<WindingBlock> SUPERCONDUCTING_WINDING = ModRegistries.BLOCKS.register("superconducting_winding", () -> new WindingBlock(WindingBlock.SUPERCONDUCTING, 0.995, electricMachine().mapColor(MapColor.COLOR_CYAN).sound(SoundType.COPPER)));
    public static final DeferredBlock<PowerTerminalBlock> POWER_TERMINAL = ModRegistries.BLOCKS.register("power_terminal", () -> new PowerTerminalBlock(electricMachine()));
    public static final DeferredBlock<AlternatorBlock> ALTERNATOR = ModRegistries.BLOCKS.register("alternator", () -> new AlternatorBlock(electricMachine()));
    public static final DeferredBlock<TransformerBlock> TRANSFORMER = ModRegistries.BLOCKS.register("transformer", () -> new TransformerBlock(electricMachine()));
    public static final DeferredBlock<LineTransformerBlock> LINE_TRANSFORMER = ModRegistries.BLOCKS.register("line_transformer", () -> new LineTransformerBlock(electricMachine()));
    public static final DeferredBlock<SwitchBlock> SWITCH = ModRegistries.BLOCKS.register("power_switch", () -> new SwitchBlock(cable().sound(SoundType.METAL)));
    public static final DeferredBlock<ElectricityMeterBlock> ELECTRICITY_METER = ModRegistries.BLOCKS.register("electricity_meter", () -> new ElectricityMeterBlock(electricMachine()));
    public static final DeferredBlock<TeslaCoilBlock> TESLA_COIL = ModRegistries.BLOCKS.register("tesla_coil", () -> new TeslaCoilBlock(electricMachine()));
    public static final DeferredBlock<MotorBlock> MOTOR = ModRegistries.BLOCKS.register("electric_motor", () -> new MotorBlock(electricMachine()));
    public static final DeferredBlock<QuarryBlock> QUARRY = ModRegistries.BLOCKS.register("quarry", () -> new QuarryBlock(electricMachine()));
    public static final DeferredBlock<Block> REACTOR_CASING = ModRegistries.BLOCKS.register("reactor_casing", () -> new Block(electricMachine()));
    public static final DeferredBlock<ReactorBlock> REACTOR = ModRegistries.BLOCKS.register("nuclear_reactor",
            () -> new ReactorBlock(electricMachine().lightLevel(s -> s.getValue(ReactorBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<SteamTurbineBlock> STEAM_TURBINE = ModRegistries.BLOCKS.register("steam_turbine", () -> new SteamTurbineBlock(electricMachine()));
    public static final DeferredBlock<CoolingTowerBlock> COOLING_TOWER = ModRegistries.BLOCKS.register("cooling_tower", () -> new CoolingTowerBlock(electricMachine()));
    public static final DeferredBlock<GeothermalWellBlock> GEOTHERMAL_WELL = ModRegistries.BLOCKS.register("geothermal_well", () -> new GeothermalWellBlock(electricMachine()));
    public static final DeferredBlock<HeatExchangerBlock> HEAT_EXCHANGER = ModRegistries.BLOCKS.register("heat_exchanger", () -> new HeatExchangerBlock(electricMachine()));
    public static final DeferredBlock<WellPipeBlock> WELL_PIPE = ModRegistries.BLOCKS.register("well_pipe", () -> new WellPipeBlock(sheetMetal().noOcclusion()));
    public static final DeferredBlock<EvaporatorBlock> EVAPORATOR = ModRegistries.BLOCKS.register("evaporator", () -> new EvaporatorBlock(electricMachine()));
    public static final DeferredBlock<SolarTowerBlock> SOLAR_TOWER = ModRegistries.BLOCKS.register("solar_tower", () -> new SolarTowerBlock(electricMachine()));
    public static final DeferredBlock<HeliostatBlock> HELIOSTAT = ModRegistries.BLOCKS.register("heliostat", () -> new HeliostatBlock(electricMachine().noOcclusion()));
    public static final DeferredBlock<Block> MIRROR = ModRegistries.BLOCKS.register("mirror", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).strength(1.5F).sound(SoundType.GLASS)));
    public static final DeferredBlock<WaterTurbineBlock> WATER_TURBINE = ModRegistries.BLOCKS.register("water_turbine", () -> new WaterTurbineBlock(electricMachine()));
    public static final DeferredBlock<VoidWheelBlock> VOID_WHEEL = ModRegistries.BLOCKS.register("void_wheel", () -> new VoidWheelBlock(electricMachine()));
    public static final DeferredBlock<LavaWheelBlock> LAVA_WHEEL = ModRegistries.BLOCKS.register("lava_wheel", () -> new LavaWheelBlock(electricMachine()));
    public static final DeferredBlock<WindTurbineBlock> WIND_TURBINE = ModRegistries.BLOCKS.register("wind_turbine", () -> new WindTurbineBlock(electricMachine()));
    public static final DeferredBlock<DistillationTowerBlock> DISTILLATION_TOWER = ModRegistries.BLOCKS.register("distillation_tower", () -> new DistillationTowerBlock(electricMachine()));
    public static final DeferredBlock<MixingTankBlock> MIXING_TANK = ModRegistries.BLOCKS.register("mixing_tank", () -> new MixingTankBlock(electricMachine()));
    public static final DeferredBlock<ElectricMachineBlock> SEED_PRESS = ModRegistries.BLOCKS.register("seed_press",
            () -> new ElectricMachineBlock(SeedPressBlockEntity::new, () -> SoundEvents.HONEY_BLOCK_SLIDE, electricMachine()));
    public static final DeferredBlock<LoadingStationBlock> LOADING_STATION = ModRegistries.BLOCKS.register("loading_station", () -> new LoadingStationBlock(steamMachine()));
    public static final DeferredBlock<WaterTowerBlock> WATER_TOWER = ModRegistries.BLOCKS.register("water_tower", () -> new WaterTowerBlock(treatedWood()));
    public static final DeferredBlock<FermenterBlock> FERMENTER = ModRegistries.BLOCKS.register("fermenter", () -> new FermenterBlock(electricMachine()));
    public static final DeferredBlock<BioRefineryBlock> BIO_REFINERY = ModRegistries.BLOCKS.register("bio_refinery", () -> new BioRefineryBlock(electricMachine()));
    public static final DeferredBlock<FluidGeneratorBlock> COMBUSTION_GENERATOR = ModRegistries.BLOCKS.register("combustion_generator",
            () -> new FluidGeneratorBlock(FluidGeneratorBlock.Kind.COMBUSTION, electricMachine().lightLevel(state -> state.getValue(FluidGeneratorBlock.LIT) ? 7 : 0)));
    public static final DeferredBlock<RefineryBlock> REFINERY = ModRegistries.BLOCKS.register("refinery", () -> new RefineryBlock(electricMachine()));
    public static final DeferredBlock<DieselEngineBlock> DIESEL_ENGINE = ModRegistries.BLOCKS.register("diesel_engine", () -> new DieselEngineBlock(electricMachine()));
    /** One walks about 40 % faster on it. */
    public static final DeferredBlock<Block> ASPHALT = ModRegistries.BLOCKS.register("asphalt", () -> new Block(asphalt()));
    public static final DeferredBlock<SlabBlock> ASPHALT_SLAB = ModRegistries.BLOCKS.register("asphalt_slab", () -> new SlabBlock(asphalt()));
    public static final DeferredBlock<TeleporterBlock> TELEPORTER = ModRegistries.BLOCKS.register("teleporter",
            () -> new TeleporterBlock(electricMachine().lightLevel(s -> s.getValue(TeleporterBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<ProjectorBlock> PROJECTOR = ModRegistries.BLOCKS.register("force_field_projector",
            () -> new ProjectorBlock(electricMachine().lightLevel(s -> s.getValue(ProjectorBlock.LIT) ? 12 : 0)));
    /** Solid light; the emitters come after what they lay. */
    public static final DeferredBlock<LightBlock> BRIDGE_LIGHT = ModRegistries.BLOCKS.register("light_bridge_light", () -> new LightBlock(LightBlock.LONGEST, Block.box(0, 14, 0, 16, 16, 16), light())),
            CURTAIN_LIGHT = ModRegistries.BLOCKS.register("air_curtain_light", () -> new LightBlock(8, Shapes.empty(), light().noCollission().forceSolidOn()));
    public static final DeferredBlock<LightEmitterBlock> LIGHT_BRIDGE = ModRegistries.BLOCKS.register("light_bridge", () -> new LightEmitterBlock(BRIDGE_LIGHT, true, electricMachine().lightLevel(s -> s.getValue(LightEmitterBlock.LIT) ? 10 : 0))),
            AIR_CURTAIN = ModRegistries.BLOCKS.register("air_curtain", () -> new LightEmitterBlock(CURTAIN_LIGHT, false, electricMachine().lightLevel(s -> s.getValue(LightEmitterBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<WorkbenchBlock> WORKBENCH = ModRegistries.BLOCKS.register("automatic_workbench",
            () -> new WorkbenchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)));
    public static final DeferredBlock<WorldAnchorBlock> WORLD_ANCHOR = ModRegistries.BLOCKS.register("world_anchor",
            () -> new WorldAnchorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OBSIDIAN).strength(20, 1200).pushReaction(PushReaction.BLOCK).lightLevel(s -> s.getValue(WorldAnchorBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<ThermiteBlock> THERMITE = ModRegistries.BLOCKS.register("thermite",
            () -> new ThermiteBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.METAL)));
    public static final DeferredBlock<SealedChargeBlock> SEALED_CHARGE = ModRegistries.BLOCKS.register("sealed_charge",
            () -> new SealedChargeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.COLOR_BLACK)));
    public static final DeferredBlock<IndustrialTntBlock> INDUSTRIAL_TNT = ModRegistries.BLOCKS.register("industrial_tnt",
            () -> new IndustrialTntBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.TNT).mapColor(MapColor.COLOR_YELLOW)));
    public static final DeferredBlock<NukeBlock> NUKE = ModRegistries.BLOCKS.register("nuke",
            () -> new NukeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_GRAY)));
    /** No explosion breaks these two. */
    public static final DeferredBlock<Block> REINFORCED_STONE = ModRegistries.BLOCKS.register("reinforced_stone",
            () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).strength(10, 1200)));
    public static final DeferredBlock<TransparentBlock> REINFORCED_GLASS = ModRegistries.BLOCKS.register("reinforced_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(5, 1200)));
    public static final DeferredBlock<BuilderBlock> BUILDER = ModRegistries.BLOCKS.register("builder", () -> new BuilderBlock(electricMachine()));
    public static final DeferredBlock<FillerBlock> FILLER = ModRegistries.BLOCKS.register("filler", () -> new FillerBlock(electricMachine()));
    public static final DeferredBlock<InverterBlock> INVERTER = ModRegistries.BLOCKS.register("inverter", () -> new InverterBlock(electricMachine()));
    public static final DeferredBlock<SolarPanelBlock> SOLAR_PANEL = ModRegistries.BLOCKS.register("solar_panel", () -> new SolarPanelBlock(false, electricMachine().noOcclusion()));
    /** Three of them mark what a quarry digs, or where a filler works. */
    public static final DeferredBlock<TorchBlock> LANDMARK = ModRegistries.BLOCKS.register("landmark",
            () -> new TorchBlock(ParticleTypes.CRIT, BlockBehaviour.Properties.ofFullCopy(Blocks.TORCH).lightLevel(s -> 7)));
    public static final DeferredBlock<DynamoBlock> DYNAMO = ModRegistries.BLOCKS.register("dynamo", () -> new DynamoBlock(DynamoMagnet.IRON, electricMachine()));
    public static final DeferredBlock<DynamoBlock> COBALT_DYNAMO = ModRegistries.BLOCKS.register("cobalt_dynamo", () -> new DynamoBlock(DynamoMagnet.COBALT, electricMachine()));
    public static final DeferredBlock<DynamoBlock> NEODYMIUM_DYNAMO = ModRegistries.BLOCKS.register("neodymium_dynamo", () -> new DynamoBlock(DynamoMagnet.NEODYMIUM, electricMachine()));
    public static final DeferredBlock<AccumulatorBlock> ACCUMULATOR = ModRegistries.BLOCKS.register("accumulator", () -> new AccumulatorBlock(electricMachine()));
    public static final DeferredBlock<LampBlock> LAMP = ModRegistries.BLOCKS.register("electric_lamp",
            () -> new LampBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REDSTONE_LAMP)));
    public static final DeferredBlock<ElectricMachineBlock> MACERATOR = ModRegistries.BLOCKS.register("macerator",
            () -> new ElectricMachineBlock(MaceratorBlockEntity::new, () -> SoundEvents.GRINDSTONE_USE, electricMachine()));
    public static final DeferredBlock<ElectricMachineBlock> ELECTRIC_FURNACE = ModRegistries.BLOCKS.register("electric_furnace",
            () -> new ElectricMachineBlock(ElectricFurnaceBlockEntity::new, () -> SoundEvents.FURNACE_FIRE_CRACKLE,
                    electricMachine().lightLevel(s -> s.getValue(ElectricMachineBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<ElectricMachineBlock> PLATE_PRESS = ModRegistries.BLOCKS.register("plate_press",
            () -> new ElectricMachineBlock(PlatePressBlockEntity::new, () -> SoundEvents.PISTON_EXTEND, electricMachine()));

    public static final DeferredBlock<ElectricMachineBlock> RECYCLER = ModRegistries.BLOCKS.register("recycler",
            () -> new ElectricMachineBlock(RecyclerBlockEntity::new, () -> SoundEvents.GRINDSTONE_USE, electricMachine()));
    public static final DeferredBlock<ChargingPadBlock> CHARGING_PAD = ModRegistries.BLOCKS.register("charging_pad",
            () -> new ChargingPadBlock(electricMachine().noOcclusion().lightLevel(s -> s.getValue(ChargingPadBlock.LIT) ? 7 : 0)));

    public static final DeferredBlock<ArcFurnaceBlock> ARC_FURNACE = ModRegistries.BLOCKS.register("arc_furnace",
            () -> new ArcFurnaceBlock(electricMachine().lightLevel(s -> s.getValue(ArcFurnaceBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<ParticleColliderBlock> PARTICLE_COLLIDER = ModRegistries.BLOCKS.register("particle_collider",
            () -> new ParticleColliderBlock(electricMachine().lightLevel(s -> s.getValue(ParticleColliderBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<RadioTelescopeBlock> RADIO_TELESCOPE = ModRegistries.BLOCKS.register("radio_telescope",
            () -> new RadioTelescopeBlock(electricMachine().lightLevel(s -> s.getValue(RadioTelescopeBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<LeachingPlantBlock> LEACHING_PLANT = ModRegistries.BLOCKS.register("leaching_plant", () -> new LeachingPlantBlock(electricMachine()));
    public static final DeferredBlock<CrystalVatBlock> CRYSTAL_VAT = ModRegistries.BLOCKS.register("crystal_vat", () -> new CrystalVatBlock(electricMachine()));
    public static final DeferredBlock<AtmosphereSpireBlock> ATMOSPHERE_SPIRE = ModRegistries.BLOCKS.register("atmosphere_spire", () -> new AtmosphereSpireBlock(electricMachine()));
    public static final DeferredBlock<InductionSpireBlock> INDUCTION_SPIRE = ModRegistries.BLOCKS.register("induction_spire", () -> new InductionSpireBlock(electricMachine()));
    public static final DeferredBlock<AsteroidCatcherBlock> ASTEROID_CATCHER = ModRegistries.BLOCKS.register("asteroid_catcher", () -> new AsteroidCatcherBlock(electricMachine()));
    public static final DeferredBlock<ElectrolysisHallBlock> ELECTROLYSIS_HALL = ModRegistries.BLOCKS.register("electrolysis_hall",
            () -> new ElectrolysisHallBlock(electricMachine().lightLevel(s -> s.getValue(ElectrolysisHallBlock.LIT) ? 10 : 0)));

    public static final DeferredBlock<MatterFabricatorBlock> MATTER_FABRICATOR = ModRegistries.BLOCKS.register("matter_fabricator",
            () -> new MatterFabricatorBlock(electricMachine().lightLevel(s -> s.getValue(MatterFabricatorBlock.LIT) ? 12 : 0)));

    public static final DeferredBlock<SupplyCannonBlock> SUPPLY_CANNON = ModRegistries.BLOCKS.register("supply_cannon",
            () -> new SupplyCannonBlock(electricMachine().lightLevel(s -> s.getValue(SupplyCannonBlock.LIT) ? 10 : 0)));
    /** Only a flare places it. */
    public static final DeferredBlock<SupplyPodBlock> SUPPLY_POD = ModRegistries.BLOCKS.register("supply_pod",
            () -> new SupplyPodBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(1).sound(SoundType.METAL).noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)
                    .lightLevel(s -> s.getValue(SupplyPodBlock.LANDED) ? 0 : 15)));

    public static final DeferredBlock<GaugeBlock> GAUGE = ModRegistries.BLOCKS.register("gauge",
            () -> new GaugeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.5F).sound(SoundType.COPPER).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY)));
    public static final Map<DyeColor, DeferredBlock<RedstoneCableBlock>> REDSTONE_CABLES = inAllColours("redstone_cable",
            color -> new RedstoneCableBlock(color, cable().mapColor(color).sound(SoundType.WOOL)));
    public static final Map<DyeColor, DeferredBlock<NeonTubeBlock>> NEON_TUBES = inAllColours("neon_tube",
            color -> new NeonTubeBlock(BlockBehaviour.Properties.of().mapColor(color).strength(0.3F).sound(SoundType.GLASS).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(NeonTubeBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<BarbedWireBlock> BARBED_WIRE = ModRegistries.BLOCKS.register("barbed_wire",
            () -> new BarbedWireBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2, 6).sound(SoundType.CHAIN).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<RaidSirenBlock> RAID_SIREN = ModRegistries.BLOCKS.register("raid_siren", () -> new RaidSirenBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).mapColor(MapColor.COLOR_RED).noOcclusion().lightLevel(state -> state.getValue(RaidSirenBlock.LIT) ? 10 : 0)));
    public static final DeferredBlock<SentryGunBlock> SENTRY_GUN = ModRegistries.BLOCKS.register("sentry_gun", () -> new SentryGunBlock(electricMachine().noOcclusion()));
    public static final DeferredBlock<SearchlightBlock> SEARCHLIGHT = ModRegistries.BLOCKS.register("searchlight", () -> new SearchlightBlock(electricMachine().noOcclusion().lightLevel(state -> state.getValue(SearchlightBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<LandMineBlock> LAND_MINE = ModRegistries.BLOCKS.register("land_mine",
            () -> new LandMineBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(0.5F).sound(SoundType.METAL).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<CableBlock> SUPERCONDUCTING_CABLE = ModRegistries.BLOCKS.register("superconducting_cable",
            () -> new CableBlock(true, ElectricPort.SUPERCONDUCTING, cable().sound(SoundType.GLASS)));
    public static final DeferredBlock<AirCompressorBlock> AIR_COMPRESSOR = ModRegistries.BLOCKS.register("air_compressor", () -> new AirCompressorBlock(electricMachine()));
    public static final DeferredBlock<CryostatBlock> CRYOSTAT = ModRegistries.BLOCKS.register("cryostat", () -> new CryostatBlock(electricMachine()));
    public static final DeferredBlock<ElectricMachineBlock> ELECTROLYZER = ModRegistries.BLOCKS.register("electrolyzer",
            () -> new ElectricMachineBlock(ElectrolyzerBlockEntity::new, () -> SoundEvents.BREWING_STAND_BREW, electricMachine()));
    public static final DeferredBlock<BatteryBankBlock> BATTERY_BANK = ModRegistries.BLOCKS.register("battery_bank", () -> new BatteryBankBlock(electricMachine()));
    public static final DeferredBlock<Block> TITANIUM_SHELL = ModRegistries.BLOCKS.register("titanium_shell", () -> new Block(electricMachine()));
    /** Niobium and tin, as in real ones. */
    public static final DeferredBlock<RotatedPillarBlock> FUSION_COIL = ModRegistries.BLOCKS.register("fusion_coil", () -> new RotatedPillarBlock(electricMachine().sound(SoundType.COPPER)));
    public static final DeferredBlock<LaserLensBlock> LASER_LENS = ModRegistries.BLOCKS.register("laser_lens", () -> new LaserLensBlock(electricMachine().noOcclusion()));
    public static final DeferredBlock<WarpGateBlock> WARP_GATE = ModRegistries.BLOCKS.register("warp_gate",
            () -> new WarpGateBlock(electricMachine().lightLevel(state -> state.getValue(WarpGateBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<CoreLaserBlock> CORE_LASER = ModRegistries.BLOCKS.register("core_laser",
            () -> new CoreLaserBlock(electricMachine().lightLevel(state -> state.getValue(CoreLaserBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<SpaceElevatorBlock> SPACE_ELEVATOR = ModRegistries.BLOCKS.register("space_elevator",
            () -> new SpaceElevatorBlock(electricMachine().lightLevel(state -> state.getValue(SpaceElevatorBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<OrbitalDockBlock> ORBITAL_DOCK = ModRegistries.BLOCKS.register("orbital_dock",
            () -> new OrbitalDockBlock(electricMachine().lightLevel(state -> state.getValue(OrbitalDockBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<TerraformerBlock> TERRAFORMER = ModRegistries.BLOCKS.register("terraformer", () -> new TerraformerBlock(electricMachine()));
    public static final DeferredBlock<ExportDepotBlock> EXPORT_DEPOT = ModRegistries.BLOCKS.register("export_depot", () -> new ExportDepotBlock(treatedWood()));
    /** From the first to the last. */
    public static final List<DeferredBlock<TrophyBlock>> TROPHIES = Stream.of("bronze", "gold", "titanium", "niobium", "diamond")
            .map(metal -> ModRegistries.BLOCKS.register(metal + "_trophy", () -> new TrophyBlock(BlockBehaviour.Properties.of().strength(1).sound(SoundType.METAL).noOcclusion()))).toList();
    public static final DeferredBlock<FusionReactorBlock> FUSION_REACTOR = ModRegistries.BLOCKS.register("fusion_reactor",
            () -> new FusionReactorBlock(electricMachine().lightLevel(state -> state.getValue(FusionReactorBlock.LIT) ? 15 : 0)));
    public static final DeferredBlock<BankTerminalBlock> BANK_TERMINAL = ModRegistries.BLOCKS.register("bank_terminal", () -> new BankTerminalBlock(electricMachine()));
    public static final DeferredBlock<BatteryCellBlock> SODIUM_CELL = ModRegistries.BLOCKS.register("sodium_cell", () -> new BatteryCellBlock(BatteryCellBlock.SODIUM, electricMachine()));
    public static final DeferredBlock<BatteryCellBlock> LITHIUM_CELL = ModRegistries.BLOCKS.register("lithium_cell", () -> new BatteryCellBlock(BatteryCellBlock.LITHIUM, electricMachine()));
    public static final DeferredBlock<BatteryCellBlock> NIOBIUM_CELL = ModRegistries.BLOCKS.register("niobium_cell", () -> new BatteryCellBlock(BatteryCellBlock.NIOBIUM, electricMachine()));
    public static final DeferredBlock<PowerPoleBlock> POWER_POLE = ModRegistries.BLOCKS.register("power_pole", () -> new PowerPoleBlock(cable().strength(1.5F).sound(SoundType.STONE)));
    public static final DeferredBlock<GarlandHookBlock> GARLAND_HOOK = ModRegistries.BLOCKS.register("garland_hook", () -> new GarlandHookBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.3F)
            .sound(SoundType.LANTERN).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY).lightLevel(state -> state.getValue(GarlandHookBlock.LIT) ? 12 : 0)));
    public static final DeferredBlock<CableCarStationBlock> CABLE_CAR_STATION = ModRegistries.BLOCKS.register("cable_car_station", () -> new CableCarStationBlock(sheetMetal().noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<CablePylonBlock> CABLE_PYLON = ModRegistries.BLOCKS.register("cable_pylon", () -> new CablePylonBlock(sheetMetal().noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<ZipPostBlock> ZIP_POST = ModRegistries.BLOCKS.register("zip_post", () -> new ZipPostBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<TelegraphPoleBlock> TELEGRAPH_POLE = ModRegistries.BLOCKS.register("telegraph_pole",
            () -> new TelegraphPoleBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<TelegraphBlock> TELEGRAPH = ModRegistries.BLOCKS.register("telegraph",
            () -> new TelegraphBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<LogicPlateBlock> LOGIC_PLATE = ModRegistries.BLOCKS.register("logic_plate",
            () -> new LogicPlateBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.REPEATER)));
    public static final DeferredBlock<DisplayBoardBlock> DISPLAY_BOARD = ModRegistries.BLOCKS.register("display_board",
            () -> new DisplayBoardBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<NoticeBoardBlock> NOTICE_BOARD = ModRegistries.BLOCKS.register("notice_board",
            () -> new NoticeBoardBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<MapBoardBlock> MAP_BOARD = ModRegistries.BLOCKS.register("map_board",
            () -> new MapBoardBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<AlarmBlock> ALARM = ModRegistries.BLOCKS.register("alarm",
            () -> new AlarmBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2).noOcclusion().pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(AlarmBlock.POWERED) ? 9 : 0)));
    public static final DeferredBlock<TowerBellBlock> TOWER_BELL = ModRegistries.BLOCKS.register("tower_bell",
            () -> new TowerBellBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(3, 6).sound(SoundType.ANVIL).requiresCorrectToolForDrops().noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<CuckooClockBlock> CUCKOO_CLOCK = ModRegistries.BLOCKS.register("cuckoo_clock",
            () -> new CuckooClockBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<StationClockBlock> STATION_CLOCK = ModRegistries.BLOCKS.register("station_clock",
            () -> new StationClockBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(2).noOcclusion().pushReaction(PushReaction.DESTROY).lightLevel(state -> 6)));
    public static final DeferredBlock<KeypadBlock> KEYPAD = ModRegistries.BLOCKS.register("keypad",
            () -> new KeypadBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(5, STEEL_DOOR_RESISTANCE).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<VaultDoorBlock> VAULT_DOOR = ModRegistries.BLOCKS.register("vault_door",
            () -> new VaultDoorBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(20, STEEL_DOOR_RESISTANCE).noOcclusion().pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<DoorBlock> STEEL_DOOR = ModRegistries.BLOCKS.register("steel_door",
            () -> new DoorBlock(BlockSetType.IRON, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_DOOR).strength(10, STEEL_DOOR_RESISTANCE)));
    public static final DeferredBlock<TrapDoorBlock> STEEL_TRAPDOOR = ModRegistries.BLOCKS.register("steel_trapdoor",
            () -> new TrapDoorBlock(BlockSetType.IRON, BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_TRAPDOOR).strength(10, STEEL_DOOR_RESISTANCE)));
    public static final DeferredBlock<RadioBlock> RADIO = ModRegistries.BLOCKS.register("radio",
            () -> new RadioBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1).sound(SoundType.WOOD).noOcclusion()));
    // for the looks of a factory
    public static final DeferredBlock<TransparentBlock> COPPER_SCAFFOLDING = ModRegistries.BLOCKS.register("copper_scaffolding",
            () -> new TransparentBlock(sheetMetal().mapColor(MapColor.COLOR_ORANGE).sound(SoundType.COPPER).noOcclusion().isViewBlocking((state, level, pos) -> false).isSuffocating((state, level, pos) -> false)));
    public static final DeferredBlock<SteelBeamBlock> STEEL_BEAM = ModRegistries.BLOCKS.register("steel_beam", () -> new SteelBeamBlock(sheetMetal().noOcclusion()));
    public static final DeferredBlock<CatwalkBlock> CATWALK = ModRegistries.BLOCKS.register("catwalk", () -> new CatwalkBlock(sheetMetal().noOcclusion()));
    public static final DeferredBlock<ShutterBlock> SHUTTER = ModRegistries.BLOCKS.register("roller_shutter",
            () -> new ShutterBlock(sheetMetal().noOcclusion().pushReaction(PushReaction.BLOCK)));
    /** As fast as the road that leads to it. */
    public static final DeferredBlock<DrawbridgeBlock> DRAWBRIDGE = ModRegistries.BLOCKS.register("drawbridge",
            () -> new DrawbridgeBlock(treatedWood().noOcclusion().speedFactor(1.25F).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<IronBarsBlock> CHAIN_LINK_FENCE = ModRegistries.BLOCKS.register("chain_link_fence", () -> new IronBarsBlock(sheetMetal().noOcclusion()));
    public static final DeferredBlock<TransparentBlock> FACTORY_WINDOW = ModRegistries.BLOCKS.register("factory_window",
            () -> new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(1, 3)));
    public static final DeferredBlock<HardenedGlassBlock> HARDENED_GLASS = ModRegistries.BLOCKS.register("hardened_glass",
            () -> new HardenedGlassBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(1, 6)));
    public static final DeferredBlock<TransparentBlock> GREENHOUSE_GLASS = ModRegistries.BLOCKS.register("greenhouse_glass",
            () -> new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS).strength(0.5F, 3)));
    /** To go through a wall of glass. */
    public static final DeferredBlock<FluidPipeBlock> GLASS_FLUID_PIPE = ModRegistries.BLOCKS.register("fluid_pipe_in_glass", () -> PipeShapeBlock.inGlass(new FluidPipeBlock(pipe())));
    public static final DeferredBlock<ItemPipeBlock> GLASS_ITEM_PIPE = ModRegistries.BLOCKS.register("item_pipe_in_glass", () -> PipeShapeBlock.inGlass(new ItemPipeBlock(PipeMaterial.BRONZE, pipe())));
    public static final DeferredBlock<CableBlock> GLASS_CABLE = ModRegistries.BLOCKS.register("cable_in_glass", () -> PipeShapeBlock.inGlass(new CableBlock(true, cable().strength(0.5F).sound(SoundType.GLASS))));
    public static final DeferredBlock<Block> HAZARD_BLOCK = ModRegistries.BLOCKS.register("hazard_block", () -> new Block(sheetMetal().mapColor(MapColor.COLOR_YELLOW)));
    /** A block, its stairs and its slab. */
    public static final List<Cut> SHEETS = Stream.of("checker_plate", "corrugated_iron", "rusty_corrugated_iron").map(ModBlocks::cut).toList();

    /** Stairs, slabs and walls of our stones, as strong as those are. */
    public static final Masonry BRONZE_CASINGS = masonry(BRONZE_CASING);
    public static final List<Masonry> MASONRY = Stream.concat(Stream.of(ADOBE_BRICKS, KILN_BRICKS, FIRE_BRICKS, MOON_STONE, MOON_BRICKS, MARS_STONE, MARS_BRICKS, ASTEROID_STONE, REINFORCED_STONE).map(ModBlocks::masonry), Stream.of(BRONZE_CASINGS)).toList();

    public record Masonry(DeferredBlock<Block> block, DeferredBlock<StairBlock> stairs, DeferredBlock<SlabBlock> slab, DeferredBlock<WallBlock> wall) {}

    private static Masonry masonry(DeferredBlock<Block> block) {
        String path = block.getId().getPath(), name = path.endsWith("bricks") ? path.substring(0, path.length() - 1) : path;
        return new Masonry(block, ModRegistries.BLOCKS.register(name + "_stairs", () -> new StairBlock(block.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(block.get()))),
                ModRegistries.BLOCKS.register(name + "_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(block.get()))),
                ModRegistries.BLOCKS.register(name + "_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(block.get()).forceSolidOn())));
    }

    public record Cut(DeferredBlock<Block> block, DeferredBlock<StairBlock> stairs, DeferredBlock<SlabBlock> slab) {}

    private static Cut cut(String name) {
        DeferredBlock<Block> block = ModRegistries.BLOCKS.register(name, () -> new Block(sheetMetal()));
        return new Cut(block, ModRegistries.BLOCKS.register(name + "_stairs", () -> new StairBlock(block.get().defaultBlockState(), sheetMetal())),
                ModRegistries.BLOCKS.register(name + "_slab", () -> new SlabBlock(sheetMetal())));
    }

    private static BlockBehaviour.Properties marsStone(float hardness) {
        return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_ORANGE).strength(hardness, 6).requiresCorrectToolForDrops().sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties sheetMetal() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2, 6).sound(SoundType.METAL).requiresCorrectToolForDrops();
    }

    public static final DeferredBlock<CoffeeBlock> COFFEE_PLANT = ModRegistries.BLOCKS.register("coffee_plant", () -> new CoffeeBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)));
    public static final DeferredBlock<TeaBushBlock> TEA_BUSH = ModRegistries.BLOCKS.register("tea_bush", () -> new TeaBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)));
    public static final DeferredBlock<TremorFernBlock> TREMOR_FERN = ModRegistries.BLOCKS.register("tremor_fern",
            () -> new TremorFernBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<GlowcapBlock> GLOWCAP = ModRegistries.BLOCKS.register("glowcap", () -> new GlowcapBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BROWN_MUSHROOM).lightLevel(state -> 8)));
    public static final Map<Timber, Timber.Parts> TIMBER = Maps.immutableEnumMap(Maps.toMap(List.of(Timber.values()), Timber::register));
    public static final Map<ParquetPattern, DeferredBlock<TwoWoodsBlock>> PARQUET = Maps.immutableEnumMap(Maps.toMap(List.of(ParquetPattern.values()),
            pattern -> ModRegistries.BLOCKS.register(pattern.id(), () -> new TwoWoodsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS), 1, 2))));
    public static final DeferredBlock<ChairBlock> CHAIR = ModRegistries.BLOCKS.register("chair", () -> new ChairBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1).noOcclusion()));
    public static final DeferredBlock<TableBlock> TABLE = ModRegistries.BLOCKS.register("table", () -> new TableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).strength(1).noOcclusion()));
    public static final DeferredBlock<CupboardBlock> CUPBOARD = ModRegistries.BLOCKS.register("cupboard", () -> new CupboardBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));
    public static final DeferredBlock<KegBlock> KEG = ModRegistries.BLOCKS.register("keg", () -> new KegBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).noOcclusion()));
    /** What stands on a table. */
    public static final DeferredBlock<LaidTableBlock> LAID_TABLE = ModRegistries.BLOCKS.register("laid_table",
            () -> new LaidTableBlock(BlockBehaviour.Properties.of().instabreak().noCollission().noOcclusion().noLootTable().sound(SoundType.WOOD).pushReaction(PushReaction.DESTROY)));
    /** Everything that the woodworking bench makes, in the order of its buttons. */
    public static final List<DeferredBlock<? extends TwoWoodsBlock>> WOODWORK = Stream.<DeferredBlock<? extends TwoWoodsBlock>>concat(PARQUET.values().stream(), Stream.of(CHAIR, TABLE, CUPBOARD)).toList();
    public static final DeferredBlock<ThereminBlock> THEREMIN = ModRegistries.BLOCKS.register("theremin", () -> new ThereminBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.NOTE_BLOCK).noOcclusion()));
    public static final DeferredBlock<HourglassBlock> HOURGLASS = ModRegistries.BLOCKS.register("hourglass",
            () -> new HourglassBlock(BlockBehaviour.Properties.of().strength(0.8F).sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<WindChimesBlock> WIND_CHIMES = ModRegistries.BLOCKS.register("wind_chimes",
            () -> new WindChimesBlock(BlockBehaviour.Properties.of().strength(0.5F).sound(SoundType.CHAIN).noOcclusion().noCollission().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<LavaLampBlock> LAVA_LAMP = ModRegistries.BLOCKS.register("lava_lamp", () -> new LavaLampBlock(BlockBehaviour.Properties.of().mapColor(state -> state.getValue(DyedBlock.COLOUR).getMapColor()).strength(0.5F).sound(SoundType.GLASS)
            .noOcclusion().lightLevel(state -> state.getValue(TableLampBlock.LIT) ? 9 : 0).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<RopeBridgeBlock> ROPE_BRIDGE = ModRegistries.BLOCKS.register("rope_bridge",
            () -> new RopeBridgeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5F).sound(SoundType.WOOD).noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<ScarecrowBlock> SCARECROW = ModRegistries.BLOCKS.register("scarecrow", () -> new ScarecrowBlock(BlockBehaviour.Properties.of().mapColor(state -> state.getValue(DyedBlock.COLOUR).getMapColor()).strength(0.8F).sound(SoundType.GRASS)
            .noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<ChandelierBlock> CHANDELIER = ModRegistries.BLOCKS.register("chandelier", () -> new ChandelierBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.8F).sound(SoundType.CHAIN)
            .noOcclusion().lightLevel(state -> state.getValue(TableLampBlock.LIT) ? 15 : 0).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<TableLampBlock> TABLE_LAMP = ModRegistries.BLOCKS.register("table_lamp", () -> new TableLampBlock(BlockBehaviour.Properties.of().mapColor(state -> state.getValue(DyedBlock.COLOUR).getMapColor()).strength(0.5F).sound(SoundType.WOOD)
            .noOcclusion().lightLevel(state -> state.getValue(TableLampBlock.LIT) ? 14 : 0).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<PresentBlock> PRESENT = ModRegistries.BLOCKS.register("present", () -> new PresentBlock(BlockBehaviour.Properties.of().mapColor(state -> state.getValue(DyedBlock.COLOUR).getMapColor()).strength(0.2F).sound(SoundType.WOOL).noOcclusion().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<CurtainBlock> CURTAIN = ModRegistries.BLOCKS.register("curtain", () -> new CurtainBlock(BlockBehaviour.Properties.of().mapColor(state -> state.getValue(DyedBlock.COLOUR).getMapColor()).strength(0.4F).sound(SoundType.WOOL)
            .noOcclusion().ignitedByLava().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<WoodworkingBenchBlock> WOODWORKING_BENCH = ModRegistries.BLOCKS.register("woodworking_bench",
            () -> new WoodworkingBenchBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)));
    public static final DeferredBlock<StorageCableBlock> STORAGE_CABLE = ModRegistries.BLOCKS.register("storage_cable", () -> new StorageCableBlock(cable().sound(SoundType.COPPER)));
    public static final DeferredBlock<StorageInterfaceBlock> STORAGE_INTERFACE = ModRegistries.BLOCKS.register("storage_interface", () -> new StorageInterfaceBlock(treatedWood()));
    /** With all that is in it, so nothing may blow it up. */
    public static final DeferredBlock<QuantumStorageBlock> QUANTUM_STORAGE = ModRegistries.BLOCKS.register("quantum_storage",
            () -> new QuantumStorageBlock(electricMachine().explosionResistance(1200).lightLevel(state -> state.getValue(QuantumStorageBlock.LIT) ? 7 : 0)));
    public static final DeferredBlock<Block> STORAGE_UNIT = ModRegistries.BLOCKS.register("storage_unit", () -> new Block(electricMachine().lightLevel(state -> 5)));
    public static final DeferredBlock<PortBlock> CRAFTING_PORT = ModRegistries.BLOCKS.register("crafting_port", () -> new PortBlock(CraftingPortBlockEntity::new, electricMachine()));
    public static final DeferredBlock<PortBlock> EXPORT_PORT = ModRegistries.BLOCKS.register("export_port", () -> new PortBlock(ExportPortBlockEntity::new, electricMachine()));
    public static final DeferredBlock<StoreDeskBlock> STORE_DESK = ModRegistries.BLOCKS.register("store_desk", () -> new StoreDeskBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE)));
    public static final DeferredBlock<LeavesBlock> MAPLE_LEAVES = ModRegistries.BLOCKS.register("maple_leaves", () -> new LeavesBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES).mapColor(MapColor.COLOR_ORANGE)));
    private static final TreeGrower MAPLE = new TreeGrower(RTTC.MODID + "_maple", Optional.empty(), Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, RTTC.id("maple_tree"))), Optional.empty());
    public static final DeferredBlock<SaplingBlock> MAPLE_SAPLING = ModRegistries.BLOCKS.register("maple_sapling", () -> new SaplingBlock(MAPLE, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));
    public static final DeferredBlock<TreeTapBlock> TREE_TAP = ModRegistries.BLOCKS.register("tree_tap", () -> new TreeTapBlock(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(0.5F).sound(SoundType.LANTERN).noOcclusion().randomTicks().pushReaction(PushReaction.DESTROY)));
    public static final Map<Fruit, DeferredBlock<FruitLeavesBlock>> FRUIT_LEAVES = perFruit("leaves", fruit -> new FruitLeavesBlock(fruit, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LEAVES)));
    public static final Map<Fruit, DeferredBlock<SaplingBlock>> FRUIT_SAPLINGS = perFruit("sapling", fruit -> new SaplingBlock(fruit.grower, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SAPLING)));

    private static <B extends Block> Map<Fruit, DeferredBlock<B>> perFruit(String name, Function<Fruit, B> block) {
        Map<Fruit, DeferredBlock<B>> blocks = new EnumMap<>(Fruit.class);
        for (Fruit fruit : Fruit.values()) {
            blocks.put(fruit, ModRegistries.BLOCKS.register(fruit.id + "_" + name, () -> block.apply(fruit)));
        }
        return blocks;
    }

    public static final DeferredBlock<SeedCropBlock> MAIZE = ModRegistries.BLOCKS.register("maize",
            () -> new SeedCropBlock(() -> ModItems.MAIZE.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)));
    public static final DeferredBlock<SeedCropBlock> FLAX = ModRegistries.BLOCKS.register("flax",
            () -> new SeedCropBlock(() -> ModItems.FLAX_SEEDS.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)));
    /** The seeds are the harvest: full of oil. */
    public static final DeferredBlock<SeedCropBlock> RAPESEED = ModRegistries.BLOCKS.register("rapeseed",
            () -> new SeedCropBlock(() -> ModItems.RAPESEED.get(), BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)));
    /** Each has a rule of its own, and is its own seed. */
    public static final DeferredBlock<OddCropBlock> FIRE_PEPPER = oddCrop("fire_pepper", OddCropBlock.Need.LAVA, () -> ModItems.FIRE_PEPPER.get());
    public static final DeferredBlock<OddCropBlock> MOONBELL = oddCrop("moonbell", OddCropBlock.Need.NIGHT, () -> ModItems.MOONBELL.get());
    public static final DeferredBlock<OddCropBlock> SLIME_BULB = oddCrop("slime_bulb", OddCropBlock.Need.DARK, () -> ModItems.SLIME_BULB.get());
    public static final DeferredBlock<OddCropBlock> MARS_POTATO = oddCrop("mars_potato", OddCropBlock.Need.MARS_DUST, () -> ModItems.MARS_POTATO.get());
    public static final List<DeferredBlock<OddCropBlock>> ODD_CROPS = List.of(FIRE_PEPPER, MOONBELL, SLIME_BULB, MARS_POTATO);

    private static DeferredBlock<OddCropBlock> oddCrop(String name, OddCropBlock.Need need, Supplier<ItemLike> seed) {
        return ModRegistries.BLOCKS.register(name, () -> new OddCropBlock(need, seed, BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)
                .lightLevel(state -> need == OddCropBlock.Need.NIGHT && state.getValue(CropBlock.AGE) == CropBlock.MAX_AGE ? 7 : 0)));
    }

    /** Two halves: under water, and above it what you harvest. */
    public static final DeferredBlock<RiceBlock> RICE = ModRegistries.BLOCKS.register("rice",
            () -> new RiceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).sound(SoundType.WET_GRASS)));
    public static final DeferredBlock<RiceEarsBlock> RICE_EARS = ModRegistries.BLOCKS.register("rice_ears",
            () -> new RiceEarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT)));

    public static final Map<ChestMetal, DeferredBlock<MetalChestBlock>> METAL_CHESTS = metalChests();
    public static final Map<TankMaterial, DeferredBlock<TankBlock>> TANKS = tanks();
    public static final Map<CrateMaterial, DeferredBlock<CrateBlock>> CRATES = crates();

    private static Map<PipeMaterial, DeferredBlock<ItemPipeBlock>> itemPipes() {
        Map<PipeMaterial, DeferredBlock<ItemPipeBlock>> pipes = new EnumMap<>(PipeMaterial.class);
        for (PipeMaterial material : PipeMaterial.values()) {
            pipes.put(material, ModRegistries.BLOCKS.register(material.id, () -> switch (material) {
                case IRON -> new OneWayPipeBlock(pipe());
                case DIAMOND -> new SortingPipeBlock(pipe());
                case WOOD -> new ExtractorPipeBlock(pipe());
                default -> new ItemPipeBlock(material, pipe());
            }));
        }
        return pipes;
    }

    private static BlockBehaviour.Properties pipe() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.5F).sound(SoundType.GLASS).noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    /** One block for each colour, such as red_ and the name. */
    private static <B extends Block> Map<DyeColor, DeferredBlock<B>> inAllColours(String name, Function<DyeColor, B> block) {
        Map<DyeColor, DeferredBlock<B>> blocks = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            blocks.put(color, ModRegistries.BLOCKS.register(color.getName() + "_" + name, () -> block.apply(color)));
        }
        return blocks;
    }

    private static BlockBehaviour.Properties cable() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(0.3F).noOcclusion().pushReaction(PushReaction.BLOCK);
    }

    /** Nobody breaks out of a pocket room. */
    private static BlockBehaviour.Properties pocketWall() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(-1, 3_600_000).sound(SoundType.STONE).lightLevel(state -> 14).noLootTable().isValidSpawn(Blocks::never).pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties electricMachine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F).sound(SoundType.METAL).pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties light() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).strength(-1, 3_600_000).noLootTable().noOcclusion().sound(SoundType.GLASS).pushReaction(PushReaction.BLOCK).lightLevel(state -> 7)
                .isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false).isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false);
    }

    private static BlockBehaviour.Properties asphalt() {
        return BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.COLOR_BLACK).speedFactor(1.25F);
    }

    private static BlockBehaviour.Properties treatedWood() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN).strength(2.5F, 6.0F).sound(SoundType.WOOD).instrument(NoteBlockInstrument.BASS);
    }

    private static BlockBehaviour.Properties steamMachine() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).sound(SoundType.METAL).pushReaction(PushReaction.BLOCK);
    }

    private static BlockBehaviour.Properties arm() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.5F).sound(SoundType.STONE);
    }

    private static Map<CrateMaterial, DeferredBlock<CrateBlock>> crates() {
        Map<CrateMaterial, DeferredBlock<CrateBlock>> crates = new EnumMap<>(CrateMaterial.class);
        for (CrateMaterial material : CrateMaterial.values()) {
            crates.put(material, ModRegistries.BLOCKS.register(material.prefix + "_crate",
                    () -> new CrateBlock(material, BlockBehaviour.Properties.of().mapColor(material.color).strength(2.5F, 6).sound(SoundType.WOOD))));
        }
        return crates;
    }

    private static Map<TankMaterial, DeferredBlock<TankBlock>> tanks() {
        Map<TankMaterial, DeferredBlock<TankBlock>> tanks = new EnumMap<>(TankMaterial.class);
        for (TankMaterial material : TankMaterial.values()) {
            tanks.put(material, ModRegistries.BLOCKS.register(material.prefix + "_tank", () -> new TankBlock(material,
                    BlockBehaviour.Properties.of().mapColor(material.color).strength(0.8F, 3.0F).sound(SoundType.GLASS).noOcclusion()
                            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false)
                            .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false))));
        }
        return tanks;
    }

    private static Map<ChestMetal, DeferredBlock<MetalChestBlock>> metalChests() {
        Map<ChestMetal, DeferredBlock<MetalChestBlock>> chests = new EnumMap<>(ChestMetal.class);
        for (ChestMetal metal : ChestMetal.values()) {
            chests.put(metal, ModRegistries.BLOCKS.register(metal.id(), () -> new MetalChestBlock(metal,
                    BlockBehaviour.Properties.of().mapColor(metal.color).strength(3.0F, 6.0F).sound(SoundType.METAL))));
        }
        return chests;
    }

    private static <B extends Block> Map<KineticMaterial, DeferredBlock<B>> perMaterial(String part, Function<KineticMaterial, B> block) {
        Map<KineticMaterial, DeferredBlock<B>> blocks = new EnumMap<>(KineticMaterial.class);
        for (KineticMaterial material : KineticMaterial.values()) {
            blocks.put(material, ModRegistries.BLOCKS.register(material.prefix + "_" + part, () -> block.apply(material)));
        }
        return blocks;
    }

    private ModBlocks() {}

    static void init() {}
}
