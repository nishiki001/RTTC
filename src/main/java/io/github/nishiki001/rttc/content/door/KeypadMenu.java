package io.github.nishiki001.rttc.content.door;

import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Only buttons, sent the way vanilla's enchanting table does it. The server keeps what was typed; the client hears how much it is. */
public class KeypadMenu extends AbstractContainerMenu {
    /** After those for the digits 0 to 9. */
    public static final int CLEAR = 10, ENTER = 11;
    /** Digits. */
    public static final int LONGEST = 8;
    /** What it asks for. */
    public static final int NEW = 0, CODE = 1, WRONG = 2;

    /** Null on the client. */
    @Nullable
    private final KeypadBlockEntity keypad;
    private final DataSlot length = addDataSlot(DataSlot.standalone()), state = addDataSlot(DataSlot.standalone());
    private String typed = "";

    public KeypadMenu(int containerId, Inventory inventory) {
        this(containerId, (KeypadBlockEntity) null);
    }

    KeypadMenu(int containerId, @Nullable KeypadBlockEntity keypad) {
        super(ModMenus.KEYPAD.get(), containerId);
        this.keypad = keypad;
        this.state.set(keypad == null || keypad.hasCode() ? CODE : NEW);
    }

    public int length() {
        return this.length.get();
    }

    public int state() {
        return this.state.get();
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (this.keypad == null || button < 0 || button > ENTER) {
            return false;
        }
        if (button == ENTER) {
            enter(player);
        } else {
            type(button == CLEAR ? "" : this.typed.length() < LONGEST ? this.typed + button : this.typed);
            if (this.state.get() == WRONG) {
                this.state.set(CODE);
            }
        }
        return true;
    }

    private void type(String typed) {
        this.typed = typed;
        this.length.set(typed.length());
    }

    private void enter(Player player) {
        if (this.typed.isEmpty()) {
            return;
        }
        if (!this.keypad.hasCode()) {
            if (player.mayBuild()) {
                this.keypad.setCode(this.typed);
                player.displayClientMessage(Component.translatable("message.rttc.keypad.set"), true);
                player.closeContainer();
            }
        } else if (this.keypad.enter(this.typed)) {
            player.closeContainer();
        } else {
            this.state.set(WRONG);
        }
        type("");
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.keypad == null || Container.stillValidBlockEntity(this.keypad, player);
    }
}
