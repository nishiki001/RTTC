package io.github.nishiki001.rttc.content.cover;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.carrier.CarrierMotorBlock;
import io.github.nishiki001.rttc.content.carrier.CarrierMotorBlockEntity;
import io.github.nishiki001.rttc.content.carrier.CarrierRailBlock;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class CoverTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3), NEXT = AT.east();

    private CoverTests() {}

    /** Clicks a side, so far from the middle towards the east. */
    private static boolean use(GameTestHelper h, Player player, ItemStack stack, Direction side, double east) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockPos at = h.absolutePos(AT);
        Vec3 where = Vec3.atCenterOf(at).add(east, 0, 0).relative(side, 0.25);
        return stack.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(where, side, at, false))).consumesAction();
    }

    private static boolean connected(GameTestHelper h) {
        boolean one = PipeShapeBlock.isConnected(h.getBlockState(AT), Direction.EAST), other = PipeShapeBlock.isConnected(h.getBlockState(NEXT), Direction.WEST);
        h.assertTrue(one == other, "both or none");
        return one;
    }

    /** One on the end of an arm cuts the pipe there, and lets nothing in. The wrench takes it off, and it connects again. */
    @GameTest(template = "empty")
    public static void coverClosesASide(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get());
        h.setBlock(NEXT, ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack covers = CoverItem.of(Blocks.STONE).copyWithCount(4);
        h.assertTrue(connected(h) && use(h, player, covers, Direction.UP, 0.4) && connected(h), "one on top changes nothing");
        h.assertTrue(PipeCovers.at(h.getLevel(), h.absolutePos(AT)).equals(Map.of(Direction.UP, Blocks.STONE)) && covers.getCount() == 3, "is on top");
        h.assertTrue(!use(h, player, covers, Direction.UP, 0) && covers.getCount() == 3, "only one on each side");
        player.setShiftKeyDown(true);
        h.assertTrue(use(h, player, covers, Direction.NORTH, 0.4) && !connected(h), "at the end of the arm it cuts the pipe");
        var level = h.getLevel();
        h.assertTrue(level.getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(AT), Direction.EAST) == null
                && level.getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(AT), Direction.WEST) != null, "nothing gets in there, but elsewhere");
        player.setShiftKeyDown(false);
        double top = h.getBlockState(AT).getCollisionShape(level, h.absolutePos(AT), CollisionContext.empty()).max(Direction.Axis.Y);
        h.assertTrue(top == 1, "can be walked on, at " + top);
        ItemStack wrench = new ItemStack(ModItems.WRENCH.get());
        h.assertTrue(use(h, player, wrench, Direction.EAST, 0.25) && connected(h), "connects again");
        h.assertItemEntityCountIs(ModItems.COVER.get(), AT, 2, 1);
        h.succeed();
    }

    /** They divide cables, stay when a better cable takes the place of the old one, and drop with the last. */
    @GameTest(template = "empty")
    public static void coversStayAndDrop(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.COPPER_CABLE.get());
        h.setBlock(NEXT, ModBlocks.COPPER_CABLE.get());
        BlockPos at = h.absolutePos(AT), next = h.absolutePos(NEXT);
        h.assertTrue(ElectricNetworks.at(h.getLevel(), at) == ElectricNetworks.at(h.getLevel(), next), "one network");
        PipeCovers.set(h.getLevel(), at, Direction.EAST, Blocks.BRICKS);
        PipeCovers.set(h.getLevel(), at, Direction.UP, Blocks.GLASS);
        h.assertTrue(!connected(h) && ElectricNetworks.at(h.getLevel(), at) != ElectricNetworks.at(h.getLevel(), next), "two networks");
        h.setBlock(AT, ModBlocks.INSULATED_COPPER_CABLE.get());
        h.assertTrue(PipeCovers.at(h.getLevel(), at).size() == 2 && !connected(h), "stay on the new cable");
        h.setBlock(AT, Blocks.STONE);
        h.assertTrue(PipeCovers.at(h.getLevel(), at).isEmpty(), "gone with it");
        h.assertItemEntityCountIs(ModItems.COVER.get(), AT, 2, 2);
        h.setBlock(AT, Blocks.AIR);
        h.setBlock(AT, ModBlocks.COPPER_CABLE.get());
        h.assertTrue(connected(h), "a new one has none");
        h.succeed();
    }

    /** What a mod took out of the game is lost, but nothing else. */
    @GameTest(template = "empty")
    public static void coversAreSaved(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        PipeCovers covers = new PipeCovers(Map.of(new BlockPos(-5, -60, 7), Map.of(Direction.DOWN, Blocks.OAK_PLANKS, Direction.NORTH, Blocks.STONE), new BlockPos(1, 2, 3), Map.of(Direction.UP, Blocks.DIRT)));
        ListTag tag = PipeCovers.SERIALIZER.write(covers, registries);
        h.assertTrue(PipeCovers.SERIALIZER.read(null, tag, registries).equals(covers), "the same again");
        tag.forEach(entry -> ((CompoundTag) entry).putString("up", "gone:block"));
        PipeCovers read = PipeCovers.SERIALIZER.read(null, tag, registries);
        h.assertTrue(read.all().size() == 1 && read.all().get(new BlockPos(-5, -60, 7)).size() == 2, "only what is still there: " + read);
        h.assertTrue(PipeCovers.SERIALIZER.write(PipeCovers.NONE, registries) == null, "nothing for a chunk without any");
        h.succeed();
    }

    private static ItemStack craft(GameTestHelper h, ItemLike... items) {
        CraftingInput grid = CraftingInput.of(items.length, 1, List.of(items).stream().map(ItemStack::new).toList());
        return h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, h.getLevel()).map(recipe -> recipe.value().assemble(grid, h.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    @GameTest(template = "empty")
    public static void coversAreMadeOfWholeBlocks(GameTestHelper h) {
        for (Block block : List.of(Blocks.STONE, Blocks.GLASS, Blocks.OAK_LOG, ModBlocks.STEEL_BLOCK.get())) {
            ItemStack made = craft(h, ModItems.IRON_PLATE, block);
            h.assertTrue(made.is(ModItems.COVER) && made.getCount() == CoverItem.FROM_ONE && CoverItem.block(made) == block, block + " gives " + made);
        }
        for (ItemLike none : List.of(Blocks.CHEST, Blocks.OAK_STAIRS, Blocks.FURNACE, Items.STICK, Blocks.OAK_LEAVES)) {
            h.assertFalse(craft(h, ModItems.IRON_PLATE, none).is(ModItems.COVER), "not of " + none);
        }
        h.assertFalse(craft(h, ModItems.IRON_PLATE, Blocks.STONE, Blocks.STONE).is(ModItems.COVER), "only one block");
        h.succeed();
    }

    /** A machine on carrier frames keeps them. */
    @GameTest(template = "empty")
    public static void coversComeAlongOnACarrier(GameTestHelper h) {
        BlockPos motor = new BlockPos(2, 3, 3), frame = motor.south(), pipe = frame.south();
        h.setBlock(motor, ModBlocks.CARRIER_MOTOR.get().defaultBlockState().setValue(CarrierMotorBlock.FACING, Direction.EAST));
        h.setBlock(frame, ModBlocks.CARRIER_FRAME.get());
        for (int x = 0; x < 4; x++) {
            h.setBlock(motor.north().east(x), ModBlocks.CARRIER_RAIL.get().defaultBlockState().setValue(CarrierRailBlock.AXIS, Direction.Axis.X));
        }
        h.setBlock(pipe, ModBlocks.FLUID_PIPE.get());
        PipeCovers.set(h.getLevel(), h.absolutePos(pipe), Direction.UP, Blocks.BRICKS);
        CarrierMotorBlockEntity machine = h.getBlockEntity(motor);
        machine.energy.set(machine.energy.capacity());
        h.setBlock(motor.above(), Blocks.REDSTONE_BLOCK);
        h.succeedWhen(() -> {
            h.assertBlockPresent(ModBlocks.FLUID_PIPE.get(), pipe.east());
            h.assertTrue(PipeCovers.at(h.getLevel(), h.absolutePos(pipe.east())).equals(Map.of(Direction.UP, Blocks.BRICKS)), "came along");
            h.assertTrue(PipeCovers.at(h.getLevel(), h.absolutePos(pipe)).isEmpty(), "and not left behind");
            h.assertItemEntityNotPresent(ModItems.COVER.get(), pipe, 3);
        });
    }
}
