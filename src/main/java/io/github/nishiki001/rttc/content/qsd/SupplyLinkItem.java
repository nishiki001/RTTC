package io.github.nishiki001.rttc.content.qsd;

import io.github.nishiki001.rttc.content.gear.ChargedItem;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Fills up what its carrier holds out of a quantum storage device, however far away in the same world. It knows the {@link QuantumStore}, not the place, so it still
 * works after the device has moved, and no chunk has to load for it.
 */
public class SupplyLinkItem extends ChargedItem {
    public static final int CAPACITY = 500_000;
    /** Each time it fills up a stack. */
    static final int JOULES = 5_000;
    private static final int INTERVAL = 10;

    public SupplyLinkItem(Properties properties) {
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
                context.getPlayer().displayClientMessage(id == null ? storage.describe() : Component.translatable("message.rttc.supply_link.linked"), true);
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel server) {
            boolean on = !isOn(stack);
            if (on) {
                stack.set(ModDataComponents.MODE, 1);
            } else {
                stack.remove(ModDataComponents.MODE);
            }
            String problem = on ? problem(server, stack) : null;
            level.playSound(null, player.blockPosition(), SoundEvents.LEVER_CLICK, SoundSource.PLAYERS, 0.4F, on ? 1.2F : 0.8F);
            player.displayClientMessage(Component.translatable(problem != null ? problem : on ? "message.rttc.supply_link.on" : "message.rttc.supply_link.off"), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Why it can't reach the storage, or null. */
    @Nullable
    static String problem(ServerLevel level, ItemStack link) {
        UUID id = link.get(ModDataComponents.STORE);
        GlobalPos owner = id == null ? null : QuantumStore.of(level.getServer(), id).owner();
        return id == null ? "message.rttc.supply_link.first" : owner == null ? "message.rttc.supply_link.gone"
                : owner.dimension() != level.dimension() ? "message.rttc.supply_link.other_world" : null;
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
        QuantumStore store = QuantumStore.of(level.getServer(), link.get(ModDataComponents.STORE));
        LevelChunk chunk = BlockNetworks.loadedChunk(level, store.owner().pos());
        if (chunk != null && !(chunk.getBlockEntity(store.owner().pos()) instanceof QuantumStorageBlockEntity storage && storage.isWhole(level))) {
            return; // out of sight it counts as whole
        }
        int taken = store.take(held, held.getMaxStackSize() - held.getCount());
        if (taken > 0) {
            held.grow(taken);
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
        lines.add(Component.translatable(!stack.has(ModDataComponents.STORE) ? "message.rttc.supply_link.first" : isOn(stack) ? "message.rttc.supply_link.on" : "message.rttc.supply_link.off")
                .withStyle(ChatFormatting.GRAY));
    }
}
