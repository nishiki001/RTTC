package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.workbench.WorkbenchBlockEntity.Pattern;
import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** All that can be had over the pipes. Only looks while somebody has it open. */
public class RequestMenu extends MachineMenu {
    public static final int STOCK_X = 77, STOCK_Y = 19;
    public static final int MOST = PipePlan.MOST, ORDERS = RequestPipeBlockEntity.ORDERS;
    /** Ticks from one look to the next. */
    private static final int LOOKS = 10;
    private static final int IN_ONE_MESSAGE = 200;

    /** Null on the client. */
    @Nullable
    private final RequestPipeBlockEntity pipe;
    private final Player player;
    /** By number: on the server what the client knows, on the client what it was told. */
    private final List<RequestPayloads.Entry> kinds = new ArrayList<>();
    private final Object2IntMap<ItemStack> ids = ItemCounts.create();
    private RequestPayloads.Orders orders = new RequestPayloads.Orders(0, List.of(), Optional.empty());
    private List<RequestPayloads.Place> places = List.of();
    @Nullable
    private Component note;
    private int untilLook, updates;

    /** On the client. */
    public RequestMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, null);
    }

    RequestMenu(int containerId, Inventory inventory, @Nullable RequestPipeBlockEntity pipe) {
        super(ModMenus.REQUEST_PIPE.get(), containerId);
        this.pipe = pipe;
        this.player = inventory.player;
        addPlayerSlots(inventory, 0, STOCK_X, 122); // to look at what one has
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (--this.untilLook < 0 && this.pipe != null && this.player instanceof ServerPlayer user) {
            this.untilLook = LOOKS;
            show(user);
        }
    }

    private void show(ServerPlayer user) {
        List<RequestPayloads.Entry> changed = look(user.serverLevel());
        RequestPayloads.Orders before = this.orders;
        this.orders = new RequestPayloads.Orders(this.containerId, List.copyOf(this.pipe.orders().values()), Optional.ofNullable(this.note));
        for (int i = 0; i < changed.size(); i += IN_ONE_MESSAGE) {
            PacketDistributor.sendToPlayer(user, new RequestPayloads.Stock(this.containerId, List.copyOf(changed.subList(i, Math.min(changed.size(), i + IN_ONE_MESSAGE)))));
        }
        List<RequestPayloads.Place> now = this.pipe.places(user.serverLevel()).stream().map(pipe -> new RequestPayloads.Place(pipe.getBlockPos(), pipe.place(user.serverLevel()))).toList();
        if (!now.equals(this.places)) {
            this.places = now;
            PacketDistributor.sendToPlayer(user, new RequestPayloads.Places(this.containerId, now));
        }
        if (!this.orders.isSame(before)) {
            PacketDistributor.sendToPlayer(user, this.orders);
        }
    }

    /** Returns what is different from the last time. */
    List<RequestPayloads.Entry> look(ServerLevel level) {
        PipeNetwork network = PipeNetworks.at(level, this.pipe.getBlockPos());
        Object2IntMap<ItemStack> stock = network == null ? ItemCounts.create() : network.stock(this.pipe), made = ItemCounts.create();
        if (network != null) {
            network.reserved().object2IntEntrySet().forEach(entry -> ItemCounts.add(stock, entry.getKey(), -Math.min(entry.getIntValue(), stock.getInt(entry.getKey()))));
            for (CraftingPipeBlockEntity other : network.stations(CraftingPipeBlockEntity.class)) {
                Pattern pattern = other.pattern(level);
                if (pattern != null) {
                    ItemCounts.add(made, pattern.result(), 1);
                }
            }
        }
        List<RequestPayloads.Entry> changed = new ArrayList<>();
        stock.keySet().forEach(this::learn);
        made.keySet().forEach(this::learn);
        for (int id = 0; id < this.kinds.size(); id++) {
            RequestPayloads.Entry before = this.kinds.get(id), now = new RequestPayloads.Entry(id, before.kind(), stock.getInt(before.kind()), made.containsKey(before.kind()));
            if (now.count() != before.count() || now.made() != before.made()) {
                this.kinds.set(id, now);
                changed.add(now);
            }
        }
        return changed;
    }

    private void learn(ItemStack kind) {
        if (!this.ids.containsKey(kind)) {
            this.ids.put(kind, this.kinds.size());
            this.kinds.add(new RequestPayloads.Entry(this.kinds.size(), kind, 0, false));
        }
    }

    /** On the client. New kinds come in the order of their numbers. */
    void update(List<RequestPayloads.Entry> changed) {
        for (RequestPayloads.Entry entry : changed) {
            if (entry.id() == this.kinds.size()) {
                this.kinds.add(entry);
            } else if (entry.id() >= 0 && entry.id() < this.kinds.size()) {
                this.kinds.set(entry.id(), entry);
            }
        }
        this.updates++;
    }

    void update(RequestPayloads.Orders orders) {
        this.orders = orders;
        this.updates++;
    }

    void update(RequestPayloads.Places places) {
        this.places = places.places();
    }

    /** Where things can be sent, this pipe first. */
    public List<RequestPayloads.Place> places() {
        return this.places;
    }

    /** On the server. To that pipe, or to this one with {@link BlockPos#ZERO}. */
    void order(int id, int amount, BlockPos to) {
        if (this.pipe == null || this.player.isSpectator() || !stillValid(this.player) || !(this.player.level() instanceof ServerLevel level)) {
            return;
        }
        this.note = null;
        if (amount <= 0) {
            this.pipe.cancel(level, id);
        } else if (id >= 0 && id < this.kinds.size()) {
            RequestPipeBlockEntity goal = this.pipe.places(level).stream().filter(place -> place.getBlockPos().equals(to) || to.equals(BlockPos.ZERO)).findFirst().orElse(null);
            this.note = goal == null ? StationPipeBlockEntity.text("no_chest") : goal.order(level, this.kinds.get(id).kind(), Math.min(amount, PipePlan.MOST));
            if (this.note == null && goal != this.pipe) {
                this.note = StationPipeBlockEntity.text("sent", goal.place(level)).withStyle(ChatFormatting.DARK_GREEN);
            }
        }
        this.untilLook = 0;
    }

    /** Goes up whenever something changes, for the screen. */
    public int updates() {
        return this.updates;
    }

    public List<RequestPayloads.Entry> kinds() {
        return this.kinds;
    }

    public List<RequestPayloads.Running> orders() {
        return this.orders.orders();
    }

    /** Why the last order wasn't taken, or where else it goes, or null. */
    @Nullable
    public Component note() {
        return this.orders.note().orElse(null);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.pipe == null || Container.stillValidBlockEntity(this.pipe, player);
    }
}
