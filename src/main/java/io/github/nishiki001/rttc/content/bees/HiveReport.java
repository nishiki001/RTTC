package io.github.nishiki001.rttc.content.bees;

import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerData;

/** What a hive tells about itself, in numbers that a screen can sync, and in words. */
public record HiveReport(ContainerData data, HiveTier tier) {
    static final int FLOWERS = 0, CLIMATE = 1, YOUNG = 2, BROOD = 3, SETTING = 4, STORED = 5, TEMPERATURE = 6, HUMIDITY = 7, STATE = 8;
    static final int MOST_SWARMS = 4, PROGRESS = STATE + MOST_SWARMS, BREED = PROGRESS + MOST_SWARMS, SIZE = BREED + MOST_SWARMS;

    /** What a swarm is doing. */
    public enum State {
        NONE, WORKING, SLOW, ASLEEP, NO_FLOWERS, BAD_CLIMATE, FULL, PICKY, BROKEN;

        boolean works() {
            return this == WORKING || this == SLOW;
        }
    }

    @Nullable
    private BeeBreed breed(int index) {
        int ordinal = this.data.get(index);
        return ordinal == 0 ? null : BeeBreed.values()[ordinal - 1];
    }

    static int number(@Nullable BeeBreed breed) {
        return breed == null ? 0 : breed.ordinal() + 1;
    }

    public State state(int swarm) {
        return State.values()[this.data.get(STATE + swarm)];
    }

    /** Of the next comb, in percent. */
    public int progress(int swarm) {
        return this.data.get(PROGRESS + swarm);
    }

    /** What keeps a swarm from working, or else how well it does. */
    public Component work() {
        int shown = -1;
        for (int swarm = 0; swarm < MOST_SWARMS; swarm++) {
            if (state(swarm) != State.NONE && (shown < 0 || state(shown).works())) {
                shown = swarm;
            }
        }
        if (shown < 0) {
            return Component.translatable("bees.rttc.state.none");
        }
        Component climate = BeeClimate.values()[this.data.get(CLIMATE)].title(), name = breed(BREED + shown).title();
        return switch (state(shown)) {
            case WORKING -> Component.translatable("bees.rttc.state.working", this.data.get(FLOWERS), HiveBlockEntity.MOST_FLOWERS);
            case SLOW -> Component.translatable("bees.rttc.state.slow", climate, name);
            case ASLEEP -> Component.translatable("bees.rttc.state.asleep", name);
            case NO_FLOWERS -> Component.translatable("bees.rttc.state.no_flowers", this.tier.range);
            case BAD_CLIMATE -> Component.translatable("bees.rttc.state.bad_climate", climate, name);
            case PICKY -> Component.translatable("bees.rttc.state.picky", name);
            case BROKEN -> Component.translatable("bees.rttc.state.broken");
            case FULL, NONE -> Component.translatable("bees.rttc.state.full");
        };
    }

    /** About young bees, or null. */
    @Nullable
    public Component young() {
        BeeBreed young = breed(YOUNG);
        return young == null ? null : this.data.get(BROOD) < 0 ? Component.translatable("bees.rttc.young.no_home", young.title())
                : Component.translatable("bees.rttc.young.brood", young.title(), this.data.get(BROOD));
    }

    /** Whether the climate isn't left as it is outside. */
    public boolean controlled() {
        return this.data.get(SETTING) != 0;
    }

    public BeeClimate temperature() {
        return BeeClimate.values()[this.data.get(TEMPERATURE)];
    }

    public BeeHumidity humidity() {
        return BeeHumidity.values()[this.data.get(HUMIDITY)];
    }

    /** How much energy there is for that, in percent. */
    public int stored() {
        return this.data.get(STORED);
    }
}
