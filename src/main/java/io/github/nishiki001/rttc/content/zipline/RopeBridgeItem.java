package io.github.nishiki001.rttc.content.zipline;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.rope.RopeLine;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Click the edge of a ravine, then the other: a bridge hangs in between, one item for each block. */
public class RopeBridgeItem extends Item {
    public static final int LONGEST = 48;
    /** How far it hangs down for each block of its length, and how much higher the other end can be. Together not more than one can walk up. */
    private static final double SAG = 0.05, STEEPEST = 0.25;

    record Plank(BlockPos pos, BlockState state) {}

    /** What to tell the player, with numbers for it. */
    record Answer(String key, Object... numbers) {
        Component text() {
            return Component.translatable("message.rttc.rope_bridge." + this.key, this.numbers);
        }
    }

    public RopeBridgeItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getLevel() instanceof ServerLevel level && context.getPlayer() instanceof ServerPlayer player) {
            player.displayClientMessage(use(level, player, context.getItemInHand(), context.getClickedPos()).text(), true);
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    /** For the second end it is enough to look at it from the first one. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.has(ModDataComponents.LINK)) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server && player instanceof ServerPlayer user) {
            Vec3 eyes = player.getEyePosition();
            BlockHitResult hit = level.clip(new ClipContext(eyes, eyes.add(player.getLookAngle().scale(LONGEST + 4)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            player.displayClientMessage((hit.getType() == HitResult.Type.BLOCK ? use(server, user, stack, hit.getBlockPos()) : new Answer("nothing", LONGEST)).text(), true);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    static Answer use(ServerLevel level, ServerPlayer player, ItemStack stack, BlockPos end) {
        if (!level.getBlockState(end).isFaceSturdy(level, end, Direction.UP)) {
            return new Answer("no_hold");
        }
        GlobalPos first = stack.remove(ModDataComponents.LINK);
        if (first == null || first.dimension() != level.dimension() || first.pos().equals(end)) {
            stack.set(ModDataComponents.LINK, GlobalPos.of(level.dimension(), end.immutable()));
            return new Answer("first");
        }
        BlockPos start = first.pos();
        int x = Math.abs(end.getX() - start.getX()), z = Math.abs(end.getZ() - start.getZ()), length = Math.max(x, z);
        if (Math.min(x, z) != 0 || length < 2) {
            return new Answer("crooked");
        }
        if (length > LONGEST) {
            return new Answer("too_long", LONGEST);
        }
        if (Math.abs(end.getY() - start.getY()) > length * STEEPEST) {
            return new Answer("too_steep");
        }
        List<Plank> planks = plan(start, end);
        if (!player.hasInfiniteMaterials() && stack.getCount() < planks.size()) {
            return new Answer("too_few", planks.size());
        }
        for (Plank plank : planks) {
            BlockPos pos = plank.pos;
            if (BlockNetworks.loadedChunk(level, pos) == null || level.isOutsideBuildHeight(pos) || !level.getBlockState(pos).canBeReplaced() || !level.getFluidState(pos).isEmpty()) {
                return new Answer("blocked", pos.getX(), pos.getY(), pos.getZ());
            }
        }
        for (int i = 0; i < planks.size(); i++) {
            Plank plank = planks.get(i);
            if (!Digging.place(level, plank.pos, RopeBridgeBlock.at(plank.state, level, plank.pos), player)) {
                planks.subList(0, i).forEach(done -> level.setBlockAndUpdate(done.pos, Blocks.AIR.defaultBlockState()));
                return new Answer("forbidden");
            }
        }
        stack.consume(planks.size(), player);
        level.playSound(null, end, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1, 0.8F);
        return new Answer("done", planks.size());
    }

    /** Every place between two blocks in a line. They are walked on at their upper sides. */
    static List<Plank> plan(BlockPos start, BlockPos end) {
        boolean x = start.getX() != end.getX();
        int length = Math.abs(x ? end.getX() - start.getX() : end.getZ() - start.getZ());
        BlockState state = ModBlocks.ROPE_BRIDGE.get().defaultBlockState().setValue(RopeBridgeBlock.AXIS, x ? Direction.Axis.X : Direction.Axis.Z);
        RopeLine line = new RopeLine(Vec3.atBottomCenterOf(start.above()), Vec3.atBottomCenterOf(end.above()), SAG);
        List<Plank> planks = new ArrayList<>();
        for (int i = 1; i < length; i++) {
            Vec3 at = line.at((double) i / length);
            int height = (int) Math.round(at.y * RopeBridgeBlock.STEPS) - 1; // in steps, of its upper side
            planks.add(new Plank(new BlockPos(Mth.floor(at.x), Math.floorDiv(height, RopeBridgeBlock.STEPS), Mth.floor(at.z)), state.setValue(RopeBridgeBlock.HEIGHT, Math.floorMod(height, RopeBridgeBlock.STEPS))));
        }
        return planks;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return stack.has(ModDataComponents.LINK);
    }
}
