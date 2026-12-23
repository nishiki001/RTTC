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
    public static final int SWARM_X = 26, FRAME_X = 62, OUTPUT_X = 98, MIDDLE_Y = 38, INVENTORY_Y = 110;
    private static final int SLOT = 18, OUTPUTS_WIDE = 3;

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
        this.report = new HiveReport(data);
        for (int i = 0; i < tier.swarms; i++) {
            addSlot(new HiveSlot(items, i, SWARM_X, top(tier.swarms) + i * SLOT));
        }
        for (int i = 0; i < tier.frames; i++) {
            addSlot(new HiveSlot(items, tier.swarms + i, FRAME_X, top(tier.frames) + i * SLOT));
        }
        int output = tier.inputs();
        for (int row = 0; row < tier.rows.length; row++) {
            int count = tier.rows[row];
            for (int i = 0; i < count; i++) {
                addSlot(new HiveSlot(items, output++, OUTPUT_X + (OUTPUTS_WIDE - count) * SLOT / 2 + i * SLOT, top(tier.rows.length) + row * SLOT));
            }
        }
        addPlayerSlots(inventory, tier.inputs(), 8, INVENTORY_Y);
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

    /** Of a column with so many slots. */
    private static int top(int slots) {
        return MIDDLE_Y - (slots - 1) * SLOT / 2;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.hive == null || Container.stillValidBlockEntity(this.hive, player);
    }
}
