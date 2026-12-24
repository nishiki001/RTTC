package io.github.nishiki001.rttc.content.storage;

import net.minecraft.world.phys.Vec3;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CrateTests {
    private static final String EMPTY = "empty";
    private static final BlockPos POS = new BlockPos(3, 2, 3);

    private CrateTests() {}

    private static CrateBlockEntity crate(GameTestHelper h, CrateMaterial material) {
        h.setBlock(POS, ModBlocks.CRATES.get(material).get());
        return h.getBlockEntity(POS);
    }

    @GameTest(template = EMPTY)
    public static void crateHoldsOneKind(GameTestHelper h) {
        CrateBlockEntity crate = crate(h, CrateMaterial.WOOD);
        for (int i = 0; i < CrateMaterial.WOOD.stacks; i++) {
            h.assertTrue(crate.items.insertItem(1, new ItemStack(Items.COBBLESTONE, 64), false).isEmpty(), "full too early");
        }
        h.assertTrue(crate.items.insertItem(0, new ItemStack(Items.COBBLESTONE), false).getCount() == 1 && crate.signal() == 15, "should be full");
        h.assertTrue(crate.items.extractItem(0, 1000, true).getCount() == 64, "a stack at a time");
        crate.items.extractItem(0, 64, false);
        h.assertTrue(crate.items.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1, "only one kind");
        h.assertTrue(crate.items.getStackInSlot(0).getCount() == 64 && crate.content().count() == 31 * 64, "wrong count");
        while (!crate.items.extractItem(0, 64, false).isEmpty()) {}
        h.assertTrue(crate.content().isEmpty() && crate.items.insertItem(0, new ItemStack(Items.ENDER_PEARL, 16), false).isEmpty(), "takes something else when empty");
        h.assertTrue(crate.capacity() == 32 * 16, "pearls stack to 16");
        h.assertFalse(crate(h, CrateMaterial.IRON).items.insertItem(0, new ItemStack(ModBlocks.CRATES.get(CrateMaterial.WOOD).get()), false).isEmpty(), "no crates in crates");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void lockedCrateKeepsItsKind(GameTestHelper h) {
        CrateBlockEntity crate = crate(h, CrateMaterial.WOOD);
        crate.insert(new ItemStack(Items.IRON_INGOT, 3), false);
        crate.nextMode();
        crate.extract(64, false);
        h.assertTrue(crate.insert(new ItemStack(Items.DIRT), true) == 0 && crate.insert(new ItemStack(Items.IRON_INGOT), true) == 1, "only iron");
        var copy = new CrateBlockEntity(crate.getBlockPos(), crate.getBlockState());
        copy.loadWithComponents(crate.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(copy.content().equals(crate.content()) && copy.content().mode() == CrateContent.Mode.LOCKED, "should be saved");
        crate.nextMode();
        crate.nextMode();
        h.assertTrue(crate.content().isEmpty(), "forgets it when unlocked");
        h.succeed();
    }

    /** Only what machines bring, only its own kind, and only when it is full. */
    @GameTest(template = EMPTY)
    public static void crateBurnsWhatIsTooMuch(GameTestHelper h) {
        CrateBlockEntity crate = crate(h, CrateMaterial.WOOD);
        crate.insert(new ItemStack(Items.COBBLESTONE, 40), false);
        crate.nextMode();
        crate.nextMode();
        for (int i = 0; i < CrateMaterial.WOOD.stacks; i++) {
            h.assertTrue(crate.items.insertItem(0, new ItemStack(Items.COBBLESTONE, 64), false).isEmpty(), "should take everything");
        }
        h.assertTrue(crate.content().count() == crate.capacity() && crate.items.insertItem(0, new ItemStack(Items.COBBLESTONE), false).isEmpty(), "should be full, and take more");
        h.assertTrue(crate.insert(new ItemStack(Items.COBBLESTONE), false) == 0, "but nothing from a player");
        h.assertTrue(crate.items.insertItem(0, new ItemStack(Items.DIRT), false).getCount() == 1, "nor anything else");
        crate.items.extractItem(0, 10, false);
        crate.items.insertItem(0, new ItemStack(Items.COBBLESTONE, 4), false);
        h.assertTrue(crate.content().count() == crate.capacity() - 6, "keeps what has room");
        h.succeed();
    }

    /** With what is in it, also as a bigger one. */
    @GameTest(template = EMPTY)
    public static void crateMovesWithItsContent(GameTestHelper h) {
        CrateBlockEntity crate = crate(h, CrateMaterial.WOOD);
        crate.insert(new ItemStack(Items.IRON_INGOT, 50), false);
        crate.insert(new ItemStack(Items.IRON_INGOT, 50), false);
        h.getLevel().destroyBlock(h.absolutePos(POS), true);
        List<ItemEntity> drops = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(POS)).inflate(1));
        h.assertTrue(drops.size() == 1, "should drop only itself");
        ItemStack item = drops.getFirst().getItem();
        ItemStack plate = new ItemStack(ModItems.COPPER_PLATE.get());
        NonNullList<ItemStack> grid = NonNullList.withSize(9, ItemStack.EMPTY);
        for (int i : new int[] {1, 3, 5, 7}) {
            grid.set(i, plate);
        }
        grid.set(4, item);
        CraftingInput input = CraftingInput.of(3, 3, grid);
        ItemStack bigger = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel()).orElseThrow().value().assemble(input, h.getLevel().registryAccess());
        h.assertTrue(bigger.is(ModBlocks.CRATES.get(CrateMaterial.COPPER).asItem()) && bigger.get(ModDataComponents.CRATE.get()).count() == 100, "should still have 100");
        h.succeed();
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void hoppersUseCrates(GameTestHelper h) {
        CrateBlockEntity crate = crate(h, CrateMaterial.WOOD);
        crate.insert(new ItemStack(Items.COBBLESTONE, 64), false);
        crate.insert(new ItemStack(Items.COBBLESTONE, 64), false);
        h.setBlock(POS.above(), Blocks.HOPPER);
        h.setBlock(POS.below(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.ENABLED, true));
        HopperBlockEntity above = h.getBlockEntity(POS.above()), below = h.getBlockEntity(POS.below());
        above.setItem(0, new ItemStack(Items.COBBLESTONE, 3));
        h.runAfterDelay(40, () -> {
            h.assertTrue(above.isEmpty(), "should go in though the first slot shows a full stack");
            h.assertTrue(!below.isEmpty() && crate.content().count() + below.countItem(Items.COBBLESTONE) == 131, "nothing gets lost: " + crate.content().count());
            h.succeed();
        });
    }

    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void leftClickTakesOut(GameTestHelper h) {
        CrateBlockEntity crate = crate(h, CrateMaterial.WOOD);
        crate.insert(new ItemStack(Items.COBBLESTONE, 64), false);
        crate.insert(new ItemStack(Items.COBBLESTONE, 10), false);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos pos = h.absolutePos(POS);
        player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() - 1.5);
        var start = ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK;
        h.assertFalse(CommonHooks.onLeftClickBlock(player, pos, Direction.EAST, start).isCanceled(), "can be broken from the side");
        h.assertTrue(CommonHooks.onLeftClickBlock(player, pos, Direction.NORTH, start).isCanceled() && player.getInventory().countItem(Items.COBBLESTONE) == 64, "should give a stack");
        CommonHooks.onLeftClickBlock(player, pos, Direction.NORTH, start);
        h.assertTrue(crate.content().count() == 10, "holding the button is one click");
        h.runAfterDelay(10, () -> {
            player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() - 20);
            CommonHooks.onLeftClickBlock(player, pos, Direction.NORTH, start);
            h.assertTrue(crate.content().count() == 10, "too far away");
            player.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() - 1.5);
            player.setShiftKeyDown(true);
            CommonHooks.onLeftClickBlock(player, pos, Direction.NORTH, start);
            h.assertTrue(crate.content().count() == 9, "one when sneaking");
            h.succeed();
        });
    }

    /** Into the chest until that is full; the rest stays, and redstone stops it. */
    @GameTest(template = "empty", batch = "collector") // it reaches into the arenas beside it
    public static void collectorPicksUp(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        h.setBlock(pos, ModBlocks.COLLECTOR.get());
        h.setBlock(pos.below(), Blocks.HOPPER);
        CollectorBlockEntity collector = h.getBlockEntity(pos);
        HopperBlockEntity hopper = h.getBlockEntity(pos.below());
        for (int i = 1; i < 5; i++) {
            hopper.setItem(i, new ItemStack(Items.STICK, 64));
        }
        hopper.setItem(0, new ItemStack(Items.COBBLESTONE, 54));
        ItemEntity item = new ItemEntity(h.getLevel(), h.absoluteVec(new Vec3(5.5, 2.5, 5.5)).x, h.absoluteVec(new Vec3(5.5, 2.5, 5.5)).y, h.absoluteVec(new Vec3(5.5, 2.5, 5.5)).z, new ItemStack(Items.COBBLESTONE, 30));
        h.getLevel().addFreshEntity(item);
        collector.collect(h.getLevel());
        h.assertTrue(item.getItem().getCount() == 30, "no power");
        collector.energy.set(CollectorBlockEntity.JOULES);
        collector.collect(h.getLevel());
        h.assertTrue(hopper.getItem(0).getCount() == 64 && item.isAlive() && item.getItem().getCount() == 20, "10 fit in");
        hopper.setItem(0, ItemStack.EMPTY);
        collector.energy.set(CollectorBlockEntity.JOULES);
        collector.collect(h.getLevel());
        h.assertTrue(!item.isAlive() && hopper.getItem(0).getCount() == 20 && collector.energy.energy() == 0, "the rest");
        h.succeed();
    }
}
