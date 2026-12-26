package io.github.nishiki001.rttc.content.elevator;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** High above the other tests, both ends next to each other in one world. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SpaceElevatorTests {
    private static final BlockPos TOWER = new BlockPos(3, 40, 1), DOCK = TOWER.east(11), TOWER_MIDDLE = TOWER.south(5), DOCK_MIDDLE = DOCK.south(3);

    private SpaceElevatorTests() {}

    private static IItemHandler items(GameTestHelper h, BlockPos pos) {
        return h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(pos), null);
    }

    private static int count(IItemHandler items) {
        int count = 0;
        for (int slot = 0; slot < items.getSlots(); slot++) {
            count += items.getStackInSlot(slot).getCount();
        }
        return count;
    }

    private static void clear(GameTestHelper h) {
        BlockPos.betweenClosed(TOWER_MIDDLE.offset(-6, -1, -6), TOWER_MIDDLE.offset(5, 25, 6)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        BlockPos.betweenClosed(DOCK_MIDDLE.offset(-4, -1, -4), DOCK_MIDDLE.offset(4, 6, 4)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
    }

    /** Up and down, for its price, and only while the sky is free and there is power. */
    @GameTest(template = "empty", batch = "elevator", timeoutTicks = 900)
    public static void elevatorCarriesLoadsBothWays(GameTestHelper h) {
        ElectricTests.build(h, TOWER, ModBlocks.SPACE_ELEVATOR.get());
        ElectricTests.build(h, DOCK, ModBlocks.ORBITAL_DOCK.get());
        SpaceElevatorBlockEntity tower = h.getBlockEntity(TOWER);
        OrbitalDockBlockEntity dock = h.getBlockEntity(DOCK);
        tower.setTarget(GlobalPos.of(h.getLevel().dimension(), dock.getBlockPos()));
        dock.setTarget(GlobalPos.of(h.getLevel().dimension(), tower.getBlockPos()));
        IItemHandler in = items(h, TOWER_MIDDLE.east(5)), out = items(h, TOWER_MIDDLE.west(5));
        h.assertTrue(in.insertItem(0, new ItemStack(Items.IRON_INGOT, 40), false).isEmpty() && in.extractItem(0, 64, false).isEmpty(), "in at the left, and it stays there");
        h.assertTrue(out.insertItem(0, new ItemStack(Items.IRON_INGOT), false).getCount() == 1, "nothing goes in at the right");
        items(h, DOCK_MIDDLE.east(3)).insertItem(3, new ItemStack(Items.DIAMOND, 7), false);
        h.setBlock(DOCK_MIDDLE.west(3).above(), Blocks.CHEST);
        ElectricTests.carry(h, DOCK_MIDDLE.west(3), DOCK_MIDDLE.west(3).above());
        tower.energy.set(tower.energy.capacity());
        h.startSequence().thenIdle(60).thenExecute(() -> {
            h.assertTrue(!h.getBlockState(TOWER).getValue(SkyStationBlock.LIT) && tower.energy.energy() == tower.energy.capacity(), "closed until somebody wants it open");
            tower.openOrClose();
        }).thenWaitUntil(() -> h.assertTrue(h.getBlockState(TOWER).getValue(SkyStationBlock.LIT) && h.getBlockState(DOCK).getValue(SkyStationBlock.LIT), "both ends should be open: "
                + tower.describe().getString() + ", " + dock.describe().getString())).thenExecute(() -> {
            double left = tower.energy.capacity() - tower.energy.energy();
            h.assertTrue(left >= SpaceElevatorBlockEntity.OPEN && left <= SpaceElevatorBlockEntity.OPEN + 3 * SpaceElevatorBlockEntity.HOLD, "it takes 40 MJ to open, not " + left);
        }).thenWaitUntil(() -> {
            tower.energy.set(tower.energy.capacity());
            h.assertTrue(count(items(h, DOCK_MIDDLE.west(3).above())) == 40 && count(out) == 7, "iron up into a chest, diamonds down");
        }).thenExecute(() -> {
            SkyLanes lanes = SkyLanes.of(h.getLevel().getServer());
            lanes.lane(dock.target()).up.setStackInSlot(8, new ItemStack(Items.EMERALD, 5));
            SkyLanes again = SkyLanes.load(lanes.save(new CompoundTag(), h.getLevel().registryAccess()), h.getLevel().registryAccess());
            h.assertTrue(again.lane(dock.target()).up.getStackInSlot(8).getCount() == 5, "what is on the way is saved");
            h.setBlock(DOCK_MIDDLE.above(20), Blocks.STONE);
        }).thenWaitUntil(() -> h.assertTrue(!h.getBlockState(DOCK).getValue(SkyStationBlock.LIT) && h.getBlockState(TOWER).getValue(SkyStationBlock.LIT), "a stone above the dock shuts that"))
                .thenExecute(() -> {
            h.setBlock(DOCK_MIDDLE.above(20), Blocks.AIR);
            tower.energy.set(0);
        }).thenWaitUntil(() -> h.assertTrue(!h.getBlockState(TOWER).getValue(SkyStationBlock.LIT) && !h.getBlockState(DOCK).getValue(SkyStationBlock.LIT), "without power it all goes out")).thenExecute(() -> {
            GlobalPos home = dock.target();
            h.setBlock(TOWER, Blocks.AIR);
            h.assertTrue(SkyLanes.of(h.getLevel().getServer()).existing(home) == null, "the lanes go with the tower");
            clear(h);
        }).thenSucceed();
    }

    private static double fromMiddle(GameTestHelper h, ServerPlayer player, BlockPos middle) {
        return player.position().distanceTo(Vec3.atBottomCenterOf(h.absolutePos(middle.above())));
    }

    private static void enter(GameTestHelper h, ServerPlayer player, BlockPos middle) {
        Vec3 in = Vec3.atBottomCenterOf(h.absolutePos(middle.above()));
        player.teleportTo(in.x, in.y, in.z);
    }

    /** Up and down again, for the price of a load, and only if they can arrive. They come out beside the tunnel and stay there. */
    @GameTest(template = "empty", batch = "elevator_people", timeoutTicks = 1200)
    public static void elevatorCarriesPeople(GameTestHelper h) {
        ElectricTests.build(h, TOWER, ModBlocks.SPACE_ELEVATOR.get());
        ElectricTests.build(h, DOCK, ModBlocks.ORBITAL_DOCK.get());
        SpaceElevatorBlockEntity tower = h.getBlockEntity(TOWER);
        OrbitalDockBlockEntity dock = h.getBlockEntity(DOCK);
        tower.setTarget(GlobalPos.of(h.getLevel().dimension(), dock.getBlockPos()));
        dock.setTarget(GlobalPos.of(h.getLevel().dimension(), tower.getBlockPos()));
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        enter(h, player, TOWER_MIDDLE);
        double[] before = new double[1];
        h.startSequence().thenIdle(100).thenExecute(() -> {
            h.assertTrue(fromMiddle(h, player, TOWER_MIDDLE) < 0.1, "nothing happens while it is closed");
            h.setBlock(DOCK_MIDDLE.above(20), Blocks.STONE);
            tower.energy.set(tower.energy.capacity());
            tower.openOrClose();
        }).thenWaitUntil(() -> h.assertTrue(h.getBlockState(TOWER).getValue(SkyStationBlock.LIT), "should open")).thenIdle(100).thenExecute(() -> {
            h.assertTrue(fromMiddle(h, player, TOWER_MIDDLE) < 0.1, "not to a dock with a stone above it");
            h.setBlock(DOCK_MIDDLE.above(20), Blocks.AIR);
            tower.energy.set(tower.energy.capacity());
            before[0] = tower.energy.energy();
        }).thenWaitUntil(() -> h.assertTrue(fromMiddle(h, player, DOCK_MIDDLE) < 4, "should arrive at the dock")).thenExecute(() -> {
            double paid = before[0] - tower.energy.energy();
            h.assertTrue(paid >= SpaceElevatorBlockEntity.CARRY && paid <= SpaceElevatorBlockEntity.CARRY + 6 * SpaceElevatorBlockEntity.HOLD, "paid " + paid);
            h.assertTrue(fromMiddle(h, player, DOCK_MIDDLE) > 1.5 && !player.hasEffect(MobEffects.LEVITATION), "beside the tunnel, on their feet");
            tower.energy.set(tower.energy.capacity());
        }).thenIdle(100).thenExecute(() -> {
            h.assertTrue(fromMiddle(h, player, DOCK_MIDDLE) < 4, "and stay there");
            tower.energy.set(tower.energy.capacity());
            enter(h, player, DOCK_MIDDLE);
        }).thenWaitUntil(() -> h.assertTrue(fromMiddle(h, player, TOWER_MIDDLE) < 6, "should come home")).thenExecute(() -> {
            h.assertTrue(fromMiddle(h, player, TOWER_MIDDLE) > 1.5, "beside the tunnel");
            h.getLevel().getServer().getPlayerList().remove(player);
            clear(h);
        }).thenSucceed();
    }

    /** A dock over 1000 blocks away, across chunk borders, where nobody has been for a while. */
    @GameTest(template = "empty", batch = "elevator_far", timeoutTicks = 1500)
    public static void elevatorGoesToADockThatIsNotLoaded(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos near = h.absolutePos(TOWER), far = new BlockPos((near.getX() >> 4 << 4) + 1024, near.getY(), (near.getZ() >> 4 << 4) + 13), at = far.subtract(h.absolutePos(BlockPos.ZERO));
        ElectricTests.build(h, TOWER, ModBlocks.SPACE_ELEVATOR.get());
        ElectricTests.build(h, at, ModBlocks.ORBITAL_DOCK.get());
        SpaceElevatorBlockEntity tower = h.getBlockEntity(TOWER);
        OrbitalDockBlockEntity dock = h.getBlockEntity(at);
        tower.setTarget(GlobalPos.of(level.dimension(), far));
        dock.setTarget(GlobalPos.of(level.dimension(), near));
        tower.energy.set(tower.energy.capacity());
        tower.openOrClose();
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        h.startSequence().thenWaitUntil(() -> {
            for (BlockPos corner : new BlockPos[] {far.west(3), far.east(3), far.offset(-3, 0, 6), far.offset(3, 0, 6)}) {
                h.assertFalse(level.hasChunk(corner.getX() >> 4, corner.getZ() >> 4), "nobody holds these chunks");
            }
            h.assertBlockProperty(TOWER, SkyStationBlock.LIT, true);
        }).thenExecute(() -> {
            tower.energy.set(tower.energy.capacity());
            enter(h, player, TOWER_MIDDLE);
        }).thenWaitUntil(() -> h.assertTrue(fromMiddle(h, player, at.south(3)) < 4, "should arrive at the far dock")).thenExecute(() -> {
            level.getServer().getPlayerList().remove(player);
            clear(h);
        }).thenSucceed();
    }

    /** A megawatt of what home can spare arrives, a fifth is lost on the way, and only a dock with a terminal asks for it. */
    @GameTest(template = "empty", batch = "elevator_power", timeoutTicks = 900)
    public static void elevatorBringsPower(GameTestHelper h) {
        ElectricTests.build(h, TOWER, ModBlocks.SPACE_ELEVATOR.get());
        ElectricTests.build(h, DOCK, ModBlocks.ORBITAL_DOCK.get());
        SpaceElevatorBlockEntity tower = h.getBlockEntity(TOWER);
        OrbitalDockBlockEntity dock = h.getBlockEntity(DOCK);
        tower.setTarget(GlobalPos.of(h.getLevel().dimension(), dock.getBlockPos()));
        dock.setTarget(GlobalPos.of(h.getLevel().dimension(), tower.getBlockPos()));
        BlockPos plug = DOCK.west();
        tower.energy.set(tower.energy.capacity());
        tower.openOrClose();
        double[] home = new double[1], sold = new double[1];
        boolean[] selling = new boolean[1];
        h.onEachTick(() -> {
            if (selling[0] && h.getBlockEntity(plug) instanceof EnergyHatchBlockEntity terminal) {
                double joules = terminal.superPort().available();
                terminal.superPort().take(joules);
                sold[0] += joules;
            }
        });
        h.startSequence().thenWaitUntil(() -> h.assertTrue(h.getBlockState(DOCK).getValue(SkyStationBlock.LIT), "should open")).thenIdle(60).thenExecute(() -> {
            h.assertTrue(dock.energy.energy() == 0, "nobody has asked for power");
            h.setBlock(plug, ModBlocks.ENERGY_HATCH.get());
            tower.energy.set(tower.energy.capacity());
        }).thenWaitUntil(() -> h.assertTrue(dock.energy.energy() == dock.energy.capacity(), "should fill up, has " + dock.energy.energy())).thenIdle(40).thenExecute(() -> {
            tower.energy.set(tower.energy.capacity());
            home[0] = tower.energy.energy();
            selling[0] = true;
        }).thenIdle(200).thenExecute(() -> {
            selling[0] = false;
            h.assertTrue(Math.abs(sold[0] - 10 * SpaceElevatorBlockEntity.BEAM) < 1, "a megawatt for ten seconds, not " + sold[0]);
        }).thenIdle(100).thenExecute(() -> {
            h.assertTrue(dock.energy.energy() == dock.energy.capacity(), "full again");
            double paid = home[0] - tower.energy.energy(), price = sold[0] / SpaceElevatorBlockEntity.ARRIVES + 15 * SpaceElevatorBlockEntity.HOLD;
            h.assertTrue(Math.abs(paid - price) <= SpaceElevatorBlockEntity.HOLD, "home should pay " + price + ", not " + paid);
            tower.energy.set(SpaceElevatorBlockEntity.HOLD + SpaceElevatorBlockEntity.CARRY);
            dock.energy.set(0);
        }).thenIdle(60).thenExecute(() -> {
            h.assertTrue(dock.energy.energy() == 0 && h.getBlockState(TOWER).getValue(SkyStationBlock.LIT), "the tunnel comes first, but " + dock.energy.energy() + " arrived");
            clear(h);
        }).thenSucceed();
    }

    /** The tower belongs on the ground, so the two can't be linked here. */
    @GameTest(template = "empty")
    public static void dockBelongsOnAnotherPlanet(GameTestHelper h) {
        BlockPos a = new BlockPos(2, 1, 2), b = a.east(2), c = b.east(2);
        h.setBlock(a, ModBlocks.SPACE_ELEVATOR.get());
        h.setBlock(b, ModBlocks.ORBITAL_DOCK.get());
        h.setBlock(c, ModBlocks.WARP_GATE.get());
        SpaceElevatorBlockEntity tower = h.getBlockEntity(a);
        OrbitalDockBlockEntity dock = h.getBlockEntity(b);
        h.assertTrue(tower.fits(dock) && !dock.fits(tower), "only the tower is where it should be");
        h.assertTrue(!tower.fits(h.getBlockEntity(c)), "a gate is something else");
        h.succeed();
    }
}
