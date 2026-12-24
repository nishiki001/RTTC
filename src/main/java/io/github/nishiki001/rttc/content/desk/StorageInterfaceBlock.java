package io.github.nishiki001.rttc.content.desk;

import net.minecraft.world.level.block.Block;

/** Every chest and crate that it touches belongs to the desk at the other end of its cable, or beside it. */
public class StorageInterfaceBlock extends Block {
    public StorageInterfaceBlock(Properties properties) {
        super(properties);
    }
}
