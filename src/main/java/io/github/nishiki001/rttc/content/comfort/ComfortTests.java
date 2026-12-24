package io.github.nishiki001.rttc.content.comfort;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModMobEffects;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class ComfortTests {
    private static final String EMPTY = "empty";
    private static final BlockPos AT = new BlockPos(3, 2, 3);

    private ComfortTests() {}

    /** Higher each time but not without end, and sneaking stops it. */
    @GameTest(template = EMPTY)
    public static void trampolineThrowsPlayers(GameTestHelper h) {
        TrampolineBlock block = ModBlocks.TRAMPOLINE.get();
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        double last = 0.35;
        for (int i = 0; i < 10; i++) {
            player.setDeltaMovement(0.1, -last, 0);
            block.updateEntityAfterFallOn(h.getLevel(), player);
            double up = player.getDeltaMovement().y;
            h.assertTrue(up > last || up == TrampolineBlock.FASTEST, "should go higher than " + last + ", not " + up);
            last = up;
        }
        h.assertTrue(last == TrampolineBlock.FASTEST && player.getDeltaMovement().x == 0.1, "only so high, and on in the same direction");
        player.setDeltaMovement(0, -0.08, 0);
        block.updateEntityAfterFallOn(h.getLevel(), player);
        h.assertTrue(player.getDeltaMovement().y == 0, "one can stand on it");
        player.setShiftKeyDown(true);
        player.setDeltaMovement(0, -1, 0);
        block.updateEntityAfterFallOn(h.getLevel(), player);
        h.assertTrue(player.getDeltaMovement().y == 0, "sneaking stops");
        h.succeed();
    }

    /** They join, whatever their colour, and a pig from high up isn't hurt. */
    @GameTest(template = EMPTY)
    public static void trampolinesJoinAndCatch(GameTestHelper h) {
        for (int x = 2; x <= 4; x++) {
            for (int z = 2; z <= 4; z++) {
                h.setBlock(x, 2, z, ModBlocks.TRAMPOLINE.get());
            }
        }
        h.assertBlockProperty(AT, PipeBlock.NORTH, true);
        h.assertBlockProperty(AT.west(), PipeBlock.WEST, false);
        h.setBlock(AT.east(), Blocks.AIR);
        h.assertBlockProperty(AT, PipeBlock.EAST, false);
        Pig pig = h.spawnWithNoFreeWill(EntityType.PIG, AT.above(3));
        pig.fallDistance = 20;
        h.succeedWhen(() -> {
            h.assertTrue(pig.getDeltaMovement().y > 0.2, "should bounce");
            h.assertTrue(pig.getHealth() == pig.getMaxHealth(), "shouldn't be hurt");
        });
    }

    /** One for each, side by side without arms between, and nobody stays in the air when it is broken. */
    @GameTest(template = EMPTY)
    public static void sofaSeatsOneEach(GameTestHelper h) {
        BlockState sofa = ModBlocks.SOFA.get().defaultBlockState().setValue(SofaBlock.FACING, Direction.SOUTH);
        h.setBlock(AT, sofa);
        h.setBlock(AT.east(), sofa.setValue(DyedBlock.COLOUR, DyeColor.RED));
        h.assertBlockProperty(AT, SofaBlock.LEFT, false); // who looks south has the east on their left
        h.assertBlockProperty(AT, SofaBlock.RIGHT, true);
        ServerPlayer first = h.makeMockServerPlayerInLevel(), second = h.makeMockServerPlayerInLevel();
        BlockPos pos = h.absolutePos(AT);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        for (ServerPlayer player : new ServerPlayer[] {first, second}) {
            player.setPos(Vec3.atBottomCenterOf(pos.south()));
            h.getBlockState(AT).useWithoutItem(h.getLevel(), player, hit);
        }
        h.assertTrue(first.getVehicle() instanceof SofaSeat && !second.isPassenger(), "room for one");
        h.assertTrue(first.getYRot() == Direction.SOUTH.toYRot(), "looks away from the back");
        h.runAfterDelay(3, () -> {
            h.assertTrue(first.isPassenger() && first.getY() < pos.getY() + 0.1, "should sit low");
            h.setBlock(AT, Blocks.AIR);
        });
        h.runAfterDelay(8, () -> {
            boolean up = !first.isPassenger();
            for (ServerPlayer player : new ServerPlayer[] {first, second}) {
                h.getLevel().getServer().getPlayerList().remove(player);
            }
            h.assertTrue(up, "should get up");
            h.assertTrue(h.getLevel().getEntitiesOfClass(SofaSeat.class, h.getBounds()).isEmpty(), "no seat is left");
            h.succeed();
        });
    }

    private static void leave(GameTestHelper h, ServerPlayer player) {
        h.getLevel().getServer().getPlayerList().remove(player);
    }

    /** All of it is in the grave, not on the ground, also after it was saved; the owner wears their armour again. */
    @GameTest(template = EMPTY)
    public static void graveKeepsEverything(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(AT)));
        player.getInventory().add(new ItemStack(Items.DIAMOND, 5));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        player.die(h.getLevel().damageSources().generic());
        h.assertBlockPresent(ModBlocks.GRAVE.get(), AT);
        h.assertTrue(player.getInventory().isEmpty() && h.getEntities(EntityType.ITEM, AT, 3).isEmpty(), "nothing lies around");
        GraveBlockEntity grave = h.getBlockEntity(AT);
        grave.loadWithComponents(grave.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        player.setHealth(20);
        BlockPos pos = h.absolutePos(AT);
        h.getBlockState(AT).useWithoutItem(h.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        leave(h, player);
        h.assertTrue(player.getItemBySlot(EquipmentSlot.CHEST).is(Items.IRON_CHESTPLATE) && player.getInventory().countItem(Items.DIAMOND) == 5 && player.getInventory().countItem(Items.SHIELD) == 1, "all is back");
        h.assertBlockPresent(Blocks.AIR, AT);
        h.assertTrue(h.getEntities(EntityType.ITEM, AT, 3).isEmpty(), "and only once");
        h.succeed();
    }

    /** Broken, it drops them. Without the rule, or with nothing to keep, there is none. */
    @GameTest(template = EMPTY)
    public static void graveOnlyWhenNeeded(GameTestHelper h) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(h.absolutePos(AT)));
        player.die(h.getLevel().damageSources().generic());
        h.assertBlockPresent(Blocks.AIR, AT);
        GameRules.BooleanValue rule = h.getLevel().getGameRules().getRule(Graves.rule());
        rule.set(false, h.getLevel().getServer());
        player.getInventory().add(new ItemStack(Items.EMERALD));
        player.die(h.getLevel().damageSources().generic());
        rule.set(true, h.getLevel().getServer());
        h.assertBlockPresent(Blocks.AIR, AT);
        h.assertItemEntityCountIs(Items.EMERALD, AT, 3, 1);
        h.killAllEntities();
        player.getInventory().add(new ItemStack(Items.DIAMOND, 3));
        player.die(h.getLevel().damageSources().generic());
        leave(h, player);
        h.destroyBlock(AT);
        h.assertItemEntityCountIs(Items.DIAMOND, AT, 3, 3);
        h.killAllEntities();
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void graveFindsRoom(GameTestHelper h) {
        BlockPos.betweenClosed(AT.offset(-1, 0, -1), AT.offset(1, 1, 1)).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos pos = h.absolutePos(AT), beside = Graves.place(h.getLevel(), pos);
        h.assertTrue(beside != null && !beside.equals(pos) && beside.distManhattan(pos) <= 2 && h.getLevel().getBlockState(beside).canBeReplaced(), "close by, not " + beside);
        h.setBlock(AT, Blocks.CHEST);
        h.assertTrue(!pos.equals(Graves.place(h.getLevel(), pos)), "never in the place of a chest");
        h.setBlock(AT, Blocks.LAVA);
        h.assertTrue(pos.equals(Graves.place(h.getLevel(), pos)), "lava may go");
        h.setBlock(AT, Blocks.STONE);
        BlockPos fallen = Graves.place(h.getLevel(), pos.atY(h.getLevel().getMinBuildHeight() - 40));
        h.assertTrue(fallen != null && fallen.getY() > h.getLevel().getMinBuildHeight(), "out of the void, not at " + fallen);
        BlockPos.betweenClosed(AT.offset(-1, 0, -1), AT.offset(1, 1, 1)).forEach(p -> h.setBlock(p, Blocks.AIR));
        h.succeed();
    }

    /** One lies low in it, keeps the bed at home, and rolls it up in one piece. */
    @GameTest(template = EMPTY)
    public static void sleepingBagKeepsHome(GameTestHelper h) {
        BlockState foot = ModBlocks.SLEEPING_BAG.get().defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
        h.setBlock(AT, foot);
        h.setBlock(AT.east(), foot.setValue(BedBlock.PART, BedPart.HEAD));
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        BlockPos pos = h.absolutePos(AT), home = pos.above(50);
        player.setPos(Vec3.atBottomCenterOf(pos.south()));
        player.setRespawnPosition(h.getLevel().dimension(), home, 0, false, false);
        player.setRespawnPosition(h.getLevel().dimension(), pos, 0, false, true);
        boolean kept = home.equals(player.getRespawnPosition());
        player.startSleeping(pos.east());
        double lying = player.getY() - pos.getY();
        player.stopSleeping();
        player.setShiftKeyDown(true);
        h.getBlockState(AT).useWithoutItem(h.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        leave(h, player);
        h.assertTrue(kept, "the bed at home stays");
        h.assertTrue(lying == SleepingBagBlock.LYING, "should lie low, not " + lying);
        h.assertBlockPresent(Blocks.AIR, AT);
        h.assertBlockPresent(Blocks.AIR, AT.east());
        h.assertTrue(player.getInventory().countItem(ModItems.SLEEPING_BAG.get()) == 1 && h.getEntities(EntityType.ITEM, AT, 3).isEmpty(), "one bag, not two");
        h.succeed();
    }

    /** Only hot stones in a closed room make steam, and only who has sweated enough is refreshed by cold water. */
    @GameTest(template = "empty", timeoutTicks = 300, batch = "sauna")
    public static void saunaAndColdWater(GameTestHelper h) {
        BlockPos stove = new BlockPos(2, 2, 2), hole = new BlockPos(3, 5, 3);
        BlockPos.betweenClosed(1, 1, 1, 5, 5, 5).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        BlockPos.betweenClosed(2, 2, 2, 4, 4, 4).forEach(pos -> h.setBlock(pos, Blocks.AIR));
        h.setBlock(stove, ModBlocks.SAUNA_STOVE.get());
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        Vec3 in = h.absoluteVec(new Vec3(4.5, 2, 4.5));
        player.moveTo(in.x, in.y, in.z);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        h.useBlock(stove, player);
        h.assertBlockProperty(stove, SaunaStoveBlock.STEAM, 0); // cold
        h.setBlock(stove.below(), Blocks.MAGMA_BLOCK);
        h.setBlock(hole, Blocks.AIR);
        h.useBlock(stove, player);
        h.assertBlockProperty(stove, SaunaStoveBlock.STEAM, 0); // open
        h.setBlock(hole, Blocks.STONE);
        h.useBlock(stove, player);
        h.assertBlockProperty(stove, SaunaStoveBlock.STEAM, 15);
        h.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "a ladle is enough");
        h.runAfterDelay(2 * SaunaStoveBlock.PUFF + 5, () -> {
            h.assertTrue(player.hasEffect(ModMobEffects.SAUNA_HEAT) && player.getEffect(ModMobEffects.SAUNA_HEAT).getDuration() < SaunaStoveBlock.ENOUGH, "warm, but not yet hot");
            h.setBlock(new BlockPos(4, 2, 4), Blocks.WATER);
            player.tickCount = 0;
            SaunaStoveBlock.onPlayerTick(new PlayerTickEvent.Post(player));
            boolean early = player.hasEffect(MobEffects.MOVEMENT_SPEED);
            player.addEffect(new MobEffectInstance(ModMobEffects.SAUNA_HEAT, SaunaStoveBlock.ENOUGH + 20));
            SaunaStoveBlock.onPlayerTick(new PlayerTickEvent.Post(player));
            boolean fresh = player.hasEffect(MobEffects.MOVEMENT_SPEED) && player.hasEffect(MobEffects.ABSORPTION) && !player.hasEffect(ModMobEffects.SAUNA_HEAT);
            h.setBlock(hole, Blocks.AIR);
            h.runAfterDelay(SaunaStoveBlock.PUFF + 5, () -> {
                h.getLevel().getServer().getPlayerList().remove(player);
                h.assertTrue(!early && fresh, "early " + early + ", fresh " + fresh);
                h.assertBlockProperty(stove, SaunaStoveBlock.STEAM, 0); // it got out
                h.succeed();
            });
        });
    }

    /** Two blocks are one tub: one bucket and one fire do for both. It heals, and in company better. */
    @GameTest(template = "empty", timeoutTicks = 300)
    public static void hotTubWarmsFriends(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 3), next = at.east();
        BlockPos.betweenClosed(2, 2, 2, 5, 2, 4).forEach(pos -> h.setBlock(pos, Blocks.STONE));
        HotTubBlock block = ModBlocks.HOT_TUB.get();
        for (BlockPos pos : List.of(at, next)) {
            h.setBlock(pos, Block.updateFromNeighbourShapes(block.defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
        }
        h.assertTrue(h.getBlockState(at).getValue(BlockStateProperties.EAST) && h.getBlockState(next).getValue(BlockStateProperties.WEST) && !h.getBlockState(at).getValue(BlockStateProperties.WEST), "no wall between them");
        ServerPlayer one = h.makeMockServerPlayerInLevel(), two = h.makeMockServerPlayerInLevel();
        one.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        h.useBlock(at, one);
        h.assertTrue(h.getBlockState(next).getValue(HotTubBlock.FILLED), "one bucket fills both");
        h.setBlock(at.below(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false));
        h.assertFalse(block.isWarm(h.getLevel(), h.absolutePos(next)), "the fire is out");
        one.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.useBlock(at, one);
        h.assertTrue(one.getVehicle() instanceof SofaSeat, "sits");
        h.runAfterDelay(HotTubBlock.LOOKS + 5, () -> {
            h.assertFalse(one.hasEffect(MobEffects.REGENERATION), "cold water does nothing");
            h.setBlock(at.below(), Blocks.CAMPFIRE);
            h.assertTrue(block.isWarm(h.getLevel(), h.absolutePos(next)), "one fire warms both");
            h.runAfterDelay(HotTubBlock.LOOKS + 5, () -> {
                h.assertTrue(one.hasEffect(MobEffects.REGENERATION) && one.getEffect(MobEffects.REGENERATION).getAmplifier() == 0, "warm");
                block.sits(h.getLevel(), h.absolutePos(at), one, HotTubBlock.SOAK);
                h.assertTrue(one.getEffect(MobEffects.REGENERATION).getDuration() > 600, "stays warm after a soak");
                h.useBlock(next, two);
                h.runAfterDelay(HotTubBlock.LOOKS + 5, () -> {
                    int together = one.getEffect(MobEffects.REGENERATION).getAmplifier();
                    one.stopRiding();
                    Vec3 out = h.relativeVec(one.position());
                    h.getLevel().getServer().getPlayerList().remove(two);
                    h.getLevel().getServer().getPlayerList().remove(one);
                    h.assertTrue(together == 1, "better in company");
                    h.assertTrue(!h.getBlockState(BlockPos.containing(out)).is(block), "gets out at the side, not at " + out);
                    h.setBlock(next, Blocks.AIR);
                    h.assertFalse(h.getBlockState(at).getValue(BlockStateProperties.EAST), "a wall again");
                    h.succeed();
                });
            });
        });
    }

    /** Fish go in and come out as the same buckets, and none is won or lost. */
    @GameTest(template = "empty")
    public static void aquariumKeepsFish(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.AQUARIUM.get());
        AquariumBlockEntity tank = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack named = new ItemStack(Items.TROPICAL_FISH_BUCKET);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Wanda"));
        for (ItemStack bucket : List.of(new ItemStack(Items.COD_BUCKET), new ItemStack(Items.AXOLOTL_BUCKET), named.copy())) {
            player.setItemInHand(InteractionHand.MAIN_HAND, bucket);
            h.useBlock(at, player);
            h.assertTrue(player.getMainHandItem().is(Items.WATER_BUCKET), "should get the bucket back, with water");
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SALMON_BUCKET));
        h.useBlock(at, player);
        h.assertTrue(player.getMainHandItem().is(Items.SALMON_BUCKET) && tank.fish().size() == AquariumBlockEntity.ROOM, "a full tank takes no more");
        h.assertTrue(h.getEntities(EntityType.SALMON).isEmpty(), "nor should the fish land beside it");
        AquariumBlockEntity copy = new AquariumBlockEntity(tank.getBlockPos(), tank.getBlockState());
        copy.loadCustomOnly(tank.saveCustomOnly(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(copy.fish().size() == 3, "should be saved");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        h.useBlock(at, player);
        h.assertTrue(ItemStack.isSameItemSameComponents(player.getMainHandItem(), named), "the last one comes out first, with its name");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.LAVA_BUCKET));
        h.useBlock(at, player);
        h.assertTrue(tank.fish().size() == 2, "lava is no fish");
        Player creative = h.makeMockPlayer(GameType.CREATIVE);
        creative.getAbilities().instabuild = true;
        creative.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COD_BUCKET));
        h.useBlock(at, creative);
        h.assertTrue(tank.fish().size() == 3 && creative.getMainHandItem().is(Items.COD_BUCKET) && creative.getInventory().countItem(Items.WATER_BUCKET) == 0, "in creative mode nobody gets buckets for it");
        h.succeed();
    }

    /** One off the rod goes in as well, and comes out in a bucket. */
    @GameTest(template = "empty")
    public static void aquariumTakesCaughtFish(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.AQUARIUM.get());
        AquariumBlockEntity tank = h.getBlockEntity(at);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TROPICAL_FISH, 5));
        for (int i = 0; i < 4; i++) {
            h.useBlock(at, player);
        }
        h.assertTrue(player.getMainHandItem().getCount() == 2 && tank.fish().size() == 3, "3 of 5 should fit");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET));
        h.useBlock(at, player);
        h.assertTrue(player.getMainHandItem().is(Items.TROPICAL_FISH_BUCKET) && player.getMainHandItem().has(DataComponents.BUCKET_ENTITY_DATA), "should be in the bucket, with its colours");
        h.succeed();
    }

    /** Tanks join and part again, and the fish of a broken one are set free. */
    @GameTest(template = "empty")
    public static void aquariumsJoin(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3), next = at.east();
        h.setBlock(at, ModBlocks.AQUARIUM.get());
        h.setBlock(next, ModBlocks.AQUARIUM.get());
        h.assertTrue(h.getBlockState(at).getValue(BlockStateProperties.EAST), "should join");
        AquariumBlockEntity tank = h.getBlockEntity(next);
        tank.add(new ItemStack(Items.COD_BUCKET));
        h.destroyBlock(next);
        h.assertFalse(h.getBlockState(at).getValue(BlockStateProperties.EAST), "should have a side again");
        h.assertTrue(h.getEntities(EntityType.COD).size() == 1, "should set the fish free");
        h.succeed();
    }

    /** They need something to hang on, and sky beside them for the wind. */
    @GameTest(template = "empty")
    public static void windChimesHang(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 3);
        h.assertFalse(ModBlocks.WIND_CHIMES.get().defaultBlockState().canSurvive(h.getLevel(), h.absolutePos(at)), "nothing to hang on");
        h.setBlock(at.above(), Blocks.OAK_FENCE);
        h.setBlock(at, ModBlocks.WIND_CHIMES.get());
        h.assertTrue(WindChimesBlock.wind(h.getLevel(), h.absolutePos(at)) >= 0.7, "should feel the wind");
        h.useBlock(at);
        h.setBlock(at.above(), Blocks.AIR);
        h.assertBlockPresent(Blocks.AIR, at);
        h.succeed();
    }

    /** One sleeps in it by day until the evening, and not at night. A bed is still for the night. */
    @GameTest(template = EMPTY, batch = "hammock", timeoutTicks = 200)
    public static void hammockIsForTheDay(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        long before = level.getDayTime(), noon = 3 * 24000 + 6000;
        BlockState foot = ModBlocks.HAMMOCK.get().defaultBlockState().setValue(BedBlock.FACING, Direction.EAST);
        h.setBlock(AT, foot);
        h.setBlock(AT.east(), foot.setValue(BedBlock.PART, BedPart.HEAD));
        BlockPos head = h.absolutePos(AT.east()), home = head.above(50);
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.setPos(Vec3.atBottomCenterOf(head.south()));
        player.setRespawnPosition(level.dimension(), home, 0, false, false);
        level.setDayTime(18000);
        h.startSequence().thenIdle(2).thenExecute(() -> {
            h.assertTrue(player.startSleepInBed(head).left().isPresent() && !player.isSleeping(), "not at night");
            level.setDayTime(noon);
        }).thenIdle(2).thenExecute(() -> {
            h.assertTrue(player.startSleepInBed(head).right().isPresent() && player.isSleeping(), "at noon");
            h.assertTrue(home.equals(player.getRespawnPosition()), "the bed at home stays");
            for (int i = 0; i < 50; i++) {
                player.doTick();
            }
            h.assertTrue(player.isSleeping(), "still asleep in the sun");
            for (int i = 0; i < 60; i++) {
                player.doTick();
            }
        }).thenIdle(3).thenExecute(() -> {
            long now = level.getDayTime();
            boolean awake = !player.isSleeping();
            level.setDayTime(before);
            leave(h, player);
            h.assertTrue(awake, "should be awake");
            h.assertTrue(now >= noon - 6000 + HammockBlock.EVENING && now < noon - 6000 + HammockBlock.EVENING + 10, "the same evening, not " + now);
        }).thenSucceed();
    }
}
