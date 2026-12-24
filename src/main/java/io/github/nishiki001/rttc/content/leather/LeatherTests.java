package io.github.nishiki001.rttc.content.leather;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.KineticMaterial;
import io.github.nishiki001.rttc.kinetic.KineticStatus;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.minecraft.world.level.material.Fluids;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class LeatherTests {
    private static final String EMPTY = "empty";
    private static final BlockPos WHEEL = new BlockPos(2, 3, 4), SHAFT = WHEEL.east(), VAT = SHAFT.east();

    private LeatherTests() {}

    /** One water wheel under a waterfall, a shaft and the vat. */
    private static AgitatedVatBlockEntity poweredVat(GameTestHelper h) {
        h.setBlock(WHEEL, ModBlocks.WATER_WHEEL.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_AXIS, Direction.Axis.X));
        BlockPos spring = WHEEL.offset(0, 2, 1);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            h.setBlock(spring.relative(side), Blocks.STONE);
        }
        h.setBlock(spring, Blocks.WATER);
        h.setBlock(SHAFT, ModBlocks.SHAFTS.get(KineticMaterial.WOOD).get().defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
        h.setBlock(VAT, ModBlocks.AGITATED_VAT.get());
        return h.getBlockEntity(VAT);
    }

    private static void fill(AgitatedVatBlockEntity vat, int buckets, int agent, int flesh) {
        vat.tank.fill(new FluidStack(Fluids.WATER, buckets * 1000), IFluidHandler.FluidAction.EXECUTE);
        MachineFilling.insert(vat.items, new ItemStack(ModItems.TANNING_AGENT.get(), agent), false);
        MachineFilling.insert(vat.items, new ItemStack(Items.ROTTEN_FLESH, flesh), false);
    }

    /** Skips most of the ten minutes. */
    private static void setProgress(GameTestHelper h, AgitatedVatBlockEntity vat, int progress) {
        CompoundTag tag = vat.saveWithoutMetadata(h.getLevel().registryAccess());
        tag.putInt("progress", progress);
        vat.loadWithComponents(tag, h.getLevel().registryAccess());
    }

    private static int progress(GameTestHelper h, AgitatedVatBlockEntity vat) {
        return vat.saveWithoutMetadata(h.getLevel().registryAccess()).getInt("progress");
    }

    private static int count(AgitatedVatBlockEntity vat, int slot) {
        return vat.items.getStackInSlot(slot).getCount();
    }

    private static String status(GameTestHelper h) {
        return ((TranslatableContents) KineticStatus.describe(h.getLevel(), h.absolutePos(VAT)).getContents()).getKey();
    }

    /** 9 hides take 3 of the 4 buckets. */
    @GameTest(template = EMPTY, timeoutTicks = 300)
    public static void vatMakesLeather(GameTestHelper h) {
        AgitatedVatBlockEntity vat = poweredVat(h);
        fill(vat, 4, 4, 3);
        h.assertTrue(vat.demand() == 0 && vat.canSeal(), "should need nothing while open");
        vat.setSealed(true);
        h.runAfterDelay(100, () -> {
            h.assertTrue(progress(h, vat) > 0 && vat.demand() == AgitatedVatBlockEntity.POWER, "should be working");
            h.assertTrue(status(h).equals("message.rttc.agitated_vat.working"), "should tell how far it is, got " + status(h));
            setProgress(h, vat, AgitatedVatBlockEntity.TICKS - 20);
        });
        h.runAfterDelay(140, () -> {
            h.assertBlockProperty(VAT, AgitatedVatBlock.SEALED, false);
            h.assertTrue(vat.items.getStackInSlot(AgitatedVatBlockEntity.RESULT).is(Items.LEATHER) && count(vat, AgitatedVatBlockEntity.RESULT) == 3, "should be 3 leather");
            h.assertTrue(count(vat, AgitatedVatBlockEntity.HIDES) == 0 && count(vat, AgitatedVatBlockEntity.AGENT) == 1 && vat.tank.getFluidAmount() == 1000,
                    "should use 3 tanning agents and 3 buckets");
            h.assertFalse(vat.canSeal(), "the leather must come out first");
            h.succeed();
        });
    }

    /** Without power it only waits, however long that takes. */
    @GameTest(template = EMPTY, timeoutTicks = 500)
    public static void vatWaitsForPower(GameTestHelper h) {
        AgitatedVatBlockEntity vat = poweredVat(h);
        fill(vat, 1, 1, 1);
        vat.setSealed(true);
        BlockState shaft = h.getBlockState(SHAFT);
        int[] before = {0};
        h.runAfterDelay(100, () -> {
            setProgress(h, vat, 3000);
            h.setBlock(SHAFT, Blocks.AIR);
        });
        h.runAfterDelay(110, () -> before[0] = progress(h, vat));
        h.runAfterDelay(250, () -> {
            h.assertTrue(progress(h, vat) == before[0] && before[0] >= 3000 && vat.isSealed(), "should wait with the lid on, at " + progress(h, vat));
            h.setBlock(SHAFT, shaft);
        });
        h.runAfterDelay(300, () -> {
            h.assertTrue(progress(h, vat) > before[0], "should go on");
            h.succeed();
        });
    }

    @GameTest(template = EMPTY)
    public static void sealedVatIsClosed(GameTestHelper h) {
        h.setBlock(VAT, ModBlocks.AGITATED_VAT.get());
        AgitatedVatBlockEntity vat = h.getBlockEntity(VAT);
        fill(vat, 9, 9, 99);
        h.assertTrue(vat.tank.getFluidAmount() == 4000 && count(vat, AgitatedVatBlockEntity.AGENT) == 4 && count(vat, AgitatedVatBlockEntity.HIDES) == 4,
                "should take 4 of everything");
        var items = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, vat.getBlockPos(), Direction.UP);
        var water = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, vat.getBlockPos(), Direction.UP);
        h.assertTrue(items.extractItem(AgitatedVatBlockEntity.HIDES, 1, false).isEmpty(), "hoppers must not take the ingredients");
        vat.setSealed(true);
        h.assertTrue(water.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "the lid should keep the water in");
        vat.setSealed(false);
        h.assertTrue(water.drain(1000, IFluidHandler.FluidAction.EXECUTE).getAmount() == 1000, "and let it out when open");
        h.succeed();
    }

    /** Filling, sealing and emptying it by hand, as a player does. */
    @GameTest(template = EMPTY)
    public static void vatWorksByHand(GameTestHelper h) {
        h.setBlock(VAT, ModBlocks.AGITATED_VAT.get());
        AgitatedVatBlockEntity vat = h.getBlockEntity(VAT);
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        click(h, player, new ItemStack(Items.WATER_BUCKET));
        h.assertTrue(vat.tank.getFluidAmount() == 1000 && player.getMainHandItem().is(Items.BUCKET), "should empty the bucket");
        click(h, player, new ItemStack(ModItems.TANNING_AGENT.get(), 6));
        h.assertTrue(player.getMainHandItem().getCount() == 2, "should take 4 tanning agents");
        h.assertFalse(vat.canSeal(), "no flesh yet");
        click(h, player, new ItemStack(Items.ROTTEN_FLESH, 2));
        h.assertTrue(vat.canSeal(), "has all it needs");
        vat.setSealed(true);
        BlockPos pos = h.absolutePos(VAT);
        h.assertTrue(h.getLevel().getBlockState(pos).useItemOn(new ItemStack(Items.WATER_BUCKET), h.getLevel(), player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)).consumesAction(), "a bucket must not be poured over the lid");
        h.assertTrue(vat.tank.getFluidAmount() == 1000, "nor into it");
        vat.setSealed(false);
        player.getAbilities().instabuild = true;
        ItemStack creative = new ItemStack(Items.ROTTEN_FLESH, 2);
        click(h, player, creative);
        h.assertTrue(creative.getCount() == 2 && vat.items.getStackInSlot(AgitatedVatBlockEntity.HIDES).getCount() == 4
                && vat.items.getStackInSlot(AgitatedVatBlockEntity.HIDES) != creative, "a creative player keeps their own stack");
        h.destroyBlock(VAT);
        for (Item left : new Item[] {ModItems.TANNING_AGENT.get(), Items.ROTTEN_FLESH}) {
            h.assertItemEntityPresent(left, VAT, 2);
        }
        h.succeed();
    }

    /** The way the game does it: the item first, then the block. */
    private static void click(GameTestHelper h, Player player, ItemStack stack) {
        player.getInventory().setItem(player.getInventory().selected, stack);
        BlockPos pos = h.absolutePos(VAT);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        BlockState state = h.getLevel().getBlockState(pos);
        if (!state.useItemOn(stack, h.getLevel(), player, InteractionHand.MAIN_HAND, hit).consumesAction()) {
            state.useWithoutItem(h.getLevel(), player, hit);
        }
    }

    /** With hoppers for everything, one batch follows the other without a click, but only if somebody has asked for that. */
    @GameTest(template = "empty", timeoutTicks = 700)
    public static void vatSealsItself(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        h.setBlock(at, ModBlocks.AGITATED_VAT.get());
        AgitatedVatBlockEntity vat = h.getBlockEntity(at);
        fill(vat, 2, 1, 1);
        h.startSequence().thenExecuteAfter(120, () -> {
            h.assertFalse(vat.isSealed(), "nobody has asked for it");
            vat.setAutomatic(true);
            fill(vat, 1, 1, 1);
        }).thenExecuteAfter(50, () -> h.assertFalse(vat.isSealed(), "gives hoppers some time"))
                .thenWaitUntil(() -> h.assertTrue(vat.isSealed(), "closes by itself"))
                .thenExecute(() -> {
                    vat.setSealed(false);
                    vat.items.setStackInSlot(AgitatedVatBlockEntity.RESULT, new ItemStack(Items.LEATHER));
                })
                .thenExecuteAfter(120, () -> h.assertFalse(vat.isSealed(), "not on top of the leather"))
                .thenExecute(vat::takeResult)
                .thenWaitUntil(() -> h.assertTrue(vat.isSealed(), "goes on when a hopper has taken it"))
                .thenSucceed();
    }
}
