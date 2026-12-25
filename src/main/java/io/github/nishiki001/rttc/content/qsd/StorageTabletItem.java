package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.content.desk.DeskMenu;
import io.github.nishiki001.rttc.content.desk.Stock;
import io.github.nishiki001.rttc.content.gear.ChargedItem;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * The screen of a quantum storage device in one's hand, however far away in the same world. It also fills up what its carrier holds. It knows the {@link QuantumStore},
 * not the place, so it still works after the device has moved, and no chunk has to load for it.
 */
public class StorageTabletItem extends ChargedItem {
    public static final int CAPACITY = 500_000;
    /** Each time it fills up a stack. */
    static final int JOULES = 5_000;
    /** To open the storage. */
    static final int OPENING = 10_000;
    private static final int INTERVAL = 10;

    public StorageTabletItem(Properties properties) {
        super(CAPACITY, properties);
    }

    private static boolean isOn(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.MODE, 0) > 0;
    }

    /** First, because the terminal would open its screen. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (!(context.getLevel().getBlockEntity(context.getClickedPos()) instanceof QuantumStorageBlockEntity storage)) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            UUID id = storage.id(level);
            if (id != null) {
                stack.set(ModDataComponents.STORE, id);
                stack.set(ModDataComponents.MODE, 1);
                level.playSound(null, context.getClickedPos(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
            }
            if (context.getPlayer() != null) {
                context.getPlayer().displayClientMessage(id == null ? storage.describe() : Component.translatable("message.rttc.storage_tablet.linked"), true);
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    /** Sneaking switches off and on whether it fills up the hands. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive()) {
            return toggle(level, player, stack);
        }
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
            player.openMenu(new SimpleMenuProvider((menu, inventory, user) -> new DeskMenu(ModMenus.QUANTUM_STORAGE.get(), menu, inventory, new Held(id, hand)), stack.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static InteractionResultHolder<ItemStack> toggle(Level level, Player player, ItemStack stack) {
        if (level instanceof ServerLevel server) {
            boolean on = !isOn(stack);
            if (on) {
                stack.set(ModDataComponents.MODE, 1);
            } else {
                stack.remove(ModDataComponents.MODE);
            }
            String problem = on ? problem(server, stack) : null;
            level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.4F, on ? 1.2F : 0.8F);
            player.displayClientMessage(Component.translatable(problem != null ? problem : on ? "message.rttc.storage_tablet.on" : "message.rttc.storage_tablet.off"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Why it can't reach the storage, or null. */
    @Nullable
    static String problem(ServerLevel level, ItemStack link) {
        UUID id = link.get(ModDataComponents.STORE);
        GlobalPos owner = id == null ? null : QuantumStore.of(level.getServer(), id).owner();
        return id == null ? "message.rttc.storage_tablet.first" : owner == null ? "message.rttc.storage_tablet.gone"
                : owner.dimension() != level.dimension() ? "message.rttc.storage_tablet.other_world" : null;
    }

    /** Not while a chest is open, or one could empty the storage into it. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity holder, int slot, boolean selected) {
        if (level instanceof ServerLevel server && (level.getGameTime() + holder.getId()) % INTERVAL == 0 && isOn(stack) && holder instanceof Player player && player.isAlive()
                && !player.hasInfiniteMaterials() && player.containerMenu == player.inventoryMenu) {
            for (InteractionHand hand : InteractionHand.values()) {
                fill(server, stack, player.getItemInHand(hand));
            }
        }
    }

    /** Only what is used up by hand, once less than half of it is left. */
    private static boolean wants(ItemStack held) {
        return !held.isEmpty() && held.getCount() * 2 < held.getMaxStackSize()
                && (held.getItem() instanceof BlockItem || held.getItem() instanceof ProjectileItem || held.has(DataComponents.FOOD) || held.is(ModTags.RESTOCKED));
    }

    static void fill(ServerLevel level, ItemStack link, ItemStack held) {
        if (!wants(held) || EnergyItem.energy(link) < JOULES || problem(level, link) != null) {
            return;
        }
        Stock stock = QuantumStorageBlockEntity.stock(level, link.get(ModDataComponents.STORE));
        ItemStack taken = stock == null ? ItemStack.EMPTY : stock.take(held.copyWithCount(1), held.getMaxStackSize() - held.getCount());
        if (!taken.isEmpty()) {
            held.grow(taken.getCount());
            EnergyItem.drain(link, JOULES);
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return isOn(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(Component.translatable(!stack.has(ModDataComponents.STORE) ? "message.rttc.storage_tablet.first" : isOn(stack) ? "message.rttc.storage_tablet.on" : "message.rttc.storage_tablet.off")
                .withStyle(ChatFormatting.GRAY));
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
