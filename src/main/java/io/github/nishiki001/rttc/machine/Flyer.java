package io.github.nishiki001.rttc.machine;

/** Goes down while its pilot holds the key for sprinting, which nobody needs up there. The pilot's own game tells it: the server never hears of that key. */
public interface Flyer {
    void setSinking(boolean sinking);
}
