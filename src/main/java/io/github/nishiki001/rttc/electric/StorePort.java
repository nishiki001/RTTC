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
    private long receivedAt;
    private double received, loss;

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

    @Override
    public double available() {
        return this.role == Role.MACHINE ? 0 : this.store.available();
    }

    @Override
    public double wanted() {
        return this.role == Role.SOURCE ? 0 : this.store.wanted();
    }

    @Override
    public void take(double joules) {
        this.store.use(joules);
        changed();
    }

    @Override
    public void give(double joules, double lost) {
        this.store.add(joules);
        this.receivedAt = this.owner.getLevel().getGameTime();
        this.received = joules;
        this.loss = lost / (joules + lost);
        changed();
    }

    private void changed() {
        this.owner.getLevel().blockEntityChanged(this.owner.getBlockPos()); // saved, but nothing for comparators
    }

    /** In W, within the last tick. */
    public int received() {
        return this.owner.getLevel().getGameTime() - this.receivedAt <= 1 ? (int) Math.round(this.received * 20) : 0;
    }

    /** The part that got lost on its way here, from 0 to 1. */
    public double loss() {
        return this.loss;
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
