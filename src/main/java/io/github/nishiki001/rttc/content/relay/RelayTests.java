package io.github.nishiki001.rttc.content.relay;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.AccumulatorBlockEntity;
import io.github.nishiki001.rttc.content.freezer.MelterBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class RelayTests {
    private static final BlockPos RELAY = new BlockPos(1, 1, 1), THERE = new BlockPos(6, 1, 6);

    /** As a player does it: first the relay, then the other block. */
    private static void link(GameTestHelper h, BlockPos relay, BlockPos there) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack tool = ModItems.LINKING_TOOL.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        for (BlockPos pos : List.of(relay, there)) {
            BlockPos at = h.absolutePos(pos);
            tool.onItemUseFirst(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
        }
        h.assertFalse(tool.has(ModDataComponents.LINK), "the tool is ready for the next one");
    }

    private static void placeCable(GameTestHelper h, BlockPos pos) {
        BlockPos at = h.absolutePos(pos);
        h.getLevel().setBlockAndUpdate(at, Block.updateFromNeighbourShapes(ModBlocks.COPPER_CABLE.get().defaultBlockState(), h.getLevel(), at));
    }

    /** Whoever keeps the connection in mind learns that the chest has gone, and that there is a new one. */
    @GameTest(template = "empty")
    public static void relayIsTheChest(GameTestHelper h) {
        h.setBlock(RELAY, ModBlocks.RELAY.get());
        h.setBlock(THERE, Blocks.CHEST);
        boolean[] told = new boolean[1];
        var seen = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, h.getLevel(), h.absolutePos(RELAY), Direction.UP, () -> true, () -> told[0] = true);
        h.assertTrue(seen.getCapability() == null, "leads nowhere yet");
        link(h, RELAY, THERE);
        h.assertBlockProperty(RELAY, RelayBlock.LINKED, true);
        h.assertTrue(told[0] && ItemHandlerHelper.insertItem(seen.getCapability(), new ItemStack(Items.APPLE, 5), false).isEmpty(), "takes apples");
        h.assertTrue(h.<ChestBlockEntity>getBlockEntity(THERE).countItem(Items.APPLE) == 5, "they are in the chest");
        h.setBlock(THERE, Blocks.AIR);
        h.assertTrue(seen.getCapability() == null, "the chest has gone");
        h.setBlock(THERE, Blocks.CHEST);
        h.assertTrue(seen.getCapability() != null && seen.getCapability().getStackInSlot(0).isEmpty(), "a new chest");
        h.succeed();
    }

    /** Not to another relay, not too far, and not to a stone. Two that became each other's target later on don't hang the game. */
    @GameTest(template = "empty")
    public static void relayRefuses(GameTestHelper h) {
        h.setBlock(RELAY, ModBlocks.RELAY.get());
        RelayBlockEntity relay = h.getBlockEntity(RELAY);
        ServerLevel level = h.getLevel();
        BlockPos there = h.absolutePos(THERE);
        h.setBlock(THERE, Blocks.STONE);
        h.assertTrue(relay.pointTo(level, GlobalPos.of(level.dimension(), there)).endsWith("nothing"), "a stone");
        h.assertTrue(relay.pointTo(level, GlobalPos.of(level.dimension(), relay.getBlockPos().above(RelayBlockEntity.RANGE + 1))).endsWith("far"), "too far");
        h.assertTrue(relay.pointTo(level, GlobalPos.of(Level.NETHER, there)).endsWith("far"), "another world");
        h.setBlock(THERE, Blocks.CHEST);
        link(h, RELAY, THERE);
        h.setBlock(THERE, ModBlocks.RELAY.get());
        h.assertTrue(relay.items(Direction.UP) == null, "a relay in its place");
        h.setBlock(RELAY, Blocks.CHEST);
        link(h, THERE, RELAY);
        CompoundTag saved = relay.saveWithoutMetadata(level.registryAccess());
        h.setBlock(RELAY, ModBlocks.RELAY.get());
        RelayBlockEntity again = h.getBlockEntity(RELAY);
        again.loadWithComponents(saved, level.registryAccess());
        RelayBlockEntity other = h.getBlockEntity(THERE);
        h.assertTrue(again.items(Direction.UP) == null && other.items(Direction.UP) == null, "round and round");
        h.succeed();
    }

    /** The accumulator touches no cable itself. The machine is on the cable twice, once through a relay, and gets no more than was sent. */
    @GameTest(template = "empty")
    public static void relayCarriesPower(GameTestHelper h) {
        BlockPos second = RELAY.east(3), machine = RELAY.east(2).south();
        h.setBlock(THERE, ModBlocks.ACCUMULATOR.get());
        AccumulatorBlockEntity accumulator = h.getBlockEntity(THERE);
        accumulator.port.store().add(100_000);
        double before = accumulator.port.store().energy();
        h.setBlock(machine, ModBlocks.MELTER.get());
        h.setBlock(RELAY, ModBlocks.RELAY.get());
        h.setBlock(second, ModBlocks.RELAY.get());
        link(h, RELAY, THERE);
        link(h, second, machine);
        placeCable(h, RELAY.east());
        placeCable(h, RELAY.east(2));
        MelterBlockEntity melter = h.getBlockEntity(machine);
        h.runAfterDelay(30, () -> {
            double sent = before - accumulator.port.store().energy(), got = melter.energy.energy();
            h.assertTrue(before > 0 && got > 100 && got <= sent + 0.01, "sent " + sent + ", got " + got);
            h.succeed();
        });
    }
}
