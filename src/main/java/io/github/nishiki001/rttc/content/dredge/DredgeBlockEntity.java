package io.github.nishiki001.rttc.content.dredge;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

/** Brings up what lies at the bottom of a river or the sea. The bottom stays as it is: the water brings more. */
public class DredgeBlockEntity extends GathererBlockEntity implements Panelled {
    public static final int POWER = 800;
    /** In ticks at 1 rad/s, for one bucket. */
    public static final int WORK = 80;
    public static final ResourceKey<LootTable> RIVER = table("river"), SEA = table("sea");
    /** Blocks of still water that it needs, out of a place {@link #WIDE} blocks wide and long and {@link #DEEP} deep. */
    static final int WATER = 120;
    static final int WIDE = 7, DEEP = 4;
    /** From the controller to the middle of that place. */
    static final int AHEAD = 7;
    private static final int LOOK_INTERVAL = 200, SPLASH_INTERVAL = 12;

    private final MultiblockWatch watch = new MultiblockWatch(DredgeBlock.PATTERN);
    private final Spin spin = new Spin(4);
    private int water, progress;
    private boolean looked, whole, digging;

    public DredgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DREDGE.get(), pos, state, POWER);
    }

    private static ResourceKey<LootTable> table(String name) {
        return ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("dredge/" + name));
    }

    private Direction behind() {
        return getBlockState().getValue(DredgeBlock.FACING).getOpposite();
    }

    private BlockPos middle() {
        return this.worldPosition.relative(behind(), AHEAD);
    }

    @Override
    protected boolean isReady() {
        return this.whole && this.water >= WATER;
    }

    @Override
    protected void look(ServerLevel level) {
        MultiblockPattern.Status status = this.watch.whileRunning(level, this.worldPosition, getBlockState().getValue(DredgeBlock.FACING));
        boolean whole = status == MultiblockPattern.Status.UNLOADED ? this.whole : status == MultiblockPattern.Status.FORMED;
        if (whole && (!this.looked || Math.floorMod(level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), LOOK_INTERVAL) == 0)) {
            lookForWater(level);
        }
        KineticNetwork network = whole && demand() > 0 ? KineticNetworks.at(level, this.worldPosition) : null;
        boolean digging = network != null && network.isTurning();
        if (whole != this.whole || digging != this.digging) {
            this.whole = whole;
            this.digging = digging;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** What isn't loaded stays what it was. */
    void lookForWater(ServerLevel level) {
        BlockPos middle = middle();
        int side = WIDE / 2, water = 0;
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-side, -DEEP, -side), middle.offset(side, -1, side))) {
            LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
            if (chunk == null) {
                return;
            }
            FluidState fluid = chunk.getFluidState(pos);
            water += fluid.is(FluidTags.WATER) && fluid.isSource() ? 1 : 0;
        }
        this.looked = true;
        this.water = water;
    }

    @Override
    protected void work(ServerLevel level) {
        KineticNetwork network = this.digging ? KineticNetworks.at(level, this.worldPosition) : null;
        if (network == null) {
            return;
        }
        this.progress += network.speed();
        level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
        if (this.progress >= WORK) {
            this.progress = 0;
            boolean sea = level.getBiome(middle()).is(BiomeTags.IS_OCEAN);
            LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
            put(level, level.getServer().reloadableRegistries().getLootTable(sea ? SEA : RIVER).getRandomItems(params));
            level.playSound(null, this.worldPosition, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 0.6F, 0.7F);
        }
    }

    @Nullable
    @Override
    public Component problem() {
        return this.whole && this.looked && this.water < WATER ? Component.translatable("message.rttc.dredge.water", this.water, WATER) : super.problem();
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).progress(() -> this.progress / (double) WORK);
    }

    void clientTick() {
        this.spin.tick(this.digging);
        if (this.digging && Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), SPLASH_INTERVAL) == 0) {
            BlockPos at = this.worldPosition.relative(behind(), 4);
            RandomSource random = this.level.random;
            for (int i = 0; i < 6; i++) {
                this.level.addParticle(ParticleTypes.SPLASH, at.getX() + random.nextDouble(), at.getY() - 0.1, at.getZ() + random.nextDouble(), 0, 0.1, 0);
            }
            this.level.playLocalSound(at, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.5F, 0.7F + 0.1F * random.nextFloat(), false);
        }
    }

    /** For the renderer. */
    public boolean isWhole() {
        return this.whole;
    }

    /** Of the upper roller, in degrees, for the renderer. */
    public float angle(float partialTick) {
        return this.spin.angle(partialTick);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("progress", this.progress);
        tag.putInt("water", this.water);
        tag.putBoolean("whole", this.whole);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.progress = tag.getInt("progress");
        this.water = tag.getInt("water");
        this.whole = tag.getBoolean("whole");
        this.digging = tag.getBoolean("digging");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("whole", this.whole);
        tag.putBoolean("digging", this.digging);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
