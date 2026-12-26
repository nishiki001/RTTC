package io.github.nishiki001.rttc.compat.jei;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.BlastFurnaceScreen;
import io.github.nishiki001.rttc.client.BloomeryScreen;
import io.github.nishiki001.rttc.client.CrucibleScreen;
import io.github.nishiki001.rttc.client.KeyNames;
import io.github.nishiki001.rttc.client.RequestScreen;
import io.github.nishiki001.rttc.content.bees.CentrifugeBlockEntity;
import io.github.nishiki001.rttc.content.cover.CoverItem;
import io.github.nishiki001.rttc.content.electric.ElectricFurnaceBlockEntity;
import io.github.nishiki001.rttc.content.electric.ElectrolyzerBlockEntity;
import io.github.nishiki001.rttc.content.electric.ImplosionCompressorBlockEntity;
import io.github.nishiki001.rttc.content.electric.MaceratorBlockEntity;
import io.github.nishiki001.rttc.content.electric.PlatePressBlockEntity;
import io.github.nishiki001.rttc.content.fabricator.MatterFabricatorBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.MillstoneBlockEntity;
import io.github.nishiki001.rttc.content.kinetic.SawBlockEntity;
import io.github.nishiki001.rttc.content.laser.FocusLensItem;
import io.github.nishiki001.rttc.content.news.PrintingPressBlockEntity;
import io.github.nishiki001.rttc.content.steam.StampMillBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamEngineBlockEntity;
import io.github.nishiki001.rttc.content.steam.TripHammerBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.builder.IClickableIngredientFactory;
import mezz.jei.api.gui.handlers.IGuiContainerHandler;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.runtime.IClickableIngredient;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Only loaded by JEI, on the client. Nothing else may refer to this package: JEI is optional. */
@JeiPlugin
public final class RTTCJeiPlugin implements IModPlugin {
    private static final List<ProcessingCategory.Machine<?>> MACHINES = List.of(
            ProcessingCategory.Machine.onShaft(ModRecipes.SAWING, ModBlocks.SAW, SawBlockEntity.TICKS, SawBlockEntity.POWER, 1),
            ProcessingCategory.Machine.onShaft(ModRecipes.MILLING, ModBlocks.MILLSTONE, MillstoneBlockEntity.TICKS, MillstoneBlockEntity.POWER, 1),
            ProcessingCategory.Machine.onShaft(ModRecipes.PRINTING, ModBlocks.PRINTING_PRESS, PrintingPressBlockEntity.TICKS, PrintingPressBlockEntity.POWER, 1),
            ProcessingCategory.Machine.onShaft(ModRecipes.CENTRIFUGING, ModBlocks.CENTRIFUGE, CentrifugeBlockEntity.TICKS, CentrifugeBlockEntity.POWER, 1),
            ProcessingCategory.Machine.onShaft(ModRecipes.HAMMERING, ModBlocks.TRIP_HAMMER, TripHammerBlockEntity.TICKS, TripHammerBlockEntity.POWER,
                    SteamEngineBlockEntity.SPEED),
            ProcessingCategory.Machine.onShaft(ModRecipes.STAMPING, ModBlocks.STAMP_MILL, StampMillBlockEntity.TICKS, StampMillBlockEntity.POWER, StampMillBlockEntity.MIN_SPEED),
            ProcessingCategory.Machine.electric(ModRecipes.MACERATING, ModBlocks.MACERATOR, MaceratorBlockEntity.TICKS, MaceratorBlockEntity.WATTS),
            ProcessingCategory.Machine.electric(ModRecipes.PRESSING, ModBlocks.PLATE_PRESS, PlatePressBlockEntity.TICKS, PlatePressBlockEntity.WATTS),
            ProcessingCategory.Machine.electric(ModRecipes.IMPLODING, ModBlocks.IMPLOSION_COMPRESSOR, ImplosionCompressorBlockEntity.EACH * 20 / ImplosionCompressorBlockEntity.WATTS, ImplosionCompressorBlockEntity.WATTS),
            ProcessingCategory.Machine.electric(ModRecipes.ELECTROLYZING, ModBlocks.ELECTROLYZER, ElectrolyzerBlockEntity.TICKS, ElectrolyzerBlockEntity.WATTS),
            ProcessingCategory.Machine.electric(ModRecipes.COPYING, ModBlocks.MATTER_FABRICATOR, MatterFabricatorBlockEntity.TICKS, MatterFabricatorBlockEntity.WATTS),
            ProcessingCategory.Machine.electric(ModRecipes.ELECTRIC_SMELTING, ModBlocks.ELECTRIC_FURNACE, ElectricFurnaceBlockEntity.TICKS, ElectricFurnaceBlockEntity.WATTS));

