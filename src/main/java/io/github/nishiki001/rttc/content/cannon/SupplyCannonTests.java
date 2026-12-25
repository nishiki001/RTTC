package io.github.nishiki001.rttc.content.cannon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.machine.PanelMenu;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

/** High above the other tests, because it needs the sky. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class SupplyCannonTests {
    private static final BlockPos AT = new BlockPos(3, 40, 1), MIDDLE = AT.south(SupplyCannonBlock.RADIUS), GROUND = AT.offset(8, 0, 2), FLARE = GROUND.above();

    private SupplyCannonTests() {}

    private static void light(GameTestHelper h, Player player, BlockPos ground) {
        BlockPos pos = h.absolutePos(ground);
        ItemStack stack = player.getMainHandItem();
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
        if (!stack.getItem().onItemUseFirst(stack, context).consumesAction()) {
            stack.useOn(context);
        }
    }

    private static void refuses(GameTestHelper h, Player player, String why) {
        int before = player.getMainHandItem().getCount();
        light(h, player, GROUND);
        h.assertBlockPresent(Blocks.AIR, FLARE);
        h.assertTrue(player.getMainHandItem().getCount() == before, "keeps the flare: " + why);
    }

    /** Whatever is missing, the flare stays in the hand and the load in the cannon. Then all of it arrives, for one full charge. */
    @GameTest(template = "empty", batch = "supply_cannon", timeoutTicks = 600)
    public static void cannonShootsToTheFlare(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.SUPPLY_CANNON.get());
        BlockPos hatch = MIDDLE.west(2);
        h.setBlock(AT.east(), ModBlocks.BANK_TERMINAL.get());
        h.setBlock(hatch, ModBlocks.ITEM_HATCH.get());
        h.setBlock(GROUND, Blocks.STONE);
        SupplyCannonBlockEntity cannon = h.getBlockEntity(AT);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.SUPPLY_FLARE.get(), 3));
        h.startSequence().thenWaitUntil(() -> h.assertTrue(cannon.terminalStore() != null, "should be whole")).thenExecute(() -> {
            refuses(h, player, "it knows no cannon");
            light(h, player, AT);
            refuses(h, player, "nothing in it");
            IItemHandler in = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(hatch), null);
            h.assertTrue(in != null && in.insertItem(0, new ItemStack(Items.IRON_INGOT, 40), false).isEmpty() && in.extractItem(0, 64, false).isEmpty(), "pipes only bring something");
            cannon.items.setStackInSlot(8, new ItemStack(Items.DIAMOND, 7));
            cannon.energy.set(SupplyCannonBlockEntity.SHOT - 1);
            refuses(h, player, "not full yet");
            cannon.energy.set(SupplyCannonBlockEntity.SHOT);
            h.setBlock(FLARE.above(9), Blocks.STONE);
            refuses(h, player, "a roof above the flare");
            h.setBlock(FLARE.above(9), Blocks.AIR);
            h.setBlock(MIDDLE.above(15), Blocks.STONE);
            refuses(h, player, "a roof above the cannon");
            h.setBlock(MIDDLE.above(15), Blocks.AIR);
            h.setBlock(MIDDLE.offset(1, 5, 0), Blocks.AIR);
            refuses(h, player, "a hole in the barrel");
            h.setBlock(MIDDLE.offset(1, 5, 0), ModBlocks.WINDING.get());
        }).thenWaitUntil(() -> h.assertBlockProperty(AT, SupplyCannonBlock.LIT, true)).thenExecute(() -> {
            light(h, player, GROUND);
            h.assertBlockProperty(FLARE, SupplyPodBlock.LANDED, false);
            h.assertTrue(player.getMainHandItem().getCount() == 2 && cannon.energy.energy() == 0 && cannon.items.getStackInSlot(8).isEmpty(), "one flare, one charge, and the cannon is empty");
        }).thenIdle(SupplyPodBlockEntity.FLIGHT / 2).thenExecute(() -> h.assertBlockProperty(FLARE, SupplyPodBlock.LANDED, false))
                .thenWaitUntil(() -> h.assertBlockProperty(FLARE, SupplyPodBlock.LANDED, true)).thenExecute(() -> {
            IItemHandler out = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(FLARE), null);
            h.assertTrue(out != null && out.getStackInSlot(0).getCount() == 40 && out.extractItem(8, 64, false).getCount() == 7, "all of it arrives");
            h.assertBlockProperty(AT, SupplyCannonBlock.LIT, false);
            h.setBlock(FLARE, Blocks.AIR);
            h.assertItemEntityCountIs(Items.IRON_INGOT, FLARE, 2, 40);
            h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FLARE)).inflate(3)).forEach(Entity::discard);
            BlockPos.betweenClosed(AT.offset(-2, 0, 0), AT.offset(2, SupplyCannonBlock.MUZZLE, 4)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            h.setBlock(GROUND, Blocks.AIR);
        }).thenSucceed();
    }

    /** Without a flare: not on itself, not outside of the world, and then to where nobody is, on top of what stands there. */
    @GameTest(template = "empty", batch = "supply_cannon_place", timeoutTicks = 600)
    public static void cannonShootsToAPlace(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        ElectricTests.build(h, AT, ModBlocks.SUPPLY_CANNON.get());
        SupplyCannonBlockEntity cannon = h.getBlockEntity(AT);
        BlockPos at = h.absolutePos(AT), far = new BlockPos((at.getX() >> 4 << 4) + 1544, 0, (at.getZ() >> 4 << 4) + 8);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(Vec3.atCenterOf(at.north(2)));
        PanelMenu menu = new PanelMenu(1, player.getInventory(), cannon);
        cannon.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 40));
        cannon.energy.set(SupplyCannonBlockEntity.SHOT);
        level.getChunk(far.getX() >> 4, far.getZ() >> 4);
        BlockPos ground = far.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING, far.getX(), far.getZ()));
        level.setBlockAndUpdate(ground, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(ground.above(), Blocks.RAIL.defaultBlockState());
        h.startSequence().thenIdle(2).thenExecute(() -> {
            shoot(player, menu, at.getX(), at.getZ());
            shoot(player, menu, 40_000_000, at.getZ());
            h.assertTrue(cannon.items.getStackInSlot(0).getCount() == 40 && cannon.energy.energy() == SupplyCannonBlockEntity.SHOT, "keeps its load");
        }).thenWaitUntil(() -> h.assertFalse(level.hasChunk(far.getX() >> 4, far.getZ() >> 4), "nobody holds that chunk")).thenExecute(() -> {
            shoot(player, menu, far.getX(), far.getZ());
            h.assertTrue(cannon.items.getStackInSlot(0).isEmpty() && cannon.energy.energy() == 0, "is empty now");
            BlockPos landed = ground.above(2);
            h.assertTrue(level.getBlockState(landed).is(ModBlocks.SUPPLY_POD) && level.getBlockState(landed).getValue(SupplyPodBlock.LANDED), "is there at once, above the rail");
            h.assertTrue(((SupplyPodBlockEntity) level.getBlockEntity(landed)).items.getStackInSlot(0).getCount() == 40, "with all of it");
            h.assertTrue(level.getBlockState(ground.above()).is(Blocks.RAIL), "the rail is still there");
            ((SupplyPodBlockEntity) level.getBlockEntity(landed)).items.setStackInSlot(0, ItemStack.EMPTY);
            for (int y = 2; y >= 0; y--) {
                level.setBlockAndUpdate(ground.above(y), Blocks.AIR.defaultBlockState());
            }
            cannon.items.setStackInSlot(3, new ItemStack(Items.DIAMOND, 7));
            cannon.energy.set(SupplyCannonBlockEntity.SHOT);
            h.setBlock(GROUND, Blocks.STONE);
            shoot(player, menu, h.absolutePos(GROUND).getX(), h.absolutePos(GROUND).getZ());
            h.assertBlockProperty(FLARE, SupplyPodBlock.LANDED, false);
        }).thenWaitUntil(() -> h.assertBlockProperty(FLARE, SupplyPodBlock.LANDED, true)).thenExecute(() -> {
            SupplyPodBlockEntity pod = h.getBlockEntity(FLARE);
            h.assertTrue(pod.items.getStackInSlot(3).getCount() == 7, "and the near one lands");
            pod.items.setStackInSlot(3, ItemStack.EMPTY);
            h.setBlock(FLARE, Blocks.AIR);
            h.setBlock(GROUND, Blocks.AIR);
            BlockPos.betweenClosed(AT.offset(-2, 0, 0), AT.offset(2, SupplyCannonBlock.MUZZLE, 4)).forEach(pos -> h.setBlock(pos, Blocks.AIR));
            player.discard();
            h.getLevel().getServer().getPlayerList().remove(player);
        }).thenSucceed();
    }

    private static void shoot(ServerPlayer player, PanelMenu menu, int x, int z) {
        menu.setNumber(player, 0, x);
        menu.setNumber(player, 1, z);
        menu.clickMenuButton(player, 0);
    }

    /** From over 1000 blocks away, across a chunk border, with nobody near it. */
    @GameTest(template = "empty", batch = "supply_cannon_far", timeoutTicks = 1200)
    public static void cannonHearsAFlareFromFarAway(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos near = h.absolutePos(AT), far = new BlockPos((near.getX() >> 4 << 4) + 1024, near.getY(), (near.getZ() >> 4 << 4) + 13), at = far.subtract(h.absolutePos(BlockPos.ZERO));
        ElectricTests.build(h, at, ModBlocks.SUPPLY_CANNON.get());
        SupplyCannonBlockEntity cannon = h.getBlockEntity(at);
        cannon.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 40));
        cannon.energy.set(SupplyCannonBlockEntity.SHOT);
        h.setBlock(GROUND, Blocks.STONE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack flare = new ItemStack(ModItems.SUPPLY_FLARE.get());
        flare.set(ModDataComponents.LINK, GlobalPos.of(level.dimension(), far));
        player.setItemInHand(InteractionHand.MAIN_HAND, flare);
        h.startSequence().thenWaitUntil(() -> {
            for (BlockPos corner : new BlockPos[] {far.west(2), far.east(2), far.offset(-2, 0, 4), far.offset(2, 0, 4)}) {
                h.assertFalse(level.hasChunk(corner.getX() >> 4, corner.getZ() >> 4), "nobody holds these chunks");
            }
        }).thenExecute(() -> {
            light(h, player, GROUND);
            h.assertBlockProperty(FLARE, SupplyPodBlock.LANDED, false);
        }).thenWaitUntil(() -> h.assertBlockProperty(FLARE, SupplyPodBlock.LANDED, true)).thenExecute(() -> {
            SupplyPodBlockEntity pod = h.getBlockEntity(FLARE);
            SupplyCannonBlockEntity now = h.getBlockEntity(at);
            h.assertTrue(pod.items.getStackInSlot(0).getCount() == 40 && now.items.getStackInSlot(0).isEmpty() && now.energy.energy() == 0, "sent once, and gone from home");
            pod.items.setStackInSlot(0, ItemStack.EMPTY);
            h.setBlock(FLARE, Blocks.AIR);
            h.setBlock(GROUND, Blocks.AIR);
        }).thenSucceed();
    }
}
