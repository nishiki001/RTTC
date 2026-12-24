package io.github.nishiki001.rttc.content.elevator;

import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.items.ItemStackHandler;

/** What is on its way between a space elevator and its dock. Kept here and not in the blocks, so that neither end has to load the other. */
final class SkyLanes extends SavedData {
    private static final String FILE = "rttc_sky_lanes";
    private static final Factory<SkyLanes> FACTORY = new Factory<>(SkyLanes::new, SkyLanes::load);

    /** Of one elevator. */
    final class Lane {
        final ItemStackHandler up = items(), down = items();
        /** In game time, which is the same in all dimensions. Not saved: the elevator says it again every second. */
        private long openUntil;
        /** In J: what the dock would like to have, and what is on its way there. */
        private double wanted, power;

        private ItemStackHandler items() {
            return new ItemStackHandler(SkyStationBlockEntity.LOAD) {
                @Override
                protected void onContentsChanged(int slot) {
                    setDirty();
                }
            };
        }

        void open(long until) {
            this.openUntil = until;
        }

        boolean isOpen(long now) {
            return now <= this.openUntil;
        }

        void want(double joules) {
            this.wanted = joules;
        }

        double wanted() {
            return this.wanted;
        }

        void send(double joules) {
            this.wanted -= joules;
            this.power += joules;
            setDirty();
        }

        double takePower() {
            double joules = this.power;
            if (joules > 0) {
                this.power = 0;
                setDirty();
            }
            return joules;
        }
    }

    private final Map<GlobalPos, Lane> lanes = new HashMap<>();

    private SkyLanes() {}

    static SkyLanes of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    Lane lane(GlobalPos elevator) {
        return this.lanes.computeIfAbsent(elevator, pos -> new Lane());
    }

    /** Null if there is no such elevator, or it has never worked. */
    @Nullable
    Lane existing(GlobalPos elevator) {
        return this.lanes.get(elevator);
    }

    /** With the elevator. */
    @Nullable
    Lane remove(GlobalPos elevator) {
        setDirty();
        return this.lanes.remove(elevator);
    }

    static SkyLanes load(CompoundTag tag, HolderLookup.Provider registries) {
        SkyLanes lanes = new SkyLanes();
        for (Tag entry : tag.getList("lanes", Tag.TAG_COMPOUND)) {
            CompoundTag lane = (CompoundTag) entry;
            GlobalPos.CODEC.parse(NbtOps.INSTANCE, lane.getCompound("elevator")).ifSuccess(pos -> {
                lanes.lane(pos).up.deserializeNBT(registries, lane.getCompound("up"));
                lanes.lane(pos).down.deserializeNBT(registries, lane.getCompound("down"));
                lanes.lane(pos).power = lane.getDouble("power");
            });
        }
        return lanes;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.lanes.forEach((pos, lane) -> {
            CompoundTag entry = new CompoundTag();
            entry.put("elevator", GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, pos).getOrThrow());
            entry.put("up", lane.up.serializeNBT(registries));
            entry.put("down", lane.down.serializeNBT(registries));
            entry.putDouble("power", lane.power);
            list.add(entry);
        });
        tag.put("lanes", list);
        return tag;
    }
}
