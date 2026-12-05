package skygarden;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

final class SporeField {
    enum Kind { TOXIC_SPORE, GATE_PULSE, ENERGY_BOLT, FIREBALL }

    static final class Spore {
        private double x;
        private double y;
        private final double velocityX;
        private double velocityY;
        private final Kind kind;
        private int life;
        private boolean hit;

        private Spore(double x, double y, double velocityX, double velocityY, Kind kind, int life) {
            this.x = x;
            this.y = y;
            this.velocityX = velocityX;
            this.velocityY = velocityY;
            this.kind = kind;
            this.life = life;
        }

        double x() { return x; }
        double y() { return y; }
        double velocityX() { return velocityX; }
        Kind kind() { return kind; }
        boolean gatePulse() { return kind == Kind.GATE_PULSE; }
        boolean energyBolt() { return kind == Kind.ENERGY_BOLT; }
        boolean fireball() { return kind == Kind.FIREBALL; }
    }

    private final List<Spore> spores = new ArrayList<>();
    private final List<Spore> visible = Collections.unmodifiableList(spores);

    void launch(double x, double y, boolean gatePulse) {
        spores.add(new Spore(x, y, -6.5, 0, gatePulse ? Kind.GATE_PULSE : Kind.TOXIC_SPORE, 55));
    }

    void launchEnergyBolt(double x, double y, int direction) {
        double speed = (direction >= 0 ? 1 : -1) * 8.6;
        spores.add(new Spore(x, y, speed, 0, Kind.ENERGY_BOLT, 62));
    }

    void launchFireball(double x, double y, int direction, double velocityY) {
        double speed = (direction >= 0 ? 1 : -1) * 5.8;
        spores.add(new Spore(x, y, speed, velocityY, Kind.FIREBALL, 92));
    }

    boolean update(Level level, Player player, GravityGate gate) {
        boolean triggered = false;
        Iterator<Spore> iterator = spores.iterator();
        while (iterator.hasNext()) {
            Spore spore = iterator.next();
            double previous = spore.x;
            spore.x += spore.velocityX;
            spore.y += spore.velocityY;
            if (spore.fireball()) {
                spore.velocityY = Math.min(2.6, spore.velocityY + 0.025);
            }
            if (spore.gatePulse() && previous >= GravityGate.SWITCH_X && spore.x <= GravityGate.SWITCH_X) {
                triggered |= gate.triggerSpore(previous, spore.x);
                iterator.remove();
                continue;
            }
            if (--spore.life == 0 || level.wall((int) Math.floor(spore.x / Level.TILE), (int) (spore.y / Level.TILE))) {
                iterator.remove();
                continue;
            }
            int half = spore.fireball() ? 8 : 5;
            double minX = Math.min(previous, spore.x) - half;
            double span = Math.abs(spore.x - previous) + half * 2;
            Rect sweep = new Rect(minX, spore.y - half, span, half * 2);
            if (!spore.hit && player.bounds().overlaps(sweep)) {
                player.takeDamage(spore.x);
                spore.hit = true;
                if (!spore.gatePulse()) {
                    iterator.remove();
                }
            }
        }
        return triggered;
    }

    List<Spore> visible() { return visible; }
    void reset() { spores.clear(); }
}
