package io.github.nishiki001.rttc.registry;

import com.google.common.collect.Maps;
import io.github.nishiki001.rttc.content.zipline.RopeBridgeItem;
import io.github.nishiki001.rttc.content.gear.FlamethrowerItem;
import io.github.nishiki001.rttc.content.road.Forklift;
import io.github.nishiki001.rttc.content.games.PogoStickItem;
import io.github.nishiki001.rttc.content.collider.BlackHoleItem;
import io.github.nishiki001.rttc.content.news.NewspaperItem;
import io.github.nishiki001.rttc.content.road.Bicycle;
import io.github.nishiki001.rttc.content.road.Walker;
import io.github.nishiki001.rttc.content.road.Excavator;
import io.github.nishiki001.rttc.content.road.Biplane;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.balloon.Airship;
import io.github.nishiki001.rttc.content.balloon.BalloonItem;
import io.github.nishiki001.rttc.content.balloon.EmptyBalloonItem;
import io.github.nishiki001.rttc.content.balloon.GasBalloonItem;
import io.github.nishiki001.rttc.content.balloon.KiteItem;
import io.github.nishiki001.rttc.content.bees.BeeBreed;
import io.github.nishiki001.rttc.content.bees.BeeSmokerItem;
import io.github.nishiki001.rttc.content.bees.FrameItem;
import io.github.nishiki001.rttc.content.bees.PollenItem;
import io.github.nishiki001.rttc.content.bees.SwarmItem;
import io.github.nishiki001.rttc.content.belt.InclinedBeltItem;
import io.github.nishiki001.rttc.content.boat.Steamboat;
import io.github.nishiki001.rttc.content.builder.BlueprintItem;
import io.github.nishiki001.rttc.content.builder.BuildersWandItem;
import io.github.nishiki001.rttc.content.builder.ExchangerItem;
import io.github.nishiki001.rttc.content.cannon.SupplyFlareItem;
import io.github.nishiki001.rttc.content.cavegas.SafetyLampItem;
import io.github.nishiki001.rttc.content.coffee.CoffeeItem;
import io.github.nishiki001.rttc.content.coffee.TeaItem;
import io.github.nishiki001.rttc.content.drinks.Brew;
import io.github.nishiki001.rttc.content.drinks.BrewItem;
import io.github.nishiki001.rttc.content.electric.AccumulatorItem;
import io.github.nishiki001.rttc.content.factory.CatwalkItem;
import io.github.nishiki001.rttc.content.farming.CanningRecipe;
import io.github.nishiki001.rttc.content.flare.FlareItem;
import io.github.nishiki001.rttc.content.fluid.TankItem;
import io.github.nishiki001.rttc.content.games.BalsaGliderItem;
import io.github.nishiki001.rttc.content.games.BowlingBallItem;
import io.github.nishiki001.rttc.content.games.DartItem;
import io.github.nishiki001.rttc.content.games.GolfBallItem;
import io.github.nishiki001.rttc.content.games.GolfClubItem;
import io.github.nishiki001.rttc.content.gauge.DisplayBoardItem;
import io.github.nishiki001.rttc.content.gear.BackpackItem;
import io.github.nishiki001.rttc.content.gear.BatteryItem;
import io.github.nishiki001.rttc.content.gear.ChainsawItem;
import io.github.nishiki001.rttc.content.gear.DivingHelmetItem;
import io.github.nishiki001.rttc.content.gear.ElectricGear;
import io.github.nishiki001.rttc.content.gear.ElectricToolItem;
import io.github.nishiki001.rttc.content.gear.EnderPouchItem;
import io.github.nishiki001.rttc.content.gear.HangGliderItem;
import io.github.nishiki001.rttc.content.gear.JetpackItem;
import io.github.nishiki001.rttc.content.gear.MagnetItem;
import io.github.nishiki001.rttc.content.gear.MiningLaserItem;
import io.github.nishiki001.rttc.content.gear.OreScannerItem;
import io.github.nishiki001.rttc.content.gear.PocketWorkbenchItem;
import io.github.nishiki001.rttc.content.gear.PoweredArmorItem;
import io.github.nishiki001.rttc.content.gear.PoweredSuit;
import io.github.nishiki001.rttc.content.gear.RockDrillItem;
import io.github.nishiki001.rttc.content.gear.TractorBeamItem;
import io.github.nishiki001.rttc.content.gear.WrenchItem;
import io.github.nishiki001.rttc.content.gear.ZeroGItem;
import io.github.nishiki001.rttc.content.grapple.GrapplingHookItem;
import io.github.nishiki001.rttc.content.iron.HammerItem;
import io.github.nishiki001.rttc.content.manual.ManualItem;
import io.github.nishiki001.rttc.content.mischief.DynamiteItem;
import io.github.nishiki001.rttc.content.music.SpeakerBlock;
import io.github.nishiki001.rttc.content.nuclear.FuelRodItem;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.content.paint.PaintSprayerItem;
import io.github.nishiki001.rttc.content.party.BumperCar;
import io.github.nishiki001.rttc.content.party.ConfettiItem;
import io.github.nishiki001.rttc.content.party.GarlandItem;
import io.github.nishiki001.rttc.content.party.PresentItem;
import io.github.nishiki001.rttc.content.party.WrappingPaperItem;
import io.github.nishiki001.rttc.content.pipe.SortingCardItem;
import io.github.nishiki001.rttc.content.qsd.StorageTabletItem;
import io.github.nishiki001.rttc.content.qsd.SupplyLinkItem;
import io.github.nishiki001.rttc.content.radio.PagerItem;
import io.github.nishiki001.rttc.content.radio.RemoteItem;
import io.github.nishiki001.rttc.content.rail.CartItem;
import io.github.nishiki001.rttc.content.rail.ScheduleItem;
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
import io.github.nishiki001.rttc.content.satellite.SatelliteItem;
import io.github.nishiki001.rttc.content.satellite.TargetMarkerItem;
import io.github.nishiki001.rttc.content.scrap.ScrapBoxItem;
import io.github.nishiki001.rttc.content.snow.SkatesItem;
import io.github.nishiki001.rttc.content.snow.Sledge;
import io.github.nishiki001.rttc.content.snow.SnowballGunItem;
import io.github.nishiki001.rttc.content.stasis.StasisCapsuleItem;
import io.github.nishiki001.rttc.content.steel.SteelTier;
import io.github.nishiki001.rttc.content.stoneage.FireStarterItem;
import io.github.nishiki001.rttc.content.stoneage.FlintTier;
import io.github.nishiki001.rttc.content.storage.CrateItem;
import io.github.nishiki001.rttc.content.teleport.LinkingToolItem;
import io.github.nishiki001.rttc.content.teleport.RecallDeviceItem;
import io.github.nishiki001.rttc.content.weather.WeatherRocketItem;
import io.github.nishiki001.rttc.content.wood.TwoWoodsItem;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.ShaftLineItem;
import io.github.nishiki001.rttc.machine.VehicleItem;
import io.github.nishiki001.rttc.network.LineTesterItem;
import io.github.nishiki001.rttc.rope.RopeItem;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BedItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

