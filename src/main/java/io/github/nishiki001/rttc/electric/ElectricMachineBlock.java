package io.github.nishiki001.rttc.electric;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.Panelled;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/** An {@link ElectricProcessorBlockEntity} with a front and a screen. Cables connect to every side. */
public class ElectricMachineBlock extends FacingElectricBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final BiFunction<BlockPos, BlockState, ? extends ElectricProcessorBlockEntity> blockEntity;
    private final Supplier<SoundEvent> hum;

    /** hum is what it sounds like now and then while it works. */
    public ElectricMachineBlock(BiFunction<BlockPos, BlockState, ? extends ElectricProcessorBlockEntity> blockEntity, Supplier<SoundEvent> hum, Properties properties) {
        super(properties);
        this.blockEntity = blockEntity;
        this.hum = hum;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(p -> new ElectricMachineBlock(this.blockEntity, this.hum, p));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return this.blockEntity.apply(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        IFluidHandler tank = level.getBlockEntity(pos) instanceof ElectricProcessorBlockEntity machine ? machine.bucketTank() : null;
        return tank != null ? MachineFilling.use(stack, level, player, hand, tank, EmptyItemHandler.INSTANCE)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof Panelled) {
            return Panelled.open(level, pos, player);
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof ElectricProcessorBlockEntity machine) {
            player.openMenu(machine, buffer -> buffer.writeByte(machine.getContainerSize()));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        Containers.dropContentsOnDestroy(state, newState, level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(4) == 0) {
            level.playLocalSound(pos, this.hum.get(), SoundSource.BLOCKS, 0.3F, 0.8F + random.nextFloat() * 0.2F, false);
        }
    }
}
