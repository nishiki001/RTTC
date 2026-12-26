package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.registry.ModMenus;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;

/** Of every {@link Panelled} machine. Places everything in the middle; the server sends what the gauges show when that changes. */
public final class PanelMenu extends MachineMenu {
    public static final int TOP = 17, HEIGHT = 54, GAUGE_W = 12, GAUGE_H = 50, GRAPH_W = Panel.SAMPLES, GRAPH_PITCH = GRAPH_W + 6, WIDTH = 176, ARROW_W = 24, BUTTONS = 22;
    private static final int GAUGE_PITCH = 18, GAP = 8, ROWS = 3, TEXT = 30, PLAYER = 84, BUTTONS_IN_ROW = 3;
    /** How often it looks for changes, in ticks. */
    private static final int INTERVAL = 4;

    /** Wider than WIDTH if it shows a lot. */
    public final int imageWidth;
    public final int gauges, graphs, buttons, numbers, gaugesX, arrowX, firstPicture, ownSlots, imageHeight;
    private final int firstCard, firstOutput;
    private final BlockEntity machine;
    private final Player player;
    private final Panel panel = new Panel();
    /** Null on the server until it was sent, and on the client until it has arrived. */
    private PanelPayload shown;
    private int wait;

    public PanelMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, inventory.player.level().getBlockEntity(buffer.readBlockPos()));
    }

    public PanelMenu(int containerId, Inventory inventory, BlockEntity machine) {
        super(ModMenus.PANEL.get(), containerId);
        this.machine = machine;
        this.player = inventory.player;
        ((Panelled) machine).panel(this.panel);
        this.gauges = this.panel.gauges.size();
        this.graphs = this.panel.graphs.size();
        this.buttons = this.panel.buttons.size();
        this.numbers = this.panel.numbers.size();
        int in = columns(this.panel.inputs), out = columns(this.panel.outputs), pictures = this.panel.pictures.stream().mapToInt(group -> 18 * columns(group.places()) + GAP).sum(), arrow = this.panel.progress == null ? 0 : ARROW_W + GAP;
        int cards = this.panel.cards.isEmpty() ? 0 : GAP + 18 * columns(this.panel.cards), slots = 18 * (in + out) + arrow + (in > 0 && out > 0 ? GAP : 0) + pictures + cards;
        int shown = this.gauges * GAUGE_PITCH + this.graphs * GRAPH_PITCH + (this.gauges > 0 && slots > 0 ? GAP : 0);
        this.imageWidth = Math.max(WIDTH, shown + slots + 2 * GAP);
        int x = (this.imageWidth - shown - slots) / 2;
        this.gaugesX = x + (GAUGE_PITCH - GAUGE_W) / 2;
        x += shown;
        boolean client = inventory.player.level().isClientSide;
        Container copies = new SimpleContainer(this.panel.inputs.size() + this.panel.cards.size() + this.panel.outputs.size() + this.panel.pictures.stream().mapToInt(group -> group.places().size()).sum());
        addPlaces(this.panel.inputs, copies, client, true, x);
        this.firstCard = this.slots.size();
        addPlaces(this.panel.cards, copies, client, true, x + slots - 18 * columns(this.panel.cards));
        this.firstOutput = this.slots.size();
        x += 18 * in + (in > 0 ? GAP : 0);
        this.arrowX = this.panel.progress == null ? -1 : x;
        addPlaces(this.panel.outputs, copies, client, false, x + arrow);
        this.firstPicture = this.slots.size();
        x += arrow + 18 * out + (out > 0 ? GAP : 0);
        for (Panel.Pictures group : this.panel.pictures) {
            addPlaces(group.places(), copies, client, false, x);
            x += 18 * columns(group.places()) + GAP;
        }
        this.ownSlots = this.slots.size();
        this.imageHeight = TOP + HEIGHT + TEXT + BUTTONS * (buttonRows() + (this.numbers > 0 ? 1 : 0)) + PLAYER;
        addPlayerSlots(inventory, this.firstOutput, 8 + (this.imageWidth - WIDTH) / 2, this.imageHeight - 82);
    }

    /** Where a graph begins, right of the gauges. */
    public int graphX(int number) {
        return this.gaugesX + this.gauges * GAUGE_PITCH + number * GRAPH_PITCH;
    }

    private static int columns(List<Panel.Place> places) {
        return Mth.positiveCeilDiv(places.size(), ROWS);
    }

    private void addPlaces(List<Panel.Place> places, Container copies, boolean client, boolean input, int x) {
        int rows = Math.min(ROWS, places.size()), top = TOP + (HEIGHT - 18 * rows) / 2 + 1;
        for (int i = 0; i < places.size(); i++) {
            int left = x + 1 + i / ROWS * 18, y = top + i % ROWS * 18;
            addSlot(client ? new CopySlot(places.get(i), copies, this.slots.size(), left, y, input) : new PlaceSlot(places.get(i), copies, this.slots.size(), left, y, input));
        }
    }

    public boolean isPicture(Slot slot) {
        return slot.index >= this.firstPicture && slot.index < this.ownSlots;
    }

    public boolean isCard(Slot slot) {
        return slot.index >= this.firstCard && slot.index < this.firstOutput;
    }

    /** What an empty one is for, if that needs words. */
    @Nullable
    public Component hint(Slot slot) {
        return isPicture(slot) ? group(slot.index).text() : isCard(slot) ? Component.translatable("gui.rttc.panel.card") : null;
    }

    private Panel.Pictures group(int slot) {
        int first = this.firstPicture;
        for (Panel.Pictures group : this.panel.pictures) {
            first += group.places().size();
            if (slot < first) {
                return group;
            }
        }
        throw new IndexOutOfBoundsException(slot);
    }

    private ItemStack picture(int slot, int button) {
        ItemStack before = this.slots.get(slot).getItem(), hand = getCarried();
        if (!group(slot).counted() || button == 0 && hand.isEmpty()) {
            return hand.copyWithCount(1);
        }
        boolean more = ItemStack.isSameItemSameComponents(before, hand);
        return button == 0 ? hand.copy() : hand.isEmpty() ? before.copyWithCount(before.getCount() - 1) : hand.copyWithCount(more ? Math.min(before.getCount() + 1, before.getMaxStackSize()) : 1);
    }

    @Override
    public void clicked(int slot, int button, ClickType type, Player player) {
        if (slot < this.firstPicture || slot >= this.ownSlots) {
            super.clicked(slot, button, type, player);
        } else if (type == ClickType.PICKUP || type == ClickType.QUICK_MOVE) {
            this.slots.get(slot).set(picture(slot, button));
        } else if (type == ClickType.QUICK_CRAFT) {
            super.clicked(slot, button, type, player); // keeps track of dragging over other slots
        }
    }

    /** Where the text begins, below everything else but the buttons. */
    public static int textY() {
        return TOP + HEIGHT + 3;
    }

    public int buttonsY() {
        return this.imageHeight - PLAYER - BUTTONS * buttonRows();
    }

    /** The row above the buttons. */
    public int numbersY() {
        return buttonsY() - BUTTONS;
    }

    public Component numberLabel(int number) {
        return this.panel.numbers.get(number).label();
    }

    /** On the server. */
    public void setNumber(Player player, int number, int value) {
        if (number >= 0 && number < this.numbers && stillValid(player)) {
            this.panel.numbers.get(number).set().accept(value);
        }
    }

    /** With more than fit beside each other, they are spread over several rows. */
    public int buttonRows() {
        return Mth.positiveCeilDiv(this.buttons, BUTTONS_IN_ROW);
    }

    public PanelPayload shown() {
        return this.shown;
    }

    /** On the client. */
    public void show(PanelPayload payload) {
        this.shown = payload;
    }

    PanelPayload read() {
        Component status = Described.of((ServerLevel) this.machine.getLevel(), this.machine.getBlockPos());
        return new PanelPayload(this.containerId, status == null ? Component.translatable("gui.rttc.panel.incomplete") : status,
                this.panel.gauges.stream().map(g -> new PanelPayload.Gauge(g.look(), g.fluid().get(), steps(g.level().getAsDouble(), GAUGE_H), g.text().get())).toList(),
                this.panel.graphs.stream().map(Supplier::get).map(g -> new PanelPayload.Graph(g.value(), g.text(), g.mark() < 0 ? -1 : steps(g.mark(), GAUGE_H),
                        g.lines().stream().map(l -> new PanelPayload.Line(l.color(), Arrays.stream(l.heights()).mapToObj(v -> steps(v, GAUGE_H)).toList())).toList())).toList(),
                this.panel.progress == null ? 0 : steps(this.panel.progress.getAsDouble(), ARROW_W), this.panel.buttons.stream().map(b -> b.text().get()).toList(),
                this.panel.numbers.stream().map(n -> n.value().getAsInt()).toList());
    }

    /** In pixels, so that it isn't sent for a change that nobody can see. */
    private static int steps(double level, int steps) {
        return Mth.clamp(Mth.ceil(level * steps), 0, steps);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (this.player instanceof ServerPlayer player && !this.machine.isRemoved() && --this.wait <= 0) {
            this.wait = INTERVAL;
            PanelPayload now = read();
            if (!now.equals(this.shown)) {
                this.shown = now;
                PacketDistributor.sendToPlayer(player, now);
            }
        }
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (button < 0 || button >= this.buttons || !(player instanceof ServerPlayer user) || !stillValid(player)) {
            return false;
        }
        this.panel.buttons.get(button).press().accept(user);
        this.wait = 0;
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this.machine, player);
    }

    /** What the client knows of a slot; it only asks the machine what fits. */
    private class CopySlot extends Slot {
        final Panel.Place place;
        private final boolean input;

        CopySlot(Panel.Place place, Container copies, int index, int x, int y, boolean input) {
            super(copies, index, x, y);
            this.place = place;
            this.input = input;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return this.input && !PanelMenu.this.panel.locked.getAsBoolean() && this.place.items().isItemValid(this.place.slot(), stack);
        }

        @Override
        public boolean mayPickup(Player player) {
            return !isPicture(this) && !PanelMenu.this.panel.locked.getAsBoolean();
        }

        @Override
        public int getMaxStackSize() {
            return this.place.items().getSlotLimit(this.place.slot());
        }
    }

    /** The slot itself. Unlike pipes, players may also take out what they have put in. */
    private final class PlaceSlot extends CopySlot {
        PlaceSlot(Panel.Place place, Container copies, int index, int x, int y, boolean input) {
            super(place, copies, index, x, y, input);
        }

        @Override
        public ItemStack getItem() {
            return this.place.items().getStackInSlot(this.place.slot());
        }

        @Override
        public void set(ItemStack stack) {
            this.place.items().setStackInSlot(this.place.slot(), stack);
        }

        @Override
        public ItemStack remove(int amount) {
            ItemStack left = getItem().copy(), taken = left.split(amount);
            set(left);
            return taken;
        }

        @Override
        public void setChanged() { // the stack itself was changed
            set(getItem());
        }
    }
}
