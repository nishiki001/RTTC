package io.github.nishiki001.rttc.content.gauge;

import java.util.List;
import java.util.stream.IntStream;

/** The letters of a split-flap board. When one changes, its flaps turn over, past a few others, until the right one shows. */
public final class Flaps {
    /** In ticks, for one flap. */
    public static final float TURN = 2.5F;
    private static final String DRUM = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";

    /** One line of letters. */
    public static final class Row {
        private final char[] from, to;
        private final int[] turns;
        private final long[] since;

        private Row(String text) {
            this.to = text.toCharArray();
            this.from = this.to.clone();
            this.turns = new int[this.to.length];
            this.since = new long[this.to.length];
        }

        public int length() {
            return this.to.length;
        }

        private int show(String text, long now) {
            int changed = 0;
            for (int i = 0; i < this.to.length; i++) {
                char next = text.charAt(i);
                if (next != this.to[i]) {
                    this.from[i] = this.to[i];
                    this.to[i] = next;
                    this.turns[i] = Character.isDigit(next) && Character.isDigit(this.from[i]) ? 1 : 2 + (5 * i + next) % 5;
                    this.since[i] = now;
                    changed++;
                }
            }
            return changed;
        }

        /** How far this one has turned: whole flaps, and the part of the one that falls. Below 0 if it stands still. */
        public float turned(int i, float now) {
            float turned = Math.max(0, now - this.since[i]) / TURN;
            return turned < this.turns[i] ? turned : -1;
        }

        /** What is on the flap after so many of them, or what stays if turned is below 0. */
        public char letter(int i, int turned) {
            return turned < 0 || turned >= this.turns[i] ? this.to[i] : turned == 0 ? this.from[i] : DRUM.charAt((7 * i + 11 * turned + this.to[i]) % DRUM.length());
        }
    }

    private List<Row> rows = List.of();

    /** Turns to these lines, and returns how many letters change. If they aren't as many or as long as before, it is another board, and nothing turns. */
    public int show(List<String> lines, long now) {
        if (lines.size() == this.rows.size() && IntStream.range(0, lines.size()).allMatch(i -> lines.get(i).length() == this.rows.get(i).length())) {
            return IntStream.range(0, lines.size()).map(i -> this.rows.get(i).show(lines.get(i), now)).sum();
        }
        this.rows = lines.stream().map(Row::new).toList();
        return 0;
    }

    public List<Row> rows() {
        return this.rows;
    }
}
