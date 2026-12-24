package io.github.nishiki001.rttc.content.music;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.TurnableBlock;
import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Played without touching it, by whoever is nearest, monsters too: how high they look is the note, and how near they are is how loud it is.
 * Every client knows both by itself, so nothing is sent.
 */
public class ThereminBlock extends TurnableBlock {
    public static final BooleanProperty ON = BlockStateProperties.ENABLED;
    /** In blocks from its middle: here it falls silent, and here it is loudest. */
    private static final double REACH = 3, NEAREST = 1.1;
    /** Semitones up and down from the A of the sound, and how far one looks up or down for them, in degrees. */
    private static final int NOTES = 12;
    private static final float ANGLE = 48;
    private static final VoxelShape SHAPE = box(1, 0, 4, 15, 10, 12);

    /** Those that this client has seen lately, for its sounds. */
    public static final Set<BlockPos> SEEN = new HashSet<>();

    public ThereminBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(ON, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(ThereminBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, ON);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.Z ? SHAPE : box(4, 0, 1, 12, 10, 15);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide) {
            level.setBlock(pos, state.cycle(ON), UPDATE_ALL);
            level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.3F, state.getValue(ON) ? 0.5F : 0.6F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(ON)) {
            SEEN.add(pos.immutable());
        }
    }

    /** Who plays it. */
    @Nullable
    public static LivingEntity player(Level level, BlockPos pos) {
        Vec3 middle = Vec3.atCenterOf(pos);
        LivingEntity nearest = null;
        for (LivingEntity one : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(REACH), one -> one.isAlive() && !one.isSpectator())) {
            if (loudness(one, middle) > (nearest == null ? 0 : loudness(nearest, middle))) {
                nearest = one;
            }
        }
        return nearest;
    }

    /** From 0 to 1. Only how far they are away on the ground counts. */
    public static float loudness(LivingEntity player, Vec3 middle) {
        double x = player.getX() - middle.x, z = player.getZ() - middle.z;
        return Math.abs(player.getY() + 0.5 - middle.y) > REACH ? 0 : (float) Mth.clamp((REACH - Math.sqrt(x * x + z * z)) / (REACH - NEAREST), 0, 1);
    }

    /** In semitones from the A of the sound. Always a real note, unless they sneak. */
    public static float note(LivingEntity player) {
        float note = Mth.clamp(-player.getXRot() / ANGLE, -1, 1) * NOTES;
        return player.isCrouching() ? note : Math.round(note);
    }

    /** How fast the sound has to be played for a note. */
    public static float pitch(float note) {
        return (float) Math.pow(2, note / 12);
    }
}
