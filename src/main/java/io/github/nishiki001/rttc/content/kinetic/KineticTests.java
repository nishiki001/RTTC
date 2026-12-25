package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlock;
import io.github.nishiki001.rttc.content.bronze.CrucibleBlockEntity;
import io.github.nishiki001.rttc.content.stoneage.BloomeryBlockEntity;
import io.github.nishiki001.rttc.hearth.AirHatchBlock;
import io.github.nishiki001.rttc.hearth.HearthBlock;
import io.github.nishiki001.rttc.kinetic.ClutchBlock;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.KineticStatus;
import io.github.nishiki001.rttc.kinetic.ProcessorBlock;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.kinetic.RotorBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Shafts and what hangs on them. Everything runs along x at height 3; the wheels stand at the low end. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class KineticTests {
    private static final String EMPTY = "empty";
    private static final int Y = 3, Z = 4;

    private KineticTests() {}

    /** Water falls past x = 0 on one side and past x = 2 on the other, then a third wheel at x = 4 decides it. */
    @GameTest(template = EMPTY, timeoutTicks = 250)
    public static void wheelsOnOneShaftTurnTheSameWay(GameTestHelper h) {
        wheels(h, 1);
        shaft(h, 1, KineticMaterial.WOOD);
        waterfallWheel(h, 2, -1);
        shaft(h, 3, KineticMaterial.WOOD);
        h.runAfterDelay(100, () -> {
            problem(h, at(0), null);
            problem(h, at(2), null);
            h.assertTrue(network(h, 1).supply() == 0 && network(h, 1).isStuck(), "opposite wheels should cancel out");
            turning(h, 1, false);
            waterfallWheel(h, 4, 1);
        });
        h.runAfterDelay(200, () -> {
            h.assertTrue(network(h, 1).supply() == WaterWheelBlockEntity.POWER, "two against one should leave one wheel's power");
            boolean reversed = h.getBlockState(at(0)).getValue(KineticPart.REVERSED);
            for (int x = 0; x <= 4; x += 2) {
                turning(h, x, true);
                h.assertBlockProperty(at(x), KineticPart.REVERSED, reversed);
            }
            problem(h, at(0), null);
            problem(h, at(2), "message.rttc.water_wheel.against");
            problem(h, at(4), null);
            h.succeed();
        });
    }

    /** One more wheel for {@link #wheels}, with the water falling past the side given by dz. */
    private static void waterfallWheel(GameTestHelper h, int x, int dz) {
        h.setBlock(at(x), ModBlocks.WATER_WHEEL.get());
        for (BlockPos wall : List.of(new BlockPos(x, 5, Z), new BlockPos(x, 5, Z + 2 * dz), new BlockPos(x - 1, 5, Z + dz), new BlockPos(x + 1, 5, Z + dz))) {
            h.setBlock(wall, Blocks.STONE);
        }
        h.setBlock(new BlockPos(x, 5, Z + dz), Blocks.WATER);
    }

    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void waterWheelDrivesSaw(GameTestHelper h) {
        wheels(h, 1);
        shaft(h, 1, KineticMaterial.WOOD);
        shaft(h, 2, KineticMaterial.IRON); // materials mix
        saw(h, 3).insert(new ItemStack(Items.OAK_LOG, 2));
        h.setBlock(at(4), Blocks.CHEST);
        h.succeedWhen(() -> {
            ChestBlockEntity chest = h.getBlockEntity(at(4));
            h.assertTrue(chest.countItem(Items.OAK_PLANKS) == 12, "2 logs should give 12 planks, got " + chest.countItem(Items.OAK_PLANKS));
            turning(h, 1, true);
            turning(h, 2, true);
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void tooMuchDemandStallsEverything(GameTestHelper h) {
        wheels(h, 1);
        h.setBlock(at(1), ModBlocks.GEARBOXES.get(KineticMaterial.WOOD).get());
        SawBlockEntity saw = saw(h, 2);
        saw.insert(new ItemStack(Items.OAK_LOG, 64));
        BlockPos idle = at(1).south(); // needs its power all the same
        h.setBlock(idle, ModBlocks.SAW.get().defaultBlockState().setValue(ProcessorBlock.FACING, Direction.SOUTH));
        h.runAfterDelay(120, () -> {
            KineticNetwork network = network(h, 1);
            h.assertTrue(network.isStalled() && network.demand() == 2 * SawBlockEntity.POWER, "two saws should be too much for one wheel");
            for (int x = 0; x <= 2; x++) {
                turning(h, x, false);
            }
            h.assertTrue(saw.getItem(ProcessorBlockEntity.INPUT).getCount() == 64, "nothing should be sawn");
            h.setBlock(idle, Blocks.AIR);
        });
        h.runAfterDelay(120 + SawBlockEntity.TICKS + 20, () -> {
            turning(h, 0, true);
            turning(h, 2, true);
            h.assertTrue(saw.getItem(ProcessorBlockEntity.INPUT).getCount() == 63, "should go on when there is enough again");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void stillWaterDoesNotTurnTheWheel(GameTestHelper h) {
        for (int z = Z - 2; z <= Z + 2; z++) {
            for (int x = 0; x <= 2; x++) {
                boolean water = x == 1 && z > Z - 2 && z < Z + 2;
                h.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                h.setBlock(new BlockPos(x, 2, z), water ? Blocks.WATER : Blocks.STONE);
            }
        }
        h.setBlock(at(1), ModBlocks.WATER_WHEEL.get());
        h.runAfterDelay(60, () -> {
            problem(h, at(1), "message.rttc.water_wheel.no_water");
            h.assertTrue(network(h, 1).supply() == 0, "still water must not give power");
            h.succeed();
        });
    }

    /** What a player gets from a bucket emptied on top. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void waterOnBothSidesCancelsOut(GameTestHelper h) {
        h.setBlock(at(3), ModBlocks.WATER_WHEEL.get());
        h.setBlock(at(3).above(2), Blocks.WATER);
        h.runAfterDelay(120, () -> {
            problem(h, at(3), "message.rttc.water_wheel.both_ways");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void waterWheelNeedsRoom(GameTestHelper h) {
        wheels(h, 1);
        BlockPos other = at(0).above(2).north(); // its paddles would cross ours
        h.runAfterDelay(50, () -> {
            h.assertTrue(network(h, 0).supply() == WaterWheelBlockEntity.POWER, "should run");
            h.setBlock(at(0).north(), Blocks.STONE);
        });
        h.runAfterDelay(100, () -> {
            problem(h, at(0), "message.rttc.water_wheel.blocked");
            h.setBlock(at(0).north(), Blocks.AIR);
            h.setBlock(other, ModBlocks.WATER_WHEEL.get());
        });
        h.runAfterDelay(150, () -> {
            problem(h, at(0), "message.rttc.water_wheel.too_close");
            h.setBlock(other, Blocks.AIR);
        });
        h.runAfterDelay(200, () -> {
            problem(h, at(0), null);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void clutchLetsGoOnRedstone(GameTestHelper h) {
        wheels(h, 1);
        shaft(h, 1, KineticMaterial.WOOD);
        h.setBlock(at(2), ModBlocks.CLUTCHES.get(KineticMaterial.WOOD).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        shaft(h, 3, KineticMaterial.WOOD);
        h.runAfterDelay(50, () -> {
            turning(h, 3, true);
            h.setBlock(at(2).above(), Blocks.REDSTONE_BLOCK);
        });
        h.runAfterDelay(55, () -> {
            h.assertBlockProperty(at(2), ClutchBlock.ENGAGED, false);
            turning(h, 1, true);
            turning(h, 3, false);
            h.setBlock(at(2).above(), Blocks.AIR);
        });
        h.runAfterDelay(80, () -> {
            turning(h, 3, true);
            h.succeed();
        });
    }

    /** Five wheels make 1000 Nm, more than wood takes. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void tooMuchPowerBreaksTheWeakestShaft(GameTestHelper h) {
        wheels(h, 5);
        shaft(h, 5, KineticMaterial.IRON);
        shaft(h, 6, KineticMaterial.WOOD);
        h.runAfterDelay(60, () -> h.assertBlockPresent(ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get(), at(6))); // creaks first
        h.runAfterDelay(250, () -> {
            h.assertBlockPresent(Blocks.AIR, at(6));
            h.assertBlockPresent(ModBlocks.SHAFTS.get(KineticMaterial.IRON).get(), at(5));
            h.assertTrue(network(h, 5).supply() == 5 * WaterWheelBlockEntity.POWER, "five wheels add up, got " + network(h, 5).supply());
            h.succeed();
        });
    }

    /** A flickering clutch next to an overloaded shaft renews the network all the time; that must not save the shaft. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void redstoneClockDoesNotSaveAnOverloadedShaft(GameTestHelper h) {
        wheels(h, 5);
        shaft(h, 5, KineticMaterial.WOOD);
        BlockPos clutch = at(5).above();
        h.setBlock(clutch, ModBlocks.CLUTCHES.get(KineticMaterial.IRON).get());
        h.onEachTick(() -> {
            if (h.getTick() % 10 == 0) {
                h.setBlock(clutch.above(), h.getTick() % 20 == 0 ? Blocks.REDSTONE_BLOCK : Blocks.AIR);
            }
        });
        h.runAfterDelay(250, () -> {
            h.assertBlockPresent(Blocks.AIR, at(5));
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void waterWheelWorksAlongZAndBackwards(GameTestHelper h) {
        for (int x = 2; x <= 6; x++) {
            h.setBlock(new BlockPos(x, 1, Z), Blocks.STONE);
        }
        // falls past the low x side, so the other way around than in wheels()
        for (BlockPos p : List.of(new BlockPos(4, 5, Z), new BlockPos(2, 5, Z), new BlockPos(3, 5, Z - 1), new BlockPos(3, 5, Z + 1))) {
            h.setBlock(p, Blocks.STONE);
        }
        h.setBlock(new BlockPos(3, 5, Z), Blocks.WATER);
        h.setBlock(at(4), ModBlocks.WATER_WHEEL.get().defaultBlockState().setValue(WaterWheelBlock.AXIS, Direction.Axis.Z));
        h.runAfterDelay(100, () -> {
            WaterWheelBlockEntity wheel = h.getBlockEntity(at(4));
            h.assertTrue(wheel.supply() == WaterWheelBlockEntity.POWER, "should run");
            boolean reversed = h.getBlockState(at(4)).getValue(KineticPart.REVERSED);
            h.setBlock(new BlockPos(3, 5, Z), Blocks.STONE);
            h.setBlock(new BlockPos(5, 5, Z), Blocks.WATER);
            h.setBlock(new BlockPos(6, 5, Z), Blocks.STONE);
            h.setBlock(new BlockPos(5, 5, Z - 1), Blocks.STONE);
            h.setBlock(new BlockPos(5, 5, Z + 1), Blocks.STONE);
            var registries = h.getLevel().registryAccess();
            WaterWheelBlockEntity loaded = new WaterWheelBlockEntity(wheel.getBlockPos(), wheel.getBlockState());
            loaded.loadWithComponents(wheel.saveWithoutMetadata(registries), registries);
            h.assertTrue(loaded.supply() == WaterWheelBlockEntity.POWER, "should still run after loading");
            h.runAfterDelay(90, () -> {
                h.assertTrue(h.getBlockState(at(4)).getValue(KineticPart.REVERSED) != reversed, "water on the other side should turn it the other way");
                h.succeed();
            });
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void waterDoesNotWashPartsAway(GameTestHelper h) {
        List<Block> parts = List.of(ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get(), ModBlocks.CLUTCHES.get(KineticMaterial.WOOD).get(),
                ModBlocks.WATER_WHEEL.get(), ModBlocks.SAW.get());
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                h.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
        for (int i = 0; i < parts.size(); i++) {
            h.setBlock(new BlockPos(1 + i, 2, 3), parts.get(i));
        }
        h.setBlock(new BlockPos(3, 2, 5), Blocks.WATER);
        h.runAfterDelay(100, () -> {
            for (int i = 0; i < parts.size(); i++) {
                h.assertBlockPresent(parts.get(i), new BlockPos(1 + i, 2, 3));
            }
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void clutchPlacedNextToRedstoneIsOpen(GameTestHelper h) {
        h.setBlock(at(3).below(), Blocks.REDSTONE_BLOCK);
        BlockPos below = h.absolutePos(at(3).below());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.CLUTCHES.get(KineticMaterial.WOOD).get()));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(below.getCenter().add(0, 0.5, 0), Direction.UP, below, false)));
        h.assertBlockProperty(at(3), ClutchBlock.ENGAGED, false);
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void hoppersFeedAndEmptyTheSaw(GameTestHelper h) {
        SawBlockEntity saw = saw(h, 3);
        h.setBlock(at(4), Blocks.STONE); // so the planks must go down
        h.setBlock(at(3).above(), Blocks.HOPPER);
        h.setBlock(at(3).below(), Blocks.HOPPER);
        HopperBlockEntity above = h.getBlockEntity(at(3).above()), below = h.getBlockEntity(at(3).below());
        above.setItem(0, new ItemStack(Items.STICK));
        above.setItem(1, new ItemStack(Items.OAK_LOG, 3));
        saw.setItem(ProcessorBlockEntity.OUTPUT, new ItemStack(Items.OAK_PLANKS, 6));
        h.succeedWhen(() -> {
            h.assertTrue(saw.getItem(ProcessorBlockEntity.INPUT).getCount() == 3, "the logs should go in and stay in");
            h.assertTrue(below.countItem(Items.OAK_PLANKS) == 6, "the planks should come out");
            h.assertTrue(above.countItem(Items.STICK) == 1, "sticks can't be sawn");
        });
    }

    @GameTest(template = EMPTY)
    public static void sawIsFilledByHandAndDropsItsContents(GameTestHelper h) {
        SawBlockEntity saw = saw(h, 3);
        for (GameType mode : List.of(GameType.SURVIVAL, GameType.CREATIVE)) {
            Player player = h.makeMockPlayer(mode);
            player.getAbilities().instabuild = mode == GameType.CREATIVE;
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.OAK_LOG, 5));
            BlockPos pos = h.absolutePos(at(3));
            h.getBlockState(at(3)).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
            int left = player.getMainHandItem().getCount();
            h.assertTrue(left == (mode == GameType.CREATIVE ? 5 : 0), mode + " player should not have " + left);
        }
        h.assertTrue(saw.getItem(ProcessorBlockEntity.INPUT).getCount() == 10, "both should have put in 5");
        h.destroyBlock(at(3));
        h.assertItemEntityCountIs(Items.OAK_LOG, at(3), 2, 10);
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void cutOffShaftsStop(GameTestHelper h) {
        wheels(h, 1);
        for (int x = 1; x <= 4; x++) {
            shaft(h, x, KineticMaterial.WOOD);
        }
        h.runAfterDelay(50, () -> {
            turning(h, 4, true);
            h.setBlock(at(2), Blocks.AIR);
        });
        h.runAfterDelay(53, () -> {
            turning(h, 1, true);
            turning(h, 3, false);
            turning(h, 4, false);
            h.setBlock(at(0), Blocks.AIR);
        });
        h.runAfterDelay(56, () -> {
            turning(h, 1, false);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void shaftsOnlyConnectAtTheirEnds(GameTestHelper h) {
        shaft(h, 1, KineticMaterial.WOOD);
        shaft(h, 2, KineticMaterial.WOOD);
        h.setBlock(at(3), ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get()); // upright
        h.setBlock(at(2).above(), ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get());
        h.assertTrue(network(h, 1).size() == 2, "two shafts in line should connect, and nothing else: " + network(h, 1).size());
        h.setBlock(at(3), ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
        h.assertTrue(network(h, 1).size() == 3, "a gearbox should connect");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void shaftUsedOnAShaftContinuesTheLine(GameTestHelper h) {
        shaft(h, 2, KineticMaterial.WOOD);
        shaft(h, 3, KineticMaterial.WOOD);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        useShaftOnSide(h, player, 2, 0.9); // over the second one
        h.assertBlockProperty(at(4), BlockStateProperties.AXIS, Direction.Axis.X);
        useShaftOnSide(h, player, 2, 0.1);
        h.assertBlockProperty(at(1), BlockStateProperties.AXIS, Direction.Axis.X);
        h.setBlock(at(5), Blocks.STONE);
        useShaftOnSide(h, player, 4, 0.9); // blocked, so the other end
        h.assertBlockProperty(at(0), BlockStateProperties.AXIS, Direction.Axis.X);
        h.assertBlockPresent(Blocks.AIR, at(2).above());
        player.setShiftKeyDown(true);
        useShaftOnSide(h, player, 2, 0.9);
        h.assertBlockProperty(at(2).above(), BlockStateProperties.AXIS, Direction.Axis.Y);
        h.succeed();
    }

    /** Clicks on top of the shaft at x, somewhere along its length. */
    private static void useShaftOnSide(GameTestHelper h, Player player, int x, double along) {
        BlockPos pos = h.absolutePos(at(x));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.SHAFTS.get(KineticMaterial.IRON).get()));
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atLowerCornerWithOffset(pos, along, 0.7, 0.5), Direction.UP, pos, false)));
    }

    @GameTest(template = EMPTY)
    public static void networkIsFoundAgainWhenChunksComeAndGo(GameTestHelper h) {
        shaft(h, 1, KineticMaterial.WOOD);
        shaft(h, 2, KineticMaterial.WOOD);
        KineticNetwork before = network(h, 1);
        h.assertTrue(before == network(h, 2), "both shafts should share one network");
        var chunk = h.getLevel().getChunkAt(h.absolutePos(at(1)));
        KineticNetworks.onChunkUnload(new ChunkEvent.Unload(chunk));
        KineticNetwork between = network(h, 1);
        h.assertTrue(between != before && between.size() == 2, "unloading a chunk must drop its networks");
        KineticNetworks.onChunkLoad(new ChunkEvent.Load(chunk, false));
        h.assertTrue(between != network(h, 1), "loading a chunk must drop the networks at its edge");
        h.succeed();
    }

    /** Higher than the template, so it cleans up after itself. */
    @GameTest(template = EMPTY)
    public static void tooManyPartsGiveNoPower(GameTestHelper h) {
        List<BlockPos> all = BlockPos.betweenClosedStream(0, 1, 0, 7, 9, 7).map(BlockPos::immutable).toList();
        all.forEach(p -> h.getLevel().setBlock(h.absolutePos(p), ModBlocks.GEARBOXES.get(KineticMaterial.WOOD).get().defaultBlockState(), Block.UPDATE_CLIENTS));
        KineticNetwork network = network(h, 1);
        boolean ok = network.isTooLong() && network.size() == KineticNetwork.MAX_PARTS && !network.isTurning();
        all.forEach(p -> h.getLevel().setBlock(h.absolutePos(p), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        h.assertTrue(ok, "576 gearboxes should be too many");
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void blockedSawWaits(GameTestHelper h) {
        wheels(h, 1);
        SawBlockEntity saw = saw(h, 1);
        h.setBlock(at(2), Blocks.STONE);
        saw.setItem(ProcessorBlockEntity.OUTPUT, new ItemStack(Items.OAK_PLANKS, 60));
        saw.insert(new ItemStack(Items.OAK_LOG));
        h.runAfterDelay(150, () -> {
            h.assertTrue(saw.getItem(ProcessorBlockEntity.INPUT).getCount() == 1 && saw.getItem(ProcessorBlockEntity.OUTPUT).getCount() == 60,
                    "a full saw must not lose anything");
            h.assertTrue(saw.demand() == SawBlockEntity.POWER, "a waiting saw still turns");
            problem(h, at(1), "message.rttc.kinetic.blocked");
            h.setBlock(at(2), Blocks.AIR);
        });
        h.runAfterDelay(250, () -> {
            h.assertTrue(saw.isEmpty(), "should have gone on");
            h.assertItemEntityCountIs(Items.OAK_PLANKS, at(3), 6, 66);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void sawTakesThrownLogsOnly(GameTestHelper h) {
        SawBlockEntity saw = saw(h, 3);
        ItemEntity stick = h.spawnItem(Items.STICK, 3.5F, Y + 1.2F, Z + 0.5F);
        ItemEntity log = h.spawnItem(Items.SPRUCE_LOG, 3.5F, Y + 1.2F, Z + 0.5F);
        h.succeedWhen(() -> {
            h.assertTrue(saw.getItem(ProcessorBlockEntity.INPUT).is(Items.SPRUCE_LOG), "the log should go in, but is " + log.getRemovalReason() + " at " + h.relativeVec(log.position())
                    + ", age " + log.getAge() + ", on the ground " + log.onGround() + ", saw has " + saw.getItem(ProcessorBlockEntity.INPUT) + " and " + saw.getItem(ProcessorBlockEntity.OUTPUT));
            h.assertTrue(stick.isAlive() && stick.position().closerThan(h.absoluteVec(at(3).above().getCenter()), 2),
                    "the stick should stay, but is " + stick.getRemovalReason() + " at " + h.relativeVec(stick.position()));
        });
    }

    @GameTest(template = EMPTY)
    public static void sawKeepsItsWorkWhenSaved(GameTestHelper h) {
        SawBlockEntity saw = saw(h, 3);
        saw.insert(new ItemStack(Items.OAK_LOG, 5));
        saw.setItem(ProcessorBlockEntity.OUTPUT, new ItemStack(Items.OAK_PLANKS, 6));
        var registries = h.getLevel().registryAccess();
        CompoundTag tag = saw.saveWithoutMetadata(registries);
        tag.putFloat("progress", 30);
        SawBlockEntity loaded = new SawBlockEntity(saw.getBlockPos(), saw.getBlockState());
        loaded.loadWithComponents(tag, registries);
        h.assertTrue(loaded.getItem(0).getCount() == 5 && loaded.getItem(1).getCount() == 6
                && loaded.saveWithoutMetadata(registries).getFloat("progress") == 30, "items and progress should survive");
        h.assertTrue(saw.insert(new ItemStack(Items.BIRCH_LOG)).getCount() == 1, "other logs don't mix in");
        h.assertTrue(saw.insert(new ItemStack(Items.OAK_LOG, 64)).getCount() == 5, "a slot holds 64");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void sawingBeatsTheCraftingTable(GameTestHelper h) {
        var level = h.getLevel();
        var recipes = level.getRecipeManager();
        for (var log : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.LOGS)) {
            ItemStack stack = new ItemStack(log);
            CraftingInput grid = CraftingInput.of(1, 1, List.of(stack));
            ItemStack byHand = recipes.getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value().assemble(grid, level.registryAccess());
            ItemStack sawn = recipes.getRecipeFor(ModRecipes.SAWING.get(), new SingleRecipeInput(stack), level)
                    .map(r -> r.value().getResultItem(level.registryAccess())).orElse(ItemStack.EMPTY);
            h.assertTrue(sawn.is(byHand.getItem()) && sawn.getCount() > byHand.getCount(), log + " should give more " + byHand + ", gives " + sawn);
        }
        h.succeed();
    }

    /** One wheel, a shaft and bellows blowing into the side of a bloomery. The bottom layer is as high as the shaft. */
    private static BloomeryBlockEntity bloomeryWithBellows(GameTestHelper h) {
        wheels(h, 1);
        shaft(h, 1, KineticMaterial.WOOD);
        bellows(h, 2, Direction.EAST);
        BlockPos controller = new BlockPos(4, Y, Z - 1);
        hearth(h, controller, ModBlocks.BLOOMERY.get());
        hatch(h, at(3), Direction.WEST);
        BloomeryBlockEntity bloomery = h.getBlockEntity(controller);
        bloomery.setItem(BloomeryBlockEntity.ORE, new ItemStack(Items.RAW_IRON, 1));
        bloomery.setItem(BloomeryBlockEntity.FUEL, new ItemStack(Items.CHARCOAL, 1));
        return bloomery;
    }

    /** Facing north. */
    private static void hearth(GameTestHelper h, BlockPos controller, HearthBlock block) {
        block.multiblock().forEach(controller, Direction.NORTH, (pos, part) -> {
            if (part.block() != null) {
                h.setBlock(pos, part.block().get());
            }
        });
        h.setBlock(controller, block);
    }

    /** Ready to be lit, and almost as hot as it gets without two bellows. */
    private static CrucibleBlockEntity crucible(GameTestHelper h, BlockPos controller) {
        hearth(h, controller, ModBlocks.CRUCIBLE.get());
        CrucibleBlockEntity crucible = h.getBlockEntity(controller);
        CompoundTag tag = new CompoundTag();
        tag.putInt("heat", 790);
        crucible.loadWithComponents(tag, h.getLevel().registryAccess());
        crucible.setItem(CrucibleBlockEntity.METAL_1, new ItemStack(Items.COPPER_INGOT, 3));
        crucible.setItem(CrucibleBlockEntity.METAL_2, new ItemStack(ModItems.TIN_INGOT.get()));
        crucible.setItem(CrucibleBlockEntity.FUEL, new ItemStack(Items.CHARCOAL, 2));
        return crucible;
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void waterWheelIsTooSlowForTheCrucible(GameTestHelper h) {
        wheels(h, 1);
        shaft(h, 1, KineticMaterial.WOOD);
        bellows(h, 2, Direction.EAST);
        CrucibleBlockEntity crucible = crucible(h, new BlockPos(4, Y, Z - 1));
        hatch(h, at(3), Direction.WEST);
        h.runAfterDelay(60, () -> crucible.setLit(true));
        h.runAfterDelay(80, () -> {
            h.assertTrue(crucible.isLit(), "should burn");
            h.assertBlockProperty(at(1), KineticPart.TURNING, true);
            h.assertBlockProperty(at(2), BellowsBlock.BLOWING, false);
            status(h, at(2), "message.rttc.bellows.too_slow");
            h.assertTrue(network(h, 1).demand() == 0, "bellows that stand still should need no power");
            crucible.setLit(false);
        });
        h.runAfterDelay(90, () -> {
            status(h, at(2), "message.rttc.bellows.unlit");
            h.succeed();
        });
    }

    /** Two bellows next to each other at one wall. */
    @GameTest(template = EMPTY, batch = "windmillAndCrucible", timeoutTicks = 200)
    public static void windmillHeatsTheCrucible(GameTestHelper h) {
        BlockPos hub = new BlockPos(1, Wind.BEST_HEIGHT - h.absolutePos(BlockPos.ZERO).getY(), 4), gearbox = hub.east(2), controller = hub.offset(5, 0, -1);
        h.assertTrue(windmill(h, hub, Direction.Axis.X).check(h.getLevel()), "everything around should be loaded");
        h.setBlock(hub.east(), ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        for (BlockPos pos : List.of(gearbox, gearbox.south())) {
            h.setBlock(pos, ModBlocks.GEARBOXES.get(KineticMaterial.IRON).get());
            h.setBlock(pos.east(), ModBlocks.BELLOWS.get().defaultBlockState().setValue(BellowsBlock.FACING, Direction.EAST));
        }
        CrucibleBlockEntity crucible = crucible(h, controller);
        hatch(h, gearbox.east(2), Direction.WEST);
        hatch(h, gearbox.east(2).south(), Direction.WEST);
        h.assertTrue(crucible.isFormed(), "hatches should count as bricks");
        h.runAfterDelay(5, () -> crucible.setLit(true));
        h.runAfterDelay(125, () -> {
            h.assertBlockProperty(gearbox.east(), BellowsBlock.BLOWING, true);
            h.assertBlockProperty(gearbox.east().south(), BellowsBlock.BLOWING, true);
            h.assertBlockProperty(controller, CrucibleBlock.HOT, true);
            BlockPos.betweenClosed(hub.offset(0, 0, -1), hub.offset(6, 1, 1)).forEach(p -> h.setBlock(p, Blocks.AIR));
            h.succeed();
        });
    }

    private static void hatch(GameTestHelper h, BlockPos pos, Direction facing) {
        h.setBlock(pos, ModBlocks.AIR_HATCH.get().defaultBlockState().setValue(AirHatchBlock.FACING, facing));
    }

    private static void bellows(GameTestHelper h, int x, Direction facing) {
        h.setBlock(at(x), ModBlocks.BELLOWS.get().defaultBlockState().setValue(BellowsBlock.FACING, facing));
    }

    /** Half the time for the same single charcoal, and the bellows stop with the fire. */
    @GameTest(template = EMPTY, timeoutTicks = 60 + BloomeryBlockEntity.TICKS_PER_ORE * 2 / 3)
    public static void bellowsDoubleTheBloomerysSpeed(GameTestHelper h) {
        BloomeryBlockEntity bloomery = bloomeryWithBellows(h);
        h.runAfterDelay(60, () -> { // the wheel has started by now
            problem(h, at(2), "message.rttc.bellows.unlit");
            h.assertTrue(network(h, 1).demand() == 0, "bellows should need no power without a fire");
            bloomery.setLit(true);
        });
        h.runAfterDelay(70, () -> {
            h.assertBlockProperty(at(2), BellowsBlock.BLOWING, true);
            h.assertTrue(network(h, 1).demand() == BellowsBlockEntity.POWER, "bellows should use power, demand is " + network(h, 1).demand());
        });
        h.runAfterDelay(60 + BloomeryBlockEntity.TICKS_PER_ORE / 2 + 10, () -> {
            h.assertTrue(bloomery.getItem(BloomeryBlockEntity.OUTPUT).is(Items.IRON_INGOT), "1 charcoal should give an ingot in half the time");
            h.assertFalse(bloomery.isLit(), "should be out of ore");
            h.assertBlockProperty(at(2), BellowsBlock.BLOWING, false);
            h.succeed();
        });
    }

    /** Lighting the fire is what makes it too much. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bellowsCanStallTheShafts(GameTestHelper h) {
        BloomeryBlockEntity bloomery = bloomeryWithBellows(h);
        h.setBlock(at(1), ModBlocks.GEARBOXES.get(KineticMaterial.WOOD).get());
        BlockPos saw = at(1).north();
        h.setBlock(saw, ModBlocks.SAW.get().defaultBlockState().setValue(ProcessorBlock.FACING, Direction.NORTH));
        h.runAfterDelay(60, () -> {
            h.assertBlockProperty(saw, KineticPart.TURNING, true);
            bloomery.setLit(true);
        });
        h.runAfterDelay(80, () -> {
            h.assertBlockProperty(saw, KineticPart.TURNING, false);
            h.assertBlockProperty(at(2), BellowsBlock.BLOWING, false);
            h.assertTrue(bloomery.isLit(), "the fire burns on without air");
            bloomery.setLit(false);
        });
        h.runAfterDelay(100, () -> {
            h.assertBlockProperty(saw, KineticPart.TURNING, true);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = BloomeryBlockEntity.TICKS_PER_ORE)
    public static void bellowsWithoutPowerDoNothing(GameTestHelper h) {
        BloomeryBlockEntity bloomery = bloomeryWithBellows(h);
        h.setBlock(at(1), Blocks.AIR);
        h.runAfterDelay(10, () -> bloomery.setLit(true));
        h.runAfterDelay(BloomeryBlockEntity.TICKS_PER_ORE - 20, () -> {
            h.assertTrue(bloomery.isLit() && bloomery.getItem(BloomeryBlockEntity.OUTPUT).isEmpty(), "should burn at normal speed");
            h.assertBlockProperty(at(2), BellowsBlock.BLOWING, false);
            h.succeed();
        });
    }

    /** The unlit one comes first in the search. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bellowsPreferTheBurningBloomery(GameTestHelper h) {
        BloomeryBlockEntity burning = bloomeryWithBellows(h);
        h.setBlock(new BlockPos(2, Y, Z - 1), ModBlocks.BLOOMERY.get()); // its shape would share the wall
        h.runAfterDelay(60, () -> burning.setLit(true));
        h.runAfterDelay(110, () -> {
            h.assertBlockProperty(at(2), BellowsBlock.BLOWING, true);
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = BloomeryBlockEntity.TICKS_PER_ORE)
    public static void moreBellowsDoNotHelp(GameTestHelper h) {
        BloomeryBlockEntity bloomery = bloomeryWithBellows(h);
        h.setBlock(at(2), Blocks.AIR);
        h.runAfterDelay(10, () -> bloomery.setLit(true));
        h.onEachTick(() -> {
            if (bloomery.isBurning()) {
                bloomery.blow();
                bloomery.blow();
            }
        });
        h.runAfterDelay(10 + BloomeryBlockEntity.TICKS_PER_ORE / 2 - 10,
                () -> h.assertTrue(bloomery.getItem(BloomeryBlockEntity.OUTPUT).isEmpty(), "faster than twice"));
        h.runAfterDelay(10 + BloomeryBlockEntity.TICKS_PER_ORE / 2 + 10, () -> {
            h.assertFalse(bloomery.getItem(BloomeryBlockEntity.OUTPUT).isEmpty(), "slower than twice");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void bellowsNeedAnAirHatchInTheBottomLayer(GameTestHelper h) {
        BloomeryBlockEntity bloomery = bloomeryWithBellows(h);
        BlockPos above = at(2).above();
        h.setBlock(above, ModBlocks.BELLOWS.get().defaultBlockState().setValue(BellowsBlock.FACING, Direction.EAST));
        h.assertTrue(bloomery.isFormed(), "a hatch should count as a brick");
        hatch(h, at(3).above(), Direction.WEST);
        h.assertFalse(bloomery.isFormed(), "but only in the bottom layer");
        h.runAfterDelay(10, () -> {
            problem(h, at(2), "message.rttc.bellows.unlit");
            problem(h, above, "message.rttc.bellows.no_fire");
            hatch(h, at(3), Direction.NORTH);
        });
        h.runAfterDelay(60, () -> { // it looks again now and then
            problem(h, at(2), "message.rttc.bellows.no_hatch"); // its grate is on another side
            h.setBlock(at(3), ModBlocks.ADOBE_BRICKS.get());
        });
        h.runAfterDelay(110, () -> {
            problem(h, at(2), "message.rttc.bellows.no_hatch");
            hatch(h, at(3), Direction.WEST);
            h.destroyBlock(new BlockPos(4, Y, Z - 1));
        });
        h.runAfterDelay(160, () -> {
            problem(h, at(2), "message.rttc.bellows.no_fire"); // no crash when the bloomery is gone
            h.assertTrue(bloomery.isRemoved(), "the bloomery should be gone");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void bellowsPointAtWallsAndAwayFromShafts(GameTestHelper h) {
        h.setBlock(at(5), ModBlocks.ADOBE_BRICKS.get());
        useBellowsOn(h, at(5), Direction.WEST);
        h.assertBlockProperty(at(4), BellowsBlock.FACING, Direction.EAST);
        shaft(h, 1, KineticMaterial.WOOD);
        useBellowsOn(h, at(1), Direction.EAST);
        h.assertBlockProperty(at(2), BellowsBlock.FACING, Direction.EAST);
        h.succeed();
    }

    private static void useBellowsOn(GameTestHelper h, BlockPos pos, Direction face) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModBlocks.BELLOWS.get()));
        BlockPos clicked = h.absolutePos(pos);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(clicked).relative(face, 0.5), face, clicked, false)));
    }

    @GameTest(template = EMPTY, timeoutTicks = 60 + 2 * MillstoneBlockEntity.TICKS + 60)
    public static void millstoneGrinds(GameTestHelper h) {
        wheels(h, 2);
        shaft(h, 2, KineticMaterial.WOOD);
        h.setBlock(at(3), ModBlocks.MILLSTONE.get().defaultBlockState().setValue(ProcessorBlock.FACING, Direction.EAST));
        MillstoneBlockEntity millstone = h.getBlockEntity(at(3));
        h.assertTrue(!millstone.accepts(new ItemStack(Items.OAK_PLANKS)) && millstone.accepts(new ItemStack(Items.BONE)), "planks can't be ground");
        millstone.insert(new ItemStack(Items.BONE, 2));
        h.setBlock(at(4), Blocks.CHEST);
        h.succeedWhen(() -> {
            ChestBlockEntity chest = h.getBlockEntity(at(4));
            h.assertTrue(chest.countItem(Items.BONE_MEAL) == 12, "2 bones should give 12 bone meal, got " + chest.countItem(Items.BONE_MEAL));
        });
    }

    @GameTest(template = EMPTY)
    public static void millingGivesTwiceAsMuchAsCrafting(GameTestHelper h) {
        var recipes = h.getLevel().getRecipeManager();
        int compared = 0;
        for (var holder : recipes.getAllRecipesFor(ModRecipes.MILLING.get())) {
            ItemStack input = holder.value().getIngredients().getFirst().getItems()[0];
            ItemStack milled = holder.value().getResultItem(h.getLevel().registryAccess());
            if (input.is(ItemTags.LOGS)) {
                continue; // tanning agent, which isn't crafted
            }
            var crafting = CraftingInput.of(1, 1, List.of(input));
            var crafted = recipes.getRecipeFor(RecipeType.CRAFTING, crafting, h.getLevel());
            if (crafted.isPresent()) {
                ItemStack byHand = crafted.get().value().assemble(crafting, h.getLevel().registryAccess());
                h.assertTrue(ItemStack.isSameItem(milled, byHand) && milled.getCount() == 2 * byHand.getCount(), holder.id() + " gives " + milled + ", by hand " + byHand);
                compared++;
            }
        }
        h.assertTrue(compared >= 20, "only " + compared + " recipes to compare");
        h.succeed();
    }

    /** High above the other tests, at the best height; in a batch of its own, because windmills steal each other's wind. Checks right away instead of waiting for the next look around. */
    @GameTest(template = EMPTY, batch = "windmillAlone")
    public static void windmillLooksAround(GameTestHelper h) {
        BlockPos hub = new BlockPos(4, Wind.BEST_HEIGHT - h.absolutePos(BlockPos.ZERO).getY(), 4);
        WindmillBlockEntity mill = windmill(h, hub, Direction.Axis.X);
        makes(h, mill, 1, 1);

        h.setBlock(hub.above(4), Blocks.STONE);
        mill.check(h.getLevel());
        problem(h, hub, "message.rttc.windmill.blocked");
        h.assertTrue(mill.supply() == 0, "blocked sails make no power");
        h.setBlock(hub.above(4), Blocks.AIR);

        BlockPos wall = hub.above(3).east(5);
        h.setBlock(wall, Blocks.STONE); // 4 of 16 blocks left on one of 8 lines
        makes(h, mill, Wind.space(mill.rotor().allSpace() - 12, mill.rotor().allSpace()), 1);
        h.setBlock(wall, Blocks.AIR);

        BlockPos touching = hub.above(8), crossing = hub.offset(2, 0, 2), near = hub.above(16);
        windmill(h, touching, Direction.Axis.X);
        h.runAfterDelay(2, () -> {
            mill.check(h.getLevel());
            problem(h, hub, "message.rttc.windmill.too_close");
            h.setBlock(touching, Blocks.AIR);
            h.setBlock(crossing, ModBlocks.WINDMILL.get().defaultBlockState().setValue(RotorBlock.AXIS, Direction.Axis.Z));
        });
        h.runAfterDelay(4, () -> {
            mill.check(h.getLevel());
            h.assertTrue(mill.problem() != null, "crossing sails would hit each other");
            h.setBlock(crossing, Blocks.AIR);
            windmill(h, near, Direction.Axis.X);
        });
        h.runAfterDelay(6, () -> {
            makes(h, mill, 1, 1 / 1.5);
            h.setBlock(near, Blocks.AIR);
            makes(h, mill, 1, 1);

            // it is too fast to share shafts with a water wheel
            BlockPos shaft = hub.east(), end = hub.east(2);
            h.setBlock(shaft, ModBlocks.SHAFTS.get(KineticMaterial.IRON).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
            h.setBlock(end, ModBlocks.WATER_WHEEL.get());
            var registries = h.getLevel().registryAccess();
            CompoundTag pushed = new CompoundTag();
            pushed.putBoolean("running", true);
            h.getBlockEntity(end).loadWithComponents(pushed, registries);
            status(h, hub, "message.rttc.kinetic.mismatched");
            status(h, shaft, "message.rttc.kinetic.mismatched");
            for (BlockPos part : List.of(hub, shaft, end)) {
                h.assertBlockProperty(part, KineticPart.TURNING, false);
            }
            h.setBlock(end, ModBlocks.GEARBOXES.get(KineticMaterial.WOOD).get()); // the wheel is gone, so it turns again
            KineticNetwork network = KineticNetworks.at(h.getLevel(), h.absolutePos(shaft));
            h.assertTrue(network.speed() == WindmillBlockEntity.SPEED && network.supply() == mill.supply(), "should turn at 2 rad/s, got " + network.speed());
            h.setBlock(end, Blocks.AIR);

            WindmillBlockEntity loaded = new WindmillBlockEntity(mill.getBlockPos(), mill.getBlockState());
            loaded.loadWithComponents(mill.saveWithoutMetadata(registries), registries);
            h.assertTrue(loaded.supply() == mill.supply(), "should still have its power after loading");
            h.setBlock(shaft, Blocks.AIR);
            h.setBlock(hub, Blocks.AIR);
            h.succeed();
        });
    }

    /** What a water wheel takes the whole time for, a windmill does in half of it. */
    @GameTest(template = EMPTY, batch = "windmillAndSaw")
    public static void windmillWorksTwiceAsFast(GameTestHelper h) {
        BlockPos hub = new BlockPos(4, Wind.BEST_HEIGHT - h.absolutePos(BlockPos.ZERO).getY(), 4), saw = hub.east();
        WindmillBlockEntity mill = windmill(h, hub, Direction.Axis.X);
        h.setBlock(saw, ModBlocks.SAW.get().defaultBlockState().setValue(ProcessorBlock.FACING, Direction.EAST));
        h.assertTrue(mill.check(h.getLevel()), "everything around should be loaded");
        SawBlockEntity be = h.getBlockEntity(saw);
        be.insert(new ItemStack(Items.OAK_SLAB, 4));
        h.runAfterDelay(SawBlockEntity.TICKS / 2 - 5, () -> h.assertTrue(be.getItem(ProcessorBlockEntity.INPUT).getCount() == 4, "too fast"));
        h.runAfterDelay(SawBlockEntity.TICKS / 2 + 5, () -> {
            h.assertTrue(be.getItem(ProcessorBlockEntity.INPUT).getCount() == 3, "one slab should be done, left " + be.getItem(ProcessorBlockEntity.INPUT));
            h.setBlock(saw, Blocks.AIR);
            h.setBlock(hub, Blocks.AIR);
            h.succeed();
        });
    }

    private static WindmillBlockEntity windmill(GameTestHelper h, BlockPos pos, Direction.Axis axis) {
        h.setBlock(pos, ModBlocks.WINDMILL.get().defaultBlockState().setValue(RotorBlock.AXIS, axis));
        return h.getBlockEntity(pos);
    }

    private static void makes(GameTestHelper h, WindmillBlockEntity mill, double space, double neighbours) {
        var level = h.getLevel();
        h.assertTrue(mill.check(level), "everything around should be loaded");
        int expected = Wind.power(1, space, neighbours, Wind.weather(level.isRaining(), level.isThundering()), Wind.gusts(level.getGameTime()));
        h.assertTrue(mill.problem() == null && mill.supply() == expected && expected > 0, "should make " + expected + " Nm, makes " + mill.supply());
    }

    /** The numbers the wiki promises. */
    @GameTest(template = EMPTY)
    public static void windKeepsItsPromises(GameTestHelper h) {
        int wood = KineticMaterial.WOOD.limit;
        h.assertTrue(Wind.power(Wind.height(Wind.BEST_HEIGHT), 1, 1, 1, 1) == Wind.BASE, "the best height should give everything");
        h.assertTrue(Wind.height(136) < 0.9 && Wind.height(130) > 0.99 && Wind.height(144) > 0.99, "every 7th level should be better");
        h.assertTrue(Wind.height(47) == 0 && Wind.height(227) == 0 && Wind.height(-60) == 0, "no wind far from the best height");
        h.assertTrue(Wind.power(1, 1, 1, Wind.weather(true, false), 1) <= wood, "rain must not break wooden shafts");
        h.assertTrue(Wind.power(1, 1, 1, Wind.weather(true, true), 0.7) > wood, "a thunderstorm should, whatever the gusts");
        double least = 1, most = 0;
        for (long time = 0; time < 7000; time += 10) {
            least = Math.min(least, Wind.gusts(time));
            most = Math.max(most, Wind.gusts(time));
        }
        h.assertTrue(Math.abs(least - 0.7) < 0.001 && Math.abs(most - 1) < 0.001, "gusts go from 70% to 100%, not " + least + " to " + most);
        h.assertTrue(Wind.power(1, 1, 1, 1, least) >= MillstoneBlockEntity.POWER, "the best windmill should always turn a millstone");
        h.succeed();
    }

    /** No gusts on windswept hills. */
    @GameTest(template = "empty")
    public static void windIsSteadyOnTheRidges(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos hub = h.absolutePos(new BlockPos(3, 3, 3));
        Holder<Biome> before = level.getBiome(hub);
        h.assertTrue(Wind.gusts(level, hub) == Wind.gusts(level.getGameTime()), "a wave everywhere else");
        FillBiomeCommand.fill(level, hub.offset(-8, -8, -8), hub.offset(8, 8, 8), level.registryAccess().holderOrThrow(Biomes.WINDSWEPT_HILLS));
        h.assertTrue(Wind.gusts(level, hub) == 1, "steady here");
        FillBiomeCommand.fill(level, hub.offset(-8, -8, -8), hub.offset(8, 8, 8), before);
        h.succeed();
    }

    private static BlockPos at(int x) {
        return new BlockPos(x, Y, Z);
    }

    /** Wheels side by side from x = 0, with water falling past one side of them into a walled basin. */
    private static void wheels(GameTestHelper h, int count) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                h.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                if (x == 7 || z == 0 || z == 7) {
                    h.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
                }
            }
        }
        for (int x = 0; x < count; x++) {
            h.setBlock(at(x), ModBlocks.WATER_WHEEL.get());
            h.setBlock(new BlockPos(x, 5, Z), Blocks.STONE); // or it would also run over the axle and down the other side
            h.setBlock(new BlockPos(x, 5, Z + 2), Blocks.STONE);
            h.setBlock(new BlockPos(x + 1, 5, Z + 1), Blocks.STONE);
            h.setBlock(new BlockPos(x, 5, Z + 1), Blocks.WATER);
        }
    }

    private static void shaft(GameTestHelper h, int x, KineticMaterial material) {
        h.setBlock(at(x), ModBlocks.SHAFTS.get(material).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
    }

    /** With its output towards higher x. */
    private static SawBlockEntity saw(GameTestHelper h, int x) {
        h.setBlock(at(x), ModBlocks.SAW.get().defaultBlockState().setValue(ProcessorBlock.FACING, Direction.EAST));
        return h.getBlockEntity(at(x));
    }

    private static KineticNetwork network(GameTestHelper h, int x) {
        KineticNetwork network = KineticNetworks.at(h.getLevel(), h.absolutePos(at(x)));
        h.assertTrue(network != null, "no network at x = " + x);
        network.update();
        return network;
    }

    private static void turning(GameTestHelper h, int x, boolean turning) {
        h.assertBlockProperty(at(x), KineticPart.TURNING, turning);
    }

    /** What right-clicking it says. */
    private static void status(GameTestHelper h, BlockPos pos, String key) {
        String found = ((TranslatableContents) KineticStatus.describe(h.getLevel(), h.absolutePos(pos)).getContents()).getKey();
        h.assertTrue(found.equals(key), "status should be " + key + ", is " + found);
    }

    private static void problem(GameTestHelper h, BlockPos pos, String key) {
        var problem = ((KineticMachine) h.getBlockEntity(pos)).problem();
        String found = problem == null ? null : ((TranslatableContents) problem.getContents()).getKey();
        h.assertTrue(Objects.equals(found, key), "problem should be " + key + ", is " + found);
    }
}
