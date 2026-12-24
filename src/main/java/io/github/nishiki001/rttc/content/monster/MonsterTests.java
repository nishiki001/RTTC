package io.github.nishiki001.rttc.content.monster;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MonsterTests {
    private static final BlockPos PLACE = new BlockPos(3, 2, 3);

    private MonsterTests() {}

    private static MonsterMachineBlockEntity machine(GameTestHelper h) {
        h.setBlock(PLACE, ModBlocks.MONSTER_MACHINE.get());
        MonsterMachineBlockEntity machine = h.getBlockEntity(PLACE);
        h.assertTrue(!machine.bait.insertItem(0, new ItemStack(Items.DIRT), false).isEmpty(), "dirt is nobody's");
        h.assertTrue(machine.bait.insertItem(0, new ItemStack(Items.ENDER_PEARL, 5), false).isEmpty(), "takes pearls");
        return machine;
    }

    private static void work(GameTestHelper h, MonsterMachineBlockEntity machine, int seconds) {
        for (int i = 0; i < seconds; i++) {
            machine.energy.set(2 * MonsterMachineBlockEntity.WATTS);
            machine.second(h.getLevel());
        }
    }

    private static int monsters(GameTestHelper h) {
        return h.getEntities(EntityType.ENDERMAN, PLACE, 6).size();
    }

    /** A room with a floor. Four out of one item. */
    @GameTest(template = "empty")
    public static void monstersComeOut(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        MonsterMachineBlockEntity machine = machine(h);
        machine.second(h.getLevel());
        work(h, machine, MonsterMachineBlockEntity.SECONDS - 1);
        h.assertTrue(monsters(h) == 0 && machine.bait.getStackInSlot(0).getCount() == 5, "too early");
        for (int i = 0; i < 10 && monsters(h) == 0; i++) {
            work(h, machine, 1); // now and then it finds no place at once
        }
        h.assertTrue(monsters(h) == 1 && machine.bait.getStackInSlot(0).getCount() == 4, "the first, there are " + monsters(h));
        h.setBlock(PLACE.above(), Blocks.REDSTONE_BLOCK);
        work(h, machine, 2 * MonsterMachineBlockEntity.SECONDS);
        h.assertTrue(monsters(h) == 1, "redstone stops it");
        h.setBlock(PLACE.above(), Blocks.AIR);
        work(h, machine, 20 * MonsterMachineBlockEntity.SECONDS);
        h.assertTrue(monsters(h) == MonsterMachineBlockEntity.MOST && machine.bait.getStackInSlot(0).isEmpty(), "16 and no more, there are " + monsters(h));
        h.killAllEntities();
        h.succeed();
    }

    /** Nothing gets lost while there is no floor. */
    @GameTest(template = "empty")
    public static void monstersNeedAFloor(GameTestHelper h) {
        MonsterMachineBlockEntity machine = machine(h);
        BlockPos.betweenClosed(0, 0, 0, 7, 6, 7).forEach(pos -> {
            if (!pos.equals(PLACE)) {
                h.setBlock(pos, Blocks.STONE);
            }
        });
        work(h, machine, 3 * MonsterMachineBlockEntity.SECONDS);
        h.assertTrue(monsters(h) == 0 && machine.bait.getStackInSlot(0).getCount() == 4, "no room, but only one item is in work");
        h.succeed();
    }
}
