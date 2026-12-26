package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Where players order things. They come into the chest next to it. */
public class RequestPipeBlockEntity extends ConsumerPipeBlockEntity implements MenuProvider {
    /** Orders at a time. */
    static final int ORDERS = 6;
    /** That one can choose from. */
    private static final int PLACES = 64;

    public RequestPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.REQUEST_PIPE.get(), pos, state);
    }

    /** Null, or why it can't be had. */
    @Nullable
    Component order(ServerLevel level, ItemStack kind, int amount) {
        PipeNetwork network = network(level);
        if (network == null || !hasInventory(level) || orders().size() >= ORDERS) {
            return text(network == null ? "not_loaded" : !hasInventory(level) ? "no_chest" : "busy");
        }
        PipePlan plan = new PipePlan(level, network, this, kind, amount);
        if (!plan.works()) {
            return plan.missing();
        }
        long order = level.random.nextLong();
        plan.start(order);
        await(order, kind, amount);
        return null;
    }

    /** The request pipes that things can be sent to from here, this one first, then the nearest. */
    List<RequestPipeBlockEntity> places(ServerLevel level) {
        PipeNetwork network = network(level);
        return network == null ? List.of(this) : network.stations(RequestPipeBlockEntity.class).stream().filter(pipe -> pipe == this || pipe.hasInventory(level))
                .sorted(Comparator.comparingDouble(pipe -> pipe.worldPosition.distSqr(this.worldPosition))).limit(PLACES).toList();
    }

    /** What stands next to it, by the name that a player gave it, or by where it is. */
    Component place(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (inventory(level, side) != null) {
                BlockPos pos = this.worldPosition.relative(side);
                return level.getBlockEntity(pos) instanceof Nameable named && named.hasCustomName() ? named.getCustomName()
                        : Component.translatable("gui.rttc.request_pipe.place", level.getBlockState(pos).getBlock().getName(), pos.getX(), pos.getY(), pos.getZ());
            }
        }
        return getDisplayName();
    }

    /** By their numbers, the oldest first. */
    Map<Long, RequestPayloads.Running> orders() {
        Map<Long, RequestPayloads.Running> orders = new LinkedHashMap<>();
        for (Want want : wants()) {
            orders.put(want.order, new RequestPayloads.Running(want.kind, want.amount - want.left, want.amount));
        }
        return orders;
    }

    void cancel(ServerLevel level, int number) {
        List<Long> orders = new ArrayList<>(orders().keySet());
        if (number >= 0 && number < orders.size()) {
            PipeNetwork network = PipeNetworks.at(level, this.worldPosition);
            if (network != null) {
                network.cancel(orders.get(number));
            }
            forget(orders.get(number));
        }
    }

    @Override
    public Component describe() {
        return !(this.level instanceof ServerLevel server) || !hasInventory(server) ? text("no_chest") : wants().isEmpty() ? text("no_orders")
                : text("waits", wants().getFirst().left, wants().getFirst().kind.getHoverName());
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new RequestMenu(id, inventory, this);
    }
}
