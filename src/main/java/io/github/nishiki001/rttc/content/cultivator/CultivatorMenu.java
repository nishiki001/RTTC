package io.github.nishiki001.rttc.content.cultivator;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.SlotItemHandler;

/** The four plans lie in their quarters of the field. */
public class CultivatorMenu extends MachineMenu {
    public static final int HEIGHT = 226, FIELD_X = 46, FIELD_Y = 19, FIELD_SIZE = 88;
    private static final int NEAR = 13, FAR = 59, FERTILIZER_X = 147, FERTILIZER_Y = 55, OUTPUT_Y = 112;

    private final CultivatorInventory items;
    private final ContainerData data;
    /** Null on the client. */
    @Nullable
    private final CultivatorBlockEntity cultivator;

    public CultivatorMenu(int id, Inventory inventory) {
        this(id, inventory, new CultivatorInventory(() -> {}), new SimpleContainerData(CultivatorBlockEntity.DATA_SIZE), null);
    }

    CultivatorMenu(int id, Inventory inventory, CultivatorInventory items, ContainerData data, @Nullable CultivatorBlockEntity cultivator) {
        super(ModMenus.CULTIVATOR.get(), id);
        this.items = items;
        this.data = data;
        this.cultivator = cultivator;
        for (int i = 0; i < Field.QUARTERS; i++) {
            addSlot(new PlanSlot(i, FIELD_X + (i % 2 == 0 ? NEAR : FAR), FIELD_Y + (i < 2 ? NEAR : FAR)));
        }
        addSlot(new OwnSlot(CultivatorInventory.FERTILIZER, FERTILIZER_X, FERTILIZER_Y));
        for (int i = 0; i < CultivatorInventory.OUTPUTS; i++) {
            addSlot(new OwnSlot(CultivatorInventory.OUTPUT + i, 8 + i * 18, OUTPUT_Y));
        }
        addPlayerSlots(inventory, CultivatorInventory.OUTPUT, 8, HEIGHT - 82);
        addDataSlots(data);
    }

    private class OwnSlot extends SlotItemHandler {
        OwnSlot(int index, int x, int y) {
            super(CultivatorMenu.this.items, index, x, y);
        }

        @Override
        public void setChanged() { // NeoForge's tells nobody when part of a stack is taken by shift-clicking
            if (CultivatorMenu.this.cultivator != null) {
                CultivatorMenu.this.cultivator.setChanged();
            }
        }
    }

    /** If a player empties it, nothing more is planted there; if the machine does, it waits for more. */
    private class PlanSlot extends OwnSlot {
        PlanSlot(int index, int x, int y) {
            super(index, x, y);
        }

        @Override
        public void onTake(Player player, ItemStack stack) {
            super.onTake(player, stack);
            if (!hasItem()) {
                CultivatorMenu.this.items.forget(getSlotIndex());
            }
        }
    }

    /** Seeds go to where they are planted already, or else to one quarter without a plan. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = this.slots.get(index).getItem();
        if (index < CultivatorInventory.SLOTS || Plan.of(stack.getItem()) == null) {
            return super.quickMoveStack(player, index);
        }
        Item item = stack.getItem();
        boolean planned = false;
        for (int i = 0; i < Field.QUARTERS; i++) {
            if (plan(i) == item) {
                planned = true;
                moveItemStackTo(stack, i, i + 1, false);
            }
        }
        for (int i = 0; i < Field.QUARTERS && !planned; i++) {
            planned = plan(i) == Items.AIR && moveItemStackTo(stack, i, i + 1, false);
        }
        this.slots.get(index).setChanged();
        return ItemStack.EMPTY;
    }

    /** A double click collects from everywhere, which would end plans. */
    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return !(slot instanceof PlanSlot);
    }

    /** A click with an empty hand also takes a plan away that is only remembered. */
    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (slot >= 0 && slot < Field.QUARTERS && type == ClickType.PICKUP && getCarried().isEmpty() && !this.slots.get(slot).hasItem()) {
            this.items.forget(slot);
        }
        super.clicked(slot, button, type, player);
    }

    /** Air if there is none. */
    public Item plan(int quarter) {
        return BuiltInRegistries.ITEM.byId(this.data.get(CultivatorBlockEntity.DATA_PLANS + quarter));
    }

    /** Null if there is no plan. */
    @Nullable
    public Plan kind(int quarter) {
        return isForWood(quarter) ? Plan.FOREST : Plan.of(plan(quarter));
    }

    public boolean isForWood(int quarter) {
        return (this.data.get(CultivatorBlockEntity.DATA_WOOD) >> quarter & 1) != 0;
    }

    /** The button is the number of the quarter: whether its fruit trees are picked or cut. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        return button >= 0 && button < Field.QUARTERS && this.items.switchWood(button);
    }

    public boolean lacksSeeds(int quarter) {
        return (this.data.get(CultivatorBlockEntity.DATA_PROBLEMS) >> 2 * quarter & 1) != 0;
    }

    public boolean isFull(int quarter) {
        return (this.data.get(CultivatorBlockEntity.DATA_PROBLEMS) >> 2 * quarter & 2) != 0;
    }

    /** From 0 to 1. */
    public float energy() {
        return level(CultivatorBlockEntity.DATA_ENERGY);
    }

    public float water() {
        return level(CultivatorBlockEntity.DATA_WATER);
    }

    /** How much is left of the last fertilizer. */
    public float fertilizer() {
        return level(CultivatorBlockEntity.DATA_FED);
    }

    private float level(int index) {
        return (float) this.data.get(index) / CultivatorBlockEntity.PERCENT;
    }

    /** In blocks, from one side to the other. */
    public int width() {
        return this.data.get(CultivatorBlockEntity.DATA_WIDTH);
    }

    public CultivatorBlockEntity.State state() {
        return CultivatorBlockEntity.State.values()[this.data.get(CultivatorBlockEntity.DATA_STATE)];
    }

    @Override
    public boolean stillValid(Player player) {
        return this.cultivator == null || Container.stillValidBlockEntity(this.cultivator, player);
    }
}
