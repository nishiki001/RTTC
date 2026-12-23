package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.electric.EnergyItem;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;

/** The single "RTTC" creative tab: every RTTC item, in progression order. */
public final class ModCreativeTabs {
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RTTC_TAB = ModRegistries.CREATIVE_TABS.register("rttc",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.rttc"))
                    .icon(() -> ModItems.FLINT_PICKAXE.get().getDefaultInstance())
                    .displayItems((params, out) -> {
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
                        out.accept(ModItems.SIDING.get());
                        out.accept(ModItems.FLOUR.get());
                        ModItems.ITEM_PIPES.forEach(out::accept);
                        out.accept(ModItems.FLUID_PIPE.get());
                        out.accept(ModItems.TANNING_AGENT.get());
                        out.accept(ModItems.FLAX_SEEDS.get());
                        out.accept(ModItems.RICE.get());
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
                        out.accept(ModItems.TIN_INGOT.get());
                        out.accept(ModItems.CRUCIBLE.get());
                        out.accept(ModItems.CRUCIBLE_LINING.get());
                        out.accept(ModItems.BRONZE_INGOT.get());
                        out.accept(ModItems.FIRE_BRICKS.get());
                        out.accept(ModItems.COKE_OVEN.get());
                        out.accept(ModItems.COKE.get());
                        out.accept(ModFluids.CREOSOTE.bucket.get());
                        out.accept(ModFluids.OIL.bucket.get());
                        out.accept(ModFluids.DIESEL.bucket.get());
                        out.accept(ModFluids.TAR.bucket.get());
                        out.accept(ModItems.ASPHALT.get());
                        out.accept(ModItems.ASPHALT_SLAB.get());
                        out.accept(ModItems.BLAST_FURNACE.get());
                        out.accept(ModItems.STEEL_INGOT.get());
                        out.accept(ModItems.STEEL_PLATE.get());
                        out.accept(ModItems.STEEL_BLOCK.get());
                        out.accept(ModItems.STEEL_PICKAXE.get());
                        out.accept(ModItems.STEEL_AXE.get());
                        out.accept(ModItems.STEEL_SHOVEL.get());
                        out.accept(ModItems.STEEL_HOE.get());
                        out.accept(ModItems.STEEL_SWORD.get());
                        out.accept(ModItems.BACKPACK.get());
                        out.accept(ModItems.DIVING_HELMET.get());
                        out.accept(ModItems.ROCK_DRILL.get());
                        out.accept(ModItems.WHISTLE.get());
                        out.accept(ModItems.CALLIOPE.get());
                        out.accept(ModItems.SPRINKLER.get());
                        out.accept(ModItems.PASSENGER_TUBE.get());
                        out.accept(ModItems.COFFEE_MACHINE.get());
                        out.accept(ModItems.COFFEE_BEANS.get());
                        out.accept(ModItems.ROASTED_COFFEE_BEANS.get());
                        out.accept(ModItems.CUP.get());
                        out.accept(ModItems.COFFEE.get());
                        out.accept(ModItems.RADAR.get());
                        out.accept(ModItems.PAINT_SPRAYER.get());
                        out.accept(ModItems.PHONOGRAPH.get());
                        ModItems.RECORDS.forEach(out::accept);
                        out.accept(ModItems.SHEARER.get());
                        out.accept(ModItems.FEEDING_TROUGH.get());
                        out.accept(ModItems.FLOOD_GATE.get());
                        out.accept(ModItems.STEAM_CANNON.get());
                        out.accept(ModItems.LOCOMOTIVE.get());
                        out.accept(ModItems.DIESEL_LOCOMOTIVE.get());
                        out.accept(ModItems.COPPER_COIL.get());
                        out.accept(ModItems.CIRCUIT.get());
                        out.accept(ModItems.MACHINE_CASING.get());
                        out.accept(ModItems.COPPER_CABLE.get());
                        out.accept(ModItems.INSULATED_COPPER_CABLE.get());
                        out.accept(ModItems.POWER_POLE.get());
                        out.accept(ModItems.POWER_LINE.get());
                        out.accept(ModItems.ACCUMULATOR.get());
                        ModItems.REINFORCED.forEach(out::accept);
                        ModItems.DYNAMITES.forEach(out::accept);
                        ModItems.CHARGES.forEach(out::accept);
                        ModItems.ELECTRIC.forEach(out::accept);
                        out.accept(ModItems.SCRAP.get());
                        out.accept(ModItems.SCRAP_BOX.get());
                        out.accept(ModItems.LINKING_TOOL.get());
                        ModItems.NUCLEAR.forEach(out::accept);
                        List.of(ModItems.BATTERY, ModItems.ELECTRIC_DRILL, ModItems.CHAINSAW, ModItems.BLUEPRINT, ModItems.MAGNET, ModItems.ORE_SCANNER, ModItems.MINING_LASER, ModItems.JETPACK, ModItems.GOGGLES, ModItems.ELECTRIC_LEGGINGS, ModItems.SPRING_BOOTS).forEach(i -> out.accept(EnergyItem.full(i.toStack())));
                        out.accept(ModItems.TANK_CART.get());
                        out.accept(ModItems.TUNNEL_BORE.get());
                        out.accept(ModItems.STATION_RAIL.get());
                        out.accept(ModItems.SIGNAL_RAIL.get());
                        out.accept(ModItems.LEVEL_CROSSING.get());
                        out.accept(ModItems.LAUNCH_PAD.get());
                        out.accept(ModItems.ROUTING_RAIL.get());
                        out.accept(ModItems.STEEL_RAIL.get());
                        out.accept(ModItems.ENDER_POUCH.get());
                        out.accept(ModItems.SUNSHINE_ROCKET.get());
                        out.accept(ModItems.STORM_ROCKET.get());
                        out.accept(ModItems.ZIP_POST.get());
                        out.accept(ModItems.ZIP_ROPE.get());
                        out.accept(ModItems.HOT_AIR_BALLOON.get());
                        out.accept(ModItems.STEAMBOAT.get());
                        out.accept(ModItems.GAUGE.get());
                        out.accept(ModItems.DISPLAY_BOARD.get());
                        out.accept(ModItems.ALARM.get());
                        out.accept(ModItems.STATION_CLOCK.get());
                        out.accept(ModItems.STEEL_DOOR.get());
                        out.accept(ModItems.STEEL_TRAPDOOR.get());
                        out.accept(ModItems.KEYPAD.get());
                        out.accept(ModItems.LOGIC_PLATE.get());
                        ModItems.REDSTONE_CABLES.forEach(out::accept);
                        ModItems.NEON_TUBES.forEach(out::accept);
                        out.accept(ModItems.BARBED_WIRE.get());
                        out.accept(ModItems.LAND_MINE.get());
                        out.accept(ModItems.RADIO.get());
                        out.accept(ModItems.CATWALK.get());
                        ModItems.FACTORY.forEach(out::accept);
                        out.accept(ModItems.TREATED_PLANKS.get());
                        out.accept(ModItems.TREATED_STAIRS.get());
                        out.accept(ModItems.TREATED_SLAB.get());
                        out.accept(ModItems.COPPER_PLATE.get());
                        out.accept(ModItems.BRONZE_PLATE.get());
                        ModItems.METAL_CHESTS.forEach(out::accept);
                        ModItems.TANKS.forEach(out::accept);
                        ModItems.CRATES.forEach(out::accept);
                    })
                    .build());

    private ModCreativeTabs() {}

    static void init() {}
}
