package io.github.nishiki001.rttc.machine;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/** The chest in a vehicle: for whoever is near it, and what is in it falls out when the vehicle breaks, as with vanilla's boats. */
public final class CargoHold extends SimpleContainer {
    private static final double REACH = 8;
    private final Entity vehicle;

    public CargoHold(Entity vehicle, int size) {
        super(size);
        this.vehicle = vehicle;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.vehicle.isAlive() && player.canInteractWithEntity(this.vehicle, REACH);
    }

    /** Before the vehicle is removed. */
    public void onRemove(Entity.RemovalReason reason) {
        if (!this.vehicle.level().isClientSide && reason.shouldDestroy()) {
            Containers.dropContents(this.vehicle.level(), this.vehicle, this);
        }
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        ContainerHelper.saveAllItems(tag, getItems(), registries);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        ContainerHelper.loadAllItems(tag, getItems(), registries);
    }
}
