package io.github.nishiki001.rttc.content.telegraph;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.rope.RopeEnd;
import io.github.nishiki001.rttc.rope.RopeLine;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What the wires of a pole or a telegraph are tied to. Never ticks. */
public class TelegraphBlockEntity extends RopeEnd {
    static final int MOST = 4, LONGEST = 48;
    /** How long the key stays down, in ticks. */
    static final int TAP = 10;
    /** Of the insulators on a pole from its middle, in blocks. */
    private static final double ARM = 6 / 16.0;

    private long tappedUntil;

    public TelegraphBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TELEGRAPH.get(), pos, state, MOST, LONGEST);
    }

    @Override
    protected boolean takes(ItemStack rope) {
        return rope.is(ModItems.TELEGRAPH_WIRE);
    }

    /** Two between poles. At a telegraph they come together. */
    @Override
    public List<RopeLine> lines(BlockPos other) {
        RopeLine line = line(other);
        Vec3 way = line.to().subtract(line.from()), aside = new Vec3(-way.z, 0, way.x).normalize();
        Vec3 here = arm(this.worldPosition, aside), there = arm(other, aside);
        return List.of(new RopeLine(line.from().add(here), line.to().add(there), line.sag()), new RopeLine(line.from().subtract(here), line.to().subtract(there), line.sag()));
    }

    /** To the insulator on that side. */
    private Vec3 arm(BlockPos pos, Vec3 aside) {
        BlockState state = pos.equals(this.worldPosition) ? getBlockState() : this.level.getBlockState(pos);
        if (state.getBlock() instanceof TelegraphBlock) {
            return Vec3.ZERO;
        }
        if (!(state.getBlock() instanceof TelegraphPoleBlock)) {
            return aside.scale(ARM); // not loaded
        }
        Vec3 arm = state.getValue(TelegraphPoleBlock.AXIS) == Direction.Axis.X ? new Vec3(ARM, 0, 0) : new Vec3(0, 0, ARM);
        return arm.dot(aside) < 0 ? arm.reverse() : arm;
    }

    void tap(ServerLevel level) {
        this.tappedUntil = level.getGameTime() + TAP;
    }

    boolean isTapped(ServerLevel level) {
        return level.getGameTime() < this.tappedUntil;
    }

    @Override
    protected void ropesChanged() {
        if (this.level instanceof ServerLevel server) {
            TelegraphLines.of(server).set(server, this.worldPosition, getBlockState().getBlock() instanceof TelegraphBlock, others());
        }
    }

    /** Something may have happened on the line while it was away. */
    @Override
    public void onLoad() {
        super.onLoad();
        ropesChanged();
        if (this.level instanceof ServerLevel server && getBlockState().getBlock() instanceof TelegraphBlock telegraph) {
            server.scheduleTick(this.worldPosition, telegraph, 1);
        }
    }

    /** Before the block goes. */
    void cut(ServerLevel level) {
        untieAll(level);
        TelegraphLines.of(level).remove(level, this.worldPosition);
    }
}
