package io.github.nishiki001.rttc.content.drinks;

import javax.annotation.Nullable;

import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Takes the content along as an item. */
public class KegBlockEntity extends BlockEntity implements Described {
    /** How many of a fruit it takes, and how many cups that makes. */
    public static final int FRUIT = 8, CUPS = 8;
    /** Ten minutes. */
    public static final int TIME = 12000;
    private static final int MINUTE = 1200;

    @Nullable
    private KegContent content;

    public KegBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KEG.get(), pos, state);
    }

    boolean isEmpty() {
        return this.content == null;
    }

    void fill(Brew brew) {
        this.content = new KegContent(brew, CUPS, this.level.getGameTime() + TIME);
        setChanged();
    }

    /** One cup, or nothing if there is none yet. */
    ItemStack tap() {
        if (this.content == null || this.level.getGameTime() < this.content.ready()) {
            return ItemStack.EMPTY;
        }
        ItemStack cup = ModItems.BREWS.get(this.content.brew()).toStack();
        this.content = this.content.cups() == 1 ? null : new KegContent(this.content.brew(), this.content.cups() - 1, this.content.ready());
        setChanged();
        return cup;
    }

    @Override
    public Component describe() {
        if (this.content == null) {
            return Component.translatable("message.rttc.keg.empty", FRUIT);
        }
        long left = this.content.ready() - this.level.getGameTime();
        return left > 0 ? Component.translatable("message.rttc.keg.waiting", this.content.brew().title(), (left + MINUTE - 1) / MINUTE)
                : Component.translatable("message.rttc.keg.ready", this.content.brew().title(), this.content.cups());
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        this.content = input.get(ModDataComponents.KEG);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModDataComponents.KEG, this.content);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("content");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.content != null) {
            tag.put("content", KegContent.CODEC.encodeStart(NbtOps.INSTANCE, this.content).getOrThrow());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.content = KegContent.CODEC.parse(NbtOps.INSTANCE, tag.get("content")).result().orElse(null);
    }
}
