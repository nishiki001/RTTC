package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.balloon.BalloonItem;
import io.github.nishiki001.rttc.content.bank.BatteryCellBlock;
import io.github.nishiki001.rttc.content.cover.CoverItem;
import io.github.nishiki001.rttc.content.electric.DynamoBlock;
import io.github.nishiki001.rttc.content.electric.SolarPanelBlock;
import io.github.nishiki001.rttc.content.fluid.TankBlock;
import io.github.nishiki001.rttc.content.gear.PoweredSuit;
import io.github.nishiki001.rttc.content.oil.FluidGeneratorBlock;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.content.rail.CartItem;
import io.github.nishiki001.rttc.content.redstone.RedstoneCableBlock;
import io.github.nishiki001.rttc.kinetic.TransmissionBlock;
import io.github.nishiki001.rttc.machine.VehicleItem;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Our creative tabs. {@link #everything} is one list in the order of progression, and each item in it goes into one tab: where it belongs by its kind, or where {@link Tab#others} puts it. */
public final class ModCreativeTabs {
    public enum Tab {
        MACHINES, POWER, TRAINS, BUILDING, TOOLS;

        private ItemLike icon() {
            return switch (this) {
                case MACHINES -> ModBlocks.MACERATOR;
                case POWER -> ModBlocks.STEAM_ENGINE;
                case TRAINS -> ModItems.LOCOMOTIVE;
                case BUILDING -> ModBlocks.MARBLE_BRICKS;
                case TOOLS -> ModItems.WRENCH;
            };
        }

        /** What isn't where its kind would put it. */
        private List<ItemLike> others() {
            return switch (this) {
                case MACHINES -> List.of(ModBlocks.AIR_HATCH, ModBlocks.CRUCIBLE_LINING, ModItems.SIDING, ModBlocks.CONVEYOR_BELT, ModBlocks.INCLINED_BELT, ModBlocks.MACHINE_CASING,
                        ModBlocks.STEEL_CASING, ModBlocks.ENGINE_CYLINDER, ModBlocks.BRONZE_CASING, ModBlocks.ENCASED_ADOBE_BRICKS, ModBlocks.ENCASED_FIRE_BRICKS, ModBlocks.WAXED_ADOBE_BRICKS,
                        ModBlocks.DIFFUSER, ModBlocks.HYGROMETER, ModBlocks.ACIDITY_SENSOR, ModBlocks.CULTIVATOR_MOTOR, ModBlocks.LASER_LENS, ModBlocks.CARRIER_FRAME,
                        ModBlocks.CARRIER_RAIL, ModBlocks.LIGHT_BRIDGE, ModItems.AIR_CURTAIN, ModBlocks.MIRROR, ModBlocks.LANDMARK, ModBlocks.LOGIC_PLATE, ModBlocks.ALARM,
                        ModItems.SPEED_CARD, ModBlocks.GREENHOUSE_GLASS, ModBlocks.WOODWORKING_BENCH, ModBlocks.DRAFTING_TABLE, ModBlocks.TREE_TAP, ModBlocks.ENDER_CRATE,
                        ModItems.REMOTE);
                case POWER -> List.of(ModBlocks.WATER_WHEEL, ModBlocks.HORSE_MILL, ModBlocks.WINDMILL, ModBlocks.ACTUATOR, ModBlocks.BOILER, ModBlocks.SMOKESTACK, ModBlocks.STEAM_HOOD,
                        ModBlocks.LARGE_BOILER, ModBlocks.STEAM_ENGINE, ModBlocks.BEAM_ENGINE, ModBlocks.PUMP, ModBlocks.SHAFT_HATCH, ModBlocks.FLUID_HATCH, ModBlocks.ITEM_HATCH,
                        ModBlocks.ENERGY_HATCH, ModBlocks.FLUID_VALVE, ModBlocks.FLUID_SPOUT, ModBlocks.FLOOD_GATE, ModBlocks.THERMOPILE, ModBlocks.RELAY,
                        ModBlocks.LIGHTNING_TOWER, ModBlocks.POWER_POLE, ModItems.POWER_LINE, ModItems.ALUMINIUM_LINE, ModBlocks.ACCUMULATOR, ModBlocks.BATTERY_BANK,
                        ModBlocks.SWITCH, ModBlocks.ELECTRICITY_METER, ModBlocks.TRANSFORMER, ModBlocks.LINE_TRANSFORMER, ModBlocks.WINDING,
                        ModBlocks.GOLD_WINDING, ModBlocks.SUPERCONDUCTING_WINDING, ModBlocks.POWER_TERMINAL, ModBlocks.ALTERNATOR, ModBlocks.MOTOR, ModBlocks.INVERTER,
                        ModBlocks.DIESEL_ENGINE, ModBlocks.STEAM_TURBINE, ModBlocks.WIND_TURBINE, ModBlocks.WATER_TURBINE, ModBlocks.COOLING_TOWER, ModBlocks.GEOTHERMAL_WELL,
                        ModBlocks.WELL_PIPE, ModBlocks.HEAT_EXCHANGER, ModBlocks.REACTOR, ModBlocks.REACTOR_CASING, ModBlocks.FUSION_REACTOR, ModBlocks.TITANIUM_SHELL,
                        ModBlocks.FUSION_COIL, ModBlocks.INDUCTION_SPIRE, ModItems.COVER, ModItems.SORTING_CARD, ModItems.LINE_TESTER, ModBlocks.GAUGE, ModBlocks.ENDER_TANK);
                case TRAINS -> List.of(ModBlocks.PASSENGER_TUBE, ModItems.TRAIN_SCHEDULE, ModBlocks.LOADING_STATION, ModBlocks.WATER_TOWER, ModBlocks.EXPORT_DEPOT, ModBlocks.LEVEL_CROSSING,
                        ModBlocks.MAGLEV_FEEDER, ModBlocks.CABLE_CAR_STATION, ModBlocks.CABLE_PYLON, ModItems.STEEL_ROPE, ModBlocks.ZIP_POST, ModItems.ZIP_ROPE,
                        ModItems.HANG_GLIDER, ModBlocks.LAUNCH_PAD, ModBlocks.ROAD_LINE, ModBlocks.FINISH_LINE, ModBlocks.RACE_POST, ModBlocks.ROAD_ARROW,
                        ModBlocks.ROAD_CROSSING, ModBlocks.ROAD_PARKING, ModBlocks.FUEL_PUMP, ModBlocks.ASPHALT, ModBlocks.ASPHALT_SLAB, ModBlocks.STREET_LAMP);
                case BUILDING -> List.of(ModBlocks.SLEEPING_BAG, ModBlocks.HAMMOCK, ModBlocks.LASER_PROJECTOR, ModBlocks.STAR_PROJECTOR, ModBlocks.FOUNTAIN_JET,
                        ModBlocks.DRAUGHTS_TABLE, ModBlocks.ORRERY, ModBlocks.GOLF_HOLE, ModBlocks.BRAZIER, ModBlocks.CUPBOARD, ModBlocks.WIND_CHIMES,
                        ModBlocks.PRESENT, ModBlocks.SHOWCASE, ModBlocks.AQUARIUM, ModBlocks.NEON_SIGN, ModBlocks.SKY_SIGN, ModBlocks.PHONOGRAPH, ModBlocks.SPEAKER,
                        ModBlocks.TOY_RAILS, ModBlocks.DISPLAY_BOARD, ModBlocks.MAP_BOARD, ModBlocks.NOTICE_BOARD, ModBlocks.STATION_CLOCK, ModBlocks.CUCKOO_CLOCK,
                        ModBlocks.TOWER_BELL, ModBlocks.KEYPAD, ModBlocks.HOURGLASS, ModBlocks.GARLAND_HOOK, ModItems.STRING_LIGHTS, ModItems.BUNTING, ModBlocks.WHISTLE,
                        ModBlocks.CALLIOPE, ModBlocks.LIGHTHOUSE, ModBlocks.SEARCHLIGHT, ModBlocks.LAMP);
                case TOOLS -> List.of(ModBlocks.PIZZA, ModBlocks.THERMITE, ModBlocks.INDUSTRIAL_TNT, ModBlocks.NUKE, ModBlocks.SEALED_CHARGE, ModBlocks.LAND_MINE, ModBlocks.BARBED_WIRE);
            };
        }

        /** By its kind. */
        private static Tab usual(Item item) {
            if (!(item instanceof BlockItem holder) || item instanceof ItemNameBlockItem) {
                return item instanceof CartItem || item instanceof VehicleItem || item instanceof BalloonItem ? TRAINS : TOOLS;
            }
            Block block = holder.getBlock();
            if (block instanceof BaseRailBlock) {
                return TRAINS;
            }
            if (block instanceof PipeShapeBlock || block instanceof TransmissionBlock || block instanceof RedstoneCableBlock || block instanceof TankBlock || block instanceof DynamoBlock
                    || block instanceof BatteryCellBlock || block instanceof FluidGeneratorBlock || block instanceof SolarPanelBlock) {
                return POWER;
            }
            return block instanceof EntityBlock ? MACHINES : BUILDING;
        }
    }

    public static final Map<Tab, DeferredHolder<CreativeModeTab, CreativeModeTab>> TABS = new EnumMap<>(Tab.class);

    static {
        for (Tab tab : Tab.values()) {
            String name = tab.name().toLowerCase(Locale.ROOT);
            TABS.put(tab, ModRegistries.CREATIVE_TABS.register(name, () -> {
                CreativeModeTab.Builder builder = CreativeModeTab.builder().title(Component.translatable("itemGroup.rttc." + name)).icon(() -> new ItemStack(tab.icon()))
                        .displayItems((params, out) -> fill(tab, out));
                return (tab.ordinal() == 0 ? builder : builder.withTabsBefore(TABS.get(Tab.values()[tab.ordinal() - 1]).getKey())).build();
            }));
        }
    }

    private static void fill(Tab tab, CreativeModeTab.Output out) {
        Map<Tab, Set<Item>> others = new EnumMap<>(Tab.class);
        for (Tab other : Tab.values()) {
            others.put(other, other.others().stream().map(ItemLike::asItem).collect(Collectors.toSet()));
        }
        everything((stack, visibility) -> {
            Item item = stack.getItem();
            Tab where = others.entrySet().stream().filter(entry -> entry.getValue().contains(item)).map(Map.Entry::getKey).findFirst().orElseGet(() -> Tab.usual(item));
            if (where == tab) {
                out.accept(stack, visibility);
            }
        });
    }

    private static void everything(CreativeModeTab.Output out) {
        out.accept(ModItems.MANUAL);
        out.accept(ModItems.FLINT_PICKAXE.get());
        out.accept(ModItems.FLINT_AXE.get());
        out.accept(ModItems.FLINT_SHOVEL.get());
        out.accept(ModItems.FLINT_HOE.get());
        out.accept(ModItems.FLINT_SWORD.get());
        out.accept(ModItems.FIRE_STARTER.get());
        out.accept(ModItems.ADOBE.get());
        out.accept(ModItems.ADOBE_BRICK.get());
        out.accept(ModItems.ADOBE_BRICKS.get());
        out.accept(ModItems.BLOOMERY.get());
        out.accept(ModItems.AIR_HATCH.get());
        out.accept(ModItems.HAMMER.get());
        out.accept(ModItems.IRON_PLATE.get());
        ModItems.KINETIC.forEach(out::accept);
        out.accept(ModItems.STEAM_BLOOMERY.get());
        out.accept(ModItems.STEAM_CRUCIBLE.get());
        out.accept(ModItems.ENCASED_ADOBE_BRICKS.get());
        out.accept(ModItems.BRONZE_CASING.get());
        out.accept(ModItems.FLUID_HATCH.get());
        out.accept(ModItems.SHAFT_HATCH.get());
        out.accept(ModItems.SIDING.get());
        out.accept(ModItems.FLOUR.get());
        ModItems.ITEM_PIPES.forEach(out::accept);
        out.accept(ModItems.STONE_FLUID_PIPE.get());
        out.accept(ModItems.FLUID_PIPE.get());
        out.accept(ModItems.GOLDEN_FLUID_PIPE.get());
        out.accept(ModItems.TITANIUM_FLUID_PIPE.get());
        out.accept(ModItems.SORTING_FLUID_PIPE.get());
        out.accept(ModItems.FLUID_VALVE.get());
        out.accept(ModItems.FLUID_SPOUT.get());
        out.accept(ModItems.FLUID_EXTRACTOR_PIPE.get());
        out.accept(ModItems.SAWDUST.get());
        out.accept(ModItems.FLAX_SEEDS.get());
        out.accept(ModItems.MAIZE.get());
        out.accept(ModItems.RAPESEED.get());
        ModItems.ODD_CROPS.forEach(out::accept);
        out.accept(ModItems.RICE.get());
        out.accept(ModItems.GLOWCAP.get());
        out.accept(ModItems.RICE_BREAD.get());
        out.accept(ModItems.RICE_BALL.get());
        out.accept(ModItems.TIN_CAN.get());
        out.accept(ModItems.CANNED_FOOD.get());
        out.accept(ModItems.TIN_ORE.get());
        out.accept(ModItems.DEEPSLATE_TIN_ORE.get());
        out.accept(ModItems.RAW_TIN.get());
        out.accept(ModItems.CRUSHED_IRON.get());
        out.accept(ModItems.CRUSHED_COPPER.get());
        out.accept(ModItems.CRUSHED_GOLD.get());
        out.accept(ModItems.CRUSHED_TIN.get());
        ModItems.GEM_POWDERS.forEach(out::accept);
        out.accept(ModItems.TIN_INGOT.get());
        out.accept(ModItems.CRUCIBLE.get());
        out.accept(ModItems.CRUCIBLE_LINING.get());
        out.accept(ModItems.BRONZE_INGOT.get());
        out.accept(ModItems.KILN_BRICKS.get());
        out.accept(ModItems.BRICK_DUST.get());
        out.accept(ModItems.FIRE_CLAY.get());
        out.accept(ModItems.FIRE_BRICKS.get());
        out.accept(ModItems.ENCASED_FIRE_BRICKS.get());
        out.accept(ModItems.COKE_OVEN.get());
        out.accept(ModItems.COKE.get());
        out.accept(ModFluids.CREOSOTE.bucket.get());
        out.accept(ModFluids.OIL.bucket.get());
        out.accept(ModFluids.DIESEL.bucket.get());
        out.accept(ModFluids.PLANT_OIL.bucket.get());
        out.accept(ModFluids.ETHANOL.bucket.get());
        out.accept(ModFluids.BIODIESEL.bucket.get());
        out.accept(ModFluids.TAR.bucket.get());
        out.accept(ModFluids.KEROSENE.bucket.get());
        out.accept(ModFluids.ROCKET_FUEL.bucket.get());
        out.accept(ModFluids.LUNAR_SOLUTION.bucket.get());
        out.accept(ModFluids.BRINE.bucket.get());
        out.accept(ModFluids.EXPERIENCE.bucket.get());
        out.accept(ModItems.ASPHALT.get());
        out.accept(ModItems.ASPHALT_SLAB.get());
        out.accept(ModItems.BLAST_FURNACE.get());
        out.accept(ModItems.STEEL_INGOT.get());
        out.accept(ModItems.STEEL_PLATE.get());
        out.accept(ModItems.STEEL_BLOCK.get());
        out.accept(ModItems.TITANIUM_PILE.get());
        out.accept(ModItems.NEODYMIUM_PILE.get());
        out.accept(ModItems.TITANIUM_DUST.get());
        out.accept(ModItems.TITANIUM_INGOT.get());
        out.accept(ModItems.TITANIUM_PLATE.get());
        out.accept(ModItems.TITANIUM_BLOCK.get());
        out.accept(ModItems.BAUXITE.get());
        out.accept(ModItems.ALUMINIUM_INGOT.get());
        out.accept(ModItems.ALUMINIUM_PLATE.get());
        out.accept(ModItems.ALUMINIUM_BLOCK.get());
        out.accept(ModItems.STEEL_PICKAXE.get());
        out.accept(ModItems.STEEL_AXE.get());
        out.accept(ModItems.STEEL_SHOVEL.get());
        out.accept(ModItems.STEEL_HOE.get());
        out.accept(ModItems.STEEL_SWORD.get());
        out.accept(ModItems.BACKPACK.get());
        out.accept(ModItems.SLEEPING_BAG.get());
        out.accept(ModItems.HAMMOCK.get());
        out.accept(ModItems.DIVING_HELMET.get());
        out.accept(ModItems.ROCK_DRILL.get());
        out.accept(ModItems.FLAMETHROWER.get());
        out.accept(ModItems.WHISTLE.get());
        out.accept(ModItems.CALLIOPE.get());
        out.accept(ModItems.SPRINKLER.get());
        out.accept(ModItems.CULTIVATOR.get());
        ModItems.CULTIVATOR_PARTS.forEach(part -> out.accept(part.get()));
        out.accept(ModItems.BUILDERS_WAND.get());
        out.accept(ModItems.POCKET_WORKBENCH.get());
        out.accept(ModItems.TRAMPOLINE.get());
        out.accept(ModItems.SOFA.get());
        out.accept(ModItems.HOT_TUB.get());
        out.accept(ModItems.SAUNA_STOVE.get());
        out.accept(ModItems.SMOKE_MACHINE.get());
        out.accept(ModItems.LASER_PROJECTOR.get());
        out.accept(ModItems.STAR_PROJECTOR.get());
        out.accept(ModItems.FOUNTAIN_JET.get());
        out.accept(ModItems.ARCADE_MACHINE.get());
        out.accept(ModItems.EMPTY_BALLOON.get());
        out.accept(ModItems.BALLOON.get());
        out.accept(ModItems.KITE.get());
        out.accept(ModItems.DRAUGHTS_TABLE.get());
        out.accept(ModItems.TELESCOPE.get());
        out.accept(ModItems.PERISCOPE.get());
        out.accept(ModItems.PERISCOPE_TUBE.get());
        out.accept(ModItems.ORRERY.get());
        List.of(ModItems.GOLF_CLUB, ModItems.GOLF_BALL, ModItems.GOLF_HOLE, ModItems.GOLF_GREEN, ModItems.LAWN).forEach(out::accept);
        out.accept(ModItems.CONFETTI.get());
        out.accept(ModItems.FLARE.get());
        out.accept(ModItems.HANG_GLIDER.get());
        out.accept(ModItems.RAW_PIZZA.get());
        out.accept(ModItems.CHEESE.get());
        out.accept(ModItems.PIZZA.get());
        out.accept(ModItems.LAVA_GENERATOR.get());
        out.accept(ModItems.THERMOPILE.get());
        out.accept(ModItems.RELAY.get());
        out.accept(ModItems.BRAZIER.get());
        ModItems.BIOFUEL.forEach(out::accept);
        ModItems.FUSION.forEach(out::accept);
        for (DyeColor colour : DyeColor.values()) {
            out.accept(ModItems.FOCUS_LENS.get().of(colour));
        }
        out.accept(ModItems.LIGHTNING_TOWER.get());
        out.accept(ModItems.GRAPPLING_HOOK.get());
        out.accept(ModItems.DISCO_FLOOR.get());
        out.accept(ModItems.WOODWORKING_BENCH.get());
        ModItems.WOODWORK.forEach(out::accept);
        out.accept(ModItems.TABLE_LAMP.get());
        out.accept(ModItems.SCARECROW.get());
        out.accept(ModItems.LAVA_LAMP.get());
        out.accept(ModItems.WIND_CHIMES.get());
        out.accept(ModItems.WRAPPING_PAPER.get());
        out.accept(ModItems.PRESENT.get());
        out.accept(ModItems.CURTAIN.get());
        out.accept(ModItems.ENDER_CRATE.get());
        out.accept(ModItems.ENDER_TANK.get());
        out.accept(ModItems.RECALL_DEVICE.get());
        out.accept(ModItems.MOON_CRYSTAL.get());
        out.accept(ModItems.LIFE_SUPPORT.get());
        out.accept(ModItems.OXYGEN_VENT.get());
        ModItems.GREENHOUSE.forEach(out::accept);
        out.accept(ModItems.TERRAFORMER.get());
        out.accept(ModItems.MOON_FIELD.get());
        out.accept(ModItems.MOON_LAMP.get());
        out.accept(ModItems.ROAD_LINE.get());
        out.accept(ModItems.FINISH_LINE.get());
        out.accept(ModItems.RACE_POST.get());
        out.accept(ModItems.ROAD_ARROW.get());
        out.accept(ModItems.ROAD_CROSSING.get());
        out.accept(ModItems.ROAD_PARKING.get());
        out.accept(ModItems.FUEL_PUMP.get());
        out.accept(ModItems.SHOWCASE.get());
        out.accept(ModItems.AQUARIUM.get());
        out.accept(ModItems.WEATHER_STATION.get());
        out.accept(ModItems.MOON_PANEL.get());
        out.accept(ModItems.MOON_CHEESE.get());
        out.accept(ModItems.MOON_BOOTS.get());
        out.accept(ModItems.MOON_ROCK.get());
        out.accept(ModItems.MOON_BRICKS.get());
        out.accept(ModItems.MOON_STONE.get());
        out.accept(ModItems.MOON_DUST.get());
        out.accept(ModItems.MOON_CHEESE_ORE.get());
        out.accept(ModItems.MOON_CRYSTAL_ORE.get());
        out.accept(ModItems.MARE_STONE.get());
        out.accept(ModItems.ILMENITE_ORE.get());
        out.accept(ModItems.ILMENITE.get());
        ModItems.MARS.forEach(item -> out.accept(item.get()));
        ModItems.BELT.forEach(item -> out.accept(item.get()));
        out.accept(ModItems.MISSION_CONTROL.get());
        out.accept(ModItems.DRAFTING_TABLE.get());
        out.accept(ModItems.PARCEL_OFFICE.get());
        out.accept(ModItems.ROBOT_ARM.get());
        out.accept(ModItems.NEON_SIGN.get());
        out.accept(ModItems.SKY_SIGN.get());
        out.accept(ModItems.EXPERIENCE_DRAIN.get());
        out.accept(ModItems.ENGRAVER.get());
        out.accept(ModItems.BREWING_VAT.get());
        out.accept(ModItems.TRADING_POST.get());
        out.accept(ModItems.VAPORIZER.get());
        out.accept(ModItems.TELEPORT_JAMMER.get());
        out.accept(ModItems.POCKET_ROOM.get());
        out.accept(ModItems.MONSTER_MACHINE.get());
        out.accept(ModItems.FREEZER.get());
        out.accept(ModItems.MELTER.get());
        out.accept(ModItems.CARRIER_FRAME.get());
        out.accept(ModItems.CARRIER_RAIL.get());
        out.accept(ModItems.CARRIER_MOTOR.get());
        out.accept(ModItems.PASSENGER_TUBE.get());
        out.accept(ModItems.COFFEE_MACHINE.get());
        out.accept(ModItems.POPCORN_MACHINE.get());
        out.accept(ModItems.POPCORN.get());
        out.accept(ModItems.COFFEE_BEANS.get());
        out.accept(ModItems.ROASTED_COFFEE_BEANS.get());
        out.accept(ModItems.CUP.get());
        out.accept(ModItems.COFFEE.get());
        out.accept(ModItems.TEA_LEAVES.get());
        out.accept(ModItems.DRIED_TEA.get());
        out.accept(ModItems.TEA.get());
        out.accept(ModItems.LEMON_TEA.get());
        out.accept(ModItems.HONEY_TEA.get());
        out.accept(ModItems.KEG.get());
        ModItems.BREWS.values().forEach(out::accept);
        ModItems.FRUIT_SAPLINGS.values().forEach(sapling -> out.accept(sapling.get()));
        ModItems.FRUIT_LEAVES.values().forEach(leaves -> out.accept(leaves.get()));
        out.accept(ModItems.LEMON.get());
        out.accept(ModItems.MANGO.get());
        out.accept(ModItems.WALNUT.get());
        out.accept(ModItems.WALNUT_COOKIE.get());
        out.accept(ModItems.MAPLE_SAPLING.get());
        out.accept(ModItems.MAPLE_LEAVES.get());
        out.accept(ModItems.TREE_TAP.get());
        out.accept(ModItems.MAPLE_SYRUP.get());
        out.accept(ModItems.PANCAKES.get());
        ModItems.TIMBER.forEach(out::accept);
        out.accept(ModItems.FRUIT_SALAD.get());
        out.accept(ModItems.MULCH.get());
        out.accept(ModItems.FERTILIZER.get());
        out.accept(ModItems.RADAR.get());
        out.accept(ModItems.PAINT_SPRAYER.get());
        out.accept(ModItems.PHONOGRAPH.get());
        out.accept(ModItems.SPEAKER.get());
        out.accept(ModItems.SEQUENCER.get());
        out.accept(ModItems.TOY_RAILS.get());
        out.accept(ModItems.TOY_TRAIN.get());
        ModItems.RECORDS.forEach(out::accept);
        out.accept(ModItems.SHEARER.get());
        out.accept(ModItems.FEEDING_TROUGH.get());
        out.accept(ModItems.BEE_SMOKER.get());
        out.accept(ModItems.BEEHOUSE.get());
        out.accept(ModItems.APIARY.get());
        out.accept(ModItems.BEE_TOWER.get());
        out.accept(ModItems.GRAND_APIARY.get());
        ModItems.FRAMES.forEach(frame -> out.accept(frame.get()));
        ModItems.SWARMS.values().forEach(swarm -> out.accept(swarm.get()));
        out.accept(ModItems.BEESWAX.get());
        ModItems.COMBS.values().forEach(comb -> out.accept(comb.get()));
        out.accept(ModItems.CENTRIFUGE.get());
        out.accept(ModItems.PRINTING_PRESS.get());
        out.accept(ModItems.NEWSPAPER.get());
        out.accept(ModItems.HONEY.get());
        out.accept(ModItems.BEE_GLUE.get());
        out.accept(ModItems.SALTPETRE.get());
        out.accept(ModItems.SULPHUR_ORE.get());
        out.accept(ModItems.SULPHUR.get());
        out.accept(ModItems.POLLEN.get());
        out.accept(ModItems.ROYAL_JELLY.get());
        out.accept(ModItems.FLOOD_GATE.get());
        out.accept(ModItems.STEAM_CANNON.get());
        out.accept(ModItems.LOCOMOTIVE.get());
        out.accept(ModItems.DIESEL_LOCOMOTIVE.get());
        out.accept(ModItems.SUPERCONDUCTING_LOCOMOTIVE.get());
        out.accept(ModItems.COPPER_COIL.get());
        out.accept(ModItems.CIRCUIT.get());
        out.accept(ModItems.MACHINE_CASING.get());
        out.accept(ModItems.STEEL_CASING.get());
        out.accept(ModItems.ENGINE_CYLINDER.get());
        out.accept(ModItems.COPPER_CABLE.get());
        out.accept(ModItems.INSULATED_COPPER_CABLE.get());
        out.accept(ModItems.SUPERCONDUCTING_CABLE.get());
        out.accept(ModItems.POWER_POLE.get());
        out.accept(ModItems.POWER_LINE.get());
        out.accept(ModItems.ALUMINIUM_LINE.get());
        out.accept(ModItems.ACCUMULATOR.get());
        ModItems.REINFORCED.forEach(out::accept);
        ModItems.DYNAMITES.forEach(out::accept);
        ModItems.CHARGES.forEach(out::accept);
        ModItems.ELECTRIC.forEach(out::accept);
        ModItems.MAGNETS.forEach(out::accept);
        out.accept(ModItems.SODIUM.get());
        out.accept(ModItems.GEOTHERMAL_WELL.get());
        out.accept(ModItems.WELL_PIPE.get());
        out.accept(ModItems.HEAT_EXCHANGER.get());
        out.accept(ModItems.EVAPORATOR.get());
        out.accept(ModItems.MIRROR.get());
        out.accept(ModItems.LITHIUM.get());
        out.accept(ModItems.SCRAP.get());
        out.accept(ModItems.SCRAP_BOX.get());
        out.accept(ModItems.WRENCH.get());
        CoverItem.examples().forEach(out::accept);
        out.accept(ModItems.LINE_TESTER.get());
        out.accept(ModItems.LINKING_TOOL.get());
        ModItems.NUCLEAR.forEach(out::accept);
        List.of(ModItems.SPEED_CARD, ModItems.SORTING_CARD, ModItems.BATTERY, ModItems.ELECTRIC_DRILL, ModItems.CHAINSAW, ModItems.ELECTRIC_SWORD, ModItems.BLUEPRINT, ModItems.STASIS_CAPSULE, ModItems.HAND_TRUCK, ModItems.EXCHANGER, ModItems.MAGNET, ModItems.ORE_SCANNER, ModItems.MINING_LASER, ModItems.TRACTOR_BEAM, ModItems.JETPACK, ModItems.GOGGLES, ModItems.ELECTRIC_LEGGINGS, ModItems.SPRING_BOOTS, ModItems.VOLT_HELMET, ModItems.VOLT_CHESTPLATE, ModItems.VOLT_LEGGINGS, ModItems.VOLT_BOOTS, ModItems.ECLIPSE_HELMET, ModItems.ECLIPSE_CHESTPLATE, ModItems.ECLIPSE_LEGGINGS, ModItems.ECLIPSE_BOOTS, ModItems.NOVA_HELMET, ModItems.NOVA_CHESTPLATE, ModItems.NOVA_LEGGINGS, ModItems.NOVA_BOOTS, ModItems.ZERO_G_CHESTPLATE).forEach(i -> out.accept(PoweredSuit.full(i.toStack())));
        out.accept(ModItems.TANK_CART.get());
        out.accept(ModItems.PASSENGER_CARRIAGE.get());
        out.accept(ModItems.SNOW_PLOUGH.get());
        out.accept(ModItems.HANDCAR.get());
        out.accept(ModItems.TUNNEL_BORE.get());
        out.accept(ModItems.STATION_RAIL.get());
        out.accept(ModItems.TRAIN_SCHEDULE.get());
        out.accept(ModItems.LOADING_STATION.get());
        out.accept(ModItems.WATER_TOWER.get());
        out.accept(ModItems.EXPORT_DEPOT.get());
        ModItems.TROPHIES.forEach(out::accept);
        out.accept(ModItems.SIGNAL_RAIL.get());
        out.accept(ModItems.LEVEL_CROSSING.get());
        out.accept(ModItems.LAUNCH_PAD.get());
        out.accept(ModItems.ROUTING_RAIL.get());
        out.accept(ModItems.STEEL_RAIL.get());
        out.accept(ModItems.MAGLEV_RAIL.get());
        out.accept(ModItems.MAGLEV_FEEDER.get());
        out.accept(ModItems.ENDER_POUCH.get());
        out.accept(ModItems.SUNSHINE_ROCKET.get());
        out.accept(ModItems.STORM_ROCKET.get());
        out.accept(ModItems.LASER_SATELLITE.get());
        out.accept(ModItems.TARGET_MARKER.get());
        out.accept(ModItems.CABLE_CAR_STATION.get());
        out.accept(ModItems.CABLE_PYLON.get());
        out.accept(ModItems.STEEL_ROPE.get());
        out.accept(ModItems.ZIP_POST.get());
        out.accept(ModItems.ZIP_ROPE.get());
        out.accept(ModItems.HOT_AIR_BALLOON.get());
        out.accept(ModItems.STEAMBOAT.get());
        out.accept(ModItems.ROAD_CAR.get());
        out.accept(ModItems.MOWER.get());
        out.accept(ModItems.TRAILER.get());
        out.accept(ModItems.STREET_LAMP.get());
        out.accept(ModItems.LIGHTHOUSE.get());
        List.of(ModItems.SLEDGE, ModItems.SKATES, ModItems.SNOWBALL_GUN).forEach(out::accept);
        out.accept(ModItems.GAUGE.get());
        out.accept(ModItems.DISPLAY_BOARD.get());
        out.accept(ModItems.MAP_BOARD.get());
        out.accept(ModItems.NOTICE_BOARD.get());
        out.accept(ModItems.ALARM.get());
        out.accept(ModItems.STATION_CLOCK.get());
        out.accept(ModItems.CUCKOO_CLOCK.get());
        out.accept(ModItems.TOWER_BELL.get());
        out.accept(ModItems.STEEL_DOOR.get());
        out.accept(ModItems.STEEL_TRAPDOOR.get());
        out.accept(ModItems.KEYPAD.get());
        out.accept(ModItems.LOGIC_PLATE.get());
        out.accept(ModItems.WATCHER.get());
        out.accept(ModItems.STEP_CONTROLLER.get());
        out.accept(ModItems.HOURGLASS.get());
        ModItems.REDSTONE_CABLES.forEach(out::accept);
        ModItems.NEON_TUBES.forEach(out::accept);
        out.accept(ModItems.GARLAND_HOOK.get());
        out.accept(ModItems.STRING_LIGHTS.get());
        out.accept(ModItems.BUNTING.get());
        out.accept(ModItems.BULLET.get());
        out.accept(ModItems.BARBED_WIRE.get());
        out.accept(ModItems.LAND_MINE.get());
        out.accept(ModItems.RADIO.get());
        out.accept(ModItems.PAGER.get());
        out.accept(ModItems.REMOTE.get());
        out.accept(ModItems.CATWALK.get());
        ModItems.FACTORY.forEach(out::accept);
        ModItems.MARBLE.forEach(out::accept);
        ModItems.MASONRY.forEach(out::accept);
        out.accept(ModItems.TREATED_PLANKS.get());
        out.accept(ModItems.TREATED_STAIRS.get());
        out.accept(ModItems.TREATED_SLAB.get());
        out.accept(ModItems.COPPER_PLATE.get());
        out.accept(ModItems.BRONZE_PLATE.get());
        ModItems.METAL_CHESTS.forEach(out::accept);
        ModItems.TANKS.forEach(out::accept);
        ModItems.CRATES.forEach(out::accept);
    }

    private ModCreativeTabs() {}

    static void init() {}
}
