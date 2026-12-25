package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.logic.LogicMode;
import io.github.nishiki001.rttc.content.logic.LogicPlateBlock;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlock;
import io.github.nishiki001.rttc.content.nuclear.TurbineRotor;
import io.github.nishiki001.rttc.content.radio.RadioBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BuilderTests {
    private static final String EMPTY = "empty";
    private static final int STILL = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final BlockPos CORNER = new BlockPos(0, 2, 0), BUILDER = new BlockPos(5, 2, 3), CHEST = BUILDER.north();

    private BuilderTests() {}

    /** Uses a blank blueprint on the corner, looking east. Returns what the player has then. */
    public static ItemStack copy(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setYRot(Direction.EAST.toYRot());
        ItemStack blank = new ItemStack(ModItems.BLUEPRINT.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, blank);
        BlockPos at = h.absolutePos(CORNER);
        blank.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        return player.getInventory().items.stream().filter(stack -> stack.has(ModDataComponents.BLUEPRINT)).findFirst().orElse(ItemStack.EMPTY);
    }

    /** For the tests of others. */
    public static void insert(BuilderBlockEntity builder, ItemStack blueprint) {
        builder.insert(blueprint);
    }

    /** A floor, and landmarks around 3 by 3 blocks. */
    public static void site(GameTestHelper h) {
        BlockPos.betweenClosed(0, 1, 0, 7, 1, 7).forEach(pos -> h.setBlock(pos, Blocks.DIRT));
        for (BlockPos mark : new BlockPos[] {CORNER, CORNER.east(4), CORNER.south(4)}) {
            h.setBlock(mark, ModBlocks.LANDMARK.get());
        }
    }

    /** Builds to the south, into x and z from 4 to 6. */
    private static BuilderBlockEntity builder(GameTestHelper h, ItemStack blueprint) {
        h.setBlock(CHEST, Blocks.CHEST);
        h.setBlock(BUILDER, ModBlocks.BUILDER.get().defaultBlockState().setValue(BuilderBlock.FACING, Direction.NORTH));
        BuilderBlockEntity builder = h.getBlockEntity(BUILDER);
        builder.insert(blueprint);
        h.onEachTick(() -> builder.energy.set(builder.energy.capacity()));
        return builder;
    }

    private static ChestBlockEntity chest(GameTestHelper h) {
        return h.getBlockEntity(CHEST);
    }

    /** A quarter turn to the right, with things that need others, come in two halves, cost two, or are worth more than their item. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void builderCopiesBuilding(GameTestHelper h) {
        site(h);
        h.setBlock(new BlockPos(1, 2, 1), Blocks.STONE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
        h.setBlock(new BlockPos(1, 2, 2), Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 4));
        h.setBlock(new BlockPos(1, 2, 3), Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
        var door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
        h.setBlock(new BlockPos(2, 2, 2), door);
        h.setBlock(new BlockPos(2, 3, 2), door.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        h.setBlock(new BlockPos(3, 2, 1), Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
        h.setBlock(new BlockPos(3, 2, 3), Blocks.STONE);
        h.setBlock(new BlockPos(3, 3, 3), Blocks.TORCH);
        h.setBlock(new BlockPos(3, 2, 2), Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
        ItemStack blueprint = copy(h);
        Blueprint content = blueprint.get(ModDataComponents.BLUEPRINT);
        h.assertTrue(content != null && content.width() == 3 && content.height() == 2 && content.depth() == 3 && content.needs().size() == 7 && content.more() == 0, "should be copied, is " + content);
        BuilderBlockEntity builder = builder(h, blueprint);
        int slot = 0;
        for (Item item : List.of(Items.STONE_STAIRS, Items.CANDLE, Items.STONE_SLAB, Items.OAK_DOOR, Items.CAULDRON, Items.STONE, Items.TORCH, Items.TORCH)) {
            chest(h).setItem(slot++, new ItemStack(item));
        }
        ItemStack named = new ItemStack(Items.STONE_SLAB);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Mine"));
        chest(h).setItem(slot, named);
        h.runAfterDelay(120, () -> {
            h.assertFalse(builder.isDone(), "a slab is missing");
            h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 2, 4));
            h.assertTrue(builder.describe().getString().contains("2× Stone Slab"), "should say what is missing, says " + builder.describe().getString());
            chest(h).setItem(20, new ItemStack(Items.STONE_SLAB));
        });
        h.runAfterDelay(121, () -> h.succeedWhen(() -> {
            h.assertTrue(builder.isDone(), "should finish");
            h.assertBlockProperty(new BlockPos(6, 2, 4), StairBlock.FACING, Direction.SOUTH);
            h.assertBlockProperty(new BlockPos(5, 2, 4), CandleBlock.CANDLES, 1);
            h.assertBlockProperty(new BlockPos(4, 2, 4), SlabBlock.TYPE, SlabType.DOUBLE);
            h.assertBlockProperty(new BlockPos(5, 2, 5), DoorBlock.FACING, Direction.SOUTH);
            h.assertBlockProperty(new BlockPos(5, 3, 5), DoorBlock.HALF, DoubleBlockHalf.UPPER);
            h.assertBlockPresent(Blocks.CAULDRON, new BlockPos(6, 2, 6));
            h.assertBlockPresent(Blocks.STONE, new BlockPos(4, 2, 6));
            h.assertBlockPresent(Blocks.TORCH, new BlockPos(4, 3, 6));
            h.assertBlockProperty(new BlockPos(5, 2, 6), WallTorchBlock.FACING, Direction.EAST);
            h.assertTrue(chest(h).getItem(8).getCount() == 1 && chest(h).countItem(Items.STONE_SLAB) == 1 && chest(h).countItem(Items.TORCH) == 0 && chest(h).countItem(Items.OAK_DOOR) == 0,
                    "should use up everything but the slab with a name");
        }));
    }

    /** What is there stays, half a door is never built, and the blueprint comes back out. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void builderLeavesWhatIsThere(GameTestHelper h) {
        site(h);
        h.setBlock(new BlockPos(1, 2, 1), Blocks.STONE);
        h.setBlock(new BlockPos(1, 2, 2), Blocks.STONE);
        h.setBlock(new BlockPos(2, 2, 2), Blocks.OAK_DOOR);
        h.setBlock(new BlockPos(6, 2, 4), Blocks.GLASS);
        h.setBlock(new BlockPos(5, 3, 5), Blocks.GLASS); // where the upper half would be
        BuilderBlockEntity builder = builder(h, copy(h));
        chest(h).setItem(0, new ItemStack(Items.STONE, 9));
        chest(h).setItem(1, new ItemStack(Items.OAK_DOOR, 9));
        h.succeedWhen(() -> {
            h.assertTrue(builder.isDone(), "should finish");
            h.assertBlockPresent(Blocks.GLASS, new BlockPos(6, 2, 4));
            h.assertBlockPresent(Blocks.STONE, new BlockPos(5, 2, 4));
            h.assertBlockPresent(Blocks.AIR, new BlockPos(5, 2, 5));
            h.assertTrue(chest(h).countItem(Items.STONE) == 8 && chest(h).countItem(Items.OAK_DOOR) == 9, "one stone");
            h.setBlock(BUILDER, Blocks.AIR);
            h.assertItemEntityPresent(ModItems.BLUEPRINT.get(), BUILDER, 2);
        });
    }

    /** No landmarks, nothing in it, a file that comes back as it was, and one that is broken or missing. */
    @GameTest(template = EMPTY)
    public static void blueprintKeepsPlan(GameTestHelper h) {
        h.setBlock(CORNER, ModBlocks.LANDMARK.get());
        h.assertTrue(copy(h).isEmpty(), "needs three landmarks");
        site(h);
        h.setBlock(new BlockPos(2, 2, 2), Blocks.WATER);
        h.assertTrue(copy(h).isEmpty(), "water can't be copied");
        h.setBlock(new BlockPos(2, 2, 2), Blocks.COBBLESTONE_STAIRS);
        Blueprint blueprint = copy(h).get(ModDataComponents.BLUEPRINT);
        var registries = h.getLevel().registryAccess();
        Plan plan = Plan.read(h.getLevel().getServer(), blueprint), again = Plan.load(plan.save(new CompoundTag(), registries), registries);
        h.assertTrue(plan.size() == 9 && again.size() == 9, "one layer");
        for (int i = 0; i < 9; i++) {
            h.assertTrue(plan.block(i) == again.block(i) && plan.block(i).is(i == 4 ? Blocks.COBBLESTONE_STAIRS : Blocks.AIR), "place " + i);
        }
        CompoundTag broken = plan.save(new CompoundTag(), registries);
        broken.putInt("width", 500);
        h.assertTrue(Plan.load(broken, registries).size() == 0, "should notice");
        Blueprint foreign = new Blueprint("0", 3, 1, 3, List.of(), 0);
        h.assertTrue(Plan.read(h.getLevel().getServer(), foreign) == null, "isn't here");
        ItemStack stack = new ItemStack(ModItems.BLUEPRINT.get());
        stack.set(ModDataComponents.BLUEPRINT, foreign);
        BuilderBlockEntity builder = builder(h, stack);
        h.runAfterDelay(10, () -> {
            h.assertFalse(builder.isDone(), "can't do anything");
            h.succeed();
        });
    }

    /** A turbine is copied without its rotor, or one would get that for nothing. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void builderGivesNoRotorsAway(GameTestHelper h) {
        site(h);
        h.setBlock(new BlockPos(2, 2, 2), ModBlocks.STEAM_TURBINE.get().defaultBlockState().setValue(SteamTurbineBlock.ROTOR, TurbineRotor.STEEL));
        builder(h, copy(h));
        chest(h).setItem(0, new ItemStack(ModBlocks.STEAM_TURBINE));
        h.succeedWhen(() -> h.assertBlockProperty(new BlockPos(5, 2, 5), SteamTurbineBlock.ROTOR, TurbineRotor.NONE));
    }

    /** Settings are copied and clocks run. Vines aren't copied. One slab is no double one, but still a slab. A loaded builder begins again. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void builderKeepsSettings(GameTestHelper h) {
        site(h);
        h.setBlock(new BlockPos(1, 2, 1), ModBlocks.LOGIC_PLATE.get().defaultBlockState().setValue(LogicPlateBlock.MODE, LogicMode.CLOCK).setValue(LogicPlateBlock.TIME, 0));
        h.setBlock(new BlockPos(2, 2, 1), ModBlocks.RADIO.get().defaultBlockState().setValue(RadioBlock.SENDS, false));
        h.setBlock(new BlockPos(2, 2, 3), Blocks.STONE);
        h.setBlock(new BlockPos(2, 2, 2), Blocks.VINE.defaultBlockState().setValue(VineBlock.SOUTH, true));
        h.setBlock(new BlockPos(1, 2, 3), Blocks.STONE_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE));
        h.setBlock(new BlockPos(3, 2, 3), Blocks.STONE_SLAB);
        ItemStack blueprint = copy(h);
        Blueprint content = blueprint.get(ModDataComponents.BLUEPRINT);
        h.assertTrue(content.needs().size() == 4, "no vines, is " + content.needs());
        h.assertTrue(copy(h).get(ModDataComponents.BLUEPRINT).equals(content), "the same again");
        BuilderBlockEntity builder = builder(h, blueprint);
        int slot = 0;
        for (Item item : List.of(ModItems.LOGIC_PLATE.get(), ModItems.RADIO.get(), Items.STONE, Items.STONE_SLAB)) {
            chest(h).setItem(slot++, new ItemStack(item));
        }
        boolean[] ticked = new boolean[1];
        h.onEachTick(() -> ticked[0] |= h.getBlockState(new BlockPos(6, 2, 4)).getOptionalValue(LogicPlateBlock.POWERED).orElse(false));
        h.runAfterDelay(120, () -> {
            h.assertBlockProperty(new BlockPos(6, 2, 5), RadioBlock.SENDS, false);
            h.assertBlockProperty(new BlockPos(6, 2, 4), LogicPlateBlock.TIME, 0);
            h.assertTrue(ticked[0], "the clock should run");
            h.assertBlockProperty(new BlockPos(4, 2, 6), SlabBlock.TYPE, SlabType.BOTTOM);
            h.assertBlockPresent(Blocks.AIR, new BlockPos(4, 2, 4));
            h.assertFalse(builder.isDone(), "two slabs are missing");
            builder.loadWithComponents(builder.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
            chest(h).setItem(0, new ItemStack(Items.STONE_SLAB, 2));
        });
        h.runAfterDelay(121, () -> h.succeedWhen(() -> {
            h.assertTrue(builder.isDone(), "should finish");
            h.assertBlockProperty(new BlockPos(4, 2, 4), SlabBlock.TYPE, SlabType.DOUBLE);
        }));
    }

    /** Somebody stands where the head of the bed goes. */
    @GameTest(template = EMPTY, timeoutTicks = 200)
    public static void builderWaitsForRoom(GameTestHelper h) {
        site(h);
        h.setBlock(new BlockPos(2, 2, 2), Blocks.RED_BED.defaultBlockState().setValue(BedBlock.FACING, Direction.EAST));
        ItemStack blueprint = copy(h);
        BlockPos foot = new BlockPos(5, 2, 5), head = foot.south();
        var pig = h.spawnWithNoFreeWill(EntityType.PIG, head);
        BuilderBlockEntity builder = builder(h, blueprint);
        chest(h).setItem(0, new ItemStack(Items.RED_BED));
        h.runAfterDelay(60, () -> {
            h.assertBlockPresent(Blocks.AIR, foot);
            h.assertFalse(builder.isDone(), "should wait");
            pig.discard();
        });
        h.runAfterDelay(61, () -> h.succeedWhen(() -> {
            h.assertBlockProperty(foot, BedBlock.FACING, Direction.SOUTH);
            h.assertBlockPresent(Blocks.RED_BED, head);
            h.assertTrue(builder.isDone() && chest(h).isEmpty(), "should finish");
        }));
    }

    /** Or a blueprint would put it down the wrong way. */
    @GameTest(template = EMPTY)
    public static void everythingWithAFrontTurns(GameTestHelper h) {
        for (Block block : BuiltInRegistries.BLOCK) {
            BlockState state = block.defaultBlockState();
            if (BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(RTTC.MODID) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                h.assertTrue(state.rotate(h.getLevel(), h.absolutePos(BlockPos.ZERO), Rotation.CLOCKWISE_90).getValue(BlockStateProperties.HORIZONTAL_FACING) == facing.getClockWise(), block + " should turn");
            }
        }
        h.succeed();
    }

    /** One written and two blank ones make two, and the original stays; two different ones make nothing. */
    @GameTest(template = "empty")
    public static void blueprintIsCopied(GameTestHelper h) {
        ItemStack blank = ModItems.BLUEPRINT.toStack(), written = ModItems.BLUEPRINT.toStack(), other = ModItems.BLUEPRINT.toStack();
        written.set(ModDataComponents.BLUEPRINT, new Blueprint("a", 1, 2, 3, List.of(), 0));
        other.set(ModDataComponents.BLUEPRINT, new Blueprint("b", 1, 2, 3, List.of(), 0));
        CraftingInput input = CraftingInput.of(3, 1, List.of(blank, written, blank));
        var recipe = h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.getLevel()).orElseThrow().value();
        h.assertTrue(ItemStack.matches(recipe.assemble(input, h.getLevel().registryAccess()), written.copyWithCount(2)), "two copies");
        List<ItemStack> left = recipe.getRemainingItems(input);
        h.assertTrue(left.get(0).isEmpty() && ItemStack.matches(left.get(1), written) && left.get(2).isEmpty(), "the original stays");
        for (List<ItemStack> wrong : List.of(List.of(blank, written, other), List.of(blank, blank, blank), List.of(blank, written, new ItemStack(Items.PAPER)))) {
            h.assertTrue(!recipe.matches(CraftingInput.of(3, 1, wrong), h.getLevel()), "nothing to copy");
        }
        h.succeed();
    }

    /** Every multiblock of the mod in every size: the plan has each block of the pattern in its place, for an item. */
    @GameTest(template = "empty")
    public static void everyMultiblockCanBeDrawn(GameTestHelper h) {
        int[] count = {0};
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof MultiblockController controller)) {
                continue;
            }
            for (MultiblockPattern pattern : controller.sizes()) {
                Plan plan = Plan.of(block, pattern);
                Map<BlockPos, BlockState> drawn = new HashMap<>();
                BlockPos front = null;
                for (int i = 0; i < plan.size(); i++) {
                    int layer = plan.width * plan.depth;
                    BlockPos pos = new BlockPos(i % plan.width, i / layer, -(i % layer / plan.width));
                    drawn.put(pos, plan.block(i));
                    front = plan.block(i).is(block) ? pos : front;
                }
                h.assertTrue(front != null, block + " has no controller");
                pattern.forEach(front, Direction.SOUTH, (pos, part) -> {
                    BlockState there = drawn.getOrDefault(pos, Blocks.AIR.defaultBlockState());
                    h.assertTrue(part.block() == null ? there.isAir() : there.is(part.block().get()) && there.getBlock().asItem() != Items.AIR, block + " has " + there + " at " + pos);
                });
                count[0]++;
            }
        }
        h.assertTrue(count[0] > 25, "only " + count[0]);
        h.succeed();
    }

    /** From nothing but its controller to a coke oven that works, and a bigger battery bank with every click. */
    @GameTest(template = EMPTY, timeoutTicks = 400)
    public static void builderBuildsMultiblock(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 2, 6);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        h.setBlock(at, ModBlocks.BATTERY_BANK.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLUEPRINT.get()));
        List<Blueprint> sizes = new ArrayList<>();
        for (int i = 0; i <= ModBlocks.BATTERY_BANK.get().sizes().size(); i++) {
            sizes.add(draw(h, player, at).get(ModDataComponents.BLUEPRINT));
        }
        h.assertTrue(sizes.getFirst().equals(sizes.getLast()) && sizes.stream().distinct().count() == sizes.size() - 1, "each size once, and the first one again");
        h.setBlock(at, ModBlocks.COKE_OVEN.get());
        h.assertTrue(draw(h, player, at).get(ModDataComponents.BLUEPRINT).equals(sizes.getLast()), "never over something else");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.BLUEPRINT.get()));
        ItemStack blueprint = draw(h, player, at);
        h.setBlock(at, Blocks.AIR);
        BuilderBlockEntity builder = builder(h, blueprint);
        int[] slot = {0};
        chest(h).setItem(slot[0]++, new ItemStack(ModBlocks.COKE_OVEN));
        MultiblockPattern pattern = ModBlocks.COKE_OVEN.get().multiblock();
        pattern.materials().forEach((block, count) -> chest(h).setItem(slot[0]++, new ItemStack(block, count)));
        h.succeedWhen(() -> {
            h.assertTrue(builder.isDone() && chest(h).isEmpty(), "uses up exactly what it needs");
            BlockPos oven = BlockPos.betweenClosedStream(0, 2, 4, 7, 5, 7).filter(pos -> h.getBlockState(pos).is(ModBlocks.COKE_OVEN.get())).findFirst().orElseThrow().immutable();
            h.assertTrue(pattern.status(h.getLevel(), h.absolutePos(oven), Direction.NORTH) == MultiblockPattern.Status.FORMED, "whole, and it looks at the builder");
        });
    }

    /** Every large machine in every size, from the materials that its blueprint lists, towards all sides. */
    @GameTest(template = EMPTY, batch = "builder_all", timeoutTicks = 1000)
    public static void builderBuildsEveryMultiblock(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos at = h.absolutePos(new BlockPos(0, 40, 4000));
        List<ChunkPos> chunks = ChunkPos.rangeClosed(new ChunkPos(at), 4).toList();
        chunks.forEach(c -> level.setChunkForced(c.x, c.z, true));
        h.startSequence()
                .thenWaitUntil(() -> h.assertTrue(chunks.stream().allMatch(c -> level.getChunkSource().getChunkNow(c.x, c.z) != null), "loads"))
                .thenExecute(() -> {
                    int far = 40;
                    BlockPos.betweenClosed(at.offset(-far, -1, -far), at.offset(far, -1, far)).forEach(pos -> level.setBlock(pos, Blocks.STONE.defaultBlockState(), STILL));
                    List<String> wrong = new ArrayList<>();
                    int count = 0;
                    for (Block block : BuiltInRegistries.BLOCK) {
                        if (block instanceof MultiblockController controller) {
                            for (MultiblockPattern pattern : controller.sizes()) {
                                String problem = buildFromBlueprint(level, at, block, pattern, Direction.from2DDataValue(count++));
                                if (problem != null) {
                                    wrong.add(BuiltInRegistries.BLOCK.getKey(block).getPath() + " " + controller.sizes().indexOf(pattern) + ": " + problem);
                                }
                            }
                        }
                    }
                    BlockPos.betweenClosed(at.offset(-far, -1, -far), at.offset(far, -1, far)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL));
                    chunks.forEach(c -> level.setChunkForced(c.x, c.z, false));
                    h.assertTrue(wrong.isEmpty() && count > 25, wrong.size() + " of " + count + ": " + wrong);
                }).thenSucceed();
    }

    /** Without waiting for its ticks. Returns what is wrong, or null, and leaves nothing behind. */
    @Nullable
    private static String buildFromBlueprint(ServerLevel level, BlockPos at, Block controller, MultiblockPattern pattern, Direction facing) {
        List<ItemStack> materials = new ArrayList<>(List.of(new ItemStack(controller)));
        pattern.materials().forEach((block, count) -> {
            for (int left = count; left > 0; left -= block.asItem().getDefaultMaxStackSize()) {
                materials.add(new ItemStack(block, Math.min(left, block.asItem().getDefaultMaxStackSize())));
            }
        });
        List<BaseContainerBlockEntity> stores = new ArrayList<>();
        for (Direction side : Direction.values()) {
            if (side != Direction.DOWN && side != facing.getOpposite()) {
                level.setBlock(at.relative(side), Blocks.BARREL.defaultBlockState(), STILL);
                stores.add((BaseContainerBlockEntity) level.getBlockEntity(at.relative(side)));
            }
        }
        for (int i = 0; i < materials.size(); i++) {
            stores.get(i / 27).setItem(i % 27, materials.get(i));
        }
        level.setBlock(at, ModBlocks.BUILDER.get().defaultBlockState().setValue(BuilderBlock.FACING, facing), STILL);
        BuilderBlockEntity builder = (BuilderBlockEntity) level.getBlockEntity(at);
        ItemStack blueprint = new ItemStack(ModItems.BLUEPRINT.get());
        blueprint.set(ModDataComponents.BLUEPRINT, Plan.of(controller, pattern).write(level.getServer()));
        builder.insert(blueprint);
        for (int i = 0; i < 20000 && !builder.isDone(); i++) {
            builder.energy.set(builder.energy.capacity());
            builder.serverTick();
        }
        BoundingBox area = builder.area();
        BlockPos front = BlockPos.betweenClosedStream(area).filter(pos -> level.getBlockState(pos).is(controller)).findFirst().map(BlockPos::immutable).orElse(null);
        String problem = !builder.isDone() ? builder.describe().getString() : !stores.stream().allMatch(BaseContainerBlockEntity::isEmpty) ? "something is left over"
                : front == null ? "no controller" : pattern.problems(level, front, facing).stream().anyMatch(p -> area.isInside(p.pos())) ? "not whole" // around it, the ground may be in the way
                : null;
        BlockPos.betweenClosedStream(area).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL | Block.UPDATE_SUPPRESS_DROPS));
        stores.forEach(BaseContainerBlockEntity::clearContent);
        BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 1, 1)).forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), STILL | Block.UPDATE_SUPPRESS_DROPS));
        return problem;
    }

    private static ItemStack draw(GameTestHelper h, Player player, BlockPos controller) {
        player.getCooldowns().removeCooldown(ModItems.BLUEPRINT.get());
        BlockPos at = h.absolutePos(controller);
        ItemStack stack = player.getMainHandItem();
        stack.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        return player.getMainHandItem();
    }
}
