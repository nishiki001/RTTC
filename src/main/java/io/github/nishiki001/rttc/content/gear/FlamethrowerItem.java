package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.oil.DieselTank;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.machine.ItemTank;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;

/** A stream of burning diesel as long as the button is held. It burns creatures, plants and snow away, but never sets the world on fire. */
public class FlamethrowerItem extends Item {
    /** In mB, and mB a tick: 40 seconds. */
    public static final int CAPACITY = 4000, THIRST = 5;
    /** Ticks from one look at what it hits to the next. */
    static final int INTERVAL = 4;
    private static final int FOREVER = 72000, SOUND_INTERVAL = 6, FLAMES = 10, BAR_COLOUR = 0xF08020;
    private static final double RANGE = 8;
    /** How wide the stream is: at the nozzle, and more for each block. */
    private static final double NARROW = 0.3, WIDER = 0.12;
    private static final float DAMAGE = 5, BURNING = 5;

    public FlamethrowerItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Both kinds of diesel, and what goes in becomes what is in there already. */
    public static ItemTank tank(ItemStack stack) {
        return new ItemTank(stack, CAPACITY, DieselTank::isDiesel) {
            @Override
            public int fill(FluidStack resource, FluidAction action) {
                return super.fill(DieselTank.mixed(getFluid(), resource), action);
            }
        };
    }

    private static boolean canFire(Player player, ItemStack stack) {
        return !player.isEyeInFluidType(NeoForgeMod.WATER_TYPE.value()) && (player.hasInfiniteMaterials() || ItemTank.amount(stack) >= THIRST);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (canFire(player, stack)) {
            return ItemUtils.startUsingInstantly(level, player, hand);
        }
        if (ItemTank.amount(stack) < THIRST) {
            player.displayClientMessage(Component.translatable("message.rttc.flamethrower.empty"), true);
        }
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity user, ItemStack stack, int left) {
        if (!(user instanceof Player player)) {
            return;
        }
        if (!canFire(player, stack)) {
            player.stopUsingItem();
            return;
        }
        Vec3 from = player.getEyePosition(), way = player.getLookAngle();
        BlockHitResult hit = level.clip(new ClipContext(from, from.add(way.scale(RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, player));
        int used = FOREVER - left;
        if (!(level instanceof ServerLevel server)) {
            flames(level, player, way, hit.getLocation().distanceTo(from), used);
            return;
        }
        if (!player.hasInfiniteMaterials()) {
            ItemTank.use(stack, THIRST);
        }
        if (used % INTERVAL == 0) {
            burn(server, player, from, way, hit.getLocation().distanceTo(from));
            if (hit.getType() == HitResult.Type.BLOCK && player instanceof ServerPlayer owner && owner.mayBuild()) {
                clear(server, owner, hit.getBlockPos());
            }
        }
    }

    /** Everybody in the stream but its owner, their pets, and players they may not hurt. */
    private static void burn(ServerLevel level, Player player, Vec3 from, Vec3 way, double reach) {
        DamageSource fire = new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.IN_FIRE), player);
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, from.add(way.scale(reach))).inflate(1.5), other -> isFair(other, player))) {
            Vec3 middle = other.getBoundingBox().getCenter(), to = middle.subtract(from);
            double far = to.dot(way), half = other.getBbWidth() / 2;
            if (far < 0 || far > reach + half) {
                continue;
            }
            Vec3 nearest = from.add(way.scale(far));
            AABB wide = other.getBoundingBox().inflate(NARROW + WIDER * far);
            if (wide.contains(nearest) && player.hasLineOfSight(other) && other.hurt(fire, DAMAGE)) {
                other.igniteForSeconds(BURNING);
            }
        }
    }

    private static boolean isFair(LivingEntity other, Player player) {
        return other != player && other.isAlive() && !other.isSpectator() && !other.isPassengerOfSameVehicle(player) && !(other instanceof OwnableEntity pet && pet.getOwnerUUID() != null)
                && !(other instanceof Player enemy && !player.canHarmPlayer(enemy));
    }

    /** Plants and snow around the place that it hits burn away, and ice becomes water. */
    private static void clear(ServerLevel level, ServerPlayer player, BlockPos middle) {
        for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-1, -1, -1), middle.offset(1, 1, 1))) {
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(ModTags.BURNS_AWAY)) {
                Digging.take(level, pos.immutable(), state, ItemStack.EMPTY, player);
            } else if (state.is(Blocks.ICE)) {
                Digging.place(level, pos.immutable(), level.dimensionType().ultraWarm() ? Blocks.AIR.defaultBlockState() : IceBlock.meltsInto(), player);
            }
        }
    }

    /** Along the stream, so that none come out behind a wall. Everybody near sees them. */
    private static void flames(Level level, Player player, Vec3 way, double reach, int used) {
        RandomSource random = level.random;
        Vec3 right = way.cross(new Vec3(0, 1, 0)).normalize().scale((player.getUsedItemHand() == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT) ? 0.35 : -0.35);
        Vec3 nozzle = player.getEyePosition().add(right).add(0, -0.3, 0).add(way.scale(0.9)), end = player.getEyePosition().add(way.scale(Math.max(1, reach - 0.2)));
        for (int i = 0; i < FLAMES; i++) {
            double part = random.nextDouble(), wide = (NARROW + WIDER * reach) * part * 0.6;
            Vec3 at = nozzle.lerp(end, part).add(random.nextGaussian() * wide, random.nextGaussian() * wide, random.nextGaussian() * wide);
            level.addParticle(i == 0 && part > 0.6 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, at.x, at.y, at.z, way.x * 0.08, way.y * 0.08 + 0.01, way.z * 0.08);
        }
        if (used % SOUND_INTERVAL == 0) {
            level.playLocalSound(player, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.3F, 0.6F + random.nextFloat() * 0.2F);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return FOREVER;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.flamethrower", ItemTank.amount(stack), CAPACITY).withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return ItemTank.amount(stack) < CAPACITY;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Mth.ceil((float) PoweredToolItem.BAR_WIDTH * ItemTank.amount(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return BAR_COLOUR;
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack before, ItemStack after, boolean slotChanged) {
        return slotChanged || !after.is(before.getItem());
    }
}
