package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ShulkerBoxSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;

/** Vanilla's, over the contents of a stack in the hand. That stack can't be moved while it is open. */
public class BackpackMenu extends ChestMenu {
    private static final int SIZE = 9 * BackpackItem.ROWS;
    private static final int OFFHAND_BUTTON = 40; // in a SWAP click

    /** Written back at every change, so that nothing is lost however the menu closes. */
    private static final class Contents extends SimpleContainer {
        private final ItemStack backpack;
        private final InteractionHand hand;

        Contents(ItemStack backpack, InteractionHand hand) {
            super(SIZE);
            this.backpack = backpack;
            this.hand = hand;
            BackpackItem.contents(backpack).copyInto(getItems());
        }

        @Override
        public void setChanged() {
            super.setChanged();
            this.backpack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
        }

        @Override
        public boolean stillValid(Player player) {
            return player.getItemInHand(this.hand) == this.backpack;
        }
    }

    private final int lockedButton;

    BackpackMenu(int id, Inventory inventory, ItemStack backpack, InteractionHand hand) {
        this(id, inventory, new Contents(backpack, hand), hand);
    }

    /** On the client. */
    public BackpackMenu(int id, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(id, inventory, new SimpleContainer(SIZE), data.readEnum(InteractionHand.class));
    }

    private BackpackMenu(int id, Inventory inventory, Container contents, InteractionHand hand) {
        super(ModMenus.BACKPACK.get(), id, inventory, contents, BackpackItem.ROWS);
        this.lockedButton = hand == InteractionHand.MAIN_HAND ? inventory.selected : OFFHAND_BUTTON;
    }

    /** Called by ChestMenu's constructor. */
    @Override
    protected Slot addSlot(Slot slot) {
        if (!(slot.container instanceof Inventory inventory)) {
            return super.addSlot(new ShulkerBoxSlot(slot.container, slot.getContainerSlot(), slot.x, slot.y));
        }
        boolean locked = slot.getContainerSlot() == inventory.selected && slot.getItem().getItem() instanceof BackpackItem;
        return super.addSlot(!locked ? slot : new Slot(inventory, slot.getContainerSlot(), slot.x, slot.y) {
            @Override
            public boolean mayPickup(Player player) {
                return false;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (type != ClickType.SWAP || button != this.lockedButton) {
            super.clicked(slot, button, type, player);
        }
    }
}
