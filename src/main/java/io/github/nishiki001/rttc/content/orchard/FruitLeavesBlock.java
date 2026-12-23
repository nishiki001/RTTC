package io.github.nishiki001.rttc.content.orchard;

import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Some of them bear fruit: first a blossom, then a green one, then a ripe one that can be picked. Then it begins again. */
public class FruitLeavesBlock extends LeavesBlock {
    public static final int RIPE = 3;
    public static final IntegerProperty STAGE = IntegerProperty.create("fruit", 0, RIPE);
    /** One in so many leaves bears fruit, and one in so many random ticks brings it to the next stage: about ten minutes for a fruit. */
    private static final int BEARS = 3, GROWS = 3;
    private static final int MOST = 2;
    private static final int BURNS = 60, SPREADS = 30; // as vanilla's

    private final Fruit fruit;

    public FruitLeavesBlock(Fruit fruit, Properties properties) {
        super(properties);
        this.fruit = fruit;
        registerDefaultState(defaultBlockState().setValue(STAGE, 0));
    }

    @Override
    public MapCodec<? extends LeavesBlock> codec() {
        return simpleCodec(properties -> new FruitLeavesBlock(this.fruit, properties));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(STAGE);
    }

    /** By its place, so that it is always the same ones. */
    static boolean bears(BlockPos pos) {
        return Math.floorMod(pos.getX() + 2 * pos.getY() + pos.getZ() * 5, BEARS) == 0;
    }

    /** Leaves that a player has put there are decoration. */
    private static boolean isAlive(BlockState state) {
        return !state.getValue(PERSISTENT);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return super.isRandomlyTicking(state) || isAlive(state) && state.getValue(STAGE) < RIPE;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        if (level.getBlockState(pos).is(this) && random.nextInt(GROWS) == 0) {
            grow(state, level, pos);
        }
    }

    public static boolean isGrowing(BlockState state, BlockPos pos) {
        return isAlive(state) && state.getValue(STAGE) < RIPE && bears(pos);
    }

    /** One stage further, if it bears fruit and isn't ripe yet. */
    public void grow(BlockState state, ServerLevel level, BlockPos pos) {
        if (isGrowing(state, pos)) {
            level.setBlock(pos, state.cycle(STAGE), Block.UPDATE_CLIENTS);
        }
    }

    /** What is ripe there, which begins again; empty if nothing is. */
    public List<ItemStack> pick(BlockState state, ServerLevel level, BlockPos pos) {
        if (state.getValue(STAGE) < RIPE) {
            return List.of();
        }
        level.setBlock(pos, state.setValue(STAGE, 0), Block.UPDATE_CLIENTS);
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS, 1, 0.8F + level.random.nextFloat() * 0.4F);
        return List.of(new ItemStack(this.fruit.item(), 1 + level.random.nextInt(MOST)));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (state.getValue(STAGE) < RIPE) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            pick(state, server, pos).forEach(stack -> popResourceFromFace(level, pos, hit.getDirection(), stack));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return BURNS;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return SPREADS;
    }
}
