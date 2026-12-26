package io.github.nishiki001.rttc.content.news;

import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.ProcessorBlockEntity;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModItems;
import io.github.nishiki001.rttc.registry.ModRecipes;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class PrintingPressBlockEntity extends ProcessorBlockEntity<PrintingRecipe> implements Panelled {
    public static final int POWER = 200, TICKS = 60; // 3 s
    private static final int TURN = 12; // degrees a tick

    private final Spin spin = new Spin(TURN);

    public PrintingPressBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PRINTING_PRESS.get(), pos, state, ModRecipes.PRINTING.get(), POWER, TICKS, SoundEvents.VILLAGER_WORK_CARTOGRAPHER);
    }

    @Override
    protected Optional<Made> find(ItemStack stack) {
        return super.find(stack).map(made -> {
            if (!(this.level instanceof ServerLevel level) || !made.result().is(ModItems.NEWSPAPER)) {
                return made;
            }
            ItemStack newspaper = made.result().copy(); // that one belongs to the recipe
            News.of(level.getServer()).print(level.getServer(), newspaper);
            return new Made(newspaper, made.needed(), made.extras());
        });
    }

    /** It looks up what it makes only once for a stack of paper, but there may be a new edition by now. */
    @Override
    protected void finished(ServerLevel level, ItemStack input) {
        otherInputChanged();
    }

    void clientTick(BlockState state) {
        this.spin.tick(state.getValue(KineticPart.TURNING));
    }

    /** Of the lower roller, in degrees. The other one turns against it. */
    public float angle(float partialTick) {
        return this.spin.angle(partialTick);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.WOOD;
    }
}
