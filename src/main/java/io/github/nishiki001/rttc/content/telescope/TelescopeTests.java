package io.github.nishiki001.rttc.content.telescope;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** The test server has no other worlds, so finding a ruin is only tried in the game. */
@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class TelescopeTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private TelescopeTests() {}

    private static void sees(GameTestHelper h, String problem) {
        Component is = TelescopeBlock.problem(h.getLevel(), h.absolutePos(AT));
        Component should = problem == null ? null : Component.translatable("message.rttc.telescope." + problem);
        h.assertTrue(is == null ? should == null : is.equals(should), "should be " + problem + ", not " + is);
    }

    @GameTest(template = "empty", batch = "telescope", skyAccess = true)
    public static void telescopeNeedsClearNight(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.TELESCOPE.get());
        long before = h.getLevel().getDayTime();
        h.setDayTime(6000);
        sees(h, "day");
        h.setDayTime(18000);
        sees(h, null);
        h.setBlock(AT.above(3), Blocks.STONE);
        h.startSequence().thenWaitUntil(() -> sees(h, "roof")).thenExecute(() -> h.getLevel().setDayTime(before)).thenSucceed(); // light takes a moment
    }

    /** It keeps the compass if it can't see anything. What it finds, a compass points to in that world, without a lodestone. */
    @GameTest(template = "empty")
    public static void telescopeSetsCompass(GameTestHelper h) {
        h.setBlock(AT, ModBlocks.TELESCOPE.get());
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockHitResult hit = new BlockHitResult(h.absoluteVec(AT.getCenter()), Direction.UP, h.absolutePos(AT), false);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COMPASS));
        h.getBlockState(AT).useItemOn(player.getMainHandItem(), h.getLevel(), player, InteractionHand.MAIN_HAND, hit);
        h.assertTrue(player.getMainHandItem().getCount() == 1 && !player.getMainHandItem().has(DataComponents.LODESTONE_TRACKER), "should stay as it is");
        ItemStack compass = TelescopeBlock.compass(Planet.MARS, new BlockPos(100, 0, -200));
        LodestoneTracker tracker = compass.get(DataComponents.LODESTONE_TRACKER);
        h.assertTrue(tracker.target().orElseThrow().equals(GlobalPos.of(Planet.MARS.level, new BlockPos(100, 0, -200))) && tracker.tick(h.getLevel()).equals(tracker), "should point there for good");
        h.assertTrue(h.getBlockState(AT).useItemOn(compass, h.getLevel(), player, InteractionHand.MAIN_HAND, hit) == ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION, "should leave one alone that points somewhere");
        for (Planet planet : Planet.values()) {
            h.assertTrue(h.getLevel().registryAccess().registryOrThrow(Registries.STRUCTURE).containsKey(planet.ruin()), "no ruin on " + planet);
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.setShiftKeyDown(true);
        h.getBlockState(AT).useWithoutItem(h.getLevel(), player, hit);
        h.assertBlockProperty(AT, TelescopeBlock.TARGET, Planet.MARS);
        h.succeed();
    }

    /** The first night has a full moon, and every eighth after it, as in vanilla. A signal makes it run. */
    @GameTest(template = "empty")
    public static void orreryKnowsTheMoon(GameTestHelper h) {
        for (int day = 0; day < 20; day++) {
            h.assertTrue(OrreryBlock.untilFullMoon(day) == 0 == (h.getLevel().dimensionType().moonPhase(day * 24000L) == 0), "wrong on day " + day);
        }
        h.assertTrue(OrreryBlock.untilFullMoon(1) == 7 && OrreryBlock.untilFullMoon(15) == 1, "should count down");
        h.setBlock(AT, ModBlocks.ORRERY.get());
        h.setBlock(AT.east(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(AT, OrreryBlock.POWERED, true);
        h.setBlock(AT.east(), Blocks.AIR);
        h.assertBlockProperty(AT, OrreryBlock.POWERED, false);
        h.succeed();
    }
}
