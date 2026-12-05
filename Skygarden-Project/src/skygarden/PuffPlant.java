package skygarden;

final class PuffPlant extends Enemy {
    private static final int WINDUP = 20;
    private static final int COOLDOWN = 78;
    private final int shotHeight;
    private final boolean gatePlant;
    private int cooldown;
    private int windup;

    PuffPlant(double x, double floor, int shotHeight, boolean gatePlant) {
        super(x, floor, 25, shotHeight + 10, x, x + 25);
        this.shotHeight = shotHeight;
        this.gatePlant = gatePlant;
    }

    @Override
    void updateBehavior() {
        cooldown = Math.max(0, cooldown - 1);
    }

    @Override
    void reactToPlayer(Player player, SporeField field) {
        aimAndFire(player, field);
    }

    private void aimAndFire(Player player, SporeField field) {
        double distance = x() - player.x();
        if (windup == 0) {
            if (cooldown == 0 && distance > -42 && distance < (gatePlant ? 247 : 225)) {
                windup = WINDUP;
            }
            return;
        }
        if (--windup == 0) {
            field.launch(x() - 8, y() + height() - shotHeight, gatePlant);
            emitSound(SoundEngine.Sfx.SPORE);
            cooldown = COOLDOWN;
        }
    }

    @Override
    boolean alerted() { return windup > 0 && !gatePlant; }

    @Override
    void resetAttack() {
        cooldown = 0;
        windup = 0;
        if (gatePlant) {
            restore();
        }
    }

    @Override
    SpriteSpec sprite() {
        return SpriteSpec.grounded(SpriteSpec.Sheet.PUFF, 48, (int) Math.round(height() * 1.13))
                .withFacing(SpriteSpec.Facing.FIXED).withOffsetX(-2);
    }

    @Override
    int spriteFrame(long tick) {
        if (windup > 0) {
            return windup > WINDUP / 2 ? 3 : 4;
        }
        if (cooldown >= COOLDOWN - 16) {
            if (cooldown >= COOLDOWN - 4) {
                return 5;
            }
            return cooldown >= COOLDOWN - 10 ? 6 : 7;
        }
        return switch ((int) ((tick / 12 + (long) (x() / Level.TILE)) % 4)) {
            case 1 -> 1;
            case 3 -> 2;
            default -> 0;
        };
    }
}
