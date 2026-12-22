package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.electric.ElectricSmeltingRecipe;
import io.github.nishiki001.rttc.content.electric.FlashPayload;
import io.github.nishiki001.rttc.electric.EnergyItem;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Breaks what is in its way, and leaves alone what has something inside, so nobody shoots their own machines. Sneak and right-click for another mode. */
public class MiningLaserItem extends Item implements EnergyItem {
    /** What a shot costs in J, how much hardness it gets through in all, and how long until the next one. */
    public enum Mode {
        MINING(2000, 15, 10),
        PRECISE(500, 50, 5),
        SMELTING(3000, 15, 10),
        TUNNEL(8000, 5, 20);

        public final int joules;
        final float power; // for a tunnel it is the hardest block it breaks
        final int cooldown;

        Mode(int joules, float power, int cooldown) {
            this.joules = joules;
            this.power = power;
            this.cooldown = cooldown;
        }

        Component title() {
            return Component.translatable("item.rttc.mining_laser." + name().toLowerCase(Locale.ROOT));
        }
    }

    public static final int CAPACITY = 200_000;
    private static final double RANGE = 32;
    private static final int TUNNEL_DEPTH = 4;
    private static final float DAMAGE = 10, BURN_SECONDS = 5;
    private static final ItemStack TOOL = new ItemStack(Items.DIAMOND_PICKAXE);

    public MiningLaserItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static Mode mode(ItemStack stack) {
        return Mode.values()[Math.floorMod(stack.getOrDefault(ModDataComponents.MODE, 0), Mode.values().length)];
    }

    @Override
    public int capacity() {
        return CAPACITY;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            stack.set(ModDataComponents.MODE, (mode(stack).ordinal() + 1) % Mode.values().length);
            player.displayClientMessage(mode(stack).title(), true);
            return InteractionResultHolder.success(stack);
        }
        Mode mode = mode(stack);
        if (!player.hasInfiniteMaterials() && EnergyItem.energy(stack) < mode.joules) {
            player.displayClientMessage(Component.translatable("item.rttc.mining_laser.empty"), true);
            return InteractionResultHolder.fail(stack);
        }
        if (player instanceof ServerPlayer shooter) {
            if (!player.hasInfiniteMaterials()) {
                EnergyItem.drain(stack, mode.joules);
            }
            shoot(shooter, hand, mode);
        }
        player.getCooldowns().addCooldown(this, mode.cooldown);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.consume(stack);
    }

    private static void shoot(ServerPlayer player, InteractionHand hand, Mode mode) {
        ServerLevel level = player.serverLevel();
        Vec3 from = player.getEyePosition(), way = player.getLookAngle(), end = from.add(way.scale(RANGE));
        float power = mode.power;
        while (true) {
            BlockHitResult block = level.clip(new ClipContext(from, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            Vec3 at = block.getLocation();
            EntityHitResult entity = ProjectileUtil.getEntityHitResult(level, player, from, at, new AABB(from, at).inflate(1), e -> e.isPickable() && !e.isSpectator() && e != player.getVehicle());
            if (entity != null) {
                burn(player, entity.getEntity(), mode);
                end = entity.getLocation();
                break;
            }
            if (block.getType() == HitResult.Type.MISS) {
                break;
            }
            if (mode == Mode.TUNNEL) {
                tunnel(player, block, power);
                end = at;
                break;
            }
            float hardness = level.getBlockState(block.getBlockPos()).getDestroySpeed(level, block.getBlockPos());
            if (hardness > power || !dig(player, block.getBlockPos(), mode)) {
                end = at;
                break;
            }
            power -= hardness;
            if (mode == Mode.PRECISE) {
                end = at;
                break;
            }
        }
        double side = (hand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT) ? 0.35 : -0.35;
        Vec3 right = Vec3.directionFromRotation(0, player.getYRot() + 90);
        FlashPayload.send(level, from.add(right.scale(side)).add(0, -0.25, 0).add(way.scale(0.6)), end, FlashPayload.Look.LASER);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.6F, 1.8F);
    }

    private static void burn(ServerPlayer player, Entity target, Mode mode) {
        if (target.hurt(player.damageSources().playerAttack(player), DAMAGE) && mode == Mode.SMELTING) {
            target.igniteForSeconds(BURN_SECONDS);
        }
    }

    /** 3 by 3 and a few blocks deep, straight into the side that was hit. */
    private static void tunnel(ServerPlayer player, BlockHitResult hit, float hardest) {
        Direction in = hit.getDirection().getOpposite();
        Direction.Axis axis = in.getAxis();
        int x = axis == Direction.Axis.X ? 0 : 1, y = axis == Direction.Axis.Y ? 0 : 1, z = axis == Direction.Axis.Z ? 0 : 1;
        for (int depth = 0; depth < TUNNEL_DEPTH; depth++) {
            BlockPos middle = hit.getBlockPos().relative(in, depth);
            for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-x, -y, -z), middle.offset(x, y, z))) {
                if (player.level().getBlockState(pos).getDestroySpeed(player.level(), pos) <= hardest) {
                    dig(player, pos, Mode.TUNNEL);
                }
            }
        }
    }

    /** Whether the block is gone now. */
    private static boolean dig(ServerPlayer player, BlockPos pos, Mode mode) {
        ServerLevel level = player.serverLevel();
        BlockState state = level.getBlockState(pos);
        if (!Digging.isDiggable(level, pos, state) || player.blockActionRestricted(level, pos, player.gameMode.getGameModeForPlayer())) {
            return false;
        }
        List<ItemStack> drops = Digging.take(level, pos, state, TOOL, player);
        if (drops == null) {
            return false;
        }
        if (!player.hasInfiniteMaterials()) {
            drops.forEach(drop -> Block.popResource(level, pos, mode == Mode.SMELTING ? ElectricSmeltingRecipe.smelt(level, drop) : drop));
        }
        return true;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return EnergyItem.filled(stack) < 1;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(PoweredToolItem.BAR_WIDTH * EnergyItem.filled(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOR;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(mode(stack).title().copy().withStyle(ChatFormatting.GRAY));
        lines.add(EnergyItem.describe(stack));
    }
}
