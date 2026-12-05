package skygarden;

/**
 * Fanged Briar Chomper: savage carnivorous vine-beast that crouches, snaps its
 * toothed jaws in a ferocious snarl telegraph, then lunges aggressively toward the player.
 */
final class HopperEnemy extends Enemy {
    private static final int SNARL_TICKS = 14;

    private int waitTicks = 30;
    private int snarlTicks;
    private int chompTicks;
    private boolean wasAirborne;
    private boolean aggressiveLunge;

    HopperEnemy(double x, double floorY, double left, double right) {
        super(x, floorY, 24, 24, left, right);
    }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        if (!grounded() || snarlTicks > 0 || waitTicks > 6) {
            return;
        }
        double dx = gapTo(player);
        double dy = Math.abs(player.bounds().bottom() - bounds().bottom());
        if (Math.abs(dx) < 190 && dy < 72) {
            setDirection(dx >= 0 ? 1 : -1);
            snarlTicks = SNARL_TICKS;
            aggressiveLunge = true;
            emitSound(SoundEngine.Sfx.ALERT);
        }
    }

    @Override
    void updateBehavior() {
        choosePatrolDirection();
        if (grounded() && wasAirborne) {
            chompTicks = 10;
            wasAirborne = false;
        }
        if (chompTicks > 0) {
            chompTicks--;
        }
        if (snarlTicks > 0) {
            setHorizontalSpeed(0);
            if (--snarlTicks == 0) {
                launch(aggressiveLunge ? 6.6 : 5.8);
                waitTicks = 34;
                wasAirborne = true;
            }
            return;
        }
        if (grounded() && --waitTicks <= 0) {
            aggressiveLunge = false;
            launch(5.9);
            waitTicks = 38;
            wasAirborne = true;
        }
        double speed = aggressiveLunge ? 2.15 : 1.2;
        setHorizontalSpeed(grounded() ? 0 : direction() * speed);
    }

    @Override
    boolean alerted() { return snarlTicks > 0; }

    @Override
    boolean attacking() { return !grounded() && aggressiveLunge; }

    @Override
    void resetAttack() {
        snarlTicks = 0;
        chompTicks = 0;
        aggressiveLunge = false;
        waitTicks = 30;
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.grounded(SpriteSpec.Sheet.CHOMPER, 38, 34);
    }

    @Override
    int spriteFrame(long tick) {
        if (snarlTicks > 0) {
            return 1; // Ferocious snarl windup
        }
        if (!grounded()) {
            return 2; // Airborne fanged lunge
        }
        return chompTicks > 0 ? 3 : 0;
    }
}
