package io.github.nishiki001.rttc.content.logic;

import io.github.nishiki001.rttc.registry.ModMenus;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** No slots: the program as numbers, and a button for everything that can be changed. */
public class StepControllerMenu extends AbstractContainerMenu {
    private static final int UNTIL = Program.SIDES, LENGTH = UNTIL + Program.MOST, NOW = LENGTH + 1, NUMBERS = NOW + 1;
    private static final int KINDS = Program.Until.values().length;
    /** After the buttons for the sides: three for each step, then those for all. */
    private static final int CHANGE = Program.SIDES * Program.MOST;
    public static final int RUN = CHANGE + 3 * Program.MOST, LESS = RUN + 1, MORE = LESS + 1, CLEAR = MORE + 1;

    /** Null on the client. */
    @Nullable
    private final StepControllerBlockEntity controller;
    private final ContainerData data;

    public StepControllerMenu(int containerId, Inventory inventory) {
        this(containerId, (StepControllerBlockEntity) null);
    }

    StepControllerMenu(int containerId, @Nullable StepControllerBlockEntity controller) {
        super(ModMenus.STEP_CONTROLLER.get(), containerId);
        this.controller = controller;
        this.data = controller == null ? new SimpleContainerData(NUMBERS) : new ContainerData() {
            @Override
            public int get(int index) {
                List<Program.Step> steps = controller.program().steps();
                if (index < UNTIL) {
                    return IntStream.range(0, steps.size()).map(step -> (steps.get(step).sides() >> index & 1) << step).sum();
                }
                int step = index - UNTIL;
                return index == LENGTH ? steps.size() : index == NOW ? controller.isRunning() ? controller.step() + 1 : 0
                        : step < steps.size() ? steps.get(step).until().ordinal() + KINDS * steps.get(step).time() : 0;
            }

            @Override
            public void set(int index, int value) {}

            @Override
            public int getCount() {
                return NUMBERS;
            }
        };
        addDataSlots(this.data);
    }

    public boolean isOn(int side, int step) {
        return (this.data.get(side) >> step & 1) != 0;
    }

    public Program.Until until(int step) {
        return Program.Until.values()[this.data.get(UNTIL + step) % KINDS];
    }

    /** In ticks, if it goes by time. */
    public int ticks(int step) {
        return Program.ticks(this.data.get(UNTIL + step) / KINDS);
    }

    /** 0 until the server has told it. */
    public int length() {
        return this.data.get(LENGTH);
    }

    /** The step it is at, or -1. */
    public int now() {
        return this.data.get(NOW) - 1;
    }

    public static int button(int side, int step) {
        return side * Program.MOST + step;
    }

    /** what: 0 for another way to go on, 1 for a shorter time, 2 for a longer one. */
    public static int change(int step, int what) {
        return CHANGE + step * 3 + what;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (this.controller == null || !(player.level() instanceof ServerLevel level) || button < 0 || button > CLEAR) {
            return false;
        }
        Program program = this.controller.program();
        int step = (button - CHANGE) / 3;
        if (button == RUN) {
            this.controller.turnOn(level, !this.controller.isRunning());
        } else {
            this.controller.setProgram(level, button < CHANGE ? program.flip(button % Program.MOST, button / Program.MOST)
                    : button == LESS || button == MORE ? program.resized(button == MORE ? 1 : -1)
                    : button == CLEAR ? Program.EMPTY
                    : (button - CHANGE) % 3 == 0 ? program.nextUntil(step) : program.longer(step, (button - CHANGE) % 3 == 1 ? -1 : 1));
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.controller == null || Container.stillValidBlockEntity(this.controller, player);
    }
}
