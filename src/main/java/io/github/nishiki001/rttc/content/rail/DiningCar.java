package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.food.FoodConstants;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** A carriage with a larder. Whoever gets hungry anywhere on its train is served something out of it. */
public class DiningCar extends PassengerCarriage {
    static final int SLOTS = 9;
    /** In ticks, between two rounds through the train. Everybody gets one meal each time. */
    static final int ROUND = 40;

    private final SimpleContainer larder = new SimpleContainer(SLOTS) {
        @Override
        public boolean stillValid(Player player) {
            return !isRemoved() && player.canInteractWithEntity(DiningCar.this, 4);
        }

        /** For hoppers and pipes. */
        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return isFood(stack);
        }
    };
    public final IItemHandler items = new InvWrapper(this.larder);

    public DiningCar(EntityType<?> type, Level level) {
        super(type, level);
    }

    private static boolean isFood(ItemStack stack) {
        return stack.has(DataComponents.FOOD);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel && (this.tickCount + getId()) % ROUND == 0 && !this.larder.isEmpty()) {
            List<AbstractMinecart> train = Trains.trainOf(this);
            for (AbstractMinecart cart : train.isEmpty() ? List.of(this) : train) {
                for (Entity passenger : cart.getPassengers()) {
                    if (passenger instanceof Player player && player.canEat(false)) {
                        serve(player);
                    }
                }
            }
        }
    }

    /** The first thing of which nothing is wasted, or anything for somebody who can't run any more. */
    private void serve(Player player) {
        int hunger = FoodConstants.MAX_FOOD - player.getFoodData().getFoodLevel();
        boolean starves = player.getFoodData().getFoodLevel() <= FoodConstants.SPRINT_LEVEL;
        for (int slot = 0; slot < SLOTS; slot++) {
            FoodProperties food = this.larder.getItem(slot).getFoodProperties(player);
            if (food != null && (food.nutrition() <= hunger || starves)) {
                ItemStack meal = this.larder.removeItem(slot, 1);
                Component name = meal.getHoverName();
                ItemStack left = this.larder.addItem(meal.finishUsingItem(this.level(), player)); // an empty bowl
                if (!left.isEmpty()) {
                    spawnAtLocation(left);
                }
                player.displayClientMessage(Component.translatable("message.rttc.dining_car.serves", name), true);
                return;
            }
        }
    }

    /** Sneaking opens the larder. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        InteractionResult result = super.interact(player, hand);
        if (result.consumesAction() || !player.isSecondaryUseActive()) {
            return result;
        }
        if (!this.level().isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, who) -> new ChestMenu(MenuType.GENERIC_9x1, id, inventory, this.larder, 1), getDisplayName()));
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    protected void dropContents() {
        Containers.dropContents(this.level(), this, this.larder);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.DINING_CAR.get();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("larder", this.larder.createTag(registryAccess()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.larder.fromTag(tag.getList("larder", CompoundTag.TAG_COMPOUND), registryAccess());
    }
}
