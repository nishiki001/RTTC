package io.github.nishiki001.rttc.content.climate;

import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.content.bank.BankTerminalBlockEntity;
import io.github.nishiki001.rttc.content.bank.TerminalOwner;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.QuartPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Goes over the land around it once, chunk by chunk from the middle, one place of 4 x 4 blocks at a time. Places that are as they should be cost nothing, so after a
 * restart it just begins again. It loads no chunks: those that aren't there come last, and it waits for them.
 */
public class TerraformerBlockEntity extends ElectricBlockEntity implements Described, TerminalOwner {
    /** For one place, and how often it can do one: 4 MW at most. */
    public static final int JOULES = 1_000_000, INTERVAL = 5;
    /** So that somebody can go through the climates without changing anything. */
    private static final int BEFORE_START = 100;
    private static final int SMALLEST = 16, LARGEST = 64, PLACES = 16, HUM = 80;

    private final MultiblockWatch watch = new MultiblockWatch(TerraformerBlock.PATTERN, this::findTerminals);
    private boolean whole;
    private int terminals;
    /** Null if it is off. */
    @Nullable
    private LandClimate climate;
    private int range = SMALLEST;
    private boolean finished;
    private long startsAt;
    /** What is left, and how far it is with the first one. Null before it begins. */
    @Nullable
    private Deque<ChunkPos> left;
    private int place, chunks;
    /** Whether players must be told about the first one. */
    private boolean turned;
    private boolean waits;

