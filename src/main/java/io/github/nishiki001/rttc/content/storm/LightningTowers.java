package io.github.nishiki001.rttc.content.storm;

import io.github.nishiki001.rttc.registry.ModAttachments;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** The loaded towers of a level, so that none of them has to search the world for lightning or for its neighbours. */
public final class LightningTowers {
    /** Within so many blocks only the highest one draws lightning. */
    static final int SHADOW = 64;

    private final Set<LightningTowerBlockEntity> towers = new HashSet<>();

    static LightningTowers of(ServerLevel level) {
        return level.getData(ModAttachments.LIGHTNING_TOWERS);
    }

    void add(LightningTowerBlockEntity tower) {
        this.towers.add(tower);
    }

    void remove(LightningTowerBlockEntity tower) {
        this.towers.remove(tower);
    }

    boolean isInShadow(LightningTowerBlockEntity tower) {
        for (LightningTowerBlockEntity other : this.towers) {
            if (other != tower && other.isStanding() && isHigher(other.tip(), tower.tip())) {
                return true;
            }
        }
        return false;
    }

    /** Whether the first one takes the lightning from the second one. Of two that are equally high one always does. */
    static boolean isHigher(BlockPos first, BlockPos second) {
        long x = first.getX() - second.getX(), z = first.getZ() - second.getZ();
        return x * x + z * z < SHADOW * SHADOW && (first.getY() != second.getY() ? first.getY() > second.getY() : first.asLong() > second.asLong());
    }

    /** Any lightning, also from the weather or a trident. Asks the lightning, not the rod: a rod can also be switched on by hand. */
    public static void onLightning(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof LightningBolt bolt) {
            BlockPos rod = BlockPos.containing(bolt.getX(), bolt.getY() - 1e-6, bolt.getZ()); // as LightningBolt does
            for (LightningTowerBlockEntity tower : of(level).towers) {
                tower.look(); // which is also how it learns its size
                if (tower.tip().equals(rod)) {
                    tower.strike(level);
                    return;
                }
            }
        }
    }
}
