package skygarden;

/**
 * Arcane Solar-Lotus Beam Sentinel: floating brass-and-plum turret that locks onto
 * the player with a visible charging sightline, then blasts a high-speed plasma energy bolt.
 */
final class BeamSentinelEnemy extends Enemy {
    private static final int CHARGE_TICKS = 34;
    private static final int RECOIL_TICKS = 14;
    private static final int COOLDOWN_TICKS = 76;

    private final double homeY;
    private int chargeTicks;
    private int recoilTicks;
    private int cooldownTicks;
    private int hoverTick;

    BeamSentinelEnemy(double x, double skyY) {
        super(x, skyY + 28, 28, 28, x, x + 28);
        this.homeY = skyY;
    }

    @Override
    boolean usesGravity() { return false; }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        if (chargeTicks > 0) {
            if (--chargeTicks == 0) {
                double muzzleX = direction() > 0 ? x() + width() + 4 : x() - 4;
                double muzzleY = y() + height() / 2.0;
                field.launchEnergyBolt(muzzleX, muzzleY, direction());
                recoilTicks = RECOIL_TICKS;
                cooldownTicks = COOLDOWN_TICKS;
                emitSound(SoundEngine.Sfx.BEAM);
            }
            return;
        }
        if (cooldownTicks > 0 || recoilTicks > 0) {
            return;
        }
        double dx = gapTo(player);
        double dy = Math.abs((player.y() + player.height() / 2.0) - (y() + height() / 2.0));
        if (Math.abs(dx) < 285 && dy < 96) {
            setDirection(dx >= 0 ? 1 : -1);
            chargeTicks = CHARGE_TICKS;
            emitSound(SoundEngine.Sfx.ALERT);
        }
    }

    @Override
    void updateBehavior() {
        hoverTick++;
        cooldownTicks = Math.max(0, cooldownTicks - 1);
        recoilTicks = Math.max(0, recoilTicks - 1);
        setHorizontalSpeed(0);
        double desiredY = homeY + Math.sin(hoverTick / 14.0) * 6.0;
        setVerticalSpeed((desiredY - y()) * 0.25);
    }

    @Override
    boolean alerted() { return chargeTicks > 0; }

    @Override
    boolean attacking() { return recoilTicks > 0; }

    @Override
    double chargeRatio() {
        return chargeTicks > 0 ? 1.0 - (double) chargeTicks / CHARGE_TICKS : 0.0;
    }

    @Override
    void resetAttack() {
        chargeTicks = 0;
        recoilTicks = 0;
        cooldownTicks = 0;
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.airborne(SpriteSpec.Sheet.SENTINEL, 38, 38).withFacing(SpriteSpec.Facing.FIXED);
    }

    @Override
    int spriteFrame(long tick) {
        if (recoilTicks > 0) {
            return 2; // Firing blast flare
        }
        if (chargeTicks > 0) {
            return 1; // Open petals charging plasma orb
        }
        return 0; // Idle floating lotus
    }
}
