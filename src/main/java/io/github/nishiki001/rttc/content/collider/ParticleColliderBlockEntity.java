package io.github.nishiki001.rttc.content.collider;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Speeds up what is in it for {@link #ROUND} and lets it crash into itself. Something else comes out. */
public class ParticleColliderBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 2_000_000;
    /** In J, for one crash. */
    public static final int ROUND = 100_000_000;
    /** With all its power. */
    public static final int TICKS = ROUND / (WATTS / 20);
    static final int INPUT = 0, SLOTS = 4;
    private static final int HUM = 40;

    private final RecipeManager.CachedCheck<SingleRecipeInput, CollidingRecipe> recipes = RecipeManager.createCheck(ModRecipes.COLLIDING.get());
    /** What the next crash makes, or nothing. */
    private ItemStack result = ItemStack.EMPTY;

    public ParticleColliderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PARTICLE_COLLIDER.get(), pos, state, ParticleColliderBlock.PATTERN, WATTS, INPUT + 1, SLOTS - INPUT - 1);
    }

    private ItemStack made(ItemStack from) {
        return from.isEmpty() || this.level == null ? ItemStack.EMPTY
                : this.recipes.getRecipeFor(new SingleRecipeInput(from), this.level).map(r -> r.value().getResultItem(this.level.registryAccess()).copy()).orElse(ItemStack.EMPTY);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return !made(stack).isEmpty();
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        this.result = made(this.items.getStackInSlot(INPUT));
        return !this.result.isEmpty() && ItemHandlerHelper.insertItemStacked(this.outputs, this.result.copy(), true).isEmpty();
    }

    @Override
    protected double round() {
        return ROUND;
    }

    private Vec3 detector() {
        return Vec3.atCenterOf(this.worldPosition.relative(facing().getOpposite(), ParticleColliderBlock.TO_DETECTOR).above());
    }

    @Override
    protected void startedOrStopped(ServerLevel level, boolean works) {
        Vec3 at = detector();
        level.playSound(null, at.x, at.y, at.z, works ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2, 0.5F);
        show();
    }

    /** It hums higher the faster the beams are. */
    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            show();
        }
        if (time % HUM == 0) {
            Vec3 at = detector();
            level.playSound(null, at.x, at.y, at.z, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 2, 0.5F + 1.5F * progress(0));
        }
    }

    @Override
    protected void finish(ServerLevel level) {
        ItemHandlerHelper.insertItemStacked(this.outputs, this.result.copy(), false);
        this.items.extractItem(INPUT, 1, false);
        Vec3 at = detector();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1, 1.6F);
        level.sendParticles(ParticleTypes.FLASH, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 60, 0, 0, 0, 0.35);
        show();
    }

    @Override
    public Component describe() {
        String key = "message.rttc.particle_collider";
        return this.result.isEmpty() ? Component.translatable(key + ".empty") : describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.in(this.items, INPUT);
        for (int slot = INPUT + 1; slot < SLOTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.progress(() -> this.done / ROUND);
    }
}
