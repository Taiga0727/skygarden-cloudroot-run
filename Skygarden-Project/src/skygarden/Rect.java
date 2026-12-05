package skygarden;

record Rect(double x, double y, double width, double height) {
    double right() { return x + width; }
    double bottom() { return y + height; }

    boolean overlaps(Rect other) {
        return x < other.right() && right() > other.x()
                && y < other.bottom() && bottom() > other.y();
    }
}
