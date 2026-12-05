package skygarden;

/**
 * Horned Charger Beetle: prowls its territory, snarls with glowing mandibles when
 * spotting the player on its level, then unleashes a high-speed horn charge.
 */
final class WalkerEnemy extends Enemy {
    private enum State { PATROL, SNARL, CHARGE, COOLDOWN }

    private static final int SNARL_TICKS = 16;
    private static final int CHARGE_TICKS = 28;
    private static final int COOLDOWN_TICKS = 44;

    private State state = State.PATROL;
    private int timer;

    WalkerEnemy(double x, double floorY, double left, double right) {
        super(x, floorY, 28, 24, left, right);
    }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        if (state != State.PATROL) {
            return;
        }
        double dx = gapTo(player);
        double dy = Math.abs(player.bounds().bottom() - bounds().bottom());
        if (Math.abs(dx) < 205 && dy < 44) {
            setDirection(dx >= 0 ? 1 : -1);
            state = State.SNARL;
            timer = SNARL_TICKS;
            setHorizontalSpeed(0);
            emitSound(SoundEngine.Sfx.ALERT);
        }
    }

    @Override
    void updateBehavior() {
        switch (state) {
            case PATROL -> {
                choosePatrolDirection();
                setHorizontalSpeed(direction() * 1.35);
            }
            case SNARL -> {
                setHorizontalSpeed(0);
                if (--timer <= 0) {
                    state = State.CHARGE;
                    timer = CHARGE_TICKS;
                    emitSound(SoundEngine.Sfx.SWOOP);
                }
            }
            case CHARGE -> {
                if ((direction() < 0 && x() <= patrolLeft())
                        || (direction() > 0 && x() + width() >= patrolRight())
                        || --timer <= 0) {
                    state = State.COOLDOWN;
                    timer = COOLDOWN_TICKS;
                    setHorizontalSpeed(0);
                } else {
                    setHorizontalSpeed(direction() * 3.85);
                }
            }
            case COOLDOWN -> {
                choosePatrolDirection();
                setHorizontalSpeed(direction() * 0.9);
                if (--timer <= 0) {
                    state = State.PATROL;
                }
            }
        }
    }

    @Override
    boolean alerted() { return state == State.SNARL; }

    @Override
    boolean attacking() { return state == State.CHARGE; }

    @Override
    boolean kicksUpDust() { return attacking(); }

    @Override
    void resetAttack() {
        state = State.PATROL;
        timer = 0;
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.grounded(SpriteSpec.Sheet.BEETLE, 40, 32).withTrailBack(10);
    }

    @Override
    int spriteFrame(long tick) {
        return switch (state) {
            case SNARL -> 2;
            case CHARGE -> 3;
            case PATROL, COOLDOWN -> (int) (tick / 8 % 2);
        };
    }
}
