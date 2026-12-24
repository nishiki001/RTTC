package io.github.nishiki001.rttc.content.collider;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ColliderTests {
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private ColliderTests() {}

    /** Far from the others: the ring is larger than the place of a test. */
    @GameTest(template = "empty", batch = "collider", timeoutTicks = 400)
    public static void colliderMakesSomethingElse(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(BlockPos.ZERO).offset(0, 0, 10_400).atY(60), glass = at.offset(0, 2, 0);
        ChunkPos.rangeClosed(new ChunkPos(at), 3).forEach(c -> level.setChunkForced(c.x, c.z, true));
        ParticleColliderBlock.PATTERN.forEach(at, Direction.NORTH, (pos, part) -> level.setBlock(pos, part.block() == null ? Blocks.AIR.defaultBlockState() : part.block().get().defaultBlockState(), QUIET));
        level.setBlock(at, ModBlocks.PARTICLE_COLLIDER.get().defaultBlockState().setValue(ParticleColliderBlock.FACING, Direction.NORTH), QUIET);
        level.setBlock(at.east(), ModBlocks.BANK_TERMINAL.get().defaultBlockState(), QUIET);
        ParticleColliderBlockEntity collider = (ParticleColliderBlockEntity) level.getBlockEntity(at);
        h.assertTrue(!collider.accepts(new ItemStack(Items.DIRT)) && collider.accepts(new ItemStack(Items.GOLD_BLOCK)), "only what has a recipe");
        collider.items.setStackInSlot(ParticleColliderBlockEntity.INPUT, new ItemStack(Items.IRON_BLOCK, 2));
        double[] given = new double[1];
        boolean[] feed = {true};
        h.onEachTick(() -> {
            if (feed[0] && collider.terminalStore() != null) { // more than cables can give, to be done sooner
                double joules = collider.energy.wanted();
                collider.energy.add(joules);
                given[0] += joules;
            }
        });
        h.startSequence().thenWaitUntil(() -> h.assertTrue(collider.progress(0) > 0.05F, "speeds up")).thenExecute(() -> {
            h.assertTrue(given[0] < ParticleColliderBlockEntity.ROUND / 4.0, "no faster than its watts allow: " + given[0]);
            level.setBlock(glass, Blocks.AIR.defaultBlockState(), QUIET);
        }).thenWaitUntil(() -> h.assertTrue(!level.getBlockState(at).getValue(ParticleColliderBlock.LIT) && collider.terminalStore() == null, "stops with a hole in the window")).thenExecute(() -> {
            float before = collider.progress(0);
            h.assertTrue(before > 0.05F, "keeps what it has");
            level.setBlock(glass, Blocks.GLASS.defaultBlockState(), QUIET);
            collider.finish(level); // the rest would take a minute
            h.assertTrue(collider.items.getStackInSlot(1).is(ModItems.BLACK_HOLE) && collider.items.getStackInSlot(ParticleColliderBlockEntity.INPUT).getCount() == 1, "one black hole for one block");
            feed[0] = false;
            level.setBlock(at, Blocks.AIR.defaultBlockState(), QUIET);
            ChunkPos.rangeClosed(new ChunkPos(at), 3).forEach(c -> level.setChunkForced(c.x, c.z, false));
        }).thenSucceed();
    }

    /** In a batch of its own, because it reaches farther than the place of a test. */
    @GameTest(template = "empty", batch = "black_hole", timeoutTicks = 300)
    public static void blackHoleCrushesMonsters(GameTestHelper h) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 7, 0, 7)) {
            h.setBlock(pos, Blocks.STONE);
        }
        Husk husk = h.spawnWithNoFreeWill(EntityType.HUSK, new BlockPos(6, 1, 6));
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, new BlockPos(6, 1, 1));
        Vec3 sty = pig.position();
        ItemEntity gold = h.spawnItem(Items.GOLD_INGOT, new Vec3(1.5, 1, 6.5));
        gold.setNoPickUpDelay();
        Vec3 middle = h.absoluteVec(new Vec3(3.5, 3, 3.5));
        BlackHole hole = new BlackHole(h.getLevel(), middle.x, middle.y, middle.z, ModItems.BLACK_HOLE.toStack());
        h.getLevel().addFreshEntity(hole);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(hole.isOpen(), "opens on the ground")).thenWaitUntil(() -> h.assertTrue(!husk.isAlive(), "the husk is crushed"))
                .thenWaitUntil(() -> h.assertEntityNotPresent(ModEntities.BLACK_HOLE.get())).thenExecute(() -> {
                    h.assertTrue(gold.isAlive() && gold.position().distanceTo(hole.position()) < BlackHole.CRUSHES + 1, "the gold lies where it was");
                    h.assertTrue(pig.isAlive() && pig.position().distanceTo(sty) < 0.5 && pig.getHealth() == pig.getMaxHealth(), "the pig noticed nothing");
                }).thenSucceed();
    }
}
