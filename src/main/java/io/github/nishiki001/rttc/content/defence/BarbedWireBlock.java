package io.github.nishiki001.rttc.content.defence;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Holds on to everybody who walks into it, and hurts. */
public class BarbedWireBlock extends Block {
    public static final MapCodec<BarbedWireBlock> CODEC = simpleCodec(BarbedWireBlock::new);
    private static final Vec3 SLOW = new Vec3(0.3, 0.3, 0.3);

    public BarbedWireBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<BarbedWireBlock> codec() {
        return CODEC;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity instanceof LivingEntity) {
            entity.makeStuckInBlock(state, SLOW);
            if (!level.isClientSide) {
                entity.hurt(level.damageSources().cactus(), 1); // twice a second at most, like everything
            }
        }
    }
}
