package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.content.bees.BeeBreed;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.moon.Moon;
import io.github.nishiki001.rttc.content.moon.Rocket;
import io.github.nishiki001.rttc.registry.ModTriggers;
import net.minecraft.advancements.critereon.LocationPredicate;
import net.minecraft.advancements.critereon.PlayerTrigger;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.storage.ChestMetal;
import io.github.nishiki001.rttc.content.storage.CrateMaterial;
import io.github.nishiki001.rttc.content.worldgen.Ruins;
import io.github.nishiki001.rttc.multiblock.MultiblockTrigger;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.EntityEquipmentPredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.advancements.critereon.LootTableTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** One tab that follows the progression in the wiki. Each one says what to do next, and its texts go into the language file. */
final class ModAdvancements implements AdvancementProvider.AdvancementGenerator {
    private record Entry(String name, String parent, ItemLike icon, AdvancementType type, Criterion<?> criterion, String title, String description) {
        String key(String part) {
            return "advancements.rttc." + this.name + "." + part;
        }
    }

    private static final String ROOT = "root";

    private static List<Entry> entries() {
        return List.of(
                task(ROOT, "", ModItems.FLINT_PICKAXE, has(ItemTags.LOGS), "RTTC", "Punch a tree"),
                task("flint_pickaxe", ROOT, ModItems.FLINT_PICKAXE, has(ModItems.FLINT_PICKAXE), "Rock Bottom", "Dig up flint from gravel and make a flint pickaxe"),
                task("farming", ROOT, ModItems.RICE, has(ModItems.FLAX_SEEDS, ModItems.RICE), "Something in the Grass", "Find flax seeds or rice in tall grass"),
                task("volcano", "farming", ModItems.VOLCANIC_SOIL, has(ModItems.VOLCANIC_SOIL), "Sleeping Giant", "Climb a volcano and bring back its soil"),
                task("fire_starter", "flint_pickaxe", ModItems.FIRE_STARTER, has(ModItems.FIRE_STARTER), "Rub Two Sticks Together", "Make a fire starter"),
                task("charcoal", "fire_starter", Items.CHARCOAL, has(Items.CHARCOAL), "Slow Burn", "Get charcoal from a furnace or a charcoal pit"),
                task("peat", "charcoal", ModBlocks.DRIED_PEAT, has(ModBlocks.DRIED_PEAT), "Turf War", "Dry a piece of peat in the sun"),
                task("adobe_brick", "flint_pickaxe", ModItems.ADOBE_BRICK, has(ModItems.ADOBE_BRICK, ModItems.ADOBE_BRICKS), "Mud Pie", "Mix clay with sand and bake it into an adobe brick"),
                task("bloomery", "adobe_brick", ModItems.BLOOMERY, MultiblockTrigger.finished(ModBlocks.BLOOMERY.get()), "Brick by Brick", "Build a whole bloomery and look inside"),
                goal("iron", "bloomery", Items.IRON_INGOT, has(Items.IRON_INGOT), "The Iron Age", "Smelt raw iron with charcoal in the bloomery"),
                task("plate", "iron", ModItems.IRON_PLATE, has(ModTags.IRON_PLATES), "Flat Out", "Hammer 2 iron ingots into a plate"),
                task("line_tester", "plate", ModItems.LINE_TESTER, has(ModItems.LINE_TESTER), "Follow the Line", "Make a line tester, and find out where that pipe goes"),
                task("crate", "root", ModBlocks.CRATES.get(CrateMaterial.WOOD), has(ModBlocks.CRATES.values().toArray(ItemLike[]::new)), "Boxed In", "Make a crate for all that cobblestone"),
                task("metal_chest", "plate", ModBlocks.METAL_CHESTS.get(ChestMetal.IRON), has(ModBlocks.METAL_CHESTS.values().toArray(ItemLike[]::new)),
                        "More Room", "Make a chest from metal plates"),
                task("water_wheel", "iron", ModBlocks.WATER_WHEEL, placed(ModBlocks.WATER_WHEEL.get()), "Go With the Flow", "Put a water wheel in flowing water"),
                task("horse_mill", "iron", ModBlocks.HORSE_MILL, placed(ModBlocks.HORSE_MILL.get()), "One Horsepower", "Set up a horse mill and lead an animal to it"),
                task("treadwheel", "horse_mill", ModBlocks.TREADWHEEL, placed(ModBlocks.TREADWHEEL.get()), "Working the Night Shift", "Set up a treadwheel for a monster"),
                task("bicycle", "iron", ModItems.BICYCLE, has(ModItems.BICYCLE), "Two Wheels Good", "Build a bicycle"),
                task("handcar", "iron", ModItems.HANDCAR, has(ModItems.HANDCAR), "Put Your Back into It", "Build a handcar"),
                task("snow_plough", "handcar", ModItems.SNOW_PLOUGH, has(ModItems.SNOW_PLOUGH), "The Show Must Go On", "Build a snow plough"),
                task("saw", "water_wheel", ModBlocks.SAW, placed(ModBlocks.SAW.get()), "Six Planks a Log", "Set up a saw and turn it with a shaft"),
                task("dynamite", "iron", ModItems.DYNAMITE, has(ModItems.DYNAMITE), "Fire in the Hole", "Make dynamite, and mind your fingers"),
                task("flare", "dynamite", ModItems.FLARE, has(ModItems.FLARE), "Over Here!", "Make signal flares, so that your friends find you"),
                task("oil", "iron", ModFluids.OIL.bucket, has(ModFluids.OIL.bucket), "Black Gold", "Find an oil well and fill a bucket"),
                task("distillation_tower", "oil", ModBlocks.DISTILLATION_TOWER, MultiblockTrigger.finished(ModBlocks.DISTILLATION_TOWER.get()), "Refined Taste", "Build a whole distillation tower"),
                task("refinery", "distillation_tower", ModBlocks.REFINERY, MultiblockTrigger.finished(ModBlocks.REFINERY.get()), "It Is Rocket Science", "Build a whole refinery, for rocket fuel"),
                goal("diesel_engine", "distillation_tower", ModBlocks.DIESEL_ENGINE, MultiblockTrigger.finished(ModBlocks.DIESEL_ENGINE.get()), "Suck, Squeeze, Bang, Blow", "Build a whole diesel engine"),
                task("diesel_locomotive", "distillation_tower", ModItems.DIESEL_LOCOMOTIVE, has(ModItems.DIESEL_LOCOMOTIVE), "End of an Era", "Build a diesel locomotive"),
                task("drawbridge", "iron", ModBlocks.DRAWBRIDGE, placed(ModBlocks.DRAWBRIDGE.get()), "None Shall Pass", "Build a drawbridge"),
                task("shutter", "iron", ModBlocks.SHUTTER, placed(ModBlocks.SHUTTER.get()), "Open for Business", "Give your factory a roller shutter"),
                task("asphalt", "distillation_tower", ModItems.ASPHALT, placed(ModBlocks.ASPHALT.get()), "Life in the Fast Lane", "Pave a road"),
                task("world_anchor", "iron", ModBlocks.WORLD_ANCHOR, placed(ModBlocks.WORLD_ANCHOR.get()), "Don't Go Away", "Keep a place loaded with a world anchor"),
                task("store_desk", "crate", ModBlocks.STORE_DESK, placed(ModBlocks.STORE_DESK.get()), "It Must Be Here Somewhere", "Put a store desk next to your chests"),
                task("raid", "plate", ModItems.RAID_SIREN, ModTriggers.RAID.get().createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())), "They Started It", "Hold off a raid that you have called with a raid siren"),
                task("last_raid", "raid", Items.WITHER_SKELETON_SKULL, ModTriggers.LAST_RAID.get().createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())), "Is That All?", "Hold off a raid of level 10"),
                task("workbench", "saw", ModBlocks.WORKBENCH, placed(ModBlocks.WORKBENCH.get()), "Hands Free", "Let a shaft do the crafting"),
                task("bellows", "water_wheel", ModBlocks.BELLOWS, placed(ModBlocks.BELLOWS.get()), "Hot Air", "Set up bellows for the bloomery. They need an air hatch"),
                task("millstone", "water_wheel", ModBlocks.MILLSTONE, placed(ModBlocks.MILLSTONE.get()), "The Daily Grind", "Set up a millstone"),
                task("newspaper", "water_wheel", ModItems.NEWSPAPER, has(ModItems.NEWSPAPER), "Hot off the Press", "Print a newspaper. You may be in it soon"),
                task("agitated_vat", "millstone", ModBlocks.AGITATED_VAT, placed(ModBlocks.AGITATED_VAT.get()), "No Cows Needed", "Set up an agitated vat to make leather from rotten flesh"),
                task("windmill", "water_wheel", ModBlocks.WINDMILL, placed(ModBlocks.WINDMILL.get()), "Up in the Air", "Put up a windmill, the higher the better"),
                task("weight_drum", "millstone", ModBlocks.WEIGHT_DRUM, placed(ModBlocks.WEIGHT_DRUM.get()), "What Goes Up", "Hang a weight drum over a deep shaft"),
                task("kite", "windmill", ModItems.KITE, has(ModItems.KITE), "Go Fly a Kite", "Make a kite. It tells you where a windmill is worth it"),
                task("balsa_glider", "kite", ModItems.BALSA_GLIDER, has(ModItems.BALSA_GLIDER), "To Infinity and Behind a Tree", "Make a balsa glider and throw it"),
                task("tin", "iron", ModItems.TIN_INGOT, has(ModTags.TIN_INGOTS), "Tin Can Do", "Find tin ore and smelt it"),
                task("crucible", "windmill", ModItems.CRUCIBLE, MultiblockTrigger.finished(ModBlocks.CRUCIBLE.get()), "Melting Pot", "Build a whole crucible and look inside"),
                goal("bronze", "crucible", ModItems.BRONZE_INGOT, has(ModTags.BRONZE_INGOTS), "Better Together", "Melt 3 copper and 1 tin into bronze"),
                task("boiler", "bronze", ModBlocks.BOILER, placed(ModBlocks.BOILER.get()), "Under Pressure", "Set up a boiler"),
                task("hot_spring", "boiler", ModBlocks.STEAM_HOOD, placed(ModBlocks.STEAM_HOOD.get()), "Old Faithful", "Put a steam hood over the vent of a hot spring"),
                task("safety_lamp", "hot_spring", ModItems.SAFETY_LAMP, has(ModItems.SAFETY_LAMP), "Canary", "Make a safety lamp before you go deep with a torch"),
                task("mineral_trap", "hot_spring", ModBlocks.MINERAL_TRAP, placed(ModBlocks.MINERAL_TRAP.get()), "Twenty Fathoms Down", "Put a mineral trap on a black smoker in the deep sea"),
                goal("dredge", "saw", ModBlocks.DREDGE, MultiblockTrigger.finished(ModBlocks.DREDGE.get()), "Bottom Line", "Build a whole dredge at the water"),
                task("salt", "crucible", ModItems.SALT, has(ModItems.SALT), "With a Grain of", "Dig up salt on a salt flat in a dry land"),
                task("smokestack", "boiler", ModBlocks.SMOKESTACK, placed(ModBlocks.SMOKESTACK.get()), "Industrial Skyline", "Put up a smokestack"),
                goal("steam_engine", "boiler", ModBlocks.STEAM_ENGINE, placed(ModBlocks.STEAM_ENGINE.get()), "Full Steam Ahead", "Set up a steam engine next to a boiler"),
                task("trip_hammer", "steam_engine", ModBlocks.TRIP_HAMMER, MultiblockTrigger.finished(ModBlocks.TRIP_HAMMER.get()), "Stop! Hammer Time", "Build a whole trip hammer and look how it is doing. It makes 2 plates from 3 ingots"),
                task("large_boiler", "steam_engine", ModBlocks.LARGE_BOILER, MultiblockTrigger.finished(ModBlocks.LARGE_BOILER.get()), "Room for Eight", "Build a whole large bronze boiler and look how it is doing"),
                task("steam_bloomery", "boiler", ModBlocks.STEAM_BLOOMERY, MultiblockTrigger.finished(ModBlocks.STEAM_BLOOMERY.get()), "Blowing Off Steam", "Build a whole steam bloomery and look inside"),
                task("steam_crucible", "boiler", ModBlocks.STEAM_CRUCIBLE, MultiblockTrigger.finished(ModBlocks.STEAM_CRUCIBLE.get()), "Nothing Wasted", "Build a whole steam crucible, which makes 3 bronze instead of 2"),
                task("pump", "steam_engine", ModBlocks.PUMP, placed(ModBlocks.PUMP.get()), "Never Carry a Bucket", "Set up a pump to fill the boiler"),
                task("fluid_valve", "pump", ModItems.FLUID_VALVE, placed(ModBlocks.FLUID_VALVE.get()), "Under Control", "Put a valve between two fluid pipes"),
                task("fluid_spout", "pump", ModItems.FLUID_SPOUT, placed(ModBlocks.FLUID_SPOUT.get()), "Say When", "Put down a fluid spout"),
                goal("drill", "steam_engine", ModBlocks.DRILL, MultiblockTrigger.finished(ModBlocks.DRILL.get()), "Boring Work", "Build a whole steam drill, which finds all the ores around it"),
                task("coke_oven", "bronze", ModBlocks.COKE_OVEN, MultiblockTrigger.finished(ModBlocks.COKE_OVEN.get()), "Twice Baked", "Build a whole coke oven from kiln bricks and look how it is doing"),
                task("fire_clay", "coke_oven", ModItems.FIRE_CLAY, has(ModItems.FIRE_CLAY), "Playing with Fire", "Mix clay, brick dust and blaze powder or magma cream from the Nether into fire clay"),
                goal("steel", "fire_clay", ModItems.STEEL_INGOT, has(ModTags.STEEL_INGOTS), "Nerves of Steel", "Build a blast furnace and make steel from iron and coke"),
                goal("beam_engine", "steel", ModBlocks.BEAM_ENGINE, MultiblockTrigger.finished(ModBlocks.BEAM_ENGINE.get()), "Industrial Revolution", "Build a whole beam engine, as strong as eight steam engines"),
                task("steel_boiler", "steel", ModBlocks.STEEL_BOILER, MultiblockTrigger.finished(ModBlocks.STEEL_BOILER.get()), "Under Pressure", "Build a whole large steel boiler, enough for sixteen users"),
                task("stamp_mill", "coke_oven", ModBlocks.STAMP_MILL, MultiblockTrigger.finished(ModBlocks.STAMP_MILL.get()), "Stamp of Approval", "Build a whole stamp mill and look how it is doing. It makes 3 crushed ores from 2 raw ones"),
                task("flood_gate", "pump", ModItems.FLOOD_GATE, placed(ModBlocks.FLOOD_GATE.get()), "Instant Lake", "Set up a flood gate, the opposite of a pump"),
                task("level_crossing", "steam_engine", ModItems.LEVEL_CROSSING, placed(ModBlocks.LEVEL_CROSSING.get()), "Look Both Ways", "Put up a level crossing"),
                task("launch_pad", "steel", ModItems.LAUNCH_PAD, placed(ModBlocks.LAUNCH_PAD.get()), "Express Delivery", "Put down a launch pad and step on it"),
                task("locomotive", "steam_engine", ModItems.LOCOMOTIVE, has(ModItems.LOCOMOTIVE), "All Aboard", "Build a steam locomotive"),
                task("passenger_carriage", "locomotive", ModItems.PASSENGER_CARRIAGE, has(ModItems.PASSENGER_CARRIAGE), "Tickets, Please", "Build a passenger carriage"),
                task("dining_car", "passenger_carriage", ModItems.DINING_CAR, has(ModItems.DINING_CAR), "Dinner in the Diner", "Build a dining car"),
                task("steel_rail", "steel", ModItems.STEEL_RAIL, has(ModItems.STEEL_RAIL), "Full Steam Ahead", "Make steel rails, which are twice as fast"),
                goal("maglev_rail", "steel_rail", ModItems.MAGLEV_RAIL, has(ModItems.MAGLEV_RAIL), "No Wheels Needed", "Make Maglev Rails"),
                goal("tunnel_bore", "steel_rail", ModItems.TUNNEL_BORE, has(ModItems.TUNNEL_BORE), "Light at the End", "Build a tunnel bore"),
                task("dynamo", "steel", ModBlocks.DYNAMO, placed(ModBlocks.DYNAMO.get()), "It's Alive", "Put a dynamo on a shaft"),
                task("macerator", "dynamo", ModBlocks.MACERATOR, has(ModBlocks.MACERATOR), "Two for One", "Build a macerator, which makes two crushed ores of every raw one"),
                task("radio", "dynamo", ModItems.RADIO, placed(ModBlocks.RADIO.get()), "On the Air", "Set up a radio. It is lonely without a second one"),
                task("pager", "radio", ModItems.PAGER, has(ModItems.PAGER), "Always on Call", "Make a pager and tune it to a radio"),
                task("remote", "radio", ModItems.REMOTE, has(ModItems.REMOTE), "Open Sesame", "Make a remote control and tune it to a radio"),
                task("accumulator", "dynamo", ModItems.ACCUMULATOR, has(ModItems.ACCUMULATOR), "Fully Charged", "Build an accumulator"),
                task("lighthouse", "dynamo", ModItems.LIGHTHOUSE, placed(ModBlocks.LIGHTHOUSE.get()), "Way Home", "Put a lamp on a lighthouse"),
                goal("alternator", "dynamo", ModBlocks.ALTERNATOR, MultiblockTrigger.finished(ModBlocks.ALTERNATOR.get()), "High Voltage", "Build a whole alternator, and mind the 1000 V"),
                goal("terraformer", "accumulator", ModBlocks.TERRAFORMER, MultiblockTrigger.finished(ModBlocks.TERRAFORMER.get()), "Climate Change", "Build a terraformer, and choose your own weather"),
                task("transformer", "alternator", ModBlocks.TRANSFORMER, placed(ModBlocks.TRANSFORMER.get()), "More Than Meets the Eye", "Put down a transformer"),
                task("power_line", "accumulator", ModItems.POWER_LINE, placed(ModBlocks.POWER_POLE.get()), "High Tension", "Put up an insulator for a power line"),
                task("electricity_meter", "accumulator", ModBlocks.ELECTRICITY_METER, placed(ModBlocks.ELECTRICITY_METER.get()), "Who Left the Lights On?", "Put down an electricity meter"),
                task("keypad", "accumulator", ModItems.KEYPAD, placed(ModBlocks.KEYPAD.get()), "1234", "Protect something with a keypad"),
                task("vault_door", "steel", ModItems.VAULT_DOOR, placed(ModBlocks.VAULT_DOOR.get()), "Bank Holiday", "Build a vault door"),
                task("display_board", "accumulator", ModItems.DISPLAY_BOARD, placed(ModBlocks.DISPLAY_BOARD.get()), "Control Room", "Hang up a display board"),
                task("map_board", "display_board", ModItems.MAP_BOARD, placed(ModBlocks.MAP_BOARD.get()), "Fat Controller", "Hang up a rail map, and see where all your trains are"),
                task("notice_board", "root", ModItems.NOTICE_BOARD, placed(ModBlocks.NOTICE_BOARD.get()), "Writing on the Wall", "Hang up a notice board"),
                task("scrap_box", "dynamo", ModItems.SCRAP_BOX, has(ModItems.SCRAP_BOX), "One Man's Trash", "Make a scrap box from what a recycler leaves"),
                task("charging_pad", "accumulator", ModBlocks.CHARGING_PAD, placed(ModBlocks.CHARGING_PAD.get()), "Standing Charge", "Put down a charging pad"),
                task("magnet", "accumulator", ModItems.MAGNET, has(ModItems.MAGNET), "Attractive Personality", "Make a magnet"),
                task("exchanger", "accumulator", ModItems.EXCHANGER, has(ModItems.EXCHANGER), "Extreme Makeover", "Make an exchanger"),
                task("ender_pouch", "accumulator", ModItems.ENDER_POUCH, has(ModItems.ENDER_POUCH), "Bigger on the Inside", "Make an ender pouch"),
                task("ender_crate", "ender_pouch", ModItems.ENDER_CRATE, has(ModItems.ENDER_CRATE), "Spooky Storage at a Distance", "Make an ender crate"),
                task("ore_scanner", "accumulator", ModItems.ORE_SCANNER, has(ModItems.ORE_SCANNER), "X Marks Nothing", "Make an ore scanner. It tells you how much, not where"),
                goal("mining_laser", "transformer", ModItems.MINING_LASER, has(ModItems.MINING_LASER), "Pew Pew", "Make a mining laser"),
                goal("arc_furnace", "accumulator", ModBlocks.ARC_FURNACE, MultiblockTrigger.finished(ModBlocks.ARC_FURNACE.get()), "Playing with Lightning", "Build a whole arc furnace"),
                goal("cultivator", "accumulator", ModBlocks.CULTIVATOR, MultiblockTrigger.finished(ModBlocks.CULTIVATOR.get()), "Farmer's Day Off", "Build a whole cultivator"),
                goal("quarry", "transformer", ModBlocks.QUARRY, placed(ModBlocks.QUARRY.get()), "Diggy Diggy Hole", "Put down a quarry"),
                task("steam_turbine", "alternator", ModBlocks.STEAM_TURBINE, MultiblockTrigger.finished(ModBlocks.STEAM_TURBINE.get()), "Spin Doctor", "Build a whole steam turbine"),
                goal("geothermal_well", "steam_turbine", ModBlocks.GEOTHERMAL_WELL, MultiblockTrigger.finished(ModBlocks.GEOTHERMAL_WELL.get()), "Journey to the Centre", "Build a whole geothermal well"),
                goal("solar_tower", "steam_turbine", ModBlocks.SOLAR_TOWER, MultiblockTrigger.finished(ModBlocks.SOLAR_TOWER.get()), "Place in the Sun", "Build a whole solar tower"),
                goal("quantum_storage", "store_desk", ModBlocks.QUANTUM_STORAGE, MultiblockTrigger.finished(ModBlocks.QUANTUM_STORAGE.get()), "Both Here and There", "Build a quantum storage device"),
                task("supply_link", "quantum_storage", ModItems.SUPPLY_LINK, has(ModItems.SUPPLY_LINK), "Bottomless Pockets", "Make a supply link"),
                task("storage_tablet", "supply_link", ModItems.STORAGE_TABLET, has(ModItems.STORAGE_TABLET), "Everything, Everywhere", "Make a storage tablet"),
                task("cooling_tower", "steam_turbine", ModBlocks.COOLING_TOWER, MultiblockTrigger.finished(ModBlocks.COOLING_TOWER.get()), "It's Only Steam", "Build a whole cooling tower"),
                goal("water_turbine", "alternator", ModBlocks.WATER_TURBINE, MultiblockTrigger.finished(ModBlocks.WATER_TURBINE.get()), "Dam Good", "Build a whole water turbine"),
                task("wind_turbine", "alternator", ModBlocks.WIND_TURBINE, MultiblockTrigger.finished(ModBlocks.WIND_TURBINE.get()), "Winds of Change", "Build a whole wind turbine"),
                goal("void_wheel", "alternator", ModBlocks.VOID_WHEEL, MultiblockTrigger.finished(ModBlocks.VOID_WHEEL.get()), "Stare into the Void", "Build a whole void wheel in the End"),
                goal("lava_wheel", "alternator", ModBlocks.LAVA_WHEEL, MultiblockTrigger.finished(ModBlocks.LAVA_WHEEL.get()), "Proud Mary", "Build a whole lava wheel in the Nether"),
                task("uranium", "alternator", ModItems.RAW_URANIUM, has(ModItems.RAW_URANIUM), "Glow in the Dark", "Find uranium deep down"),
                goal("reactor", "uranium", ModBlocks.REACTOR, MultiblockTrigger.finished(ModBlocks.REACTOR.get()), "What Could Go Wrong", "Build a whole nuclear reactor, and keep it below 100%"),
                goal("matter_fabricator", "steam_turbine", ModBlocks.MATTER_FABRICATOR, MultiblockTrigger.finished(ModBlocks.MATTER_FABRICATOR.get()), "Something out of Nothing", "Build a matter fabricator"),
                goal("nuke", "uranium", ModBlocks.NUKE, placed(ModBlocks.NUKE.get()), "Now I Am Become Death", "Put down a nuke. Keep shears at hand"),
                goal("teleporter", "transformer", ModBlocks.TELEPORTER, placed(ModBlocks.TELEPORTER.get()), "Beam Me Up", "Put down a teleporter"),
                goal("tesla_coil", "transformer", ModBlocks.TESLA_COIL, MultiblockTrigger.finished(ModBlocks.TESLA_COIL.get()), "It's Super Effective", "Build a whole Tesla coil"),
                goal("force_field", "tesla_coil", ModBlocks.PROJECTOR, placed(ModBlocks.PROJECTOR.get()), "You Shall Not Pass", "Put down a force field projector"),
                task("electric_drill", "accumulator", ModItems.ELECTRIC_DRILL, has(ModItems.ELECTRIC_DRILL), "Can You Dig It", "Make an electric drill"),
                task("sentry_gun", "accumulator", ModBlocks.SENTRY_GUN, placed(ModBlocks.SENTRY_GUN.get()), "Are You Still There?", "Put down a sentry gun"),
                task("searchlight", "sentry_gun", ModBlocks.SEARCHLIGHT, placed(ModBlocks.SEARCHLIGHT.get()), "I See You", "Put down a searchlight"),
                task("builder", "accumulator", ModBlocks.BUILDER, placed(ModBlocks.BUILDER.get()), "Copy and Paste", "Put down a builder"),
                task("filler", "accumulator", ModBlocks.FILLER, placed(ModBlocks.FILLER.get()), "Terraforming", "Put down a filler"),
                task("solar_panel", "accumulator", ModBlocks.SOLAR_PANEL, placed(ModBlocks.SOLAR_PANEL.get()), "Here Comes the Sun", "Put down a solar panel"),
                task("thermopile", "accumulator", ModItems.THERMOPILE, placed(ModBlocks.THERMOPILE.get()), "Running Hot and Cold", "Put down a thermopile"),
                task("relay", "accumulator", ModItems.RELAY, placed(ModBlocks.RELAY.get()), "Outside the Box", "Put down a relay"),
                task("chainsaw", "accumulator", ModItems.CHAINSAW, has(ModItems.CHAINSAW), "Timber!", "Make a chainsaw"),
                task("spring_boots", "accumulator", ModItems.SPRING_BOOTS, has(ModItems.SPRING_BOOTS), "One Giant Leap", "Make spring boots"),
                goal("jetpack", "accumulator", ModItems.JETPACK, has(ModItems.JETPACK), "Up, Up and Away", "Make a jetpack"),
                goal("volt_suit", "accumulator", ModItems.VOLT_CHESTPLATE, wearing(ModItems.VOLT_SUIT), "Live Wire", "Wear a whole Volt Suit"),
                goal("eclipse_suit", "volt_suit", ModItems.ECLIPSE_CHESTPLATE, wearing(ModItems.ECLIPSE_SUIT), "Total Eclipse", "Wear a whole Eclipse Suit"),
                task("station_clock", "steam_engine", ModItems.STATION_CLOCK, placed(ModBlocks.STATION_CLOCK.get()), "Right on Time", "Hang up a station clock"),
                task("cuckoo_clock", "iron", ModItems.CUCKOO_CLOCK, placed(ModBlocks.CUCKOO_CLOCK.get()), "Bird of the Hour", "Hang up a cuckoo clock"),
                task("tower_bell", "station_clock", ModItems.TOWER_BELL, placed(ModBlocks.TOWER_BELL.get()), "For Whom It Tolls", "Hang a bell in a tower"),
                task("canned_food", "steam_engine", ModItems.CANNED_FOOD, has(ModItems.CANNED_FOOD), "Best Before: Never", "Put food into tin cans"),
                task("gauge", "steam_engine", ModItems.GAUGE, placed(ModBlocks.GAUGE.get()), "How Full Is It?", "Hang a gauge on something"),
                task("steam_cannon", "steam_engine", ModItems.STEAM_CANNON, placed(ModBlocks.STEAM_CANNON.get()), "Air Mail", "Set up a steam cannon"),
                task("land_mine", "iron", ModItems.LAND_MINE, has(ModItems.LAND_MINE), "Watch Your Step", "Make a land mine"),
                task("weather_rocket", "steel", ModItems.SUNSHINE_ROCKET, has(ModItems.SUNSHINE_ROCKET), "Weather Forecast", "Make a sunshine rocket"),
                task("finish_line", "iron", ModItems.FINISH_LINE, placed(ModBlocks.FINISH_LINE.get()), "Ready, Steady, Go", "Paint a finish line and race your friends"),
                task("race_post", "finish_line", ModItems.RACE_POST, placed(ModBlocks.RACE_POST.get()), "Three, Two, One", "Put up the posts of a race gate"),
                task("sleeping_bag", "root", ModItems.SLEEPING_BAG, has(ModItems.SLEEPING_BAG), "Under the Stars", "Make a sleeping bag for the way"),
                task("hammock", "sleeping_bag", ModItems.HAMMOCK, has(ModItems.HAMMOCK), "Siesta", "Make a hammock to sleep through the day"),
                task("popcorn", "farming", ModItems.POPCORN, has(ModItems.POPCORN), "Now Showing", "Fill a bag at a popcorn machine"),
                goal("train_schedule", "steel", ModItems.TRAIN_SCHEDULE, has(ModItems.TRAIN_SCHEDULE), "Look, No Driver", "Make a schedule for a train"),
                goal("loading_station", "steel", ModBlocks.LOADING_STATION, MultiblockTrigger.finished(ModBlocks.LOADING_STATION.get()), "Freight Expectations", "Build a loading station over your rails"),
                goal("water_tower", "steel", ModBlocks.WATER_TOWER, MultiblockTrigger.finished(ModBlocks.WATER_TOWER.get()), "Watering Hole", "Build a water tower beside your rails"),
                task("woodworking_bench", "iron", ModBlocks.WOODWORKING_BENCH, placed(ModBlocks.WOODWORKING_BENCH.get()), "Mind the Splinters", "Set up a woodworking bench and mix your planks"),
                task("bowling", "iron", ModItems.BOWLING_BALL, has(ModItems.BOWLING_BALL), "The Dude Abides", "Make a bowling ball"),
                task("domino", ROOT, ModItems.DOMINO, placed(ModBlocks.DOMINO.get()), "Domino Effect", "Put up a domino"),
                task("swing", ROOT, ModItems.SWING, placed(ModBlocks.SWING.get()), "Higher!", "Hang up a swing"),
                task("golf", "iron", ModItems.GOLF_CLUB, has(ModItems.GOLF_CLUB), "Fore!", "Make a golf club"),
                task("trampoline", "iron", ModItems.TRAMPOLINE, has(ModItems.TRAMPOLINE), "Boing", "Make a trampoline"),
                task("carousel", "trampoline", ModItems.CAROUSEL, placed(ModBlocks.CAROUSEL.get()), "Round and Round", "Set up a carousel"),
                task("water_slide", "trampoline", ModItems.WATER_SLIDE, has(ModItems.WATER_SLIDE), "Make a Splash", "Make a water slide"),
                task("laser_projector", "iron", ModItems.LASER_PROJECTOR, has(ModItems.LASER_PROJECTOR), "Saturday Night", "Make a laser projector for the disco"),
                task("star_projector", "laser_projector", ModItems.STAR_PROJECTOR, placed(ModBlocks.STAR_PROJECTOR.get()), "Indoor Astronomy", "Set up a star projector"),
                task("chain_lift", "iron", ModItems.CHAIN_LIFT_RAIL, placed(ModBlocks.CHAIN_LIFT_RAIL.get()), "Click, Click, Click", "Lay a chain lift rail"),
                task("fountain_jet", "iron", ModItems.FOUNTAIN_JET, placed(ModBlocks.FOUNTAIN_JET.get()), "Making a Splash", "Put a fountain in a pool"),
                task("arcade_machine", "accumulator", ModItems.ARCADE_MACHINE, placed(ModBlocks.ARCADE_MACHINE.get()), "Insert Coin", "Put up an arcade machine and beat your friends"),
                task("string_lights", "iron", ModItems.STRING_LIGHTS, has(ModItems.STRING_LIGHTS), "Deck the Halls", "Make string lights for your base"),
                task("zip_line", "iron", ModItems.ZIP_ROPE, has(ModItems.ZIP_ROPE), "Weeeee!", "Make a rope for a zip line"),
                task("telegraph", "iron", ModItems.TELEGRAPH, placed(ModBlocks.TELEGRAPH.get()), "What Hath Notch Wrought", "Put up a telegraph"),
                task("claw_machine", "iron", ModItems.CLAW_MACHINE, placed(ModBlocks.CLAW_MACHINE.get()), "The Claw Decides", "Put up a claw machine"),
                task("steamboat", "iron", ModItems.STEAMBOAT, has(ModItems.STEAMBOAT), "Full Steam Ahead", "Make a steamboat"),
                task("sledge", "iron", ModItems.SLEDGE, has(ModItems.SLEDGE), "Cool Runnings", "Make a sledge"),
                task("bumper_car", "iron", ModItems.BUMPER_CAR, has(ModItems.BUMPER_CAR), "Not My Fault", "Make bumper cars"),
                task("aquarium", "iron", ModItems.AQUARIUM, has(ModItems.AQUARIUM), "Just Keep Swimming", "Build an aquarium"),
                task("snowball_gun", "sledge", ModItems.SNOWBALL_GUN, has(ModItems.SNOWBALL_GUN), "It Started It", "Make a snowball gun"),
                task("hot_air_balloon", "iron", ModItems.HOT_AIR_BALLOON, has(ModItems.HOT_AIR_BALLOON), "Around the World", "Make a hot air balloon. It may take more than 80 days"),
                task("ruin", "root", ModItems.ADOBE_BRICKS, LootTableTrigger.TriggerInstance.lootTableUsed(Ruins.LOOT), "Finders Keepers", "Open the chest in an old ruin"),
                task("bunker", "ruin", ModBlocks.HAZARD_BLOCK, LootTableTrigger.TriggerInstance.lootTableUsed(Ruins.BUNKER_LOOT), "Duck and Cover", "Open the chest in an old bunker"),
                task("block_breaker", "plate", ModBlocks.BLOCK_BREAKER, placed(ModBlocks.BLOCK_BREAKER.get()), "Breaking the Block", "Set up a block breaker"),
                task("mechanical_hand", "block_breaker", ModBlocks.MECHANICAL_HAND, placed(ModBlocks.MECHANICAL_HAND.get()), "Need a Hand?", "Set up a mechanical hand"),
                task("redstone_cable", "root", ModBlocks.REDSTONE_CABLES.get(DyeColor.RED), has(ModTags.REDSTONE_CABLES), "Cut the Red One", "Make redstone cables"),
                task("logic_plate", "plate", ModItems.LOGIC_PLATE, placed(ModBlocks.LOGIC_PLATE.get()), "If This, Then That", "Place a logic plate"),
                task("watcher", "logic_plate", ModItems.WATCHER, placed(ModBlocks.WATCHER.get()), "I Spy", "Let a watcher look at something"),
                task("step_controller", "logic_plate", ModItems.STEP_CONTROLLER, placed(ModBlocks.STEP_CONTROLLER.get()), "One After the Other", "Put up a step controller"),
                task("calliope", "steam_engine", ModItems.CALLIOPE, placed(ModBlocks.CALLIOPE.get()), "The Circus Is in Town", "Put down a calliope pipe"),
                task("odd_crop", "farming", ModItems.MOONBELL, has(ModItems.ODD_CROPS.toArray(ItemLike[]::new)), "Not from around Here", "Find a crop that grows by its own rule"),
                task("feeding_trough", "farming", ModItems.FEEDING_TROUGH, placed(ModBlocks.FEEDING_TROUGH.get()), "Dinner's Ready", "Put down a feeding trough for your animals"),
                task("bait_post", "feeding_trough", ModItems.BAIT_POST, placed(ModBlocks.BAIT_POST.get()), "Come Here, All of You", "Put down a bait post"),
                task("sorting_gate", "feeding_trough", ModItems.SORTING_GATE, placed(ModBlocks.SORTING_GATE.get()), "Not on the List", "Put down a sorting gate"),
                task("beehouse", "farming", ModItems.BEEHOUSE, placed(ModBlocks.BEEHOUSE.get()), "Full House", "Build a beehouse for a swarm of bees"),
                task("centrifuge", "beehouse", ModItems.CENTRIFUGE, placed(ModBlocks.CENTRIFUGE.get()), "In a Spin", "Set up a centrifuge for wax and honey"),
                task("bee_tower", "beehouse", ModItems.BEE_TOWER, placed(ModBlocks.BEE_TOWER.get()), "High Society", "Build a bee tower for two swarms"),
                goal("grand_apiary", "bee_tower", ModBlocks.GRAND_APIARY, MultiblockTrigger.finished(ModBlocks.GRAND_APIARY.get()), "Bee Our Guest", "Build a Grand Apiary with its own climate"),
                task("crystal_bees", "grand_apiary", ModItems.SWARMS.get(BeeBreed.CRYSTAL), has(ModItems.SWARMS.get(BeeBreed.CRYSTAL)), "Diamonds from Dandelions", "Breed Crystal Bees out of a frosty and a fiery parent"),
                task("royal_jelly", "bee_tower", ModItems.ROYAL_JELLY, has(ModItems.ROYAL_JELLY), "Your Majesty", "Breed Royal Bees and taste what they make"),
                task("paint_sprayer", "iron", ModItems.PAINT_SPRAYER, has(ModItems.PAINT_SPRAYER), "Fresh Coat", "Make a paint sprayer"),
                task("phonograph", "coke_oven", ModItems.PHONOGRAPH, placed(ModBlocks.PHONOGRAPH.get()), "Music While You Work", "Put up a phonograph"),
                task("speaker", "phonograph", ModItems.SPEAKER, placed(ModBlocks.SPEAKER.get()), "Surround Sound", "Put up a speaker. Click the phonograph with it first"),
                task("sequencer", "phonograph", ModItems.SEQUENCER, placed(ModBlocks.SEQUENCER.get()), "Four on the Floor", "Put up a sequencer and write a tune"),
                task("toy_train", "root", ModItems.TOY_TRAIN, has(ModItems.TOY_TRAIN), "All Aboard, Mice", "Make a toy train"),
                task("gallery", "root", ModItems.GALLERY, placed(ModBlocks.GALLERY.get()), "Sitting Ducks", "Open a shooting gallery"),
                task("draughts_table", "root", ModItems.DRAUGHTS_TABLE, placed(ModBlocks.DRAUGHTS_TABLE.get()), "Your Move", "Set up a draughts table, for you and a friend or for you alone"),
                task("telescope", "root", ModItems.TELESCOPE, placed(ModBlocks.TELESCOPE.get()), "Look Up", "Set up a telescope, and wait for a clear night"),
                task("periscope", "telescope", ModItems.PERISCOPE, placed(ModBlocks.PERISCOPE.get()), "Up Periscope", "Put up a periscope"),
                task("orrery", "telescope", ModItems.ORRERY, placed(ModBlocks.ORRERY.get()), "Everything Revolves Around Me", "Set up an orrery"),
                task("present", "root", ModItems.PRESENT, has(ModItems.PRESENT), "It's the Thought That Counts", "Wrap something up for a friend"),
                task("hot_tub", "iron", ModItems.HOT_TUB, placed(ModBlocks.HOT_TUB.get()), "Bubbles", "Build a hot tub"),
                task("sauna", "hot_tub", ModItems.SAUNA_STOVE, placed(ModBlocks.SAUNA_STOVE.get()), "Finnish Him", "Set up a sauna stove"),
                task("radar", "accumulator", ModItems.RADAR, placed(ModBlocks.RADAR.get()), "Contact!", "Put up a radar"),
                task("hologram_table", "radar", ModItems.HOLOGRAM_TABLE, placed(ModBlocks.HOLOGRAM_TABLE.get()), "You're My Only Hope", "Set up a hologram table"),
                task("coffee", "steam_engine", ModItems.COFFEE, has(ModItems.COFFEE), "But First, Coffee", "Fill a cup at a coffee machine"),
                task("keg", "farming", ModItems.KEG, has(ModItems.BREWS.values().toArray(ItemLike[]::new)), "Last Orders", "Fill a cup from a keg"),
                task("cheers", "keg", ModItems.CUP, ModTriggers.CHEERS.get().createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())), "Cheers!", "Empty your cup together with a friend"),
                task("tea", "coffee", ModItems.TEA, has(ModItems.TEA), "Tea Time", "Brew a cup of tea"),
                task("pancakes", "farming", ModItems.PANCAKES, has(ModItems.PANCAKES), "Sunday Breakfast", "Tap a maple and make pancakes with its syrup"),
                task("fruit", "farming", ModItems.MANGO, has(ModItems.LEMON, ModItems.MANGO), "Low-Hanging Fruit", "Find a lemon in birch leaves or a mango in jungle leaves"),
                task("passenger_tube", "bronze", ModItems.PASSENGER_TUBE, placed(ModBlocks.PASSENGER_TUBE.get()), "Good News, Everyone", "Build a tube for people"),
                task("freezer", "accumulator", ModItems.FREEZER, placed(ModBlocks.FREEZER.get()), "Ice, Ice", "Put up a freezer"),
                task("melter", "freezer", ModItems.MELTER, placed(ModBlocks.MELTER.get()), "Meltdown", "Put up a melter, the good kind of meltdown"),
                task("carrier_motor", "quarry", ModItems.CARRIER_MOTOR, placed(ModBlocks.CARRIER_MOTOR.get()), "Moving House", "Put a carrier motor on something that should go somewhere else"),
                task("monster_machine", "transformer", ModItems.MONSTER_MACHINE, placed(ModBlocks.MONSTER_MACHINE.get()), "What Could Go Wrong?", "Put up a monster machine"),
                task("experience_drain", "bronze", ModItems.EXPERIENCE_DRAIN, placed(ModBlocks.EXPERIENCE_DRAIN.get()), "Brain Drain", "Put down an experience drain"),
                task("engraver", "experience_drain", ModItems.ENGRAVER, placed(ModBlocks.ENGRAVER.get()), "Read between the Lines", "Put down an engraver"),
                task("brewing_vat", "transformer", ModItems.BREWING_VAT, placed(ModBlocks.BREWING_VAT.get()), "By the Bucket", "Put down a brewing vat"),
                task("trading_post", "transformer", ModItems.TRADING_POST, placed(ModBlocks.TRADING_POST.get()), "Wholesale", "Put down a trading post near villagers"),
                task("vaporizer", "brewing_vat", ModItems.VAPORIZER, placed(ModBlocks.VAPORIZER.get()), "Something in the Air", "Put down a vaporizer, for a potion that hangs in the air"),
                task("teleport_jammer", "monster_machine", ModItems.TELEPORT_JAMMER, placed(ModBlocks.TELEPORT_JAMMER.get()), "You Shall Not Blink", "Put down a teleport jammer"),
                task("pocket_room", "transformer", ModItems.POCKET_ROOM, placed(ModBlocks.POCKET_ROOM.get()), "Bigger on the Inside", "Put down a pocket room"),
                task("stasis_capsule", "pocket_room", ModItems.STASIS_CAPSULE, has(ModItems.STASIS_CAPSULE), "Are You Being Served?", "Make a stasis capsule"),
                task("neon_sign", "accumulator", ModItems.NEON_SIGN, placed(ModBlocks.NEON_SIGN.get()), "Open All Night", "Hang up a neon sign"),
                task("sky_sign", "neon_sign", ModItems.SKY_SIGN, placed(ModBlocks.SKY_SIGN.get()), "Your Name Up in the Sky", "Let up a sky sign and write something on it"),
                task("collector", "accumulator", ModItems.COLLECTOR, placed(ModBlocks.COLLECTOR.get()), "It Sucks", "Put down an item collector"),
                task("robot_arm", "collector", ModItems.ROBOT_ARM, placed(ModBlocks.ROBOT_ARM.get()), "Lend a Hand", "Put down a robot arm"),
                task("parcel_office", "bronze", ModItems.PARCEL_OFFICE, placed(ModBlocks.PARCEL_OFFICE.get()), "Signed, Sealed, Delivered", "Open a parcel office"),
                task("mission_control", "radar", ModItems.MISSION_CONTROL, MultiblockTrigger.finished(ModBlocks.MISSION_CONTROL.get()), "We Have a Problem", "Build a whole launch pad"),
                task("life_support", "mission_control", ModItems.LIFE_SUPPORT, has(ModItems.LIFE_SUPPORT), "Houseplants", "Build a life support, for where there is no air"),
                task("seed_press", "macerator", ModItems.RAPESEED, placed(ModBlocks.SEED_PRESS.get()), "Fields of Gold", "Press oil out of seeds"),
                goal("biodiesel", "seed_press", ModFluids.BIODIESEL.bucket, MultiblockTrigger.finished(ModBlocks.BIO_REFINERY.get()), "Home-Grown Horsepower", "Build a whole bio refinery"),
                task("fermenter", "seed_press", ModBlocks.FERMENTER, MultiblockTrigger.finished(ModBlocks.FERMENTER.get()), "Farm to Rocket", "Build a whole fermenter. Its ethanol becomes biodiesel or rocket fuel"),
                task("greenhouse", "cultivator", ModBlocks.GREENHOUSE, placed(ModBlocks.GREENHOUSE.get()), "People in Glass Houses", "Put a greenhouse control into a wall of glass"),
                task("oxygen_vent", "life_support", ModItems.OXYGEN_VENT, placed(ModBlocks.OXYGEN_VENT.get()), "Room to Breathe", "Put up an oxygen vent"),
                goal("moon", "mission_control", ModItems.MOON_ROCK, has(ModItems.MOON_ROCK), "One Small Step", "Send a rocket to the moon and get it back"),
                goal("moon_landing", "moon", ModItems.MOON_DUST, PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inDimension(Planet.MOON.level)), "The Dish Ran Away with the Spoon", "Fly to the moon yourself"),
                task("ilmenite", "moon_landing", ModItems.ILMENITE, has(ModItems.ILMENITE), "Sea without Water", "Find ilmenite in the dark plains of the Moon"),
                task("electrolyzer", "macerator", ModBlocks.ELECTROLYZER, placed(ModBlocks.ELECTROLYZER.get()), "Splitting Hairs", "Put up an electrolyzer: oxygen, lithium, and later titanium"),
                task("aluminium", "electrolyzer", ModItems.ALUMINIUM_INGOT, has(ModTags.ALUMINIUM_INGOTS), "Canned Electricity", "Make aluminium out of bauxite"),
                task("thermite", "aluminium", ModBlocks.THERMITE, has(ModBlocks.THERMITE), "Hot Stuff, Coming Through", "Make a thermite charge"),
                task("sulphur", "macerator", ModItems.SULPHUR, has(ModItems.SULPHUR), "Smells Like Success", "Dig for sulphur, on a volcano or in the Nether"),
                task("brazier", "sulphur", ModItems.BRAZIER, placed(ModBlocks.BRAZIER.get()), "Fire and Brimstone", "Put down a brazier"),
                goal("leaching_plant", "sulphur", ModBlocks.LEACHING_PLANT, MultiblockTrigger.finished(ModBlocks.LEACHING_PLANT.get()), "Three for One", "Build a whole leaching plant"),
                goal("crystal_vat", "moon_landing", ModBlocks.CRYSTAL_VAT, MultiblockTrigger.finished(ModBlocks.CRYSTAL_VAT.get()), "Patience Is a Virtue", "Build a whole crystal vat"),
                task("evaporator", "electrolyzer", ModBlocks.EVAPORATOR, MultiblockTrigger.finished(ModBlocks.EVAPORATOR.get()), "Worth Its Salt", "Build a whole evaporator, for sodium"),
                task("mixing_tank", "moon_landing", ModBlocks.MIXING_TANK, MultiblockTrigger.finished(ModBlocks.MIXING_TANK.get()), "Moon Soup", "Build a whole mixing tank"),
                goal("titanium", "mixing_tank", ModItems.TITANIUM_INGOT, has(ModTags.TITANIUM_INGOTS), "Lighter than Steel", "Make a titanium ingot"),
                goal("electrolysis_hall", "titanium", ModBlocks.ELECTROLYSIS_HALL, MultiblockTrigger.finished(ModBlocks.ELECTROLYSIS_HALL.get()), "Bubble Bath", "Build a whole electrolysis hall"),
                goal("supply_cannon", "titanium", ModBlocks.SUPPLY_CANNON, MultiblockTrigger.finished(ModBlocks.SUPPLY_CANNON.get()), "Special Delivery", "Build a whole supply cannon"),
                goal("big_rocket", "titanium", ModItems.TITANIUM_PLATE, MultiblockTrigger.finished(ModBlocks.MISSION_CONTROL.get(), Rocket.LARGE.ordinal()), "We're Gonna Need a Bigger Pad", "Build the large rocket"),
                goal("mars_landing", "big_rocket", ModItems.MARS_DUST, PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inDimension(Planet.MARS.level)), "Is There Life?", "Fly to Mars"),
                goal("belt_landing", "mars_landing", ModItems.STAR_CRYSTAL, PlayerTrigger.TriggerInstance.located(LocationPredicate.Builder.inDimension(Planet.BELT.level)), "Never Tell Me the Odds", "Fly to the Asteroid Belt"),
                task("ion_crystal", "belt_landing", ModItems.ION_CRYSTAL, has(ModItems.ION_CRYSTAL), "Head in the Clouds", "Find an ion crystal in the Ion Cloud"),
                goal("niobium", "mars_landing", ModItems.NIOBIUM_INGOT, has(ModTags.NIOBIUM_INGOTS), "Element 41", "Make a niobium ingot"),
                task("niobium_cell", "niobium", ModBlocks.NIOBIUM_CELL, has(ModBlocks.NIOBIUM_CELL), "Never Run Dry", "Make a niobium cell for a battery bank"),
                task("cryostat", "titanium", ModBlocks.CRYOSTAT, placed(ModBlocks.CRYOSTAT.get()), "Keep Your Cool", "Put a cryostat into a superconducting cable"),
                goal("fusion_reactor", "niobium", ModBlocks.FUSION_REACTOR, MultiblockTrigger.finished(ModBlocks.FUSION_REACTOR.get()), "Ring of Power", "Build a whole fusion reactor"),
                goal("export_depot", "loading_station", ModBlocks.EXPORT_DEPOT, MultiblockTrigger.finished(ModBlocks.EXPORT_DEPOT.get()), "Open for Business", "Build an export depot"),
                task("bronze_trophy", "export_depot", ModItems.TROPHIES.getFirst(), has(ModItems.TROPHIES.getFirst()), "Customer of the Month", "Finish two orders at an export depot"),
                goal("diamond_trophy", "bronze_trophy", ModItems.TROPHIES.getLast(), has(ModItems.TROPHIES.getLast()), "Captain of Industry", "Finish thirty orders at an export depot"),
                goal("core_laser", "niobium", ModBlocks.CORE_LASER, MultiblockTrigger.finished(ModBlocks.CORE_LASER.get()), "To the Core", "Build a core laser, and keep out of its light"),
                goal("fusion", "fusion_reactor", ModBlocks.FUSION_COIL, ModTriggers.FUSION.get().createCriterion(new PlayerTrigger.TriggerInstance(Optional.empty())), "A Star Is Born", "Be there when a fusion reactor ignites"),
                goal("space_elevator", "fusion_reactor", ModBlocks.SPACE_ELEVATOR, MultiblockTrigger.finished(ModBlocks.SPACE_ELEVATOR.get()), "Going Up", "Build a whole space elevator"),
                goal("warp_gate", "space_elevator", ModBlocks.WARP_GATE, MultiblockTrigger.finished(ModBlocks.WARP_GATE.get()), "Mind the Gap", "Build a whole Warp Gate. Now you only need another one"),
                goal("particle_collider", "core_laser", ModBlocks.PARTICLE_COLLIDER, MultiblockTrigger.finished(ModBlocks.PARTICLE_COLLIDER.get()), "Going in Circles", "Build a whole Particle Collider"),
                task("black_hole", "particle_collider", ModItems.BLACK_HOLE, has(ModItems.BLACK_HOLE), "Do Not Drop", "Make a Micro Black Hole"),
                goal("nova_suit", "niobium", ModItems.NOVA_CHESTPLATE, wearing(ModItems.NOVA_SUIT), "Supernova", "Wear a whole Nova Suit"),
                goal("zero_g", "nova_suit", ModItems.ZERO_G_CHESTPLATE, wearing(List.of(ModItems.NOVA_HELMET, ModItems.ZERO_G_CHESTPLATE, ModItems.NOVA_LEGGINGS, ModItems.NOVA_BOOTS)), "Gravity Is Optional", "Wear a Zero-G Chestplate with the rest of the Nova Suit"),
                task("tractor_beam", "belt_landing", ModItems.TRACTOR_BEAM, has(ModItems.TRACTOR_BEAM), "Not the Droids", "Make a tractor beam out of star crystals"),
                goal("asteroid_catcher", "belt_landing", ModBlocks.ASTEROID_CATCHER, MultiblockTrigger.finished(ModBlocks.ASTEROID_CATCHER.get()), "Bring It On", "Build a whole asteroid catcher"),
                goal("atmosphere_spire", "belt_landing", ModBlocks.ATMOSPHERE_SPIRE, MultiblockTrigger.finished(ModBlocks.ATMOSPHERE_SPIRE.get()), "A Breath of Fresh Air", "Build a whole atmosphere spire"),
                goal("induction_spire", "ion_crystal", ModBlocks.INDUCTION_SPIRE, MultiblockTrigger.finished(ModBlocks.INDUCTION_SPIRE.get()), "Free Range", "Build a whole induction spire"),
                task("belt_ruin", "belt_landing", ModBlocks.TITANIUM_SHELL, LootTableTrigger.TriggerInstance.lootTableUsed(Ruins.BELT_LOOT), "Salvage Rights", "Find a wreck in the Asteroid Belt"),
                task("mars_ruin", "mars_landing", ModBlocks.MARS_BRICKS, LootTableTrigger.TriggerInstance.lootTableUsed(Ruins.MARS_LOOT), "Potatoes Not Included", "Find what others have left on Mars"),
                task("mars_volcano", "mars_landing", ModBlocks.VOLCANIC_STONE, has(ModBlocks.VOLCANIC_STONE), "The Floor Was Lava", "Find a volcano on Mars and bring home a piece of it"),
                task("recall_device", "moon_landing", ModItems.RECALL_DEVICE, has(ModItems.RECALL_DEVICE), "Beam Me Home", "Make a recall device out of moon crystals"),
                task("moon_field", "moon_landing", ModItems.MOON_FIELD, has(ModItems.MOON_FIELD), "Weight Watchers", "Bring the gravity of the moon home"),
                task("moon_ruin", "moon_landing", ModBlocks.MOON_BRICKS, LootTableTrigger.TriggerInstance.lootTableUsed(Ruins.MOON_LOOT), "Not the First", "Find out who was on the moon before you"),
                task("moon_boots", "moon", ModItems.MOON_BOOTS, has(ModItems.MOON_BOOTS), "One Giant Leap", "Make moon boots, and jump"),
                goal("laser_satellite", "moon", ModItems.LASER_SATELLITE, has(ModItems.LASER_SATELLITE), "Eye in the Sky", "Make a laser satellite"),
                goal("radio_telescope", "moon", ModBlocks.RADIO_TELESCOPE, MultiblockTrigger.finished(ModBlocks.RADIO_TELESCOPE.get()), "Is Anybody Out There?", "Build a whole Radio Telescope"),
                task("balloon", "hot_air_balloon", ModItems.BALLOON, has(ModItems.BALLOON), "When Pigs Fly", "Fill a balloon with helium or deuterium. A pig needs three"),
                task("airship", "hot_air_balloon", ModItems.AIRSHIP, has(ModItems.AIRSHIP), "Whole Lotta Lift", "Build an airship for you and three friends"),
                task("road_car", "asphalt", ModItems.ROAD_CAR, has(ModItems.ROAD_CAR), "Are We There Yet?", "Build a road car"),
                task("bulldozer", "asphalt", ModItems.BULLDOZER, has(ModItems.BULLDOZER), "Can We Fix It?", "Build a bulldozer"),
                task("excavator", "bulldozer", ModItems.EXCAVATOR, has(ModItems.EXCAVATOR), "Moving Mountains", "Build a bucket-wheel excavator"),
                task("wrecking_crane", "bulldozer", ModItems.WRECKING_CRANE, has(ModItems.WRECKING_CRANE), "Home Improvement", "Build a wrecking crane"),
                task("hovercraft", "road_car", ModItems.HOVERCRAFT, has(ModItems.HOVERCRAFT), "Full of Eels", "Build a hovercraft"),
                task("walker", "hovercraft", ModItems.WALKER, has(ModItems.WALKER), "One Small Step", "Build a walker"),
                task("biplane", "road_car", ModItems.BIPLANE, has(ModItems.BIPLANE), "The Red Baron", "Build a biplane"),
                task("fire_engine", "road_car", ModItems.FIRE_ENGINE, has(ModItems.FIRE_ENGINE), "Where Is the Fire?", "Build a fire engine"),
                task("motorbike", "road_car", ModItems.MOTORBIKE, has(ModItems.MOTORBIKE), "Born to Be Mild", "Build a motorbike"),
                task("monster_truck", "road_car", ModItems.MONSTER_TRUCK, has(ModItems.MONSTER_TRUCK), "Sunday, Sunday, Sunday", "Build a monster truck"),
                task("helicopter", "biplane", ModItems.HELICOPTER, has(ModItems.HELICOPTER), "Get to the Chopper", "Build a helicopter"),
                task("mower", "asphalt", ModItems.MOWER, has(ModItems.MOWER), "Keep Off the Grass", "Build a ride-on mower"),
                task("tractor", "asphalt", ModItems.TRACTOR, has(ModItems.TRACTOR), "Ploughing On", "Build a tractor"),
                task("flamethrower", "asphalt", ModItems.FLAMETHROWER, has(ModItems.FLAMETHROWER), "Playing With Fire", "Make a flamethrower"),
                task("forklift", "asphalt", ModItems.FORKLIFT, has(ModItems.FORKLIFT), "Heavy Lifting", "Build a forklift"),
                task("trailer", "asphalt", ModItems.TRAILER, has(ModItems.TRAILER), "Moving House", "Build a trailer for your car"),
                task("caravan", "trailer", ModItems.CARAVAN, has(ModItems.CARAVAN), "Home Is Where You Park It", "Build a caravan"),
                task("moon_panel", "moon", ModItems.MOON_PANEL, placed(ModBlocks.MOON_PANEL.get()), "Night Shift", "Make power out of moonlight"),
                task("weather_station", "plate", ModItems.WEATHER_STATION, placed(ModBlocks.WEATHER_STATION.get()), "Partly Cloudy", "Put up a weather station"),
                task("lightning_tower", "weather_station", ModItems.LIGHTNING_TOWER, placed(ModBlocks.LIGHTNING_TOWER.get()), "1.21 Gigawatts", "Put up the foot of a lightning tower"),
                task("battery_bank", "lightning_tower", ModBlocks.BATTERY_BANK, MultiblockTrigger.finished(ModBlocks.BATTERY_BANK.get()), "Saving It for a Rainy Day", "Build a whole battery bank"),
                task("hang_glider", "steam_engine", ModItems.HANG_GLIDER, has(ModItems.HANG_GLIDER), "Falling With Style", "Make a hang glider"),
                task("pogo_stick", ROOT, ModItems.POGO_STICK, has(ModItems.POGO_STICK), "Boing", "Make a pogo stick"),
                task("wind_chimes", ROOT, ModItems.WIND_CHIMES, placed(ModBlocks.WIND_CHIMES.get()), "Free Music", "Hang up wind chimes"),
                task("hourglass", ROOT, ModItems.HOURGLASS, placed(ModBlocks.HOURGLASS.get()), "Sands of Time", "Put up an hourglass"),
                task("theremin", ROOT, ModItems.THEREMIN, placed(ModBlocks.THEREMIN.get()), "Good Vibrations", "Set up a theremin and play it without touching it"),
                task("chandelier", ROOT, ModItems.CHANDELIER, placed(ModBlocks.CHANDELIER.get()), "Phantom of the Factory", "Hang up a chandelier"),
                task("scarecrow", ROOT, ModItems.SCARECROW, placed(ModBlocks.SCARECROW.get()), "Outstanding in Its Field", "Put up a scarecrow"),
                task("rope_bridge", ROOT, ModItems.ROPE_BRIDGE, placed(ModBlocks.ROPE_BRIDGE.get()), "Don't Look Down", "Hang a rope bridge over a ravine"),
                task("pizza", "steam_engine", ModItems.PIZZA, has(ModItems.PIZZA), "Delivery", "Bake a pizza"),
                task("builders_wand", "plate", ModItems.BUILDERS_WAND, has(ModItems.BUILDERS_WAND), "Swish and Flick", "Make a builder's wand"),
                task("sprinkler", "steam_engine", ModItems.SPRINKLER, placed(ModBlocks.SPRINKLER.get()), "Scattered Showers", "Put down a sprinkler"),
                task("whistle", "steam_engine", ModItems.WHISTLE, placed(ModBlocks.WHISTLE.get()), "Lunch Break", "Put a steam whistle on a boiler"),
                task("cable_car", "steel", ModItems.CABLE_CAR_STATION, placed(ModBlocks.CABLE_CAR_STATION.get()), "High Society", "Put up a station for a cable car"),
                task("rock_drill", "steel", ModItems.ROCK_DRILL, has(ModItems.ROCK_DRILL), "Rock and Stone", "Make a rock drill and fill it with steam"),
                task("diving_helmet", "bronze", ModItems.DIVING_HELMET, has(ModItems.DIVING_HELMET), "Deep Breath", "Make a diving helmet"),
                task("winch", "coke_oven", ModBlocks.WINCH, placed(ModBlocks.WINCH.get()), "Going Down", "Hang a winch over a mine shaft and ride its cage"),
                task("conveyor_belt", "coke_oven", ModBlocks.CONVEYOR_BELT, placed(ModBlocks.CONVEYOR_BELT.get()), "Assembly Line", "Lay a conveyor belt and turn it with a shaft"),
                task("inclined_belt", "conveyor_belt", ModBlocks.INCLINED_BELT, placed(ModBlocks.INCLINED_BELT.get()), "Going Up", "Lay an inclined belt, for items or as an escalator"),
                task("actuator", "water_wheel", ModBlocks.ACTUATOR, placed(ModBlocks.ACTUATOR.get()), "Hand It Over", "Set up a mechanical actuator, the engine that pulls things out of a chest or tank"),
                task("pipes", "actuator", ModItems.ITEM_PIPES.getFirst(), has(ModItems.ITEM_PIPES.toArray(ItemLike[]::new)), "A Series of Tubes", "Make pipes to send items around"));
    }

    static void translations(BiConsumer<String, String> output) {
        for (Entry entry : entries()) {
            output.accept(entry.key("title"), entry.title);
            output.accept(entry.key("description"), entry.description);
        }
    }

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper files) {
        Map<String, AdvancementHolder> made = new HashMap<>();
        for (Entry entry : entries()) { // parents come first
            boolean root = entry.name.equals(ROOT);
            Advancement.Builder builder = Advancement.Builder.advancement().addCriterion("done", entry.criterion)
                    .display(entry.icon, Component.translatable(entry.key("title")), Component.translatable(entry.key("description")),
                            root ? RTTC.id("textures/block/adobe_bricks.png") : null, entry.type, !root, !root, false);
            if (root) {
                builder.rewards(AdvancementRewards.Builder.loot(ModRewards.MANUAL));
            }
            made.put(entry.name, (root ? builder : builder.parent(made.get(entry.parent))).save(saver, RTTC.id(entry.name), files));
        }
    }

    private static Entry task(String name, String parent, ItemLike icon, Criterion<?> criterion, String title, String description) {
        return new Entry(name, parent, icon, AdvancementType.TASK, criterion, title, description);
    }

    private static Entry goal(String name, String parent, ItemLike icon, Criterion<?> criterion, String title, String description) {
        return new Entry(name, parent, icon, AdvancementType.GOAL, criterion, title, description);
    }

    /** One of them is enough. */
    private static Criterion<?> has(ItemLike... items) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(items));
    }

    private static Criterion<?> has(TagKey<Item> tag) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(tag));
    }

    private static Criterion<?> placed(Block block) {
        return ItemUsedOnLocationTrigger.TriggerInstance.placedBlock(block);
    }

    private static Criterion<?> wearing(List<? extends ItemLike> suit) {
        return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(new InventoryChangeTrigger.TriggerInstance(
                Optional.of(EntityPredicate.wrap(EntityPredicate.Builder.entity().equipment(EntityEquipmentPredicate.Builder.equipment()
                        .head(ItemPredicate.Builder.item().of(suit.get(0)))
                        .chest(ItemPredicate.Builder.item().of(suit.get(1)))
                        .legs(ItemPredicate.Builder.item().of(suit.get(2)))
                        .feet(ItemPredicate.Builder.item().of(suit.get(3)))))),
                InventoryChangeTrigger.TriggerInstance.Slots.ANY, List.of()));
    }
}
