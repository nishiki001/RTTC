package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** Dispensers light them, as they do with TNT. */
public final class Explosives {
    /** Blocks as hard as stone or softer. */
    private static final float SOFT = 9, EASIER = 8;
    /** Vanilla's explosions barely scratch stone. These are for mining. */
    private static final ExplosionDamageCalculator MINING = new ExplosionDamageCalculator() {
        @Override
        public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, FluidState fluid) {
            return super.getBlockExplosionResistance(explosion, level, pos, state, fluid).map(resistance -> resistance <= SOFT ? resistance / EASIER : resistance);
        }
    };

    /** Liquids are as hard as obsidian for an explosion. These don't notice them, and leave them where they are. */
    private static final ExplosionDamageCalculator SUBMERGED = new ExplosionDamageCalculator() {
        @Override
        public Optional<Float> getBlockExplosionResistance(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, FluidState fluid) {
            return state.getBlock() instanceof LiquidBlock ? Optional.empty() : MINING.getBlockExplosionResistance(explosion, level, pos, state, Fluids.EMPTY.defaultFluidState());
        }

        @Override
        public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power) {
            return !(state.getBlock() instanceof LiquidBlock);
        }
    };

    private Explosives() {}

    /** Everything it breaks drops. */
    static void mine(Entity charge, float power) {
        explode(charge, power, MINING);
    }

    /** The same through water and lava. */
    static void mineSubmerged(Entity charge, float power) {
        explode(charge, power, SUBMERGED);
    }

    private static void explode(Entity charge, float power, ExplosionDamageCalculator calculator) {
        charge.level().explode(charge, Explosion.getDefaultDamageSource(charge.level(), charge), calculator, charge.getX(), charge.getY(0.5), charge.getZ(), power, false,
                ServerSettings.BLASTS_BREAK_BLOCKS.get() ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
    }

    /** One of these, lit and in the world, or null if it isn't an explosive. The stack stays as it is. */
    @Nullable
    public static Entity light(ServerLevel level, Vec3 at, ItemStack stack, @Nullable LivingEntity igniter) {
        if (stack.getItem() instanceof DynamiteItem dynamite) {
            return dynamite.launch(level, at, Vec3.ZERO, igniter);
        }
        Entity charge;
        if (stack.is(Items.TNT)) {
            charge = new PrimedTnt(level, at.x, at.y, at.z, igniter);
        } else if (stack.getItem() instanceof BlockItem item && item.getBlock() instanceof ChargeBlock block) {
            charge = block.charge(level, BlockPos.containing(at), igniter);
            charge.setPos(at);
        } else {
            return null;
        }
        level.addFreshEntity(charge);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
        return charge;
    }

    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            DispenserBlock.registerProjectileBehavior(ModItems.SUNSHINE_ROCKET);
            DispenserBlock.registerProjectileBehavior(ModItems.STORM_ROCKET);
            DispenserBlock.registerProjectileBehavior(ModItems.BLACK_HOLE);
            ModItems.CHARGES.forEach(charge -> DispenserBlock.registerBehavior(charge, new DefaultDispenseItemBehavior() {
                @Override
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
                    ChargeBlock block = (ChargeBlock) ((BlockItem) stack.getItem()).getBlock();
                    block.onCaughtFire(block.defaultBlockState(), source.level(), pos, null, null);
                    stack.shrink(1);
                    return stack;
                }
            }));
            ModItems.DYNAMITES.forEach(dynamite -> DispenserBlock.registerBehavior(dynamite, new DefaultDispenseItemBehavior() {
                @Override
                protected ItemStack execute(BlockSource source, ItemStack stack) {
                    Direction way = source.state().getValue(DispenserBlock.FACING);
                    ((DynamiteItem) stack.getItem()).launch(source.level(), source.center().relative(way, 0.7), Vec3.atLowerCornerOf(way.getNormal()), null);
                    stack.shrink(1);
                    return stack;
                }
            }));
        });
    }
}
