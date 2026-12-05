package skygarden;

/**
 * Represents a short-lived, frame-animated visual effect in world coordinates
 * (jump dust, landing thud puff, aerial feather ring, pickup sparkle, or stomp impact).
 */
final class VisualEffect {
    enum Kind {
        JUMP_PUFF(4, 3, 44, 28, 22, 26),
        LAND_THUD(4, 3, 56, 26, 28, 24),
        AIR_JUMP(4, 3, 52, 28, 26, 16),
        PICKUP_SPARKLE(4, 3, 36, 36, 18, 18),
        STOMP_IMPACT(4, 5, 96, 64, 48, 49);

        final int frames;
        final int ticksPerFrame;
        final int drawWidth;
        final int drawHeight;
        final int anchorX;
        final int anchorY;

        Kind(int frames, int ticksPerFrame, int drawWidth, int drawHeight, int anchorX, int anchorY) {
            this.frames = frames;
            this.ticksPerFrame = ticksPerFrame;
            this.drawWidth = drawWidth;
            this.drawHeight = drawHeight;
            this.anchorX = anchorX;
            this.anchorY = anchorY;
        }

        int duration() {
            return frames * ticksPerFrame;
        }
    }

    private final Kind kind;
    private final double x;
    private final double y;
    private final boolean facingRight;
    private final boolean inverted;
    private final long startedAt;

    VisualEffect(Kind kind, double x, double y, boolean facingRight, boolean inverted, long startedAt) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.facingRight = facingRight;
        this.inverted = inverted;
        this.startedAt = startedAt;
    }

    int frameAt(long tick) {
        long age = tick - startedAt;
        if (age < 0 || age >= kind.duration()) {
            return -1;
        }
        if (kind == Kind.STOMP_IMPACT) {
            if (age < 3) {
                return 0;
            }
            if (age < 8) {
                return 1;
            }
            return age < 14 ? 2 : 3;
        }
        return (int) (age / kind.ticksPerFrame);
    }

    boolean expiredAt(long tick) {
        return frameAt(tick) < 0;
    }

    Kind kind() { return kind; }
    double x() { return x; }
    double y() { return y; }
    boolean facingRight() { return facingRight; }
    boolean inverted() { return inverted; }
}
