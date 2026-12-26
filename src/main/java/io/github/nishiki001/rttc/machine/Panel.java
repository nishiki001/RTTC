package io.github.nishiki001.rttc.machine;

import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.SpeedCards;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** What is on the screen of a {@link Panelled} machine: gauges, then what goes in, an arrow, what comes out, one line of text, and buttons. */
public final class Panel {
    public enum Look { ENERGY, HEAT, SHAFT, FLUID }

    /** What the screen is made of: the same as the machine. */
    public enum Skin { METAL, WOOD, STONE, BRONZE, COKE_OVEN }

    record Gauge(Look look, DoubleSupplier level, Supplier<FluidStack> fluid, Supplier<Component> text) {}

    /**
     * What a graph shows now: a few characters in its corner, a tooltip, a height for a red line or -1, and its lines. Heights go from 0 to 1.
     */
    public record Lines(Component value, Component text, double mark, List<Line> lines) {}

    /** {@link #SAMPLES} heights from the oldest to the newest, in an RGB colour. */
    public record Line(int color, double[] heights) {}

    record Place(IItemHandlerModifiable items, int slot) {}

    /** The number of a counted one says how many. */
    record Pictures(List<Place> places, Component text, boolean counted) {}

    record Button(Supplier<Component> text, Consumer<ServerPlayer> press) {}

    record Number(Component label, IntSupplier value, IntConsumer set) {}

    /** How many a graph shows, one in each column of pixels. */
    public static final int SAMPLES = 64;

    final List<Gauge> gauges = new ArrayList<>();
    final List<Supplier<Lines>> graphs = new ArrayList<>();
    final List<Place> inputs = new ArrayList<>(), cards = new ArrayList<>(), outputs = new ArrayList<>();
    final List<Pictures> pictures = new ArrayList<>();
    final List<Button> buttons = new ArrayList<>();
    final List<Number> numbers = new ArrayList<>();
    @Nullable
    DoubleSupplier progress;

    /** level goes from 0 to 1; text is for the tooltip. */
    public Panel gauge(Look look, DoubleSupplier level, Supplier<Component> text) {
        this.gauges.add(new Gauge(look, level, () -> FluidStack.EMPTY, text));
        return this;
    }

    public Panel fluid(Supplier<? extends Fluid> fluid, DoubleSupplier level, Supplier<Component> text) {
        return stack(() -> new FluidStack(fluid.get(), 1), level, text);
    }

    private Panel stack(Supplier<FluidStack> fluid, DoubleSupplier level, Supplier<Component> text) {
        this.gauges.add(new Gauge(Look.FLUID, level, fluid, text));
        return this;
    }

    /** An empty one says what belongs in it, if that is only one thing. */
    public Panel tank(FluidTank tank) {
        List<FluidStack> fitting = BuiltInRegistries.FLUID.stream().filter(fluid -> fluid != Fluids.EMPTY && fluid.isSource(fluid.defaultFluidState())).map(fluid -> new FluidStack(fluid, 1))
                .filter(tank::isFluidValid).limit(2).toList();
        Component empty = fitting.size() == 1 ? fitting.getFirst().getHoverName() : Component.translatable("gui.rttc.panel.empty");
        return stack(() -> tank.isEmpty() ? FluidStack.EMPTY : tank.getFluid().copyWithAmount(1), () -> tank.getCapacity() == 0 ? 0 : tank.getFluidAmount() / (double) tank.getCapacity(),
                () -> Component.translatable("gui.rttc.panel.tank", tank.isEmpty() ? empty : tank.getFluid().getHoverName(),
                        tank.getFluidAmount(), tank.getCapacity()));
    }

    public Panel graph(Supplier<Lines> graph) {
        this.graphs.add(graph);
        return this;
    }

    public Panel energy(EnergyStore store) {
        return energy(() -> store);
    }

    /** For one that may be missing. */
    public Panel energy(Supplier<EnergyStore> store) {
        return gauge(Look.ENERGY, () -> store.get() == null ? 0 : store.get().energy() / store.get().capacity(),
                () -> store.get() == null ? Component.translatable("gui.rttc.panel.empty")
                        : Component.translatable("gui.rttc.panel.energy", kilojoules(store.get().energy()), kilojoules(store.get().capacity())));
    }

    private static String kilojoules(double joules) {
        return String.format(Locale.ROOT, joules < 100_000 ? "%.1f" : "%.0f", joules / 1000);
    }

    /** How much of the power on its shafts is used. */
    public Panel shaft(BlockEntity machine) {
        return gauge(Look.SHAFT, () -> {
            KineticNetwork shafts = shafts(machine);
            return shafts == null || shafts.supply() == 0 ? 0 : (double) shafts.demand() / shafts.supply();
        }, () -> {
            KineticNetwork shafts = shafts(machine);
            return shafts == null || shafts.supply() == 0 ? Component.translatable("gui.rttc.panel.no_shaft")
                    : Component.translatable("gui.rttc.panel.shaft", shafts.demand(), shafts.supply(), shafts.speed());
        });
    }

    @Nullable
    private static KineticNetwork shafts(BlockEntity machine) {
        KineticNetwork network = KineticNetworks.at((ServerLevel) machine.getLevel(), machine.getBlockPos());
        if (network != null) {
            network.update();
        }
        return network;
    }

    public Panel in(IItemHandlerModifiable items, int slot) {
        this.inputs.add(new Place(items, slot));
        return this;
    }

    public Panel out(IItemHandlerModifiable items, int slot) {
        this.outputs.add(new Place(items, slot));
        return this;
    }

    /** At the right. */
    public Panel cards(SpeedCards cards) {
        for (int slot = 0; slot < cards.getSlots(); slot++) {
            this.cards.add(new Place(cards, slot));
        }
        return this;
    }

    /** Slots at the right for a filter: clicked with an item, they keep a picture of it, and the item stays with the player. The text is for an empty one. */
    public Panel pictures(IItemHandlerModifiable items, Component text) {
        return pictures(items, text, false);
    }

    /** The same, but as many as in the hand. A right click makes it one more, or with an empty hand one less. */
    public Panel counted(IItemHandlerModifiable items, Component text) {
        return pictures(items, text, true);
    }

    private Panel pictures(IItemHandlerModifiable items, Component text, boolean counted) {
        List<Place> places = new ArrayList<>();
        for (int slot = 0; slot < items.getSlots(); slot++) {
            places.add(new Place(items, slot));
        }
        this.pictures.add(new Pictures(places, text, counted));
        return this;
    }

    /** The first slot is what goes in, all others are what comes out. */
    public Panel machine(Container machine, DoubleSupplier progress) {
        InvWrapper items = new InvWrapper(machine);
        in(items, 0);
        for (int slot = 1; slot < machine.getContainerSize(); slot++) {
            out(items, slot);
        }
        return progress(progress);
    }

    /** From 0 to 1. */
    public Panel progress(DoubleSupplier progress) {
        this.progress = progress;
        return this;
    }

    public Panel button(Supplier<Component> text, Consumer<ServerPlayer> press) {
        this.buttons.add(new Button(text, press));
        return this;
    }

    /** A whole number that the player types. All are beside each other, above the buttons. The machine has to check what it gets. */
    public Panel number(String key, IntSupplier value, IntConsumer set) {
        this.numbers.add(new Number(Component.translatable(key), value, set));
        return this;
    }

    public Panel button(String key, Consumer<ServerPlayer> press) {
        return button(() -> Component.translatable(key), press);
    }
}
