package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModRecipes;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Presses powder into gems, see {@link ImplodingRecipe}. The TNT is only used up at the end of a round, when it goes off. */
public class ImplosionCompressorBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 4000;
    /** In J. */
    public static final int EACH = 20_000;
    static final int INPUT = 0, TNT = 1, OUTPUT = 2;

    /** What it is at, or would be if it had enough of everything. */
    @Nullable
    private ImplodingRecipe recipe;
    private boolean enough;

    public ImplosionCompressorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.IMPLOSION_COMPRESSOR.get(), pos, state, ImplosionCompressorBlock.PATTERN, WATTS, 2, 1);
    }

    @Nullable
    private static ImplodingRecipe find(Level level, ItemStack stack) {
        return stack.isEmpty() ? null : level.getRecipeManager().getRecipeFor(ModRecipes.IMPLODING.get(), new SingleRecipeInput(stack), level).map(RecipeHolder::value).orElse(null);
    }

    @Override
    protected boolean accepts(int slot, ItemStack stack) {
        return slot == TNT ? stack.is(ModBlocks.INDUSTRIAL_TNT.asItem()) : this.level != null && find(this.level, stack) != null;
    }

    private ItemStack result() {
        return this.recipe.getResultItem(this.level.registryAccess()).copy();
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        ItemStack input = this.items.getStackInSlot(INPUT);
        ImplodingRecipe next = find(level, input);
        if (next != this.recipe && this.recipe != null) {
            this.done = 0;
        }
        this.recipe = next;
        this.enough = next != null && input.getCount() >= next.inputCount() && this.items.getStackInSlot(TNT).getCount() >= next.usedUp().getCount();
        return this.enough && ItemHandlerHelper.insertItemStacked(this.outputs, result(), true).isEmpty();
    }

    @Override
    protected double round() {
        return EACH;
    }

    @Override
    protected void finish(ServerLevel level) {
        this.items.extractItem(INPUT, this.recipe.inputCount(), false);
        this.items.extractItem(TNT, this.recipe.usedUp().getCount(), false);
        ItemHandlerHelper.insertItemStacked(this.outputs, result(), false);
        Vec3 middle = Vec3.atCenterOf(this.worldPosition.relative(facing().getOpposite()).above());
        level.sendParticles(ParticleTypes.EXPLOSION, middle.x, middle.y, middle.z, 1, 0, 0, 0, 0);
        level.playSound(null, middle.x, middle.y, middle.z, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 0.6F, 0.6F);
    }

    @Override
    public Component describe() {
        String key = "message.rttc.implosion_compressor";
        if (this.recipe == null) {
            return Component.translatable(key + ".empty");
        }
        return this.enough ? describeWork(key) : Component.translatable(key + ".needs", this.recipe.inputCount(), this.items.getStackInSlot(INPUT).getHoverName(), this.recipe.usedUp().getCount());
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.in(this.items, INPUT);
        panel.in(this.items, TNT);
        panel.out(this.items, OUTPUT);
        panel.progress(() -> this.recipe == null ? 0 : Math.min(1, this.done / EACH));
    }
}
