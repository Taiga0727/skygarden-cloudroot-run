package skygarden;

record Checkpoint(int number, int x, int floor) {
    boolean reachedBy(Player player) {
        return player.bounds().overlaps(new Rect(x, floor - 230, 22, 230));
    }
}
