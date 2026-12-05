package skygarden;

/**
 * Abstract base class for multi-hit, multi-phase Skygarden bosses.
 * Demonstrates multi-level OOP Inheritance (Actor -> Enemy -> BossEnemy -> concrete Bosses)
 * and polymorphic Stompable behavior: normal enemies fall in 1 stomp, whereas bosses take
 * damage, enter brief invulnerability, escalate into an Enraged phase, and display a Boss HP bar.
 */
abstract class BossEnemy extends Enemy {
    private static final int HURT_IMMUNITY_TICKS = 42;

    private final String title;
    private final String epithet;
    private final String taunt;
    private final int maxHp;
    private final double arenaLeft;
    private final double arenaRight;
    private int hp;
    private int hurtTicks;
    private boolean engaged;
    private boolean introPlayed;

    BossEnemy(String title, String epithet, String taunt, int maxHp, double x, double floorY,
              int width, int height, double arenaLeft, double arenaRight) {
        super(x, floorY, width, height, arenaLeft, arenaRight);
        this.title = title;
        this.epithet = epithet;
        this.taunt = taunt;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.arenaLeft = arenaLeft;
        this.arenaRight = arenaRight;
    }

    final String title() { return title; }
    final String epithet() { return epithet; }
    final String taunt() { return taunt; }
    final int hp() { return hp; }
    final int maxHp() { return maxHp; }
    final boolean enraged() { return hp == 1; }
    @Override
    final boolean hurtFlashing() { return hurtTicks > 0; }
    final boolean engaged() { return engaged && !defeated(); }
    final double arenaLeft() { return arenaLeft; }
    final double arenaRight() { return arenaRight; }

    /** Consumes the one-time Anime Cut-In trigger the very first time this boss engages. */
    final boolean consumeIntroCutIn() {
        if (engaged && !defeated() && !introPlayed) {
            introPlayed = true;
            return true;
        }
        return false;
    }

    /** Bosses only become stomp-vulnerable when not in post-hit immunity frames. */
    @Override
    public final boolean canBeStomped() {
        return !defeated() && hurtTicks == 0;
    }

    /** A bigger bounce with a push away from the boss, so repeated stomps stay fair. */
    @Override
    public final void bounceStomper(Player player) {
        player.bossBounce(y(), centerX());
    }

    final void checkEngage(Player player) {
        if (!engaged && !defeated()
                && player.x() >= arenaLeft - 64 && player.x() <= arenaRight + 64) {
            engaged = true;
            onEngage();
        }
    }

    /** Hook called when the player enters this boss's arena. */
    void onEngage() { }

    /** Hook called whenever the boss takes a stomp hit and still survives. */
    abstract void onDamaged();

    final void tickBossTimers() {
        if (hurtTicks > 0) {
            hurtTicks--;
        }
    }

    @Override
    public final void onStomp() {
        if (defeated() || hurtTicks > 0) {
            return;
        }
        hp = Math.max(0, hp - 1);
        hurtTicks = HURT_IMMUNITY_TICKS;
        if (hp == 0) {
            markDefeated();
        } else {
            onDamaged();
        }
    }

    @Override
    final void resetAttack() {
        if (!defeated()) {
            hp = maxHp;
            hurtTicks = 0;
            engaged = false;
            resetBossState();
        }
    }

    abstract void resetBossState();
}
