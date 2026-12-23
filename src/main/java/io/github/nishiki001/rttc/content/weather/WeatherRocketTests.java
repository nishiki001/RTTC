package io.github.nishiki001.rttc.content.weather;

import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.level.GameType;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class WeatherRocketTests {
    private static final String EMPTY = "empty";

    private WeatherRocketTests() {}

    /** Under a roof nothing happens, and the rocket can be used again. */
    @GameTest(template = EMPTY, timeoutTicks = 60)
    public static void weatherRocketNeedsSky(GameTestHelper h) {
        h.setBlock(new BlockPos(3, 5, 3), Blocks.STONE);
        h.getLevel().addFreshEntity(new WeatherRocket(h.getLevel(), h.absoluteVec(new Vec3(3.5, 2, 3.5)), new ItemStack(ModItems.STORM_ROCKET.get())));
        h.succeedWhen(() -> {
            h.assertEntityNotPresent(ModEntities.WEATHER_ROCKET.get());
            h.assertItemEntityCountIs(ModItems.STORM_ROCKET.get(), new BlockPos(3, 3, 3), 4, 1);
        });
    }

    /** Everything in one tick, so that no other test notices. */
    @GameTest(template = EMPTY, batch = "weather")
    public static void weatherRocketsChangeTheWeather(GameTestHelper h) {
        var level = h.getLevel();
        var data = level.getLevelData();
        var cycle = level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE);
        boolean before = cycle.get();
        cycle.set(false, level.getServer());
        h.assertFalse(WeatherRocket.canChange(level), "not if the weather has been stopped");
        cycle.set(true, level.getServer());
        h.assertTrue(WeatherRocket.canChange(level), "in the overworld");
        var nether = level.getServer().getLevel(Level.NETHER);
        h.assertTrue(nether == null || !WeatherRocket.canChange(nether), "not in the Nether");
        WeatherRocket.change(level, true);
        boolean storm = data.isThundering() && data.isRaining();
        WeatherRocket.change(level, false);
        boolean clear = !data.isThundering() && !data.isRaining();
        cycle.set(before, level.getServer());
        h.assertTrue(storm && clear, "a storm and then the sun, was " + storm + ", " + clear);
        h.succeed();
    }

    /** All the way, from the hand of a player. Above the ceiling of the test. */
    @GameTest(template = EMPTY, batch = "weather_flight", timeoutTicks = 2 * WeatherRocket.FLIGHT)
    public static void weatherRocketBursts(GameTestHelper h) {
        var level = h.getLevel();
        var cycle = level.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE);
        boolean before = cycle.get();
        cycle.set(true, level.getServer());
        BlockPos ground = new BlockPos(3, 10, 3), at = h.absolutePos(ground);
        h.setBlock(ground, Blocks.STONE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack rockets = new ItemStack(ModItems.STORM_ROCKET.get(), 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, rockets);
        rockets.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0.5, 0), Direction.UP, at, false)));
        h.assertTrue(rockets.getCount() == 1 && player.getCooldowns().isOnCooldown(ModItems.STORM_ROCKET.get()), "one is used");
        h.runAfterDelay(WeatherRocket.FLIGHT + 5, () -> {
            boolean storm = level.getLevelData().isThundering();
            WeatherRocket.change(level, false);
            cycle.set(before, level.getServer());
            h.setBlock(ground, Blocks.AIR);
            h.assertTrue(storm, "there should be a storm");
            h.succeed();
        });
    }

    /** The signal goes with the weather. Alone in its batch, because the weather is everybody's. */
    @GameTest(template = "empty", batch = "weather_station")
    public static void weatherStationKnowsTheWeather(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.WEATHER_STATION.get());
        WeatherStationBlockEntity station = h.getBlockEntity(at);
        h.getLevel().setWeatherParameters(0, 6000, true, true);
        station.look();
        int storm = h.getBlockState(at).getValue(WeatherStationBlock.POWER);
        String text = station.reading().big();
        h.getLevel().setWeatherParameters(0, 6000, true, false);
        station.look();
        int rain = h.getBlockState(at).getValue(WeatherStationBlock.POWER);
        h.getLevel().setWeatherParameters(6000, 0, false, false);
        station.look();
        h.assertTrue(storm == 15 && rain == 7 && h.getBlockState(at).getValue(WeatherStationBlock.POWER) == 0, "storm " + storm + ", rain " + rain);
        h.assertTrue(text.startsWith("STORM"), "not " + text);
        h.succeed();
    }
}
