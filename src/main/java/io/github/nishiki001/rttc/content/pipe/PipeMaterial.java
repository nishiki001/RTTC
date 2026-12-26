package io.github.nishiki001.rttc.content.pipe;

/** What an item pipe is made of decides what it does. */
public enum PipeMaterial {
    /** Slow, but there from the start. Doesn't connect to bronze, so that two lines can lie side by side. */
    STONE("stone_pipe", 1),
    BRONZE("item_pipe", 2),
    /** Lets items out at one side only, see {@link OneWayPipeBlock}. */
    IRON("iron_pipe", 2),
    GOLD("golden_pipe", 5),
    /** Sends items where the player wants them, see {@link SortingPipeBlock}. */
    DIAMOND("diamond_pipe", 2),
    /** Shares out evenly what comes in. */
    TIN("tin_pipe", 2),
    /** Takes items out of inventories, see {@link ExtractorPipeBlock}. */
    WOOD("wooden_pipe", 2),
    /** Only those that the player chooses, see {@link ChoosingPipeBlock}. */
    CHOOSING("choosing_pipe", 2),
    /** Picks up items from the ground, see {@link ObsidianPipeBlock}. */
    OBSIDIAN("obsidian_pipe", 2),
    /** Gives a signal, see {@link RedstonePipeBlock}. */
    REDSTONE("redstone_pipe", 2);

    public final String id;
    /** How far items get in a tick; {@link PipeItem#END} is the whole pipe. */
    public final int speed;

    PipeMaterial(String id, int speed) {
        this.id = id;
        this.speed = speed;
    }

    private boolean extracts() {
        return this == WOOD || this == CHOOSING;
    }

    boolean connects(PipeMaterial other) {
        return !(this == STONE && other == BRONZE || this == BRONZE && other == STONE || extracts() && other.extracts());
    }
}
