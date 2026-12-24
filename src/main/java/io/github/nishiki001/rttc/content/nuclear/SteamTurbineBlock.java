package io.github.nishiki001.rttc.content.nuclear;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.machine.Described;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Steam in at the top, 1000 V out of the terminal at the back, and no shaft in between. Each corner at the height of the controller can be a hatch for cooling water. The player puts a rotor into the controller. */
public class SteamTurbineBlock extends FacingElectricBlock implements MultiblockController {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final EnumProperty<TurbineRotor> ROTOR = EnumProperty.create("rotor", TurbineRotor.class);
    public static final int TERMINAL = 3; // blocks behind the controller
    public static final MultiblockPattern PATTERN = MultiblockPattern.builder()
            .layer("MMM", "MMM", "MMM", "MMM")
            .layer("XTX", "G.G", "G.G", "XCX")
            .layer("MMM", "MMM", "MHM", "MMM")
            .controller('C').block('M', ModBlocks.MACHINE_CASING).wall('X', ModBlocks.MACHINE_CASING, List.of(ModBlocks.FLUID_HATCH)).block('G', ModBlocks.HARDENED_GLASS, () -> Blocks.GLASS).block('T', ModBlocks.POWER_TERMINAL).block('H', ModBlocks.FLUID_HATCH).clear('.')
            .build();

    public SteamTurbineBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(ROTOR, TurbineRotor.NONE));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SteamTurbineBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT, ROTOR);
    }

    @Override
    public MultiblockPattern multiblock() {
        return PATTERN;
    }

    static BlockPos steamHatch(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(FACING).getOpposite()).above();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SteamTurbineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? (l, pos, s, be) -> ((SteamTurbineBlockEntity) be).spin.tick(s.getValue(LIT)) : super.getTicker(level, state, type);
    }

    /** Puts a rotor in, and gives back the one that was there. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        TurbineRotor rotor = TurbineRotor.of(stack), before = state.getValue(ROTOR);
        if (rotor == TurbineRotor.NONE || rotor == before) {
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }
        if (!level.isClientSide) {
            stack.consume(1, player);
            level.setBlockAndUpdate(pos, state.setValue(ROTOR, rotor));
            if (before != TurbineRotor.NONE) {
                player.getInventory().placeItemBackInInventory(new ItemStack(before.item()));
            }
            level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 1, 0.7F);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && state.getValue(ROTOR) != TurbineRotor.NONE) {
            popResource(level, pos, new ItemStack(state.getValue(ROTOR).item()));
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT) && random.nextInt(4) == 0) {
            level.playLocalSound(pos, SoundEvents.MINECART_RIDING, SoundSource.BLOCKS, 0.2F, 1.6F, false);
        }
    }
}
