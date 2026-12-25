package io.github.nishiki001.rttc.content.saucer;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Sends a golden record to the stars. Somebody hears it, and pays a visit: a {@link Saucer} in front of it. */
public class RadioTelescopeBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 100_000;
    /** In J, for one record: two minutes with all its power. */
    public static final int ROUND = 12_000_000;
    /** From the controller to where the visitors come, and how far around the dish nothing may be higher than its tower. */
    static final int AHEAD = 14, AROUND = 6;
    private static final int LOOK = 100, BEEP = 15;

    private boolean hasRecord, blocked, visited;

    public RadioTelescopeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RADIO_TELESCOPE.get(), pos, state, RadioTelescopeBlock.PATTERN, WATTS, 1, 0);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return stack.is(ModItems.GOLDEN_RECORD);
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        this.hasRecord = !this.items.getStackInSlot(0).isEmpty();
        this.blocked = this.hasRecord && !seesSky(level);
        this.visited = this.hasRecord && Saucer.isAt(level, landing());
        return this.hasRecord && !this.blocked && !this.visited;
    }

    /** The sky and the visitors change without telling it. */
    @Override
    protected void always(ServerLevel level, long time) {
        if (this.hasRecord && time % LOOK == 0) {
            contentsChanged();
        }
    }

    private BlockPos landing() {
        return this.worldPosition.relative(facing(), AHEAD);
    }

    /** What isn't loaded doesn't count. */
    private boolean seesSky(ServerLevel level) {
        if (!level.dimensionType().hasSkyLight()) {
            return false;
        }
        BlockPos top = this.worldPosition.relative(facing().getOpposite(), RadioTelescopeBlock.TO_MIDDLE).above(RadioTelescopeBlock.TOP);
        for (int x = -AROUND; x <= AROUND; x += AROUND) {
            for (int z = -AROUND; z <= AROUND; z += AROUND) {
                BlockPos pos = top.offset(x, 0, z);
                if (level.isLoaded(pos) && level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) > top.getY()) {
                    return false;
                }
            }
        }
        return true;
    }

    @Override
    protected double round() {
        return ROUND;
    }

    @Override
    protected void startedOrStopped(ServerLevel level, boolean works) {
        show();
    }

    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            show();
        }
        if (time % BEEP == 0) {
            level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.5F, 0.6F + 0.2F * level.random.nextInt(7));
        }
    }

    @Override
    protected void finish(ServerLevel level) {
        this.items.extractItem(0, 1, false);
        BlockPos landing = landing();
        Saucer.visit(level, level.isLoaded(landing) ? level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, landing) : landing);
        show();
    }

    @Override
    public Component describe() {
        String key = "message.rttc.radio_telescope";
        return !this.hasRecord ? Component.translatable(key + ".empty") : this.blocked ? Component.translatable(key + ".no_sky")
                : this.visited ? Component.translatable(key + ".visited") : describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.in(this.items, 0);
        panel.progress(() -> this.done / ROUND);
    }
}
