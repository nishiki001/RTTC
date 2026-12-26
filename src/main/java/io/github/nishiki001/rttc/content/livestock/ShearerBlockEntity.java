package io.github.nishiki001.rttc.content.livestock;

import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** One sheep after the other. */
public class ShearerBlockEntity extends GathererBlockEntity implements Panelled {
    public static final int POWER = 200, RANGE = 4;
    /** Ticks for one sheep at 1 rad/s. */
    private static final int SHEEP_WORK = 60;
    private int progress;
    private final Spin roller = new Spin(24);

    public ShearerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SHEARER.get(), pos, state, POWER);
    }

    void clientTick() {
        this.roller.tick(getBlockState().getValue(KineticPart.TURNING));
    }

    /** Of the roller with the blades, in degrees, for the renderer. */
    public float angle(float partialTick) {
        return this.roller.angle(partialTick);
    }

    @Override
    protected void work(ServerLevel level) {
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        this.progress += network == null ? 0 : network.speed();
        if (this.progress < SHEEP_WORK) {
            return;
        }
        this.progress = 0;
        List<Sheep> sheep = level.getEntitiesOfClass(Sheep.class, new AABB(this.worldPosition).inflate(RANGE, 1, RANGE), s -> s.isShearable(null, ItemStack.EMPTY, level, s.blockPosition()));
        if (!sheep.isEmpty()) {
            Sheep next = sheep.get(level.random.nextInt(sheep.size()));
            put(level, next.onSheared(null, ItemStack.EMPTY, level, next.blockPosition()));
        }
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.WOOD;
    }
}
