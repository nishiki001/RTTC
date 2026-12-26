package io.github.nishiki001.rttc.content.moon;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import org.jetbrains.annotations.Nullable;

/** The foot of the rocket that somebody came with; the rest is only drawn. Nobody can break it, or somebody would be stuck up there. */
public class LandedRocketBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);
    /** What it needs under it to take off, in the order of {@link Rocket}. */
    private static final List<MultiblockPattern> PADS = List.of(padPattern(3), padPattern(5));

    public LandedRocketBlock(Properties properties) {
        super(properties);
    }

    /** Simple on purpose: somebody has to bring it along. */
    private static MultiblockPattern padPattern(int width) {
        String[] floor = new String[width], above = new String[width];
        for (int row = 0; row < width; row++) {
            floor[row] = "A".repeat(width);
            above[row] = row == width / 2 ? ".".repeat(width / 2) + "C" + ".".repeat(width / 2) : ".".repeat(width);
        }
        return MultiblockPattern.builder().layer(floor).layer(above).controller('C').block('A', ModBlocks.ASPHALT).clear('.').build();
    }

    static MultiblockPattern pad(Rocket rocket) {
        return PADS.get(rocket.ordinal());
    }

    static int width(Rocket rocket) {
        return 3 + 2 * rocket.ordinal();
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(LandedRocketBlock::new);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LandedRocketBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, ModBlockEntities.LANDED_ROCKET.get(), (l, pos, s, rocket) -> rocket.serverTick());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof LandedRocketBlockEntity rocket ? MachineFilling.use(stack, level, player, hand, rocket.inlet, EmptyItemHandler.INSTANCE)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Panelled.open(level, pos, player);
    }

    /** A signal that can be seen from far away. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < 4; i++) {
            level.addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, pos.getX() + 0.5, pos.getY() + 6 + 10 * random.nextDouble(), pos.getZ() + 0.5, 0, 0.1, 0);
        }
    }
}
