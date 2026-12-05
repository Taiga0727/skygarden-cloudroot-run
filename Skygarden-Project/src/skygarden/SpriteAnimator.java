package skygarden;

final class SpriteAnimator {
    private int frameTick;
    private Pose previous;

    private enum Pose { IDLE, RUN, JUMP, FALL, HURT }

    int playerFrame(Player player) {
        Pose current = pose(player);
        if (current != previous) {
            frameTick = 0;
            previous = current;
        }
        int frame = switch (current) {
            case IDLE -> frameTick / 24 % 2;
            case RUN -> 2 + frameTick / 6 % 4;
            case JUMP -> 6;
            case FALL -> 7;
            case HURT -> 8;
        };
        frameTick = (frameTick + 1) % 48;
        return frame;
    }

    private static Pose pose(Player player) {
        if (player.hurt()) {
            return Pose.HURT;
        }
        if (!player.grounded()) {
            return player.velocityY() * player.gravityDirection() < 0 ? Pose.JUMP : Pose.FALL;
        }
        return player.velocityX() == 0 ? Pose.IDLE : Pose.RUN;
    }
}
