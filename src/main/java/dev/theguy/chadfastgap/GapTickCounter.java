package dev.theguy.chadfastgap;

/**
 * Pure tick-state port of ChadFastGap.onTick().
 * It deliberately preserves the original early-return semantics for Safe Gap:
 * a safe-gap tick does not advance or clear the current eat counter.
 */
public final class GapTickCounter {
    public static final int HOLD_GAP_TICKS = 32;
    public static final int MIN_DELAY_TICKS = 1;
    public static final int MAX_DELAY_TICKS = 32;

    private int eatingTicks;
    private boolean wasEating;

    /**
     * Updates one active module tick.
     *
     * @return true only on the tick on which the module should release use input.
     */
    public boolean tick(boolean usingGoldenApple, boolean safeGap, boolean holdGap, int delayTicks) {
        if (safeGap) {
            return false;
        }

        if (usingGoldenApple) {
            if (!wasEating) {
                eatingTicks = 0;
            }
            wasEating = true;
            eatingTicks++;

            int threshold = holdGap
                    ? HOLD_GAP_TICKS
                    : clampDelay(delayTicks);
            if (eatingTicks >= threshold) {
                reset();
                return true;
            }
        } else if (wasEating) {
            reset();
        }

        return false;
    }

    public int getEatingTicks() {
        return eatingTicks;
    }

    public boolean wasEating() {
        return wasEating;
    }

    public void reset() {
        eatingTicks = 0;
        wasEating = false;
    }

    public static int clampDelay(int delayTicks) {
        return Math.max(MIN_DELAY_TICKS, Math.min(MAX_DELAY_TICKS, delayTicks));
    }
}
