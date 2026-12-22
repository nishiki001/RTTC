package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/** Looks at the plants in the layer below it one after another, cuts what is ripe and plants it again from what it got. */
public class HarvesterBlockEntity extends GathererBlockEntity {
    public static final int POWER = 500;
    /** As far as water in the middle of a field reaches. */
    public static final int RADIUS = 4;
    private static final int WIDTH = 2 * RADIUS + 1;
    /** Ticks for one plant at 1 rad/s: 16 s for the whole field. */
    private static final int PLANT_WORK = 4;

    private int plant, progress;
    private final Spin scythes = new Spin(6);

    public HarvesterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HARVESTER.get(), pos, state, POWER);
    }

    @Override
    protected void work(ServerLevel level) {
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        this.progress += network == null ? 0 : network.speed();
        if (this.progress < PLANT_WORK) {
            return;
        }
        this.progress = 0;
        this.plant = (this.plant + 1) % (WIDTH * WIDTH);
        BlockPos pos = this.worldPosition.offset(this.plant % WIDTH - RADIUS, -1, this.plant / WIDTH - RADIUS);
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        if (chunk != null && isRipe(chunk, pos, chunk.getBlockState(pos))) {
            harvest(level, pos, chunk.getBlockState(pos));
        }
    }

    private static boolean isRipe(LevelChunk chunk, BlockPos pos, BlockState state) {
        Block block = state.getBlock();
        return block instanceof CropBlock crop && crop.isMaxAge(state)
                || block instanceof NetherWartBlock && state.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE
                || state.is(Blocks.MELON) || state.is(Blocks.PUMPKIN)
                || state.is(Blocks.SUGAR_CANE) && chunk.getBlockState(pos.below()).is(Blocks.SUGAR_CANE); // the lowest one stays
    }

    /** What to put back in its place. Rice ears grow again by themselves, like melons. */
    @Nullable
    private static BlockState seedling(BlockState state) {
        return state.getBlock() instanceof RiceEarsBlock ? null
                : state.getBlock() instanceof CropBlock crop ? crop.getStateForAge(0)
                : state.getBlock() instanceof NetherWartBlock wart ? wart.defaultBlockState() : null;
    }

    private void harvest(ServerLevel level, BlockPos pos, BlockState state) {
        BlockState seedling = seedling(state);
        ItemStack seed = seedling == null ? ItemStack.EMPTY : state.getBlock().getCloneItemStack(level, pos, state);
        List<ItemStack> drops = Digging.take(level, pos, state, ItemStack.EMPTY);
        if (drops == null) {
            return;
        }
        if (seedling != null && seedling.canSurvive(level, pos)) {
            drops.stream().filter(s -> s.is(seed.getItem())).findFirst().ifPresent(s -> s.shrink(1));
            level.setBlock(pos, seedling, Block.UPDATE_ALL);
        }
        put(level, drops);
    }

    void clientTick() {
        this.scythes.tick(getBlockState().getValue(KineticPart.TURNING));
    }

    /** Of the scythes, in degrees, for the renderer. */
    public float angle(float partialTick) {
        return this.scythes.angle(partialTick);
    }
}
