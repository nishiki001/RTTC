package io.github.nishiki001.rttc.content.bank;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.field.ProjectorBlockEntity;
import io.github.nishiki001.rttc.content.freezer.CryostatBlockEntity;
import io.github.nishiki001.rttc.content.storm.LightningTowerBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(RTTC.MODID)
@PrefixGameTestTemplate(false)
public final class BankTests {
    private static final BlockPos AT = new BlockPos(3, 2, 1), LEFT = AT.west(), RIGHT = AT.east();
    private static final int MJ = 1_000_000;

    private BankTests() {}

    /** The small one, with a terminal at each side of the controller. */
    private static BatteryBankBlockEntity bank(GameTestHelper h) {
        BatteryBankBlock.SIZES.getFirst().forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block().get()));
        h.setBlock(LEFT, ModBlocks.BANK_TERMINAL.get());
        h.setBlock(RIGHT, ModBlocks.BANK_TERMINAL.get());
        h.setBlock(AT, ModBlocks.BATTERY_BANK.get());
        BatteryBankBlockEntity bank = h.getBlockEntity(AT);
        bank.look();
        return bank;
    }

    /** Placed the way a player does it, so that they connect. */
    private static void cable(GameTestHelper h, Block cable, BlockPos... places) {
        for (BlockPos pos : places) {
            h.setBlock(pos, Block.updateFromNeighbourShapes(cable.defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
        }
    }

    /** A strike of the largest tower goes through a superconducting cable at once, but only a cold one. */
    @GameTest(template = "empty", timeoutTicks = 150)
    public static void coldCableCarriesAStrike(GameTestHelper h) {
        BatteryBankBlockEntity bank = bank(h);
        BlockPos near = LEFT.west(), next = near.south(), end = next.south(), cryo = near.west();
        h.setBlock(end, ModBlocks.LIGHTNING_TOWER.get());
        h.setBlock(cryo, ModBlocks.CRYOSTAT.get());
        cable(h, ModBlocks.SUPERCONDUCTING_CABLE.get(), near, next);
        LightningTowerBlockEntity tower = h.getBlockEntity(end);
        CryostatBlockEntity cryostat = h.getBlockEntity(cryo);
        tower.energy.set(12 * MJ);
        h.runAfterDelay(25, () -> {
            h.assertTrue(bank.energy.energy() == 0, "too warm");
            cryostat.inlet.fill(new FluidStack(ModFluids.LIQUID_NITROGEN, 5), IFluidHandler.FluidAction.EXECUTE);
        });
        h.runAfterDelay(65, () -> {
            h.assertTrue(Math.abs(bank.energy.energy() - 12 * MJ) < 1 && tower.energy.energy() < 1, "all of it, without a loss: " + bank.energy.energy());
            h.assertTrue(cryostat.inlet.getFluidInTank(0).getAmount() < 5, "that takes nitrogen");
        });
        h.runAfterDelay(120, () -> {
            h.assertTrue(cryostat.inlet.getFluidInTank(0).getAmount() == 1, "1 mB for each block, and the last one isn't enough for both");
            tower.energy.set(MJ);
        });
        h.runAfterDelay(140, () -> {
            h.assertTrue(tower.energy.energy() == MJ, "warm again");
            h.succeed();
        });
    }

    /** Two terminals on the same cables sell nothing twice, and ordinary cables get no more than they can take. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void terminalsShareTheBank(GameTestHelper h) {
        BatteryBankBlockEntity bank = bank(h);
        h.<BankTerminalBlockEntity>getBlockEntity(LEFT).setVoltage(Voltage.HIGH);
        h.<BankTerminalBlockEntity>getBlockEntity(RIGHT).setVoltage(Voltage.HIGH);
        BlockPos user = AT.north().above();
        h.setBlock(user, ModBlocks.PROJECTOR.get());
        cable(h, ModBlocks.INSULATED_COPPER_CABLE.get(), LEFT.north(), AT.north(), RIGHT.north());
        cable(h, ModBlocks.INSULATED_COPPER_CABLE.get(), LEFT.north(), AT.north());
        ProjectorBlockEntity projector = h.getBlockEntity(user);
        BankTerminalBlockEntity terminal = h.getBlockEntity(LEFT);
        bank.energy.set(1000);
        h.assertTrue(terminal.port().available() == 500, "half of it each");
        h.runAfterDelay(40, () -> {
            h.assertTrue(ElectricNetworks.at(h.getLevel(), h.absolutePos(AT.north())).size() == 3, "one network");
            double got = projector.energy.energy();
            h.assertTrue(got > 900 && got <= 1000 && bank.energy.energy() < 50, "should get what there was, and got " + got);
            bank.energy.set(10 * MJ);
            h.assertTrue(terminal.port().available() == BankTerminalBlockEntity.WATTS / 20.0, "with a limit");
            h.succeed();
        });
    }

    /** Better cells hold more. While one is missing nothing goes in or out, but nothing is lost either, and the controller takes it along. */
    @GameTest(template = "empty")
    public static void bankAddsUpItsCells(GameTestHelper h) {
        BatteryBankBlockEntity bank = bank(h);
        BankTerminalBlockEntity terminal = h.getBlockEntity(LEFT);
        h.assertTrue(bank.energy.capacity() == 18 * MJ, "18 cells, " + bank.energy.capacity());
        bank.energy.set(18 * MJ);
        BlockPos cell = AT.above();
        h.setBlock(cell, Blocks.AIR);
        bank.look();
        h.assertTrue(terminal.port().store() == null && terminal.superPort.available() == 0 && terminal.superPort.wanted() == 0, "out of order");
        h.assertTrue(bank.energy.energy() == 18 * MJ, "but it keeps it");
        h.setBlock(cell, ModBlocks.LITHIUM_CELL.get());
        bank.look();
        h.assertTrue(bank.energy.capacity() == 21 * MJ && terminal.superPort.wanted() == 3 * MJ / 2.0, "lithium holds four times as much");
        h.assertTrue(bank.collectComponents().getOrDefault(ModDataComponents.ENERGY.get(), 0) == 18 * MJ, "goes along in the item");
        var tag = bank.saveWithoutMetadata(h.getLevel().registryAccess());
        bank.energy.set(0);
        bank.loadWithComponents(tag, h.getLevel().registryAccess());
        h.assertTrue(bank.energy.energy() == 18 * MJ && bank.energy.capacity() == 21 * MJ, "is saved");
        h.setBlock(AT, Blocks.AIR);
        h.assertTrue(terminal.superPort.available() == 0, "without its bank");
        int before = 0;
        for (MultiblockPattern size : BatteryBankBlock.SIZES) {
            h.assertTrue(size.materials().get(ModBlocks.SODIUM_CELL.get()) == before + 18, "18 more each");
            before += 18;
        }
        h.succeed();
    }
}
