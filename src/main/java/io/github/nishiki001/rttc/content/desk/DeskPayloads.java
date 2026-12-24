package io.github.nishiki001.rttc.content.desk;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What a desk's screen and the server tell each other. All mean the menu that the player has open. */
public final class DeskPayloads {
    private DeskPayloads() {}

    /** How many there are now of a kind. The menu numbers the kinds in the order in which it meets them. */
    public record Entry(int id, ItemStack kind, int count) {
        static final StreamCodec<RegistryFriendlyByteBuf, Entry> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Entry::id, ItemStack.STREAM_CODEC, Entry::kind, ByteBufCodecs.VAR_INT, Entry::count, Entry::new);
    }

    /** To the client: what has changed. */
    public record Stock(int containerId, List<Entry> changed) implements CustomPacketPayload {
        public static final Type<Stock> TYPE = new Type<>(RTTC.id("desk_stock"));
        static final StreamCodec<RegistryFriendlyByteBuf, Stock> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Stock::containerId, Entry.CODEC.apply(ByteBufCodecs.list()), Stock::changed, Stock::new);

        @Override
        public Type<Stock> type() {
            return TYPE;
        }
    }

    public enum Action {
        TAKE_STACK, TAKE_HALF, TAKE_HOME, PUT_ALL, PUT_ONE
    }

    /** To the server: a click on a kind. The number doesn't matter when something is put in. */
    public record Click(int containerId, int id, Action action) implements CustomPacketPayload {
        public static final Type<Click> TYPE = new Type<>(RTTC.id("desk_click"));
        static final StreamCodec<ByteBuf, Click> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Click::containerId, ByteBufCodecs.VAR_INT, Click::id,
                ByteBufCodecs.idMapper(ByIdMap.continuous(Action::ordinal, Action.values(), ByIdMap.OutOfBoundsStrategy.ZERO), Action::ordinal), Click::action, Click::new);

        @Override
        public Type<Click> type() {
            return TYPE;
        }
    }

    /** To the client: the numbers of the kinds that can be ordered with how many of each are kept, and what there is to say about an order. */
    public record Orders(int containerId, Map<Integer, Integer> orderable, Optional<Component> text, boolean running) implements CustomPacketPayload {
        public static final Type<Orders> TYPE = new Type<>(RTTC.id("desk_orders"));
        static final StreamCodec<RegistryFriendlyByteBuf, Orders> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Orders::containerId,
                ByteBufCodecs.map(HashMap::new, ByteBufCodecs.VAR_INT, ByteBufCodecs.VAR_INT), Orders::orderable, ComponentSerialization.OPTIONAL_STREAM_CODEC, Orders::text,
                ByteBufCodecs.BOOL, Orders::running, Orders::new);

        @Override
        public Type<Orders> type() {
            return TYPE;
        }
    }

    /** To the server: have so many made, or always keep that many. Making 0 cancels the order that is running, whatever the kind. */
    public record Order(int containerId, int id, int amount, boolean keep) implements CustomPacketPayload {
        public static final Type<Order> TYPE = new Type<>(RTTC.id("desk_order"));
        static final StreamCodec<ByteBuf, Order> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Order::containerId, ByteBufCodecs.VAR_INT, Order::id, ByteBufCodecs.VAR_INT, Order::amount,
                ByteBufCodecs.BOOL, Order::keep, Order::new);

        @Override
        public Type<Order> type() {
            return TYPE;
        }
    }

    /** To the server: lay out this crafting recipe. */
    public record Fill(int containerId, ResourceLocation recipe) implements CustomPacketPayload {
        public static final Type<Fill> TYPE = new Type<>(RTTC.id("desk_fill"));
        static final StreamCodec<ByteBuf, Fill> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Fill::containerId, ResourceLocation.STREAM_CODEC, Fill::recipe, Fill::new);

        @Override
        public Type<Fill> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(Stock.TYPE, Stock.CODEC, (stock, context) -> {
            if (context.player().containerMenu instanceof DeskMenu menu && menu.containerId == stock.containerId) {
                menu.update(stock.changed);
            }
        }).playToClient(Orders.TYPE, Orders.CODEC, (orders, context) -> {
            if (context.player().containerMenu instanceof DeskMenu menu && menu.containerId == orders.containerId) {
                menu.update(orders);
            }
        }).playToServer(Order.TYPE, Order.CODEC, (order, context) -> {
            if (context.player().containerMenu instanceof DeskMenu menu && menu.containerId == order.containerId) {
                menu.order(order.id, order.amount, order.keep);
            }
        }).playToServer(Click.TYPE, Click.CODEC, (click, context) -> {
            if (context.player().containerMenu instanceof DeskMenu menu && menu.containerId == click.containerId) {
                menu.click(click.id, click.action);
            }
        }).playToServer(Fill.TYPE, Fill.CODEC, (fill, context) -> {
            if (context.player().containerMenu instanceof DeskMenu menu && menu.containerId == fill.containerId) {
                menu.fill(fill.recipe);
            }
        });
    }
}
