package io.github.nishiki001.rttc.content.potion;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.moon.AuraBlockEntity;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Keeps the effects of a potion on whoever is near. It takes about as much as if everybody drank it, so it saves the drinking and not the potion. */
public class VaporizerBlockEntity extends AuraBlockEntity {
    public static final int WATTS = 200;
    /** How often it gives the effects anew, in seconds, and how long they last then, in ticks: long enough that night vision doesn't flicker. */
    static final int EVERY = 5, LASTS = 300;

    enum Whom {
        EVERYBODY, PLAYERS, MONSTERS;

        boolean includes(LivingEntity entity) {
            return this == EVERYBODY || (this == PLAYERS ? entity instanceof Player : entity instanceof Enemy);
        }

        Whom next() {
            return values()[(ordinal() + 1) % values().length];
        }

        Component text() {
            return Component.translatable("gui.rttc.vaporizer." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** Nothing that works at once: it would heal or kill without end. */
    public final SavedTank tank = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.POTION) && PotionFluid.lasts(PotionFluid.contents(f)) > 0);
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    private Whom whom = Whom.EVERYBODY;
    private int seconds;

    public VaporizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VAPORIZER.get(), pos, state, WATTS);
    }

    /** For one of them for so many seconds, in mB. */
    static int price(PotionContents contents) {
        return Mth.positiveCeilDiv(PotionFluid.BOTTLE * EVERY * 20, Math.max(1, PotionFluid.lasts(contents)));
    }

    @Override
    protected void second(ServerLevel level, boolean needed) {
        super.second(level, needed && !this.tank.isEmpty() && !level.hasNeighborSignal(this.worldPosition));
    }

    @Override
    protected void work(ServerLevel level) {
        if (this.seconds++ % EVERY != 0) {
            return;
        }
        PotionContents contents = PotionFluid.contents(this.tank.getFluid());
        int price = price(contents);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(this.worldPosition).inflate(RADIUS), e -> this.whom.includes(e) && e.isAffectedByPotions() && !e.isSpectator())) {
            if (this.tank.getFluidAmount() < price) {
                this.tank.setFluid(FluidStack.EMPTY); // not enough for anybody
                setChanged();
                return;
            }
            this.tank.drain(price, IFluidHandler.FluidAction.EXECUTE);
            for (MobEffectInstance effect : contents.getAllEffects()) {
                if (!effect.getEffect().value().isInstantenous()) {
                    entity.addEffect(new MobEffectInstance(effect.getEffect(), LASTS, effect.getAmplifier(), true, false, true));
                }
            }
        }
    }

    /** The button. */
    void change() {
        this.whom = this.whom.next();
        setChanged();
    }

    @Override
    public Component describe() {
        return this.level.hasNeighborSignal(this.worldPosition) ? Component.translatable("message.rttc.vaporizer.stopped")
                : this.tank.isEmpty() ? Component.translatable("message.rttc.vaporizer.no_potion")
                : this.energy.energy() < WATTS ? super.describe()
                : Component.translatable(running(), PotionFluid.name(PotionFluid.contents(this.tank.getFluid())), RADIUS);
    }

    @Override
    protected String running() {
        return "message.rttc.vaporizer.running";
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.tank).button(() -> this.whom.text(), player -> change());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("whom", this.whom.ordinal());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        this.whom = Whom.values()[Mth.clamp(tag.getInt("whom"), 0, Whom.values().length - 1)];
    }
}
