package io.github.nishiki001.rttc.content.food;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.ServingMachineBlock;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** Pops maize with steam and fills bags of paper. While it is ready, it pops and its glass box is full. */
public class PopcornMachineBlock extends ServingMachineBlock {
    public static final BooleanProperty POPS = BooleanProperty.create("pops");

    public PopcornMachineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POPS, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POPS);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(POPS)) {
            level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, ModItems.POPCORN.toStack()), pos.getX() + 0.35 + random.nextDouble() * 0.3, pos.getY() + 0.65, pos.getZ() + 0.35 + random.nextDouble() * 0.3, 0, 0.1, 0);
            if (random.nextInt(3) == 0) {
                level.playLocalSound(pos, SoundEvents.CHICKEN_EGG, SoundSource.BLOCKS, 0.2F, 1.6F + random.nextFloat() * 0.4F, false);
            }
        }
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(PopcornMachineBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PopcornMachineBlockEntity(pos, state);
    }
}
