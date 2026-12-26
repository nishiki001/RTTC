package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Digs like an iron pickaxe, and leaves alone what that gets nothing from. A redstone signal stops it. */
public class BlockBreakerBlockEntity extends GathererBlockEntity implements Panelled {
    public static final int POWER = 200;
    private static final ItemStack TOOL = new ItemStack(Items.IRON_PICKAXE);
    /** In ticks at 1 rad/s: 1.5 s for stone, never more than 10 s. */
    private static final int HARDNESS_WORK = 20, LEAST_WORK = 5, MOST_WORK = 200;
    private static final int CHECK = 4, REST = 200, CRACKS = 10;

    private BlockState target = Blocks.AIR.defaultBlockState();
    private boolean diggable, stopped;
    private int progress, cracks = -1, rest;

    public BlockBreakerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOCK_BREAKER.get(), pos, state, POWER);
    }

    @Override
    public Direction outlet() {
        return getBlockState().getValue(ArmBlock.FACING).getOpposite();
    }

    private BlockPos front() {
        return this.worldPosition.relative(getBlockState().getValue(ArmBlock.FACING));
    }

    @Override
    protected boolean isReady() {
        return this.diggable && !this.stopped && this.rest == 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.stopped ? Component.translatable("message.rttc.kinetic.signal")
                : !this.diggable && !this.target.isAir() || this.rest > 0 ? Component.translatable("message.rttc.block_breaker.too_hard", this.target.getBlock().getName()) : super.problem();
    }

    @Override
    protected void look(ServerLevel level) {
        if ((level.getGameTime() + this.worldPosition.asLong()) % CHECK == 0) {
            this.stopped = level.hasNeighborSignal(this.worldPosition);
        }
        this.rest = Math.max(0, this.rest - 1);
        LevelChunk chunk = KineticNetworks.loadedChunk(level, front());
        BlockState state = chunk == null ? Blocks.AIR.defaultBlockState() : chunk.getBlockState(front());
        if (state != this.target) {
            this.target = state;
            this.diggable = Digging.isDiggable(level, front(), state) && Digging.givesDrops(state, TOOL);
            this.progress = 0;
            showCracks(level, -1);
        }
    }

    @Override
    protected void work(ServerLevel level) {
        KineticNetwork network = isReady() ? KineticNetworks.at(level, this.worldPosition) : null;
        if (network == null || network.speed() == 0) {
            return;
        }
        this.progress += network.speed();
        int needed = Mth.clamp(Math.round(this.target.getDestroySpeed(level, front()) * HARDNESS_WORK), LEAST_WORK, MOST_WORK);
        if (this.progress < needed) {
            showCracks(level, this.progress * CRACKS / needed);
            return;
        }
        this.progress = 0;
        showCracks(level, -1);
        List<ItemStack> drops = Digging.take(level, front(), this.target, TOOL);
        if (drops == null) {
            this.rest = REST; // not allowed here
        } else {
            put(level, drops);
        }
    }

    private void showCracks(ServerLevel level, int cracks) {
        if (cracks != this.cracks) {
            this.cracks = cracks;
            level.destroyBlockProgress(-1 - (this.worldPosition.hashCode() & Integer.MAX_VALUE), front(), cracks); // less than 0, or it could be a player's
        }
    }

    @Override
    public void setRemoved() {
        if (this.level instanceof ServerLevel server) {
            showCracks(server, -1);
        }
        super.setRemoved();
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.STONE;
    }
}
