package io.github.nishiki001.rttc.content.party;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeItem;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class PartyTests {
    private static final String EMPTY = "empty";

    private PartyTests() {}

    private static GarlandHookBlockEntity hook(GameTestHelper h, BlockPos pos) {
        h.setBlock(pos.below(), Blocks.STONE);
        h.setBlock(pos, ModBlocks.GARLAND_HOOK.get().defaultBlockState().setValue(GarlandHookBlock.FACING, Direction.UP));
        return h.getBlockEntity(pos);
    }

    /** Lights and flags on the same hook, which shines only for lights; what falls down has kept its colour. */
    @GameTest(template = EMPTY)
    public static void garlandsHangBetweenHooks(GameTestHelper h) {
        BlockPos left = new BlockPos(1, 3, 1), right = new BlockPos(6, 3, 1), far = new BlockPos(1, 3, 6);
        GarlandHookBlockEntity a = hook(h, left), b = hook(h, right), c = hook(h, far);
        ItemStack flags = new ItemStack(ModItems.BUNTING.get(), 2), lights = new ItemStack(ModItems.STRING_LIGHTS.get(), 2);
        lights.set(DataComponents.BASE_COLOR, DyeColor.RED);
        h.assertTrue(RopeItem.tie(h.getLevel(), flags, a, false).equals("first") && RopeItem.tie(h.getLevel(), flags, b, false).equals("tied") && flags.getCount() == 1, "flags should hang");
        h.assertFalse(h.getBlockState(left).getValue(GarlandHookBlock.LIT), "flags don't shine");
        h.assertTrue(RopeItem.tie(h.getLevel(), lights, a, false).equals("first") && RopeItem.tie(h.getLevel(), lights, c, false).equals("tied"), "lights should hang on the same hook");
        h.assertTrue(h.getBlockState(left).getValue(GarlandHookBlock.LIT) && h.getBlockState(far).getValue(GarlandHookBlock.LIT) && !h.getBlockState(right).getValue(GarlandHookBlock.LIT), "both ends of the lights shine");
        h.assertTrue(RopeItem.tie(h.getLevel(), new ItemStack(ModItems.STRING_LIGHTS.get()), c, false).equals("first"), "begins a new one");

        GarlandHookBlockEntity loaded = new GarlandHookBlockEntity(a.getBlockPos(), a.getBlockState());
        loaded.loadWithComponents(a.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess());
        h.assertTrue(loaded.ropes().size() == 2 && loaded.leadsTo(c.getBlockPos()) && loaded.ropes().getLast().item().get(DataComponents.BASE_COLOR) == DyeColor.RED, "both are saved, with their colour");

        h.setBlock(far.below(), Blocks.AIR);
        h.assertBlockNotPresent(ModBlocks.GARLAND_HOOK.get(), far);
        h.assertTrue(a.ropes().size() == 1 && !h.getBlockState(left).getValue(GarlandHookBlock.LIT), "the hook that is left is dark again");
        h.assertTrue(h.getEntities(EntityType.ITEM, far, 3).stream().map(ItemEntity::getItem).anyMatch(stack -> stack.is(ModItems.STRING_LIGHTS) && stack.get(DataComponents.BASE_COLOR) == DyeColor.RED), "red lights come back");
        h.succeed();
    }

    @GameTest(template = EMPTY)
    public static void garlandsRunWithRedstone(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 3, 3);
        hook(h, at);
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(at, GarlandHookBlock.POWERED, true);
        h.setBlock(at.below(), Blocks.STONE);
        h.assertBlockProperty(at, GarlandHookBlock.POWERED, false);
        h.succeed();
    }

    /** Placed under a ceiling it points down, and its beams end at what is in the way. */
    @GameTest(template = EMPTY)
    public static void lasersPointAwayAndStopAtWalls(GameTestHelper h) {
        BlockPos ceiling = new BlockPos(3, 5, 3), at = ceiling.below();
        h.setBlock(ceiling, Blocks.STONE);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.LASER_PROJECTOR.toStack());
        BlockPos clicked = h.absolutePos(ceiling);
        player.getMainHandItem().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(clicked), Direction.DOWN, clicked, false)));
        h.assertBlockProperty(at, LaserProjectorBlock.FACING, Direction.DOWN);
        h.assertBlockProperty(at, LaserProjectorBlock.POWERED, false);
        h.setBlock(ceiling, Blocks.REDSTONE_BLOCK);
        h.assertBlockProperty(at, LaserProjectorBlock.POWERED, true);
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                h.setBlock(new BlockPos(x, 2, z), Blocks.STONE);
            }
        }
        LaserProjectorBlockEntity projector = h.getBlockEntity(at);
        for (int i = 0; i < LaserProjectorBlockEntity.BEAMS; i++) {
            Vec3 way = projector.direction(i, h.getLevel().getGameTime());
            h.assertTrue(way.y < -0.4 && Math.abs(way.length() - 1) < 1e-3, "beam " + i + " points down");
            double down = -way.y * projector.length(i);
            h.assertTrue(down > 0.9 && down < 1.1 || projector.length(i) > 2, "beam " + i + " ends at the floor, not after " + down);
        }
        h.succeed();
    }

    /** Thrown by hand and shot by a dispenser, one at a time. */
    @GameTest(template = EMPTY)
    public static void confettiIsUsedUp(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.CONFETTI.get(), 2));
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getMainHandItem().getCount() == 1 && player.getCooldowns().isOnCooldown(ModItems.CONFETTI.get()), "one is thrown");
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, Blocks.DISPENSER);
        DispenserBlockEntity dispenser = h.getBlockEntity(at);
        dispenser.setItem(0, new ItemStack(ModItems.CONFETTI.get(), 2));
        h.setBlock(at.below(), Blocks.REDSTONE_BLOCK);
        h.succeedWhen(() -> {
            h.assertTrue(dispenser.getItem(0).getCount() == 1, "one is shot");
            h.assertItemEntityNotPresent(ModItems.CONFETTI.get(), at, 4);
        });
    }

    private static void unwrap(GameTestHelper h, Player player, BlockPos pos) {
        h.getBlockState(pos).useWithoutItem(h.getLevel(), player, new BlockHitResult(h.absoluteVec(pos.getCenter()), Direction.UP, h.absolutePos(pos), false));
    }

    /** What goes in comes out: placed, broken, placed again and unwrapped. A name keeps others out, unless they sneak. */
    @GameTest(template = "empty")
    public static void presentKeepsItsContent(GameTestHelper h) {
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        BlockPos at = new BlockPos(3, 1, 3);
        h.setBlock(at.below(), Blocks.STONE);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.setDamageValue(17);
        player.setItemInHand(InteractionHand.MAIN_HAND, ModItems.WRAPPING_PAPER.toStack(2));
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getMainHandItem().getCount() == 2, "nothing to wrap up");
        player.setItemInHand(InteractionHand.OFF_HAND, sword.copy());
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        ItemStack present = player.getOffhandItem();
        h.assertTrue(present.is(ModItems.PRESENT) && player.getMainHandItem().getCount() == 1, "wrapped up");
        player.getMainHandItem().use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(player.getOffhandItem() == present && player.getMainHandItem().getCount() == 1, "not a present in a present");
        present.set(DataComponents.CUSTOM_NAME, Component.literal("Somebody"));
        DyeColor colour = DyedBlock.colour(present);
        ItemStack before = present.copy();
        for (int i = 0; i < 2; i++) { // the second time it is the one that was broken
            h.assertTrue(present.useOn(new UseOnContext(h.getLevel(), player, InteractionHand.OFF_HAND, present, new BlockHitResult(h.absoluteVec(new Vec3(3.5, 1, 3.5)), Direction.UP, h.absolutePos(at.below()), false))).consumesAction(), "goes down");
            h.assertTrue(h.getBlockState(at).getValue(DyedBlock.COLOUR) == colour, "in its colour");
            h.assertFalse(h.getBlockEntity(at).getUpdateTag(h.getLevel().registryAccess()).contains("content"), "clients aren't told what is in it");
            if (i == 0) {
                List<ItemStack> drops = Block.getDrops(h.getBlockState(at), h.getLevel(), h.absolutePos(at), h.getBlockEntity(at));
                h.assertTrue(drops.size() == 1 && ItemStack.isSameItemSameComponents(drops.getFirst(), before), "is the same as before, not " + drops);
                present = drops.getFirst();
                h.setBlock(at, Blocks.AIR);
            }
        }
        unwrap(h, player, at);
        h.assertBlockPresent(ModBlocks.PRESENT.get(), at);
        player.setShiftKeyDown(true);
        unwrap(h, player, at);
        h.assertBlockPresent(Blocks.AIR, at);
        List<ItemEntity> items = h.getEntities(EntityType.ITEM, at, 2);
        h.assertTrue(items.size() == 1 && ItemStack.matches(items.getFirst().getItem(), sword), "the sword as it was, not " + items);
        h.succeed();
    }
}
