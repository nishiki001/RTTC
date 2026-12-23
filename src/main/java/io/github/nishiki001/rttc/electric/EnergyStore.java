package io.github.nishiki001.rttc.electric;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/** Joules, with a limit for what goes in and out in a tick. */
public final class EnergyStore {
    public final double rate;
    private double capacity, energy;
    private boolean open = true;

    public EnergyStore(double capacity, double rate) {
        this.capacity = capacity;
        this.rate = rate;
    }

    public double capacity() {
        return this.capacity;
    }

    /** What has no room any more is gone. */
    public void resize(double capacity) {
        this.capacity = capacity;
        set(this.energy);
    }

    public double energy() {
        return this.energy;
    }

    public void set(double joules) {
        this.energy = Mth.clamp(joules, 0, this.capacity);
    }

    /** Whether it wants more at all. */
    public void setOpen(boolean open) {
        this.open = open;
    }

    /** Whether something that fills it should go on, or begin again once it is half empty; not on and off all the time. */
    public boolean needsMore(boolean filling) {
        return this.energy < this.capacity * (filling ? 1 : 0.5);
    }

    public void save(CompoundTag tag) {
        tag.putDouble("energy", this.energy);
    }

    public void load(CompoundTag tag) {
        set(tag.getDouble("energy"));
    }

    public double available() {
        return Math.min(this.rate, this.energy);
    }

    public double wanted() {
        return Math.min(this.rate, room());
    }

    /** What would still go in, however fast. */
    double room() {
        return this.open ? this.capacity - this.energy : 0;
    }

    public void add(double joules) {
        set(this.energy + joules);
    }

    /** Takes up to this much out and returns how much that was. */
    public double use(double joules) {
        double used = Math.min(joules, this.energy);
        this.energy -= used;
        return used;
    }
}