    @Override
    public ResourceLocation getPluginUid() {
        return RTTC.id("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModItems.FOCUS_LENS.get(), new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return FocusLensItem.colour(stack);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return FocusLensItem.colour(stack).getName();
            }
        });
        registration.registerSubtypeInterpreter(ModItems.COVER.get(), new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                return CoverItem.block(stack);
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return CoverItem.block(stack).getDescriptionId();
            }
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new MultiblockCategory(gui), new SmeltingCategory(gui, SmeltingCategory.BLOOMERY, ModBlocks.BLOOMERY.get()),
                new SmeltingCategory(gui, SmeltingCategory.BLAST_FURNACE, ModBlocks.BLAST_FURNACE.get()), new AlloyingCategory(gui), new TanningCategory(gui),
                new CokingCategory(gui), new BeeCategory(gui));
        MACHINES.forEach(m -> registration.addRecipeCategories(m.category(gui)));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MultiblockCategory.TYPE, MultiblockCategory.pages());
        registration.addRecipes(SmeltingCategory.BLOOMERY, List.of(SmeltingCategory.iron()));
        registration.addRecipes(SmeltingCategory.BLAST_FURNACE, List.of(SmeltingCategory.steel()));
        registration.addRecipes(AlloyingCategory.type(), AlloyingCategory.recipes());
        registration.addRecipes(TanningCategory.type(), TanningCategory.recipes());
        registration.addRecipes(CokingCategory.type(), CokingCategory.recipes());
        registration.addRecipes(BeeCategory.TYPE, BeeCategory.recipes());
        registration.addItemStackInfo(List.of(ModItems.STONE_FLUID_PIPE.toStack(), ModItems.FLUID_PIPE.toStack(), ModItems.GOLDEN_FLUID_PIPE.toStack(), ModItems.TITANIUM_FLUID_PIPE.toStack()), KeyNames.translate("jei.rttc.fluid_pipe"));
        registration.addItemStackInfo(new ItemStack(ModItems.SORTING_FLUID_PIPE.get()), KeyNames.translate("jei.rttc.diamond_fluid_pipe"));
        registration.addItemStackInfo(new ItemStack(ModItems.FLUID_EXTRACTOR_PIPE.get()), KeyNames.translate("jei.rttc.wooden_fluid_pipe"));
        ModItems.ITEM_PIPES.forEach(pipe -> registration.addItemStackInfo(new ItemStack(pipe.get()), KeyNames.translate("jei.rttc." + pipe.getId().getPath())));
        registration.addItemStackInfo(new ItemStack(ModBlocks.DRILL.get()), KeyNames.translate("jei.rttc.drill"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.BEAM_ENGINE.get()), KeyNames.translate("jei.rttc.beam_engine"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.FAN.get()), KeyNames.translate("jei.rttc.fan"));
        registration.addItemStackInfo(List.of(ModItems.CABLE_CAR_STATION.toStack(), ModItems.CABLE_PYLON.toStack(), ModItems.STEEL_ROPE.toStack()), KeyNames.translate("jei.rttc.cable_car"));
        registration.addItemStackInfo(List.of(ModItems.EMPTY_BALLOON.toStack(), ModItems.BALLOON.toStack()), KeyNames.translate("jei.rttc.balloon"));
        registration.addItemStackInfo(ModItems.KITE.toStack(), KeyNames.translate("jei.rttc.kite"));
        registration.addItemStackInfo(ModItems.TELESCOPE.toStack(), KeyNames.translate("jei.rttc.telescope"));
        registration.addItemStackInfo(List.of(ModItems.PERISCOPE.toStack(), ModItems.PERISCOPE_TUBE.toStack()), Component.translatable("jei.rttc.periscope"));
        registration.addItemStackInfo(List.of(ModItems.WRAPPING_PAPER.toStack(), ModItems.PRESENT.toStack()), KeyNames.translate("jei.rttc.present"));
        registration.addItemStackInfo(ModItems.MULCH.toStack(), KeyNames.translate("jei.rttc.mulch"));
        registration.addItemStackInfo(ModItems.DRAUGHTS_TABLE.toStack(), KeyNames.translate("jei.rttc.draughts_table"));
        registration.addItemStackInfo(List.of(ModItems.GOLF_CLUB.toStack(), ModItems.GOLF_BALL.toStack(), ModItems.GOLF_HOLE.toStack(), ModItems.GOLF_GREEN.toStack()), KeyNames.translate("jei.rttc.golf"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.WINCH.get()), KeyNames.translate("jei.rttc.winch"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.CONVEYOR_BELT.get()), KeyNames.translate("jei.rttc.conveyor_belt"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.TRIP_HAMMER.get()), KeyNames.translate("jei.rttc.trip_hammer"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.STAMP_MILL.get()), KeyNames.translate("jei.rttc.stamp_mill"));
        registration.addItemStackInfo(new ItemStack(ModBlocks.ACTUATOR.get()), KeyNames.translate("jei.rttc.mechanical_actuator"));
        for (DeferredHolder<?, ? extends ItemLike> item : List.<DeferredHolder<?, ? extends ItemLike>>of(ModItems.BACKPACK, ModItems.DIVING_HELMET, ModItems.MAIZE, ModItems.POPCORN_MACHINE, ModItems.HAMMOCK, ModItems.FLAMETHROWER, ModItems.ROCK_DRILL, ModItems.WHISTLE, ModItems.PASSENGER_CARRIAGE, ModItems.LOCOMOTIVE, ModItems.TANK_CART, ModItems.TUNNEL_BORE,
                ModItems.TITANIUM_PILE, ModItems.NEODYMIUM_PILE, ModItems.TITANIUM_DUST, ModItems.TITANIUM_ROTOR, ModItems.RAW_NIOBIUM, ModItems.STAR_CRYSTAL, ModBlocks.LIGHT_BRIDGE, ModBlocks.AIR_CURTAIN, ModItems.TRACTOR_BEAM, ModBlocks.MIXING_TANK, ModItems.BATTERY, ModItems.BLUEPRINT, ModBlocks.BUILDER, ModBlocks.SENTRY_GUN, ModItems.ELECTRIC_DRILL, ModItems.TITANIUM_DRILL, ModItems.NIOBIUM_DRILL, ModItems.CHAINSAW, ModItems.TITANIUM_CHAINSAW, ModItems.NIOBIUM_CHAINSAW, ModItems.ELECTRIC_SWORD, ModItems.ORE_SCANNER, ModItems.MINING_LASER, ModItems.JETPACK, ModItems.GOGGLES, ModItems.ELECTRIC_LEGGINGS, ModItems.SPRING_BOOTS, ModItems.COPPER_CABLE, ModItems.INSULATED_COPPER_CABLE, ModItems.ACCUMULATOR, ModBlocks.DYNAMO, ModBlocks.COBALT_DYNAMO, ModBlocks.NEODYMIUM_DYNAMO, ModItems.COBALT_DUST, ModItems.NEODYMIUM_DUST, ModBlocks.SOLAR_PANEL, ModBlocks.FILLER, ModBlocks.LAMP, ModBlocks.SWITCH, ModBlocks.TRANSFORMER, ModBlocks.POWER_TERMINAL, ModBlocks.INVERTER, ModBlocks.ALTERNATOR, ModBlocks.GOLD_WINDING, ModBlocks.SUPERCONDUCTING_WINDING, ModItems.BRONZE_ROTOR, ModItems.STEEL_ROTOR, ModBlocks.TESLA_COIL, ModBlocks.MOTOR, ModBlocks.QUARRY, ModBlocks.LANDMARK,
                ModItems.MANUAL, ModItems.MAP_BOARD, ModItems.NOTICE_BOARD, ModItems.RACE_POST, ModItems.TOY_RAILS, ModItems.TOY_TRAIN, ModItems.SULPHUR, ModItems.HOURGLASS, ModItems.HOT_TUB, ModItems.SAUNA_STOVE, ModItems.SEQUENCER, ModItems.SLEDGE, ModItems.SKATES, ModItems.SNOWBALL_GUN, ModBlocks.WATER_TURBINE, ModItems.POWER_LINE, ModItems.SUPERCONDUCTING_CABLE, ModBlocks.AIR_COMPRESSOR, ModBlocks.CRYOSTAT, ModBlocks.BATTERY_BANK, ModBlocks.LINE_TRANSFORMER, ModItems.SMOKE_MACHINE, ModItems.BUILDERS_WAND, ModItems.POCKET_WORKBENCH, ModItems.RECALL_DEVICE, ModItems.WRENCH, ModItems.MISSION_CONTROL, ModItems.PIZZA, ModItems.LAVA_GENERATOR, ModItems.LIGHTNING_TOWER, ModItems.HANG_GLIDER, ModItems.STRING_LIGHTS, ModItems.LASER_PROJECTOR, ModItems.ARCADE_MACHINE, ModItems.FINISH_LINE, ModItems.TREE_TAP, ModItems.TRAMPOLINE, ModItems.SOFA, ModItems.SLEEPING_BAG, ModItems.CONFETTI, ModItems.BUNTING, ModItems.ZERO_G_CHESTPLATE, ModItems.DISCO_FLOOR, ModItems.GRAPPLING_HOOK, ModItems.ENDER_CRATE, ModItems.ENDER_TANK, ModItems.MOON_FIELD, ModItems.OXYGEN_VENT, ModItems.ROAD_CAR, ModItems.FUEL_PUMP, ModItems.WEATHER_STATION, ModItems.MOON_PANEL, ModItems.DRAFTING_TABLE, ModItems.PARCEL_OFFICE, ModItems.NEON_SIGN, ModItems.EXPERIENCE_DRAIN, ModItems.MONSTER_MACHINE, ModItems.FREEZER, ModItems.PASSENGER_TUBE, ModItems.CULTIVATOR, ModBlocks.DIFFUSER, ModBlocks.ENERGY_HATCH, ModBlocks.ITEM_HATCH, ModBlocks.HYGROMETER, ModBlocks.ACIDITY_SENSOR, ModBlocks.CULTIVATOR_MOTOR, ModItems.COFFEE_BEANS, ModItems.TEA_LEAVES, ModItems.TEA, ModItems.LEMON, ModItems.MANGO, ModItems.COFFEE_MACHINE, ModItems.COFFEE, ModItems.RADAR, ModItems.PHONOGRAPH, ModItems.PAINT_SPRAYER, ModItems.SHEARER, ModItems.FEEDING_TROUGH, ModItems.FLOOD_GATE, ModItems.LEVEL_CROSSING, ModItems.LAUNCH_PAD, ModItems.STATION_CLOCK, ModItems.STEEL_DOOR, ModItems.STEEL_TRAPDOOR, ModItems.KEYPAD, ModItems.CANNED_FOOD, ModItems.CALLIOPE, ModItems.SPRINKLER, ModItems.STEAMBOAT, ModBlocks.BLOCK_BREAKER, ModBlocks.BLOCK_PLACER, ModItems.GAUGE, ModItems.MAGNET, ModItems.ENDER_POUCH, ModItems.DISPLAY_BOARD, ModItems.ALARM, ModItems.SUNSHINE_ROCKET, ModItems.STORM_ROCKET, ModItems.LASER_SATELLITE, ModItems.TARGET_MARKER, ModBlocks.RECYCLER, ModItems.SCRAP_BOX, ModBlocks.CHARGING_PAD, ModItems.BARBED_WIRE, ModItems.LAND_MINE, ModItems.LOGIC_PLATE, ModItems.ZIP_ROPE, ModBlocks.MATTER_FABRICATOR, ModItems.HOT_AIR_BALLOON, ModItems.STEAM_CANNON, ModItems.RADIO, ModItems.CATWALK, ModBlocks.SHUTTER, ModItems.DYNAMITE, ModItems.STICKY_DYNAMITE, ModBlocks.INDUSTRIAL_TNT, ModBlocks.NUKE, ModBlocks.PUMP, ModFluids.OIL.bucket, ModFluids.DIESEL.bucket, ModFluids.TAR.bucket, ModFluids.KEROSENE.bucket, ModFluids.ROCKET_FUEL.bucket, ModBlocks.ASPHALT, ModBlocks.DISTILLATION_TOWER, ModBlocks.REFINERY, ModBlocks.DIESEL_ENGINE, ModItems.DIESEL_LOCOMOTIVE, ModBlocks.WORLD_ANCHOR, ModBlocks.PROJECTOR, ModBlocks.WORKBENCH, ModItems.LINKING_TOOL, ModBlocks.REACTOR, ModBlocks.STEAM_TURBINE, ModItems.FUEL_ROD, ModItems.COOLANT_CHANNEL, ModItems.NEUTRON_REFLECTOR,
                ModBlocks.CRYSTAL_VAT, ModBlocks.SEALED_CHARGE, ModBlocks.GLOWCAP, ModBlocks.GREENHOUSE, ModBlocks.TERRAFORMER, ModBlocks.EXPORT_DEPOT, ModBlocks.ARC_FURNACE, ModBlocks.IMPLOSION_COMPRESSOR, ModBlocks.CORE_LASER, ModBlocks.WARP_GATE, ModBlocks.SPACE_ELEVATOR, ModBlocks.ORBITAL_DOCK, ModBlocks.FUSION_REACTOR, ModBlocks.TITANIUM_SHELL, ModBlocks.FUSION_COIL, ModItems.RAPESEED, ModItems.KEG, ModItems.FIRE_PEPPER, ModItems.MOONBELL, ModItems.SLIME_BULB, ModItems.MARS_POTATO, ModBlocks.SEED_PRESS, ModBlocks.FERMENTER, ModBlocks.COMBUSTION_GENERATOR, ModFluids.ETHANOL.bucket, ModFluids.PLANT_OIL.bucket, ModFluids.BIODIESEL.bucket,
                ModBlocks.CARRIER_FRAME, ModBlocks.CARRIER_RAIL, ModBlocks.CARRIER_MOTOR, ModItems.SPEED_CARD, ModBlocks.WATCHER, ModBlocks.STEP_CONTROLLER, ModBlocks.MECHANICAL_HAND, ModItems.SORTING_CARD, ModItems.HAND_TRUCK, ModBlocks.STAR_PROJECTOR, ModBlocks.STEAM_HOOD, ModBlocks.TELEPORT_JAMMER, ModBlocks.TRADING_POST, ModBlocks.THERMOPILE, ModBlocks.RELAY, ModBlocks.FLUID_VALVE, ModBlocks.FLUID_SPOUT, ModBlocks.INDUCTION_SPIRE, ModBlocks.PEAT, ModItems.STASIS_CAPSULE, ModItems.EXCHANGER, ModBlocks.MELTER, ModBlocks.BAUXITE, ModItems.ALUMINIUM_LINE, ModBlocks.THERMITE, ModBlocks.ENGRAVER, ModBlocks.BREWING_VAT, ModBlocks.POCKET_ROOM, ModBlocks.VAPORIZER, ModItems.ILMENITE, ModBlocks.SCARECROW, ModBlocks.WATER_TOWER, ModBlocks.INCLINED_BELT, ModBlocks.CUCKOO_CLOCK, ModBlocks.SEARCHLIGHT, ModBlocks.ROBOT_ARM, ModBlocks.HORSE_MILL, ModBlocks.TOWER_BELL, ModBlocks.FOUNTAIN_JET, ModBlocks.MAGLEV_RAIL, ModBlocks.MAGLEV_FEEDER, ModItems.SUPERCONDUCTING_LOCOMOTIVE, ModBlocks.ELECTRICITY_METER, ModBlocks.WIND_TURBINE, ModBlocks.COOLING_TOWER, ModBlocks.EVAPORATOR, ModBlocks.GEOTHERMAL_WELL, ModBlocks.HEAT_EXCHANGER, ModBlocks.WELL_PIPE, ModItems.AQUARIUM, ModItems.TRAILER, ModItems.PAGER, ModItems.REMOTE, ModItems.LINE_TESTER, ModItems.SPEAKER, ModItems.SKY_SIGN, ModItems.FLARE, ModItems.ORRERY, ModItems.MOWER, ModItems.HANDCAR, ModItems.WIND_CHIMES, ModItems.NEWSPAPER, ModItems.SNOW_PLOUGH, ModBlocks.SMOKESTACK, ModItems.STREET_LAMP, ModItems.LIGHTHOUSE, ModItems.STATION_RAIL, ModItems.LOADING_STATION, ModItems.WOODWORKING_BENCH, ModItems.GRAND_APIARY, ModBlocks.CHAIR, ModBlocks.TABLE, ModBlocks.CUPBOARD, ModItems.TABLE_LAMP, ModItems.LAVA_LAMP, ModItems.CURTAIN, ModItems.TRAIN_SCHEDULE, ModItems.SIGNAL_RAIL, ModItems.ROUTING_RAIL, ModItems.STEEL_RAIL)) {
            registration.addItemStackInfo(new ItemStack(item.get()), KeyNames.translate("jei.rttc." + item.getId().getPath()));
        }
        registration.addItemStackInfo(ModItems.VOLT_SUIT.stream().map(p -> new ItemStack(p.get())).toList(), KeyNames.translate("jei.rttc.volt_suit"));
        registration.addItemStackInfo(ModItems.ECLIPSE_SUIT.stream().map(p -> new ItemStack(p.get())).toList(), KeyNames.translate("jei.rttc.eclipse_suit"));
        registration.addItemStackInfo(ModItems.NOVA_SUIT.stream().map(p -> new ItemStack(p.get())).toList(), KeyNames.translate("jei.rttc.nova_suit"));
        registration.addItemStackInfo(ModItems.NEON_TUBES.stream().map(t -> new ItemStack(t.get())).toList(), KeyNames.translate("jei.rttc.neon_tube"));
        registration.addItemStackInfo(ModItems.REDSTONE_CABLES.stream().map(c -> new ItemStack(c.get())).toList(), KeyNames.translate("jei.rttc.redstone_cable"));
        registration.addItemStackInfo(ModItems.CRATES.stream().map(c -> new ItemStack(c.get())).toList(), KeyNames.translate("jei.rttc.crate"));
        registration.addItemStackInfo(ModItems.SWARMS.values().stream().map(s -> new ItemStack(s.get())).toList(), KeyNames.translate("jei.rttc.swarm"));
        registration.addItemStackInfo(ModItems.TROPHIES.stream().map(trophy -> trophy.toStack()).toList(), KeyNames.translate("jei.rttc.trophy"));
        registration.addItemStackInfo(List.of(ModItems.BEEHOUSE.toStack(), ModItems.APIARY.toStack(), ModItems.BEE_TOWER.toStack()), KeyNames.translate("jei.rttc.hive"));
        registration.addItemStackInfo(ModItems.FRAMES.stream().map(f -> new ItemStack(f.get())).toList(), KeyNames.translate("jei.rttc.frame"));
        registration.addItemStackInfo(ModItems.POLLEN.toStack(), KeyNames.translate("jei.rttc.pollen"));
        registration.addItemStackInfo(ModItems.BEE_SMOKER.toStack(), KeyNames.translate("jei.rttc.bee_smoker"));
        registration.addItemStackInfo(ModItems.ROYAL_JELLY.toStack(), KeyNames.translate("jei.rttc.royal_jelly"));
        registration.addItemStackInfo(new ItemStack(ModItems.FLAX_SEEDS.get()), KeyNames.translate("jei.rttc.flax"));
        registration.addItemStackInfo(new ItemStack(ModItems.RICE.get()), KeyNames.translate("jei.rttc.rice"));
        registration.addItemStackInfo(CoverItem.examples(), KeyNames.translate("jei.rttc.cover"));
        registration.addRecipes(RecipeTypes.CRAFTING, CoverItem.examples().stream().map(cover -> new RecipeHolder<CraftingRecipe>(RTTC.id("cover/" + CoverItem.block(cover).getDescriptionId()),
                new ShapelessRecipe("", CraftingBookCategory.MISC, cover.copyWithCount(CoverItem.FROM_ONE), NonNullList.of(Ingredient.EMPTY, Ingredient.of(ModTags.IRON_PLATES), Ingredient.of(CoverItem.block(cover)))))).toList());
        MACHINES.forEach(m -> m.addRecipes(registration));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        registration.addRecipeTransferHandler(new WorkbenchTransfer(registration.getTransferHelper()), RecipeTypes.CRAFTING);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(RecipeTypes.CRAFTING, ModBlocks.WORKBENCH.get());
        registration.addRecipeCatalysts(SmeltingCategory.BLAST_FURNACE, ModBlocks.BLAST_FURNACE.get());
        registration.addRecipeCatalysts(SmeltingCategory.BLOOMERY, ModBlocks.BLOOMERY.get(), ModBlocks.STEAM_BLOOMERY.get());
        registration.addRecipeCatalysts(AlloyingCategory.type(), ModBlocks.CRUCIBLE.get(), ModBlocks.STEAM_CRUCIBLE.get());
        registration.addRecipeCatalysts(CokingCategory.type(), ModBlocks.COKE_OVEN.get());
        registration.addRecipeCatalysts(BeeCategory.TYPE, ModBlocks.BEEHOUSE.get(), ModBlocks.APIARY.get(), ModBlocks.BEE_TOWER.get(), ModBlocks.GRAND_APIARY.get());
        registration.addRecipeCatalysts(TanningCategory.type(), ModBlocks.AGITATED_VAT.get());
        MACHINES.forEach(m -> m.addCatalyst(registration));
        registration.addRecipeCatalysts(RecipeTypes.SMELTING, ModBlocks.ELECTRIC_FURNACE.get(), ModBlocks.ARC_FURNACE.get());
        registration.addRecipeCatalysts(RecipeType.createFromVanilla(ModRecipes.ELECTRIC_SMELTING.get()), ModBlocks.ARC_FURNACE.get());
        registration.addRecipeCatalysts(RecipeType.createFromVanilla(ModRecipes.MILLING.get()), ModBlocks.MACERATOR.get());
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGuiContainerHandler(RequestScreen.class, new IGuiContainerHandler<>() {
            @Override
            public Optional<? extends IClickableIngredient<?>> getClickableIngredientUnderMouse(IClickableIngredientFactory factory, RequestScreen screen, double mouseX, double mouseY) {
                var found = screen.stockAt(mouseX, mouseY);
                return found == null ? Optional.empty() : factory.createBuilder(found.getFirst()).buildWithArea(found.getSecond());
            }
        });
        registration.addRecipeClickArea(BloomeryScreen.class, BloomeryScreen.ARROW_X, BloomeryScreen.ARROW_Y,
                BloomeryScreen.ARROW_W, BloomeryScreen.ARROW_H, SmeltingCategory.BLOOMERY);
        registration.addRecipeClickArea(BlastFurnaceScreen.class, BlastFurnaceScreen.ARROW_X, BlastFurnaceScreen.ARROW_Y,
                BlastFurnaceScreen.ARROW_W, BlastFurnaceScreen.ARROW_H, SmeltingCategory.BLAST_FURNACE);
        registration.addRecipeClickArea(CrucibleScreen.class, CrucibleScreen.ARROW_X, CrucibleScreen.ARROW_Y,
                CrucibleScreen.ARROW_W, CrucibleScreen.ARROW_H, AlloyingCategory.type());
    }
}
