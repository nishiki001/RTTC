package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.function.IntFunction;
import net.minecraft.world.item.ItemStack;

/**
 * What the parts in a reactor do together. Every fuel rod heats more the more rods and reflectors touch it, and every channel that touches it carries some of that away.
 * What is left over heats up the reactor. The same on both sides, so that the screen can show it.
 */
public final class ReactorCore {
    public enum Part { NONE, FUEL_ROD, CHANNEL, REFLECTOR }

    /** Places in a row, and rows, of the largest reactor. Smaller ones use the middle of it, so a core stays where it is when its reactor grows. */
    public static final int WIDTH = 7, SIZE = WIDTH * WIDTH;
    /** Heat of a rod by itself, and as much again for each neighbour. */
    public static final int ROD_HEAT = 4;
    /** What a channel takes from each rod beside it. */
    public static final int COOLING = 6;

    private final Part[] parts = new Part[SIZE];
    private final int[] excess = new int[SIZE];
    private int heat, totalExcess;

    /** Counted row by row, from the back left. */
    public ReactorCore(IntFunction<ItemStack> places) {
        for (int i = 0; i < SIZE; i++) {
            this.parts[i] = part(places.apply(i));
        }
        for (int i = 0; i < SIZE; i++) {
            if (this.parts[i] == Part.FUEL_ROD) {
                int column = i % WIDTH;
                Part[] around = {column > 0 ? this.parts[i - 1] : Part.NONE, column < WIDTH - 1 ? this.parts[i + 1] : Part.NONE,
                        i >= WIDTH ? this.parts[i - WIDTH] : Part.NONE, i < SIZE - WIDTH ? this.parts[i + WIDTH] : Part.NONE};
                int made = ROD_HEAT, cooling = 0;
                for (Part part : around) {
                    made += part == Part.FUEL_ROD || part == Part.REFLECTOR ? ROD_HEAT : 0;
                    cooling += part == Part.CHANNEL ? COOLING : 0;
                }
                this.heat += made;
                this.excess[i] = Math.max(0, made - cooling);
                this.totalExcess += this.excess[i];
            }
        }
    }

    /** Where a place in the core of a reactor of this width is in the largest one. */
    public static int place(int width, int row, int column) {
        int edge = (WIDTH - width) / 2;
        return (row + edge) * WIDTH + column + edge;
    }

    /** Whether a reactor of this width has this place. */
    public static boolean has(int width, int place) {
        return Math.abs(place % WIDTH - WIDTH / 2) <= width / 2 && Math.abs(place / WIDTH - WIDTH / 2) <= width / 2;
    }

    private static Part part(ItemStack stack) {
        return stack.is(ModItems.FUEL_ROD) ? Part.FUEL_ROD : stack.is(ModItems.COOLANT_CHANNEL) ? Part.CHANNEL : stack.is(ModItems.NEUTRON_REFLECTOR) ? Part.REFLECTOR : Part.NONE;
    }

    public static boolean fits(ItemStack stack) {
        return part(stack) != Part.NONE;
    }

    public Part part(int place) {
        return this.parts[place];
    }

    /** What all rods make in a second. */
    public int heat() {
        return this.heat;
    }

    /** What the channels don't carry away of that. */
    public int excess() {
        return this.totalExcess;
    }

    /** The same for the rod at this place. */
    public int excess(int place) {
        return this.excess[place];
    }

    /** What becomes steam. */
    public int cooled() {
        return this.heat - this.totalExcess;
    }
}
