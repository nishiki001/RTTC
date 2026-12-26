package io.github.nishiki001.rttc.content.pipe;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** A pipe at a chest or a machine, from which or to which things are sent with an address, over any pipes in between. */
public class StationPipeBlock extends ItemPipeBlock {
    public StationPipeBlock(PipeMaterial material, Properties properties) {
        super(material, properties);
    }

    @Override
    protected MapCodec<? extends PipeBlock> codec() {
        return simpleCodec(properties -> new StationPipeBlock(this.material, properties));
    }

    @Override
    protected BlockEntityType<? extends ItemPipeBlockEntity> type() {
        return switch (this.material) {
            case REQUEST -> ModBlockEntities.REQUEST_PIPE.get();
            case SUPPLIER -> ModBlockEntities.SUPPLIER_PIPE.get();
            case CRAFTING -> ModBlockEntities.CRAFTING_PIPE.get();
            default -> ModBlockEntities.STORE_PIPE.get();
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof RequestPipeBlockEntity pipe) {
            if (!level.isClientSide) {
                player.openMenu(pipe);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return Described.use(level, pos, player);
    }
}
