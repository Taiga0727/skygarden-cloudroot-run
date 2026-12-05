package skygarden;

import java.util.List;

final class CollisionSystem {
    private static final int TILE = Level.TILE;
    private static final double EDGE = 0.000_001;

    private CollisionSystem() {}

    record EnemyMotion(Enemy enemy, Rect before) {}

    static void move(Actor actor, Level level) {
        double nextX = actor.x() + actor.velocityX();
        double boundedX = Math.max(0, Math.min(level.width() - actor.width(), nextX));
        double resolvedX = boundedX;
        int top = tile(actor.y());
        int bottom = tile(actor.y() + actor.height() - EDGE);
        for (int column = tile(boundedX); column <= tile(boundedX + actor.width() - EDGE); column++) {
            for (int row = top; row <= bottom; row++) {
                if (level.wall(column, row)) {
                    if (actor.velocityX() > 0) {
                        resolvedX = Math.min(resolvedX, column * TILE - actor.width());
                    } else if (actor.velocityX() < 0) {
                        resolvedX = Math.max(resolvedX, (column + 1) * TILE);
                    }
                }
            }
        }
        actor.resolveHorizontal(resolvedX, resolvedX != nextX);

        double nextY = actor.y() + actor.velocityY();
        double resolvedY = nextY;
        int left = tile(actor.x());
        int right = tile(actor.x() + actor.width() - EDGE);
        for (int row = tile(nextY); row <= tile(nextY + actor.height() - EDGE); row++) {
            for (int column = left; column <= right; column++) {
                boolean landsOnPlatform = actor.velocityY() > 0
                        && actor.y() + actor.height() <= row * TILE + EDGE && level.oneWay(column, row);
                if (level.wall(column, row) || landsOnPlatform) {
                    if (actor.velocityY() > 0) {
                        resolvedY = Math.min(resolvedY, row * TILE - actor.height());
                    } else if (actor.velocityY() < 0) {
                        resolvedY = Math.max(resolvedY, (row + 1) * TILE);
                    }
                }
            }
        }
        actor.resolveVertical(resolvedY, resolvedY != nextY);
    }

    static boolean resolveEnemies(Player player, Rect previousPlayer, double approachSpeed,
                                  List<EnemyMotion> enemies) {
        Rect currentPlayer = player.bounds();
        Enemy firstStomp = null;
        double firstTime = Double.POSITIVE_INFINITY;
        for (EnemyMotion motion : enemies) {
            Enemy enemy = motion.enemy();
            if (!enemy.canBeStomped()) {
                continue;
            }
            Rect target = enemy.bounds();
            double startingGap = motion.before().y() - previousPlayer.bottom();
            double endingGap = target.y() - currentPlayer.bottom();
            if (player.gravityDirection() < 0 || approachSpeed <= 0 || startingGap < 0 || endingGap > 0
                    || startingGap <= endingGap) {
                continue;
            }
            double time = startingGap / (startingGap - endingGap);
            double playerX = previousPlayer.x() + time * (currentPlayer.x() - previousPlayer.x());
            double enemyX = motion.before().x() + time * (target.x() - motion.before().x());
            if (playerX < enemyX + target.width() && playerX + player.width() > enemyX && time < firstTime) {
                firstStomp = enemy;
                firstTime = time;
            }
        }
        if (firstStomp != null) {
            stomp(player, firstStomp);
            return true;
        }

        for (EnemyMotion motion : enemies) {
            Enemy enemy = motion.enemy();
            if (enemy.hurtFlashing()) {
                continue;
            }
            if (!enemy.defeated() && currentPlayer.overlaps(enemy.bounds())) {
                player.takeDamage(enemy.x() + enemy.width() / 2.0);
                break;
            }
        }
        return false;
    }

    /** Works for any Stompable: each target decides how it takes the hit and how the player bounces. */
    private static void stomp(Player player, Stompable target) {
        target.onStomp();
        target.bounceStomper(player);
    }

    private static int tile(double pixel) {
        return (int) Math.floor(pixel / TILE);
    }
}
