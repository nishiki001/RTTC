package io.github.nishiki001.rttc.content.asteroid;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Pulls rocks out of the dark that nobody would ever get to, and grinds them up. The rocks that one can walk on stay. */
public class AsteroidCatcherBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 100_000;
    static final int SLOTS = 9;
    /** So many slots have to be empty before the next rock comes, because nobody knows what is in it. */
    static final int ROOM = 4;
    /** Every how many ticks it looks up, and from where on in its round the rock is between the rollers. */
    private static final int LOOK = 100, GRIND = 20;
    public static final float ARRIVES = 0.7F;

    private Rock rock = Rock.METAL;
    private boolean sky;
    /** For tests: they have no asteroid belt. */
    boolean anywhere;
    /** On the client: whether all of it stands. */
    private boolean stands;

    public AsteroidCatcherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ASTEROID_CATCHER.get(), pos, state, AsteroidCatcherBlock.PATTERN, WATTS, 0, SLOTS);
    }

    public Rock rock() {
        return this.rock;
    }

    private BlockPos middle() {
        return this.worldPosition.relative(facing().getOpposite(), AsteroidCatcherBlock.TO_MIDDLE);
    }

    private boolean isInBelt() {
        return this.anywhere || this.level.dimension() == Planet.BELT.level;
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        int empty = 0;
        for (int slot = 0; slot < SLOTS; slot++) {
            empty += this.items.getStackInSlot(slot).isEmpty() ? 1 : 0;
        }
        return empty >= ROOM && this.sky && isInBelt();
    }

    @Override
    protected double round() {
        return (double) WATTS * this.rock.seconds;
    }

    @Override
    protected void finish(ServerLevel level) {
        LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
        for (ItemStack stack : level.getServer().reloadableRegistries().getLootTable(this.rock.loot).getRandomItems(params)) {
            ItemHandlerHelper.insertItemStacked(this.outputs, stack, false);
        }
        show();
    }

    /** The button. The rock on its way is lost. */
    void next() {
        this.rock = Rock.of(this.rock.ordinal() + 1);
        this.done = 0;
        setChanged();
        show();
    }

    @Override
    protected void always(ServerLevel level, long time) {
        if (time % LOOK == 0) {
            BlockPos middle = middle();
            boolean free = true;
            for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, 0, -1), middle.offset(1, 0, 1))) {
                free &= level.isLoaded(pos) && level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= this.worldPosition.getY() + AsteroidCatcherBlock.TOP;
            }
            if (free != this.sky) {
                this.sky = free;
                contentsChanged();
            }
            if (isWhole() != this.stands) {
                this.stands = isWhole();
                show();
            }
        }
    }

    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            show();
        }
        if (time % GRIND == 0 && progress(1) > ARRIVES) {
            BlockPos middle = middle();
            BlockState dust = (this.rock == Rock.ICE ? Blocks.PACKED_ICE : ModBlocks.ASTEROID_STONE.get()).defaultBlockState();
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, dust), middle.getX() + 0.5, middle.getY() + 3, middle.getZ() + 0.5, 60, 1.5, 0.5, 1.5, 0.1);
            level.playSound(null, middle, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 2, 0.5F);
        }
    }

    /** On the client. */
    public boolean stands() {
        return this.stands;
    }

    @Override
    public Component describe() {
        String key = "message.rttc.asteroid_catcher";
        return !isInBelt() ? Component.translatable(key + ".elsewhere") : isWhole() && !this.sky ? Component.translatable(key + ".no_sky") : describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.progress(() -> this.done / round());
        for (int slot = 0; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.button(() -> Component.translatable("gui.rttc.asteroid_catcher." + this.rock.id()), player -> next());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("rock", this.rock.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        this.rock = Rock.of(tag.getInt("rock"));
        super.loadAdditional(tag, registries);
        this.stands = tag.getBoolean("stands");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt("rock", this.rock.ordinal());
        tag.putBoolean("stands", isWhole());
        return tag;
    }
}
