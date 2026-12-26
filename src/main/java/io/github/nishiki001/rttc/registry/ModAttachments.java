package io.github.nishiki001.rttc.registry;

import io.github.nishiki001.rttc.content.cover.PipeCovers;
import io.github.nishiki001.rttc.content.dam.WaterRights;
import io.github.nishiki001.rttc.content.electric.SolarFields;
import io.github.nishiki001.rttc.content.kinetic.WindRotor;
import io.github.nishiki001.rttc.content.moon.AirSupplies;
import io.github.nishiki001.rttc.content.rail.Timetable;
import io.github.nishiki001.rttc.content.pipe.FluidNetworks;
import io.github.nishiki001.rttc.content.pipe.PipeNetworks;
import io.github.nishiki001.rttc.content.rail.Couplings;
import io.github.nishiki001.rttc.content.rail.Trains;
import io.github.nishiki001.rttc.content.redstone.SignalNetworks;
import io.github.nishiki001.rttc.content.storm.LightningTowers;
import io.github.nishiki001.rttc.content.ward.SpawnWards;
import io.github.nishiki001.rttc.electric.ElectricNetworks;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Data that hangs on levels, chunks or entities. */
public final class ModAttachments {
    /** Server levels only. Not saved: it is found again from the blocks. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<KineticNetworks>> KINETIC_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("kinetic_networks",
                    () -> AttachmentType.builder(level -> new KineticNetworks((ServerLevel) level)).build());

    /** Server levels only, like the one above. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FluidNetworks>> FLUID_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("fluid_networks",
                    () -> AttachmentType.builder(level -> new FluidNetworks((ServerLevel) level)).build());

    /** Server levels only, like the ones above. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PipeNetworks>> PIPE_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("pipe_networks",
                    () -> AttachmentType.builder(level -> new PipeNetworks((ServerLevel) level)).build());

    /** Server levels only, and not saved: the towers sign up when they are loaded. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<LightningTowers>> LIGHTNING_TOWERS =
            ModRegistries.ATTACHMENT_TYPES.register("lightning_towers", () -> AttachmentType.builder(LightningTowers::new).build());

    /** Server levels only, like the ones above. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SolarFields>> SOLAR_FIELDS =
            ModRegistries.ATTACHMENT_TYPES.register("solar_fields",
                    () -> AttachmentType.builder(level -> new SolarFields((ServerLevel) level)).build());

    /** Server levels only, like the ones above. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ElectricNetworks>> ELECTRIC_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("electric_networks",
                    () -> AttachmentType.builder(level -> new ElectricNetworks((ServerLevel) level)).build());

    /** Server levels only, like the ones above. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SignalNetworks>> SIGNAL_NETWORKS =
            ModRegistries.ATTACHMENT_TYPES.register("signal_networks",
                    () -> AttachmentType.builder(level -> new SignalNetworks((ServerLevel) level)).build());

    /** Server levels only: the hub of every loaded windmill and wind turbine, because they take each other's wind. Not saved, they add themselves. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<BlockPos, WindRotor>>> WIND_ROTORS =
            ModRegistries.ATTACHMENT_TYPES.register("wind_rotors", () -> AttachmentType.<Map<BlockPos, WindRotor>>builder(() -> new HashMap<>()).build());

    /** Server levels only: every projector with a force field. Not saved, they add themselves. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Set<BlockPos>>> FORCE_FIELDS =
            ModRegistries.ATTACHMENT_TYPES.register("force_fields", () -> AttachmentType.<Set<BlockPos>>builder(() -> new HashSet<>()).build());


    /** Server levels only: every teleport jammer that runs. Not saved, they add themselves. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Set<BlockPos>>> JAMMERS =
            ModRegistries.ATTACHMENT_TYPES.register("jammers", () -> AttachmentType.<Set<BlockPos>>builder(() -> new HashSet<>()).build());

    /** Server levels only: every lighthouse and brazier that burns. Not saved, they add themselves. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Map<BlockPos, SpawnWards>>> SPAWN_WARDS =
            ModRegistries.ATTACHMENT_TYPES.register("spawn_wards", () -> AttachmentType.<Map<BlockPos, SpawnWards>>builder(() -> new HashMap<>()).build());

    /** Server levels only, not saved. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<WaterRights>> WATER_RIGHTS =
            ModRegistries.ATTACHMENT_TYPES.register("water_rights", () -> AttachmentType.builder(WaterRights::new).build());

    /** Server levels only. Not saved: found again from the carts. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Trains>> TRAINS =
            ModRegistries.ATTACHMENT_TYPES.register("trains", () -> AttachmentType.builder(level -> new Trains((ServerLevel) level)).build());

    /** Only while the server runs: whatever makes air says so again. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<AirSupplies>> AIR_SUPPLIES =
            ModRegistries.ATTACHMENT_TYPES.register("air_supplies", () -> AttachmentType.builder(AirSupplies::new).build());

    /** Server levels only, not saved. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Timetable>> TIMETABLE =
            ModRegistries.ATTACHMENT_TYPES.register("timetable", () -> AttachmentType.builder(Timetable::new).build());

    /** On chunks. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<PipeCovers>> PIPE_COVERS = ModRegistries.ATTACHMENT_TYPES.register("pipe_covers",
            () -> AttachmentType.builder(() -> PipeCovers.NONE).serialize(PipeCovers.SERIALIZER).sync(PipeCovers.SYNC).build());

    /** On minecarts of any kind. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Couplings>> COUPLINGS = ModRegistries.ATTACHMENT_TYPES.register("couplings",
            () -> AttachmentType.builder(() -> Couplings.NONE).serialize(Couplings.CODEC, c -> !c.equals(Couplings.NONE)).sync(Couplings.STREAM_CODEC).build());

    /** On players: whether they hold jump with a jetpack that works. The client sets its own and tells the server. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> JETS_ON =
            ModRegistries.ATTACHMENT_TYPES.register("jets_on", () -> AttachmentType.builder(() -> false).build());

    /** On players, on the server: the game time from which they may sound a horn again. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> HORN_AGAIN =
            ModRegistries.ATTACHMENT_TYPES.register("horn_again", () -> AttachmentType.builder(() -> 0L).build());

    /** On players, on the server: the game time of the last cup of anything, and of the last one out of a keg. 0 is never. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Long>> LAST_CUP = ModRegistries.ATTACHMENT_TYPES.register("last_cup", () -> AttachmentType.builder(() -> 0L).build()),
            LAST_BREW = ModRegistries.ATTACHMENT_TYPES.register("last_brew", () -> AttachmentType.builder(() -> 0L).build());

    /** On players, on the server: the id of what they hold with a tractor beam. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> IN_BEAM = ModRegistries.ATTACHMENT_TYPES.register("in_beam", () -> AttachmentType.builder(() -> 0).build());

    /** On players: the return capsule with which they came to the asteroid belt. */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BlockPos>> BELT_CAPSULE = ModRegistries.ATTACHMENT_TYPES.register("belt_capsule",
            () -> AttachmentType.builder(() -> BlockPos.ZERO).serialize(BlockPos.CODEC).copyOnDeath().build());

    private ModAttachments() {}

    static void init() {}
}
