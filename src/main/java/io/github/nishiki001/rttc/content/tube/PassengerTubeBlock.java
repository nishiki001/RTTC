package io.github.nishiki001.rttc.content.tube;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.pipe.PipeShapeBlock;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A glass tube that people fly through, from one end to another. */
public class PassengerTubeBlock extends PipeShapeBlock {
    private static final int HALF = 8;

    public PassengerTubeBlock(Properties properties) {
        super(HALF, properties);
    }

    @Override
    public boolean takesCovers() {
        return false;
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(PassengerTubeBlock::new);
    }

    @Override
    protected boolean isPipe(Block block) {
        return block instanceof PassengerTubeBlock;
    }

    static List<Direction> ways(BlockState state) {
        return Arrays.stream(Direction.values()).filter(side -> isConnected(state, side)).toList();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || player.isPassenger()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server) {
            List<Direction> ways = ways(state);
            if (ways.size() != 1) {
                player.displayClientMessage(Component.translatable("message.rttc.passenger_tube." + (ways.isEmpty() ? "alone" : "middle")), true);
            } else {
                TubeRide ride = new TubeRide(server, pos, ways.getFirst());
                level.addFreshEntity(ride);
                if (player.startRiding(ride, true)) {
                    level.playSound(null, pos, SoundEvents.WIND_CHARGE_THROW, SoundSource.BLOCKS, 1, 0.6F);
                } else {
                    ride.discard();
                }
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }
}
