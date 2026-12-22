package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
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

    private Explosives() {}

    /** Everything it breaks drops. */
    static void mine(Entity charge, float power) {
        charge.level().explode(charge, Explosion.getDefaultDamageSource(charge.level(), charge), MINING, charge.getX(), charge.getY(0.5), charge.getZ(), power, false, Level.ExplosionInteraction.TNT);
    }

    public static void onSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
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
