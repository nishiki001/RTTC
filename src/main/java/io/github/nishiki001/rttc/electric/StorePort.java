package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Between the cables and what a block entity has stored. */
public final class StorePort implements ElectricPort {
    private static final float BANG = 1.5F;

    private final BlockEntity owner;
    private final Role role;
    private final Voltage voltage;
    private final EnergyStore store;
    private final boolean casing;
    /** In J and since when: how much came in and went out within one tick, through all of the networks that touch it. */
    private long receivedAt = -100, sentAt = -100;
    private double received, lost, sent;

    /** casing is whether a machine casing is left over when too many volts destroy it. */
    public StorePort(BlockEntity owner, Role role, Voltage voltage, EnergyStore store, boolean casing) {
        this.owner = owner;
        this.role = role;
        this.voltage = voltage;
        this.store = store;
        this.casing = casing;
    }

    @Override
    public Role role() {
        return this.role;
    }

    @Override
    public Voltage voltage() {
        return this.voltage;
    }

    /** For gauges. */
    public EnergyStore store() {
        return this.store;
    }

    @Override
    public double available() {
        return this.role == Role.MACHINE ? 0 : Math.min(this.store.available(), this.store.rate - (now() == this.sentAt ? this.sent : 0));
    }

    @Override
    public double wanted() {
        return this.role == Role.SOURCE ? 0 : Math.min(this.store.wanted(), this.store.rate - (now() == this.receivedAt ? this.received : 0));
    }

    @Override
    public void take(double joules) {
        this.store.use(joules);
        this.sent = joules + (now() == this.sentAt ? this.sent : 0);
        this.sentAt = now();
        changed();
    }

    @Override
    public void give(double joules, double lost) {
        this.store.add(joules);
        boolean more = now() == this.receivedAt;
        this.received = joules + (more ? this.received : 0);
        this.lost = lost + (more ? this.lost : 0);
        this.receivedAt = now();
        changed();
    }

    private long now() {
        return this.owner.getLevel().getGameTime();
    }

    private void changed() {
        this.owner.getLevel().blockEntityChanged(this.owner.getBlockPos()); // saved, but nothing for comparators
    }

    /** In W, within the last tick. */
    public int received() {
        return now() - this.receivedAt <= 1 ? (int) Math.round(this.received * 20) : 0;
    }

    /** The part that got lost on its way here, from 0 to 1. */
    public double loss() {
        return this.received + this.lost == 0 ? 0 : this.lost / (this.received + this.lost);
    }

    /** The machine goes, with a bang that leaves everything around it standing. */
    @Override
    public void overvoltage() {
        ServerLevel level = (ServerLevel) this.owner.getLevel();
        BlockPos pos = this.owner.getBlockPos();
        level.explode(null, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, BANG, false, Level.ExplosionInteraction.NONE);
        level.destroyBlock(pos, false);
        if (this.casing) {
            Block.popResource(level, pos, new ItemStack(ModItems.MACHINE_CASING.get()));
        }
    }
}
