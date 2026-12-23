package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.ElectricTests;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class MoonTests {
    private static final BlockPos AT = new BlockPos(3, 1, 2);

    private MoonTests() {}

    private static MissionControlBlockEntity pad(GameTestHelper h) {
        ElectricTests.build(h, AT, ModBlocks.MISSION_CONTROL.get());
        return h.getBlockEntity(AT);
    }

    private static int left(MissionControlBlockEntity control, ItemStack stack) {
        return ItemHandlerHelper.insertItem(control.items, stack, false).getCount();
    }

    private static void parts(GameTestHelper h, MissionControlBlockEntity control) {
        h.assertTrue(left(control, new ItemStack(ModItems.STEEL_PLATE.get(), 64)) == 0 && left(control, new ItemStack(ModItems.CIRCUIT.get(), 20)) == 4 && left(control, new ItemStack(Items.DIRT)) == 1, "takes what it needs, and no more");
        for (int i = 0; i < 4; i++) {
            left(control, new ItemStack(ModItems.BATTERY.get()));
        }
        left(control, new ItemStack(ModItems.URANIUM_INGOT.get(), 4));
        h.assertTrue(control.built() == 1, "should be whole, is " + control.built());
    }

    private static void supplies(GameTestHelper h, MissionControlBlockEntity control) {
        left(control, new ItemStack(ModItems.CANNED_FOOD.get(), 8));
        left(control, new ItemStack(ModItems.COFFEE.get(), 4));
        control.energy.set(MissionControlBlockEntity.ENERGY);
        IFluidHandler hatch = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(AT.south(4)), null);
        h.assertTrue(hatch.fill(new FluidStack(ModFluids.DIESEL.source, 20_000), IFluidHandler.FluidAction.EXECUTE) == MissionControlBlockEntity.FUEL, "16 buckets of diesel at the back");
    }

    /** All the way there and back, with redstone; the rocket stays, the supplies don't. */
    @GameTest(template = "empty", timeoutTicks = 200)
    public static void rocketComesHome(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        control.launch(h.getLevel());
        h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD, "not without supplies");
        supplies(h, control);
        h.setBlock(AT.north(), Blocks.REDSTONE_BLOCK);
        h.startSequence().thenWaitUntil(() -> h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.COUNTDOWN, "should count, but " + control.describe().getString()))
                .thenExecute(() -> control.skip(200)).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.RISING && control.tank.isEmpty() && control.energy.energy() == 0, "lift-off");
                    control.skip(200);
                }).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.AWAY && control.height(0) < 0, "gone");
                    control.skip(6000);
                }).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.LANDING && control.height(0) > 100, "on its way down");
                    control.skip(200);
                }).thenExecuteAfter(2, () -> {
                    h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && control.built() == 1, "home, in one piece");
                    int rocks = 0, records = 0;
                    for (int slot = 0; slot < control.items.getSlots(); slot++) {
                        ItemStack stack = control.items.extractItem(slot, 64, false);
                        rocks += stack.is(ModItems.MOON_ROCK) ? stack.getCount() : 0;
                        records += stack.is(ModItems.RECORDS.getLast()) ? 1 : 0;
                    }
                    h.assertTrue(rocks >= 24 && rocks <= 40 && records == 1, rocks + " rocks, " + records + " records");
                    h.assertTrue(left(control, new ItemStack(ModItems.COFFEE.get(), 4)) == 0, "the coffee is gone");
                }).thenSucceed();
    }

    /** A hole in the pad stops the countdown; breaking the front gives everything back. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void damagedPadStopsTheLaunch(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        supplies(h, control);
        h.runAfterDelay(20, () -> { // until the sky is bright
            control.launch(h.getLevel());
            h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.COUNTDOWN, "should count, but " + control.describe().getString());
            h.setBlock(AT.south(1), Blocks.AIR);
            control.skip(200);
            h.runAfterDelay(2, () -> {
                h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && control.tank.getSpace() == 0, "should stop, with its fuel");
                h.setBlock(AT, Blocks.AIR);
                h.assertItemEntityCountIs(ModItems.STEEL_PLATE.get(), AT, 3, 64);
                h.assertItemEntityCountIs(ModItems.CANNED_FOOD.get(), AT, 3, 8);
                h.killAllEntities();
                h.succeed();
            });
        });
    }

    @GameTest(template = "empty")
    public static void moonBootsMakeLight(GameTestHelper h) {
        var zombie = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3));
        double before = zombie.getAttributeValue(Attributes.GRAVITY);
        zombie.setItemSlot(EquipmentSlot.FEET, ModItems.MOON_BOOTS.toStack());
        h.runAfterDelay(3, () -> {
            h.assertTrue(Math.abs(zombie.getAttributeValue(Attributes.GRAVITY) - before / 2) < 1e-6 && zombie.getAttributeValue(Attributes.SAFE_FALL_DISTANCE) == 9, "half as heavy");
            h.succeed();
        });
    }

    /** Somebody launches, goes away and comes back an hour later: it has long landed. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void rocketCatchesUp(GameTestHelper h) {
        MissionControlBlockEntity control = pad(h);
        parts(h, control);
        supplies(h, control);
        h.runAfterDelay(20, () -> {
            control.launch(h.getLevel());
            control.skip(72_000);
            h.runAfterDelay(6, () -> {
                h.assertTrue(control.phase() == MissionControlBlockEntity.Phase.ON_THE_PAD && !control.items.getStackInSlot(6).isEmpty(), "should be home, but " + control.describe().getString());
                h.succeed();
            });
        });
    }
}
