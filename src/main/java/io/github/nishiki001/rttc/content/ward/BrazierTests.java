package io.github.nishiki001.rttc.content.ward;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class BrazierTests {
    private static final BlockPos AT = new BlockPos(4, 1, 4);

    /** Asks as the game does before a monster appears. */
    private static boolean mayAppear(GameTestHelper h, BlockPos pos, MobSpawnType how, EntityType<? extends Mob> type) {
        Mob mob = type.create(h.getLevel());
        mob.moveTo(pos, 0, 0);
        return EventHooks.checkSpawnPosition(mob, h.getLevel(), how);
    }

    /** In the dark under a roof as well. Not for spawners and not for animals. A signal puts it out, and breaking it ends it. */
    @GameTest(template = "empty", batch = "brazier")
    public static void brazierKeepsMonstersAway(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos near = h.absolutePos(new BlockPos(6, 1, 6)), far = h.absolutePos(AT).east(SpawnWards.SMOKE.radius + 1);
        h.setBlock(new BlockPos(6, 4, 6), Blocks.STONE);
        h.setBlock(AT, ModBlocks.BRAZIER.get());
        BrazierBlockEntity brazier = h.getBlockEntity(AT);
        brazier.second();
        h.assertFalse(SpawnWards.isSafe(level, near), "no fuel");
        h.assertFalse(brazier.fuel.insertItem(0, new ItemStack(Items.COAL), false).isEmpty(), "coal doesn't smell");
        brazier.fuel.insertItem(0, new ItemStack(ModItems.SULPHUR.get(), 2), false);
        brazier.second();
        h.assertBlockProperty(AT, BrazierBlock.LIT, true);
        h.assertTrue(brazier.fuel.stack().getCount() == 1, "one of them burns");
        h.assertTrue(!mayAppear(h, near, MobSpawnType.NATURAL, EntityType.ZOMBIE) && SpawnWards.isSafe(level, near.below(20)), "no zombie, nor below the ground");
        h.assertTrue(mayAppear(h, near, MobSpawnType.SPAWNER, EntityType.ZOMBIE) == mayAppear(h, far, MobSpawnType.SPAWNER, EntityType.ZOMBIE), "spawners don't care");
        h.assertFalse(SpawnWards.isSafe(level, far), "not that far");
        h.setBlock(AT.north(), Blocks.REDSTONE_BLOCK);
        brazier.second();
        h.assertFalse(SpawnWards.isSafe(level, near), "put out");
        h.setBlock(AT.north(), Blocks.AIR);
        for (int i = 0; i < 2 * BrazierBlockEntity.SECONDS - 1; i++) {
            brazier.second();
        }
        h.assertTrue(SpawnWards.isSafe(level, near) && brazier.fuel.stack().isEmpty(), "burns to the last second");
        brazier.second();
        h.assertFalse(SpawnWards.isSafe(level, near), "burnt down");
        brazier.fuel.insertItem(0, new ItemStack(ModItems.SULPHUR.get()), false);
        brazier.second();
        h.setBlock(AT, Blocks.AIR);
        h.assertFalse(SpawnWards.isSafe(level, near), "gone");
        h.succeed();
    }
}
