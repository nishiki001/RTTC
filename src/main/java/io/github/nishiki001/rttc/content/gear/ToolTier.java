package io.github.nishiki001.rttc.content.gear;

/** What the head of a drill or a chainsaw is made of. */
public enum ToolTier {
    STEEL(50_000, 12, 0), TITANIUM(150_000, 15, 1), NIOBIUM(400_000, 18, 2);

    /** In J. */
    final int capacity;
    final float speed;
    /** How many blocks further a drill digs on every side of the one in the middle, at most. */
    final int reach;

    ToolTier(int capacity, float speed, int reach) {
        this.capacity = capacity;
        this.speed = speed;
        this.reach = reach;
    }
}
