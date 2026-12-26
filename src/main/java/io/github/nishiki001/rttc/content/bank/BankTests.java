package io.github.nishiki001.rttc.content.bank;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.field.ProjectorBlockEntity;
import io.github.nishiki001.rttc.content.storm.LightningTowerBlockEntity;
import io.github.nishiki001.rttc.electric.Cooling;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
        BatteryBankBlock.size(3, 2).forEach(AT, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block().get()));
        h.setBlock(LEFT, ModBlocks.ENERGY_HATCH.get());
        h.setBlock(RIGHT, ModBlocks.ENERGY_HATCH.get());
        h.setBlock(AT, ModBlocks.BATTERY_BANK.get());
        BatteryBankBlockEntity bank = h.getBlockEntity(AT);
        bank.look();
        return bank;
    }

    /** Placed the way a player does it, so that they connect. */
    public static void cable(GameTestHelper h, Block cable, BlockPos... places) {
        for (BlockPos pos : places) {
            h.setBlock(pos, Block.updateFromNeighbourShapes(cable.defaultBlockState(), h.getLevel(), h.absolutePos(pos)));
        }
    }

    /** A strike of the largest tower goes through a cold superconducting cable while it lasts, and warms it. A warm one carries nothing, and too much makes it warm. */
    @GameTest(template = "empty", timeoutTicks = 150)
    public static void coldCableCarriesAStrike(GameTestHelper h) {
        BatteryBankBlockEntity bank = bank(h);
        BlockPos near = LEFT.west(), next = near.south(), end = next.south();
        h.setBlock(end, ModBlocks.LIGHTNING_TOWER.get());
        cable(h, ModBlocks.SUPERCONDUCTING_CABLE.get(), near, next);
        LightningTowerBlockEntity tower = h.getBlockEntity(end);
        struck(h, tower, 12 * MJ, 100);
        h.runAfterDelay(25, () -> {
            h.assertTrue(bank.energy.energy() == 0, "too warm");
            cooling(h, next).remember(h.getLevel().getGameTime(), Cooling.COLDEST);
            struck(h, tower, 12 * MJ, LightningTowerBlockEntity.BURST);
        });
        int over = 25 + LightningTowerBlockEntity.BURST + 2;
        h.runAfterDelay(over, () -> {
            h.assertTrue(Math.abs(bank.energy.energy() - 12 * MJ) < 1 && tower.energy.energy() < 1, "all of it, without a loss: " + bank.energy.energy());
            double kelvin = cooling(h, next).kelvin(h.getLevel().getGameTime());
            h.assertTrue(kelvin > Cooling.COLDEST + 5 && kelvin < Cooling.CRITICAL, "which warms it: " + kelvin);
            struck(h, tower, 4 * MJ, 2); // 80 MW
        });
        h.runAfterDelay(over + 5, () -> {
            h.assertTrue(Math.abs(bank.energy.energy() - 12 * MJ) < 1, "too much for it, so nothing gets through: " + bank.energy.energy());
            h.assertTrue(cooling(h, next).kelvin(h.getLevel().getGameTime()) > Cooling.CRITICAL, "and it isn't superconducting any more");
            h.succeed();
        });
    }

    /** As a strike of a tower does it, for other tests. */
    public static void struck(GameTestHelper h, LightningTowerBlockEntity tower, double joules, int left) {
        CompoundTag tag = tower.saveCustomOnly(h.getLevel().registryAccess());
        tag.putDouble("energy", joules);
        tag.putInt("left", left);
        tower.loadCustomOnly(tag, h.getLevel().registryAccess());
    }

    public static Cooling cooling(GameTestHelper h, BlockPos cable) {
        return ElectricNetworks.at(h.getLevel(), h.absolutePos(cable)).cooling();
    }

    /** Two energyHatches on the same cables sell nothing twice, and ordinary cables get no more than they can take. */
    @GameTest(template = "empty", timeoutTicks = 100)
    public static void terminalsShareTheBank(GameTestHelper h) {
        BatteryBankBlockEntity bank = bank(h);
        h.<EnergyHatchBlockEntity>getBlockEntity(LEFT).setVoltage(Voltage.HIGH);
        h.<EnergyHatchBlockEntity>getBlockEntity(RIGHT).setVoltage(Voltage.HIGH);
        BlockPos user = AT.north().above();
        h.setBlock(user, ModBlocks.PROJECTOR.get());
        cable(h, ModBlocks.INSULATED_COPPER_CABLE.get(), LEFT.north(), AT.north(), RIGHT.north());
        cable(h, ModBlocks.INSULATED_COPPER_CABLE.get(), LEFT.north(), AT.north());
        ProjectorBlockEntity projector = h.getBlockEntity(user);
        EnergyHatchBlockEntity terminal = h.getBlockEntity(LEFT);
        bank.energy.set(1000);
        h.assertTrue(terminal.port().available() == 500, "half of it each");
        h.runAfterDelay(40, () -> {
            h.assertTrue(ElectricNetworks.at(h.getLevel(), h.absolutePos(AT.north())).size() == 3, "one network");
            double got = projector.energy.energy();
            h.assertTrue(got > 900 && got <= 1000 && bank.energy.energy() < 50, "should get what there was, and got " + got);
            bank.energy.set(10 * MJ);
            h.assertTrue(terminal.port().available() == EnergyHatchBlockEntity.WATTS / 20.0, "with a limit");
            h.succeed();
        });
    }

    /** Better cells hold more. While one is missing nothing goes in or out, but nothing is lost either, and the controller takes it along. */
    @GameTest(template = "empty")
    public static void bankAddsUpItsCells(GameTestHelper h) {
        BatteryBankBlockEntity bank = bank(h);
        EnergyHatchBlockEntity terminal = h.getBlockEntity(LEFT);
        h.assertTrue(bank.energy.capacity() == 18 * MJ, "18 cells, " + bank.energy.capacity());
        bank.energy.set(18 * MJ);
        BlockPos cell = AT.above();
        h.setBlock(cell, Blocks.AIR);
        bank.look();
        h.assertTrue(terminal.port().store() == null && terminal.superPort().available() == 0 && terminal.superPort().wanted() == 0, "out of order");
        h.assertTrue(bank.energy.energy() == 18 * MJ, "but it keeps it");
        h.setBlock(cell, ModBlocks.LITHIUM_CELL.get());
        bank.look();
        h.assertTrue(bank.energy.capacity() == 21 * MJ && terminal.superPort().wanted() == 3 * MJ / 2.0, "lithium holds four times as much");
        h.setBlock(cell, ModBlocks.NIOBIUM_CELL.get());
        bank.look();
        h.assertTrue(bank.energy.capacity() == 33 * MJ && bank.energy.energy() == 18 * MJ, "niobium four times as much again");
        h.setBlock(cell, ModBlocks.LITHIUM_CELL.get());
        bank.look();
        h.assertTrue(bank.collectComponents().getOrDefault(ModDataComponents.BANK_ENERGY.get(), 0L) == 18 * MJ, "goes along in the item");
        var tag = bank.saveWithoutMetadata(h.getLevel().registryAccess());
        bank.energy.set(0);
        bank.loadWithComponents(tag, h.getLevel().registryAccess());
        h.assertTrue(bank.energy.energy() == 18 * MJ && bank.energy.capacity() == 21 * MJ, "is saved");
        h.setBlock(AT, Blocks.AIR);
        h.assertTrue(terminal.superPort().available() == 0, "without its bank");
        h.succeed();
    }

    /** Three widths, any height, and all kinds of cells together. A row more or less, and it goes on with what fits. */
    @GameTest(template = "empty")
    public static void bankGrowsRowByRow(GameTestHelper h) {
        BlockPos at = new BlockPos(3, 2, 0);
        for (int width : BatteryBankBlock.WIDTHS) {
            h.assertTrue(BatteryBankBlock.size(width, 5).materials().get(ModBlocks.SODIUM_CELL.get()) == 5 * width * width, width + " wide");
        }
        BatteryBankBlock.size(5, 1).forEach(at, Direction.NORTH, (pos, part) -> h.setBlock(pos, part.block().get()));
        h.setBlock(at, ModBlocks.BATTERY_BANK.get());
        BatteryBankBlockEntity bank = h.getBlockEntity(at);
        bank.look();
        h.assertTrue(bank.isWhole() && bank.energy.capacity() == 25 * MJ, "one row, " + bank.energy.capacity());
        bank.energy.set(25 * MJ);
        BlockPos.betweenClosed(at.offset(-2, 2, 0), at.offset(2, 2, 4)).forEach(pos -> h.setBlock(pos, ModBlocks.NIOBIUM_CELL.get()));
        bank.look();
        h.assertTrue(!bank.isWhole() && bank.energy.energy() == 25 * MJ, "without its roof");
        BlockPos.betweenClosed(at.offset(-2, 3, 0), at.offset(2, 3, 4)).forEach(pos -> h.setBlock(pos, ModBlocks.MACHINE_CASING.get()));
        bank.look();
        h.assertTrue(bank.isWhole() && bank.energy.capacity() == 425.0 * MJ && bank.energy.energy() == 25 * MJ, "a row of niobium on top, " + bank.energy.capacity());
        BlockPos outside = at.offset(2, 1, 4);
        h.setBlock(outside, Blocks.AIR);
        bank.look();
        h.assertTrue(!bank.isWhole() && bank.energy.capacity() == 425.0 * MJ, "a cell is missing: not a smaller bank, although there is one inside");
        h.setBlock(outside, ModBlocks.LITHIUM_CELL.get());
        bank.look();
        h.assertTrue(bank.isWhole() && bank.energy.capacity() == 428.0 * MJ, "whole again");
        BatteryBankBlock.size(5, 2).forEach(at, Direction.NORTH, (pos, part) -> {
            if (Math.abs(pos.getX() - at.getX()) > 1 || pos.getZ() - at.getZ() > 2) {
                h.setBlock(pos, Blocks.AIR);
            }
        });
        bank.look();
        h.assertTrue(bank.isWhole() && bank.energy.capacity() == 153.0 * MJ && bank.energy.energy() == 25 * MJ, "a smaller one, when all that was around it is gone: " + bank.energy.capacity());
        BatteryBankBlockEntity loaded = new BatteryBankBlockEntity(h.absolutePos(at), bank.getBlockState());
        bank.energy.resize(7L * 7 * BatteryBankBlock.MOST_ROWS * BatteryCellBlock.NIOBIUM);
        bank.energy.set(bank.energy.capacity());
        loaded.applyComponents(bank.collectComponents(), DataComponentPatch.EMPTY);
        h.assertTrue(loaded.energy.energy() == 7.0 * 7 * BatteryBankBlock.MOST_ROWS * BatteryCellBlock.NIOBIUM, "the largest one goes along whole, " + loaded.energy.energy());
        h.succeed();
    }
}
