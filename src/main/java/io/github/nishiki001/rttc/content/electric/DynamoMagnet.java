package io.github.nishiki001.rttc.content.electric;

/** What turns in a dynamo. A stronger magnet takes more power from the shaft and makes better use of it. */
public enum DynamoMagnet {
    IRON(400, 300), COBALT(1000, 800), NEODYMIUM(2000, 1700);

    /** In Nm, and what that makes in W for each rad/s. */
    public final int power, watts;

    DynamoMagnet(int power, int watts) {
        this.power = power;
        this.watts = watts;
    }
}