/** Items. Attribute values mirror vanilla's wooden tools; the tier makes the difference. */
public final class ModItems {
    public static final DeferredItem<PickaxeItem> FLINT_PICKAXE = ModRegistries.ITEMS.register("flint_pickaxe",
            () -> new PickaxeItem(FlintTier.FLINT, new Item.Properties().attributes(PickaxeItem.createAttributes(FlintTier.FLINT, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> FLINT_AXE = ModRegistries.ITEMS.register("flint_axe",
            () -> new AxeItem(FlintTier.FLINT, new Item.Properties().attributes(AxeItem.createAttributes(FlintTier.FLINT, 6.0F, -3.2F))));
    public static final DeferredItem<ShovelItem> FLINT_SHOVEL = ModRegistries.ITEMS.register("flint_shovel",
            () -> new ShovelItem(FlintTier.FLINT, new Item.Properties().attributes(ShovelItem.createAttributes(FlintTier.FLINT, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> FLINT_HOE = ModRegistries.ITEMS.register("flint_hoe",
            () -> new HoeItem(FlintTier.FLINT, new Item.Properties().attributes(HoeItem.createAttributes(FlintTier.FLINT, 0.0F, -3.0F))));
    public static final DeferredItem<SwordItem> FLINT_SWORD = ModRegistries.ITEMS.register("flint_sword",
            () -> new SwordItem(FlintTier.FLINT, new Item.Properties().attributes(SwordItem.createAttributes(FlintTier.FLINT, 3, -2.4F))));

    public static final DeferredItem<FireStarterItem> FIRE_STARTER = ModRegistries.ITEMS.registerItem("fire_starter",
            FireStarterItem::new, new Item.Properties().durability(FireStarterItem.USES));
    /** Clay and sand, not fired yet. */
    public static final DeferredItem<Item> ADOBE = ModRegistries.ITEMS.registerSimpleItem("adobe");
    /** Fired adobe; four make a block of {@link #ADOBE_BRICKS}. */
    public static final DeferredItem<Item> ADOBE_BRICK = ModRegistries.ITEMS.registerSimpleItem("adobe_brick");
    public static final DeferredItem<BlockItem> ADOBE_BRICKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ADOBE_BRICKS);
    public static final DeferredItem<BlockItem> BLOOMERY =
            ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BLOOMERY);

    /** 2 ingots by hand; steam and electricity will do better. */
    public static final DeferredItem<Item> IRON_PLATE = ModRegistries.ITEMS.registerSimpleItem("iron_plate");
    public static final DeferredItem<Item> COPPER_PLATE = ModRegistries.ITEMS.registerSimpleItem("copper_plate");
    public static final DeferredItem<Item> BRONZE_PLATE = ModRegistries.ITEMS.registerSimpleItem("bronze_plate");
    public static final DeferredItem<HammerItem> HAMMER = ModRegistries.ITEMS.registerItem("hammer", HammerItem::new);

    public static final DeferredItem<BlockItem> AIR_HATCH = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.AIR_HATCH);
    public static final DeferredItem<BlockItem> CRUCIBLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CRUCIBLE);
    public static final DeferredItem<BlockItem> CRUCIBLE_LINING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CRUCIBLE_LINING);
    public static final DeferredItem<Item> BRONZE_INGOT = ModRegistries.ITEMS.registerSimpleItem("bronze_ingot");
    public static final DeferredItem<BlockItem> TIN_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TIN_ORE);
    public static final DeferredItem<BlockItem> DEEPSLATE_TIN_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DEEPSLATE_TIN_ORE);
    public static final DeferredItem<Item> RAW_TIN = ModRegistries.ITEMS.registerSimpleItem("raw_tin");
    public static final DeferredItem<Item> CRUSHED_IRON = ModRegistries.ITEMS.registerSimpleItem("crushed_iron");
    public static final DeferredItem<Item> CRUSHED_COPPER = ModRegistries.ITEMS.registerSimpleItem("crushed_copper");
    public static final DeferredItem<Item> CRUSHED_GOLD = ModRegistries.ITEMS.registerSimpleItem("crushed_gold");
    public static final DeferredItem<Item> CRUSHED_TIN = ModRegistries.ITEMS.registerSimpleItem("crushed_tin");
    public static final DeferredItem<Item> TIN_INGOT = ModRegistries.ITEMS.registerSimpleItem("tin_ingot");

    public static final DeferredItem<Item> SIDING = ModRegistries.ITEMS.registerSimpleItem("siding");
    public static final List<DeferredItem<BlockItem>> ITEM_PIPES =
            ModBlocks.ITEM_PIPES.values().stream().map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<BlockItem> BRONZE_CASING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BRONZE_CASING);
    public static final DeferredItem<BlockItem> ENCASED_FIRE_BRICKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ENCASED_FIRE_BRICKS);
    public static final DeferredItem<BlockItem> ENCASED_ADOBE_BRICKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ENCASED_ADOBE_BRICKS);
    public static final DeferredItem<BlockItem> FLUID_HATCH = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FLUID_HATCH);
    public static final DeferredItem<BlockItem> STEAM_BLOOMERY = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEAM_BLOOMERY);
    public static final DeferredItem<BlockItem> STEAM_CRUCIBLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEAM_CRUCIBLE);
    public static final DeferredItem<BlockItem> FLUID_PIPE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FLUID_PIPE);
    public static final DeferredItem<BlockItem> FLUID_VALVE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FLUID_VALVE);
    public static final DeferredItem<BlockItem> FLUID_SPOUT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FLUID_SPOUT);
    public static final DeferredItem<BlockItem> FLUID_EXTRACTOR_PIPE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FLUID_EXTRACTOR_PIPE);
    public static final DeferredItem<BlockItem> KILN_BRICKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.KILN_BRICKS);
    public static final DeferredItem<Item> BRICK_DUST = ModRegistries.ITEMS.registerSimpleItem("brick_dust"), FIRE_CLAY = ModRegistries.ITEMS.registerSimpleItem("fire_clay");
    public static final DeferredItem<BlockItem> FIRE_BRICKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FIRE_BRICKS);
    public static final DeferredItem<BlockItem> COKE_OVEN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.COKE_OVEN);
    public static final DeferredItem<BlockItem> BLAST_FURNACE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BLAST_FURNACE);
    public static final DeferredItem<Item> STEEL_INGOT = ModRegistries.ITEMS.registerSimpleItem("steel_ingot");
    public static final DeferredItem<Item> STEEL_PLATE = ModRegistries.ITEMS.registerSimpleItem("steel_plate");
    public static final DeferredItem<BlockItem> STEEL_BLOCK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEEL_BLOCK);
    public static final DeferredItem<Item> TITANIUM_PILE = ModRegistries.ITEMS.registerSimpleItem("titanium_pile");
    public static final DeferredItem<Item> NEODYMIUM_PILE = ModRegistries.ITEMS.registerSimpleItem("neodymium_pile");
    public static final DeferredItem<Item> TITANIUM_DUST = ModRegistries.ITEMS.registerSimpleItem("titanium_dust");
    public static final DeferredItem<Item> TITANIUM_INGOT = ModRegistries.ITEMS.registerSimpleItem("titanium_ingot");
    public static final DeferredItem<Item> TITANIUM_PLATE = ModRegistries.ITEMS.registerSimpleItem("titanium_plate");
    public static final DeferredItem<BlockItem> TITANIUM_BLOCK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TITANIUM_BLOCK);
    public static final DeferredItem<PickaxeItem> STEEL_PICKAXE = ModRegistries.ITEMS.register("steel_pickaxe",
            () -> new PickaxeItem(SteelTier.STEEL, new Item.Properties().attributes(PickaxeItem.createAttributes(SteelTier.STEEL, 1.0F, -2.8F))));
    public static final DeferredItem<AxeItem> STEEL_AXE = ModRegistries.ITEMS.register("steel_axe",
            () -> new AxeItem(SteelTier.STEEL, new Item.Properties().attributes(AxeItem.createAttributes(SteelTier.STEEL, 5.5F, -3.05F))));
    public static final DeferredItem<ShovelItem> STEEL_SHOVEL = ModRegistries.ITEMS.register("steel_shovel",
            () -> new ShovelItem(SteelTier.STEEL, new Item.Properties().attributes(ShovelItem.createAttributes(SteelTier.STEEL, 1.5F, -3.0F))));
    public static final DeferredItem<HoeItem> STEEL_HOE = ModRegistries.ITEMS.register("steel_hoe",
            () -> new HoeItem(SteelTier.STEEL, new Item.Properties().attributes(HoeItem.createAttributes(SteelTier.STEEL, -2.5F, -0.5F))));
    public static final DeferredItem<SwordItem> STEEL_SWORD = ModRegistries.ITEMS.register("steel_sword",
            () -> new SwordItem(SteelTier.STEEL, new Item.Properties().attributes(SwordItem.createAttributes(SteelTier.STEEL, 3, -2.4F))));
    /** Burns twice as long as coal, see ModDataMapProvider, and makes steel. */
    public static final DeferredItem<Item> COKE = ModRegistries.ITEMS.registerSimpleItem("coke");
    public static final DeferredItem<BlockItem> TREATED_PLANKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TREATED_PLANKS);
    public static final DeferredItem<BlockItem> TREATED_STAIRS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TREATED_STAIRS);
    public static final DeferredItem<BlockItem> TREATED_SLAB = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TREATED_SLAB);

    public static final DeferredItem<BackpackItem> BACKPACK = ModRegistries.ITEMS.registerItem("backpack", BackpackItem::new);
    public static final DeferredItem<DivingHelmetItem> DIVING_HELMET = ModRegistries.ITEMS.registerItem("diving_helmet",
            p -> new DivingHelmetItem(ModArmorMaterials.DIVING, p.durability(ArmorItem.Type.HELMET.getDurability(15))));
    public static final DeferredItem<RockDrillItem> ROCK_DRILL = ModRegistries.ITEMS.registerItem("rock_drill", RockDrillItem::new);
    public static final DeferredItem<FlamethrowerItem> FLAMETHROWER = ModRegistries.ITEMS.registerItem("flamethrower", FlamethrowerItem::new);
    public static final DeferredItem<BlockItem> STEAM_CANNON = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEAM_CANNON);
    public static final DeferredItem<BlockItem> CALLIOPE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CALLIOPE);
    public static final DeferredItem<BlockItem> FLOOD_GATE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FLOOD_GATE);
    public static final DeferredItem<BlockItem> LEVEL_CROSSING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LEVEL_CROSSING);
    public static final DeferredItem<BlockItem> LAUNCH_PAD = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LAUNCH_PAD);
    public static final DeferredItem<BlockItem> FEEDING_TROUGH = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FEEDING_TROUGH);
    public static final DeferredItem<BlockItem> BAIT_POST = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BAIT_POST);
    public static final DeferredItem<BlockItem> SORTING_GATE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SORTING_GATE);
    public static final DeferredItem<BlockItem> BEEHOUSE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BEEHOUSE);
    public static final DeferredItem<BlockItem> APIARY = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.APIARY);
    public static final DeferredItem<BlockItem> GRAND_APIARY = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GRAND_APIARY);
    public static final DeferredItem<BlockItem> BEE_TOWER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BEE_TOWER);
    public static final DeferredItem<BlockItem> CENTRIFUGE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CENTRIFUGE);
    public static final DeferredItem<BlockItem> PRINTING_PRESS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PRINTING_PRESS);
    public static final DeferredItem<NewspaperItem> NEWSPAPER = ModRegistries.ITEMS.registerItem("newspaper", NewspaperItem::new, new Item.Properties().stacksTo(16));
    public static final DeferredItem<FrameItem> WOODEN_FRAME = frame("wooden_frame", 50, false, 40), WAXED_FRAME = frame("waxed_frame", 50, false, 160),
            INSULATED_FRAME = frame("insulated_frame", 0, true, 160), ROYAL_FRAME = frame("royal_frame", 100, false, 320);
    public static final List<DeferredItem<FrameItem>> FRAMES = List.of(WOODEN_FRAME, WAXED_FRAME, INSULATED_FRAME, ROYAL_FRAME);
    public static final DeferredItem<Item> HONEY = ModRegistries.ITEMS.registerSimpleItem("honey", new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).fast().build()));
    public static final DeferredItem<Item> BEE_GLUE = ModRegistries.ITEMS.registerSimpleItem("bee_glue");
    public static final DeferredItem<Item> SALTPETRE = ModRegistries.ITEMS.registerSimpleItem("saltpetre");
    public static final DeferredItem<Item> SULPHUR = ModRegistries.ITEMS.registerSimpleItem("sulphur");
    public static final DeferredItem<Item> SALT = ModRegistries.ITEMS.registerSimpleItem("salt");
    public static final DeferredItem<BlockItem> SULPHUR_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SULPHUR_ORE);
    public static final DeferredItem<PollenItem> POLLEN = ModRegistries.ITEMS.registerItem("pollen", PollenItem::new);
    /** Those of meadow bees are vanilla's. */
    public static final Map<BeeBreed, DeferredItem<Item>> COMBS = combs();
    public static final DeferredItem<BeeSmokerItem> BEE_SMOKER = ModRegistries.ITEMS.registerItem("bee_smoker", BeeSmokerItem::new, new Item.Properties().durability(64));
    public static final DeferredItem<Item> BEESWAX = ModRegistries.ITEMS.registerSimpleItem("beeswax");
    public static final DeferredItem<Item> ROYAL_JELLY = ModRegistries.ITEMS.registerSimpleItem("royal_jelly", new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(1)
            .alwaysEdible().effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 200, 1), 1).effect(() -> new MobEffectInstance(MobEffects.ABSORPTION, 1200), 1).build()));
    public static final Map<BeeBreed, DeferredItem<SwarmItem>> SWARMS = swarms();
    public static final DeferredItem<BlockItem> SHEARER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SHEARER);
    public static final DeferredItem<PaintSprayerItem> PAINT_SPRAYER = ModRegistries.ITEMS.registerItem("paint_sprayer", PaintSprayerItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<BlockItem> PHONOGRAPH = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PHONOGRAPH);
    public static final DeferredItem<SpeakerBlock.Item> SPEAKER = ModRegistries.ITEMS.registerItem("speaker", p -> new SpeakerBlock.Item(ModBlocks.SPEAKER.get(), p));
    public static final DeferredItem<BlockItem> SEQUENCER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SEQUENCER);
    public static final DeferredItem<BlockItem> TOY_RAILS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TOY_RAILS);
    public static final DeferredItem<Item> TOY_TRAIN = ModRegistries.ITEMS.registerSimpleItem("toy_train", new Item.Properties().stacksTo(1));
    /** In the order in which the export depot, the only place that has them, begins to give them. */
    public static final List<DeferredItem<Item>> RECORDS = Stream.of("waltz", "last_train", "night_shift", "assembly_line", "deep_shaft", "harvest", "moonlight", "overdrive").map(name -> ModRegistries.ITEMS.registerSimpleItem("record_" + name,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON).jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, RTTC.id(name))))).toList();
    public static final DeferredItem<BlockItem> HOLOGRAM_TABLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.HOLOGRAM_TABLE);
    public static final DeferredItem<BlockItem> STAR_PROJECTOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STAR_PROJECTOR);
    public static final DeferredItem<BlockItem> RADAR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.RADAR);
    public static final DeferredItem<BlockItem> COFFEE_MACHINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.COFFEE_MACHINE);
    public static final DeferredItem<BlockItem> POPCORN_MACHINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.POPCORN_MACHINE);
    public static final DeferredItem<ItemNameBlockItem> MAIZE = ModRegistries.ITEMS.register("maize",
            () -> new ItemNameBlockItem(ModBlocks.MAIZE.get(), new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.3F).build())));
    public static final DeferredItem<Item> POPCORN = ModRegistries.ITEMS.registerSimpleItem("popcorn", new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).fast().alwaysEdible().build()));
    public static final DeferredItem<ItemNameBlockItem> COFFEE_BEANS = ModRegistries.ITEMS.register("coffee_beans", () -> new ItemNameBlockItem(ModBlocks.COFFEE_PLANT.get(), new Item.Properties()));
    public static final DeferredItem<Item> ROASTED_COFFEE_BEANS = ModRegistries.ITEMS.registerSimpleItem("roasted_coffee_beans");
    public static final DeferredItem<Item> CUP = ModRegistries.ITEMS.registerSimpleItem("cup");
    public static final DeferredItem<CoffeeItem> COFFEE = ModRegistries.ITEMS.registerItem("coffee", p -> new CoffeeItem(p.stacksTo(16).food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).alwaysEdible().usingConvertsTo(CUP).build())));
    /** They are what the bush is planted from, too. */
    public static final DeferredItem<BlockItem> TREMOR_FERN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TREMOR_FERN);
    public static final DeferredItem<BlockItem> GLOWCAP = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GLOWCAP);
    public static final DeferredItem<ItemNameBlockItem> TEA_LEAVES = ModRegistries.ITEMS.register("tea_leaves", () -> new ItemNameBlockItem(ModBlocks.TEA_BUSH.get(), new Item.Properties()));
    public static final DeferredItem<Item> DRIED_TEA = ModRegistries.ITEMS.registerSimpleItem("dried_tea");
    public static final DeferredItem<TeaItem> TEA = tea("tea", 0xAC5C18);
    public static final DeferredItem<TeaItem> LEMON_TEA = tea("lemon_tea", 0xD6942C, new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 3600));
    public static final DeferredItem<TeaItem> HONEY_TEA = tea("honey_tea", 0xDE8A1C, new MobEffectInstance(MobEffects.REGENERATION, 300), new MobEffectInstance(MobEffects.ABSORPTION, 3600));
    public static final DeferredItem<BlockItem> KEG = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.KEG);
    public static final Map<Brew, DeferredItem<BrewItem>> BREWS = Maps.immutableEnumMap(Maps.toMap(List.of(Brew.values()), brew -> ModRegistries.ITEMS.registerItem(brew.getSerializedName(),
            p -> new BrewItem(brew, p.stacksTo(16).food(new FoodProperties.Builder().nutrition(brew.nutrition).saturationModifier(0.4F).alwaysEdible().usingConvertsTo(CUP).build())))));
    public static final DeferredItem<Item> LEMON = ModRegistries.ITEMS.registerSimpleItem("lemon", new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.2F).build()));
    public static final DeferredItem<Item> MANGO = ModRegistries.ITEMS.registerSimpleItem("mango", new Item.Properties().food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.4F).build()));
    public static final DeferredItem<Item> WALNUT = ModRegistries.ITEMS.registerSimpleItem("walnut", new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> WALNUT_COOKIE = ModRegistries.ITEMS.registerSimpleItem("walnut_cookie", new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.4F).build()));
    public static final DeferredItem<Item> MAPLE_SYRUP = ModRegistries.ITEMS.registerSimpleItem("maple_syrup", new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE).food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.2F).usingConvertsTo(Items.GLASS_BOTTLE).build()));
    public static final DeferredItem<Item> PANCAKES = ModRegistries.ITEMS.registerSimpleItem("pancakes", new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.7F).build()));
    /** Everything of our own wood. */
    public static final List<DeferredItem<BlockItem>> TIMBER = ModBlocks.TIMBER.values().stream().flatMap(parts -> parts.all().stream())
            .map(block -> ModRegistries.ITEMS.register(block.getId().getPath(), () -> block.get() instanceof DoorBlock ? new DoubleHighBlockItem(block.get(), new Item.Properties()) : new BlockItem(block.get(), new Item.Properties()))).toList();
    public static final DeferredItem<BlockItem> MAPLE_LEAVES = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MAPLE_LEAVES);
    public static final DeferredItem<BlockItem> MAPLE_SAPLING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MAPLE_SAPLING);
    public static final DeferredItem<BlockItem> TREE_TAP = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TREE_TAP);
    public static final DeferredItem<Item> FRUIT_SALAD = ModRegistries.ITEMS.registerSimpleItem("fruit_salad", new Item.Properties().stacksTo(16).food(new FoodProperties.Builder().nutrition(10).saturationModifier(0.6F).usingConvertsTo(Items.BOWL).build()));
    public static final Map<Fruit, DeferredItem<BlockItem>> FRUIT_LEAVES = perFruit(ModBlocks.FRUIT_LEAVES), FRUIT_SAPLINGS = perFruit(ModBlocks.FRUIT_SAPLINGS);
    /** Also works by hand, as bone meal. */
    public static final DeferredItem<BoneMealItem> FERTILIZER = ModRegistries.ITEMS.registerItem("fertilizer", BoneMealItem::new);
    public static final DeferredItem<BlockItem> PASSENGER_TUBE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PASSENGER_TUBE);
    public static final DeferredItem<BlockItem> FREEZER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FREEZER);
    public static final DeferredItem<BlockItem> MELTER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MELTER);
    public static final DeferredItem<BlockItem> CARRIER_FRAME = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CARRIER_FRAME);
    public static final DeferredItem<BlockItem> CARRIER_MOTOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CARRIER_MOTOR);
    public static final DeferredItem<BlockItem> MONSTER_MACHINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MONSTER_MACHINE);
    public static final DeferredItem<BlockItem> EXPERIENCE_DRAIN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.EXPERIENCE_DRAIN);
    public static final DeferredItem<BlockItem> ENGRAVER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ENGRAVER);
    public static final DeferredItem<BlockItem> BREWING_VAT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BREWING_VAT);
    public static final DeferredItem<BlockItem> TRADING_POST = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TRADING_POST);
    public static final DeferredItem<BlockItem> POCKET_ROOM = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.POCKET_ROOM, new Item.Properties().stacksTo(1).fireResistant());
    public static final DeferredItem<BlockItem> VAPORIZER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.VAPORIZER);
    public static final DeferredItem<BlockItem> TELEPORT_JAMMER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TELEPORT_JAMMER);
    public static final DeferredItem<BlockItem> NEON_SIGN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.NEON_SIGN);
    public static final DeferredItem<BlockItem> SKY_SIGN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SKY_SIGN);
    public static final DeferredItem<BlockItem> COLLECTOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.COLLECTOR);
    public static final DeferredItem<BlockItem> ROBOT_ARM = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ROBOT_ARM);
    public static final DeferredItem<BlockItem> PARCEL_OFFICE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PARCEL_OFFICE);
    public static final DeferredItem<BlockItem> DRAFTING_TABLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DRAFTING_TABLE);
    public static final DeferredItem<BlockItem> MISSION_CONTROL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MISSION_CONTROL);
    public static final DeferredItem<BlockItem> MOON_STONE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_STONE);
    public static final DeferredItem<BlockItem> MOON_BRICKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_BRICKS);
    public static final DeferredItem<Item> MOON_ROCK = ModRegistries.ITEMS.registerSimpleItem("moon_rock");
    public static final DeferredItem<Item> MOON_CHEESE = ModRegistries.ITEMS.registerSimpleItem("moon_cheese", new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(0.8F).alwaysEdible().effect(() -> new MobEffectInstance(MobEffects.SLOW_FALLING, 600), 1).build()));
    public static final DeferredItem<BlockItem> MOON_PANEL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_PANEL);
    public static final DeferredItem<BlockItem> WEATHER_STATION = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WEATHER_STATION);
    public static final DeferredItem<BlockItem> SHOWCASE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SHOWCASE);
    public static final DeferredItem<BlockItem> AQUARIUM = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.AQUARIUM);
    public static final DeferredItem<BlockItem> FUEL_PUMP = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FUEL_PUMP);
    public static final DeferredItem<BlockItem> ROAD_PARKING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ROAD_PARKING);
    public static final DeferredItem<BlockItem> ROAD_CROSSING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ROAD_CROSSING);
    public static final DeferredItem<BlockItem> ROAD_ARROW = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ROAD_ARROW);
    public static final DeferredItem<BlockItem> FINISH_LINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FINISH_LINE);
    public static final DeferredItem<BlockItem> RACE_POST = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.RACE_POST);
    public static final DeferredItem<BlockItem> ROAD_LINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ROAD_LINE);
    public static final DeferredItem<BlockItem> LIFE_SUPPORT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LIFE_SUPPORT);
    /** The control first, then the glass and what goes through it. */
    public static final DeferredItem<BlockItem> TERRAFORMER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TERRAFORMER);
    public static final List<DeferredItem<BlockItem>> GREENHOUSE = Stream.of(ModBlocks.GREENHOUSE, ModBlocks.GREENHOUSE_GLASS, ModBlocks.GLASS_FLUID_PIPE, ModBlocks.GLASS_ITEM_PIPE, ModBlocks.GLASS_CABLE)
            .map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<BlockItem> OXYGEN_VENT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.OXYGEN_VENT);
    public static final DeferredItem<BlockItem> MOON_CRYSTAL_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_CRYSTAL_ORE);
    public static final DeferredItem<BlockItem> MARE_STONE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MARE_STONE), ILMENITE_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ILMENITE_ORE);
    public static final DeferredItem<Item> ILMENITE = ModRegistries.ITEMS.registerSimpleItem("ilmenite");
    public static final DeferredItem<BlockItem> MOON_CHEESE_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_CHEESE_ORE);
    public static final DeferredItem<BlockItem> MOON_DUST = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_DUST);
    public static final DeferredItem<BlockItem> MARS_DUST = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MARS_DUST);
    public static final DeferredItem<BlockItem> MARS_STONE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MARS_STONE);
    public static final DeferredItem<BlockItem> BANDED_MARS_STONE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BANDED_MARS_STONE);
    public static final DeferredItem<BlockItem> VOLCANIC_STONE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.VOLCANIC_STONE);
    public static final DeferredItem<BlockItem> SULPHUR_CRUST = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SULPHUR_CRUST);
    public static final DeferredItem<BlockItem> VOLCANIC_SOIL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.VOLCANIC_SOIL);
    public static final DeferredItem<BlockItem> MARS_BRICKS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MARS_BRICKS);
    public static final DeferredItem<BlockItem> NIOBIUM_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.NIOBIUM_ORE);
    public static final DeferredItem<BlockItem> NIOBIUM_BLOCK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.NIOBIUM_BLOCK);
    public static final DeferredItem<Item> RAW_NIOBIUM = ModRegistries.ITEMS.registerSimpleItem("raw_niobium");
    public static final DeferredItem<Item> CRUSHED_NIOBIUM = ModRegistries.ITEMS.registerSimpleItem("crushed_niobium");
    public static final DeferredItem<Item> NIOBIUM_INGOT = ModRegistries.ITEMS.registerSimpleItem("niobium_ingot");
    public static final DeferredItem<Item> NIOBIUM_PLATE = ModRegistries.ITEMS.registerSimpleItem("niobium_plate");
    public static final DeferredItem<BlockItem> BAUXITE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BAUXITE);
    public static final DeferredItem<Item> ALUMINIUM_INGOT = ModRegistries.ITEMS.registerSimpleItem("aluminium_ingot");
    public static final DeferredItem<Item> ALUMINIUM_PLATE = ModRegistries.ITEMS.registerSimpleItem("aluminium_plate");
    public static final DeferredItem<BlockItem> ALUMINIUM_BLOCK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ALUMINIUM_BLOCK);
    public static final DeferredItem<BlockItem> ASTEROID_STONE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ASTEROID_STONE);
    public static final DeferredItem<BlockItem> STAR_CRYSTAL_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STAR_CRYSTAL_ORE);
    public static final DeferredItem<BlockItem> ION_CRYSTAL_ORE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ION_CRYSTAL_ORE), ION_CRYSTAL_BLOCK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ION_CRYSTAL_BLOCK);
    public static final DeferredItem<Item> ION_CRYSTAL = ModRegistries.ITEMS.registerSimpleItem("ion_crystal", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<BlockItem> LIGHT_BRIDGE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LIGHT_BRIDGE);
    public static final DeferredItem<BlockItem> AIR_CURTAIN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.AIR_CURTAIN);
    public static final DeferredItem<Item> STAR_CRYSTAL = ModRegistries.ITEMS.registerSimpleItem("star_crystal", new Item.Properties().rarity(Rarity.RARE));
    /** In the order of the creative tab. */
    public static final List<DeferredItem<? extends Item>> BELT = List.of(STAR_CRYSTAL_ORE, STAR_CRYSTAL, ION_CRYSTAL_ORE, ION_CRYSTAL, ION_CRYSTAL_BLOCK, LIGHT_BRIDGE, AIR_CURTAIN, ASTEROID_STONE);
    /** In the order of the creative tab. */
    public static final List<DeferredItem<? extends Item>> MARS = List.of(NIOBIUM_ORE, RAW_NIOBIUM, CRUSHED_NIOBIUM, NIOBIUM_INGOT, NIOBIUM_PLATE, NIOBIUM_BLOCK, MARS_BRICKS, MARS_STONE, BANDED_MARS_STONE, MARS_DUST, VOLCANIC_STONE, SULPHUR_CRUST);
    public static final DeferredItem<Item> MOON_CRYSTAL = ModRegistries.ITEMS.registerSimpleItem("moon_crystal", new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<RecallDeviceItem> RECALL_DEVICE = ModRegistries.ITEMS.registerItem("recall_device", RecallDeviceItem::new, new Item.Properties().rarity(Rarity.RARE));
    public static final DeferredItem<BlockItem> MOON_LAMP = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_LAMP);
    public static final DeferredItem<BlockItem> MOON_FIELD = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MOON_FIELD);
    public static final DeferredItem<BlockItem> ENDER_TANK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ENDER_TANK, DyedBlock.item());
    public static final DeferredItem<BlockItem> ENDER_CRATE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ENDER_CRATE, DyedBlock.item());
    public static final DeferredItem<BlockItem> DISCO_FLOOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DISCO_FLOOR);
    public static final DeferredItem<GrapplingHookItem> GRAPPLING_HOOK = ModRegistries.ITEMS.registerItem("grappling_hook", GrapplingHookItem::new, new Item.Properties().durability(256));
    public static final DeferredItem<BlockItem> LIGHTNING_TOWER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LIGHTNING_TOWER);
    public static final DeferredItem<BlockItem> LAVA_GENERATOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LAVA_GENERATOR);
    public static final DeferredItem<BlockItem> THERMOPILE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.THERMOPILE);
    public static final DeferredItem<BlockItem> RELAY = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.RELAY);
    public static final DeferredItem<BlockItem> BRAZIER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BRAZIER);
    public static final DeferredItem<BlockItem> PIZZA = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PIZZA);
    public static final DeferredItem<Item> CHEESE = ModRegistries.ITEMS.registerSimpleItem("cheese", new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> RAW_PIZZA = ModRegistries.ITEMS.registerSimpleItem("raw_pizza");
    public static final DeferredItem<HangGliderItem> HANG_GLIDER = ModRegistries.ITEMS.registerItem("hang_glider", HangGliderItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<PogoStickItem> POGO_STICK = ModRegistries.ITEMS.registerItem("pogo_stick", PogoStickItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<BlockItem> TRAMPOLINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TRAMPOLINE, DyedBlock.item());
    public static final DeferredItem<BlockItem> CAROUSEL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CAROUSEL);
    public static final DeferredItem<BlockItem> WATER_SLIDE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WATER_SLIDE, DyedBlock.item());
    public static final DeferredItem<BlockItem> SWING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SWING);
    public static final DeferredItem<BedItem> SLEEPING_BAG = ModRegistries.ITEMS.register("sleeping_bag", () -> new BedItem(ModBlocks.SLEEPING_BAG.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<BedItem> HAMMOCK = ModRegistries.ITEMS.register("hammock", () -> new BedItem(ModBlocks.HAMMOCK.get(), new Item.Properties().stacksTo(16)));
    public static final DeferredItem<BlockItem> SOFA = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SOFA, DyedBlock.item());
    public static final DeferredItem<BlockItem> DOMINO = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DOMINO, DyedBlock.item());
    public static final DeferredItem<BlockItem> HOT_TUB = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.HOT_TUB);
    public static final DeferredItem<BlockItem> SAUNA_STOVE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SAUNA_STOVE);
    public static final DeferredItem<BlockItem> SMOKE_MACHINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SMOKE_MACHINE, DyedBlock.item());
    public static final DeferredItem<PocketWorkbenchItem> POCKET_WORKBENCH = ModRegistries.ITEMS.registerItem("pocket_workbench", PocketWorkbenchItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<BuildersWandItem> BUILDERS_WAND = ModRegistries.ITEMS.registerItem("builders_wand", BuildersWandItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<ExchangerItem> EXCHANGER = ModRegistries.ITEMS.registerItem("exchanger", ExchangerItem::new);
    public static final DeferredItem<BlockItem> SPRINKLER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SPRINKLER);
    public static final DeferredItem<BlockItem> WHISTLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WHISTLE);

    public static final DeferredItem<ScheduleItem> TRAIN_SCHEDULE = ModRegistries.ITEMS.registerItem("train_schedule", ScheduleItem::new);
    public static final DeferredItem<BlockItem> STATION_RAIL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STATION_RAIL);
    public static final DeferredItem<BlockItem> SIGNAL_RAIL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SIGNAL_RAIL);
    public static final DeferredItem<BlockItem> ROUTING_RAIL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ROUTING_RAIL);
    public static final DeferredItem<BlockItem> STEEL_RAIL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEEL_RAIL);
    public static final DeferredItem<BlockItem> CHAIN_LIFT_RAIL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CHAIN_LIFT_RAIL);
    public static final DeferredItem<BlockItem> MAGLEV_RAIL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MAGLEV_RAIL);
    public static final DeferredItem<BlockItem> MAGLEV_FEEDER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MAGLEV_FEEDER);
    public static final DeferredItem<CartItem> PASSENGER_CARRIAGE = ModRegistries.ITEMS.registerItem("passenger_carriage", p -> new CartItem(ModEntities.PASSENGER_CARRIAGE, p));
    public static final DeferredItem<CartItem> DINING_CAR = ModRegistries.ITEMS.registerItem("dining_car", p -> new CartItem(ModEntities.DINING_CAR, p));
    public static final DeferredItem<CartItem> SNOW_PLOUGH = ModRegistries.ITEMS.registerItem("snow_plough", p -> new CartItem(ModEntities.SNOW_PLOUGH, p));
    public static final DeferredItem<CartItem> HANDCAR = ModRegistries.ITEMS.registerItem("handcar", p -> new CartItem(ModEntities.HANDCAR, p));
    public static final DeferredItem<CartItem> TANK_CART = ModRegistries.ITEMS.registerItem("tank_cart", p -> new CartItem(ModEntities.TANK_CART, p));
    public static final DeferredItem<BatteryItem> BATTERY = ModRegistries.ITEMS.registerItem("battery", BatteryItem::new);
    public static final DeferredItem<ElectricToolItem> ELECTRIC_DRILL = ModRegistries.ITEMS.registerItem("electric_drill", ElectricToolItem::drill);
    public static final DeferredItem<BlueprintItem> BLUEPRINT = ModRegistries.ITEMS.registerItem("blueprint", BlueprintItem::new);
    public static final DeferredItem<MagnetItem> MAGNET = ModRegistries.ITEMS.registerItem("magnet", MagnetItem::new);
    public static final DeferredItem<SupplyLinkItem> SUPPLY_LINK = ModRegistries.ITEMS.registerItem("supply_link", SupplyLinkItem::new);
    public static final DeferredItem<StorageTabletItem> STORAGE_TABLET = ModRegistries.ITEMS.registerItem("storage_tablet", StorageTabletItem::new);
    public static final DeferredItem<SortingCardItem> SORTING_CARD = ModRegistries.ITEMS.registerItem("sorting_card", SortingCardItem::new);
    public static final DeferredItem<StasisCapsuleItem> STASIS_CAPSULE = ModRegistries.ITEMS.registerItem("stasis_capsule", StasisCapsuleItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<SafetyLampItem> SAFETY_LAMP = ModRegistries.ITEMS.registerItem("safety_lamp", SafetyLampItem::new, new Item.Properties().stacksTo(1));
    public static final DeferredItem<EnderPouchItem> ENDER_POUCH = ModRegistries.ITEMS.registerItem("ender_pouch", EnderPouchItem::new);
    public static final DeferredItem<OreScannerItem> ORE_SCANNER = ModRegistries.ITEMS.registerItem("ore_scanner", OreScannerItem::new);
    public static final DeferredItem<TractorBeamItem> TRACTOR_BEAM = ModRegistries.ITEMS.registerItem("tractor_beam", TractorBeamItem::new);
    public static final DeferredItem<MiningLaserItem> MINING_LASER = ModRegistries.ITEMS.registerItem("mining_laser", MiningLaserItem::new);
    public static final DeferredItem<ChainsawItem> CHAINSAW = ModRegistries.ITEMS.registerItem("chainsaw", ChainsawItem::new);
    public static final DeferredItem<PoweredArmorItem> GOGGLES = ModRegistries.ITEMS.registerItem("goggles",
            p -> new PoweredArmorItem(ModArmorMaterials.ELECTRIC, ArmorItem.Type.HELMET, ElectricGear.GOGGLES, p));
    public static final DeferredItem<PoweredArmorItem> ELECTRIC_LEGGINGS = ModRegistries.ITEMS.registerItem("electric_leggings",
            p -> new PoweredArmorItem(ModArmorMaterials.ELECTRIC, ArmorItem.Type.LEGGINGS, ElectricGear.LEGGINGS, p));
    public static final DeferredItem<PoweredArmorItem> SPRING_BOOTS = ModRegistries.ITEMS.registerItem("spring_boots",
            p -> new PoweredArmorItem(ModArmorMaterials.ELECTRIC, ArmorItem.Type.BOOTS, ElectricGear.BOOTS, p));
    public static final DeferredItem<PoweredArmorItem> VOLT_HELMET = suit("volt_helmet", PoweredSuit.Tier.VOLT, ArmorItem.Type.HELMET);
    public static final DeferredItem<PoweredArmorItem> VOLT_CHESTPLATE = suit("volt_chestplate", PoweredSuit.Tier.VOLT, ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<PoweredArmorItem> VOLT_LEGGINGS = suit("volt_leggings", PoweredSuit.Tier.VOLT, ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<PoweredArmorItem> VOLT_BOOTS = suit("volt_boots", PoweredSuit.Tier.VOLT, ArmorItem.Type.BOOTS);
    public static final List<DeferredItem<PoweredArmorItem>> VOLT_SUIT = List.of(VOLT_HELMET, VOLT_CHESTPLATE, VOLT_LEGGINGS, VOLT_BOOTS);
    public static final DeferredItem<PoweredArmorItem> ECLIPSE_HELMET = suit("eclipse_helmet", PoweredSuit.Tier.ECLIPSE, ArmorItem.Type.HELMET);
    public static final DeferredItem<PoweredArmorItem> ECLIPSE_CHESTPLATE = suit("eclipse_chestplate", PoweredSuit.Tier.ECLIPSE, ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<PoweredArmorItem> ECLIPSE_LEGGINGS = suit("eclipse_leggings", PoweredSuit.Tier.ECLIPSE, ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<PoweredArmorItem> ECLIPSE_BOOTS = suit("eclipse_boots", PoweredSuit.Tier.ECLIPSE, ArmorItem.Type.BOOTS);
    public static final List<DeferredItem<PoweredArmorItem>> ECLIPSE_SUIT = List.of(ECLIPSE_HELMET, ECLIPSE_CHESTPLATE, ECLIPSE_LEGGINGS, ECLIPSE_BOOTS);
    public static final DeferredItem<PoweredArmorItem> NOVA_HELMET = suit("nova_helmet", PoweredSuit.Tier.NOVA, ArmorItem.Type.HELMET);
    public static final DeferredItem<PoweredArmorItem> NOVA_CHESTPLATE = suit("nova_chestplate", PoweredSuit.Tier.NOVA, ArmorItem.Type.CHESTPLATE);
    public static final DeferredItem<PoweredArmorItem> NOVA_LEGGINGS = suit("nova_leggings", PoweredSuit.Tier.NOVA, ArmorItem.Type.LEGGINGS);
    public static final DeferredItem<PoweredArmorItem> NOVA_BOOTS = suit("nova_boots", PoweredSuit.Tier.NOVA, ArmorItem.Type.BOOTS);
    public static final List<DeferredItem<PoweredArmorItem>> NOVA_SUIT = List.of(NOVA_HELMET, NOVA_CHESTPLATE, NOVA_LEGGINGS, NOVA_BOOTS);
    public static final DeferredItem<ZeroGItem> ZERO_G_CHESTPLATE = ModRegistries.ITEMS.registerItem("zero_g_chestplate", p -> new ZeroGItem(ModArmorMaterials.ZERO_G, p));
    /** On the moon everybody is light: jumps twice as high, falls slowly. */
    public static final DeferredItem<ArmorItem> MOON_BOOTS = ModRegistries.ITEMS.registerItem("moon_boots", p -> new ArmorItem(ModArmorMaterials.MOON, ArmorItem.Type.BOOTS, p),
            new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(30)).rarity(Rarity.RARE).attributes(ItemAttributeModifiers.builder()
                    .add(Attributes.ARMOR, new AttributeModifier(RTTC.id("moon_boots"), 3, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET)
                    .add(Attributes.GRAVITY, new AttributeModifier(RTTC.id("moon_boots"), -0.5, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.FEET)
                    .add(Attributes.SAFE_FALL_DISTANCE, new AttributeModifier(RTTC.id("moon_boots"), 6, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.FEET).build()));
    public static final DeferredItem<JetpackItem> JETPACK = ModRegistries.ITEMS.registerItem("jetpack", p -> new JetpackItem(ModArmorMaterials.JETPACK, p.stacksTo(1)));
    public static final DeferredItem<BlockItem> COPPER_CABLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.COPPER_CABLE);
    public static final DeferredItem<BlockItem> INSULATED_COPPER_CABLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.INSULATED_COPPER_CABLE);
    public static final DeferredItem<Item> SCRAP = ModRegistries.ITEMS.registerSimpleItem("scrap");
    public static final DeferredItem<ScrapBoxItem> SCRAP_BOX = ModRegistries.ITEMS.registerItem("scrap_box", ScrapBoxItem::new);
    public static final DeferredItem<Item> COPPER_COIL = ModRegistries.ITEMS.registerSimpleItem("copper_coil");
    public static final DeferredItem<BlockItem> RAID_SIREN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.RAID_SIREN);
    public static final DeferredItem<Item> BULLET = ModRegistries.ITEMS.registerSimpleItem("bullet");
    public static final DeferredItem<Item> CIRCUIT = ModRegistries.ITEMS.registerSimpleItem("circuit");
    public static final DeferredItem<BlockItem> MACHINE_CASING = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MACHINE_CASING);
    public static final DeferredItem<AccumulatorItem> ACCUMULATOR = ModRegistries.ITEMS.registerItem("accumulator", p -> new AccumulatorItem(ModBlocks.ACCUMULATOR.get(), p));
    /** The electric blocks without anything special about their items. */
    public static final List<DeferredItem<BlockItem>> ELECTRIC = Stream.of(ModBlocks.DYNAMO, ModBlocks.COBALT_DYNAMO, ModBlocks.NEODYMIUM_DYNAMO, ModBlocks.SOLAR_PANEL, ModBlocks.INVERTER, ModBlocks.LAMP, ModBlocks.MACERATOR, ModBlocks.ELECTRIC_FURNACE, ModBlocks.PLATE_PRESS, ModBlocks.ELECTROLYZER, ModBlocks.AIR_COMPRESSOR, ModBlocks.CRYOSTAT, ModBlocks.BATTERY_BANK, ModBlocks.BANK_TERMINAL, ModBlocks.SODIUM_CELL, ModBlocks.LITHIUM_CELL, ModBlocks.NIOBIUM_CELL, ModBlocks.RECYCLER, ModBlocks.MATTER_FABRICATOR,
                    ModBlocks.CHARGING_PAD,
                    ModBlocks.SWITCH, ModBlocks.ELECTRICITY_METER, ModBlocks.TRANSFORMER, ModBlocks.LINE_TRANSFORMER, ModBlocks.WINDING, ModBlocks.GOLD_WINDING, ModBlocks.SUPERCONDUCTING_WINDING, ModBlocks.POWER_TERMINAL, ModBlocks.ALTERNATOR, ModBlocks.TESLA_COIL, ModBlocks.SENTRY_GUN, ModBlocks.SEARCHLIGHT, ModBlocks.MOTOR,
                    ModBlocks.QUARRY, ModBlocks.FILLER, ModBlocks.BUILDER, ModBlocks.LANDMARK, ModBlocks.TELEPORTER, ModBlocks.PROJECTOR, ModBlocks.DISTILLATION_TOWER, ModBlocks.MIXING_TANK, ModBlocks.REFINERY, ModBlocks.DIESEL_ENGINE, ModBlocks.STEAM_TURBINE, ModBlocks.WIND_TURBINE, ModBlocks.VOID_WHEEL, ModBlocks.LAVA_WHEEL, ModBlocks.COOLING_TOWER, ModBlocks.WATER_TURBINE, ModBlocks.REACTOR_CASING, ModBlocks.REACTOR, ModBlocks.URANIUM_ORE, ModBlocks.DEEPSLATE_URANIUM_ORE)
            .map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<BlockItem> CULTIVATOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CULTIVATOR);
    /** What its tower is made of. */
    public static final List<DeferredItem<BlockItem>> CULTIVATOR_PARTS = Stream.of(ModBlocks.WAXED_ADOBE_BRICKS, ModBlocks.DIFFUSER, ModBlocks.ENERGY_HATCH, ModBlocks.ITEM_HATCH, ModBlocks.HYGROMETER,
            ModBlocks.ACIDITY_SENSOR, ModBlocks.CULTIVATOR_MOTOR).map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<BlockItem> ASPHALT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT), ASPHALT_SLAB = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ASPHALT_SLAB);
    public static final DeferredItem<ManualItem> MANUAL = ModRegistries.ITEMS.registerItem("manual", ManualItem::new);
    public static final DeferredItem<DynamiteItem> DYNAMITE = ModRegistries.ITEMS.registerItem("dynamite", p -> new DynamiteItem(p, false));
    public static final DeferredItem<DynamiteItem> STICKY_DYNAMITE = ModRegistries.ITEMS.registerItem("sticky_dynamite", p -> new DynamiteItem(p, true));
    public static final List<DeferredItem<DynamiteItem>> DYNAMITES = List.of(DYNAMITE, STICKY_DYNAMITE);
    public static final List<DeferredItem<BlockItem>> CHARGES = Stream.of(ModBlocks.THERMITE, ModBlocks.INDUSTRIAL_TNT, ModBlocks.NUKE, ModBlocks.SEALED_CHARGE).map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<WrenchItem> WRENCH = ModRegistries.ITEMS.registerItem("wrench", WrenchItem::new);
    public static final DeferredItem<LinkingToolItem> LINKING_TOOL = ModRegistries.ITEMS.registerItem("linking_tool", LinkingToolItem::new);
    /** Found by the macerator in other ores. */
    public static final DeferredItem<BlockItem> SUPERCONDUCTING_CABLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SUPERCONDUCTING_CABLE);
    /** For battery cells. */
    public static final DeferredItem<Item> SODIUM = ModRegistries.ITEMS.registerSimpleItem("sodium"), LITHIUM = ModRegistries.ITEMS.registerSimpleItem("lithium");
    public static final DeferredItem<BlockItem> GEOTHERMAL_WELL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GEOTHERMAL_WELL), HEAT_EXCHANGER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.HEAT_EXCHANGER),
            WELL_PIPE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WELL_PIPE);
    public static final DeferredItem<BlockItem> EVAPORATOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.EVAPORATOR), MIRROR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MIRROR);
    public static final DeferredItem<BlockItem> SOLAR_TOWER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SOLAR_TOWER), HELIOSTAT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.HELIOSTAT);
    public static final DeferredItem<Item> COBALT_DUST = ModRegistries.ITEMS.registerSimpleItem("cobalt_dust");
    public static final DeferredItem<Item> NEODYMIUM_DUST = ModRegistries.ITEMS.registerSimpleItem("neodymium_dust");
    public static final DeferredItem<Item> COBALT_MAGNET = ModRegistries.ITEMS.registerSimpleItem("cobalt_magnet");
    public static final DeferredItem<Item> NEODYMIUM_MAGNET = ModRegistries.ITEMS.registerSimpleItem("neodymium_magnet");
    public static final List<DeferredItem<Item>> MAGNETS = List.of(COBALT_DUST, COBALT_MAGNET, NEODYMIUM_DUST, NEODYMIUM_MAGNET);
    public static final DeferredItem<Item> RAW_URANIUM = ModRegistries.ITEMS.registerSimpleItem("raw_uranium");
    public static final DeferredItem<Item> CRUSHED_URANIUM = ModRegistries.ITEMS.registerSimpleItem("crushed_uranium");
    public static final DeferredItem<Item> URANIUM_INGOT = ModRegistries.ITEMS.registerSimpleItem("uranium_ingot");
    public static final DeferredItem<Item> EMPTY_FUEL_ROD = ModRegistries.ITEMS.registerSimpleItem("empty_fuel_rod");
    public static final DeferredItem<FuelRodItem> FUEL_ROD = ModRegistries.ITEMS.registerItem("fuel_rod", FuelRodItem::new);
    public static final DeferredItem<Item> COOLANT_CHANNEL = ModRegistries.ITEMS.registerSimpleItem("coolant_channel");
    public static final DeferredItem<Item> NEUTRON_REFLECTOR = ModRegistries.ITEMS.registerSimpleItem("neutron_reflector");
    /** Everything around the reactor that isn't a block. */
    public static final List<DeferredItem<BlockItem>> REINFORCED = Stream.of(ModBlocks.HARDENED_GLASS, ModBlocks.REINFORCED_STONE, ModBlocks.REINFORCED_GLASS, ModBlocks.WORLD_ANCHOR)
            .map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();

    public static final DeferredItem<WeatherRocketItem> SUNSHINE_ROCKET = ModRegistries.ITEMS.registerItem("sunshine_rocket", p -> new WeatherRocketItem(p, false));
    public static final DeferredItem<SatelliteItem> LASER_SATELLITE = ModRegistries.ITEMS.registerItem("laser_satellite", SatelliteItem::new);
    /** For the {@link ModBlocks#RADIO_TELESCOPE}. */
    public static final DeferredItem<Item> GOLDEN_RECORD = ModRegistries.ITEMS.registerSimpleItem("golden_record", new Item.Properties().stacksTo(16));
    public static final DeferredItem<TargetMarkerItem> TARGET_MARKER = ModRegistries.ITEMS.registerItem("target_marker", TargetMarkerItem::new);
    public static final DeferredItem<BlackHoleItem> BLACK_HOLE = ModRegistries.ITEMS.registerItem("black_hole", BlackHoleItem::new, new Item.Properties().stacksTo(16).rarity(Rarity.EPIC));
    public static final DeferredItem<WeatherRocketItem> STORM_ROCKET = ModRegistries.ITEMS.registerItem("storm_rocket", p -> new WeatherRocketItem(p, true));
    public static final DeferredItem<BlockItem> GARLAND_HOOK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GARLAND_HOOK);
    public static final DeferredItem<BlockItem> FOUNTAIN_JET = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FOUNTAIN_JET, DyedBlock.item());
    public static final DeferredItem<BlockItem> LASER_PROJECTOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LASER_PROJECTOR, DyedBlock.item());
    public static final DeferredItem<BlockItem> DART_BOARD = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DART_BOARD), BOWLING_PINS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BOWLING_PINS);
    public static final DeferredItem<BlockItem> GALLERY = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GALLERY), POP_UP_TARGET = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.POP_UP_TARGET);
    public static final DeferredItem<DartItem> DART = ModRegistries.ITEMS.registerItem("dart", DartItem::new);
    public static final DeferredItem<BlockItem> GOLF_GREEN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GOLF_GREEN), GOLF_HOLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GOLF_HOLE, DyedBlock.item());
    public static final DeferredItem<GolfBallItem> GOLF_BALL = ModRegistries.ITEMS.registerItem("golf_ball", p -> new GolfBallItem(p.stacksTo(1)));
    public static final DeferredItem<BlockItem> DRAUGHTS_TABLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DRAUGHTS_TABLE);
    public static final DeferredItem<BlockItem> TELESCOPE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TELESCOPE);
    public static final DeferredItem<BlockItem> PERISCOPE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PERISCOPE);
    public static final DeferredItem<BlockItem> PERISCOPE_TUBE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PERISCOPE_TUBE);
    public static final DeferredItem<BlockItem> ORRERY = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ORRERY);
    public static final DeferredItem<BlockItem> STREET_LAMP = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STREET_LAMP);
    public static final DeferredItem<BlockItem> LIGHTHOUSE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LIGHTHOUSE, DyedBlock.item());
    public static final DeferredItem<GolfClubItem> GOLF_CLUB = ModRegistries.ITEMS.registerItem("golf_club", p -> new GolfClubItem(p.stacksTo(1)));
    public static final DeferredItem<BowlingBallItem> BOWLING_BALL = ModRegistries.ITEMS.registerItem("bowling_ball", p -> new BowlingBallItem(p.stacksTo(1)));
    public static final DeferredItem<BlockItem> ARCADE_MACHINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ARCADE_MACHINE);
    public static final DeferredItem<BlockItem> CLAW_MACHINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CLAW_MACHINE);
    public static final DeferredItem<ConfettiItem> CONFETTI = ModRegistries.ITEMS.registerItem("confetti", ConfettiItem::new);
    public static final DeferredItem<FlareItem> FLARE = ModRegistries.ITEMS.registerItem("flare", p -> new FlareItem(p.stacksTo(16)));
    public static final DeferredItem<GarlandItem> STRING_LIGHTS = ModRegistries.ITEMS.registerItem("string_lights", p -> new GarlandItem(true, p));
    public static final DeferredItem<GarlandItem> BUNTING = ModRegistries.ITEMS.registerItem("bunting", p -> new GarlandItem(false, p));
    public static final DeferredItem<BlockItem> CABLE_CAR_STATION = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CABLE_CAR_STATION), CABLE_PYLON = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CABLE_PYLON);
    public static final DeferredItem<RopeItem> STEEL_ROPE = ModRegistries.ITEMS.registerItem("steel_rope", p -> new RopeItem("cable_car", p));
    public static final DeferredItem<BlockItem> ZIP_POST = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ZIP_POST);
    public static final DeferredItem<RopeItem> ZIP_ROPE = ModRegistries.ITEMS.registerItem("zip_rope", p -> new RopeItem("zip_line", p));
    public static final DeferredItem<BlockItem> TELEGRAPH = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TELEGRAPH);
    public static final DeferredItem<BlockItem> TELEGRAPH_POLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TELEGRAPH_POLE);
    public static final DeferredItem<RopeItem> TELEGRAPH_WIRE = ModRegistries.ITEMS.registerItem("telegraph_wire", p -> new RopeItem("telegraph", p));
    public static final DeferredItem<RopeBridgeItem> ROPE_BRIDGE = ModRegistries.ITEMS.registerItem("rope_bridge", RopeBridgeItem::new);
    public static final DeferredItem<BlockItem> POWER_POLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.POWER_POLE);
    public static final DeferredItem<RopeItem> POWER_LINE = ModRegistries.ITEMS.registerItem("power_line", p -> new RopeItem("power_line", p));
    /** Light enough to hang over much longer spans. */
    public static final DeferredItem<RopeItem> ALUMINIUM_LINE = ModRegistries.ITEMS.registerItem("aluminium_line", p -> new RopeItem("power_line", p));
    public static final DeferredItem<VehicleItem<Steamboat>> STEAMBOAT = ModRegistries.ITEMS.registerItem("steamboat", p -> new VehicleItem<>(ModEntities.STEAMBOAT, ClipContext.Fluid.ANY, p));
    public static final DeferredItem<VehicleItem<Bicycle>> BICYCLE = ModRegistries.ITEMS.registerItem("bicycle", p -> new VehicleItem<>(ModEntities.BICYCLE, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<RoadCar>> ROAD_CAR = ModRegistries.ITEMS.registerItem("road_car", p -> new VehicleItem<>(ModEntities.ROAD_CAR, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Bulldozer>> BULLDOZER = ModRegistries.ITEMS.registerItem("bulldozer", p -> new VehicleItem<>(ModEntities.BULLDOZER, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Excavator>> EXCAVATOR = ModRegistries.ITEMS.registerItem("excavator", p -> new VehicleItem<>(ModEntities.EXCAVATOR, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Hovercraft>> HOVERCRAFT = ModRegistries.ITEMS.registerItem("hovercraft", p -> new VehicleItem<>(ModEntities.HOVERCRAFT, ClipContext.Fluid.ANY, p));
    public static final DeferredItem<VehicleItem<Walker>> WALKER = ModRegistries.ITEMS.registerItem("walker", p -> new VehicleItem<>(ModEntities.WALKER, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Biplane>> BIPLANE = ModRegistries.ITEMS.registerItem("biplane", p -> new VehicleItem<>(ModEntities.BIPLANE, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Helicopter>> HELICOPTER = ModRegistries.ITEMS.registerItem("helicopter", p -> new VehicleItem<>(ModEntities.HELICOPTER, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Mower>> MOWER = ModRegistries.ITEMS.registerItem("mower", p -> new VehicleItem<>(ModEntities.MOWER, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<WreckingCrane>> WRECKING_CRANE = ModRegistries.ITEMS.registerItem("wrecking_crane", p -> new VehicleItem<>(ModEntities.WRECKING_CRANE, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Tractor>> TRACTOR = ModRegistries.ITEMS.registerItem("tractor", p -> new VehicleItem<>(ModEntities.TRACTOR, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Motorbike>> MOTORBIKE = ModRegistries.ITEMS.registerItem("motorbike", p -> new VehicleItem<>(ModEntities.MOTORBIKE, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<MonsterTruck>> MONSTER_TRUCK = ModRegistries.ITEMS.registerItem("monster_truck", p -> new VehicleItem<>(ModEntities.MONSTER_TRUCK, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<FireEngine>> FIRE_ENGINE = ModRegistries.ITEMS.registerItem("fire_engine", p -> new VehicleItem<>(ModEntities.FIRE_ENGINE, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Forklift>> FORKLIFT = ModRegistries.ITEMS.registerItem("forklift", p -> new VehicleItem<>(ModEntities.FORKLIFT, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Trailer>> TRAILER = ModRegistries.ITEMS.registerItem("trailer", p -> new VehicleItem<>(ModEntities.TRAILER, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<Caravan>> CARAVAN = ModRegistries.ITEMS.registerItem("caravan", p -> new VehicleItem<>(ModEntities.CARAVAN, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<BlockItem> LAWN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LAWN);
    public static final DeferredItem<VehicleItem<Sledge>> SLEDGE = ModRegistries.ITEMS.registerItem("sledge", p -> new VehicleItem<>(ModEntities.SLEDGE, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<VehicleItem<BumperCar>> BUMPER_CAR = ModRegistries.ITEMS.registerItem("bumper_car", p -> new VehicleItem<>(ModEntities.BUMPER_CAR, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<SkatesItem> SKATES = ModRegistries.ITEMS.registerItem("skates", SkatesItem::new);
    public static final DeferredItem<SnowballGunItem> SNOWBALL_GUN = ModRegistries.ITEMS.registerItem("snowball_gun", SnowballGunItem::new);
    public static final DeferredItem<VehicleItem<Airship>> AIRSHIP = ModRegistries.ITEMS.registerItem("airship", p -> new VehicleItem<>(ModEntities.AIRSHIP, ClipContext.Fluid.NONE, p));
    public static final DeferredItem<EmptyBalloonItem> EMPTY_BALLOON = ModRegistries.ITEMS.registerItem("empty_balloon", EmptyBalloonItem::new);
    public static final DeferredItem<GasBalloonItem> BALLOON = ModRegistries.ITEMS.registerItem("balloon", GasBalloonItem::new);
    public static final DeferredItem<KiteItem> KITE = ModRegistries.ITEMS.registerItem("kite", p -> new KiteItem(p.stacksTo(1)));
    public static final DeferredItem<BalsaGliderItem> BALSA_GLIDER = ModRegistries.ITEMS.registerItem("balsa_glider", p -> new BalsaGliderItem(p.stacksTo(1)));
    public static final DeferredItem<BalloonItem> HOT_AIR_BALLOON = ModRegistries.ITEMS.registerItem("hot_air_balloon", BalloonItem::new);
    public static final DeferredItem<BlockItem> GAUGE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GAUGE);
    public static final List<DeferredItem<BlockItem>> NEON_TUBES = ModBlocks.NEON_TUBES.values().stream().map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<BlockItem> BARBED_WIRE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BARBED_WIRE);
    public static final DeferredItem<BlockItem> LAND_MINE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LAND_MINE);
    public static final List<DeferredItem<BlockItem>> REDSTONE_CABLES = ModBlocks.REDSTONE_CABLES.values().stream().map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<BlockItem> LOGIC_PLATE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LOGIC_PLATE);
    public static final DeferredItem<BlockItem> WATCHER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WATCHER);
    public static final DeferredItem<BlockItem> STEP_CONTROLLER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEP_CONTROLLER);
    public static final DeferredItem<BlockItem> HOURGLASS = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.HOURGLASS);
    public static final DeferredItem<DisplayBoardItem> DISPLAY_BOARD = ModRegistries.ITEMS.registerItem("display_board", DisplayBoardItem::new);
    public static final DeferredItem<BlockItem> MAP_BOARD = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MAP_BOARD);
    public static final DeferredItem<BlockItem> NOTICE_BOARD = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.NOTICE_BOARD);
    public static final DeferredItem<BlockItem> ALARM = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ALARM);
    public static final DeferredItem<BlockItem> TOWER_BELL = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TOWER_BELL);
    public static final DeferredItem<BlockItem> STATION_CLOCK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STATION_CLOCK);
    public static final DeferredItem<BlockItem> CUCKOO_CLOCK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CUCKOO_CLOCK);
    public static final DeferredItem<BlockItem> KEYPAD = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.KEYPAD);
    public static final DeferredItem<DoubleHighBlockItem> STEEL_DOOR = ModRegistries.ITEMS.registerItem("steel_door", p -> new DoubleHighBlockItem(ModBlocks.STEEL_DOOR.get(), p));
    public static final DeferredItem<BlockItem> VAULT_DOOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.VAULT_DOOR);
    public static final DeferredItem<BlockItem> STEEL_TRAPDOOR = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEEL_TRAPDOOR);
    public static final DeferredItem<BlockItem> RADIO = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.RADIO);
    public static final DeferredItem<PagerItem> PAGER = ModRegistries.ITEMS.registerItem("pager", PagerItem::new);
    public static final DeferredItem<RemoteItem> REMOTE = ModRegistries.ITEMS.registerItem("remote", RemoteItem::new);
    public static final DeferredItem<LineTesterItem> LINE_TESTER = ModRegistries.ITEMS.registerItem("line_tester", LineTesterItem::new);
    public static final DeferredItem<CatwalkItem> CATWALK = ModRegistries.ITEMS.registerItem("catwalk", p -> new CatwalkItem(ModBlocks.CATWALK.get(), p));
    public static final List<DeferredItem<BlockItem>> MASONRY = ModBlocks.MASONRY.stream().flatMap(stone -> Stream.of(stone.stairs(), stone.slab(), stone.wall())).map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    /** The other factory blocks. */
    public static final List<DeferredItem<BlockItem>> FACTORY = Stream.concat(
            Stream.of(ModBlocks.STEEL_BEAM, ModBlocks.COPPER_SCAFFOLDING, ModBlocks.SHUTTER, ModBlocks.DRAWBRIDGE, ModBlocks.HAZARD_BLOCK, ModBlocks.FACTORY_WINDOW, ModBlocks.CHAIN_LINK_FENCE),
            ModBlocks.SHEETS.stream().flatMap(sheet -> Stream.of(sheet.block(), sheet.stairs(), sheet.slab()))).map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();

    public static final DeferredItem<Item> BRONZE_ROTOR = ModRegistries.ITEMS.registerSimpleItem("bronze_rotor", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> STEEL_ROTOR = ModRegistries.ITEMS.registerSimpleItem("steel_rotor", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> TITANIUM_ROTOR = ModRegistries.ITEMS.registerSimpleItem("titanium_rotor", new Item.Properties().stacksTo(1));
    public static final List<DeferredItem<? extends Item>> NUCLEAR = List.of(RAW_URANIUM, CRUSHED_URANIUM, URANIUM_INGOT, EMPTY_FUEL_ROD, FUEL_ROD, COOLANT_CHANNEL, NEUTRON_REFLECTOR, BRONZE_ROTOR, STEEL_ROTOR, TITANIUM_ROTOR);
    public static final DeferredItem<CartItem> TUNNEL_BORE = ModRegistries.ITEMS.registerItem("tunnel_bore", p -> new CartItem(ModEntities.TUNNEL_BORE, p));
    public static final DeferredItem<CartItem> LOCOMOTIVE = ModRegistries.ITEMS.registerItem("locomotive", p -> new CartItem(ModEntities.LOCOMOTIVE, p));
    public static final DeferredItem<CartItem> DIESEL_LOCOMOTIVE = ModRegistries.ITEMS.registerItem("diesel_locomotive", p -> new CartItem(ModEntities.DIESEL_LOCOMOTIVE, p));

    /** Ground bark; turns rotten flesh into leather. */
    public static final DeferredItem<Item> TANNING_AGENT = ModRegistries.ITEMS.registerSimpleItem("tanning_agent");
    public static final DeferredItem<BlockItem> WOODWORKING_BENCH = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WOODWORKING_BENCH);
    public static final DeferredItem<BlockItem> STORAGE_CABLE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_CABLE), STORAGE_INTERFACE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_INTERFACE);
    /** The terminal doesn't burn in lava, because all that it holds would be gone. */
    public static final DeferredItem<BlockItem> QUANTUM_STORAGE = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.QUANTUM_STORAGE, new Item.Properties().fireResistant().stacksTo(1)),
            STORAGE_UNIT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_UNIT), CRAFTING_PORT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CRAFTING_PORT),
            EXPORT_PORT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.EXPORT_PORT);
    public static final DeferredItem<BlockItem> STORE_DESK = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STORE_DESK);
    public static final DeferredItem<BlockItem> TABLE_LAMP = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TABLE_LAMP, DyedBlock.item());
    public static final DeferredItem<BlockItem> CHANDELIER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CHANDELIER, DyedBlock.item());
    public static final DeferredItem<BlockItem> SCARECROW = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SCARECROW, DyedBlock.item());
    public static final DeferredItem<BlockItem> LAVA_LAMP = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LAVA_LAMP, DyedBlock.item());
    public static final DeferredItem<BlockItem> WIND_CHIMES = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WIND_CHIMES);
    public static final DeferredItem<BlockItem> THEREMIN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.THEREMIN);
    public static final DeferredItem<PresentItem> PRESENT = ModRegistries.ITEMS.register("present", () -> new PresentItem(ModBlocks.PRESENT.get(), DyedBlock.item().stacksTo(1)));
    public static final DeferredItem<WrappingPaperItem> WRAPPING_PAPER = ModRegistries.ITEMS.registerItem("wrapping_paper", WrappingPaperItem::new);
    public static final DeferredItem<BlockItem> CURTAIN = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CURTAIN, DyedBlock.item());
    public static final List<DeferredItem<TwoWoodsItem>> WOODWORK = ModBlocks.WOODWORK.stream()
            .map(block -> ModRegistries.ITEMS.register(block.getId().getPath(), () -> new TwoWoodsItem(block.get(), new Item.Properties()))).toList();
    public static final DeferredItem<BlockItem> EXPORT_DEPOT = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.EXPORT_DEPOT);
    public static final List<DeferredItem<BlockItem>> TROPHIES = ModBlocks.TROPHIES.stream().map(trophy -> ModRegistries.ITEMS.registerSimpleBlockItem(trophy, new Item.Properties().rarity(Rarity.RARE))).toList();
    public static final DeferredItem<BlockItem> LOADING_STATION = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LOADING_STATION);
    public static final DeferredItem<BlockItem> WATER_TOWER = ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WATER_TOWER);
    /** The controller first. */
    public static final List<DeferredItem<BlockItem>> FUSION = Stream.of(ModBlocks.FUSION_REACTOR, ModBlocks.TITANIUM_SHELL, ModBlocks.FUSION_COIL, ModBlocks.ARC_FURNACE, ModBlocks.PARTICLE_COLLIDER, ModBlocks.RADIO_TELESCOPE, ModBlocks.ELECTROLYSIS_HALL, ModBlocks.ASTEROID_CATCHER, ModBlocks.INDUCTION_SPIRE, ModBlocks.ATMOSPHERE_SPIRE, ModBlocks.LEACHING_PLANT, ModBlocks.CRYSTAL_VAT, ModBlocks.CORE_LASER, ModBlocks.LASER_LENS, ModBlocks.SPACE_ELEVATOR, ModBlocks.ORBITAL_DOCK, ModBlocks.WARP_GATE, ModBlocks.SUPPLY_CANNON).map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<SupplyFlareItem> SUPPLY_FLARE = ModRegistries.ITEMS.register("supply_flare", () -> new SupplyFlareItem(ModBlocks.SUPPLY_POD.get(), new Item.Properties().stacksTo(16)));
    /** Seed press, fermenter, bio refinery and the generator that burns what they make. */
    public static final List<DeferredItem<BlockItem>> BIOFUEL = Stream.of(ModBlocks.SEED_PRESS, ModBlocks.FERMENTER, ModBlocks.BIO_REFINERY, ModBlocks.COMBUSTION_GENERATOR)
            .map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();
    public static final DeferredItem<ItemNameBlockItem> RAPESEED = ModRegistries.ITEMS.register("rapeseed", () -> new ItemNameBlockItem(ModBlocks.RAPESEED.get(), new Item.Properties()));
    /** Hot: no fire hurts for a while. */
    public static final DeferredItem<ItemNameBlockItem> FIRE_PEPPER = ModRegistries.ITEMS.register("fire_pepper", () -> new ItemNameBlockItem(ModBlocks.FIRE_PEPPER.get(), new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.3F).alwaysEdible().effect(() -> new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 600), 1).build())));
    public static final DeferredItem<ItemNameBlockItem> MOONBELL = ModRegistries.ITEMS.register("moonbell", () -> new ItemNameBlockItem(ModBlocks.MOONBELL.get(), new Item.Properties()));
    public static final DeferredItem<ItemNameBlockItem> SLIME_BULB = ModRegistries.ITEMS.register("slime_bulb", () -> new ItemNameBlockItem(ModBlocks.SLIME_BULB.get(), new Item.Properties()));
    public static final DeferredItem<ItemNameBlockItem> MARS_POTATO = ModRegistries.ITEMS.register("mars_potato", () -> new ItemNameBlockItem(ModBlocks.MARS_POTATO.get(), new Item.Properties()
            .food(new FoodProperties.Builder().nutrition(5).saturationModifier(0.6F).build())));
    public static final List<DeferredItem<ItemNameBlockItem>> ODD_CROPS = List.of(FIRE_PEPPER, MOONBELL, SLIME_BULB, MARS_POTATO);
    public static final DeferredItem<ItemNameBlockItem> FLAX_SEEDS = ModRegistries.ITEMS.register("flax_seeds",
            () -> new ItemNameBlockItem(ModBlocks.FLAX.get(), new Item.Properties()));
    /** Its own seed. */
    public static final DeferredItem<ItemNameBlockItem> RICE = ModRegistries.ITEMS.register("rice",
            () -> new ItemNameBlockItem(ModBlocks.RICE.get(), new Item.Properties()));
    public static final DeferredItem<Item> RICE_BREAD = ModRegistries.ITEMS.registerSimpleItem("rice_bread", new Item.Properties().food(Foods.BREAD));
    public static final DeferredItem<Item> RICE_BALL = ModRegistries.ITEMS.registerSimpleItem("rice_ball",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6F).fast().build()));

    public static final DeferredItem<Item> TIN_CAN = ModRegistries.ITEMS.registerSimpleItem("tin_can");
    /** Small and quick to eat, and the can is left. */
    public static final DeferredItem<Item> CANNED_FOOD = ModRegistries.ITEMS.registerItem("canned_food",
            p -> new Item(p.food(new FoodProperties.Builder().nutrition(CanningRecipe.NUTRITION).saturationModifier(0.6F).fast().usingConvertsTo(TIN_CAN).build())));

    /** Milled wheat; bakes into bread. */
    public static final DeferredItem<Item> FLOUR = ModRegistries.ITEMS.registerSimpleItem("flour");
    /** Shafts, gearboxes, clutches, then the machines: the order of the creative tab. */
    public static final List<DeferredItem<BlockItem>> KINETIC = kinetic();

    public static final List<DeferredItem<TankItem>> TANKS = ModBlocks.TANKS.values().stream()
            .map(b -> ModRegistries.ITEMS.registerItem(b.getId().getPath(), p -> new TankItem(b.get(), p))).toList();
    public static final List<DeferredItem<CrateItem>> CRATES = ModBlocks.CRATES.values().stream()
            .map(b -> ModRegistries.ITEMS.registerItem(b.getId().getPath(), p -> new CrateItem(b.get(), p))).toList();
    public static final List<DeferredItem<BlockItem>> METAL_CHESTS =
            ModBlocks.METAL_CHESTS.values().stream().map(ModRegistries.ITEMS::registerSimpleBlockItem).toList();

    private static List<DeferredItem<BlockItem>> kinetic() {
        List<DeferredItem<BlockItem>> items = new ArrayList<>();
        for (KineticMaterial material : KineticMaterial.values()) {
            items.add(ModRegistries.ITEMS.register(material.prefix + "_shaft", () -> new ShaftLineItem(ModBlocks.SHAFTS.get(material).get(), new Item.Properties())));
            items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.GEARBOXES.get(material)));
            items.add(ModRegistries.ITEMS.register(material.prefix + "_clutch", () -> new ShaftLineItem(ModBlocks.CLUTCHES.get(material).get(), new Item.Properties())));
        }
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WATER_WHEEL));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.HORSE_MILL));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TREADWHEEL));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WINDMILL));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SAW));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BELLOWS));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MILLSTONE));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WORKBENCH));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.AGITATED_VAT));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ACTUATOR));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.CONVEYOR_BELT));
        items.add(ModRegistries.ITEMS.register("inclined_belt", () -> new InclinedBeltItem(ModBlocks.INCLINED_BELT.get(), new Item.Properties())));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BLOCK_BREAKER));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BLOCK_PLACER));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MECHANICAL_HAND));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.FAN));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WINCH));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.WEIGHT_DRUM));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.ESCAPEMENT));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BOILER));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SMOKESTACK));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEAM_HOOD));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SINTER));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.MINERAL_TRAP));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DREDGE));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SMOKER_STONE));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.SALT_CRUST));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PEAT));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DRIED_PEAT));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.LARGE_BOILER));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEEL_BOILER));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STEAM_ENGINE));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.BEAM_ENGINE));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.TRIP_HAMMER));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.STAMP_MILL));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.PUMP));
        items.add(ModRegistries.ITEMS.registerSimpleBlockItem(ModBlocks.DRILL));
        return List.copyOf(items);
    }

    private static DeferredItem<PoweredArmorItem> suit(String name, PoweredSuit.Tier tier, ArmorItem.Type type) {
        return ModRegistries.ITEMS.registerItem(name, p -> new PoweredArmorItem(tier, type, p));
    }

    private static DeferredItem<TeaItem> tea(String name, int colour, MobEffectInstance... effects) {
        return ModRegistries.ITEMS.registerItem(name, p -> new TeaItem(colour, p.stacksTo(16).food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.1F).alwaysEdible().usingConvertsTo(CUP).build()), effects));
    }

    private static <B extends Block> Map<Fruit, DeferredItem<BlockItem>> perFruit(Map<Fruit, DeferredBlock<B>> blocks) {
        Map<Fruit, DeferredItem<BlockItem>> items = new EnumMap<>(Fruit.class);
        blocks.forEach((fruit, block) -> items.put(fruit, ModRegistries.ITEMS.registerSimpleBlockItem(block)));
        return items;
    }

    private static DeferredItem<FrameItem> frame(String name, int bonus, boolean insulates, int combs) {
        return ModRegistries.ITEMS.registerItem(name, properties -> new FrameItem(bonus, insulates, properties), new Item.Properties().durability(combs));
    }

    private static Map<BeeBreed, DeferredItem<Item>> combs() {
        Map<BeeBreed, DeferredItem<Item>> combs = new EnumMap<>(BeeBreed.class);
        for (BeeBreed breed : BeeBreed.values()) {
            if (breed != BeeBreed.MEADOW) {
                combs.put(breed, ModRegistries.ITEMS.registerSimpleItem(breed.id + "_comb"));
            }
        }
        return combs;
    }

    private static Map<BeeBreed, DeferredItem<SwarmItem>> swarms() {
        Map<BeeBreed, DeferredItem<SwarmItem>> swarms = new EnumMap<>(BeeBreed.class);
        for (BeeBreed breed : BeeBreed.values()) {
            swarms.put(breed, ModRegistries.ITEMS.registerItem(breed.id + "_swarm", properties -> new SwarmItem(breed, properties)));
        }
        return swarms;
    }

    private ModItems() {}

    static void init() {}
}
