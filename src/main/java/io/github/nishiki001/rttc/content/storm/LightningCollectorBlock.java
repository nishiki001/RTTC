package io.github.nishiki001.rttc.content.storm;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Goes under a lightning rod. */
public class LightningCollectorBlock extends ElectricBlock {
    public LightningCollectorBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(LightningCollectorBlock::new);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LightningCollectorBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return Described.use(level, pos, player);
    }

    /** Asks the lightning, not the rod: a rod can also be switched on by hand. */
    public static void onLightning(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && event.getEntity() instanceof LightningBolt bolt) {
            BlockPos rod = BlockPos.containing(bolt.getX(), bolt.getY() - 1e-6, bolt.getZ()); // as LightningBolt does
            if (event.getLevel().isLoaded(rod) && event.getLevel().getBlockState(rod).getBlock() instanceof LightningRodBlock && event.getLevel().getBlockEntity(rod.below()) instanceof LightningCollectorBlockEntity collector) {
                collector.strike();
            }
        }
    }
}
