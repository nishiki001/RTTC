package io.github.nishiki001.rttc.content.ender;

import io.github.nishiki001.rttc.content.moon.Planet;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** What is in the ender crates and tanks of each colour. The blocks themselves hold nothing. */
public final class EnderChannels extends SavedData {
    public static final int ROWS = 3, BUCKETS = 16;
    private static final String FILE = "rttc_ender_channels";
    private static final Factory<EnderChannels> FACTORY = new Factory<>(EnderChannels::new, EnderChannels::load);

    private final Map<DyeColor, SimpleContainer> items = new EnumMap<>(DyeColor.class);
    private final Map<DyeColor, FluidTank> fluids = new EnumMap<>(DyeColor.class);

    private EnderChannels() {
        for (DyeColor colour : DyeColor.values()) {
            SimpleContainer container = new SimpleContainer(9 * ROWS);
            container.addListener(changed -> setDirty());
            this.items.put(colour, container);
            this.fluids.put(colour, new FluidTank(BUCKETS * FluidType.BUCKET_VOLUME) {
                @Override
                protected void onContentsChanged() {
                    setDirty();
                }
            });
        }
    }

    /** The same in the Overworld, the Nether and the End. Space is too far away for that: each planet has its own. */
    public static EnderChannels of(ServerLevel level) {
        return level.getServer().getLevel(keeper(level.dimension())).getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** The world that keeps them for this one. */
    static ResourceKey<Level> keeper(ResourceKey<Level> dimension) {
        return Arrays.stream(Planet.values()).anyMatch(planet -> planet.level == dimension) ? dimension : Level.OVERWORLD;
    }

    public SimpleContainer items(DyeColor colour) {
        return this.items.get(colour);
    }

    public FluidTank fluid(DyeColor colour) {
        return this.fluids.get(colour);
    }

    static EnderChannels load(CompoundTag tag, HolderLookup.Provider registries) {
        EnderChannels channels = new EnderChannels();
        for (DyeColor colour : DyeColor.values()) {
            CompoundTag channel = tag.getCompound(colour.getSerializedName());
            ContainerHelper.loadAllItems(channel, channels.items(colour).getItems(), registries);
            channels.fluid(colour).readFromNBT(registries, channel.getCompound("fluid"));
        }
        return channels;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        for (DyeColor colour : DyeColor.values()) {
            CompoundTag channel = ContainerHelper.saveAllItems(new CompoundTag(), items(colour).getItems(), registries);
            channel.put("fluid", fluid(colour).writeToNBT(registries, new CompoundTag()));
            tag.put(colour.getSerializedName(), channel);
        }
        return tag;
    }
}
