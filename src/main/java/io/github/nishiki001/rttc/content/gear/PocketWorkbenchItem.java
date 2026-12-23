package io.github.nishiki001.rttc.content.gear;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A crafting table to take along. */
public class PocketWorkbenchItem extends Item {
    public PocketWorkbenchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> new CraftingMenu(id, inventory, ContainerLevelAccess.create(level, p.blockPosition())) {
                @Override
                public boolean stillValid(Player user) {
                    return user.isAlive() && (user.getInventory().contains(stack -> stack.is(PocketWorkbenchItem.this)) || getCarried().is(PocketWorkbenchItem.this));
                }
            }, Component.translatable("container.crafting")));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }
}
