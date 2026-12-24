package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import javax.annotation.Nullable;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.neoforged.neoforge.items.SlotItemHandler;

/** The same for every {@link HiveTier}, with more or fewer slots. */
public class HiveMenu extends MachineMenu {
    public static final int SWARM_X = 26, FRAME_X = 62, OUTPUT_X = 98, MIDDLE_Y = 38, INVENTORY_Y = 110, CELL = 20;
    private static final int SLOT = 18, OUTPUTS_WIDE = 3, COLUMN = 3;
    /** The grand apiary has a larger screen. */
    public static final int WIDE_INVENTORY_X = 35, WIDE_INVENTORY_Y = 157;
    private static final int WIDE_SWARM_X = 21, SWARMS_APART = 29, WIDE_FRAME_X = 82, WIDE_OUTPUT_X = 140, WIDE_MIDDLE_Y = 44;

    public final HiveTier tier;
    public final HiveReport report;
    /** Null on the client. */
    @Nullable
    private final HiveBlockEntity hive;

    public HiveMenu(int id, Inventory inventory, HiveTier tier) {
        this(id, inventory, tier, new HiveInventory(tier), new SimpleContainerData(HiveReport.SIZE), null);
    }

    HiveMenu(int id, Inventory inventory, HiveTier tier, HiveInventory items, ContainerData data, @Nullable HiveBlockEntity hive) {
        super(ModMenus.HIVES.get(tier).get(), id);
        this.tier = tier;
        this.hive = hive;
        this.report = new HiveReport(data, tier);
        boolean wide = tier == HiveTier.GRAND_APIARY;
        int swarmX = wide ? WIDE_SWARM_X : SWARM_X, frameX = wide ? WIDE_FRAME_X : FRAME_X, outputX = wide ? WIDE_OUTPUT_X : OUTPUT_X;
        for (int i = 0; i < tier.swarms; i++) {
            addSlot(new HiveSlot(items, i, swarmX + i / perColumn(tier.swarms) * SWARMS_APART, top(tier, perColumn(tier.swarms)) + i % perColumn(tier.swarms) * SLOT));
        }
        for (int i = 0; i < tier.frames; i++) {
            addSlot(new HiveSlot(items, tier.swarms + i, frameX + i / perColumn(tier.frames) * SLOT, top(tier, perColumn(tier.frames)) + i % perColumn(tier.frames) * SLOT));
        }
        int output = tier.inputs();
        for (int row = 0; row < tier.rows.length; row++) {
            int count = tier.rows[row];
            for (int i = 0; i < count; i++) {
                addSlot(new HiveSlot(items, output++, outputX + (OUTPUTS_WIDE - count) * CELL / 2 + i * CELL, top(tier, tier.rows.length) + row * SLOT));
            }
        }
        addPlayerSlots(inventory, tier.inputs(), wide ? WIDE_INVENTORY_X : 8, wide ? WIDE_INVENTORY_Y : INVENTORY_Y);
        addDataSlots(data);
    }

    /** NeoForge's doesn't tell anybody when part of a stack is taken by shift-clicking. */
    private class HiveSlot extends SlotItemHandler {
        HiveSlot(HiveInventory items, int index, int x, int y) {
            super(items, index, x, y);
        }

        @Override
        public void setChanged() {
            if (HiveMenu.this.hive != null) {
                HiveMenu.this.hive.setChanged();
            }
        }
    }

    private static int perColumn(int slots) {
        return slots > COLUMN ? slots / 2 : slots;
    }

    /** See {@link GrandApiaryBlockEntity#press}. */
    @Override
    public boolean clickMenuButton(Player player, int id) {
        return this.hive instanceof GrandApiaryBlockEntity apiary && apiary.press(id);
    }

    /** Of a column with so many slots. */
    private static int top(HiveTier tier, int slots) {
        return (tier == HiveTier.GRAND_APIARY ? WIDE_MIDDLE_Y : MIDDLE_Y) - (slots - 1) * SLOT / 2;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.hive == null || Container.stillValidBlockEntity(this.hive, player);
    }
}
