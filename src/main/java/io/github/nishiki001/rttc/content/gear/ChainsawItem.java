package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.farming.Trees;
import it.unimi.dsi.fastutil.longs.LongList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** One of steel cuts a log like an axe. The better ones cut down the whole tree above it, unless you sneak, and the best one takes the leaves as well. All of them hurt. */
public class ChainsawItem extends ElectricWeaponItem {
    private static final int DAMAGE = 8;

    private boolean felling; // breaking the rest of the tree comes back here for every log

    public ChainsawItem(ToolTier tier, Properties properties) {
        super(new Tool(List.of(Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_AXE, tier.speed), Tool.Rule.overrideSpeed(BlockTags.LEAVES, tier.speed)), 1, 0), tier, DAMAGE, properties);
    }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        super.mineBlock(stack, level, state, pos, miner);
        if (this.tier != ToolTier.STEEL && miner instanceof ServerPlayer player && !this.felling && !player.isShiftKeyDown() && state.is(BlockTags.LOGS)) {
            this.felling = true;
            try {
                fell(stack, player, Trees.find(player.serverLevel(), pos));
            } finally {
                this.felling = false;
            }
        }
        return true;
    }

    /** As if the player broke every log, so that whatever protects an area can say no. Without the leaves, which fall by themselves, it ends where they begin. */
    private void fell(ItemStack stack, ServerPlayer player, LongList tree) {
        for (int i = 1; i < tree.size() && works(stack); i++) {
            BlockPos part = BlockPos.of(tree.getLong(i));
            if (this.tier != ToolTier.NIOBIUM && !player.level().getBlockState(part).is(BlockTags.LOGS)) {
                return; // the logs come first
            }
            player.gameMode.destroyBlock(part);
        }
    }
}
