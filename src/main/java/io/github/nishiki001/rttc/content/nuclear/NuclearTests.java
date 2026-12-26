package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.content.electric.PowerTerminalBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.content.steam.BoilerBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class NuclearTests {
    private static final String EMPTY = "empty";
    private static final BlockPos REACTOR = new BlockPos(3, 2, 1);
    /** Four rods in the middle, channels around them: every rod has two of each. */
    private static final String SQUARE = "..C.. .CRC. CRRC. .CC.. .....";

    /** The best ones for the other sizes. */
    private static final String SMALL = "RCC CRR CRC", LARGE = "RCRC#RC CRRCRCR #RCRRCR RCRRCRC CRRCR#R RRCCRRC CCRRCCR";

    private NuclearTests() {}

    private static ItemStack part(char symbol) {
        return switch (symbol) {
            case 'R' -> ModItems.FUEL_ROD.toStack();
            case 'C' -> ModItems.COOLANT_CHANNEL.toStack();
            case '#' -> ModItems.NEUTRON_REFLECTOR.toStack();
            default -> ItemStack.EMPTY;
        };
    }

    /** Where the parts go that are drawn as rows with spaces between them. */
    private static ItemStack[] places(String drawing) {
        String[] rows = drawing.split(" ");
        ItemStack[] places = new ItemStack[ReactorCore.SIZE];
        Arrays.fill(places, ItemStack.EMPTY);
        for (int row = 0; row < rows.length; row++) {
            for (int column = 0; column < rows.length; column++) {
                places[ReactorCore.place(rows.length, row, column)] = part(rows[row].charAt(column));
            }
        }
        return places;
    }

    private static ReactorCore core(String rows) {
        ItemStack[] places = places(rows);
        return new ReactorCore(i -> places[i]);
    }

    private static void shell(GameTestHelper h, BlockPos at, int width) {
        ReactorBlock.SIZES.get(width / 2 - 1).forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block() == null ? Blocks.AIR : part.block().get()));
    }

    /** Where the controller of a reactor of this width stands. The largest one just fits. */
    private static BlockPos place(int width) {
        return width == ReactorCore.WIDTH ? REACTOR.north() : REACTOR;
    }

    private static ReactorBlockEntity reactor(GameTestHelper h, String rows) {
        int width = rows.indexOf(' ');
        BlockPos at = place(width);
        shell(h, at, width);
        h.setBlock(at, ModBlocks.REACTOR.get());
        ReactorBlockEntity reactor = h.getBlockEntity(at);
        reactor.measure();
        ItemStack[] places = places(rows);
        for (int i = 0; i < ReactorCore.SIZE; i++) {
            reactor.setItem(ReactorBlockEntity.CORE + i, places[i]);
        }
        return reactor;
    }

    private static void setHeat(GameTestHelper h, ReactorBlockEntity reactor, int heat) {
        var tag = reactor.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("heat", heat);
        reactor.loadWithComponents(tag, h.getLevel().registryAccess());
    }

    @GameTest(template = EMPTY)
    public static void coreCountsNeighbours(GameTestHelper h) {
        ReactorCore alone = core("..... ..... ..R.. ..... .....");
        h.assertTrue(alone.heat() == 4 && alone.excess() == 4 && alone.cooled() == 0, "a rod by itself");
        ReactorCore square = core(".CC.. CRRC. CRRC. .CC.. .....");
        h.assertTrue(square.heat() == 48 && square.excess() == 0, "a square of four is just cooled: " + square.heat() + ", " + square.excess());
        ReactorCore reflector = core("..... .CC.. #RR#. .CC.. .....");
        h.assertTrue(reflector.heat() == 24 && reflector.excess() == 0, "a reflector counts as a rod but makes no heat: " + reflector.heat() + ", " + reflector.excess());
        ReactorCore edge = core("....R R.... ..... ..... .....");
        h.assertTrue(edge.heat() == 8, "the end of a row doesn't touch the start of the next");
        ReactorCore full = core("RRRRR RRRRR RRRRR RRRRR RRRRR");
        h.assertTrue(full.heat() == 25 * 4 + 80 * 4 && full.excess() == full.heat(), "all rods: " + full.heat());
        ReactorCore small = core(SMALL), large = core(LARGE);
        h.assertTrue(small.heat() == 32 && small.excess() == 0, "small: " + small.heat() + ", " + small.excess());
        h.assertTrue(large.heat() == 256 && large.excess() == 0, "large: " + large.heat() + ", " + large.excess());
        h.succeed();
    }

    /** Water in at the back and steam out of the top, rods burn down, and redstone stops all of that. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void reactorBoilsWater(GameTestHelper h) {
        ReactorBlockEntity reactor = reactor(h, ".CC.. CRRC. CRRC. .CC.. .....");
        BlockPos water = REACTOR.south(4), steam = REACTOR.south(2).above(2);
        h.setBlock(steam.above(), ModBlocks.TANKS.values().iterator().next().get());
        IFluidHandler inlet = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(water), Direction.SOUTH);
        h.assertTrue(inlet.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) == 1000, "should take water at the back");
        h.runAfterDelay(90, () -> {
            int used = 1000 - reactor.water.getFluidAmount();
            h.assertTrue(reactor.state() == ReactorBlockEntity.State.RUNNING && used >= 4 * 48 && used % 48 == 0, "should boil 48 mB in a second, used " + used);
            h.assertTrue(reactor.heat() == 0, "and stay cool");
            int burnt = reactor.getItem(ReactorBlockEntity.CORE + ReactorCore.place(5, 1, 1)).getOrDefault(ModDataComponents.BURNT, 0);
            h.assertTrue(burnt == used / 48, "the rods should have burnt as long: " + burnt);
            h.assertTrue(h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(steam.above()), Direction.DOWN).getFluidInTank(0).isEmpty(), "it pushes nothing into a tank");
            h.assertTrue(reactor.steam.getFluidAmount() == Math.min(ReactorBlockEntity.CAPACITY, used * ReactorBlockEntity.STEAM), "the steam should wait in it");
            h.setBlock(REACTOR.north(), Blocks.REDSTONE_BLOCK);
            h.runAfterDelay(25, () -> {
                int left = reactor.water.getFluidAmount();
                h.assertTrue(reactor.state() == ReactorBlockEntity.State.STOPPED, "redstone should stop it");
                h.runAfterDelay(40, () -> {
                    h.assertTrue(reactor.water.getFluidAmount() == left, "and then it uses nothing");
                    h.succeed();
                });
            });
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void smallReactorWorks(GameTestHelper h) {
        works(h, SMALL, 32);
    }

    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void largeReactorWorks(GameTestHelper h) {
        works(h, LARGE, 256);
    }

    /** Its hatches are where they belong, and it boils as much as its core says. */
    private static void works(GameTestHelper h, String rows, int heat) {
        ReactorBlockEntity reactor = reactor(h, rows);
        int width = rows.indexOf(' ');
        BlockPos at = place(width), steam = at.south(width / 2).above(width / 2);
        IFluidHandler inlet = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at.south(width - 1)), Direction.SOUTH);
        IFluidHandler outlet = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(steam), Direction.UP);
        h.assertTrue(reactor.width() == width && inlet.fill(new FluidStack(Fluids.WATER, 8000), IFluidHandler.FluidAction.EXECUTE) == 8000, "should take water at the back");
        h.runAfterDelay(50, () -> {
            int used = 8000 - reactor.water.getFluidAmount();
            h.assertTrue(reactor.state() == ReactorBlockEntity.State.RUNNING && used >= 2 * heat && used % heat == 0 && reactor.heat() == 0, "should boil " + heat + " mB in a second and stay cool, used " + used);
            h.assertTrue(outlet.getFluidInTank(0).getAmount() == Math.min(ReactorBlockEntity.CAPACITY, used * ReactorBlockEntity.STEAM), "and steam comes out of the top");
            h.succeed();
        });
    }

    /** A core stays in the middle when its reactor grows. In a smaller one the outer parts have no place and fall out, and an open screen closes. */
    @GameTest(template = EMPTY)
    public static void reactorsChangeTheirSize(GameTestHelper h) {
        ReactorBlockEntity reactor = reactor(h, SMALL);
        BlockPos at = place(3);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(reactor.getBlockPos().north()));
        ReactorMenu menu = new ReactorMenu(1, player.getInventory(), reactor, new SimpleContainerData(ReactorBlockEntity.DATA_SIZE), 3);
        h.assertTrue(menu.stillValid(player) && menu.slots.size() == 2 + 9 + 36, "nine places");
        h.assertFalse(reactor.canPlaceItem(ReactorBlockEntity.CORE + ReactorCore.place(5, 0, 0), ModItems.FUEL_ROD.toStack()), "no place for this yet");
        h.setBlock(at.south().above(), Blocks.AIR);
        h.assertTrue(reactor.measure() == MultiblockPattern.Status.INCOMPLETE && reactor.width() == 3, "remembers what it was");
        shell(h, at, 5);
        h.assertTrue(reactor.measure() == MultiblockPattern.Status.FORMED && reactor.width() == 5 && !menu.stillValid(player), "is larger now");
        h.assertTrue(reactor.getItem(ReactorBlockEntity.CORE + ReactorCore.place(5, 1, 1)).is(ModItems.FUEL_ROD), "the old corner is one further in");
        reactor.setItem(ReactorBlockEntity.CORE + ReactorCore.place(5, 0, 0), ModItems.NEUTRON_REFLECTOR.toStack());
        shell(h, at, 3);
        h.assertTrue(reactor.measure() == MultiblockPattern.Status.FORMED && reactor.width() == 3, "small again");
        h.assertItemEntityCountIs(ModItems.NEUTRON_REFLECTOR.get(), at, 3, 1);
        h.assertTrue(reactor.getItem(ReactorBlockEntity.CORE + ReactorCore.place(3, 0, 0)).is(ModItems.FUEL_ROD), "the middle stays");
        h.succeed();
    }

    /** Without water nothing is cooled. Redstone still saves it, and it cools down by itself. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void reactorHeatsUpWithoutWater(GameTestHelper h) {
        ReactorBlockEntity reactor = reactor(h, SQUARE);
        h.runAfterDelay(70, () -> {
            int heat = reactor.heat();
            h.assertTrue(reactor.state() == ReactorBlockEntity.State.NO_WATER && heat >= 3 * 24, "should heat up, has " + heat);
            h.assertTrue(reactor.signal() == 1, "a comparator should see it");
            h.setBlock(REACTOR.north(), Blocks.REDSTONE_BLOCK);
            h.runAfterDelay(90, () -> {
                h.assertTrue(reactor.heat() < heat, "should cool down again");
                h.succeed();
            });
        });
    }

    /** An empty rod goes out, a fresh one takes its place; and pipes can't touch the core. */
    @GameTest(template = EMPTY, timeoutTicks = 100)
    public static void reactorChangesEmptyRods(GameTestHelper h) {
        ReactorBlockEntity reactor = reactor(h, SQUARE);
        ItemStack old = ModItems.FUEL_ROD.toStack();
        old.set(ModDataComponents.BURNT, FuelRodItem.LIFE - 1);
        reactor.setItem(ReactorBlockEntity.CORE + ReactorCore.place(5, 1, 2), old);
        var pipe = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(REACTOR), Direction.NORTH);
        h.assertTrue(pipe.getSlots() == 2 && pipe.insertItem(0, ModItems.FUEL_ROD.toStack(3), false).isEmpty(), "should take fresh rods");
        h.assertTrue(pipe.insertItem(0, ModItems.COOLANT_CHANNEL.toStack(), true).getCount() == 1 && pipe.extractItem(0, 1, true).isEmpty(), "and nothing else, and keep them");
        h.runAfterDelay(65, () -> {
            h.assertTrue(reactor.getItem(ReactorBlockEntity.CORE + ReactorCore.place(5, 1, 2)).is(ModItems.FUEL_ROD) && reactor.getItem(ReactorBlockEntity.FRESH).getCount() == 2, "should put in a fresh rod");
            h.assertTrue(pipe.extractItem(1, 1, false).is(ModItems.EMPTY_FUEL_ROD), "and give the empty one back");
            h.succeed();
        });
    }

    /** By itself, because it takes everything around it along. */
    @GameTest(template = EMPTY, batch = "meltdown", timeoutTicks = 100)
    public static void reactorMeltsDown(GameTestHelper h) {
        ReactorBlockEntity reactor = reactor(h, SQUARE);
        setHeat(h, reactor, ReactorBlockEntity.MAX_HEAT - 1);
        h.runAfterDelay(30, () -> {
            h.assertTrue(reactor.isRemoved(), "should be gone");
            h.assertBlockNotPresent(ModBlocks.REACTOR_CASING.get(), REACTOR.above(2));
            h.assertItemEntityNotPresent(ModItems.FUEL_ROD.get(), REACTOR, 12);
            h.killAllEntities();
            h.succeed();
        });
    }

    /** Uses steam only as long as the terminal has room. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void turbineFillsItsTerminal(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 1);
        ElectricTests.build(h, at, ModBlocks.STEAM_TURBINE.get());
        h.setBlock(at, h.getBlockState(at).setValue(SteamTurbineBlock.ROTOR, TurbineRotor.BRONZE));
        PowerTerminalBlockEntity terminal = h.getBlockEntity(at.south(SteamTurbineBlock.TERMINAL));
        IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at.south().above()), Direction.UP);
        int[] used = {0};
        h.onEachTick(() -> used[0] += hatch.fill(new FluidStack(ModFluids.STEAM, 10_000), IFluidHandler.FluidAction.EXECUTE));
        h.runAfterDelay(20, () -> {
            h.assertTrue(terminal.energy.energy() > 10 * TurbineRotor.BRONZE.watts / 20.0, "should make 96 kW, has " + terminal.energy.energy());
            h.assertTrue(h.getBlockState(at).getValue(SteamTurbineBlock.LIT), "and turn");
            terminal.energy.set(terminal.energy.capacity());
            h.runAfterDelay(5, () -> {
                int before = used[0];
                h.runAfterDelay(20, () -> {
                    h.assertTrue(used[0] == before && !h.getBlockState(at).getValue(SteamTurbineBlock.LIT), "should use no steam when it is full");
                    terminal.energy.set(0);
                    h.setBlock(at.above(), Blocks.AIR);
                    h.runAfterDelay(25, () -> {
                        double energy = terminal.energy.energy();
                        h.runAfterDelay(10, () -> {
                            h.assertTrue(terminal.energy.energy() == energy, "and stand still when something is missing");
                            h.succeed();
                        });
                    });
                });
            });
        });
    }

    /** The same steam makes a quarter more with cooling water, which goes in at a corner and nowhere else. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void coolingHelpsTheTurbine(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 1);
        ElectricTests.build(h, at, ModBlocks.STEAM_TURBINE.get());
        h.setBlock(at, h.getBlockState(at).setValue(SteamTurbineBlock.ROTOR, TurbineRotor.STEEL));
        h.setBlock(at.east(), ModBlocks.FLUID_HATCH.get());
        h.setBlock(at.west().south(SteamTurbineBlock.TERMINAL), ModBlocks.FLUID_HATCH.get());
        PowerTerminalBlockEntity terminal = h.getBlockEntity(at.south(SteamTurbineBlock.TERMINAL));
        IFluidHandler steam = tank(h, at.south().above()), front = tank(h, at.east()), back = tank(h, at.west().south(SteamTurbineBlock.TERMINAL));
        FluidStack cold = new FluidStack(ModFluids.COOLING_WATER, 200);
        h.assertTrue(steam.fill(cold.copy(), IFluidHandler.FluidAction.EXECUTE) == 0, "not where the steam goes in");
        h.assertTrue(front.fill(new FluidStack(Fluids.WATER, 200), IFluidHandler.FluidAction.EXECUTE) == 0, "warm water is no use");
        h.assertTrue(front.fill(cold.copy(), IFluidHandler.FluidAction.EXECUTE) == 200 && back.fill(cold.copyWithAmount(203), IFluidHandler.FluidAction.EXECUTE) == 203, "both corners should lead to the tank");
        boolean[] measures = {false};
        h.onEachTick(() -> {
            steam.fill(new FluidStack(ModFluids.STEAM, 10_000), IFluidHandler.FluidAction.EXECUTE);
            if (!measures[0]) {
                terminal.energy.set(0); // or it would be full, and the turbine stand still
            }
        });
        double tick = TurbineRotor.STEEL.watts / 20.0;
        h.runAfterDelay(20, () -> {
            terminal.energy.set(0);
            measures[0] = true;
            front.drain(4000, IFluidHandler.FluidAction.EXECUTE);
            h.runAfterDelay(10, () -> h.assertTrue(front.drain(4000, IFluidHandler.FluidAction.EXECUTE).getAmount() == 10 * (SteamTurbineBlockEntity.COOLING + SteamTurbineBlockEntity.CONDENSED), "should give the warm water back"));
            h.runAfterDelay(10, () -> h.assertTrue(Math.abs(terminal.energy.energy() - 10 * tick * SteamTurbineBlockEntity.COOLED) < tick / 10, "should make a quarter more, made " + terminal.energy.energy() / tick / 10));
        });
        h.runAfterDelay(35, () -> measures[0] = false);
        h.runAfterDelay(120, () -> {
            terminal.energy.set(0);
            measures[0] = true;
            h.runAfterDelay(10, () -> {
                h.assertTrue(front.fill(new FluidStack(ModFluids.COOLING_WATER, 1000), IFluidHandler.FluidAction.SIMULATE) == 997, "what isn't enough for a tick should stay");
                h.assertTrue(Math.abs(terminal.energy.energy() - 10 * tick) < tick / 10, "and as much as before when it is used up, made " + terminal.energy.energy() / tick / 10);
                h.succeed();
            });
        });
    }

    /** Water in at the back, cooling water out at the sides, as long as there is room for it and all of the tower is there. */
    @GameTest(template = EMPTY, timeoutTicks = 200, skyAccess = true)
    public static void coolingTowerCools(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 1, 0), side = new BlockPos(6, 1, CoolingTowerBlock.RADIUS), outside = side.east();
        ElectricTests.build(h, at, ModBlocks.COOLING_TOWER.get());
        h.setBlock(outside, ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        ElectricTests.carry(h, side, outside);
        IFluidHandler in = tank(h, at.south(2 * CoolingTowerBlock.RADIUS)), out = tank(h, side), tank = tank(h, outside);
        FluidStack water = new FluidStack(Fluids.WATER, 1000);
        h.assertTrue(out.fill(water.copy(), IFluidHandler.FluidAction.EXECUTE) == 0, "no water into the outlet");
        h.assertTrue(in.fill(water.copy(), IFluidHandler.FluidAction.EXECUTE) == 1000, "water should go in at the back");
        h.startSequence().thenWaitUntil(() -> h.assertTrue(h.getBlockState(at).getValue(CoolingTowerBlock.LIT), "should run")).thenExecute(() -> {
            FluidStack made = tank.getFluidInTank(0);
            h.assertTrue(made.is(ModFluids.COOLING_WATER) && made.getAmount() == CoolingTowerBlockEntity.RATE, "should make " + CoolingTowerBlockEntity.RATE + " a second, made " + made.getAmount());
            h.setBlock(at.above(), Blocks.AIR);
        }).thenIdle(45).thenExecute(() -> {
            h.assertTrue(!h.getBlockState(at).getValue(CoolingTowerBlock.LIT) && tank.getFluidInTank(0).getAmount() == CoolingTowerBlockEntity.RATE, "should stop with a hole");
            h.setBlock(at.above(), Blocks.WHITE_CONCRETE);
        }).thenIdle(65).thenExecute(() -> {
            h.assertTrue(tank.getFluidInTank(0).getAmount() == 1000 && !h.getBlockState(at).getValue(CoolingTowerBlock.LIT), "should use all of the water, and then wait");
        }).thenSucceed();
    }

    private static IFluidHandler tank(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(pos), Direction.UP);
    }

    /** Without a rotor it takes no steam. Better ones make more of the same steam, the old one comes back, and breaking the block drops the one inside. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void turbineNeedsARotor(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 1);
        ElectricTests.build(h, at, ModBlocks.STEAM_TURBINE.get());
        PowerTerminalBlockEntity terminal = h.getBlockEntity(at.south(SteamTurbineBlock.TERMINAL));
        IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(at.south().above()), Direction.UP);
        fill(hatch);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        double[] made = new double[3];
        int[] steam = new int[3];
        h.runAfterDelay(20, () -> {
            h.assertTrue(terminal.energy.energy() == 0 && !h.getBlockState(at).getValue(SteamTurbineBlock.LIT), "nothing turns without a rotor");
            useRotor(h, at, player, new ItemStack(ModItems.BRONZE_ROTOR.get()));
            h.assertTrue(player.getMainHandItem().isEmpty() && player.getInventory().countItem(ModItems.BRONZE_ROTOR.get()) == 0, "it is in the turbine now");
        });
        measure(h, terminal, hatch, 30, made, steam, 0);
        h.runAfterDelay(55, () -> {
            useRotor(h, at, player, new ItemStack(ModItems.STEEL_ROTOR.get()));
            h.assertTrue(player.getInventory().countItem(ModItems.BRONZE_ROTOR.get()) == 1 && player.getInventory().countItem(ModItems.STEEL_ROTOR.get()) == 0, "one goes in, the other comes out");
            useRotor(h, at, player, new ItemStack(ModItems.STEEL_ROTOR.get()));
            h.assertTrue(player.getInventory().countItem(ModItems.STEEL_ROTOR.get()) == 1, "the same again is not used up");
        });
        measure(h, terminal, hatch, 60, made, steam, 1);
        h.runAfterDelay(85, () -> {
            useRotor(h, at, player, new ItemStack(ModItems.TITANIUM_ROTOR.get()));
            h.assertTrue(player.getInventory().countItem(ModItems.STEEL_ROTOR.get()) == 1 && player.getInventory().countItem(ModItems.TITANIUM_ROTOR.get()) == 0, "titanium swaps in");
        });
        measure(h, terminal, hatch, 90, made, steam, 2);
        h.runAfterDelay(120, () -> {
            h.assertTrue(Math.abs(made[0] - TurbineRotor.BRONZE.watts) < 1 && Math.abs(made[1] - TurbineRotor.STEEL.watts) < 1 && Math.abs(made[2] - TurbineRotor.TITANIUM.watts) < 1,
                    "makes " + made[0] + ", " + made[1] + " and " + made[2]);
            h.assertTrue(steam[0] == 20 * SteamTurbineBlockEntity.USERS * BoilerBlockEntity.MB && steam[0] == steam[1] && steam[1] == steam[2], "should use the same steam, is " + steam[0] + ", " + steam[1] + " and " + steam[2]);
            h.setBlock(at, Blocks.AIR);
            h.assertItemEntityCountIs(ModItems.TITANIUM_ROTOR.get(), at, 2, 1);
            h.succeed();
        });
    }

    private static void useRotor(GameTestHelper h, BlockPos at, Player player, ItemStack rotor) {
        player.setItemInHand(InteractionHand.MAIN_HAND, rotor);
        BlockPos pos = h.absolutePos(at);
        h.getBlockState(at).useItemOn(rotor, h.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.NORTH, pos, false));
    }

    /** Up to the top. Returns how much that took. */
    private static int fill(IFluidHandler hatch) {
        return hatch.fill(new FluidStack(ModFluids.STEAM, 10_000), IFluidHandler.FluidAction.EXECUTE);
    }

    /** What it makes in a second, in W, and the steam for it: what it takes to fill it up again. */
    private static void measure(GameTestHelper h, PowerTerminalBlockEntity terminal, IFluidHandler hatch, int from, double[] made, int[] steam, int number) {
        h.runAfterDelay(from, () -> {
            terminal.energy.set(0);
            fill(hatch);
        });
        h.runAfterDelay(from + 20, () -> {
            made[number] = terminal.energy.energy();
            steam[number] = fill(hatch);
        });
    }

    private static void pipes(GameTestHelper h, BlockPos from, BlockPos to) {
        for (BlockPos pos : BlockPos.betweenClosed(h.absolutePos(from), h.absolutePos(to))) {
            h.getLevel().setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(ModBlocks.TITANIUM_FLUID_PIPE.get().defaultBlockState(), h.getLevel(), pos));
        }
    }

    /** A whole power station: the best large core, five turbines on one pipe and a cooling tower for four of them. None of the steam gets lost on the way. */
    @GameTest(template = EMPTY, timeoutTicks = 20000, batch = "power_station")
    public static void largeReactorDrivesFiveTurbines(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int count = 5, cooled = 4, seconds = 40;
        BlockPos first = new BlockPos(10, 4, 2), tower = new BlockPos(28, 4, -2), inlet = tower.south(2 * CoolingTowerBlock.RADIUS), start = new BlockPos(0, 1, -2), end = new BlockPos(31, 13, 7);
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(h.absolutePos(start)), new ChunkPos(h.absolutePos(end))).toList();
        chunks.forEach(chunk -> level.setChunkForced(chunk.x, chunk.z, true));
        BlockPos.betweenClosed(start, end.offset(1, 1, 1)).forEach(pos -> h.setBlock(pos, Blocks.AIR)); // it reaches into the places of other tests
        ReactorBlockEntity reactor = reactor(h, LARGE);
        List<PowerTerminalBlockEntity> energyHatches = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BlockPos at = first.east(3 * i);
            ElectricTests.build(h, at, ModBlocks.STEAM_TURBINE.get());
            h.setBlock(at, h.getBlockState(at).setValue(SteamTurbineBlock.ROTOR, TurbineRotor.BRONZE));
            if (i < cooled) {
                h.setBlock(at.west(), ModBlocks.FLUID_HATCH.get());
            }
            energyHatches.add(h.getBlockEntity(at.south(SteamTurbineBlock.TERMINAL)));
        }
        ElectricTests.build(h, tower, ModBlocks.COOLING_TOWER.get());
        pipes(h, new BlockPos(3, 6, 3), new BlockPos(first.getX() + 3 * (count - 1), 6, 3));
        ElectricTests.carry(h, new BlockPos(3, 5, 3), new BlockPos(3, 6, 3));
        pipes(h, first.offset(-1, 0, -1), new BlockPos(tower.getX() - CoolingTowerBlock.RADIUS - 1, first.getY(), first.getZ() - 1));
        ElectricTests.carry(h, tower.offset(-CoolingTowerBlock.RADIUS, 0, CoolingTowerBlock.RADIUS), tower.offset(-CoolingTowerBlock.RADIUS - 1, 0, CoolingTowerBlock.RADIUS));

        double[] made = new double[count];
        int[] water = {0};
        h.onEachTick(() -> {
            water[0] += reactor.water.fill(new FluidStack(Fluids.WATER, 8000), IFluidHandler.FluidAction.EXECUTE);
            tank(h, inlet).fill(new FluidStack(Fluids.WATER, 8000), IFluidHandler.FluidAction.EXECUTE);
            for (int i = 0; i < count; i++) {
                made[i] += energyHatches.get(i).energy.energy();
                energyHatches.get(i).energy.set(0);
            }
        });
        h.startSequence().thenWaitUntil(() -> // machines stand still until the entities of their chunk are read from the disk
                h.assertTrue(chunks.stream().allMatch(chunk -> level.areEntitiesLoaded(chunk.toLong())), "the land isn't ready")).thenIdle(200).thenExecute(() -> {
            Arrays.fill(made, 0);
            water[0] = 0;
        }).thenIdle(20 * seconds).thenExecute(() -> {
            double used = 0;
            for (int i = 0; i < count; i++) {
                used += made[i] / (TurbineRotor.BRONZE.watts * (i < cooled ? SteamTurbineBlockEntity.COOLED : 1)) * SteamTurbineBlockEntity.USERS * BoilerBlockEntity.MB * 20;
            }
            double steam = (double) water[0] * ReactorBlockEntity.STEAM;
            String told = "steam made " + steam / seconds + " and used " + used / seconds + " mB a second, power " + Arrays.stream(made).mapToObj(energy -> String.format("%.0f kW", energy / seconds / 1000)).toList();
            h.assertTrue(Math.abs(steam - used) < steam / 20, told);
            h.assertTrue(steam / seconds > 4.5 * SteamTurbineBlockEntity.USERS * BoilerBlockEntity.MB * 20, "nearly enough for five: " + told);
            h.assertTrue(Arrays.stream(made).allMatch(energy -> energy / seconds > TurbineRotor.BRONZE.watts / 2.0), "every turbine should get its share: " + told);
            BlockPos.betweenClosed(start, end).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            chunks.forEach(chunk -> level.setChunkForced(chunk.x, chunk.z, false));
        }).thenSucceed();
    }
}
