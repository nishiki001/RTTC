package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.content.field.ProjectorBlockEntity;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MischiefTests {
    private static final String EMPTY = "empty";
    private static final int HIGH = 200;

    private MischiefTests() {}

    /** Sticks to the wall it hits, and what it breaks can be picked up. */
    @GameTest(template = EMPTY, batch = "dynamite", timeoutTicks = 140)
    public static void dynamiteSticksAndMines(GameTestHelper h) {
        BlockPos.betweenClosed(1, 1, 5, 6, 5, 6).forEach(pos -> h.setBlock(pos, Blocks.DIRT));
        Dynamite dynamite = new Dynamite(h.getLevel(), h.absoluteVec(new Vec3(3.5, 3, 2)), new Vec3(0, 0.1, 0.9), true, null);
        h.getLevel().addFreshEntity(dynamite);
        h.runAfterDelay(30, () -> h.assertTrue(dynamite.getZ() > h.absolutePos(new BlockPos(0, 0, 4)).getZ() + 0.8 && dynamite.getDeltaMovement().equals(Vec3.ZERO), "should stick to the wall"));
        h.runAfterDelay(Dynamite.FUSE + 5, () -> {
            h.assertBlockPresent(Blocks.AIR, new BlockPos(3, 3, 5));
            h.assertItemEntityPresent(Items.DIRT, new BlockPos(3, 3, 5), 8);
            h.killAllEntities();
            h.succeed();
        });
    }

    /** Redstone lights it, and shears put it out again. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void shearsDisarm(GameTestHelper h) {
        BlockPos nuke = new BlockPos(3, 1, 3);
        h.setBlock(nuke.below(), Blocks.STONE);
        h.setBlock(nuke, ModBlocks.NUKE.get());
        h.assertBlockPresent(ModBlocks.NUKE.get(), nuke);
        h.setBlock(nuke.east(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(20, () -> {
            PrimedCharge charge = h.getEntities(ModEntities.PRIMED_CHARGE.get()).getFirst();
            h.assertTrue(charge.getFuse() > 300 && charge.getBlockState().is(ModBlocks.NUKE), "should count down");
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
            charge.interact(player, InteractionHand.MAIN_HAND);
            h.assertTrue(charge.isRemoved(), "should be out");
            h.assertItemEntityPresent(ModBlocks.NUKE.get().asItem(), nuke, 3);
            h.succeed();
        });
    }

    /** Stone is no harder than dirt for it, and it lights its neighbours. */
    @GameTest(template = EMPTY, batch = "industrial_tnt", timeoutTicks = 200)
    public static void industrialTntIsStronger(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos middle = h.absolutePos(new BlockPos(3, 0, 3)).atY(HIGH);
        Iterable<BlockPos> area = BlockPos.betweenClosed(middle.offset(-9, -9, -9), middle.offset(9, 9, 9));
        area.forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        level.setBlockAndUpdate(middle, ModBlocks.INDUSTRIAL_TNT.get().defaultBlockState());
        level.setBlockAndUpdate(middle.above(), ModBlocks.INDUSTRIAL_TNT.get().defaultBlockState());
        level.setBlockAndUpdate(middle.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        h.runAfterDelay(130, () -> {
            int gone = 0;
            for (BlockPos pos : area) {
                gone += level.getBlockState(pos).isAir() ? 1 : 0;
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            h.assertTrue(level.getEntitiesOfClass(PrimedCharge.class, new AABB(middle).inflate(12)).isEmpty(), "both should be gone");
            level.getEntities(null, new AABB(middle).inflate(16)).forEach(e -> e.discard());
            h.assertTrue(gone > 350 && gone < 1200, "two of them should dig a big hole in stone, but broke " + gone);
            h.succeed();
        });
    }
    /** In a pool in the rock: industrial TNT does nothing, a sealed charge digs a hole, and the water stays. */
    @GameTest(template = EMPTY, batch = "sealed_charge", timeoutTicks = 300)
    public static void sealedChargeWorksUnderWater(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos middle = h.absolutePos(new BlockPos(3, 0, 3)).atY(HIGH);
        Iterable<BlockPos> area = BlockPos.betweenClosed(middle.offset(-9, -9, -9), middle.offset(9, 9, 9)), pool = BlockPos.betweenClosed(middle.offset(-1, -1, -1), middle.offset(1, 1, 1));
        area.forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        pool.forEach(pos -> level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS));
        BlockPos obsidian = middle.east(2);
        level.setBlockAndUpdate(obsidian, Blocks.OBSIDIAN.defaultBlockState());
        ModBlocks.INDUSTRIAL_TNT.get().light(level, middle, null, 5);
        h.startSequence().thenExecuteAfter(20, () -> {
            h.assertTrue(broken(level, area) == 27 + 1, "TNT does nothing under water");
            ModBlocks.SEALED_CHARGE.get().light(level, middle, null, 5);
        }).thenExecuteAfter(20, () -> {
            int gone = broken(level, area) - 28, water = 0;
            for (BlockPos pos : pool) {
                water += level.getFluidState(pos).isSource() ? 1 : 0;
            }
            boolean holds = level.getBlockState(obsidian).is(Blocks.OBSIDIAN);
            int drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(middle).inflate(12)).stream().mapToInt(item -> item.getItem().getCount()).sum();
            area.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
            level.getEntities(null, new AABB(middle).inflate(16)).forEach(Entity::discard);
            h.assertTrue(gone > 150 && gone < 1200, "should dig a hole, but broke " + gone);
            h.assertTrue(water == 27 && holds && drops == gone, water + " of 27 water left, obsidian " + holds + ", " + drops + " drops of " + gone);
        }).thenSucceed();
    }

    private static int broken(ServerLevel level, Iterable<BlockPos> area) {
        int gone = 0;
        for (BlockPos pos : area) {
            gone += level.getBlockState(pos).is(Blocks.STONE) ? 0 : 1;
        }
        return gone;
    }


    /** A straight shaft through stone and obsidian, down to reinforced stone. What was ore lies at the bottom as ingots. */
    @GameTest(template = EMPTY, batch = "thermite", timeoutTicks = 400)
    public static void thermiteMeltsAShaft(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos top = h.absolutePos(new BlockPos(3, 0, 3)).atY(HIGH);
        Iterable<BlockPos> area = BlockPos.betweenClosed(top.offset(-3, -34, -3), top.offset(3, -1, 3));
        area.forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        layer(level, top.below(3), Blocks.IRON_ORE);
        layer(level, top.below(8), Blocks.OBSIDIAN);
        level.setBlockAndUpdate(top, ModBlocks.THERMITE.get().defaultBlockState());
        level.setBlockAndUpdate(top.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        h.runAfterDelay(ThermiteBlock.FUSE + 20, () -> {
            PrimedCharge charge = level.getEntitiesOfClass(PrimedCharge.class, new AABB(top).inflate(12)).getFirst();
            Player player = h.makeMockPlayer(GameType.SURVIVAL);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SHEARS));
            charge.interact(player, InteractionHand.MAIN_HAND);
            h.assertFalse(charge.isRemoved(), "too late for shears");
        });
        h.runAfterDelay(ThermiteBlock.FUSE + ThermiteBlock.BURNING + 20, () -> {
            int depth = 0;
            while (level.getBlockState(top.below(depth + 1)).isAir()) {
                depth++;
                for (BlockPos pos : BlockPos.betweenClosed(top.offset(-2, -depth, -2), top.offset(2, -depth, 2))) {
                    boolean inside = Math.max(Math.abs(pos.getX() - top.getX()), Math.abs(pos.getZ() - top.getZ())) < 2;
                    h.assertTrue(level.getBlockState(pos).isAir() == inside, "a straight shaft, at " + depth);
                }
            }
            int ingots = level.getEntitiesOfClass(ItemEntity.class, new AABB(top.below(depth)).inflate(2)).stream().filter(e -> e.getItem().is(Items.IRON_INGOT)).mapToInt(e -> e.getItem().getCount()).sum();
            area.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
            level.setBlockAndUpdate(top.east(), Blocks.AIR.defaultBlockState());
            level.getEntities(null, new AABB(top).inflate(40)).stream().filter(e -> e instanceof ItemEntity).forEach(e -> e.discard());
            h.assertTrue(depth >= 22 && depth <= 28 && ingots == 9, "melted " + depth + " blocks and " + ingots + " ingots");
            h.succeed();
        });
    }

    /** Reinforced stone holds, whoever lives below it. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void reinforcedStoneHoldsThermite(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        for (BlockPos pos : BlockPos.betweenClosed(at.offset(-1, -1, -1), at.offset(1, -1, 1))) {
            h.setBlock(pos, ModBlocks.REINFORCED_STONE.get());
        }
        h.setBlock(at, ModBlocks.THERMITE.get());
        h.setBlock(at.east(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(ThermiteBlock.FUSE + ThermiteBlock.BURNING + 10, () -> {
            h.assertBlockPresent(ModBlocks.REINFORCED_STONE.get(), at.below());
            h.assertTrue(h.getEntities(ModEntities.PRIMED_CHARGE.get()).isEmpty(), "burnt out");
            h.succeed();
        });
    }

    private static void layer(ServerLevel level, BlockPos middle, Block block) {
        BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1)).forEach(pos -> level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS));
    }

    /** A small one: round, stopped by obsidian, without items, and water at the rim starts to flow. */
    @GameTest(template = EMPTY, batch = "crater", timeoutTicks = 100)
    public static void craterStopsAtHardBlocks(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int size = 14;
        BlockPos middle = h.absolutePos(new BlockPos(3, 0, 3)).atY(HIGH);
        Iterable<BlockPos> area = BlockPos.betweenClosed(middle.offset(-size, -size, -size), middle.offset(size, size, size));
        area.forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        BlockPos.betweenClosed(middle.offset(4, -5, -5), middle.offset(4, 5, 5)).forEach(pos -> level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_CLIENTS));
        BlockPos chest = middle.west(3), water = middle.above(11);
        level.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        ((ChestBlockEntity) level.getBlockEntity(chest)).setItem(0, new ItemStack(Items.DIAMOND));
        BlockPos.betweenClosed(water, middle.above(7)).forEach(pos -> level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_CLIENTS));
        Crater crater = new Crater(level, null, Vec3.atCenterOf(middle), 15);
        int ticks = 1;
        while (crater.step()) {
            ticks++;
        }
        h.assertTrue(ticks < 30, "should end, took " + ticks);
        for (Direction side : new Direction[] {Direction.WEST, Direction.UP, Direction.NORTH}) {
            h.assertTrue(level.getBlockState(middle.relative(side, 6)).isAir() && !level.getBlockState(middle.relative(side, 11)).isAir(), "should be 7 to 10 wide to the " + side);
        }
        h.assertTrue(level.getBlockState(middle.east(4)).is(Blocks.OBSIDIAN) && level.getBlockState(middle.east(5)).is(Blocks.STONE), "should protect what is behind it");
        AABB box = new AABB(middle).inflate(size + 2);
        h.assertTrue(level.getEntities(null, box).isEmpty(), "should leave no items");
        h.runAfterDelay(25, () -> {
            boolean flows = BlockPos.betweenClosedStream(middle.above(2), middle.above(7)).anyMatch(pos -> !level.getFluidState(pos).isEmpty());
            area.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
            h.assertTrue(flows, "the water should flow in");
            h.succeed();
        });
    }

    /** What a force field protects stays, and the rest goes. */
    @GameTest(template = EMPTY, batch = "crater_field", timeoutTicks = 100)
    public static void craterSparesForceField(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos field = h.absolutePos(new BlockPos(3, 0, 3)).atY(HIGH);
        BlockPos middle = field.east(22);
        level.setBlockAndUpdate(field, ModBlocks.PROJECTOR.get().defaultBlockState());
        ProjectorBlockEntity projector = (ProjectorBlockEntity) level.getBlockEntity(field);
        projector.energy.set(projector.energy.capacity());
        BlockPos inside = middle.west(8), outside = middle.east(8);
        level.setBlockAndUpdate(inside, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(outside, Blocks.STONE.defaultBlockState());
        h.runAfterDelay(5, () -> {
            Crater crater = new Crater(level, null, Vec3.atCenterOf(middle), 15);
            while (crater.step()) {}
            boolean kept = level.getBlockState(inside).is(Blocks.STONE), gone = level.getBlockState(outside).isAir();
            List.of(inside, outside, field).forEach(pos -> level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState()));
            BlockPos.betweenClosed(middle.offset(-16, -16, -16), middle.offset(16, 16, 16)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
            h.assertTrue(kept && gone, "field kept its block: " + kept + ", the other one went: " + gone);
            h.succeed();
        });
    }

    /** Even when the world is closed in the middle of it. */
    @GameTest(template = EMPTY, batch = "nuke", timeoutTicks = 200)
    public static void nukeGoesOnAfterReload(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos middle = h.absolutePos(new BlockPos(3, 0, 3)).atY(HIGH);
        BlockPos near = middle.east(20), far = middle.above(68), beyond = middle.above(100) /* sideways it ends where the loaded chunks do */;
        List.of(near, far, beyond).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        var golem = EntityType.IRON_GOLEM.create(level);
        golem.setNoGravity(true);
        golem.setNoAi(true);
        golem.moveTo(Vec3.atCenterOf(middle.below(100)));
        level.addFreshEntity(golem);
        NukeBlast first = ModEntities.NUKE_BLAST.get().create(level);
        first.setPos(Vec3.atCenterOf(middle));
        for (int i = 0; i < 25; i++) {
            first.tick();
        }
        float health = golem.getHealth();
        boolean halfway = level.getBlockState(near).isAir() && !level.getBlockState(far).isAir();
        NukeBlast second = ModEntities.NUKE_BLAST.get().create(level);
        second.load(first.saveWithoutId(new CompoundTag()));
        for (int i = 0; i < 300 && !second.saveWithoutId(new CompoundTag()).getBoolean("done"); i++) {
            second.tick();
        }
        boolean finished = level.getBlockState(far).isAir() && !level.getBlockState(beyond).isAir(), done = second.saveWithoutId(new CompoundTag()).getBoolean("done");
        float after = golem.getHealth();
        golem.discard();
        List.of(near, far, beyond).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        h.assertTrue(halfway, "should have done half of it");
        h.assertTrue(finished && done, "should do the rest and end");
        h.assertTrue(health < golem.getMaxHealth() && health == after, "should hurt once: " + health + ", " + after);
        h.succeed();
    }

    @GameTest(template = EMPTY, batch = "dispensers", timeoutTicks = 60)
    public static void dispensersLightThem(GameTestHelper h) {
        BlockPos one = new BlockPos(2, 1, 2), two = new BlockPos(5, 1, 2);
        for (BlockPos pos : List.of(one, two)) {
            h.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.SOUTH));
        }
        h.<DispenserBlockEntity>getBlockEntity(one).setItem(0, ModItems.STICKY_DYNAMITE.toStack());
        h.<DispenserBlockEntity>getBlockEntity(two).setItem(0, new ItemStack(ModBlocks.NUKE.get()));
        BlockPos.betweenClosed(1, 1, 5, 6, 3, 5).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        h.setBlock(one.above(), Blocks.REDSTONE_BLOCK);
        h.setBlock(two.above(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(10, () -> {
            var lit = h.getLevel().getEntitiesOfClass(PrimedTnt.class, h.getBounds().inflate(4)); // one may have rolled off
            lit.forEach(Entity::discard);
            h.assertTrue(lit.size() == 2 && lit.stream().anyMatch(e -> e instanceof Dynamite) && lit.stream().anyMatch(e -> e instanceof PrimedCharge), "should light both, but " + lit);
            h.assertTrue(h.<DispenserBlockEntity>getBlockEntity(one).isEmpty(), "should use it up");
            h.succeed();
        });
    }

    /** All in one tick, so that no other test notices the switch. */
    @GameTest(template = EMPTY, batch = "blasts_off")
    public static void blastsCanBeHarmless(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos middle = new BlockPos(3, 2, 3);
        BlockPos.betweenClosed(1, 1, 1, 5, 3, 5).forEach(pos -> h.setBlock(pos, Blocks.DIRT));
        h.setBlock(middle, Blocks.AIR);
        ServerSettings.BLASTS_BREAK_BLOCKS.set(false);
        try {
            Crater crater = new Crater(level, null, Vec3.atCenterOf(h.absolutePos(middle)), 10);
            for (int i = 0; i < 200 && crater.step(); i++) {}
            Explosives.mine(h.spawnItem(Items.STICK, middle), 4);
            burn(level, h.absolutePos(middle));
        } finally {
            ServerSettings.BLASTS_BREAK_BLOCKS.set(true);
        }
        for (Direction side : Direction.values()) {
            h.assertBlockPresent(Blocks.DIRT, middle.relative(side));
        }
        burn(level, h.absolutePos(middle));
        h.assertBlockNotPresent(Blocks.DIRT, middle.below());
        h.succeed();
    }

    /** Thermite that already burns, for a tick. */
    private static void burn(ServerLevel level, BlockPos pos) {
        ThermiteBlock block = ModBlocks.THERMITE.get();
        PrimedCharge charge = block.charge(level, pos, null);
        charge.setFuse(ThermiteBlock.BURNING);
        charge.setOnGround(true);
        block.countDown(level, charge);
    }

    @GameTest(template = EMPTY, batch = "thermite_field")
    public static void forceFieldHoldsThermite(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos edge = new BlockPos(3, 2, 3), projector = h.absolutePos(edge).below(ForceFields.RADIUS / 2);
        h.setBlock(edge.below(), Blocks.DIRT);
        level.getData(ModAttachments.FORCE_FIELDS).add(projector);
        try {
            burn(level, h.absolutePos(edge));
            h.assertBlockPresent(Blocks.DIRT, edge.below());
        } finally {
            level.getData(ModAttachments.FORCE_FIELDS).remove(projector);
        }
        burn(level, h.absolutePos(edge));
        h.assertBlockNotPresent(Blocks.DIRT, edge.below());
        h.succeed();
    }
}
