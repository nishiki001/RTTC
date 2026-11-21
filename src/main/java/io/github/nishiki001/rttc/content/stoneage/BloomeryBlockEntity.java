package io.github.nishiki001.rttc.content.stoneage;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bloomery contents as counts. Ore and fuel types are not kept (all ores give iron ingots, coal and charcoal burn the
 * same), so a broken bloomery returns raw iron and charcoal for what was left in it.
 */
public class BloomeryBlockEntity extends BlockEntity {
    public static final int CAPACITY = 8;
    public static final int TICKS_PER_ORE = 300; // 15 s
    private int ore;
    private int fuel;
    private int ingots;
    private int progress;

    public BloomeryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOOMERY.get(), pos, state);
    }

    public int addOre(int amount) {
        int added = Math.max(0, Math.min(amount, CAPACITY - this.ore));
        this.ore += added;
        setChanged();
        return added;
    }

    public int addFuel(int amount) {
        int added = Math.max(0, Math.min(amount, CAPACITY - this.fuel));
        this.fuel += added;
        setChanged();
        return added;
    }

    /** Lights the bloomery, or returns the message saying why it can't. */
    @Nullable
    public Component tryLight() {
        if (isLit()) {
            return Component.translatable("message.rttc.bloomery.already_lit");
        }
        if (this.ore == 0) {
            return Component.translatable("message.rttc.bloomery.no_ore");
        }
        if (this.fuel < this.ore) {
            return Component.translatable("message.rttc.bloomery.need_fuel", this.ore, this.fuel);
        }
        if (this.ingots + this.ore > CAPACITY * 2) {
            return Component.translatable("message.rttc.bloomery.take_ingots");
        }
        setLit(true);
        return null;
    }

    public Component status() {
        return Component.translatable(isLit() ? "message.rttc.bloomery.status_lit" : "message.rttc.bloomery.status",
                this.ore, this.fuel, this.ingots);
    }

    public ItemStack takeIngots() {
        ItemStack out = this.ingots > 0 ? new ItemStack(Items.IRON_INGOT, this.ingots) : ItemStack.EMPTY;
        this.ingots = 0;
        setChanged();
        return out;
    }

    public boolean isLit() {
        return getBlockState().getValue(BloomeryBlock.LIT);
    }

    private void setLit(boolean lit) {
        if (this.level != null && isLit() != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(BloomeryBlock.LIT, lit), Block.UPDATE_ALL);
        }
        if (!lit) {
            this.progress = 0;
        }
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, BloomeryBlockEntity be) {
        if (!state.getValue(BloomeryBlock.LIT)) {
            return;
        }
        if (++be.progress >= TICKS_PER_ORE) {
            be.progress = 0;
            be.ore--;
            be.fuel--;
            be.ingots++;
            if (be.ore <= 0 || be.fuel <= 0) {
                be.setLit(false);
            }
        }
        be.setChanged();
    }

    public void dropContents(Level level, BlockPos pos) {
        if (this.ore > 0) Block.popResource(level, pos, new ItemStack(Items.RAW_IRON, this.ore));
        if (this.fuel > 0) Block.popResource(level, pos, new ItemStack(Items.CHARCOAL, this.fuel));
        if (this.ingots > 0) Block.popResource(level, pos, new ItemStack(Items.IRON_INGOT, this.ingots));
        this.ore = this.fuel = this.ingots = 0;
    }

    public int ore() { return this.ore; }
    public int fuel() { return this.fuel; }
    public int ingots() { return this.ingots; }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ore", this.ore);
        tag.putInt("fuel", this.fuel);
        tag.putInt("ingots", this.ingots);
        tag.putInt("progress", this.progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.ore = tag.getInt("ore");
        this.fuel = tag.getInt("fuel");
        this.ingots = tag.getInt("ingots");
        this.progress = tag.getInt("progress");
    }
}
