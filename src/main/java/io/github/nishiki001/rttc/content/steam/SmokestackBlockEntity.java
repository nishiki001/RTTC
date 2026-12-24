package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;

/** Of the foot. It looks now and then for a fire below it, beside it, or in the machine whose wall it touches. A boiler burns less coal for it. */
public class SmokestackBlockEntity extends BlockEntity implements Described {
    private static final int INTERVAL = 40;
    /** Where the controller of a big machine can be, in blocks. */
    private static final int REACH = 6;
    /** Percent of its coal that a boiler saves for each block, and the most. */
    private static final int DRAUGHT = 2, MOST = 20;
    private static final double RISE = 0.07, WIND = 0.012;

    @Nullable
    private BlockPos fire;
    /** On the client: where the smoke comes out. */
    @Nullable
    private BlockPos opening;

    public SmokestackBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SMOKESTACK.get(), pos, state);
    }

    static int draught(int height) {
        return Math.min(MOST, height * DRAUGHT);
    }

    static void serverTick(Level level, BlockPos pos, BlockState state, SmokestackBlockEntity stack) {
        if (Math.floorMod(level.getGameTime() + HashCommon.mix(pos.asLong()), INTERVAL) == 0) {
            stack.look(level, pos, state);
        }
    }

    void look(Level level, BlockPos pos, BlockState state) {
        BlockPos opening = SmokestackBlock.opening(level, pos);
        if (level.getBlockState(opening).isFaceSturdy(level, opening, Direction.DOWN)) {
            this.fire = null;
        } else if (this.fire == null || !isFireOf(level, this.fire, pos)) {
            this.fire = search(level, pos);
        }
        if (this.fire != null && level.getBlockEntity(this.fire) instanceof BoilerBlockEntity boiler) {
            boiler.draw(draught(opening.getY() - pos.getY()), INTERVAL + 1);
        }
        if (state.getValue(SmokestackBlock.SMOKING) != (this.fire != null)) {
            level.setBlockAndUpdate(pos, state.setValue(SmokestackBlock.SMOKING, this.fire != null));
        }
    }

    @Nullable
    private static BlockPos search(Level level, BlockPos pos) {
        for (int x = SectionPos.blockToSectionCoord(pos.getX() - REACH); x <= SectionPos.blockToSectionCoord(pos.getX() + REACH); x++) {
            for (int z = SectionPos.blockToSectionCoord(pos.getZ() - REACH); z <= SectionPos.blockToSectionCoord(pos.getZ() + REACH); z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (BlockPos at : chunk.getBlockEntities().keySet()) {
                    if (at.distManhattan(pos) <= 3 * REACH && isFireOf(level, at, pos)) {
                        return at;
                    }
                }
            }
        }
        return null;
    }

    /** Whether something burns there whose smoke goes up here: it touches the foot itself, or one of its walls does. */
    private static boolean isFireOf(Level level, BlockPos at, BlockPos foot) {
        if (!level.isLoaded(at)) {
            return false;
        }
        BlockState state = level.getBlockState(at);
        if (!state.is(ModTags.SMOKES) || !state.getOptionalValue(BlockStateProperties.LIT).orElse(false)) {
            return false;
        }
        for (Direction side : Direction.values()) {
            BlockPos beside = foot.relative(side);
            if (side != Direction.UP && (beside.equals(at) || state.getBlock() instanceof MultiblockController machine
                    && machine.sizes().stream().anyMatch(size -> size.isWall(at, state.getValue(HorizontalDirectionalBlock.FACING), beside)))) {
                return true;
            }
        }
        return false;
    }

    /** Big soft clouds, as from a signal fire, that one sees from far away. */
    static void clientTick(Level level, BlockPos pos, BlockState state, SmokestackBlockEntity stack) {
        if (stack.opening == null || level.getGameTime() % INTERVAL == 0) {
            stack.opening = SmokestackBlock.opening(level, pos);
        }
        double x = stack.opening.getX() + 0.35 + level.random.nextDouble() * 0.3, z = stack.opening.getZ() + 0.35 + level.random.nextDouble() * 0.3;
        if (level.random.nextInt(2) == 0) {
            level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x, stack.opening.getY(), z, WIND, RISE, 0);
        }
        if (level.random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.LARGE_SMOKE, x, stack.opening.getY(), z, 0, RISE, 0);
        }
    }

    @Override
    public Component describe() {
        int height = SmokestackBlock.opening(this.level, this.worldPosition).getY() - this.worldPosition.getY();
        return Component.translatable("message.rttc.smokestack." + (getBlockState().getValue(SmokestackBlock.SMOKING) ? "draws" : "cold"), height, draught(height));
    }
}
