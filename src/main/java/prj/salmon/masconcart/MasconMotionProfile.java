package prj.salmon.masconcart;

/** Constant acceleration and braking, using the existing display speed scale. */
final class MasconMotionProfile {
    static final double DISPLAY_KMH_PER_SPEED = 80.0;
    static final double MAX_SPEED = 300.0 / DISPLAY_KMH_PER_SPEED;
    static final int MAX_POWER_NOTCH = 12;
    private static final double SPEED_PER_POWER_NOTCH = MAX_SPEED / MAX_POWER_NOTCH;
    private static final double COASTING_FACTOR_PER_TWO_TICKS = 0.999487;

    double update(double speed, int notch, double seconds) {
        if (!Double.isFinite(seconds) || seconds <= 0.0) {
            throw new IllegalArgumentException("seconds must be finite and positive");
        }
        notch = Math.max(-8, Math.min(notch, MAX_POWER_NOTCH));
        if (notch > 0) {
            double target = Math.min(SPEED_PER_POWER_NOTCH * notch, MAX_SPEED);
            // Displayed km/h gained per second: P1=4, P2=8, P3=12, then +2 per notch up to P12=30.
            double acceleration = (notch <= 2 ? 4.0 * notch : 6.0 + 2.0 * notch) / DISPLAY_KMH_PER_SPEED;
            if (speed < target) speed = Math.min(speed + acceleration * seconds, target);
            else speed *= Math.pow(COASTING_FACTOR_PER_TWO_TICKS, seconds / 0.1);
        } else if (notch == -8) {
            speed = 0.0;
        } else if (notch < 0) {
            speed -= 0.07 * Math.abs(notch) * seconds;
        } else {
            speed *= Math.pow(COASTING_FACTOR_PER_TWO_TICKS, seconds / 0.1);
        }
        return Math.max(0.0, Math.min(speed, MAX_SPEED));
    }
}
