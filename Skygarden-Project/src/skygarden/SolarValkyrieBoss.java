package skygarden;

/**
 * Boss 2 (3 HP): Solar Valkyrie — giant crowned sun-hawk queen that hovers across
 * the Thorn Terrace arena, fires rapid plasma bolt volleys, then swoops low across
 * the ground before hovering in a brief recovery window where players can stomp her.
 */
final class SolarValkyrieBoss extends BossEnemy {
    private enum State { HOVER, VOLLEY_WINDUP, VOLLEY_FIRE, SWOOP_WINDUP, LOW_SWOOP, RECOVER }

    private final double startX;
    private final double highY;
    private final double lowY;
    private State state = State.HOVER;
    private int timer;
    private int shotsLeft;
    private int tickCounter;

    SolarValkyrieBoss(double x, double highY, double lowY, double arenaLeft, double arenaRight) {
        super("SOLAR VALKYRIE", "EMPRESS OF THE SUNSET TERRACE",
                "\"Face the fury of the sunlit skies!\"", 3, x, highY + 42, 48, 42, arenaLeft, arenaRight);
        this.startX = x;
        this.highY = highY;
        this.lowY = lowY;
    }

    @Override
    boolean usesGravity() { return false; }

    @Override
    void onEngage() {
        state = State.VOLLEY_WINDUP;
        timer = 26;
        shotsLeft = 2;
        setDirection(-1);
        emitSound(SoundEngine.Sfx.ALERT);
    }

    @Override
    void onDamaged() {
        state = State.HOVER;
        timer = 32;
        setHorizontalSpeed(0);
        emitSound(SoundEngine.Sfx.SWOOP);
    }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        checkEngage(player);
        if (!engaged()) {
            return;
        }
        double dx = gapTo(player);
        if (state == State.HOVER || state == State.VOLLEY_WINDUP || state == State.SWOOP_WINDUP) {
            setDirection(dx >= 0 ? 1 : -1);
        }
        if (state == State.VOLLEY_FIRE && timer % 14 == 0 && shotsLeft > 0) {
            shotsLeft--;
            double mx = direction() > 0 ? x() + width() : x();
            double my = y() + height() * 0.55;
            field.launchEnergyBolt(mx, my, direction());
            emitSound(SoundEngine.Sfx.BEAM);
        }
    }

    @Override
    void updateBehavior() {
        tickBossTimers();
        tickCounter++;
        if (!engaged()) {
            setHorizontalSpeed(0);
            setVerticalSpeed(((highY + Math.sin(tickCounter / 14.0) * 6.0) - y()) * 0.15);
            return;
        }
        switch (state) {
            case HOVER -> {
                double targetY = highY + Math.sin(tickCounter / 12.0) * 8.0;
                setVerticalSpeed((targetY - y()) * 0.18);
                setHorizontalSpeed(direction() * 1.4);
                if (--timer <= 0) {
                    state = State.VOLLEY_WINDUP;
                    timer = enraged() ? 18 : 24;
                    shotsLeft = enraged() ? 3 : 2;
                    emitSound(SoundEngine.Sfx.ALERT);
                }
            }
            case VOLLEY_WINDUP -> {
                setHorizontalSpeed(0);
                setVerticalSpeed((highY + 18 - y()) * 0.15);
                if (--timer <= 0) {
                    state = State.VOLLEY_FIRE;
                    timer = shotsLeft * 14 + 4;
                }
            }
            case VOLLEY_FIRE -> {
                setHorizontalSpeed(0);
                setVerticalSpeed(Math.sin(tickCounter / 8.0) * 0.5);
                if (--timer <= 0) {
                    state = State.SWOOP_WINDUP;
                    timer = enraged() ? 16 : 22;
                    emitSound(SoundEngine.Sfx.ALERT);
                }
            }
            case SWOOP_WINDUP -> {
                setHorizontalSpeed(-direction() * 0.6);
                setVerticalSpeed(-0.6);
                if (--timer <= 0) {
                    state = State.LOW_SWOOP;
                    timer = 44;
                    emitSound(SoundEngine.Sfx.SWOOP);
                }
            }
            case LOW_SWOOP -> {
                double speed = enraged() ? 4.8 : 4.1;
                setHorizontalSpeed(direction() * speed);
                setVerticalSpeed((lowY - y()) * 0.22);
                boolean hitEdge = (direction() < 0 && x() <= arenaLeft() + 14)
                        || (direction() > 0 && x() + width() >= arenaRight() - 14);
                if (hitEdge || --timer <= 0) {
                    setDirection(-direction());
                    state = State.RECOVER;
                    timer = enraged() ? 64 : 82;
                    setHorizontalSpeed(0);
                }
            }
            case RECOVER -> {
                // Hovers low and steady so player can jump and stomp her head!
                setHorizontalSpeed(0);
                double restY = lowY - 6 + Math.sin(tickCounter / 7.0) * 4.0;
                setVerticalSpeed((restY - y()) * 0.16);
                if (--timer <= 0) {
                    state = State.HOVER;
                    timer = 26;
                }
            }
        }
    }

    @Override
    boolean alerted() { return engaged() && (state == State.VOLLEY_WINDUP || state == State.SWOOP_WINDUP); }

    @Override
    boolean attacking() { return engaged() && (state == State.LOW_SWOOP || state == State.VOLLEY_FIRE); }

    @Override
    void resetBossState() {
        resolveHorizontal(startX, false);
        resolveVertical(highY, false);
        setHorizontalSpeed(0);
        setVerticalSpeed(0);
        state = State.HOVER;
        timer = 0;
        shotsLeft = 0;
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.airborne(SpriteSpec.Sheet.VALKYRIE, 60, 50).withTrailLag(2.5);
    }

    @Override
    int spriteFrame(long tick) {
        return (state == State.LOW_SWOOP || state == State.VOLLEY_FIRE) ? 1 : 0;
    }
}
