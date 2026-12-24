package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Does what a hundred {@link ElectricFurnaceBlockEntity electric furnaces} do, a whole stack at a time, for the same energy. */
public class ArcFurnaceBlockEntity extends TerminalMachineBlockEntity {
    public static final int WATTS = 100 * ElectricFurnaceBlockEntity.WATTS;
    /** In J, for one item: what the small one uses. */
    public static final int EACH = ElectricFurnaceBlockEntity.WATTS * ElectricFurnaceBlockEntity.TICKS / 20;
    static final int INPUTS = 4, OUTPUTS = 8;
    private static final int CRACKLING = 20, BURNING = 10;
    private static final float DAMAGE = 4, BURNS = 5;

    /** The slot that it works on, what lies in there, and what becomes of it. */
    private int slot;
    private ItemStack load = ItemStack.EMPTY, made = ItemStack.EMPTY;

    public ArcFurnaceBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ARC_FURNACE.get(), pos, state, ArcFurnaceBlock.PATTERN, WATTS, INPUTS, OUTPUTS);
    }

    @Override
    protected boolean accepts(ItemStack stack) {
        return this.level != null && ElectricSmeltingRecipe.smelt(this.level, stack) != stack;
    }

    /** It stays with a slot until that is done, then goes on to the next. */
    @Override
    protected boolean lookInside(ServerLevel level) {
        ItemStack before = this.load;
        this.load = ItemStack.EMPTY;
        for (int i = 0; i < INPUTS; i++) {
            int next = (this.slot + i) % INPUTS;
            ItemStack stack = this.items.getStackInSlot(next);
            ItemStack result = ElectricSmeltingRecipe.smelt(level, stack);
            if (result == stack) {
                continue;
            }
            boolean room = ItemHandlerHelper.insertItemStacked(this.outputs, result.copy(), true).isEmpty();
            if (room || this.load.isEmpty()) {
                this.load = stack.copy();
                this.made = result;
            }
            if (room) {
                if (!before.isEmpty() && !ItemStack.isSameItemSameComponents(before, stack)) {
                    this.done = 0;
                }
                this.slot = next;
                return true;
            }
        }
        return false;
    }

    @Override
    protected double round() {
        return (double) EACH * this.load.getCount();
    }

    @Override
    protected void finish(ServerLevel level) {
        this.items.extractItem(this.slot, this.load.getCount(), false);
        ItemHandlerHelper.insertItemStacked(this.outputs, this.made.copy(), false);
        level.playSound(null, middle(), SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 0.7F);
    }

    /** In J, for the stack that it is at. */
    double done() {
        return this.done;
    }

    private BlockPos middle() {
        return this.worldPosition.relative(facing().getOpposite(), ArcFurnaceBlock.TO_MIDDLE).above();
    }

    /** Nobody should climb into it. */
    @Override
    protected void whileWorking(ServerLevel level, long time) {
        if (time % CRACKLING == 0) {
            level.playSound(null, middle(), SoundEvents.BLASTFURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 2, 0.6F);
        }
        if (time % BURNING == 0) {
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, new AABB(middle()).inflate(ArcFurnaceBlock.BATH, 0, ArcFurnaceBlock.BATH).expandTowards(0, 1, 0))) {
                victim.igniteForSeconds(BURNS);
                victim.hurt(level.damageSources().lava(), DAMAGE);
            }
        }
    }

    @Override
    public Component describe() {
        String key = "message.rttc.arc_furnace";
        return this.load.isEmpty() ? Component.translatable(key + ".empty") : describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        for (int slot = 0; slot < INPUTS; slot++) {
            panel.in(this.items, slot);
        }
        for (int slot = INPUTS; slot < INPUTS + OUTPUTS; slot++) {
            panel.out(this.items, slot);
        }
        panel.progress(() -> this.load.isEmpty() ? 0 : Math.min(1, this.done / round()));
    }
}
