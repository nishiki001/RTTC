package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.content.desk.DeskMenu;
import io.github.nishiki001.rttc.content.desk.Stock;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** A {@link SupplyLinkItem} with the storage's screen in it. */
public class StorageTabletItem extends SupplyLinkItem {
    /** To open it. */
    static final int OPENING = 10_000;

    public StorageTabletItem(Properties properties) {
        super(properties);
    }

    /** Sneaking switches the link in it off and on. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return super.use(level, player, hand);
        }
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            String problem = problem(server, stack);
            if (problem == null && EnergyItem.energy(stack) < OPENING && !player.hasInfiniteMaterials()) {
                problem = "message.rttc.storage_tablet.empty";
            }
            if (problem != null) {
                player.displayClientMessage(Component.translatable(problem), true);
                return InteractionResultHolder.fail(stack);
            }
            if (!player.hasInfiniteMaterials()) {
                EnergyItem.drain(stack, OPENING);
            }
            UUID id = stack.get(ModDataComponents.STORE);
            player.openMenu(new SimpleMenuProvider((menu, inventory, user) -> new DeskMenu(menu, inventory, new Held(id, hand)), stack.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** As long as one holds it. */
    private record Held(UUID id, InteractionHand hand) implements Stock.Source {
        @Override
        public boolean isOpenTo(Player player) {
            ItemStack stack = player.getItemInHand(this.hand);
            return stack.getItem() instanceof StorageTabletItem && this.id.equals(stack.get(ModDataComponents.STORE)) && player.level() instanceof ServerLevel level && problem(level, stack) == null;
        }

        @Nullable
        @Override
        public Stock stock(ServerLevel level) {
            return QuantumStorageBlockEntity.stock(level, this.id);
        }
    }
}
