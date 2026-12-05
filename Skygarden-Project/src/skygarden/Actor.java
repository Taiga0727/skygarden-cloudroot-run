package skygarden;

abstract class Actor {
    private double x;
    private double y;
    private final int width;
    private final int height;
    private double velocityX;
    private double velocityY;
    private boolean grounded;
    private int gravityDirection = 1;

    Actor(double x, double y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    final double x() { return x; }
    final double y() { return y; }
    final int width() { return width; }
    final int height() { return height; }
    final double centerX() { return x + width / 2.0; }
    final double velocityX() { return velocityX; }
    final double velocityY() { return velocityY; }
    final boolean grounded() { return grounded; }
    final int gravityDirection() { return gravityDirection; }
    final Rect bounds() { return new Rect(x, y, width, height); }

    final void setHorizontalSpeed(double speed) { velocityX = speed; }
    final void setVerticalSpeed(double speed) { velocityY = speed; }

    final void launch(double speed) {
        velocityY = -speed * gravityDirection;
        grounded = false;
    }

    final void applyGravity() {
        velocityY = Math.min(12, velocityY * gravityDirection + 0.42) * gravityDirection;
    }

    final void setGravityReversed(boolean reversed) {
        int direction = reversed ? -1 : 1;
        if (gravityDirection != direction) {
            gravityDirection = direction;
            velocityY = 0;
            grounded = false;
        }
    }

    final void resolveHorizontal(double position, boolean blocked) {
        x = position;
        if (blocked) {
            velocityX = 0;
        }
    }

    final void resolveVertical(double position, boolean blocked) {
        y = position;
        grounded = blocked && velocityY * gravityDirection > 0;
        if (blocked) {
            velocityY = 0;
        }
    }
}
