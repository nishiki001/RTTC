package io.github.nishiki001.rttc.data;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.storage.ChestMetal;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/** en_us. The only source of assets/rttc/lang/en_us.json (no hand-written copy). */
public class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput output) {
        super(output, RTTC.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.rttc", "RTTC");
        add("generator.rttc.classic", "Classic");
        ModAdvancements.translations(this::add);
        add("item.rttc.flint_pickaxe", "Flint Pickaxe");
        add("item.rttc.flint_axe", "Flint Axe");
        add("item.rttc.flint_shovel", "Flint Shovel");
        add("item.rttc.flint_hoe", "Flint Hoe");
        add("item.rttc.flint_sword", "Flint Sword");
        add("block.rttc.smouldering_log_pile", "Smouldering Log Pile");
        add("block.rttc.charcoal_pile", "Charcoal Pile");
        add("block.rttc.bloomery", "Bloomery");
        add("message.rttc.charcoal_pit.lit", "The charcoal pit is smouldering (%s logs).");
        add("message.rttc.charcoal_pit.gap", "The pile needs cover at %s, %s, %s.");
        add("item.rttc.fire_starter", "Fire Starter");
        add("item.rttc.adobe", "Adobe");
        add("item.rttc.adobe_brick", "Adobe Brick");
        add("block.rttc.adobe_bricks", "Adobe Bricks");
        add("message.rttc.multiblock.missing", "Missing: %s. Green sparkles show where.");
        add("message.rttc.multiblock.count", "%s %s");
        add("message.rttc.multiblock.blocked", "Something is in the way. Smoke shows where.");
        add("message.rttc.multiblock.unloaded", "Part of it is too far away.");
        add("gui.rttc.hearth.fuel", "Charcoal: %s / %s");
        add("gui.rttc.hearth.ignite", "Click with a fire starter or flint and steel");
        add("gui.rttc.hearth.already_lit", "Burning");
        add("gui.rttc.hearth.no_fuel", "Needs charcoal");
        add("gui.rttc.hearth.output_full", "Take the metal out first");
        add("gui.rttc.bloomery.no_input", "Needs raw iron");
        add("gui.rttc.crucible.no_input", "Needs two metals, like 3 copper and 1 tin");
        add("gui.rttc.crucible.heat", "Heat: %s \u00b0C");
        add("gui.rttc.crucible.too_cold", "Metal melts at %s \u00b0C");
        add("gui.rttc.crucible.bellows", "It takes a fire and two bellows with air hatches, at %s rad/s");
        for (KineticMaterial material : KineticMaterial.values()) {
            add("block.rttc." + material.prefix + "_shaft", material.englishName + " Shaft");
            add("block.rttc." + material.prefix + "_gearbox", material.englishName + " Gearbox");
            add("block.rttc." + material.prefix + "_clutch", material.englishName + " Clutch");
        }
        add("block.rttc.water_wheel", "Water Wheel");
        add("block.rttc.windmill", "Windmill");
        add("block.rttc.saw", "Saw");
        add("block.rttc.bellows", "Bellows");
        add("block.rttc.millstone", "Millstone");
        add("item.rttc.siding", "Wooden Siding");
        add("item.rttc.flour", "Flour");
        add("block.rttc.agitated_vat", "Agitated Vat");
        add("item.rttc.tanning_agent", "Tanning Agent");
        add("message.rttc.agitated_vat.open", "%s / %s buckets of water, %s tanning agent, %s rotten flesh");
        add("message.rttc.agitated_vat.ready", "%s / %s buckets of water, %s tanning agent, %s rotten flesh. Sneak and right-click with empty hands to seal it");
        add("message.rttc.agitated_vat.working", "%s%% done, about %s min left. It must keep turning");
        add("jei.rttc.agitated_vat", "%s min at %s Nm, 1 rad/s");
        add("block.rttc.boiler", "Boiler");
        add("block.rttc.large_boiler", "Large Boiler");
        add("block.rttc.steam_engine", "Steam Engine");
        add("block.rttc.trip_hammer", "Trip Hammer");
        add("block.rttc.bronze_casing", "Bronze Casing");
        add("block.rttc.encased_adobe_bricks", "Bronze-Encased Adobe Bricks");
        add("block.rttc.fluid_hatch", "Fluid Hatch");
        add("block.rttc.steam_bloomery", "Steam Bloomery");
        add("block.rttc.steam_crucible", "Steam Crucible");
        add("block.rttc.pump", "Pump");
        add("block.rttc.stone_pipe", "Stone Pipe");
        add("block.rttc.item_pipe", "Bronze Pipe");
        add("block.rttc.iron_pipe", "Iron Pipe");
        add("block.rttc.golden_pipe", "Golden Pipe");
        add("block.rttc.diamond_pipe", "Diamond Pipe");
        add("block.rttc.mechanical_actuator", "Mechanical Actuator");
        add("message.rttc.actuator.force", "Each stroke moves %s items or %s mB and needs %s Nm. Sneak and right-click for another force");
        add("message.rttc.actuator.no_source", "Its mouth must touch an inventory or a tank");
        add("message.rttc.actuator.no_goal", "Its other end needs a pipe, an inventory or a tank for what it takes");
        add("gui.rttc.side.down", "Down");
        add("gui.rttc.side.up", "Up");
        add("gui.rttc.side.north", "North");
        add("gui.rttc.side.south", "South");
        add("gui.rttc.side.west", "West");
        add("gui.rttc.side.east", "East");
        add("block.rttc.fluid_pipe", "Fluid Pipe");
        add("fluid_type.rttc.steam", "Steam");
        add("jei.rttc.stone_pipe", "Carries items into the first inventory with room, 1 block a second. Hoppers and mechanical actuators push into it. Doesn't connect to bronze pipes.");
        add("jei.rttc.item_pipe", "Carries items into the first inventory with room, 2 blocks a second. Doesn't connect to stone pipes.");
        add("jei.rttc.iron_pipe", "Items only leave at its solid end. Right-click with an empty hand to turn it.");
        add("jei.rttc.golden_pipe", "Carries items 5 blocks a second.");
        add("jei.rttc.diamond_pipe", "Sorts. Right-click it: what you put in the row of a colour goes to the side of that colour and nowhere else. Everything else goes to the sides whose rows are empty.");
        add("jei.rttc.mechanical_actuator", "Pulls items and fluids out of what its mouth touches and pushes them out at the other end. Needs a shaft. Sneak and right-click with an empty hand to choose the force: twice the power moves twice as much. A redstone signal stops it.");
        add("jei.rttc.drill", "Drills a hole down to bedrock and takes out every ore up to 7 blocks to each side of it. The ground stays as it is. Needs a shaft with 1000 Nm from a steam engine and, at its front, a chest or pipe for the ores.");
        add("jei.rttc.trip_hammer", "Hammers 3 ingots into 2 plates. Ingots go into the anvil, plates come out at its front. Needs a shaft with 800 Nm from a steam engine at the back of the anvil.");
        add("jei.rttc.fluid_pipe", "Carries water, steam and other fluids to everything it touches, in equal shares. Pumps push into it, and boilers from below.");
        add("block.rttc.drill", "Steam Drill");
        add("message.rttc.pump.no_water", "It must stand on a water source");
        add("message.rttc.pump.no_room", "Nothing next to it has room for water");
        add("message.rttc.drill.depth", "%s blocks deep, %s ores so far");
        add("message.rttc.drill.done", "Finished at %s blocks deep, with %s ores. Take it down and build it somewhere else");
        add("gui.rttc.hearth.steam", "Steam blows into the charcoal");
        add("gui.rttc.hearth.steam_ready", "Steam is ready");
        add("gui.rttc.hearth.no_steam", "No steam. It comes in through the fluid hatch at the back");
        add("gui.rttc.crucible.steam", "It takes a fire and steam");
        add("jei.rttc.crucible.steam", "Steam Crucible: %s in %s s");
        add("message.rttc.boiler.status", "Pressure %1$s%%, %2$s / %3$s buckets of water, %4$s fuel");
        add("message.rttc.boiler.no_water", "Pressure %1$s%%. It needs water");
        add("message.rttc.boiler.no_fuel", "Pressure %1$s%%, %2$s / %3$s buckets of water. It needs coal or charcoal");
        add("message.rttc.steam.no_boiler", "No steam. Its back needs a boiler or a fluid pipe with steam, a large boiler gives it only at the top");
        add("message.rttc.steam.no_steam", "Waits until the boiler is at half pressure");
        add("message.rttc.kinetic.too_slow", "Too slow: it needs %s rad/s, which takes a steam engine");
        add("block.rttc.flax", "Flax");
        add("item.rttc.flax_seeds", "Flax Seeds");
        add("block.rttc.rice", "Rice");
        add("block.rttc.rice_ears", "Rice");
        add("item.rttc.rice", "Rice");
        add("item.rttc.rice_bread", "Rice Bread");
        add("item.rttc.rice_ball", "Rice Ball");
        add("jei.rttc.flax", "Sometimes drops from grass. Plant the seeds on farmland. Ripe flax gives string.");
        add("jei.rttc.rice", "Sometimes drops from grass. Hoe the ground under water that is one block deep, and plant it there. "
                + "Break only the ripe top above the water: the plant grows a new one.");
        add("item.rttc.hammer", "Iron Hammer");
        add("item.rttc.iron_plate", "Iron Plate");
        add("item.rttc.copper_plate", "Copper Plate");
        add("item.rttc.bronze_plate", "Bronze Plate");
        for (TankMaterial material : TankMaterial.values()) {
            add("block.rttc." + material.prefix + "_tank", material.englishName + " Tank");
        }
        add("message.rttc.tank.empty", "Empty, holds %s buckets");
        add("message.rttc.tank.fluid", "%s / %s buckets of %s");
        for (ChestMetal metal : ChestMetal.values()) {
            add("block.rttc." + metal.id(), metal.englishName + " Chest");
        }
        add("block.rttc.tin_ore", "Tin Ore");
        add("block.rttc.deepslate_tin_ore", "Deepslate Tin Ore");
        add("item.rttc.raw_tin", "Raw Tin");
        add("item.rttc.tin_ingot", "Tin Ingot");
        add("block.rttc.air_hatch", "Air Hatch");
        add("block.rttc.crucible", "Crucible");
        add("block.rttc.crucible_lining", "Crucible Lining");
        add("item.rttc.bronze_ingot", "Bronze Ingot");
        add("message.rttc.kinetic.mismatched", "Water wheels, windmills and steam engines turn at different speeds and jam each other");
        add("message.rttc.kinetic.stuck", "The wheels push against each other");
        add("message.rttc.water_wheel.against", "Its water pushes against the other wheels");
        add("message.rttc.bellows.no_hatch", "Point it at the grate of an air hatch");
        add("message.rttc.bellows.no_fire", "The air hatch must be in the bottom layer of a bloomery or crucible");
        add("message.rttc.bellows.too_slow", "Too slow: this fire needs %s rad/s, which takes a windmill");
        add("message.rttc.bellows.unlit", "The fire is out");
        add("message.rttc.kinetic.still", "No power");
        add("message.rttc.kinetic.disengaged", "Let go by a redstone signal");
        add("message.rttc.kinetic.running", "%s / %s Nm used, %s rad/s");
        add("message.rttc.kinetic.stalled", "Stalled: the machines need %s Nm, but there are only %s Nm");
        add("message.rttc.kinetic.overload", "Too much power: %s Nm, but the weakest part takes %s Nm!");
        add("message.rttc.kinetic.too_long", "Too many connected parts, the limit is %s");
        add("message.rttc.kinetic.blocked", "The output is blocked");
        add("message.rttc.windmill.factors", "%s Nm: height %s%%, space %s%%, neighbours %s%%, weather %s%%, gusts %s%%");
        add("message.rttc.windmill.no_wind", "There is no wind in this dimension");
        add("message.rttc.windmill.blocked", "Something is in the way of the sails");
        add("message.rttc.windmill.too_close", "The sails would hit another windmill");
        add("message.rttc.water_wheel.no_water", "Needs flowing water along its paddles");
        add("message.rttc.water_wheel.both_ways", "The water pushes it both ways: wall off one side");
        add("message.rttc.water_wheel.blocked", "Something is in the way of the wheel");
        add("message.rttc.water_wheel.too_close", "Too close to another water wheel");
        add("tooltip.rttc.kinetic.limit", "Takes up to %s Nm");
        add("jei.rttc.kinetic", "%s s at %s Nm, %s rad/s");
        add("jei.rttc.multiblock", "Multiblock Structure");
        add("jei.rttc.multiblock.instead", "Optional: can replace a brick in the bottom layer, grate outwards. Bellows blow into it.");
        add("jei.rttc.multiblock.layers", "Layers shown, from the bottom. Click to step through them, drag the structure to turn it.");
        add("jei.rttc.bloomery.lighter", "Click the flame icon with this to light it");
        add("jei.rttc.crucible", "%s s at %s \u00b0C");
        add("jei.rttc.bloomery.time", "%s s");
        add("jei.rttc.bloomery.steam", "Steam: %s s, half the charcoal");
    }
}
