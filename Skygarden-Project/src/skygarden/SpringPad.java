package skygarden;

/**
 * Interactive botanical springboard that launches the player vertically and plays
 * a 4-frame squash-and-stretch animation when triggered.
 */
final class SpringPad {
    private static final int ANIMATION_TICKS = 18;
    private final Rect bounds;
    private long bounceTick = -100;

    SpringPad(double center, double floor) {
        this.bounds = new Rect(center - 16, floor - 16, 32, 16);
    }

    Rect bounds() {
        return bounds;
    }

    boolean launchIfLanded(Player player, Rect before, long tick) {
        if (player.velocityY() < 0) {
            return false;
        }
        Rect now = player.bounds();
        double fall = now.bottom() - before.bottom();
        boolean crossedTop = fall > 0 && before.bottom() <= bounds.y() + 2 && now.bottom() >= bounds.y();
        if (crossedTop) {
            double time = Math.max(0.0, Math.min(1.0, (bounds.y() - before.bottom()) / fall));
            double x = before.x() + time * (now.x() - before.x());
            if (x + now.width() > bounds.x() && x < bounds.right()) {
                player.spring(bounds.y());
                bounceTick = tick;
                return true;
            }
            return false;
        }
        // Also bounce smoothly when walking directly onto the spring pad on flat ground.
        if (player.grounded() && now.overlaps(bounds)) {
            player.spring(bounds.y());
            bounceTick = tick;
            return true;
        }
        return false;
    }

    boolean launchIfLanded(Player player, Rect before) {
        return launchIfLanded(player, before, 0);
    }

    int spriteFrame(long tick) {
        long age = tick - bounceTick;
        if (age < 0 || age >= ANIMATION_TICKS) {
            return 0;
        }
        if (age < 3) {
            return 1; // Compressed squash
        }
        if (age < 10) {
            return 2; // Stretched launch
        }
        return 3; // Rebound settle
    }

    void reset() {
        bounceTick = -100;
    }
}
