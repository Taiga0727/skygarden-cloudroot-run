package skygarden;

final class Player extends Actor {
    static final int MAX_HEALTH = 3;
    private static final int DAMAGE_IMMUNITY = 60;
    private static final int FEATHER_DURATION = 12 * 60;
    private static final int COYOTE_TICKS = 6;
    private static final int JUMP_BUFFER_TICKS = 6;
    private static final double MAX_RUN_SPEED = 3.65;
    private static final double GROUND_ACCEL = 0.78;
    private static final double AIR_ACCEL = 0.52;
    private static final double GROUND_FRICTION = 0.85;
    private static final double AIR_FRICTION = 0.28;

    enum JumpAction { NONE, GROUND_JUMP, AIR_JUMP }

    private int health = MAX_HEALTH;
    private int immunityTicks;
    private int hurtTicks;
    private int featherTicks;
    private int coyoteTicks;
    private int jumpBufferTicks;
    private boolean airJumpUsed;
    private boolean variableJumpActive;
    private boolean shield;
    private boolean facingRight = true;

    Player(double x, double floorY) {
        super(x, floorY - 32, 22, 32);
    }

    JumpAction updateControls(int direction, boolean jumpPressed, boolean jumpHeld) {
        immunityTicks = Math.max(0, immunityTicks - 1);
        hurtTicks = Math.max(0, hurtTicks - 1);
        featherTicks = Math.max(0, featherTicks - 1);

        if (grounded()) {
            coyoteTicks = COYOTE_TICKS;
            airJumpUsed = false;
            variableJumpActive = false;
        } else {
            coyoteTicks = Math.max(0, coyoteTicks - 1);
        }

        if (jumpPressed) {
            jumpBufferTicks = JUMP_BUFFER_TICKS;
        } else {
            jumpBufferTicks = Math.max(0, jumpBufferTicks - 1);
        }

        if (hurtTicks == 0) {
            double target = direction * MAX_RUN_SPEED;
            double current = velocityX();
            if (direction != 0) {
                facingRight = direction > 0;
                double accel = grounded() ? GROUND_ACCEL : AIR_ACCEL;
                if (current < target) {
                    setHorizontalSpeed(Math.min(target, current + accel));
                } else if (current > target) {
                    setHorizontalSpeed(Math.max(target, current - accel));
                }
            } else {
                double friction = grounded() ? GROUND_FRICTION : AIR_FRICTION;
                if (Math.abs(current) <= friction) {
                    setHorizontalSpeed(0);
                } else {
                    setHorizontalSpeed(current - Math.signum(current) * friction);
                }
            }
        }

        JumpAction action = JumpAction.NONE;
        if (jumpBufferTicks > 0 && coyoteTicks > 0 && hurtTicks == 0) {
            launch(10.5);
            coyoteTicks = 0;
            jumpBufferTicks = 0;
            variableJumpActive = true;
            action = JumpAction.GROUND_JUMP;
        } else if (jumpPressed && !grounded() && coyoteTicks == 0
                && featherTicks > 0 && !airJumpUsed && hurtTicks == 0) {
            airJumpUsed = true;
            jumpBufferTicks = 0;
            variableJumpActive = true;
            launch(9.2);
            action = JumpAction.AIR_JUMP;
        }

        // Variable jump height: releasing jump early trims upward velocity smoothly.
        if (variableJumpActive && !jumpHeld && velocityY() * gravityDirection() < -4.2) {
            setVerticalSpeed(velocityY() * 0.56);
            variableJumpActive = false;
        }
        return action;
    }

    JumpAction updateControls(int direction, boolean jump) {
        return updateControls(direction, jump, true);
    }

    boolean takeDamage(double sourceCenter) {
        if (immunityTicks > 0 || health == 0) {
            return false;
        }
        if (shield) {
            shield = false;
            immunityTicks = 24;
            return false;
        }
        health--;
        immunityTicks = DAMAGE_IMMUNITY;
        hurtTicks = 15;
        variableJumpActive = false;
        setHorizontalSpeed(sourceCenter < x() + width() / 2.0 ? 3 : -3);
        launch(5);
        return true;
    }

    void bounce(double enemyTop) {
        resolveVertical(enemyTop - height(), false);
        airJumpUsed = false;
        variableJumpActive = false;
        launch(8.8);
    }

    void bossBounce(double bossTop, double bossCenterX) {
        resolveVertical(bossTop - height(), false);
        airJumpUsed = false;
        variableJumpActive = false;
        launch(10.6);
        // Gentle recoil away from the boss head so repeated stomps feel crisp & fair.
        double dir = (x() + width() / 2.0) < bossCenterX ? -2.8 : 2.8;
        setHorizontalSpeed(dir);
    }

    void spring(double springTop) {
        resolveVertical(springTop - height(), false);
        airJumpUsed = false;
        variableJumpActive = false;
        launch(13.8);
    }

    void equipFeather() {
        featherTicks = FEATHER_DURATION;
        airJumpUsed = false;
    }

    void equipShield() { shield = true; }
    void restoreHealth() { health = MAX_HEALTH; }
    int featherSeconds() { return (featherTicks + 59) / 60; }
    double featherRatio() { return Math.max(0.0, Math.min(1.0, (double) featherTicks / FEATHER_DURATION)); }
    boolean shielded() { return shield; }

    int health() { return health; }
    boolean facingRight() { return facingRight; }
    boolean hurt() { return hurtTicks > 0; }
    boolean visible() { return hurt() || (immunityTicks / 5) % 2 == 0; }
}
