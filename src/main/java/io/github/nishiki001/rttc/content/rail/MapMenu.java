package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.registry.ModMenus;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** A rail map from close up: finer than on the wall, and only drawn while somebody looks at it. */
public class MapMenu extends AbstractContainerMenu {
    /** The button for the next dimension. */
    public static final int TURN = 0;
    /** Each way, at most. */
    private static final int CELLS = 1024;
    /** In ticks. */
    private static final int TRAINS = 10, LINES = 200;
    private static final double FAR = 12;

    /** To the client: where the trains are, and the map if it has changed. */
    public record News(int containerId, Optional<RailChart> chart, List<RailChart.Moving> trains) implements CustomPacketPayload {
        public static final Type<News> TYPE = new Type<>(RTTC.id("rail_map"));
        static final StreamCodec<RegistryFriendlyByteBuf, News> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, News::containerId, ByteBufCodecs.optional(RailChart.STREAM_CODEC), News::chart,
                ByteBufCodecs.fromCodecTrusted(RailChart.Moving.CODEC.listOf()), News::trains, News::new);

        @Override
        public Type<News> type() {
            return TYPE;
        }
    }

    /** Null on the client. */
    @Nullable
    private final MapBoardBlockEntity board;
    private final Player player;
    private RailChart chart = RailChart.NONE;
    private List<RailChart.Moving> trains = List.of();
    private int ticks;

    public MapMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, null);
    }

    MapMenu(int containerId, Inventory inventory, @Nullable MapBoardBlockEntity board) {
        super(ModMenus.RAIL_MAP.get(), containerId);
        this.board = board;
        this.player = inventory.player;
    }

    public RailChart chart() {
        return this.chart;
    }

    public List<RailChart.Moving> trains() {
        return this.trains;
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (this.board != null && this.board.getLevel() instanceof ServerLevel here && this.player instanceof ServerPlayer viewer) {
            ServerLevel shown = this.board.shown(here);
            boolean other = !shown.dimension().equals(this.chart.dimension()), draws = this.ticks % LINES == 0 || other;
            if (!draws && this.ticks % TRAINS != 0) {
                this.ticks++;
                return;
            }
            Optional<RailChart> news = Optional.empty();
            if (draws) {
                RailChart chart = RailChart.draw(shown, CELLS, CELLS, this.board.getBlockPos());
                if (this.ticks == 0 || !chart.equals(this.chart)) {
                    this.chart = chart;
                    news = Optional.of(chart);
                }
            }
            this.ticks++;
            List<RailChart.Moving> trains = this.chart.trains(shown);
            if (news.isPresent() || !trains.equals(this.trains)) {
                this.trains = trains;
                PacketDistributor.sendToPlayer(viewer, new News(this.containerId, news, trains));
            }
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button == TURN && this.board != null && this.board.getLevel() instanceof ServerLevel here) {
            this.board.turnPage(here);
            return true;
        }
        return false;
    }

    /** From any part of a large one. */
    @Override
    public boolean stillValid(Player player) {
        return this.board == null || !this.board.isRemoved() && player.level() == this.board.getLevel() && player.canInteractWithBlock(this.board.getBlockPos(), FAR);
    }

    /** There are no slots. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(News.TYPE, News.CODEC, (news, context) -> {
            if (context.player().containerMenu instanceof MapMenu menu && menu.containerId == news.containerId) {
                news.chart.ifPresent(chart -> menu.chart = chart);
                menu.trains = news.trains;
            }
        });
    }
}
