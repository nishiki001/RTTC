package io.github.nishiki001.rttc.content.bees;

import io.github.nishiki001.rttc.registry.ModParticles;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Under leaves, and in deserts on the ground. Whoever breaks it gets combs, and is stung if the bees weren't calm. Only calm ones come along; see the loot table. */
public class WildNestBlock extends Block {
    public static final EnumProperty<BeeBreed> BREED = EnumProperty.create("breed", BeeBreed.class, BeeBreed.WILD);
    public static final BooleanProperty CALM = BooleanProperty.create("calm");
    /** Half a minute. */
    static final int CALM_TICKS = 600;
    private static final int POISON = 100;
    private static final float STING = 3;
    private static final VoxelShape HANGING = box(2, 2, 2, 14, 16, 14), STANDING = box(2, 0, 2, 14, 12, 14);

    public WildNestBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BREED, BeeBreed.MEADOW).setValue(CALM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BREED, CALM);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(BREED) == BeeBreed.DUNE ? STANDING : HANGING;
    }

    /** It falls with the leaves or the sand that held it. */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(BREED) == BeeBreed.DUNE) {
            return canSupportCenter(level, pos.below(), Direction.UP);
        }
        return level.getBlockState(pos.above()).is(BlockTags.LEAVES) || canSupportCenter(level, pos.above(), Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos, BlockPos neighbourPos) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    static void calm(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(CALM, true), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, state.getBlock(), CALM_TICKS);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(CALM, false), Block.UPDATE_CLIENTS);
    }

    @Override
    public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity entity, ItemStack tool) {
        super.playerDestroy(level, player, pos, state, entity, tool);
        if (!state.getValue(CALM)) {
            player.hurt(level.damageSources().sting(player), STING);
            player.addEffect(new MobEffectInstance(MobEffects.POISON, POISON));
            level.playSound(null, pos, SoundEvents.BEE_STING, SoundSource.BLOCKS, 1, 1);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(CALM)) {
            swarm(level, pos, random);
        }
    }

    /** A bee that flies around it, on the client. */
    static void swarm(Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ModParticles.BEE.get(), pos.getX() + random.nextDouble() * 2 - 0.5, pos.getY() + 0.2 + random.nextDouble() * 0.8, pos.getZ() + random.nextDouble() * 2 - 0.5, 0, 0, 0);
        if (random.nextInt(12) == 0) {
            level.playLocalSound(pos, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 0.4F, 1, false);
        }
    }
}
