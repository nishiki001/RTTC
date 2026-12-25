package io.github.nishiki001.rttc.data;

import com.google.common.collect.Iterables;
import io.github.nishiki001.rttc.registry.Liquid;
import java.util.stream.Stream;
import net.minecraft.world.item.BlockItem;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.orchard.Fruit;
import io.github.nishiki001.rttc.content.pipe.Kind;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/** Item models (tools handheld, block items point at their block model). */
public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper files) {
        super(output, RTTC.MODID, files);
    }

    @Override
    protected void registerModels() {
        for (String tool : ModSpriteSourceProvider.TOOLS) {
            tool("flint_" + tool, ModSpriteSourceProvider.flintTool(tool));
            tool("steel_" + tool, ModSpriteSourceProvider.steelTool(tool));
        }
        basicItem(ModItems.STEEL_INGOT.get());
        basicItem(ModItems.STEEL_PLATE.get());
        basicItem(ModItems.TITANIUM_PILE.get());
        basicItem(ModItems.NEODYMIUM_PILE.get());
        basicItem(ModItems.TITANIUM_DUST.get());
        basicItem(ModItems.TITANIUM_INGOT.get());
        basicItem(ModItems.TITANIUM_PLATE.get());
        basicItem(ModItems.ALUMINIUM_INGOT.get());
        basicItem(ModItems.ALUMINIUM_PLATE.get());
        basicItem(ModItems.ALUMINIUM_LINE.get());
        simpleBlockItem(ModBlocks.BAUXITE.get());
        simpleBlockItem(ModBlocks.ALUMINIUM_BLOCK.get());
        basicItem(ModItems.FIRE_STARTER.get());
        basicItem(ModItems.ADOBE.get());
        basicItem(ModItems.ADOBE_BRICK.get());
        basicItem(ModItems.SIDING.get());
        basicItem(ModItems.FLOUR.get());
        basicItem(ModItems.BRICK_DUST.get());
        basicItem(ModItems.FIRE_CLAY.get());
        basicItem(ModItems.TANNING_AGENT.get());
        basicItem(ModItems.FLAX_SEEDS.get());
        basicItem(ModItems.MAIZE.get());
        basicItem(ModItems.POPCORN.get());
        basicItem(ModItems.RAPESEED.get());
        ModItems.ODD_CROPS.forEach(crop -> basicItem(crop.get()));
        for (Liquid liquid : List.of(ModFluids.ETHANOL, ModFluids.PLANT_OIL, ModFluids.BIODIESEL)) {
            basicItem(liquid.bucket.get());
        }
        ModBlocks.WOODWORK.forEach(work -> withExistingParent(work.getId().getPath(), mcLoc("block/block")).texture("particle", mcLoc("block/oak_planks"))); // TwoWoodsItemModel shows the rest
        for (var part : List.of(ModBlocks.WOODWORKING_BENCH, ModBlocks.WATER_TOWER, ModBlocks.STORE_DESK, ModBlocks.STORAGE_INTERFACE, ModBlocks.QUANTUM_STORAGE, ModBlocks.STORAGE_UNIT, ModBlocks.EXPORT_PORT, ModBlocks.CRAFTING_PORT, ModBlocks.EXPORT_DEPOT, ModBlocks.CORE_LASER, ModBlocks.WARP_GATE, ModBlocks.ARC_FURNACE, ModBlocks.PARTICLE_COLLIDER, ModBlocks.RADIO_TELESCOPE, ModBlocks.ELECTROLYSIS_HALL, ModBlocks.ASTEROID_CATCHER, ModBlocks.INDUCTION_SPIRE, ModBlocks.ATMOSPHERE_SPIRE, ModBlocks.LEACHING_PLANT, ModBlocks.CRYSTAL_VAT, ModBlocks.SPACE_ELEVATOR, ModBlocks.ORBITAL_DOCK, ModBlocks.SUPPLY_CANNON, ModBlocks.LASER_LENS, ModBlocks.GRAND_APIARY, ModBlocks.LOADING_STATION, ModBlocks.FUSION_REACTOR, ModBlocks.TITANIUM_SHELL, ModBlocks.FUSION_COIL)) {
            simpleBlockItem(part.get());
        }
        for (var machine : List.of(ModBlocks.SEED_PRESS, ModBlocks.FERMENTER, ModBlocks.BIO_REFINERY, ModBlocks.COMBUSTION_GENERATOR)) {
            simpleBlockItem(machine.get());
        }
        basicItem(ModItems.SUPPLY_FLARE.get());
        basicItem(ModItems.RICE.get());
        basicItem(ModItems.RICE_BREAD.get());
        basicItem(ModItems.RICE_BALL.get());
        basicItem(ModItems.TIN_CAN.get());
        basicItem(ModItems.CANNED_FOOD.get());
        basicItem(ModItems.IRON_PLATE.get());
        basicItem(ModItems.COPPER_PLATE.get());
        basicItem(ModItems.BRONZE_PLATE.get());
        for (var crate : ModItems.CRATES) {
            withExistingParent(crate.getId().getPath(), modLoc("block/" + crate.getId().getPath()));
        }
        for (var tank : ModItems.TANKS) {
            withExistingParent(tank.getId().getPath(), modLoc("block/" + tank.getId().getPath()));
        }
        for (var chest : ModItems.METAL_CHESTS) {
            withExistingParent(chest.getId().getPath(), mcLoc("item/chest")).texture("particle", modLoc("block/" + chest.getId().getPath()));
        }
        basicItem(ModItems.RAW_TIN.get());
        basicItem(ModItems.CRUSHED_IRON.get());
        basicItem(ModItems.CRUSHED_COPPER.get());
        basicItem(ModItems.CRUSHED_GOLD.get());
        basicItem(ModItems.CRUSHED_TIN.get());
        basicItem(ModItems.TIN_INGOT.get());
        basicItem(ModItems.BRONZE_INGOT.get());
        basicItem(ModItems.COKE.get());
        basicItem(ModFluids.CREOSOTE.bucket.get());
        basicItem(ModFluids.EXPERIENCE.bucket.get());
        withExistingParent("neon_sign", mcLoc("item/generated")).texture("layer0", modLoc("item/neon_sign"));
        basicItem(ModFluids.OIL.bucket.get());
        basicItem(ModFluids.DIESEL.bucket.get());
        basicItem(ModFluids.TAR.bucket.get());
        basicItem(ModFluids.KEROSENE.bucket.get());
        basicItem(ModFluids.ROCKET_FUEL.bucket.get());
        basicItem(ModFluids.LUNAR_SOLUTION.bucket.get());
        basicItem(ModFluids.BRINE.bucket.get());
        simpleBlockItem(ModBlocks.GEOTHERMAL_WELL.get());
        simpleBlockItem(ModBlocks.HEAT_EXCHANGER.get());
        simpleBlockItem(ModBlocks.WELL_PIPE.get());
        simpleBlockItem(ModBlocks.EVAPORATOR.get());
        simpleBlockItem(ModBlocks.SOLAR_TOWER.get());
        withExistingParent("heliostat", modLoc("block/heliostat_item"));
        simpleBlockItem(ModBlocks.MIRROR.get());
        withExistingParent("paint_sprayer", mcLoc("item/generated")).texture("layer0", modLoc("item/paint_sprayer")).texture("layer1", modLoc("item/paint_sprayer_paint"));
        withExistingParent("backpack", mcLoc("item/generated")).texture("layer0", modLoc("item/backpack")).texture("layer1", modLoc("item/backpack_overlay"));
        basicItem(ModItems.DIVING_HELMET.get());
        basicItem(ModItems.LOCOMOTIVE.get());
        basicItem(ModItems.DIESEL_LOCOMOTIVE.get());
        basicItem(ModItems.TANK_CART.get());
        basicItem(ModItems.PASSENGER_CARRIAGE.get());
        basicItem(ModItems.DINING_CAR.get());
        basicItem(ModItems.SNOW_PLOUGH.get());
        basicItem(ModItems.HANDCAR.get());
        basicItem(ModItems.COPPER_CABLE.get());
        basicItem(ModItems.INSULATED_COPPER_CABLE.get());
        basicItem(ModItems.SUPERCONDUCTING_CABLE.get());
        basicItem(ModItems.SODIUM.get());
        basicItem(ModItems.LITHIUM.get());
        basicItem(ModItems.COPPER_COIL.get());
        basicItem(ModItems.BATTERY.get());
        basicItem(ModItems.JETPACK.get());
        basicItem(ModItems.GOGGLES.get());
        basicItem(ModItems.ELECTRIC_LEGGINGS.get());
        basicItem(ModItems.SPRING_BOOTS.get());
        ModItems.VOLT_SUIT.forEach(piece -> basicItem(piece.get()));
        ModItems.ECLIPSE_SUIT.forEach(piece -> basicItem(piece.get()));
        ModItems.NOVA_SUIT.forEach(piece -> basicItem(piece.get()));
        basicItem(ModItems.ZERO_G_CHESTPLATE.get());
        handheldItem(ModItems.ELECTRIC_DRILL.get());
        handheldItem(ModItems.CHAINSAW.get());
        handheldItem(ModItems.MINING_LASER.get());
        handheldItem(ModItems.TRACTOR_BEAM.get());
        basicItem(ModItems.ORE_SCANNER.get());
        basicItem(ModItems.PAGER.get());
        basicItem(ModItems.REMOTE.get());
        basicItem(ModItems.LINE_TESTER.get());
        basicItem(ModItems.MAGNET.get());
        basicItem(ModItems.SUPPLY_LINK.get());
        basicItem(ModItems.STORAGE_TABLET.get());
        ItemModelBuilder card = withExistingParent("sorting_card", mcLoc("item/generated")).texture("layer0", modLoc("item/sorting_card_enchanted"));
        for (Kind kind : Kind.values()) {
            String name = "sorting_card_" + kind.getSerializedName();
            card.override().predicate(RTTC.id("kind"), kind.ordinal()).model(withExistingParent(name, mcLoc("item/generated")).texture("layer0", modLoc("item/" + name))).end();
        }
        ModelFile full = withExistingParent("stasis_capsule_full", mcLoc("item/generated")).texture("layer0", modLoc("item/stasis_capsule_full"));
        basicItem(ModItems.STASIS_CAPSULE.get()).override().predicate(RTTC.id("full"), 1).model(full).end();
        ModelFile blue = withExistingParent("safety_lamp_blue", mcLoc("item/generated")).texture("layer0", modLoc("item/safety_lamp_blue"));
        basicItem(ModItems.SAFETY_LAMP.get()).override().predicate(RTTC.id("gas"), 1).model(blue).end();
        basicItem(ModItems.BLUEPRINT.get());
        basicItem(ModItems.ENDER_POUCH.get());
        basicItem(ModItems.BULLET.get());
        basicItem(ModItems.CIRCUIT.get());
        handheldItem(ModItems.LINKING_TOOL.get());
        handheldItem(ModItems.BUILDERS_WAND.get());
        handheldItem(ModItems.EXCHANGER.get());
        handheldItem(ModItems.GRAPPLING_HOOK.get());
        handheldItem(ModItems.WRENCH.get());
        ModItems.NUCLEAR.forEach(item -> basicItem(item.get()));
        ModItems.MAGNETS.forEach(item -> basicItem(item.get()));
        simpleBlockItem(ModBlocks.MACHINE_CASING.get());
        simpleBlockItem(ModBlocks.ACCUMULATOR.get());
        basicItem(ModItems.MANUAL.get());
        ModItems.DYNAMITES.forEach(item -> basicItem(item.get()));
        simpleBlockItem(ModBlocks.CULTIVATOR.get());
        ModItems.CULTIVATOR_PARTS.forEach(item -> simpleBlockItem(item.get().getBlock()));
        ModItems.CHARGES.forEach(item -> simpleBlockItem(item.get().getBlock()));
        withExistingParent("gauge", modLoc("block/gauge_5"));
        simpleBlockItem(ModBlocks.RADIO.get());
        simpleBlockItem(ModBlocks.DISPLAY_BOARD.get());
        simpleBlockItem(ModBlocks.MAP_BOARD.get());
        simpleBlockItem(ModBlocks.NOTICE_BOARD.get());
        simpleBlockItem(ModBlocks.ALARM.get());
        simpleBlockItem(ModBlocks.STATION_CLOCK.get());
        simpleBlockItem(ModBlocks.CUCKOO_CLOCK.get());
        withExistingParent("tower_bell", modLoc("block/tower_bell_item"));
        simpleBlockItem(ModBlocks.RACE_POST.get()).transforms().transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(0, -3.5F, 0).scale(0.45F).end();
        simpleBlockItem(ModBlocks.KEYPAD.get());
        basicItem(ModItems.STEEL_DOOR.get());
        withExistingParent("steel_trapdoor", modLoc("block/steel_trapdoor_bottom"));
        withExistingParent("tremor_fern", "item/generated").texture("layer0", modLoc("block/tremor_fern"));
        withExistingParent("glowcap", "item/generated").texture("layer0", modLoc("block/glowcap"));
        withExistingParent("road_parking", "item/generated").texture("layer0", modLoc("block/road_parking"));
        withExistingParent("road_crossing", "item/generated").texture("layer0", modLoc("block/road_crossing"));
        withExistingParent("road_arrow", "item/generated").texture("layer0", modLoc("block/road_arrow"));
        withExistingParent("finish_line", "item/generated").texture("layer0", modLoc("block/finish_line"));
        withExistingParent("road_line", "item/generated").texture("layer0", modLoc("block/road_line"));
        simpleBlockItem(ModBlocks.SPRINKLER.get());
        basicItem(ModItems.POCKET_WORKBENCH.get());
        simpleBlockItem(ModBlocks.SMOKE_MACHINE.get());
        withExistingParent("trampoline", modLoc("block/trampoline"));
        withExistingParent("water_slide", modLoc("block/water_slide_flat"));
        withExistingParent("sofa", modLoc("block/sofa"));
        withExistingParent("hot_tub", modLoc("block/hot_tub"));
        ModBlocks.TROPHIES.forEach(trophy -> simpleBlockItem(trophy.get()));
        withExistingParent("table_lamp", modLoc("block/table_lamp_on"));
        basicItem(ModItems.ROPE_BRIDGE.get());
        withExistingParent("scarecrow", modLoc("block/scarecrow")).transforms().transform(ItemDisplayContext.GUI).rotation(20, 200, 0).translation(0, -3.5F, 0).scale(0.48F).end()
                .transform(ItemDisplayContext.GROUND).scale(0.3F).end().transform(ItemDisplayContext.FIXED).rotation(0, 180, 0).translation(0, -4, 0).scale(0.5F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 200, 0).translation(0, -1, 0).scale(0.22F).end().transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 180, 0).scale(0.35F).end();
        withExistingParent("chandelier", modLoc("block/chandelier_on")).transforms().transform(ItemDisplayContext.GUI).rotation(30, 225, 0).translation(0, 1, 0).scale(0.32F).end()
                .transform(ItemDisplayContext.GROUND).scale(0.2F).end().transform(ItemDisplayContext.FIXED).scale(0.35F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 45, 0).scale(0.25F).end().transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.22F).end();
        withExistingParent("lava_lamp", modLoc("block/lava_lamp_on"));
        withExistingParent("telescope", modLoc("block/telescope"));
        withExistingParent("periscope", modLoc("block/periscope"));
        withExistingParent("periscope_tube", modLoc("block/periscope_tube"));
        withExistingParent("street_lamp", modLoc("block/street_lamp"));
        withExistingParent("lighthouse", modLoc("block/lighthouse"));
        withExistingParent("present", modLoc("block/present"));
        basicItem(ModItems.WRAPPING_PAPER.get());
        withExistingParent("curtain", modLoc("block/curtain"));
        basicItem(ModItems.SLEEPING_BAG.get());
        basicItem(ModItems.HAMMOCK.get());
        basicItem(ModItems.TRAIN_SCHEDULE.get());
        simpleBlockItem(ModBlocks.LASER_PROJECTOR.get());
        simpleBlockItem(ModBlocks.FOUNTAIN_JET.get());
        basicItem(ModItems.CONFETTI.get());
        basicItem(ModItems.FLARE.get()).texture("layer1", modLoc("item/flare_head"));
        basicItem(ModItems.ARCADE_MACHINE.get());
        basicItem(ModItems.CLAW_MACHINE.get());
        basicItem(ModItems.DART.get());
        simpleBlockItem(ModBlocks.DART_BOARD.get());
        simpleBlockItem(ModBlocks.GALLERY.get());
        simpleBlockItem(ModBlocks.DRAUGHTS_TABLE.get());
        withExistingParent("pop_up_target", "item/generated").texture("layer0", modLoc("block/pop_up_target"));
        withExistingParent("bowling_pins", modLoc("block/bowling_pins_item"));
        withExistingParent("robot_arm", modLoc("block/robot_arm_item"));
        withExistingParent("swing", modLoc("block/swing_item"));
        withExistingParent("domino", modLoc("block/domino_item"));
        basicItem(ModItems.GOLF_BALL.get());
        handheldItem(ModItems.GOLF_CLUB.get());
        withExistingParent("golf_hole", modLoc("block/golf_hole_item"));
        withExistingParent("bowling_ball", modLoc("block/bowling_ball"));
        basicItem(ModItems.PIZZA.get());
        basicItem(ModItems.HANG_GLIDER.get());
        basicItem(ModItems.POGO_STICK.get()).transforms().transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).scale(0).end().transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).scale(0).end().end(); // a layer draws it
        basicItem(ModItems.RAW_PIZZA.get());
        basicItem(ModItems.CHEESE.get());
        simpleBlockItem(ModBlocks.LAVA_GENERATOR.get());
        simpleBlockItem(ModBlocks.THERMOPILE.get());
        simpleBlockItem(ModBlocks.RELAY.get());
        withExistingParent("fluid_valve", modLoc("block/fluid_valve_open"));
        simpleBlockItem(ModBlocks.FLUID_SPOUT.get());
        withExistingParent("brazier", modLoc("block/brazier_lit"));
        simpleBlockItem(ModBlocks.LIGHTNING_TOWER.get());
        withExistingParent("disco_floor", modLoc("block/disco_floor_0"));
        simpleBlockItem(ModBlocks.ENDER_TANK.get());
        simpleBlockItem(ModBlocks.ENDER_CRATE.get());
        simpleBlockItem(ModBlocks.MOON_FIELD.get());
        simpleBlockItem(ModBlocks.MOON_LAMP.get());
        basicItem(ModItems.RECALL_DEVICE.get());
        basicItem(ModItems.MOON_CRYSTAL.get());
        simpleBlockItem(ModBlocks.MOON_DUST.get());
        for (var item : Iterables.concat(ModItems.MARS, ModItems.BELT)) {
            if (item.get() instanceof BlockItem block) {
                simpleBlockItem(block.getBlock());
            } else {
                basicItem(item.get());
            }
        }
        simpleBlockItem(ModBlocks.MOON_CHEESE_ORE.get());
        simpleBlockItem(ModBlocks.MOON_CRYSTAL_ORE.get());
        simpleBlockItem(ModBlocks.MARE_STONE.get());
        simpleBlockItem(ModBlocks.ILMENITE_ORE.get());
        basicItem(ModItems.ILMENITE.get());
        simpleBlockItem(ModBlocks.LIFE_SUPPORT.get());
        simpleBlockItem(ModBlocks.OXYGEN_VENT.get());
        simpleBlockItem(ModBlocks.GREENHOUSE.get());
        simpleBlockItem(ModBlocks.TERRAFORMER.get());
        simpleBlockItem(ModBlocks.GREENHOUSE_GLASS.get());
        simpleBlockItem(ModBlocks.SHOWCASE.get());
        withExistingParent("aquarium", modLoc("block/aquarium_item"));
        simpleBlockItem(ModBlocks.KEG.get());
        simpleBlockItem(ModBlocks.RAID_SIREN.get());
        ModItems.BREWS.values().forEach(brew -> basicItem(brew.get()));
        simpleBlockItem(ModBlocks.FUEL_PUMP.get());
        simpleBlockItem(ModBlocks.WEATHER_STATION.get());
        simpleBlockItem(ModBlocks.MOON_PANEL.get());
        basicItem(ModItems.MOON_CHEESE.get());
        basicItem(ModItems.MOON_BOOTS.get());
        basicItem(ModItems.MOON_ROCK.get());
        simpleBlockItem(ModBlocks.MOON_BRICKS.get());
        simpleBlockItem(ModBlocks.MOON_STONE.get());
        simpleBlockItem(ModBlocks.MISSION_CONTROL.get());
        simpleBlockItem(ModBlocks.DRAFTING_TABLE.get());
        simpleBlockItem(ModBlocks.PARCEL_OFFICE.get());
        simpleBlockItem(ModBlocks.COLLECTOR.get());
        simpleBlockItem(ModBlocks.EXPERIENCE_DRAIN.get());
        simpleBlockItem(ModBlocks.MONSTER_MACHINE.get());
        simpleBlockItem(ModBlocks.ENGRAVER.get());
        simpleBlockItem(ModBlocks.BREWING_VAT.get());
        simpleBlockItem(ModBlocks.TRADING_POST.get());
        simpleBlockItem(ModBlocks.POCKET_ROOM.get());
        simpleBlockItem(ModBlocks.VAPORIZER.get());
        simpleBlockItem(ModBlocks.TELEPORT_JAMMER.get());
        simpleBlockItem(ModBlocks.FREEZER.get());
        simpleBlockItem(ModBlocks.MELTER.get());
        simpleBlockItem(ModBlocks.CARRIER_FRAME.get());
        simpleBlockItem(ModBlocks.CARRIER_MOTOR.get());
        cubeAll("passenger_tube", modLoc("block/passenger_tube")).renderType("cutout");
        basicItem(ModItems.COFFEE_BEANS.get());
        basicItem(ModItems.ROASTED_COFFEE_BEANS.get());
        basicItem(ModItems.CUP.get());
        basicItem(ModItems.COFFEE.get());
        for (var item : List.of(ModItems.TEA_LEAVES, ModItems.DRIED_TEA, ModItems.TEA, ModItems.LEMON_TEA, ModItems.HONEY_TEA, ModItems.LEMON, ModItems.MANGO, ModItems.FRUIT_SALAD, ModItems.FERTILIZER)) {
            basicItem(item.get());
        }
        for (var item : List.of(ModItems.WALNUT, ModItems.WALNUT_COOKIE, ModItems.MAPLE_SYRUP, ModItems.PANCAKES)) {
            basicItem(item.get());
        }
        simpleBlockItem(ModBlocks.MAPLE_LEAVES.get());
        withExistingParent("maple_sapling", mcLoc("item/generated")).texture("layer0", modLoc("block/maple_sapling"));
        simpleBlockItem(ModBlocks.TREE_TAP.get());
        ModBlocks.TIMBER.forEach((timber, parts) -> {
            ResourceLocation planks = modLoc("block/" + timber.id + "_planks");
            Stream.of(parts.log(), parts.wood(), parts.strippedLog(), parts.strippedWood(), parts.planks(), parts.stairs(), parts.slab(), parts.gate(), parts.plate()).forEach(block -> simpleBlockItem(block.get()));
            fenceInventory(timber.id + "_fence", planks);
            buttonInventory(timber.id + "_button", planks);
            withExistingParent(timber.id + "_trapdoor", modLoc("block/" + timber.id + "_trapdoor_bottom"));
            basicItem(parts.door().get().asItem());
        });
        for (Fruit fruit : Fruit.values()) {
            simpleBlockItem(ModBlocks.FRUIT_LEAVES.get(fruit).get());
            withExistingParent(fruit.id + "_sapling", mcLoc("item/generated")).texture("layer0", modLoc("block/" + fruit.id + "_sapling"));
        }
        simpleBlockItem(ModBlocks.COFFEE_MACHINE.get());
        simpleBlockItem(ModBlocks.POPCORN_MACHINE.get());
        simpleBlockItem(ModBlocks.RADAR.get());
        simpleBlockItem(ModBlocks.HOLOGRAM_TABLE.get());
        simpleBlockItem(ModBlocks.STAR_PROJECTOR.get());
        simpleBlockItem(ModBlocks.PHONOGRAPH.get());
        simpleBlockItem(ModBlocks.SPEAKER.get());
        simpleBlockItem(ModBlocks.SKY_SIGN.get());
        withExistingParent("orrery", modLoc("block/orrery_item"));
        simpleBlockItem(ModBlocks.SEQUENCER.get());
        simpleBlockItem(ModBlocks.WATCHER.get());
        simpleBlockItem(ModBlocks.STEP_CONTROLLER.get());
        withExistingParent("shearer", modLoc("block/shearer_item"));
        simpleBlockItem(ModBlocks.FEEDING_TROUGH.get());
        simpleBlockItem(ModBlocks.BAIT_POST.get());
        withExistingParent("sorting_gate", mcLoc("item/generated")).texture("layer0", modLoc("block/sorting_gate_adults"));
        simpleBlockItem(ModBlocks.APIARY.get());
        withExistingParent("centrifuge", modLoc("block/centrifuge_with_frames"));
        withExistingParent("wind_chimes", modLoc("block/wind_chimes_whole"));
        withExistingParent("hourglass", modLoc("block/hourglass"));
        withExistingParent("printing_press", modLoc("block/printing_press_with_rollers"));
        basicItem(ModItems.NEWSPAPER.get());
        withExistingParent("bee_tower", modLoc("block/bee_tower_whole"));
        ModItems.FRAMES.forEach(frame -> basicItem(frame.get()));
        ModItems.COMBS.values().forEach(comb -> basicItem(comb.get()));
        basicItem(ModItems.HONEY.get());
        basicItem(ModItems.BEE_GLUE.get());
        basicItem(ModItems.SALTPETRE.get());
        basicItem(ModItems.SULPHUR.get());
        basicItem(ModItems.SALT.get());
        withExistingParent("sulphur_ore", modLoc("block/sulphur_ore"));
        withExistingParent("volcanic_soil", modLoc("block/volcanic_soil"));
        basicItem(ModItems.POLLEN.get());
        simpleBlockItem(ModBlocks.BEEHOUSE.get());
        basicItem(ModItems.BEE_SMOKER.get());
        basicItem(ModItems.BEESWAX.get());
        basicItem(ModItems.ROYAL_JELLY.get());
        ModItems.SWARMS.values().forEach(swarm -> basicItem(swarm.get()));
        simpleBlockItem(ModBlocks.FLOOD_GATE.get());
        simpleBlockItem(ModBlocks.LAUNCH_PAD.get());
        basicItem(ModItems.LEVEL_CROSSING.get());
        withExistingParent("calliope", modLoc("block/calliope_1"));
        ModItems.NEON_TUBES.forEach(tube -> withExistingParent(tube.getId().getPath(), modLoc("block/neon_tube")));
        withExistingParent("barbed_wire", mcLoc("item/generated")).texture("layer0", modLoc("block/barbed_wire"));
        simpleBlockItem(ModBlocks.LAND_MINE.get());
        withExistingParent("storage_cable", modLoc("block/storage_cable_item"));
        ModItems.REDSTONE_CABLES.forEach(cable -> withExistingParent(cable.getId().getPath(), modLoc("block/redstone_cable_item")));
        withExistingParent("logic_plate", modLoc("block/logic_plate_and"));
        basicItem(ModItems.HOT_AIR_BALLOON.get());
        basicItem(ModItems.AIRSHIP.get());
        basicItem(ModItems.EMPTY_BALLOON.get());
        basicItem(ModItems.KITE.get()).texture("layer1", modLoc("item/kite_frame"));
        basicItem(ModItems.BALSA_GLIDER.get()).texture("layer1", modLoc("item/balsa_glider_paint"));
        basicItem(ModItems.BALLOON.get()).texture("layer1", modLoc("item/balloon_string"));
        basicItem(ModItems.STEAMBOAT.get());
        basicItem(ModItems.ROAD_CAR.get());
        basicItem(ModItems.BULLDOZER.get());
        basicItem(ModItems.EXCAVATOR.get());
        basicItem(ModItems.HOVERCRAFT.get());
        basicItem(ModItems.BICYCLE.get());
        basicItem(ModItems.MOTORBIKE.get());
        basicItem(ModItems.MONSTER_TRUCK.get());
        basicItem(ModItems.WALKER.get());
        basicItem(ModItems.BIPLANE.get());
        basicItem(ModItems.HELICOPTER.get());
        basicItem(ModItems.MOWER.get());
        basicItem(ModItems.WRECKING_CRANE.get());
        basicItem(ModItems.TRACTOR.get());
        basicItem(ModItems.FIRE_ENGINE.get());
        basicItem(ModItems.FORKLIFT.get());
        basicItem(ModItems.CAROUSEL.get());
        basicItem(ModItems.TRAILER.get());
        basicItem(ModItems.CARAVAN.get());
        basicItem(ModItems.SLEDGE.get());
        basicItem(ModItems.BUMPER_CAR.get());
        basicItem(ModItems.TOY_TRAIN.get());
        withExistingParent("toy_rails", "item/generated").texture("layer0", modLoc("block/toy_rails"));
        basicItem(ModItems.SKATES.get());
        handheldItem(ModItems.SNOWBALL_GUN.get());
        handheldItem(ModItems.FLAMETHROWER.get());
        basicItem(ModItems.ZIP_ROPE.get());
        basicItem(ModItems.TELEGRAPH_WIRE.get());
        basicItem(ModItems.STEEL_ROPE.get());
        withExistingParent("garland_hook", modLoc("block/garland_hook"));
        for (String garland : List.of("string_lights", "bunting")) {
            ItemModelBuilder model = withExistingParent(garland, mcLoc("item/generated")).texture("layer0", modLoc("item/" + garland));
            for (int i = 1; i <= 4; i++) {
                model.texture("layer" + i, modLoc("item/" + garland + "_" + i));
            }
        }
        ModItems.RECORDS.forEach(record -> basicItem(record.get()));
        basicItem(ModItems.POWER_LINE.get());
        simpleBlockItem(ModBlocks.POWER_POLE.get());
        basicItem(ModItems.SCRAP.get());
        basicItem(ModItems.SCRAP_BOX.get());
        basicItem(ModItems.SUNSHINE_ROCKET.get());
        basicItem(ModItems.BLACK_HOLE.get());
        basicItem(ModItems.STORM_ROCKET.get());
        basicItem(ModItems.LASER_SATELLITE.get());
        basicItem(ModItems.GOLDEN_RECORD.get());
        handheldItem(ModItems.TARGET_MARKER.get());
        simpleBlockItem(ModBlocks.ZIP_POST.get());
        simpleBlockItem(ModBlocks.TELEGRAPH.get());
        simpleBlockItem(ModBlocks.TELEGRAPH_POLE.get());
        simpleBlockItem(ModBlocks.CABLE_CAR_STATION.get());
        simpleBlockItem(ModBlocks.CABLE_PYLON.get());
        withExistingParent("steam_cannon", modLoc("block/steam_cannon_2"));
        withExistingParent("sentry_gun", modLoc("block/sentry_gun_item"));
        withExistingParent("searchlight", modLoc("block/searchlight_item"));
        simpleBlockItem(ModBlocks.CATWALK.get());
        for (var item : ModItems.FACTORY) {
            Block block = item.get().getBlock();
            if (block == ModBlocks.CHAIN_LINK_FENCE.get()) {
                withExistingParent("chain_link_fence", mcLoc("item/generated")).texture("layer0", modLoc("block/chain_link_fence"));
            } else if (block == ModBlocks.SHUTTER.get()) {
                withExistingParent("roller_shutter", modLoc("block/roller_shutter_top"));
            } else {
                simpleBlockItem(block);
            }
        }
        ModBlocks.MASONRY.forEach(stone -> {
            simpleBlockItem(stone.stairs().get());
            simpleBlockItem(stone.slab().get());
            wallInventory(stone.wall().getId().getPath(), modLoc("block/" + stone.block().getId().getPath()));
        });
        ModItems.REINFORCED.forEach(item -> simpleBlockItem(item.get().getBlock()));
        ModItems.ELECTRIC.stream().filter(item -> item.get().getBlock() != ModBlocks.LANDMARK.get()).forEach(item -> simpleBlockItem(item.get().getBlock()));
        withExistingParent("landmark", "item/generated").texture("layer0", modLoc("block/landmark"));
        basicItem(ModItems.TUNNEL_BORE.get());
        withExistingParent("station_rail", mcLoc("item/generated")).texture("layer0", modLoc("block/station_rail"));
        withExistingParent("signal_rail", mcLoc("item/generated")).texture("layer0", modLoc("block/signal_rail"));
        withExistingParent("routing_rail", mcLoc("item/generated")).texture("layer0", modLoc("block/routing_rail")).texture("layer1", modLoc("block/routing_rail_plate"));
        withExistingParent("maglev_rail", mcLoc("item/generated")).texture("layer0", modLoc("block/maglev_rail"));
        withExistingParent("maglev_feeder", modLoc("block/maglev_feeder"));
        withExistingParent("steel_rail", mcLoc("item/generated")).texture("layer0", modLoc("block/steel_rail"));
        withExistingParent("chain_lift_rail", mcLoc("item/generated")).texture("layer0", modLoc("block/chain_lift_rail"));
        withExistingParent("rock_drill", mcLoc("item/handheld")).texture("layer0", modLoc("item/rock_drill"));
        withExistingParent("hammer", mcLoc("item/handheld")).texture("layer0", modLoc("item/hammer"));
        for (String block : new String[] {"adobe_bricks", "bloomery", "air_hatch", "crucible", "crucible_lining", "bronze_casing", "encased_adobe_bricks", "encased_fire_bricks", "fluid_hatch",
                "steam_bloomery", "steam_crucible", "tin_ore", "deepslate_tin_ore", "kiln_bricks", "fire_bricks", "coke_oven", "blast_furnace", "steel_block", "titanium_block", "treated_planks",
                "treated_stairs", "treated_slab", "asphalt", "asphalt_slab", "whistle"}) {
            withExistingParent(block, modLoc("block/" + block));
        }
        withExistingParent("fluid_pipe", modLoc("block/fluid_pipe_item"));
        withExistingParent("wooden_fluid_pipe", modLoc("block/wooden_fluid_pipe_item"));
        for (var pipe : ModItems.ITEM_PIPES) {
            withExistingParent(pipe.getId().getPath(), modLoc("block/" + pipe.getId().getPath() + "_item"));
        }
        for (var item : ModItems.KINETIC) {
            String name = item.getId().getPath();
            withExistingParent(name, modLoc("block/" + switch (name) {
                case "water_wheel" -> "water_wheel_rotor";
                case "horse_mill" -> "horse_mill_item"; // with a shorter beam
                case "treadwheel" -> "treadwheel_rotor";
                case "windmill" -> "windmill_item"; // smaller sails
                case "bellows" -> "bellows_item"; // with its moving parts
                case "agitated_vat" -> "agitated_vat_item";
                case "steam_engine", "trip_hammer", "mechanical_actuator", "fan" -> name + "_item";
                default -> name;
            }));
        }
    }

    private void tool(String name, ResourceLocation sprite) {
        existingFileHelper.trackGenerated(sprite, TEXTURE); // made at load time, so there is no file to find
        withExistingParent(name, mcLoc("item/handheld")).texture("layer0", sprite);
    }
}
