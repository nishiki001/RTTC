package io.github.nishiki001.rttc.content.music;

import io.github.nishiki001.rttc.registry.ModMenus;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;

/** Only buttons, like the keypad: one for each place in the grid, then these. Several players can write at the same tune. */
public class SequencerMenu extends AbstractContainerMenu {
    public static final int PLAY = Tune.ROWS * Tune.STEPS, FASTER = PLAY + 1, SLOWER = PLAY + 2, CLEAR = PLAY + 3;
    private static final int PACE = Tune.ROWS, PLAYING = PACE + 1, NUMBERS = PLAYING + 1;

    /** Null on the client. */
    @Nullable
    private final SequencerBlockEntity sequencer;
    private final ContainerData data;

    public SequencerMenu(int containerId, Inventory inventory) {
        this(containerId, (SequencerBlockEntity) null);
    }

    SequencerMenu(int containerId, @Nullable SequencerBlockEntity sequencer) {
        super(ModMenus.SEQUENCER.get(), containerId);
        this.sequencer = sequencer;
        this.data = sequencer == null ? new SimpleContainerData(NUMBERS) : new ContainerData() {
            @Override
            public int get(int index) {
                return index == PLAYING ? sequencer.isPlaying() ? 1 : 0 : index == PACE ? sequencer.tune().pace() : sequencer.tune().rows().get(index);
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

    public boolean isOn(int row, int step) {
        return (this.data.get(row) >> step & 1) != 0;
    }

    /** 0 until the server has told it. */
    public int pace() {
        return this.data.get(PACE);
    }

    public boolean isPlaying() {
        return this.data.get(PLAYING) != 0;
    }

    public static int button(int row, int step) {
        return row * Tune.STEPS + step;
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (this.sequencer == null || !(player.level() instanceof ServerLevel level) || button < 0 || button > CLEAR) {
            return false;
        }
        Tune tune = this.sequencer.tune();
        switch (button) {
            case PLAY -> this.sequencer.turnOn(level, !this.sequencer.isPlaying());
            case FASTER -> this.sequencer.setTune(tune.at(tune.pace() - 1));
            case SLOWER -> this.sequencer.setTune(tune.at(tune.pace() + 1));
            case CLEAR -> this.sequencer.setTune(Tune.EMPTY.at(tune.pace()));
            default -> this.sequencer.setTune(tune.with(button / Tune.STEPS, button % Tune.STEPS));
        }
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.sequencer == null || Container.stillValidBlockEntity(this.sequencer, player);
    }
}
