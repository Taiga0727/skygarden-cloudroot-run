package skygarden;

final class Pickup {
    enum Kind {
        SEED("SEED +10"),
        FEATHER("DOUBLE JUMP"),
        SHIELD("SHIELD READY");

        private final String label;

        Kind(String label) { this.label = label; }
        String label() { return label; }
    }

    private final Kind kind;
    private final Rect bounds;
    private boolean collected;

    Pickup(Kind kind, double center, double y) {
        this.kind = kind;
        bounds = new Rect(center - 10, y, 20, 24);
    }

    boolean takeIfTouched(Player player) {
        if (collected || !bounds.overlaps(player.bounds())) {
            return false;
        }
        collected = true;
        return true;
    }

    Kind kind() { return kind; }
    Rect bounds() { return bounds; }
    boolean collected() { return collected; }
}
