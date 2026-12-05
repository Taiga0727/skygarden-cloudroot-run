package skygarden;

abstract class Enemy extends Actor implements Stompable {
    private boolean defeated;
    private int direction = 1;
    private final double left;
    private final double right;
    private SoundEngine.Sfx pendingSound;

    Enemy(double x, double floorY, int width, int height, double left, double right) {
        super(x, floorY - height, width, height);
        this.left = left;
        this.right = right;
    }

    abstract void updateBehavior();
    abstract int spriteFrame(long tick);

    /** What this enemy looks like; every subclass describes its own sprite (no type checks in the view). */
    abstract SpriteSpec sprite();

    /** Polymorphic hook allowing enemies to snarl, charge, swoop, or fire when spotting the player. */
    void reactToPlayer(Player player, SporeField field) { }

    /** Flying and floating enemies override this to ignore downward gravity. */
    boolean usesGravity() { return true; }

    /** True while telegraphing an imminent charge, lunge, swoop, or energy blast. */
    boolean alerted() { return false; }

    /** True when performing a high-speed attack (used for dynamic trail visuals). */
    boolean attacking() { return false; }

    void resetAttack() { }

    /** True while blinking after a hit. Only bosses survive hits, so the default is false. */
    boolean hurtFlashing() { return false; }

    /** Progress 0..1 of a visible aim line before a shot; 0 means no aim line. */
    double chargeRatio() { return 0.0; }

    /** True while charging along the ground hard enough to kick up dust. */
    boolean kicksUpDust() { return false; }

    /** Horizontal distance from this enemy's centre to the player's centre (positive = player is to the right). */
    final double gapTo(Player player) {
        return player.centerX() - centerX();
    }

    final void choosePatrolDirection() {
        if (x() <= left) {
            direction = 1;
        } else if (x() + width() >= right) {
            direction = -1;
        }
    }

    final void setDirection(int dir) {
        if (dir != 0) {
            direction = dir > 0 ? 1 : -1;
        }
    }

    final double patrolLeft() { return left; }
    final double patrolRight() { return right; }
    final int direction() { return direction; }
    final boolean defeated() { return defeated; }
    final void restore() { defeated = false; }
    final void markDefeated() { defeated = true; }

    final void emitSound(SoundEngine.Sfx sfx) {
        pendingSound = sfx;
    }

    final SoundEngine.Sfx pollSound() {
        SoundEngine.Sfx sfx = pendingSound;
        pendingSound = null;
        return sfx;
    }

    @Override
    public boolean canBeStomped() {
        return !defeated;
    }

    @Override
    public void onStomp() {
        defeated = true;
    }

    @Override
    public void bounceStomper(Player player) {
        player.bounce(y());
    }
}
