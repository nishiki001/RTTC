package io.github.nishiki001.rttc.content.ender;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import io.github.nishiki001.rttc.content.rail.RoutingRailBlock;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class EnderTests {
    private EnderTests() {}

    /** Two crates of one colour are one; dye leads to another. The colour is used by no other test. */
    @GameTest(template = "empty")
    public static void cratesOfOneColourShare(GameTestHelper h) {
        BlockPos a = new BlockPos(1, 2, 1), b = new BlockPos(5, 2, 5);
        BlockState brown = ModBlocks.ENDER_CRATE.get().defaultBlockState().setValue(EnderBlock.COLOUR, DyeColor.BROWN);
        h.setBlock(a, brown);
        h.setBlock(b, brown);
        var there = BlockCapabilityCache.create(Capabilities.ItemHandler.BLOCK, h.getLevel(), h.absolutePos(b), Direction.UP);
        IItemHandler here = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(a), Direction.UP);
        EnderChannels.of(h.getLevel()).items(DyeColor.BROWN).clearContent();
        EnderChannels.of(h.getLevel()).items(DyeColor.LIME).clearContent();
        h.assertTrue(ItemHandlerHelper.insertItem(here, new ItemStack(Items.DIAMOND, 5), false).isEmpty() && there.getCapability().getStackInSlot(0).getCount() == 5, "should be in both");
        Player player = h.makeMockPlayer(GameType.SURVIVAL);
        ItemStack dye = new ItemStack(Items.LIME_DYE, 2);
        player.setItemInHand(InteractionHand.MAIN_HAND, dye);
        h.useBlock(b, player);
        h.assertTrue(h.getBlockState(b).getValue(EnderBlock.COLOUR) == DyeColor.LIME && dye.getCount() == 1, "should be lime now");
        h.assertTrue(there.getCapability().getStackInSlot(0).isEmpty(), "and lead somewhere else, also for pipes that know it already");
        h.assertTrue(there.getCapability().extractItem(0, 64, false).isEmpty() && here.extractItem(0, 64, false).getCount() == 5, "nothing is there twice");
        h.succeed();
    }

    @GameTest(template = "empty")
    public static void enderThingsAreSaved(GameTestHelper h) {
        var registries = h.getLevel().registryAccess();
        EnderChannels channels = EnderChannels.load(new CompoundTag(), registries);
        channels.items(DyeColor.RED).setItem(26, new ItemStack(Items.APPLE, 3));
        h.assertTrue(channels.isDirty(), "should want to be saved");
        channels.setDirty(false);
        channels.fluid(DyeColor.BLUE).fill(new FluidStack(Fluids.WATER, 99_000), IFluidHandler.FluidAction.EXECUTE);
        h.assertTrue(channels.isDirty() && channels.fluid(DyeColor.BLUE).getFluidAmount() == 16_000, "16 buckets, and saved");
        EnderChannels again = EnderChannels.load(channels.save(new CompoundTag(), registries), registries);
        h.assertTrue(again.items(DyeColor.RED).getItem(26).getCount() == 3 && again.fluid(DyeColor.BLUE).getFluidAmount() == 16_000 && again.items(DyeColor.BLUE).isEmpty(), "the same as before");
        h.succeed();
    }

    /** Taken down and placed again it has the same colour, and a white one stacks with a new one. */
    @GameTest(template = "empty")
    public static void enderTankKeepsItsColour(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 3);
        for (DyeColor colour : new DyeColor[] {DyeColor.WHITE, DyeColor.CYAN}) {
            BlockState state = ModBlocks.ENDER_TANK.get().defaultBlockState().setValue(EnderBlock.COLOUR, colour);
            h.setBlock(at, state);
            ItemStack drop = Block.getDrops(state, h.getLevel(), h.absolutePos(at), null, null, new ItemStack(Items.IRON_PICKAXE)).getFirst();
            h.assertTrue(EnderBlock.colour(drop) == colour && ItemStack.isSameItemSameComponents(drop, state.getBlock().getCloneItemStack(h.getLevel(), h.absolutePos(at), state)), "should be " + colour);
            h.assertTrue(ItemStack.isSameItemSameComponents(drop, ModItems.ENDER_TANK.toStack()) == (colour == DyeColor.WHITE), "should stack only if white");
        }
        h.succeed();
    }

    /** What has a colour says so in words, for whoever can't tell them apart. */
    @GameTest(template = "empty")
    public static void coloursAreNamed(GameTestHelper h) {
        BlockPos pos = new BlockPos(3, 2, 3);
        for (Block block : List.of(ModBlocks.ENDER_CRATE.get(), ModBlocks.ENDER_TANK.get())) {
            h.setBlock(pos, block.defaultBlockState().setValue(DyedBlock.COLOUR, DyeColor.LIGHT_BLUE));
            h.assertTrue(Described.of(h.getLevel(), h.absolutePos(pos)).getString().contains("Light Blue"), "should name its colour");
        }
        h.setBlock(pos, ModBlocks.RADIO.get());
        h.assertTrue(Described.of(h.getLevel(), h.absolutePos(pos)).getString().contains("White, White, White"), "should name its colours");
        h.setBlock(pos.below(), Blocks.STONE);
        h.setBlock(pos, ModBlocks.ROUTING_RAIL.get().defaultBlockState().setValue(RoutingRailBlock.COLOR, DyeColor.RED.getId() + 1));
        h.assertTrue(Described.of(h.getLevel(), h.absolutePos(pos)).getString().contains("Red"), "should name its colour");
        h.succeed();
    }

    /** One store for the worlds that a portal leads to, and one for each planet. */
    @GameTest(template = "empty")
    public static void enderThingsDontReachSpace(GameTestHelper h) {
        h.assertTrue(EnderChannels.keeper(Level.OVERWORLD) == Level.OVERWORLD && EnderChannels.keeper(Level.NETHER) == Level.OVERWORLD && EnderChannels.keeper(Level.END) == Level.OVERWORLD, "the same behind a portal");
        for (Planet planet : Planet.values()) {
            h.assertTrue(EnderChannels.keeper(planet.level) == planet.level, "but not on " + planet);
        }
        h.assertTrue(EnderChannels.of(h.getLevel()) == EnderChannels.of(h.getLevel().getServer().getLevel(Level.NETHER)), "really the same");
        h.succeed();
    }
}
