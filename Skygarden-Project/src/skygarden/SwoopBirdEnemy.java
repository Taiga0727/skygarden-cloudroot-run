package skygarden;

/**
 * Sky-Shrike Swoop Bird: predatory aerial hunter that glides high above islands,
 * flares its wings with a screech telegraph when spotting the player below, then
 * dives in a swift swoop arc before ascending back to its sky patrol.
 */
final class SwoopBirdEnemy extends Enemy {
    private enum State { GLIDE, TELEGRAPH, SWOOP, RECOVER }

    private static final int TELEGRAPH_TICKS = 18;
    private static final int SWOOP_TICKS = 34;

    private final double homeY;
    private final double diveDepth;
    private State state = State.GLIDE;
    private int timer;
    private int cooldown;
    private double swoopStartY;
    private double swoopTargetY;

    SwoopBirdEnemy(double x, double skyY, double left, double right, double diveDepth) {
        super(x, skyY + 26, 30, 26, left, right);
        this.homeY = skyY;
        this.diveDepth = diveDepth;
    }

    @Override
    boolean usesGravity() { return false; }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        if (state != State.GLIDE || cooldown > 0) {
            return;
        }
        double dx = gapTo(player);
        double dy = player.y() - y();
        if (Math.abs(dx) < 200 && dy > -16 && dy < diveDepth + 55) {
            setDirection(dx >= 0 ? 1 : -1);
            state = State.TELEGRAPH;
            timer = TELEGRAPH_TICKS;
            swoopStartY = y();
            swoopTargetY = Math.min(homeY + diveDepth, player.y() - 4);
            emitSound(SoundEngine.Sfx.ALERT);
        }
    }

    @Override
    void updateBehavior() {
        cooldown = Math.max(0, cooldown - 1);
        switch (state) {
            case GLIDE -> {
                choosePatrolDirection();
                setHorizontalSpeed(direction() * 1.65);
                double drift = (homeY - y()) * 0.12;
                setVerticalSpeed(drift);
            }
            case TELEGRAPH -> {
                setHorizontalSpeed(-direction() * 0.45);
                setVerticalSpeed(-0.45);
                if (--timer <= 0) {
                    state = State.SWOOP;
                    timer = SWOOP_TICKS;
                    emitSound(SoundEngine.Sfx.SWOOP);
                }
            }
            case SWOOP -> {
                double progress = (double) (SWOOP_TICKS - timer + 1) / SWOOP_TICKS;
                // Parabolic swoop: fast plunge down, then sweep smoothly back upward.
                double targetY = swoopStartY + (swoopTargetY - swoopStartY) * Math.sin(progress * Math.PI);
                setHorizontalSpeed(direction() * 4.25);
                setVerticalSpeed(targetY - y());
                if (--timer <= 0) {
                    state = State.RECOVER;
                    cooldown = 72;
                }
            }
            case RECOVER -> {
                choosePatrolDirection();
                setHorizontalSpeed(direction() * 1.9);
                double dy = homeY - y();
                if (Math.abs(dy) < 4) {
                    setVerticalSpeed(0);
                    state = State.GLIDE;
                } else {
                    setVerticalSpeed(Math.max(-3.0, Math.min(3.0, dy * 0.18)));
                }
            }
        }
    }

    @Override
    boolean alerted() { return state == State.TELEGRAPH; }

    @Override
    boolean attacking() { return state == State.SWOOP; }

    @Override
    void resetAttack() {
        state = State.GLIDE;
        timer = 0;
        cooldown = 0;
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.airborne(SpriteSpec.Sheet.HAWK, 44, 38).withTrailLag(2.4);
    }

    @Override
    int spriteFrame(long tick) {
        return switch (state) {
            case TELEGRAPH -> 2;
            case SWOOP -> 3;
            case GLIDE, RECOVER -> (int) (tick / 9 % 2);
        };
    }
}
