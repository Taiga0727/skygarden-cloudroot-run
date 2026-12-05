package skygarden;

/**
 * Tracks the three ordered botanical Power Cores unlocked by conquering the
 * Canopy Boss (Stag King), Terrace Boss (Solar Valkyrie), and Windbridge Abyss,
 * opening the way to the Final Dragon Lair and Princess Flora.
 */
final class CourseGoals {
    enum Goal {
        CANOPY("Defeat the Stag King", "Stomp the Stag King (2 hits)", 224, 8, 234),
        TERRACE("Defeat Solar Valkyrie", "Stomp Solar Valkyrie (3 hits)", 372, 6, 384),
        WINDBRIDGE("Cross windbridge chasm", "Reach the summit shore", 466, 8, 474);

        private final String routeHint;
        private final String localHint;
        private final int column;
        private final int row;
        private final int barrierColumn;

        Goal(String routeHint, String localHint, int column, int row, int barrierColumn) {
            this.routeHint = routeHint;
            this.localHint = localHint;
            this.column = column;
            this.row = row;
            this.barrierColumn = barrierColumn;
        }

        String localHint() { return localHint; }
        int barrierColumn() { return barrierColumn; }
        int x() { return column * Level.TILE; }
        int y() { return row * Level.TILE; }
    }

    private static final Goal[] ORDER = Goal.values();
    private int cores;

    Goal next() { return complete() ? null : ORDER[cores]; }
    boolean complete() { return cores == ORDER.length; }
    int cores() { return cores; }
    int total() { return ORDER.length; }

    boolean collect(Goal goal) {
        if (goal != next()) {
            return false;
        }
        cores++;
        return true;
    }

    boolean blocks(int column) {
        for (int index = cores; index < ORDER.length; index++) {
            if (ORDER[index].barrierColumn == column) {
                return true;
            }
        }
        return false;
    }

    String hint(double playerX, boolean dragonDefeated) {
        Goal goal = next();
        if (goal == null) {
            return dragonDefeated ? "Rescue Princess Flora!" : "Defeat Emberroot Dragon!";
        }
        return Math.abs(goal.x() - playerX) < 420 ? goal.localHint : goal.routeHint;
    }
}
