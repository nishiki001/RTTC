package io.github.nishiki001.rttc.content.oil;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.FacingElectricBlock;
import io.github.nishiki001.rttc.kinetic.MachineFilling;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;

/** Something that burns in, electricity out. */
public class FluidGeneratorBlock extends FacingElectricBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public enum Kind {
        /** A bucket is 100 kJ. */
        LAVA("lava_generator", 1000) {
            @Override
            public int ticks(FluidStack fluid) {
                return fluid.is(Fluids.LAVA) ? 2 : 0;
            }
        },
        /** A bucket is 600 kJ, or half of it for what the fields give by themselves. A diesel engine gets nearly twice as much out of it. */
        COMBUSTION("combustion_generator", 2000) {
            @Override
            public int ticks(FluidStack fluid) {
                return DieselTank.isDiesel(fluid) || fluid.is(ModFluids.KEROSENE.source) ? 6 : fluid.is(ModFluids.ETHANOL.source) || fluid.is(ModFluids.PLANT_OIL.source) ? 3 : 0;
            }
        };

        final String name;
        public final int watts;

        Kind(String name, int watts) {
            this.name = name;
            this.watts = watts;
        }

        /** How long 1 mB of it burns, or 0. */
        public abstract int ticks(FluidStack fluid);
    }

    final Kind kind;

    public FluidGeneratorBlock(Kind kind, Properties properties) {
        super(properties);
        this.kind = kind;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(p -> new FluidGeneratorBlock(this.kind, p));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(LIT);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FluidGeneratorBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof FluidGeneratorBlockEntity generator ? MachineFilling.use(stack, level, player, hand, generator.inlet, EmptyItemHandler.INSTANCE)
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            Direction front = state.getValue(FACING);
            double aside = random.nextDouble() * 0.6 - 0.3;
            level.addParticle(this.kind == Kind.LAVA && random.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.SMOKE, pos.getX() + 0.5 + front.getStepX() * 0.55 + front.getStepZ() * aside, pos.getY() + 0.5,
                    pos.getZ() + 0.5 + front.getStepZ() * 0.55 + front.getStepX() * aside, 0, 0, 0);
            if (random.nextInt(8) == 0) {
                level.playLocalSound(pos, this.kind == Kind.LAVA ? SoundEvents.LAVA_POP : SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.4F, 0.8F, false);
            }
        }
    }
}
