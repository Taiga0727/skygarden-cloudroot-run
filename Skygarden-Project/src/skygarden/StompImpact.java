package skygarden;

record StompImpact(double x, double y, boolean facingRight, long startedAt) {
    static final int DURATION = 20;

    int frameAt(long tick) {
        long age = tick - startedAt;
        if (age < 0 || age >= DURATION) {
            return -1;
        }
        if (age < 3) {
            return 0;
        }
        if (age < 8) {
            return 1;
        }
        return age < 14 ? 2 : 3;
    }
}
