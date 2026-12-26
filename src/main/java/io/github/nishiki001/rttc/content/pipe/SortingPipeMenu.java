package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Laid out like a double chest. Clicking a slot of the pipe with an item puts a picture of it there, and the item stays with the player. */
public class SortingPipeMenu extends AbstractContainerMenu {
    public static final int ROWS = Direction.values().length, SLOT = 18;
    private final Container wanted;

    /** On the client. */
    public SortingPipeMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(ROWS * SidePictures.PER_SIDE));
    }

    SortingPipeMenu(int id, Inventory inventory, Container wanted) {
        super(ModMenus.SORTING_PIPE.get(), id);
        this.wanted = wanted;
        for (int i = 0; i < wanted.getContainerSize(); i++) {
            addSlot(new Slot(wanted, i, 8 + i % 9 * SLOT, 18 + i / 9 * SLOT) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }

                @Override
                public boolean mayPickup(Player player) {
                    return false;
                }
            });
        }
        for (int i = 9; i < 36; i++) {
            addSlot(new Slot(inventory, i, 8 + i % 9 * SLOT, 140 + (i / 9 - 1) * SLOT));
        }
        for (int i = 0; i < 9; i++) {
            addSlot(new Slot(inventory, i, 8 + i * SLOT, 198));
        }
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (slot < 0 || slot >= this.wanted.getContainerSize()) {
            super.clicked(slot, button, type, player);
        } else if (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE) {
            if (this.wanted.canPlaceItem(slot, getCarried())) {
                this.wanted.setItem(slot, getCarried().copyWithCount(1));
            }
        } else if (type == ClickType.QUICK_CRAFT) {
            super.clicked(slot, button, type, player); // keeps track of dragging over other slots
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.wanted.stillValid(player);
    }
}
