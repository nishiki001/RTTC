package io.github.nishiki001.rttc.content.moon;

import net.minecraft.world.item.Items;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidType;

/** What differs between the rockets. The order matches {@link MissionControlBlock#SIZES}. */
public enum Rocket {
    SMALL(List.of(
            new Need(ModItems.STEEL_PLATE, 64), new Need(ModItems.CIRCUIT, 16), new Need(ModItems.BATTERY, 4), new Need(ModItems.URANIUM_INGOT, 4),
            new Need(ModItems.CANNED_FOOD, 8), new Need(ModItems.COFFEE, 4)),
            4, 16 * FluidType.BUCKET_VOLUME, 0, 1_000_000, 20_000, 1, 9, 1.0F, 2, 6, new int[] {0}, 24, 17, 4, 5, 0, 0, 0, 0, "moon_rocket_"),
    LARGE(List.of(
            new Need(ModItems.TITANIUM_PLATE, 32), new Need(ModItems.STEEL_PLATE, 32), new Need(ModItems.CIRCUIT, 16), new Need(ModItems.BATTERY, 8), new Need(ModItems.URANIUM_INGOT, 4),
            new Need(ModItems.CANNED_FOOD, 16), new Need(ModItems.COFFEE, 8)),
            5, 32 * FluidType.BUCKET_VOLUME, 32 * FluidType.BUCKET_VOLUME, 4_000_000, 50_000, 4, FreightHolds.SIZE, 1.5F, 3, 9, new int[] {-1, 1}, 48, 33, 8, 9, 2, 3, 48, 17, "large_rocket_");

    /** Parts are needed once, the rest for each flight. */
    public record Need(Supplier<? extends Item> item, int count) {}

    /** Enough slots for the largest load plus the record on the first flight, without freight. */
    static final int CARGO = 6;

    public final List<Need> needs;
    public final int parts;
    /** In mB. */
    public final int fuel, oxygen;
    /** In joules and watts. */
    public final int energy, watts;
    public final int seats;
    /** Stacks out of the return capsule. */
    final int freight;
    public final float scale;
    /** Blocks behind Mission Control to the pad middle, and how high its towers are. */
    public final int padBack, padHeight;
    /** Sideways offsets of the fluid hatches along the back edge. */
    final int[] hatches;
    private final int rocks, moreRocks, cheese, moreCheese, crystals, moreCrystals, dust, moreDust;
    public final String modelPrefix;

    Rocket(List<Need> needs, int parts, int fuel, int oxygen, int energy, int watts, int seats, int freight, float scale, int padBack, int padHeight, int[] hatches,
            int rocks, int moreRocks, int cheese, int moreCheese, int crystals, int moreCrystals, int dust, int moreDust, String modelPrefix) {
        this.needs = needs;
        this.parts = parts;
        this.fuel = fuel;
        this.oxygen = oxygen;
        this.energy = energy;
        this.watts = watts;
        this.seats = seats;
        this.freight = freight;
        this.scale = scale;
        this.padBack = padBack;
        this.padHeight = padHeight;
        this.hatches = hatches;
        this.rocks = rocks;
        this.moreRocks = moreRocks;
        this.cheese = cheese;
        this.moreCheese = moreCheese;
        this.crystals = crystals;
        this.moreCrystals = moreCrystals;
        this.dust = dust;
        this.moreDust = moreDust;
        this.modelPrefix = modelPrefix;
    }

    public static Rocket bySize(int size) {
        Rocket[] all = values();
        return all[Mth.clamp(size, 0, all.length - 1)];
    }

    /** Which need slot takes this item, or -1. */
    int slotOf(Item item) {
        for (int i = 0; i < this.needs.size(); i++) {
            if (this.needs.get(i).item().get() == item) {
                return i;
            }
        }
        return -1;
    }

    /** Height above the pad floor where the cabin window sits. */
    double cabin() {
        return 2.0 * this.scale;
    }

    /** Sideways from the middle of the cabin for this seat. */
    double seatOffset(int seat) {
        return this.seats == 1 ? 0 : seat % 2 == 0 ? -0.4 : 0.4;
    }

    /** From the middle of the cabin to the back: two sit in front, two behind them. */
    double seatBack(int seat) {
        return this.seats == 1 ? 0 : seat < 2 ? -0.4 : 0.4;
    }

    /** Only the large one gets further than the moon. */
    boolean reaches(Planet planet) {
        return planet == Planet.MOON || this == LARGE;
    }

    /** What comes back from a flight. Never niobium or star crystals: for those somebody has to go there. */
    List<ItemStack> cargo(Planet from, RandomSource random, boolean firstFlight) {
        List<ItemStack> out = new ArrayList<>();
        if (from == Planet.MARS) {
            add(out, ModItems.MARS_STONE.get(), this.rocks + random.nextInt(this.moreRocks));
            add(out, Items.ICE, this.cheese + random.nextInt(this.moreCheese));
            return out;
        }
        if (from == Planet.BELT) {
            add(out, ModItems.ASTEROID_STONE.get(), this.rocks + random.nextInt(this.moreRocks));
            add(out, Items.RAW_IRON, this.cheese + random.nextInt(this.moreCheese));
            return out;
        }
        add(out, ModItems.MOON_ROCK.get(), this.rocks + random.nextInt(this.moreRocks));
        add(out, ModItems.MOON_CHEESE.get(), this.cheese + random.nextInt(this.moreCheese));
        if (this.crystals > 0) {
            add(out, ModItems.MOON_CRYSTAL.get(), this.crystals + random.nextInt(this.moreCrystals));
        }
        if (this.dust > 0) {
            add(out, ModItems.MOON_DUST.get(), this.dust + random.nextInt(this.moreDust));
        }
        if (firstFlight) {
            out.add(ModItems.RECORDS.getLast().toStack());
        }
        return out;
    }

    private static void add(List<ItemStack> out, Item item, int count) {
        int max = item.getDefaultMaxStackSize();
        for (int left = count; left > 0; left -= max) {
            out.add(new ItemStack(item, Math.min(left, max)));
        }
    }
}
