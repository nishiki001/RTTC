package io.github.nishiki001.rttc.content.party;

import com.mojang.serialization.MapCodec;
import io.github.nishiki001.rttc.content.paint.DyedBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Something wrapped up. Right-click unwraps it; broken, it stays as it is and can go somewhere else. */
public class PresentBlock extends DyedBlock implements EntityBlock {
    private static final VoxelShape SHAPE = box(2, 0, 2, 14, 11, 14);

    public PresentBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<PresentBlock> codec() {
        return simpleCodec(PresentBlock::new);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PresentBlockEntity(pos, state);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack stack = super.getCloneItemStack(level, pos, state);
        if (level.getBlockEntity(pos) instanceof PresentBlockEntity present) {
            stack.applyComponents(present.collectComponents());
        }
        return stack;
    }

    /** One with a name on it is for the player of that name. Everybody else has to sneak, or a wrong name would close it for ever. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof PresentBlockEntity present) {
            Component name = present.goesTo();
            if (name != null && !player.isSecondaryUseActive() && !name.getString().strip().equalsIgnoreCase(player.getGameProfile().getName())) {
                player.displayClientMessage(Component.translatable("message.rttc.present.for", name), true);
                return InteractionResult.CONSUME;
            }
            ItemStack content = present.take();
            level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.BLOCKS, 1, 0.6F);
            ConfettiItem.burst(server, Vec3.atCenterOf(pos), new Vec3(0, 0.7, 0), SoundSource.BLOCKS);
            Block.popResource(level, pos, content);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
