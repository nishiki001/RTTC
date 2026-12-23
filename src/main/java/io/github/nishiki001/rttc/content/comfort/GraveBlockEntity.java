package io.github.nishiki001.rttc.content.comfort;

import com.mojang.serialization.Codec;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Somebody's things. */
public class GraveBlockEntity extends BlockEntity implements Described {
    private static final Codec<List<ItemStack>> ITEMS = ItemStack.CODEC.listOf();

    private UUID owner = Util.NIL_UUID;
    private String name = "";
    private List<ItemStack> items = List.of();

    public GraveBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GRAVE.get(), pos, state);
    }

    void fill(Player owner, List<ItemStack> items) {
        this.owner = owner.getUUID();
        this.name = owner.getGameProfile().getName();
        this.items = List.copyOf(items);
        setChanged();
    }

    private List<ItemStack> empty() {
        List<ItemStack> all = this.items;
        this.items = List.of();
        setChanged();
        return all;
    }

    /** The owner wears again what they wore, if they have nothing better on. */
    void giveTo(Player player) {
        for (ItemStack stack : empty()) {
            EquipmentSlot slot = player.getEquipmentSlotForItem(stack);
            if (slot.isArmor() && player.getUUID().equals(this.owner) && player.getItemBySlot(slot).isEmpty()) {
                player.setItemSlot(slot, stack.copy());
            } else {
                player.getInventory().placeItemBackInInventory(stack.copy());
            }
        }
    }

    void drop() {
        empty().forEach(stack -> Block.popResource(this.level, this.worldPosition, stack.copy()));
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.grave.of", this.name, this.items.size());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putUUID("owner", this.owner);
        tag.putString("name", this.name);
        tag.put("items", ITEMS.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.items).getOrThrow());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.owner = tag.hasUUID("owner") ? tag.getUUID("owner") : Util.NIL_UUID;
        this.name = tag.getString("name");
        this.items = ITEMS.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("items")).resultOrPartial().orElse(List.of());
    }
}
