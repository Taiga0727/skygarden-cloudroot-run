package skygarden;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class Level {
    static final int TILE = 32;
    static final int ROWS = 14;
    private static final int SPAWN_X = 76;
    private static final int SPAWN_FLOOR = 10 * TILE;

    enum Status { PLAYING, WON, LOST }
    enum Loss { NONE, FALL, HEALTH }

    private final CourseLayout course = new CourseLayout();
    private final GravityGate gravityGate = new GravityGate();
    private final CourseGoals objectives = new CourseGoals();
    private final SporeField spores = new SporeField();
    private final List<Enemy> enemies = course.enemies();
    private final List<Pickup> pickups = course.pickups();
    private final List<SpringPad> springs = course.springs();
    private final List<Checkpoint> checkpoints = course.checkpoints();
    private final List<CourseLayout.ThornPatch> thorns = course.thorns();
    private final List<CrumbleBridge> bridges = course.bridges();
    private final List<CourseLayout.Sign> signs = course.signs();
    private final List<VisualEffect> effects = new ArrayList<>();
    private final List<VisualEffect> visibleEffects = Collections.unmodifiableList(effects);
    private final List<SoundEngine.Sfx> soundQueue = new ArrayList<>();
    private final Rect princess = new Rect(CourseLayout.PRINCESS_COLUMN * TILE,
            CourseLayout.EXIT_FLOOR_ROW * TILE - 42, 34, 42);
    private final Rect exit = new Rect(CourseLayout.EXIT_COLUMN * TILE,
            CourseLayout.EXIT_FLOOR_ROW * TILE - 64, 34, 64);

    private Player player = new Player(SPAWN_X, SPAWN_FLOOR);
    private Checkpoint checkpoint;
    private Status status = Status.PLAYING;
    private Loss loss = Loss.NONE;
    private long tick;
    private int stomps;
    private int continues;
    private int stompCombo;
    private int bonusScore;
    private int seeds;
    private final int totalSeeds = (int) pickups.stream().filter(pickup -> pickup.kind() == Pickup.Kind.SEED).count();
    private String cue = "";
    private long cueStart;
    private long cueUntil;
    private StompImpact stompImpact;
    private int hitStopTicks;
    private int shakeTicks;
    private int shakeIntensity;
    private boolean dragonCelebrated;

    void update(int direction, boolean jump) {
        update(direction, jump, true);
    }

    void update(int direction, boolean jumpPressed, boolean jumpHeld) {
        if (status != Status.PLAYING) {
            return;
        }
        tick++;
        if (shakeTicks > 0) {
            shakeTicks--;
        }
        effects.removeIf(effect -> effect.expiredAt(tick));
        if (stompImpact != null && stompImpact.frameAt(tick) < 0) {
            stompImpact = null;
        }
        if (hitStopTicks > 0) {
            hitStopTicks--;
            return;
        }

        boolean wasGrounded = player.grounded();
        int prevGravity = player.gravityDirection();
        int prevHealth = player.health();

        player.setGravityReversed(gravityGate.reversedAt(player.x() + player.width() / 2.0));
        Player.JumpAction jumpAction = player.updateControls(direction, jumpPressed, jumpHeld);

        if (jumpAction == Player.JumpAction.GROUND_JUMP) {
            spawnFootEffect(VisualEffect.Kind.JUMP_PUFF);
            queueSound(SoundEngine.Sfx.JUMP);
        } else if (jumpAction == Player.JumpAction.AIR_JUMP) {
            spawnFootEffect(VisualEffect.Kind.AIR_JUMP);
            queueSound(SoundEngine.Sfx.AIR_JUMP);
        }

        Rect before = player.bounds();
        player.applyGravity();
        double approachSpeed = player.velocityY();
        CollisionSystem.move(player, this);

        if (!wasGrounded && player.grounded() && prevGravity == player.gravityDirection()) {
            double fallSpeed = Math.abs(approachSpeed);
            if (fallSpeed >= 2.2) {
                spawnFootEffect(VisualEffect.Kind.LAND_THUD);
                queueSound(SoundEngine.Sfx.LAND);
                if (fallSpeed >= 8.5) {
                    triggerShake(4, 2);
                }
            }
            stompCombo = 0;
        }

        collectPickups();

        List<CollisionSystem.EnemyMotion> nearbyEnemies = new ArrayList<>();
        for (Enemy enemy : enemies) {
            if (!enemy.defeated() && Math.abs(enemy.x() - player.x()) < 960) {
                if (Math.abs(enemy.x() - player.x()) < 105) {
                    nearbyEnemies.add(new CollisionSystem.EnemyMotion(enemy, enemy.bounds()));
                }
                enemy.reactToPlayer(player, spores);
                enemy.updateBehavior();
                SoundEngine.Sfx enemySfx = enemy.pollSound();
                if (enemySfx != null) {
                    queueSound(enemySfx);
                }
                if (enemy.usesGravity()) {
                    enemy.applyGravity();
                }
                CollisionSystem.move(enemy, this);
                if (enemy.kicksUpDust() && tick % 6 == 0) {
                    effects.add(new VisualEffect(VisualEffect.Kind.JUMP_PUFF,
                            enemy.x() + enemy.width() / 2.0, enemy.bounds().bottom(),
                            enemy.direction() > 0, false, tick));
                }
            }
        }

        boolean shielded = player.shielded();
        boolean gateTriggered = spores.update(this, player, gravityGate);
        if (CollisionSystem.resolveEnemies(player, before, approachSpeed, nearbyEnemies)) {
            stomps++;
            stompCombo++;
            if (stompCombo > 1) {
                bonusScore += (stompCombo - 1) * 15;
            }
            double ix = player.x() + player.width() / 2.0;
            double iy = player.bounds().bottom();
            stompImpact = new StompImpact(ix, iy, player.facingRight(), tick);
            effects.add(new VisualEffect(VisualEffect.Kind.STOMP_IMPACT, ix, iy,
                    player.facingRight(), false, tick));
            hitStopTicks = 4;
            triggerShake(7, 3);
            queueSound(stompCombo > 1 ? SoundEngine.Sfx.STOMP_COMBO : SoundEngine.Sfx.STOMP);
            announce(stompCombo > 1 ? "COMBO x" + stompCombo + "!" : "STOMP!");
        } else if (player.gravityDirection() > 0) {
            for (SpringPad spring : springs) {
                if (spring.launchIfLanded(player, before, tick)) {
                    effects.add(new VisualEffect(VisualEffect.Kind.JUMP_PUFF,
                            spring.bounds().x() + spring.bounds().width() / 2.0,
                            spring.bounds().bottom(), player.facingRight(), false, tick));
                    triggerShake(4, 2);
                    queueSound(SoundEngine.Sfx.SPRING);
                    announce("SPRING BOOST!");
                    break;
                }
            }
        }

        hurtOnThorns();
        if (shielded && !player.shielded()) {
            effects.add(new VisualEffect(VisualEffect.Kind.AIR_JUMP,
                    player.x() + player.width() / 2.0, player.y() + player.height() / 2.0,
                    player.facingRight(), false, tick));
            triggerShake(5, 2);
            queueSound(SoundEngine.Sfx.SHIELD_BLOCK);
            announce("SHIELD BLOCK!");
        } else if (player.health() < prevHealth) {
            triggerShake(8, 3);
            queueSound(SoundEngine.Sfx.HURT);
        }

        for (CrumbleBridge bridge : bridges) {
            if (bridge.update(player)) {
                queueSound(SoundEngine.Sfx.CRUMBLE);
                announce("KEEP MOVING!");
            }
        }
        if (player.health() > 0) {
            updateCheckpoint();
        }
        if (gateTriggered) {
            effects.add(new VisualEffect(VisualEffect.Kind.PICKUP_SPARKLE,
                    GravityGate.SWITCH_X, GravityGate.SWITCH_Y, true, false, tick));
            triggerShake(5, 2);
            queueSound(SoundEngine.Sfx.POWERUP);
            announce("GRAVITY FLIP!");
        }
        if (player.health() > 0) {
            updateObjectives();
        }

        // Celebrate Final Fire Dragon defeat & shatter Princess Flora's crystal cage!
        if (!dragonCelebrated && course.dragonBoss().defeated()) {
            dragonCelebrated = true;
            bonusScore += 200;
            player.restoreHealth();
            effects.add(new VisualEffect(VisualEffect.Kind.STOMP_IMPACT,
                    course.dragonBoss().x() + 30, course.dragonBoss().y() + 26, true, false, tick));
            effects.add(new VisualEffect(VisualEffect.Kind.PICKUP_SPARKLE,
                    princess.x() + 17, princess.y() + 20, true, false, tick));
            triggerShake(12, 4);
            queueSound(SoundEngine.Sfx.CORE);
            announce("DRAGON DEFEATED! RESCUE FLORA!");
        }

        if (player.health() == 0) {
            loss = Loss.HEALTH;
            status = Status.LOST;
            queueSound(SoundEngine.Sfx.DEFEAT);
        } else if (player.y() > height() + 24 || player.bounds().bottom() < -24) {
            loss = Loss.FALL;
            status = Status.LOST;
            queueSound(SoundEngine.Sfx.DEFEAT);
        } else if (objectives.complete() && course.dragonBoss().defeated()
                && (player.bounds().overlaps(princess) || player.bounds().overlaps(exit))) {
            status = Status.WON;
            queueSound(SoundEngine.Sfx.VICTORY);
        }
    }

    BossEnemy activeBoss() {
        for (BossEnemy boss : course.bosses()) {
            if (boss.engaged()) {
                return boss;
            }
        }
        return null;
    }

    boolean dragonDefeated() { return course.dragonBoss().defeated(); }
    StagKingBoss stagKingBoss() { return course.stagKingBoss(); }
    SolarValkyrieBoss valkyrieBoss() { return course.valkyrieBoss(); }
    EmberDragonBoss dragonBoss() { return course.dragonBoss(); }
    Rect princess() { return princess; }

    List<SoundEngine.Sfx> drainSounds() {
        if (soundQueue.isEmpty()) {
            return List.of();
        }
        List<SoundEngine.Sfx> drained = List.copyOf(soundQueue);
        soundQueue.clear();
        return drained;
    }

    private void queueSound(SoundEngine.Sfx sfx) {
        soundQueue.add(sfx);
    }

    private void spawnFootEffect(VisualEffect.Kind kind) {
        boolean inverted = player.gravityDirection() < 0;
        double cx = player.x() + player.width() / 2.0;
        double footY = inverted ? player.y() : player.bounds().bottom();
        effects.add(new VisualEffect(kind, cx, footY, player.facingRight(), inverted, tick));
    }

    private void triggerShake(int ticks, int intensity) {
        shakeTicks = Math.max(shakeTicks, ticks);
        shakeIntensity = Math.max(shakeIntensity, intensity);
    }

    private void updateObjectives() {
        CourseGoals.Goal goal = objectives.next();
        if (goal == null) {
            return;
        }
        boolean claimed = switch (goal) {
            case CANOPY -> course.stagKingBoss().defeated();
            case TERRACE -> course.valkyrieBoss().defeated();
            case WINDBRIDGE -> player.grounded() && player.bounds().bottom() == 9 * TILE
                    && player.bounds().right() >= goal.x();
        };
        if (claimed && objectives.collect(goal)) {
            bonusScore += 100;
            player.restoreHealth();
            effects.add(new VisualEffect(VisualEffect.Kind.PICKUP_SPARKLE,
                    goal.x() + 12, goal.y() + 16, true, false, tick));
            effects.add(new VisualEffect(VisualEffect.Kind.STOMP_IMPACT,
                    goal.x() + 12, goal.y() + 24, true, false, tick));
            triggerShake(8, 3);
            queueSound(SoundEngine.Sfx.CORE);
            announce("CORE " + objectives.cores() + "/" + objectives.total() + " UNLOCKED!");
        } else if (player.bounds().right() >= goal.barrierColumn() * TILE - 4 && tick >= cueUntil) {
            announce(goal.localHint());
        }
    }

    private void hurtOnThorns() {
        Rect actor = player.bounds();
        for (CourseLayout.ThornPatch patch : thorns) {
            Rect box = patch.bounds();
            if (actor.overlaps(box)) {
                if (player.takeDamage(box.x() + box.width() / 2)) {
                    announce("THORNS!");
                }
                return;
            }
        }
    }

    private void collectPickups() {
        for (Pickup pickup : pickups) {
            if (pickup.takeIfTouched(player)) {
                Rect b = pickup.bounds();
                effects.add(new VisualEffect(VisualEffect.Kind.PICKUP_SPARKLE,
                        b.x() + b.width() / 2.0, b.y() + b.height() / 2.0, true, false, tick));
                switch (pickup.kind()) {
                    case SEED -> {
                        seeds++;
                        queueSound(SoundEngine.Sfx.SEED);
                    }
                    case FEATHER -> {
                        player.equipFeather();
                        queueSound(SoundEngine.Sfx.POWERUP);
                        announce(pickup.kind().label());
                    }
                    case SHIELD -> {
                        player.equipShield();
                        queueSound(SoundEngine.Sfx.POWERUP);
                        announce(pickup.kind().label());
                    }
                }
            }
        }
    }

    private void updateCheckpoint() {
        for (Checkpoint marker : checkpoints) {
            if ((checkpoint == null || marker.number() > checkpoint.number()) && marker.reachedBy(player)) {
                checkpoint = marker;
                player.restoreHealth();
                effects.add(new VisualEffect(VisualEffect.Kind.PICKUP_SPARKLE,
                        marker.x() + 16, marker.floor() - 44, true, false, tick));
                queueSound(SoundEngine.Sfx.CHECKPOINT);
                announce("CHECKPOINT " + marker.number());
                return;
            }
        }
    }

    boolean continueFromCheckpoint() {
        if (status != Status.LOST || checkpoint == null) {
            return false;
        }
        player = new Player(checkpoint.x(), checkpoint.floor());
        gravityGate.reset();
        spores.reset();
        effects.clear();
        soundQueue.clear();
        stompImpact = null;
        stompCombo = 0;
        hitStopTicks = 0;
        shakeTicks = 0;
        for (SpringPad spring : springs) {
            spring.reset();
        }
        for (Enemy enemy : enemies) {
            enemy.resetAttack();
        }
        for (CrumbleBridge bridge : bridges) {
            bridge.reset();
        }
        status = Status.PLAYING;
        loss = Loss.NONE;
        continues++;
        announce("CHECKPOINT " + checkpoint.number());
        return true;
    }

    private void announce(String message) {
        cue = message;
        cueStart = tick;
        cueUntil = tick + 70;
    }

    boolean solid(int column, int row) {
        return oneWay(column, row) || wall(column, row);
    }

    boolean oneWay(int column, int row) {
        return row >= 0 && row < ROWS && column >= 0 && column < columns() && course.platform(row, column);
    }

    boolean wall(int column, int row) {
        boolean dragonSeal = !course.dragonBoss().defeated() && column == CourseLayout.DRAGON_BARRIER_COLUMN;
        return (row >= 0 && row < ROWS && (objectives.blocks(column) || dragonSeal)) || terrainWall(column, row);
    }

    boolean terrainWall(int column, int row) {
        if (row < 0 || row >= ROWS || column < 0 || column >= columns()) {
            return false;
        }
        if (course.tile(row, column)) {
            return true;
        }
        for (CrumbleBridge bridge : bridges) {
            if (bridge.containsTile(column, row)) {
                return bridge.solid();
            }
        }
        return false;
    }

    int columns() { return CourseLayout.COLUMNS; }
    int width() { return columns() * TILE; }
    int height() { return ROWS * TILE; }
    Player player() { return player; }
    List<Enemy> enemies() { return enemies; }
    List<Pickup> pickups() { return pickups; }
    List<SpringPad> springs() { return springs; }
    List<Checkpoint> checkpoints() { return checkpoints; }
    List<SporeField.Spore> spores() { return spores.visible(); }
    boolean gravityGateActive() { return gravityGate.active(); }
    List<CourseLayout.ThornPatch> thorns() { return thorns; }
    List<CrumbleBridge> bridges() { return bridges; }
    List<CourseLayout.Sign> signs() { return signs; }
    List<VisualEffect> effects() { return visibleEffects; }
    int checkpointNumber() { return checkpoint == null ? 0 : checkpoint.number(); }
    CourseGoals objectives() { return objectives; }
    Rect exit() { return exit; }
    Status status() { return status; }
    Loss loss() { return loss; }
    long tick() { return tick; }
    int stomps() { return stomps; }
    int stompCombo() { return stompCombo; }
    StompImpact stompImpact() { return stompImpact; }
    int seeds() { return seeds; }
    int totalSeeds() { return totalSeeds; }
    int score() { return seeds * 10 + stomps * 25 + bonusScore; }
    int continues() { return continues; }

    /**
     * Result rank, a game rule, so it lives in the model rather than the UI.
     * Only continues decide it: health is refilled when the dragon falls, and every win
     * already scores at least 700 (8 boss stomps + 3 cores + the dragon bonus), so neither tells runs apart.
     */
    String rank() {
        if (continues == 0) {
            return "S";
        }
        return continues <= 2 ? "A" : "B";
    }
    String cue() { return tick < cueUntil ? cue : ""; }
    double cueProgress() { return cueUntil > cueStart ? Math.min(1.0, (double) (tick - cueStart) / (cueUntil - cueStart)) : 1.0; }
    int shakeOffsetX() { return shakeTicks > 0 ? (int) Math.round(Math.sin(tick * 2.7) * shakeIntensity) : 0; }
    int shakeOffsetY() { return shakeTicks > 0 ? (int) Math.round(Math.cos(tick * 3.3) * shakeIntensity) : 0; }
    double progress() { return progressAt(player.x()); }
    double progressAt(double x) { return Math.max(0, Math.min(1, (x - SPAWN_X) / (princess.x() - SPAWN_X))); }
}
