package io.github.nishiki001.rttc.content.raid;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.event.EventHooks;

/** Who comes to a raid, and from where. Nobody who breaks blocks. */
final class Wave {
    private static final int TRIES = 12, MOST = 24;
    /** Up or down from the siren. */
    private static final int STEEP = 16;
    /** To both sides of the way they come. */
    private static final double SPREAD = 0.6;

    private record Kind(EntityType<? extends Mob> type, int level) {}

    /** From which level on. */
    private static final List<Kind> KINDS = List.of(new Kind(EntityType.ZOMBIE, 1), new Kind(EntityType.ZOMBIE, 1), new Kind(EntityType.SPIDER, 2), new Kind(EntityType.SKELETON, 2), new Kind(EntityType.HUSK, 3),
            new Kind(EntityType.STRAY, 4), new Kind(EntityType.CAVE_SPIDER, 5), new Kind(EntityType.PILLAGER, 6), new Kind(EntityType.VINDICATOR, 7), new Kind(EntityType.WITCH, 8));
    /** The last wave of a raid brings one from this level on. */
    static final int BRUTE = 3;

    private Wave() {}

    static int waves(int level) {
        return level < 5 ? 3 : level < 8 ? 4 : 5;
    }

    static int size(int level, int players) {
        return Math.min(MOST, 3 + level + 2 * (players - 1));
    }

    /** Returns how many have come. Fewer, or none, if there is no ground for them. */
    static int spawn(ServerLevel level, Raider raider, int strength, int count, boolean last, Direction from, int near, int far) {
        List<Kind> kinds = KINDS.stream().filter(kind -> kind.level <= strength).toList();
        int come = 0;
        for (int i = 0; i < count; i++) {
            boolean brute = last && i == 0 && strength >= BRUTE;
            Mob mob = (brute ? EntityType.HUSK : kinds.get(level.random.nextInt(kinds.size())).type).create(level);
            if (mob == null) {
                continue;
            }
            if (brute) {
                strengthen(mob);
            }
            Vec3 place = place(level, raider.siren(), mob, from, near, far);
            if (place == null) {
                continue;
            }
            mob.moveTo(place.x, place.y, place.z, from.toYRot() + 180, 0);
            SpawnGroupData grown = mob instanceof Zombie ? new Zombie.ZombieGroupData(false, false) : null;
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, grown);
            mob.ejectPassengers(); // some spiders bring a skeleton, which would steer them past the siren
            if (mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) { // against the sun
                ItemStack helmet = new ItemStack(Items.IRON_HELMET);
                helmet.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
                mob.setItemSlot(EquipmentSlot.HEAD, helmet);
            }
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                mob.setDropChance(slot, 0);
            }
            change(mob, Attributes.MAX_HEALTH, 0.08 * (strength - 1), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            AttributeInstance sight = mob.getAttribute(Attributes.FOLLOW_RANGE); // the siren is that far
            if (sight != null) {
                sight.setBaseValue(Math.max(sight.getBaseValue(), 48));
            }
            mob.setHealth(mob.getMaxHealth());
            mob.setPersistenceRequired();
            mob.setData(ModAttachments.RAIDER, raider);
            if (level.addFreshEntity(mob)) {
                Raider.poof(mob);
                come++;
            }
        }
        return come;
    }

    private static void strengthen(Mob mob) {
        change(mob, Attributes.SCALE, 0.7, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(70);
        change(mob, Attributes.ATTACK_DAMAGE, 5, AttributeModifier.Operation.ADD_VALUE);
        change(mob, Attributes.KNOCKBACK_RESISTANCE, 1, AttributeModifier.Operation.ADD_VALUE);
    }

    private static void change(Mob mob, Holder<Attribute> attribute, double by, AttributeModifier.Operation operation) {
        AttributeInstance instance = mob.getAttribute(attribute);
        if (instance != null) {
            instance.addPermanentModifier(new AttributeModifier(RTTC.id("raid"), by, operation));
        }
    }

    /** On dry ground, in a chunk where things move. */
    @Nullable
    static Vec3 place(ServerLevel level, BlockPos siren, Mob mob, Direction from, int near, int far) {
        RandomSource random = level.random;
        for (int i = 0; i < TRIES; i++) {
            double angle = Math.atan2(from.getStepZ(), from.getStepX()) + (random.nextDouble() * 2 - 1) * SPREAD, distance = Mth.lerp(random.nextDouble(), near, far);
            BlockPos at = BlockPos.containing(siren.getX() + 0.5 + Math.cos(angle) * distance, siren.getY(), siren.getZ() + 0.5 + Math.sin(angle) * distance);
            if (KineticNetworks.loadedChunk(level, at) == null || !level.isPositionEntityTicking(at)) {
                continue;
            }
            BlockPos ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
            Vec3 feet = Vec3.atBottomCenterOf(ground);
            if (Math.abs(ground.getY() - siren.getY()) <= STEEP && level.getFluidState(ground.below()).isEmpty() && level.noCollision(mob.getDimensions(mob.getPose()).makeBoundingBox(feet))) {
                return feet;
            }
        }
        return null;
    }
}
