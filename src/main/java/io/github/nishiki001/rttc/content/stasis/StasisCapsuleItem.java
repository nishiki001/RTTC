package io.github.nishiki001.rttc.content.stasis;

import io.github.nishiki001.rttc.registry.ModItems;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Holds one creature with everything about it, until it is let out again. The creature is in vanilla's own component for that, as in a spawn egg. */
public class StasisCapsuleItem extends Item {
    /** In bytes, saved. More than any creature needs, unless somebody packs capsules with donkeys full of capsules into a donkey. */
    private static final int MOST = 32_768;
    /** A monster has to be weaker than this part of its health. */
    private static final float WEAK = 0.5F;
    /** Places that a villager keeps for itself. The others get them back. */
    private static final List<MemoryModuleType<GlobalPos>> CLAIMS =
            List.of(MemoryModuleType.HOME, MemoryModuleType.JOB_SITE, MemoryModuleType.POTENTIAL_JOB_SITE, MemoryModuleType.MEETING_POINT);

    public StasisCapsuleItem(Properties properties) {
        super(properties);
    }

    public static boolean isFull(ItemStack capsule) {
        return capsule.has(DataComponents.ENTITY_DATA);
    }

    /** Before the creature gets to do something with the click, or villagers would trade and horses let you ride. */
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        ItemStack capsule = event.getItemStack();
        if (!capsule.is(ModItems.STASIS_CAPSULE) || !(event.getTarget() instanceof LivingEntity target)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (event.getLevel() instanceof ServerLevel level) {
            Player player = event.getEntity();
            Component problem = isFull(capsule) ? Component.translatable("message.rttc.stasis_capsule.full") : capture(level, player, target, capsule);
            if (problem != null) {
                player.displayClientMessage(problem, true);
            }
        }
    }

    /** What is wrong, or null. */
    @Nullable
    static Component capture(ServerLevel level, Player player, LivingEntity target, ItemStack capsule) {
        if (!(target instanceof Mob mob) || !mob.isAlive() || mob.getType().is(Tags.EntityTypes.BOSSES) || mob.getType().is(Tags.EntityTypes.CAPTURING_NOT_SUPPORTED) || !player.mayBuild()) {
            return Component.translatable("message.rttc.stasis_capsule.never");
        }
        if (mob instanceof OwnableEntity pet && pet.getOwnerUUID() != null && !pet.getOwnerUUID().equals(player.getUUID())) {
            return Component.translatable("message.rttc.stasis_capsule.not_yours");
        }
        if (mob.isPassenger() || mob.isVehicle()) {
            return Component.translatable("message.rttc.stasis_capsule.riding");
        }
        if (mob instanceof Enemy && mob.getHealth() > mob.getMaxHealth() * WEAK) {
            return Component.translatable("message.rttc.stasis_capsule.too_strong");
        }
        if (mob instanceof Villager villager) {
            CLAIMS.forEach(claim -> {
                villager.releasePoi(claim);
                villager.getBrain().eraseMemory(claim);
            });
        }
        mob.dropLeash(true, true);
        CompoundTag tag = new CompoundTag();
        if (!mob.save(tag) || tag.sizeInBytes() > MOST) {
            return Component.translatable("message.rttc.stasis_capsule.never");
        }
        capsule.set(DataComponents.ENTITY_DATA, CustomData.of(tag));
        effect(level, mob);
        mob.discard();
        return null;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack capsule = context.getItemInHand();
        if (!isFull(capsule) || context.getPlayer() != null && !context.getPlayer().mayBuild()) {
            return InteractionResult.PASS;
        }
        if (context.getLevel() instanceof ServerLevel level) {
            BlockPos pos = context.getClickedPos();
            boolean open = level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
            if (!release(level, Vec3.atBottomCenterOf(open ? pos : pos.relative(context.getClickedFace())), context.getRotation() + 180, capsule)) {
                if (context.getPlayer() != null) {
                    context.getPlayer().displayClientMessage(Component.translatable("message.rttc.stasis_capsule.no_room"), true);
                }
                return InteractionResult.FAIL;
            }
        }
        return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
    }

    static boolean release(ServerLevel level, Vec3 at, float turn, ItemStack capsule) {
        CompoundTag tag = capsule.get(DataComponents.ENTITY_DATA).copyTag();
        Entity entity = EntityType.create(tag, level).orElse(null);
        if (entity == null) {
            return false;
        }
        entity.moveTo(at.x, at.y, at.z, Mth.wrapDegrees(turn), 0);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.resetFallDistance();
        if (!level.noCollision(entity)) {
            return false;
        }
        for (ServerLevel other : level.getServer().getAllLevels()) {
            if (other.getEntity(entity.getUUID()) != null) { // somebody copied the capsule in creative mode
                entity.setUUID(UUID.randomUUID());
            }
        }
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired(); // it was worth a capsule to somebody
        }
        if (!level.addFreshEntity(entity)) {
            return false;
        }
        capsule.remove(DataComponents.ENTITY_DATA);
        effect(level, entity);
        return true;
    }

    private static void effect(ServerLevel level, Entity entity) {
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY(0.5), entity.getZ(), 40, 0.3, 0.4, 0.3, 0.05);
        level.playSound(null, entity.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.3F);
    }

    @Override
    public Component getName(ItemStack capsule) {
        return EntityType.by(capsule.getOrDefault(DataComponents.ENTITY_DATA, CustomData.EMPTY).getUnsafe())
                .<Component>map(type -> Component.translatable("item.rttc.stasis_capsule.with", type.getDescription())).orElseGet(() -> super.getName(capsule));
    }

    /** Not into a bundle or a shulker box, which would then hold a whole herd. */
    @Override
    public boolean canFitInsideContainerItems() {
        return false;
    }
}
