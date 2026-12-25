package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.road.Forklift;
import io.github.nishiki001.rttc.content.collider.BlackHole;
import io.github.nishiki001.rttc.content.rail.SnowPlough;
import io.github.nishiki001.rttc.content.rail.Handcar;
import io.github.nishiki001.rttc.content.road.Bicycle;
import io.github.nishiki001.rttc.content.road.Walker;
import io.github.nishiki001.rttc.content.road.Excavator;
import io.github.nishiki001.rttc.content.carousel.CarouselSeat;
import io.github.nishiki001.rttc.content.slide.SlideRide;
import io.github.nishiki001.rttc.content.road.Biplane;
import io.github.nishiki001.rttc.content.balloon.Airship;
import io.github.nishiki001.rttc.content.balloon.GasBalloon;
import io.github.nishiki001.rttc.content.balloon.HotAirBalloon;
import io.github.nishiki001.rttc.content.balloon.Kite;
import io.github.nishiki001.rttc.content.boat.Steamboat;
import io.github.nishiki001.rttc.content.cablecar.CableCar;
import io.github.nishiki001.rttc.content.comfort.SofaSeat;
import io.github.nishiki001.rttc.content.swing.SwingSeat;
import io.github.nishiki001.rttc.content.flare.Flare;
import io.github.nishiki001.rttc.content.games.BalsaGlider;
import io.github.nishiki001.rttc.content.games.BowlingBall;
import io.github.nishiki001.rttc.content.games.Dart;
import io.github.nishiki001.rttc.content.games.GolfBall;
import io.github.nishiki001.rttc.content.grapple.GrappleHook;
import io.github.nishiki001.rttc.content.lift.LiftCage;
import io.github.nishiki001.rttc.content.mischief.Dynamite;
import io.github.nishiki001.rttc.content.mischief.NukeBlast;
import io.github.nishiki001.rttc.content.mischief.PrimedCharge;
import io.github.nishiki001.rttc.content.moon.RocketSeat;
import io.github.nishiki001.rttc.content.party.BumperCar;
import io.github.nishiki001.rttc.content.rail.DieselLocomotive;
import io.github.nishiki001.rttc.content.rail.DiningCar;
import io.github.nishiki001.rttc.content.rail.PassengerCarriage;
import io.github.nishiki001.rttc.content.rail.SteamLocomotive;
import io.github.nishiki001.rttc.content.rail.TankCart;
import io.github.nishiki001.rttc.content.rail.TunnelBore;
import io.github.nishiki001.rttc.content.road.Bulldozer;
import io.github.nishiki001.rttc.content.road.Caravan;
import io.github.nishiki001.rttc.content.road.FireEngine;
import io.github.nishiki001.rttc.content.road.Helicopter;
import io.github.nishiki001.rttc.content.road.Hovercraft;
import io.github.nishiki001.rttc.content.road.MonsterTruck;
import io.github.nishiki001.rttc.content.road.Motorbike;
import io.github.nishiki001.rttc.content.road.Mower;
import io.github.nishiki001.rttc.content.road.RoadCar;
import io.github.nishiki001.rttc.content.road.Tractor;
import io.github.nishiki001.rttc.content.road.Trailer;
import io.github.nishiki001.rttc.content.road.WreckingCrane;
import io.github.nishiki001.rttc.content.satellite.SatelliteBeam;
import io.github.nishiki001.rttc.content.satellite.SatelliteRocket;
import io.github.nishiki001.rttc.content.saucer.Saucer;
import io.github.nishiki001.rttc.content.snow.Sledge;
import io.github.nishiki001.rttc.content.tube.TubeRide;
import io.github.nishiki001.rttc.content.volcano.LavaBomb;
import io.github.nishiki001.rttc.content.weather.WeatherRocket;
import io.github.nishiki001.rttc.content.zipline.ZipSeat;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModEntities {
    public static final DeferredHolder<EntityType<?>, EntityType<LiftCage>> LIFT_CAGE = ModRegistries.ENTITY_TYPES.register("lift_cage",
            () -> EntityType.Builder.<LiftCage>of(LiftCage::new, MobCategory.MISC).sized(0.95F, LiftCage.HEIGHT).noSummon().fireImmune()
                    .clientTrackingRange(10).updateInterval(1).build("lift_cage"));

    public static final DeferredHolder<EntityType<?>, EntityType<SteamLocomotive>> LOCOMOTIVE = ModRegistries.ENTITY_TYPES.register("locomotive",
            () -> EntityType.Builder.<SteamLocomotive>of(SteamLocomotive::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("locomotive"));

    public static final DeferredHolder<EntityType<?>, EntityType<DieselLocomotive>> DIESEL_LOCOMOTIVE = ModRegistries.ENTITY_TYPES.register("diesel_locomotive",
            () -> EntityType.Builder.<DieselLocomotive>of(DieselLocomotive::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("diesel_locomotive"));

    public static final DeferredHolder<EntityType<?>, EntityType<Handcar>> HANDCAR = ModRegistries.ENTITY_TYPES.register("handcar",
            () -> EntityType.Builder.<Handcar>of(Handcar::new, MobCategory.MISC).sized(0.98F, 0.9F).clientTrackingRange(8).build("handcar"));
    public static final DeferredHolder<EntityType<?>, EntityType<SnowPlough>> SNOW_PLOUGH = ModRegistries.ENTITY_TYPES.register("snow_plough",
            () -> EntityType.Builder.<SnowPlough>of(SnowPlough::new, MobCategory.MISC).sized(0.98F, 0.9F).clientTrackingRange(8).build("snow_plough"));
    public static final DeferredHolder<EntityType<?>, EntityType<PassengerCarriage>> PASSENGER_CARRIAGE = ModRegistries.ENTITY_TYPES.register("passenger_carriage",
            () -> EntityType.Builder.<PassengerCarriage>of(PassengerCarriage::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("passenger_carriage"));
    public static final DeferredHolder<EntityType<?>, EntityType<DiningCar>> DINING_CAR = ModRegistries.ENTITY_TYPES.register("dining_car",
            () -> EntityType.Builder.<DiningCar>of(DiningCar::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("dining_car"));
    public static final DeferredHolder<EntityType<?>, EntityType<TankCart>> TANK_CART = ModRegistries.ENTITY_TYPES.register("tank_cart",
            () -> EntityType.Builder.<TankCart>of(TankCart::new, MobCategory.MISC).sized(0.98F, 0.7F).clientTrackingRange(8).build("tank_cart"));

    public static final DeferredHolder<EntityType<?>, EntityType<TunnelBore>> TUNNEL_BORE = ModRegistries.ENTITY_TYPES.register("tunnel_bore",
            () -> EntityType.Builder.<TunnelBore>of(TunnelBore::new, MobCategory.MISC).sized(0.98F, 1.2F).clientTrackingRange(8).build("tunnel_bore"));

    public static final DeferredHolder<EntityType<?>, EntityType<Kite>> KITE = ModRegistries.ENTITY_TYPES.register("kite",
            () -> EntityType.Builder.<Kite>of(Kite::new, MobCategory.MISC).sized(Kite.SIZE, Kite.SIZE).noSave().noSummon().fireImmune().clientTrackingRange(6).updateInterval(1).build("kite"));
    public static final DeferredHolder<EntityType<?>, EntityType<GasBalloon>> BALLOON = ModRegistries.ENTITY_TYPES.register("balloon",
            () -> EntityType.Builder.<GasBalloon>of(GasBalloon::new, MobCategory.MISC).sized(GasBalloon.WIDTH, GasBalloon.HEIGHT).clientTrackingRange(6).updateInterval(1).build("balloon"));
    public static final DeferredHolder<EntityType<?>, EntityType<Airship>> AIRSHIP = ModRegistries.ENTITY_TYPES.register("airship",
            () -> EntityType.Builder.<Airship>of(Airship::new, MobCategory.MISC).sized(Airship.WIDTH, Airship.HEIGHT).clientTrackingRange(12).build("airship"));
    public static final DeferredHolder<EntityType<?>, EntityType<HotAirBalloon>> HOT_AIR_BALLOON = ModRegistries.ENTITY_TYPES.register("hot_air_balloon",
            () -> EntityType.Builder.<HotAirBalloon>of(HotAirBalloon::new, MobCategory.MISC).sized(HotAirBalloon.WIDTH, HotAirBalloon.HEIGHT).clientTrackingRange(10).build("hot_air_balloon"));

    public static final DeferredHolder<EntityType<?>, EntityType<Bicycle>> BICYCLE = ModRegistries.ENTITY_TYPES.register("bicycle",
            () -> EntityType.Builder.<Bicycle>of(Bicycle::new, MobCategory.MISC).sized(Bicycle.WIDTH, Bicycle.HEIGHT).clientTrackingRange(10).build("bicycle"));
    public static final DeferredHolder<EntityType<?>, EntityType<RoadCar>> ROAD_CAR = ModRegistries.ENTITY_TYPES.register("road_car",
            () -> EntityType.Builder.<RoadCar>of(RoadCar::new, MobCategory.MISC).sized(RoadCar.WIDTH, RoadCar.HEIGHT).clientTrackingRange(10).build("road_car"));
    public static final DeferredHolder<EntityType<?>, EntityType<Bulldozer>> BULLDOZER = ModRegistries.ENTITY_TYPES.register("bulldozer",
            () -> EntityType.Builder.<Bulldozer>of(Bulldozer::new, MobCategory.MISC).sized(Bulldozer.WIDTH, Bulldozer.HEIGHT).clientTrackingRange(10).build("bulldozer"));
    public static final DeferredHolder<EntityType<?>, EntityType<Excavator>> EXCAVATOR = ModRegistries.ENTITY_TYPES.register("excavator",
            () -> EntityType.Builder.<Excavator>of(Excavator::new, MobCategory.MISC).sized(Excavator.WIDTH, Excavator.HEIGHT).clientTrackingRange(12).build("excavator"));
    public static final DeferredHolder<EntityType<?>, EntityType<Walker>> WALKER = ModRegistries.ENTITY_TYPES.register("walker",
            () -> EntityType.Builder.<Walker>of(Walker::new, MobCategory.MISC).sized(Walker.WIDTH, Walker.HEIGHT).clientTrackingRange(10).build("walker"));
    public static final DeferredHolder<EntityType<?>, EntityType<Helicopter>> HELICOPTER = ModRegistries.ENTITY_TYPES.register("helicopter",
            () -> EntityType.Builder.<Helicopter>of(Helicopter::new, MobCategory.MISC).sized(Helicopter.WIDTH, Helicopter.HEIGHT).clientTrackingRange(12).build("helicopter"));
    public static final DeferredHolder<EntityType<?>, EntityType<FireEngine>> FIRE_ENGINE = ModRegistries.ENTITY_TYPES.register("fire_engine",
            () -> EntityType.Builder.<FireEngine>of(FireEngine::new, MobCategory.MISC).sized(FireEngine.WIDTH, FireEngine.HEIGHT).clientTrackingRange(10).build("fire_engine"));
    public static final DeferredHolder<EntityType<?>, EntityType<MonsterTruck>> MONSTER_TRUCK = ModRegistries.ENTITY_TYPES.register("monster_truck",
            () -> EntityType.Builder.<MonsterTruck>of(MonsterTruck::new, MobCategory.MISC).sized(MonsterTruck.WIDTH, MonsterTruck.HEIGHT).clientTrackingRange(10).build("monster_truck"));
    public static final DeferredHolder<EntityType<?>, EntityType<Motorbike>> MOTORBIKE = ModRegistries.ENTITY_TYPES.register("motorbike",
            () -> EntityType.Builder.<Motorbike>of(Motorbike::new, MobCategory.MISC).sized(Motorbike.WIDTH, Motorbike.HEIGHT).clientTrackingRange(10).build("motorbike"));
    public static final DeferredHolder<EntityType<?>, EntityType<Tractor>> TRACTOR = ModRegistries.ENTITY_TYPES.register("tractor",
            () -> EntityType.Builder.<Tractor>of(Tractor::new, MobCategory.MISC).sized(Tractor.WIDTH, Tractor.HEIGHT).clientTrackingRange(10).build("tractor"));
    public static final DeferredHolder<EntityType<?>, EntityType<WreckingCrane>> WRECKING_CRANE = ModRegistries.ENTITY_TYPES.register("wrecking_crane",
            () -> EntityType.Builder.<WreckingCrane>of(WreckingCrane::new, MobCategory.MISC).sized(WreckingCrane.WIDTH, WreckingCrane.HEIGHT).clientTrackingRange(12).build("wrecking_crane"));
    public static final DeferredHolder<EntityType<?>, EntityType<Biplane>> BIPLANE = ModRegistries.ENTITY_TYPES.register("biplane",
            () -> EntityType.Builder.<Biplane>of(Biplane::new, MobCategory.MISC).sized(Biplane.WIDTH, Biplane.HEIGHT).clientTrackingRange(12).build("biplane"));
    public static final DeferredHolder<EntityType<?>, EntityType<Hovercraft>> HOVERCRAFT = ModRegistries.ENTITY_TYPES.register("hovercraft",
            () -> EntityType.Builder.<Hovercraft>of(Hovercraft::new, MobCategory.MISC).sized(Hovercraft.WIDTH, Hovercraft.HEIGHT).clientTrackingRange(10).build("hovercraft"));
    public static final DeferredHolder<EntityType<?>, EntityType<Forklift>> FORKLIFT = ModRegistries.ENTITY_TYPES.register("forklift",
            () -> EntityType.Builder.<Forklift>of(Forklift::new, MobCategory.MISC).sized(Forklift.WIDTH, Forklift.HEIGHT).clientTrackingRange(10).build("forklift"));
    public static final DeferredHolder<EntityType<?>, EntityType<Mower>> MOWER = ModRegistries.ENTITY_TYPES.register("mower",
            () -> EntityType.Builder.<Mower>of(Mower::new, MobCategory.MISC).sized(Mower.WIDTH, Mower.HEIGHT).clientTrackingRange(10).build("mower"));
    public static final DeferredHolder<EntityType<?>, EntityType<Caravan>> CARAVAN = ModRegistries.ENTITY_TYPES.register("caravan",
            () -> EntityType.Builder.<Caravan>of(Caravan::new, MobCategory.MISC).sized(Caravan.WIDTH, Caravan.HEIGHT).clientTrackingRange(10).build("caravan"));
    public static final DeferredHolder<EntityType<?>, EntityType<Trailer>> TRAILER = ModRegistries.ENTITY_TYPES.register("trailer",
            () -> EntityType.Builder.<Trailer>of(Trailer::new, MobCategory.MISC).sized(Trailer.WIDTH, Trailer.HEIGHT).clientTrackingRange(10).build("trailer"));
    public static final DeferredHolder<EntityType<?>, EntityType<Sledge>> SLEDGE = ModRegistries.ENTITY_TYPES.register("sledge",
            () -> EntityType.Builder.<Sledge>of(Sledge::new, MobCategory.MISC).sized(Sledge.WIDTH, Sledge.HEIGHT).clientTrackingRange(10).build("sledge"));
    public static final DeferredHolder<EntityType<?>, EntityType<BumperCar>> BUMPER_CAR = ModRegistries.ENTITY_TYPES.register("bumper_car",
            () -> EntityType.Builder.<BumperCar>of(BumperCar::new, MobCategory.MISC).sized(BumperCar.WIDTH, BumperCar.HEIGHT).clientTrackingRange(10).build("bumper_car"));

    public static final DeferredHolder<EntityType<?>, EntityType<Steamboat>> STEAMBOAT = ModRegistries.ENTITY_TYPES.register("steamboat",
            () -> EntityType.Builder.<Steamboat>of(Steamboat::new, MobCategory.MISC).sized(Steamboat.WIDTH, Steamboat.HEIGHT).clientTrackingRange(10).build("steamboat"));

    public static final DeferredHolder<EntityType<?>, EntityType<BlackHole>> BLACK_HOLE = ModRegistries.ENTITY_TYPES.register("black_hole",
            () -> EntityType.Builder.<BlackHole>of(BlackHole::new, MobCategory.MISC).sized(0.25F, 0.25F).fireImmune().clientTrackingRange(8).updateInterval(5).build("black_hole"));
    public static final DeferredHolder<EntityType<?>, EntityType<SatelliteRocket>> SATELLITE_ROCKET = ModRegistries.ENTITY_TYPES.register("satellite_rocket",
            () -> EntityType.Builder.<SatelliteRocket>of(SatelliteRocket::new, MobCategory.MISC).sized(0.25F, 0.25F).fireImmune().clientTrackingRange(10).updateInterval(5).build("satellite_rocket"));
    public static final DeferredHolder<EntityType<?>, EntityType<SatelliteBeam>> SATELLITE_BEAM = ModRegistries.ENTITY_TYPES.register("satellite_beam",
            () -> EntityType.Builder.<SatelliteBeam>of(SatelliteBeam::new, MobCategory.MISC).sized(0.5F, 0.5F).noSave().noSummon().fireImmune().clientTrackingRange(32).updateInterval(20).build("satellite_beam"));
    public static final DeferredHolder<EntityType<?>, EntityType<Saucer>> SAUCER = ModRegistries.ENTITY_TYPES.register("saucer",
            () -> EntityType.Builder.<Saucer>of(Saucer::new, MobCategory.MISC).sized(Saucer.WIDTH, Saucer.HEIGHT).fireImmune().clientTrackingRange(16).updateInterval(20).build("saucer"));
    public static final DeferredHolder<EntityType<?>, EntityType<LavaBomb>> LAVA_BOMB = ModRegistries.ENTITY_TYPES.register("lava_bomb",
            () -> EntityType.Builder.<LavaBomb>of(LavaBomb::new, MobCategory.MISC).sized(0.8F, 0.8F).fireImmune().noSave().noSummon().clientTrackingRange(10).updateInterval(10).build("lava_bomb"));
    public static final DeferredHolder<EntityType<?>, EntityType<WeatherRocket>> WEATHER_ROCKET = ModRegistries.ENTITY_TYPES.register("weather_rocket",
            () -> EntityType.Builder.<WeatherRocket>of(WeatherRocket::new, MobCategory.MISC).sized(0.25F, 0.25F).fireImmune().clientTrackingRange(10).updateInterval(5).build("weather_rocket"));

    public static final DeferredHolder<EntityType<?>, EntityType<TubeRide>> TUBE_RIDE = ModRegistries.ENTITY_TYPES.register("tube_ride",
            () -> EntityType.Builder.<TubeRide>of(TubeRide::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().fireImmune().clientTrackingRange(10).updateInterval(1).build("tube_ride"));

    public static final DeferredHolder<EntityType<?>, EntityType<RocketSeat>> ROCKET_SEAT = ModRegistries.ENTITY_TYPES.register("rocket_seat",
            () -> EntityType.Builder.<RocketSeat>of(RocketSeat::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().fireImmune().clientTrackingRange(10).updateInterval(1).build("rocket_seat"));
    public static final DeferredHolder<EntityType<?>, EntityType<SlideRide>> SLIDE_RIDE = ModRegistries.ENTITY_TYPES.register("slide_ride",
            () -> EntityType.Builder.<SlideRide>of(SlideRide::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().fireImmune().clientTrackingRange(6).updateInterval(1).build("slide_ride"));
    public static final DeferredHolder<EntityType<?>, EntityType<CarouselSeat>> CAROUSEL_SEAT = ModRegistries.ENTITY_TYPES.register("carousel_seat",
            () -> EntityType.Builder.<CarouselSeat>of(CarouselSeat::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().fireImmune().clientTrackingRange(6).build("carousel_seat"));
    public static final DeferredHolder<EntityType<?>, EntityType<SwingSeat>> SWING_SEAT = ModRegistries.ENTITY_TYPES.register("swing_seat",
            () -> EntityType.Builder.<SwingSeat>of(SwingSeat::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().fireImmune().clientTrackingRange(6).build("swing_seat"));
    public static final DeferredHolder<EntityType<?>, EntityType<SofaSeat>> SOFA_SEAT = ModRegistries.ENTITY_TYPES.register("sofa_seat",
            () -> EntityType.Builder.<SofaSeat>of(SofaSeat::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().fireImmune().clientTrackingRange(10).build("sofa_seat"));
    public static final DeferredHolder<EntityType<?>, EntityType<GrappleHook>> GRAPPLE_HOOK = ModRegistries.ENTITY_TYPES.register("grapple_hook",
            () -> EntityType.Builder.<GrappleHook>of(GrappleHook::new, MobCategory.MISC).sized(0.2F, 0.2F).noSave().noSummon().fireImmune().clientTrackingRange(6).build("grapple_hook"));
    public static final DeferredHolder<EntityType<?>, EntityType<CableCar>> CABLE_CAR = ModRegistries.ENTITY_TYPES.register("cable_car",
            () -> EntityType.Builder.<CableCar>of(CableCar::new, MobCategory.MISC).sized((float) CableCar.WIDTH, (float) CableCar.HEIGHT).noSave().noSummon().fireImmune().clientTrackingRange(10).updateInterval(1).build("cable_car"));
    public static final DeferredHolder<EntityType<?>, EntityType<Dart>> DART = ModRegistries.ENTITY_TYPES.register("dart",
            () -> EntityType.Builder.<Dart>of(Dart::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(20).build("dart"));
    public static final DeferredHolder<EntityType<?>, EntityType<GolfBall>> GOLF_BALL = ModRegistries.ENTITY_TYPES.register("golf_ball",
            () -> EntityType.Builder.<GolfBall>of(GolfBall::new, MobCategory.MISC).sized(GolfBall.SIZE, GolfBall.SIZE).noSummon().fireImmune().clientTrackingRange(6).updateInterval(2).build("golf_ball"));
    public static final DeferredHolder<EntityType<?>, EntityType<BowlingBall>> BOWLING_BALL = ModRegistries.ENTITY_TYPES.register("bowling_ball",
            () -> EntityType.Builder.<BowlingBall>of(BowlingBall::new, MobCategory.MISC).sized(BowlingBall.SIZE, BowlingBall.SIZE).noSummon().fireImmune().clientTrackingRange(6).updateInterval(2).build("bowling_ball"));
    public static final DeferredHolder<EntityType<?>, EntityType<BalsaGlider>> BALSA_GLIDER = ModRegistries.ENTITY_TYPES.register("balsa_glider",
            () -> EntityType.Builder.<BalsaGlider>of(BalsaGlider::new, MobCategory.MISC).sized(BalsaGlider.WIDTH, BalsaGlider.HEIGHT).noSummon().fireImmune().clientTrackingRange(8).updateInterval(1).build("balsa_glider"));
    public static final DeferredHolder<EntityType<?>, EntityType<Flare>> FLARE = ModRegistries.ENTITY_TYPES.register("flare",
            () -> EntityType.Builder.<Flare>of(Flare::new, MobCategory.MISC).sized(0.25F, 0.25F).noSummon().fireImmune().clientTrackingRange(32).updateInterval(1).build("flare")); // as far as one can see
    public static final DeferredHolder<EntityType<?>, EntityType<ZipSeat>> ZIP_SEAT = ModRegistries.ENTITY_TYPES.register("zip_seat",
            () -> EntityType.Builder.<ZipSeat>of(ZipSeat::new, MobCategory.MISC).sized(0.1F, 0.1F).noSave().noSummon().fireImmune().clientTrackingRange(10).updateInterval(1).build("zip_seat"));

    public static final DeferredHolder<EntityType<?>, EntityType<Dynamite>> DYNAMITE = ModRegistries.ENTITY_TYPES.register("dynamite",
            () -> EntityType.Builder.<Dynamite>of(Dynamite::new, MobCategory.MISC).sized(0.25F, 0.25F).fireImmune().clientTrackingRange(8).updateInterval(5).build("dynamite"));

    public static final DeferredHolder<EntityType<?>, EntityType<PrimedCharge>> PRIMED_CHARGE = ModRegistries.ENTITY_TYPES.register("primed_charge",
            () -> EntityType.Builder.<PrimedCharge>of(PrimedCharge::new, MobCategory.MISC).sized(0.98F, 0.98F).fireImmune().clientTrackingRange(10).updateInterval(10).build("primed_charge"));

    public static final DeferredHolder<EntityType<?>, EntityType<NukeBlast>> NUKE_BLAST = ModRegistries.ENTITY_TYPES.register("nuke_blast",
            () -> EntityType.Builder.<NukeBlast>of(NukeBlast::new, MobCategory.MISC).sized(0.5F, 0.5F).fireImmune().clientTrackingRange(32).updateInterval(20).build("nuke_blast"));

    private ModEntities() {}

    static void init() {}
}
