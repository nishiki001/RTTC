package io.github.nishiki001.rttc.content.pipe;

/** What a fluid pipe is made of decides how much it carries. The weakest pipe of a line counts for all of it. */
public enum FluidPipeMaterial {
    /** Doesn't connect to bronze, so that two lines can lie side by side. */
    STONE("stone_fluid_pipe", 20),
    /** Enough for a large boiler of bronze. */
    BRONZE("fluid_pipe", 50),
    /** Enough for two steam turbines. */
    GOLD("golden_fluid_pipe", 200),
    TITANIUM("titanium_fluid_pipe", 1000);

    public final String id;
    /** In mB a tick. */
    public final int flow;

    FluidPipeMaterial(String id, int flow) {
        this.id = id;
        this.flow = flow;
    }

    boolean connects(FluidPipeMaterial other) {
        return !(this == STONE && other == BRONZE || this == BRONZE && other == STONE);
    }
}
