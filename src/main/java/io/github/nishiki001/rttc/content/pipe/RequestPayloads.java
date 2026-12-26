package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What the screen of a request pipe and the server tell each other. All mean the menu that the player has open. */
public final class RequestPayloads {
    private RequestPayloads() {}

    /** How many there are now of a kind, and whether it can be made. The menu numbers the kinds in the order in which it meets them. */
    public record Entry(int id, ItemStack kind, int count, boolean made) {
        static final StreamCodec<RegistryFriendlyByteBuf, Entry> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Entry::id, ItemStack.STREAM_CODEC, Entry::kind, ByteBufCodecs.VAR_INT, Entry::count,
                ByteBufCodecs.BOOL, Entry::made, Entry::new);
    }

    /** To the client: what has changed. */
    public record Stock(int containerId, List<Entry> changed) implements CustomPacketPayload {
        public static final Type<Stock> TYPE = new Type<>(RTTC.id("request_stock"));
        static final StreamCodec<RegistryFriendlyByteBuf, Stock> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Stock::containerId, Entry.CODEC.apply(ByteBufCodecs.list()), Stock::changed, Stock::new);

        @Override
        public Type<Stock> type() {
            return TYPE;
        }
    }

    /** So many of the amount are here. */
    public record Running(ItemStack kind, int here, int amount) {
        static final StreamCodec<RegistryFriendlyByteBuf, Running> CODEC = StreamCodec.composite(ItemStack.STREAM_CODEC, Running::kind, ByteBufCodecs.VAR_INT, Running::here, ByteBufCodecs.VAR_INT, Running::amount, Running::new);

        /** Stacks have no equals. */
        boolean isSame(Running other) {
            return this.here == other.here && this.amount == other.amount && ItemStack.isSameItemSameComponents(this.kind, other.kind);
        }
    }

    /** To the client: how the orders of this pipe are doing, and why the last one wasn't taken. */
    public record Orders(int containerId, List<Running> orders, Optional<Component> refusal) implements CustomPacketPayload {
        public static final Type<Orders> TYPE = new Type<>(RTTC.id("request_orders"));
        static final StreamCodec<RegistryFriendlyByteBuf, Orders> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Orders::containerId,
                Running.CODEC.apply(ByteBufCodecs.list()), Orders::orders, ComponentSerialization.OPTIONAL_STREAM_CODEC, Orders::refusal, Orders::new);

        boolean isSame(Orders other) {
            boolean same = this.orders.size() == other.orders.size() && this.refusal.equals(other.refusal);
            for (int i = 0; same && i < this.orders.size(); i++) {
                same = this.orders.get(i).isSame(other.orders.get(i));
            }
            return same;
        }

        @Override
        public Type<Orders> type() {
            return TYPE;
        }
    }

    /** To the server: so many of that kind. With an amount of 0 it cancels the order with that number. */
    public record Order(int containerId, int id, int amount) implements CustomPacketPayload {
        public static final Type<Order> TYPE = new Type<>(RTTC.id("request_order"));
        static final StreamCodec<ByteBuf, Order> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Order::containerId, ByteBufCodecs.VAR_INT, Order::id, ByteBufCodecs.VAR_INT, Order::amount, Order::new);

        @Override
        public Type<Order> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Stock.TYPE, Stock.CODEC, (stock, context) -> {
            if (context.player().containerMenu instanceof RequestMenu menu && menu.containerId == stock.containerId) {
                menu.update(stock.changed);
            }
        }).playToClient(Orders.TYPE, Orders.CODEC, (orders, context) -> {
            if (context.player().containerMenu instanceof RequestMenu menu && menu.containerId == orders.containerId) {
                menu.update(orders);
            }
        }).playToServer(Order.TYPE, Order.CODEC, (order, context) -> {
            if (context.player().containerMenu instanceof RequestMenu menu && menu.containerId == order.containerId) {
                menu.order(order.id, order.amount);
            }
        });
    }
}
