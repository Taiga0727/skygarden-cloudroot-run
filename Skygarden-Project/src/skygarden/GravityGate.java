package skygarden;

/**
 * Controls the Canopy Inversion Chamber gravity field, triggered when the
 * purple gate spore strikes the botanical switch crystal.
 */
final class GravityGate {
    static final int START = 161 * Level.TILE;
    static final int END = 197 * Level.TILE;
    static final int SWITCH_X = 162 * Level.TILE;
    static final int SWITCH_Y = 10 * Level.TILE - 54;
    private boolean active;

    boolean triggerSpore(double previousX, double x) {
        if (active || previousX < SWITCH_X || x > SWITCH_X) {
            return false;
        }
        active = true;
        return true;
    }

    boolean reversedAt(double x) { return active && x >= START && x < END; }
    boolean active() { return active; }
    void reset() { active = false; }
}
