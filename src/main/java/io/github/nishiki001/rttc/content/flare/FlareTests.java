package io.github.nishiki001.rttc.content.flare;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class FlareTests {
    private static final int BLUE = 0x3060C0;

    private FlareTests() {}

    /** High up, lit there, down slowly, and out. Half way it is saved and goes on as before. Far above the arena, which has a ceiling. */
    @GameTest(template = "empty")
    public static void flareBurns(GameTestHelper h) {
        Flare flare = new Flare(ModEntities.FLARE.get(), h.getLevel());
        Vec3 from = h.absoluteVec(new Vec3(4, 100, 4));
        flare.setPos(from);
        flare.setDeltaMovement(0, 3, 0);
        for (int i = 0; i < Flare.CLIMB; i++) {
            h.assertFalse(flare.isBurning(), "should climb first");
            flare.tick();
        }
        double top = flare.getY() - from.y;
        h.assertTrue(flare.isBurning() && top > 30 && top < 45, "should burn high up, is at " + top);
        for (int i = 0; i < Flare.BURN / 2; i++) {
            flare.tick();
        }
        Flare loaded = new Flare(ModEntities.FLARE.get(), h.getLevel());
        loaded.load(flare.saveWithoutId(new CompoundTag()));
        for (int i = 0; i < Flare.BURN / 2 - 1; i++) {
            loaded.tick();
        }
        double left = loaded.getY() - from.y;
        h.assertTrue(!loaded.isRemoved() && left > 0 && left < top - 15, "should have sunk slowly, is at " + left);
        loaded.tick();
        h.assertTrue(loaded.isRemoved(), "should be out");
        h.succeed();
    }

    /** From the hand and from a dispenser, in its own colour. Under a roof it burns there and goes out on the floor. */
    @GameTest(template = "empty", timeoutTicks = 400)
    public static void flareIsShot(GameTestHelper h) {
        ItemStack stack = ModItems.FLARE.toStack(2);
        stack.set(DataComponents.DYED_COLOR, new DyedItemColor(BLUE, true));
        BlockPos pos = new BlockPos(5, 1, 5);
        h.setBlock(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.UP));
        h.<DispenserBlockEntity>getBlockEntity(pos).setItem(0, stack.split(1));
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        player.setPos(h.absoluteVec(new Vec3(2.5, 1, 2.5)));
        player.setXRot(-90);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(stack.isEmpty(), "should be used up");
        h.setBlock(pos.west(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(8, () -> {
            h.assertTrue(h.getEntities(ModEntities.FLARE.get()).size() == 2, "one from the hand and one from the dispenser");
            h.assertTrue(h.getEntities(ModEntities.FLARE.get()).stream().allMatch(f -> f.isBurning() && (f.colour() & 0xFFFFFF) == BLUE), "both blue, and lit at the roof");
        });
        h.succeedWhen(() -> h.assertTrue(h.getTick() > 20 && h.getEntities(ModEntities.FLARE.get()).isEmpty(), "should go out on the floor"));
    }
}
