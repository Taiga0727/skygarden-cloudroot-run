package skygarden;

/**
 * Boss 1 (2 HP): Goliath Stag King — crowned golden-armored giant beetle that roars,
 * charges fiercely across the arena, and crashes into the wall stunned, opening its
 * head for a decisive stomp. Enrages at 1 HP with double-charge combos.
 */
final class StagKingBoss extends BossEnemy {
    private enum State { PROWL, ROAR, CHARGE, STUNNED }

    private final double startX;
    private State state = State.PROWL;
    private int timer;
    private int chargesRemaining;

    StagKingBoss(double x, double floorY, double arenaLeft, double arenaRight) {
        super("GOLIATH STAG KING", "GUARDIAN OF THE OVERGROWN CANOPY",
                "\"None shall cross my canopy!\"", 2, x, floorY, 44, 38, arenaLeft, arenaRight);
        this.startX = x;
    }

    @Override
    void onEngage() {
        state = State.ROAR;
        timer = 26;
        chargesRemaining = 1;
        setDirection(-1);
        emitSound(SoundEngine.Sfx.ALERT);
    }

    @Override
    void onDamaged() {
        state = State.ROAR;
        timer = 30;
        chargesRemaining = 2; // Phase 2 enrage: double charge!
        setHorizontalSpeed(0);
        emitSound(SoundEngine.Sfx.ALERT);
    }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        checkEngage(player);
        if (!engaged()) {
            return;
        }
        if (state == State.PROWL) {
            double dx = gapTo(player);
            setDirection(dx >= 0 ? 1 : -1);
            state = State.ROAR;
            timer = enraged() ? 18 : 24;
            chargesRemaining = enraged() ? 2 : 1;
            setHorizontalSpeed(0);
            emitSound(SoundEngine.Sfx.ALERT);
        }
    }

    @Override
    void updateBehavior() {
        tickBossTimers();
        if (!engaged()) {
            setHorizontalSpeed(0);
            return;
        }
        switch (state) {
            case PROWL -> {
                choosePatrolDirection();
                setHorizontalSpeed(direction() * 1.4);
            }
            case ROAR -> {
                setHorizontalSpeed(0);
                if (--timer <= 0) {
                    state = State.CHARGE;
                    timer = 65;
                    emitSound(SoundEngine.Sfx.SWOOP);
                }
            }
            case CHARGE -> {
                double speed = enraged() ? 5.2 : 4.4;
                setHorizontalSpeed(direction() * speed);
                boolean hitEdge = (direction() < 0 && x() <= arenaLeft() + 6)
                        || (direction() > 0 && x() + width() >= arenaRight() - 6);
                if (hitEdge || --timer <= 0) {
                    chargesRemaining--;
                    setHorizontalSpeed(0);
                    if (chargesRemaining > 0) {
                        setDirection(-direction());
                        state = State.ROAR;
                        timer = 16;
                        emitSound(SoundEngine.Sfx.ALERT);
                    } else {
                        state = State.STUNNED;
                        timer = enraged() ? 78 : 95;
                        emitSound(SoundEngine.Sfx.CRUMBLE);
                    }
                }
            }
            case STUNNED -> {
                setHorizontalSpeed(0);
                if (--timer <= 0) {
                    state = State.PROWL;
                }
            }
        }
    }

    @Override
    boolean alerted() { return engaged() && state == State.ROAR; }

    @Override
    boolean attacking() { return engaged() && state == State.CHARGE; }

    @Override
    boolean kicksUpDust() { return attacking(); }

    boolean stunned() { return engaged() && state == State.STUNNED; }

    @Override
    void resetBossState() {
        resolveHorizontal(startX, false);
        setHorizontalSpeed(0);
        state = State.PROWL;
        timer = 0;
        chargesRemaining = 1;
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.grounded(SpriteSpec.Sheet.STAG_KING, 56, 46).withTrailBack(12);
    }

    @Override
    int spriteFrame(long tick) {
        return state == State.STUNNED ? 1 : 0;
    }
}
