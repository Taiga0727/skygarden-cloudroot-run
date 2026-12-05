package skygarden;

/** The four acts of the course, in order, each starting at a fixed tile column. */
enum Biome {
    MEADOW(0), CANOPY(108), TERRACE(240), VOLCANIC(390);

    private static final Biome[] ALL = values(); // values() copies the array on every call; the renderer asks per tile

    private final int startColumn;

    Biome(int startColumn) {
        this.startColumn = startColumn;
    }

    int startColumn() { return startColumn; }

    static Biome at(int column) {
        Biome found = MEADOW;
        for (Biome biome : ALL) {
            if (column >= biome.startColumn) {
                found = biome;
            }
        }
        return found;
    }
}