    public TerraformerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TERRAFORMER.get(), pos, state, new EnergyStore(2 * JOULES, (double) JOULES / INTERVAL));
    }

    private void nextClimate() {
        LandClimate[] all = LandClimate.values();
        set(this.climate == null ? all[0] : this.climate.ordinal() + 1 < all.length ? all[this.climate.ordinal() + 1] : null, this.range);
    }

    private void nextRange() {
        set(this.climate, this.range < LARGEST ? this.range + SMALLEST : SMALLEST);
    }

    void set(@Nullable LandClimate climate, int range) {
        if (this.level instanceof ServerLevel level) {
            tellPlayers(level);
            this.startsAt = level.getGameTime() + BEFORE_START;
        }
        this.climate = climate;
        this.range = range;
        this.finished = false;
        this.left = null;
        this.waits = false;
        setChanged();
    }

    boolean isFinished() {
        return this.finished;
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = level.getGameTime() + (this.worldPosition.hashCode() & 0xFF);
        if (this.climate == null || this.finished || !worksIn(level)) {
            light(false);
            return;
        }
        if (time % INTERVAL != 0 || level.getGameTime() < this.startsAt) {
            return;
        }
        this.whole = this.watch.now(level, this.worldPosition, getBlockState().getValue(TerraformerBlock.FACING)) == MultiblockPattern.Status.FORMED;
        boolean works = this.whole && this.energy.energy() >= JOULES;
        if (works) {
            work(level);
        }
        light(works && !this.waits && !this.finished);
        if (works && time % HUM == 0) {
            level.playSound(null, this.worldPosition, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1, 1.2F);
        }
    }

    /** Where it rains and snows, and where the server allows it. */
    private static boolean worksIn(ServerLevel level) {
        return level.dimensionType().natural() && level.dimensionType().hasSkyLight() && ServerSettings.TERRAFORMERS.get();
    }

    private void light(boolean lit) {
        if (getBlockState().getValue(TerraformerBlock.LIT) != lit) {
            this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(TerraformerBlock.LIT, lit));
        }
    }

    private void findTerminals() {
        this.terminals = 0;
        TerraformerBlock.PATTERN.forEach(this.worldPosition, getBlockState().getValue(TerraformerBlock.FACING), (pos, part) -> {
            if (part.optional() && this.level.getBlockEntity(pos) instanceof BankTerminalBlockEntity terminal) {
                terminal.connect(this);
                this.terminals++;
            }
        });
    }

    @Nullable
    @Override
    public EnergyStore terminalStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int terminals() {
        return this.terminals;
    }

    @Override
    public double mostThroughTerminals() {
        return (double) JOULES / INTERVAL;
    }

    /** One place that needs it, or the rest of a chunk where nothing does. */
    private void work(ServerLevel level) {
        BlockPos mast = TerraformerBlock.mast(this.worldPosition, getBlockState());
        if (this.left == null) {
            ChunkPos middle = new ChunkPos(mast);
            this.left = new ArrayDeque<>(ChunkPos.rangeClosed(new ChunkPos(mast.offset(-this.range, 0, -this.range)), new ChunkPos(mast.offset(this.range, 0, this.range)))
                    .sorted(Comparator.comparingInt(middle::distanceSquared)).toList());
            this.chunks = this.left.size();
            this.place = 0;
        }
        LevelChunk chunk = next(level);
        this.waits = chunk == null && !this.left.isEmpty();
        if (chunk == null) {
            return;
        }
        Terraforming.Reach reach = new Terraforming.Reach(mast, this.range);
        while (this.place < PLACES) {
            int x = QuartPos.fromBlock(chunk.getPos().getMinBlockX()) + this.place % 4, z = QuartPos.fromBlock(chunk.getPos().getMinBlockZ()) + this.place / 4;
            this.place++;
            Terraforming.Change change = reach.contains(x, z) ? Terraforming.turn(level, chunk, x, z, this.climate, reach) : Terraforming.Change.NONE;
            this.turned |= change == Terraforming.Change.BIOME;
            if (change != Terraforming.Change.NONE) {
                this.energy.use(JOULES);
                setChanged();
                int blockX = QuartPos.toBlock(x) + 2, blockZ = QuartPos.toBlock(z) + 2;
                level.sendParticles(ParticleTypes.CLOUD, blockX, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ) + 0.3, blockZ, 12, 1.2, 0.2, 1.2, 0.02);
                break;
            }
        }
        if (this.place >= PLACES) {
            tellPlayers(level);
            this.left.removeFirst();
            this.place = 0;
            this.finished = this.left.isEmpty();
            setChanged();
        }
    }

    /** The first chunk that is loaded, with all around it, which blocks at its edge look at. */
    @Nullable
    private LevelChunk next(ServerLevel level) {
        for (int i = 0; i < this.left.size(); i++) {
            ChunkPos pos = this.left.getFirst();
            LevelChunk chunk = ChunkPos.rangeClosed(pos, 1).allMatch(c -> BlockNetworks.loadedChunk(level, c.getWorldPosition()) != null) ? BlockNetworks.loadedChunk(level, pos.getWorldPosition()) : null;
            if (chunk != null) {
                return chunk;
            }
            this.turned = false; // who loads it again gets the new biomes
            this.place = 0;
            this.left.addLast(this.left.removeFirst());
        }
        return null;
    }

    /** Their games draw nine chunks again for it, so only once for each. */
    private void tellPlayers(ServerLevel level) {
        if (this.turned && this.left != null && !this.left.isEmpty()) {
            LevelChunk chunk = BlockNetworks.loadedChunk(level, this.left.getFirst().getWorldPosition());
            if (chunk != null) {
                level.getChunkSource().chunkMap.resendBiomesForChunks(List.of(chunk));
            }
        }
        this.turned = false;
    }

    private int percent() {
        return this.finished ? 100 : this.left == null ? 0 : 100 * (this.chunks - this.left.size()) / this.chunks;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.terraformer.";
        if (this.climate == null) {
            return Component.translatable(key + "off");
        }
        if (!worksIn((ServerLevel) this.level)) {
            return Component.translatable(key + (ServerSettings.TERRAFORMERS.get() ? "not_here" : "forbidden"));
        }
        if (this.finished) {
            return Component.translatable(key + "finished", this.climate.title());
        }
        if (this.level.getGameTime() < this.startsAt) {
            return Component.translatable(key + "soon", this.climate.title());
        }
        if (this.waits) {
            return Component.translatable(key + "waits", this.left.getFirst().getMiddleBlockX(), this.left.getFirst().getMiddleBlockZ());
        }
        return this.energy.energy() < JOULES ? Component.translatable(key + "no_power") : Component.translatable(key + "works", this.climate.title(), percent());
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.progress(() -> percent() / 100.0);
        panel.button(() -> this.climate == null ? Component.translatable("gui.rttc.terraformer.off") : this.climate.title(), player -> nextClimate());
        panel.button(() -> Component.translatable("gui.rttc.terraformer.range", this.range), player -> nextRange());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("climate", this.climate == null ? 0 : this.climate.ordinal() + 1);
        tag.putInt("range", this.range);
        tag.putBoolean("finished", this.finished);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int climate = tag.getInt("climate");
        this.climate = climate < 1 || climate > LandClimate.values().length ? null : LandClimate.values()[climate - 1];
        this.range = Math.clamp(tag.getInt("range"), SMALLEST, LARGEST);
        this.finished = tag.getBoolean("finished");
    }
}
