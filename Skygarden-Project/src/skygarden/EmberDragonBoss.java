package skygarden;

/**
 * Final Boss (3 HP): Emberroot Dragon — fire-breathing crimson-and-brass botanical
 * dragon guarding Princess Flora's crystal cage at the Grand Greenhouse Summit.
 * Breaths multi-fireball salvos, sweeps across the summit, then descends exhausted
 * so the player can leap from side springs/platforms to stomp its head 3 times.
 */
final class EmberDragonBoss extends BossEnemy {
    private enum State { HOVER, FIRE_CHARGE, FIRE_BREATH, WING_SWEEP, EXHAUSTED }

    private final double startX;
    private final double highY;
    private final double lowY;
    private State state = State.HOVER;
    private int timer;
    private int fireballsLeft;
    private int tickCounter;

    EmberDragonBoss(double x, double highY, double lowY, double arenaLeft, double arenaRight) {
        super("EMBERROOT DRAGON", "SCOURGE OF THE VOLCANIC SUMMIT",
                "\"ROAAAR! Princess Flora belongs to the flames!\"", 3, x, highY + 54, 62, 54, arenaLeft, arenaRight);
        this.startX = x;
        this.highY = highY;
        this.lowY = lowY;
        setDirection(-1);
    }

    @Override
    boolean usesGravity() { return false; }

    @Override
    void onEngage() {
        state = State.FIRE_CHARGE;
        timer = 28;
        fireballsLeft = 3;
        setDirection(-1);
        emitSound(SoundEngine.Sfx.ALERT);
    }

    @Override
    void onDamaged() {
        state = State.HOVER;
        timer = 36;
        setHorizontalSpeed(0);
        emitSound(SoundEngine.Sfx.BEAM);
    }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        checkEngage(player);
        if (!engaged()) {
            return;
        }
        double dx = gapTo(player);
        if (state == State.HOVER || state == State.FIRE_CHARGE || state == State.EXHAUSTED) {
            setDirection(dx >= 0 ? 1 : -1);
        }
        int interval = enraged() ? 13 : 17;
        if (state == State.FIRE_BREATH && timer % interval == 0 && fireballsLeft > 0) {
            fireballsLeft--;
            double mouthX = direction() > 0 ? x() + width() + 4 : x() - 4;
            double mouthY = y() + height() * 0.52;
            // Alternate direct fireballs and slightly dipped arc fireballs to keep dodging exciting!
            double vy = (fireballsLeft % 2 == 0) ? 0.55 : -0.35;
            field.launchFireball(mouthX, mouthY, direction(), vy);
            emitSound(SoundEngine.Sfx.BEAM);
        }
    }

    @Override
    void updateBehavior() {
        tickBossTimers();
        tickCounter++;
        if (!engaged()) {
            setHorizontalSpeed(0);
            setVerticalSpeed(((highY + Math.sin(tickCounter / 15.0) * 8.0) - y()) * 0.14);
            return;
        }
        switch (state) {
            case HOVER -> {
                double targetY = highY + Math.sin(tickCounter / 12.0) * 10.0;
                setHorizontalSpeed(0);
                setVerticalSpeed((targetY - y()) * 0.18);
                if (--timer <= 0) {
                    state = State.FIRE_CHARGE;
                    timer = enraged() ? 20 : 28;
                    fireballsLeft = enraged() ? 4 : 3;
                    emitSound(SoundEngine.Sfx.ALERT);
                }
            }
            case FIRE_CHARGE -> {
                setHorizontalSpeed(0);
                // Descend slightly toward combat line while mouth lights up with fire!
                double aimY = (highY + lowY) * 0.52;
                setVerticalSpeed((aimY - y()) * 0.16);
                if (--timer <= 0) {
                    state = State.FIRE_BREATH;
                    int interval = enraged() ? 13 : 17;
                    timer = fireballsLeft * interval + 6;
                }
            }
            case FIRE_BREATH -> {
                setHorizontalSpeed(-direction() * 0.25);
                setVerticalSpeed(Math.sin(tickCounter / 6.0) * 0.6);
                if (--timer <= 0) {
                    state = State.WING_SWEEP;
                    timer = 52;
                    emitSound(SoundEngine.Sfx.SWOOP);
                }
            }
            case WING_SWEEP -> {
                double speed = enraged() ? 4.4 : 3.6;
                setHorizontalSpeed(direction() * speed);
                setVerticalSpeed((highY + 12 - y()) * 0.14);
                boolean hitEdge = (direction() < 0 && x() <= arenaLeft() + 24)
                        || (direction() > 0 && x() + width() >= arenaRight() - 24);
                if (hitEdge || --timer <= 0) {
                    setDirection(-direction());
                    state = State.EXHAUSTED;
                    timer = enraged() ? 76 : 96;
                    setHorizontalSpeed(0);
                }
            }
            case EXHAUSTED -> {
                // Hovers low and tired — ideal opening to leap from springs/platforms and STOMP its head!
                setHorizontalSpeed(0);
                double restY = lowY + Math.sin(tickCounter / 8.0) * 4.0;
                setVerticalSpeed((restY - y()) * 0.16);
                if (--timer <= 0) {
                    state = State.HOVER;
                    timer = 26;
                }
            }
        }
    }

    @Override
    boolean alerted() { return engaged() && state == State.FIRE_CHARGE; }

    @Override
    boolean attacking() { return engaged() && (state == State.FIRE_BREATH || state == State.WING_SWEEP); }

    boolean exhausted() { return engaged() && state == State.EXHAUSTED; }

    @Override
    void resetBossState() {
        resolveHorizontal(startX, false);
        resolveVertical(highY, false);
        setHorizontalSpeed(0);
        setVerticalSpeed(0);
        setDirection(-1);
        state = State.HOVER;
        timer = 0;
        fireballsLeft = 0;
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.airborne(SpriteSpec.Sheet.DRAGON, 78, 64).withFacing(SpriteSpec.Facing.LEFT);
    }

    @Override
    int spriteFrame(long tick) {
        if (state == State.EXHAUSTED || hurtFlashing()) {
            return 3; // Exhausted / hurt panting
        }
        if (state == State.FIRE_CHARGE || state == State.FIRE_BREATH) {
            return 2; // Mouth blazing fire!
        }
        return (int) (tick / 10 % 2); // Wingbeat up / down
    }
}
