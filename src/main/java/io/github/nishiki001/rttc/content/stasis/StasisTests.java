package io.github.nishiki001.rttc.content.stasis;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class StasisTests {
    private static final BlockPos AT = new BlockPos(2, 2, 2), THERE = new BlockPos(5, 2, 5);

    private static Component capture(GameTestHelper h, Player player, LivingEntity target, ItemStack capsule) {
        return StasisCapsuleItem.capture(h.getLevel(), player, target, capsule);
    }

    private static boolean release(GameTestHelper h, BlockPos at, ItemStack capsule) {
        return StasisCapsuleItem.release(h.getLevel(), Vec3.atBottomCenterOf(h.absolutePos(at)), 0, capsule);
    }

    /** The click doesn't open its trades. It comes out with the same trades, and its workplace is free for others. */
    @GameTest(template = "empty")
    public static void villagerKeepsItsTrades(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        BlockPos table = h.absolutePos(new BlockPos(4, 1, 2));
        level.setBlockAndUpdate(table, Blocks.LECTERN.defaultBlockState());
        Villager villager = h.spawnWithNoFreeWill(EntityType.VILLAGER, AT);
        villager.setVillagerData(new VillagerData(VillagerType.PLAINS, VillagerProfession.LIBRARIAN, 3));
        villager.setVillagerXp(100);
        villager.setCustomName(Component.literal("Anna"));
        int offers = villager.getOffers().size();
        PoiManager places = level.getPoiManager();
        places.take(poi -> poi.is(PoiTypes.LIBRARIAN), (poi, pos) -> pos.equals(table), table, 1);
        villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), table));
        h.assertTrue(places.getFreeTickets(table) == 0, "taken");
        ItemStack capsule = ModItems.STASIS_CAPSULE.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, capsule);
        player.interactOn(villager, InteractionHand.MAIN_HAND);
        h.assertTrue(villager.isRemoved() && StasisCapsuleItem.isFull(player.getMainHandItem()) && !villager.isTrading(), "in the capsule");
        h.assertTrue(places.getFreeTickets(table) == 1, "free again");
        ItemStack copy = player.getMainHandItem().copy();
        h.assertTrue(release(h, THERE, player.getMainHandItem()) && !StasisCapsuleItem.isFull(player.getMainHandItem()), "out again");
        h.assertTrue(release(h, AT, copy), "a copy is somebody else");
        h.runAfterDelay(2, () -> {
            var out = h.getEntities(EntityType.VILLAGER);
            h.assertTrue(out.size() == 2, "both: " + out.size());
            out.forEach(v -> h.assertTrue(v.getOffers().size() == offers && v.getVillagerData().getLevel() == 3 && v.getName().getString().equals("Anna"), "the same trades and name"));
            player.discard();
            h.getLevel().getServer().getPlayerList().remove(player);
            h.succeed();
        });
    }

    /** No players, no bosses, nobody else's pets, and monsters only when they are weak. Never into a wall. */
    @GameTest(template = "empty")
    public static void capsuleRefuses(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel(), other = h.makeMockServerPlayerInLevel();
        ItemStack capsule = ModItems.STASIS_CAPSULE.toStack();
        h.assertTrue(capture(h, player, other, capsule) != null, "a player");
        WitherBoss wither = EntityType.WITHER.create(h.getLevel());
        h.assertTrue(capture(h, player, wither, capsule) != null, "a boss");
        Wolf wolf = h.spawnWithNoFreeWill(EntityType.WOLF, AT);
        wolf.setTame(true, false);
        wolf.setOwnerUUID(UUID.randomUUID());
        h.assertTrue(capture(h, player, wolf, capsule) != null && !wolf.isRemoved(), "another player's dog");
        Zombie zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, THERE);
        h.assertTrue(capture(h, player, zombie, capsule) != null, "a strong zombie");
        zombie.setHealth(5);
        h.assertTrue(capture(h, player, zombie, capsule) == null && zombie.isRemoved(), "a weak one");
        wolf.setOwnerUUID(player.getUUID());
        player.setItemInHand(InteractionHand.MAIN_HAND, capsule);
        player.interactOn(wolf, InteractionHand.MAIN_HAND);
        h.assertFalse(wolf.isRemoved(), "only one fits");
        h.setBlock(THERE, Blocks.STONE);
        h.setBlock(THERE.above(), Blocks.STONE);
        h.assertTrue(!release(h, THERE, capsule) && StasisCapsuleItem.isFull(capsule), "not into a wall");
        h.assertFalse(capsule.canFitInsideContainerItems(), "not into a shulker box");
        player.discard();
        other.discard();
        h.getLevel().getServer().getPlayerList().remove(player);
        h.getLevel().getServer().getPlayerList().remove(other);
        h.succeed();
    }
}
