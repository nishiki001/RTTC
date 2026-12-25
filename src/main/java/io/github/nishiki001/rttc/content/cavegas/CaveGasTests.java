package io.github.nishiki001.rttc.content.cavegas;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.geothermal.SteamHoodBlockEntity;
import io.github.nishiki001.rttc.content.fluid.TankMaterial;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModFluids;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public class CaveGasTests {
    private static final BlockPos SEAM = new BlockPos(4, 1, 4);

    private static boolean gathered(GameTestHelper h) {
        return h.getBlockState(SEAM).getValue(GasSeamBlock.GATHERED);
    }

    private static ServerPlayer player(GameTestHelper h, ItemStack held) {
        ServerPlayer player = h.makeMockServerPlayerInLevel();
        player.setPos(h.absoluteVec(Vec3.atBottomCenterOf(SEAM.offset(2, 1, 0))));
        player.setItemInHand(InteractionHand.MAIN_HAND, held);
        return player;
    }

    private static void carry(GameTestHelper h, ServerPlayer player) {
        for (int i = 0; i < 10; i++) { // it only looks every ten ticks
            player.setId(player.getId() + 1);
            CaveGas.onPlayerTick(new PlayerTickEvent.Post(player));
        }
    }

    /** A torch sets it off once and hurts, but breaks nothing. A lantern doesn't, and neither does a torch when the seam is covered. */
    @GameTest(template = "empty")
    public static void torchSetsTheGasOff(GameTestHelper h) {
        h.setBlock(SEAM, ModBlocks.GAS_SEAM.get());
        h.setBlock(SEAM.north(2).above(), Blocks.GLASS);
        Cow cow = h.spawnWithNoFreeWill(EntityType.COW, SEAM.offset(0, 1, 2));
        ServerPlayer player = player(h, new ItemStack(Items.LANTERN));
        carry(h, player);
        h.assertTrue(gathered(h), "a lantern is safe");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.TORCH));
        h.setBlock(SEAM.above(), Blocks.STONE);
        carry(h, player);
        h.assertTrue(gathered(h), "covered");
        h.setBlock(SEAM.above(), ModBlocks.STEAM_HOOD.get());
        carry(h, player);
        h.assertTrue(gathered(h), "under a hood");
        h.setBlock(SEAM.above(), Blocks.AIR);
        carry(h, player);
        h.assertTrue(!gathered(h) && cow.getHealth() < cow.getMaxHealth() && cow.isAlive(), "a flash that hurts");
        h.assertBlockPresent(Blocks.GLASS, SEAM.north(2).above());
        float health = cow.getHealth();
        cow.invulnerableTime = 0;
        carry(h, player);
        h.assertTrue(cow.getHealth() == health, "only once");
        player.discard();
        h.succeed();
    }

    /** The gas gathers again, but not while a torch burns there. */
    @GameTest(template = "empty")
    public static void gasGathersAgain(GameTestHelper h) {
        h.setBlock(SEAM, ModBlocks.GAS_SEAM.get());
        BlockPos seam = h.absolutePos(SEAM);
        CaveGas.ignite(h.getLevel(), seam.north(2));
        h.assertTrue(!gathered(h) && h.getLevel().getBlockTicks().hasScheduledTick(seam, ModBlocks.GAS_SEAM.get()), "waits");
        h.setBlock(SEAM.north(2), Blocks.STONE);
        h.setBlock(SEAM.north(2).above(), Blocks.TORCH);
        h.getBlockState(SEAM).tick(h.getLevel(), seam, h.getLevel().random);
        h.assertTrue(!gathered(h), "burns off at the torch");
        h.setBlock(SEAM.north(2).above(), Blocks.AIR);
        h.getBlockState(SEAM).tick(h.getLevel(), seam, h.getLevel().random);
        h.assertTrue(gathered(h), "there again");
        h.succeed();
    }

    /** Only in the hand, and only while the gas can get out. */
    @GameTest(template = "empty")
    public static void safetyLampWarns(GameTestHelper h) {
        h.setBlock(SEAM, ModBlocks.GAS_SEAM.get());
        ItemStack lamp = ModItems.SAFETY_LAMP.toStack();
        ServerPlayer player = player(h, lamp);
        look(h, lamp, player, true);
        h.assertTrue(SafetyLampItem.isBlue(lamp) && gathered(h), "blue, and no flash");
        h.setBlock(SEAM.above(), Blocks.STONE);
        look(h, lamp, player, true);
        h.assertFalse(SafetyLampItem.isBlue(lamp), "covered");
        h.setBlock(SEAM.above(), Blocks.AIR);
        look(h, lamp, player, true);
        look(h, lamp, player, false);
        h.assertFalse(SafetyLampItem.isBlue(lamp), "not in the hand");
        player.discard();
        h.succeed();
    }

    private static void look(GameTestHelper h, ItemStack lamp, ServerPlayer player, boolean selected) {
        for (int i = 0; i < 10; i++) {
            player.setId(player.getId() + 1);
            lamp.getItem().inventoryTick(lamp, h.getLevel(), player, 0, selected);
        }
    }

    /** The same hood as for steam. An engine beside it gets nothing, a tank gets the gas. */
    @GameTest(template = "empty")
    public static void hoodCatchesGas(GameTestHelper h) {
        h.setBlock(SEAM, ModBlocks.GAS_SEAM.get());
        h.setBlock(SEAM.above(), ModBlocks.STEAM_HOOD.get());
        h.setBlock(SEAM.above().east(), ModBlocks.TANKS.get(TankMaterial.GLASS).get());
        SteamHoodBlockEntity hood = h.getBlockEntity(SEAM.above());
        h.succeedWhen(() -> {
            FluidStack gas = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(SEAM.above().east()), null).getFluidInTank(0);
            h.assertTrue(gas.is(ModFluids.PETROLEUM_GAS) && hood.outlet.getFluidInTank(0).isEmpty() && !hood.hasPressure() && !hood.takeSteam(), "gas, and no steam: " + gas);
        });
    }
}
