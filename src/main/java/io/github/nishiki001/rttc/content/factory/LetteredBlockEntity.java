package io.github.nishiki001.rttc.content.factory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Something with a line of text from a name tag, and a colour from a dye. */
public abstract class LetteredBlockEntity extends BlockEntity {
    private String text;
    private DyeColor colour = DyeColor.RED;

    protected LetteredBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, String text) {
        super(type, pos, state);
        this.text = text;
    }

    /** For useItemOn. The tag stays, the dye is used up. */
    static ItemInteractionResult use(ItemStack stack, Level level, BlockPos pos, Player player) {
        Component name = stack.is(Items.NAME_TAG) ? stack.get(DataComponents.CUSTOM_NAME) : null;
        DyeColor dye = DyeColor.getColor(stack);
        if (name == null && dye == null || !player.mayBuild() || !(level.getBlockEntity(pos) instanceof LetteredBlockEntity sign)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide && (name != null ? sign.write(name.getString()) : sign.paint(dye))) {
            level.playSound(null, pos, name != null ? SoundEvents.GLASS_HIT : SoundEvents.DYE_USE, SoundSource.BLOCKS, 1, 1);
            if (dye != null) {
                stack.consume(1, player);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Whether it said something else before. An anvil doesn't allow more than 50 letters. */
    private boolean write(String text) {
        boolean other = !text.equals(this.text);
        this.text = text;
        changed(other);
        return other;
    }

    private boolean paint(DyeColor colour) {
        boolean other = colour != this.colour;
        this.colour = colour;
        changed(other);
        return other;
    }

    private void changed(boolean really) {
        if (really) {
            setChanged();
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    public String text() {
        return this.text;
    }

    public DyeColor colour() {
        return this.colour;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("text", this.text);
        tag.putString("colour", this.colour.getName());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.text = tag.getString("text");
        this.colour = DyeColor.byName(tag.getString("colour"), DyeColor.RED);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
