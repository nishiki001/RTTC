package io.github.nishiki001.rttc;

import net.neoforged.neoforge.common.ModConfigSpec;

/** A few switches for whoever runs a server, in serverconfig/rttc-server.toml of the world. */
public final class ServerSettings {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue BLASTS_BREAK_BLOCKS = BUILDER.comment("Whether mining charges, nukes, laser satellites and reactors that melt down break blocks. Without it they only hurt.").define("blastsBreakBlocks", true);
    public static final ModConfigSpec.BooleanValue TRAINS_LOAD_CHUNKS = BUILDER.comment("Whether running trains keep the land around them loaded. Without it they stop where nobody is near.").define("trainsLoadChunks", true);
    public static final ModConfigSpec.BooleanValue WORLD_ANCHORS = BUILDER.comment("Whether World Anchors work.").define("worldAnchors", true);
    public static final ModConfigSpec.BooleanValue TERRAFORMERS = BUILDER.comment("Whether Terraformers may change the land.").define("terraformers", true);
    static final ModConfigSpec SPEC = BUILDER.build();

    private ServerSettings() {}
}
