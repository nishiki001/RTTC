package io.github.nishiki001.rttc.content.builder;

import io.github.nishiki001.rttc.content.gear.ChargedItem;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Swaps the blocks of a wall for others from the inventory. There is never a hole, so no air gets out of a room on the moon and no water in. */
public class ExchangerItem extends ChargedItem {
    public static final int CAPACITY = 100_000, MOST = 16;
    /** In J, for each block. */
    public static final int JOULES = 250;
    private static final int PAUSE = 5;

    public ExchangerItem(Properties properties) {
        super(CAPACITY, properties);
    }

    @Nullable
    static Block chosen(ItemStack stack) {
        return stack.get(ModDataComponents.EXCHANGES);
    }

    /** Whole blocks and their slabs, stairs and walls, but nothing with something inside or with a second half. */
    private static boolean isSimple(Block block) {
        BlockState state = block.defaultBlockState();
        return !(block instanceof EntityBlock || block instanceof BedBlock || block instanceof LiquidBlock || block instanceof FallingBlock) && !state.isAir() && state.getPistonPushReaction() == PushReaction.NORMAL
                && !state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && block.asItem() instanceof BlockItem item && item.getBlock() == block;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (!(context.getLevel() instanceof ServerLevel level) || !(player instanceof ServerPlayer server)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack tool = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        Block there = level.getBlockState(clicked).getBlock(), block = chosen(tool);
        if (player.isSecondaryUseActive()) {
            if (!isSimple(there)) {
                return says(player, Component.translatable("message.rttc.exchanger.not_this"));
            }
            tool.set(ModDataComponents.EXCHANGES, there);
            player.displayClientMessage(Component.translatable("message.rttc.exchanger.chosen", there.getName()), true);
            return InteractionResult.CONSUME;
        }
        if (block == null) {
            return says(player, Component.translatable("message.rttc.exchanger.choose"));
        }
        if (block == there) {
            return InteractionResult.FAIL;
        }
        if (!player.hasInfiniteMaterials() && WallWork.find(player.getInventory(), block.asItem()).isEmpty()) {
            return says(player, Component.translatable("message.rttc.exchanger.none_left", block.getName()));
        }
        if (!player.hasInfiniteMaterials() && EnergyItem.energy(tool) < JOULES) {
            return says(player, Component.translatable("item.rttc.mining_laser.empty"));
        }
        int done = WallWork.walk(level, clicked, context.getClickedFace(), MOST, pos -> exchange(level, server, tool, block, pos, context.getClickedFace()));
        if (done == 0) {
            return InteractionResult.FAIL;
        }
        player.getCooldowns().addCooldown(this, PAUSE);
        level.playSound(player, clicked, block.defaultBlockState().getSoundType(level, clicked, player).getPlaceSound(), SoundSource.BLOCKS, 1, 0.8F);
        WallWork.playSound(server, block.defaultBlockState(), clicked);
        return InteractionResult.CONSUME;
    }

    private static InteractionResult says(Player player, Component what) {
        player.displayClientMessage(what, true);
        return InteractionResult.FAIL;
    }

    private static WallWork.Step exchange(ServerLevel level, ServerPlayer player, ItemStack tool, Block block, BlockPos pos, Direction face) {
        BlockPos front = pos.relative(face);
        if (level.getBlockState(front).isSolidRender(level, front)) {
            return WallWork.Step.EDGE; // not behind something else
        }
        boolean free = player.hasInfiniteMaterials();
        ItemStack stack = free ? ItemStack.EMPTY : WallWork.find(player.getInventory(), block.asItem());
        if (!free && (stack.isEmpty() || EnergyItem.energy(tool) < JOULES)) {
            return WallWork.Step.STOP;
        }
        BlockState old = level.getBlockState(pos), state = block.withPropertiesOf(old); // stairs stay as they stood
        if (state.hasProperty(BlockStateProperties.PERSISTENT)) {
            state = state.setValue(BlockStateProperties.PERSISTENT, true);
        }
        if (!isSimple(old.getBlock()) || !Digging.isDiggable(level, pos, old) || !state.canSurvive(level, pos) || !level.isUnobstructed(state, pos, CollisionContext.empty())
                || !player.mayUseItemAt(pos, face, tool) || !Digging.isAllowed(level, pos, old, player)) {
            return WallWork.Step.NOTHING;
        }
        List<ItemStack> drops = free ? List.of() : Block.getDrops(old, level, pos, null, player, careful(level));
        if (!Digging.place(level, pos, state, player)) {
            return WallWork.Step.NOTHING;
        }
        if (!free) {
            stack.shrink(1);
            EnergyItem.drain(tool, JOULES);
            drops.forEach(player.getInventory()::placeItemBackInInventory);
        }
        return WallWork.Step.DONE;
    }

    /** One gets back what stood there, glass as well. */
    private static ItemStack careful(ServerLevel level) {
        ItemStack pickaxe = new ItemStack(Items.DIAMOND_PICKAXE);
        pickaxe.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        return pickaxe;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        Block block = chosen(stack);
        lines.add((block == null ? Component.translatable("message.rttc.exchanger.choose") : Component.translatable("message.rttc.exchanger.chosen", block.getName())).withStyle(ChatFormatting.GRAY));
    }
}
