package io.github.nishiki001.rttc.content.comfort;

import io.github.nishiki001.rttc.mixin.EntityAccessor;
import io.github.nishiki001.rttc.mixin.MobBucketItemAccessor;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The fish, as the buckets that they came in. They are no entities: the client draws them, and the server has nothing to do. */
public class AquariumBlockEntity extends BlockEntity {
    public static final int ROOM = 3;

    private final List<ItemStack> fish = new ArrayList<>();
    /** What the client draws, made when it is first needed. */
    @Nullable
    private List<Entity> shoal;

    public AquariumBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AQUARIUM.get(), pos, state);
    }

    static boolean isFish(ItemStack stack) {
        return stack.getItem() instanceof MobBucketItem bucket && bucket.content.is(FluidTags.WATER);
    }

    public List<ItemStack> fish() {
        return this.fish;
    }

    boolean add(ItemStack bucket) {
        if (this.fish.size() >= ROOM) {
            return false;
        }
        this.fish.add(bucket.copyWithCount(1));
        changed();
        return true;
    }

    /** The last one that went in. */
    ItemStack take() {
        ItemStack bucket = this.fish.removeLast();
        changed();
        return bucket;
    }

    /** Whoever breaks the tank has the fish at their feet. */
    void release() {
        for (ItemStack bucket : this.fish) {
            ((MobBucketItem) bucket.getItem()).checkExtraContent(null, this.level, bucket, this.worldPosition);
        }
        this.fish.clear();
    }

    private void changed() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** Only for the client. */
    public List<Entity> shoal() {
        if (this.shoal == null) {
            this.shoal = new ArrayList<>();
            for (ItemStack bucket : this.fish) {
                Entity one = ((MobBucketItemAccessor) bucket.getItem()).rttc$type().create(this.level);
                if (one != null) {
                    if (one instanceof Bucketable bucketable) {
                        bucketable.loadFromBucketTag(bucket.getOrDefault(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).copyTag());
                    }
                    ((EntityAccessor) one).rttc$setInWater(true);
                    this.shoal.add(one);
                }
            }
        }
        return this.shoal;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ListTag list = new ListTag();
        this.fish.forEach(bucket -> list.add(bucket.save(registries)));
        tag.put("fish", list);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fish.clear();
        this.shoal = null;
        for (Tag bucket : tag.getList("fish", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registries, bucket).filter(AquariumBlockEntity::isFish).ifPresent(this.fish::add);
        }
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
