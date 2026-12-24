package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/** What trains have learned about the rails of all dimensions: where portals lead, which is saved, and the last ways to stations, which are not. */
final class RailMap extends SavedData {
    private static final String FILE = "rttc_rail_map";
    private static final Factory<RailMap> FACTORY = new Factory<>(RailMap::new, RailMap::load);
    /** Ticks after which a way is looked for again, because there may be a shorter one by now. */
    private static final int REMEMBER = 24000;

    /** The last rail before a portal or the first one behind it, and which way a train drives there. */
    record Gate(GlobalPos rail, Direction way) {
        static final Codec<Gate> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.fieldOf("rail").forGetter(Gate::rail), Direction.CODEC.fieldOf("way").forGetter(Gate::way)).apply(i, Gate::new));

        private Gate back() {
            return new Gate(this.rail, this.way.getOpposite());
        }
    }

    private record Link(Gate from, Gate to) {
        static final Codec<Link> CODEC = RecordCodecBuilder.create(i -> i.group(Gate.CODEC.fieldOf("from").forGetter(Link::from), Gate.CODEC.fieldOf("to").forGetter(Link::to)).apply(i, Link::new));
    }

    /** From where, with the front one way and the end the other, and to where. */
    record Trip(RouteSearch.Place front, RouteSearch.Place back, String to) {}

    private record Known(Route route, long since) {}

    private final Map<Gate, Gate> links = new HashMap<>();
    private final Map<Trip, Known> routes = new HashMap<>();

    static RailMap of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** Where a train comes out that drives over the end of that rail, if it has ever been there. */
    @Nullable
    Gate behind(Gate gate) {
        return this.links.get(gate);
    }

    /** The rails before all portals of a level that trains know. */
    List<BlockPos> portals(ResourceKey<Level> level) {
        return this.links.keySet().stream().map(Gate::rail).filter(rail -> rail.dimension().equals(level)).map(GlobalPos::pos).distinct().sorted().toList();
    }

    /** A train went through. It is taken to lead back as well, until a train finds out that it doesn't. Returns whether that is new. */
    boolean link(Gate from, Gate to) {
        if (to.equals(this.links.put(from, to))) {
            return false;
        }
        this.links.putIfAbsent(to.back(), from.back());
        forgetRoutes();
        setDirty();
        return true;
    }

    @Nullable
    Route route(Trip trip, long now) {
        Known known = this.routes.get(trip);
        return known == null || now - known.since > REMEMBER ? null : known.route;
    }

    void remember(Trip trip, Route route, long now) {
        this.routes.values().removeIf(known -> now - known.since > REMEMBER);
        this.routes.put(trip, new Known(route, now));
    }

    /** It led somewhere else. */
    void forget(Route route) {
        this.routes.values().removeIf(known -> known.route == route);
    }

    void forgetRoutes() {
        this.routes.clear();
    }

    static RailMap load(CompoundTag tag, HolderLookup.Provider registries) {
        RailMap map = new RailMap();
        Link.CODEC.listOf().parse(NbtOps.INSTANCE, tag.get("portals")).ifSuccess(list -> list.forEach(link -> map.links.put(link.from, link.to)));
        return map;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("portals", Link.CODEC.listOf().encodeStart(NbtOps.INSTANCE, this.links.entrySet().stream().map(e -> new Link(e.getKey(), e.getValue())).toList()).getOrThrow());
        return tag;
    }
}
