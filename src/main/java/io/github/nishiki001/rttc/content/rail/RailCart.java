package io.github.nishiki001.rttc.content.rail;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;

/** What our own carts have in common. */
public abstract class RailCart extends AbstractMinecart {
    protected RailCart(EntityType<?> type, Level level) {
        super(type, level);
    }

    /** What the item it is placed with carries. */
    protected void readItem(ItemStack stack) {
        setCustomName(stack.get(DataComponents.CUSTOM_NAME));
    }

    /** What the item it breaks into carries. */
    protected void writeItem(ItemStack stack) {
        stack.set(DataComponents.CUSTOM_NAME, getCustomName());
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(getDropItem());
    }

    @Override
    public void destroy(Item item) {
        kill();
        if (this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            ItemStack stack = new ItemStack(item);
            writeItem(stack);
            spawnAtLocation(stack);
        }
    }

    /** Also when somebody breaks it in creative mode, as with vanilla's carts. */
    @Override
    public void remove(RemovalReason reason) {
        if (!isRemoved() && reason.shouldDestroy() && !this.level().isClientSide) {
            dropContents();
        }
        super.remove(reason);
    }

    protected void dropContents() {}
}
