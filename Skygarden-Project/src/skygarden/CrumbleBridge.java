package skygarden;

final class CrumbleBridge {
    private static final int STEADY_TICKS = 26;
    private static final int FALLEN_TICKS = 128;
    private final int firstColumn;
    private final int endColumn;
    private final int row;
    private final Rect bounds;
    private int ticks;

    CrumbleBridge(int firstColumn, int endColumn, int row) {
        this.firstColumn = firstColumn;
        this.endColumn = endColumn;
        this.row = row;
        bounds = new Rect(firstColumn * Level.TILE, row * Level.TILE,
                (endColumn - firstColumn) * Level.TILE, Level.TILE);
    }

    boolean update(Player player) {
        if (ticks > 0) {
            if (ticks == STEADY_TICKS + FALLEN_TICKS) {
                if (!player.bounds().overlaps(bounds)) {
                    ticks = 0;
                }
            } else {
                ticks++;
            }
            return false;
        }
        Rect actor = player.bounds();
        if (player.grounded() && Math.abs(actor.bottom() - bounds.y()) < 0.001
                && actor.x() < bounds.right() && actor.right() > bounds.x()) {
            ticks = 1;
            return true;
        }
        return false;
    }

    void reset() { ticks = 0; }
    boolean solid() { return ticks <= STEADY_TICKS; }
    boolean containsTile(int column, int tileRow) {
        return tileRow == row && column >= firstColumn && column < endColumn;
    }
    int ticks() { return ticks; }
    int fallTicks() { return Math.max(0, ticks - STEADY_TICKS); }
    Rect bounds() { return bounds; }
}
