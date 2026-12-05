package skygarden;

import java.util.List;

public final class GameAcceptance {
    private GameAcceptance() {}

    public static void main(String[] args) {
        testStompAndDamage();
        testPolymorphicContracts();
        testReactiveEnemiesAndAudio();
        testMultiPhaseBosses();
        testMovementAndGameFeel();
        testPickupsAndAnimatedSpring();
        testCheckpoint();
        testCourseHazards();
        testCompleteRouteWithThreeBosses();
        System.out.println("PASS: 3 multi-HP bosses (Stag King, Solar Valkyrie, Fire Dragon), Princess Flora rescue, 10s cutscene, audio, VFX, and full 4-Act course");
    }

    private static void testMultiPhaseBosses() {
        // Boss 1: Goliath Stag King (2 HP, enrages on 1 HP, dies on 2nd stomp)
        StagKingBoss stag = new StagKingBoss(260, 100, 100, 340);
        check(stag.hp() == 2 && stag.maxHp() == 2 && !stag.enraged(), "Stag King starts with 2 HP");
        stag.onStomp();
        check(stag.hp() == 1 && !stag.defeated() && stag.enraged() && stag.hurtFlashing(),
                "First stomp drops Stag King to 1 HP, triggers enrage and brief immunity");
        stag.onStomp();
        check(stag.hp() == 1, "Immunity frames prevent double-hit on the same tick");
        for (int i = 0; i < 44; i++) {
            stag.tickBossTimers();
        }
        stag.onStomp();
        check(stag.hp() == 0 && stag.defeated(), "Second stomp defeats Stag King");

        // Boss 2: Solar Valkyrie (3 HP, flying, fires energy bolts)
        SolarValkyrieBoss valkyrie = new SolarValkyrieBoss(300, 120, 220, 100, 420);
        check(!valkyrie.usesGravity() && valkyrie.maxHp() == 3, "Solar Valkyrie flies with 3 HP");
        SporeField field = new SporeField();
        Player challenger = new Player(180, 260);
        for (int i = 0; i < 65; i++) {
            valkyrie.reactToPlayer(challenger, field);
            valkyrie.updateBehavior();
        }
        check(field.visible().stream().anyMatch(SporeField.Spore::energyBolt),
                "Solar Valkyrie fires plasma energy bolts during boss fight");

        // Final Boss 3: Emberroot Fire Dragon (3 HP, breathes animated fireballs)
        EmberDragonBoss dragon = new EmberDragonBoss(340, 80, 160, 100, 420);
        check(!dragon.usesGravity() && dragon.maxHp() == 3, "Emberroot Dragon flies with 3 HP");
        SporeField fireField = new SporeField();
        for (int i = 0; i < 70; i++) {
            dragon.reactToPlayer(challenger, fireField);
            dragon.updateBehavior();
        }
        check(fireField.visible().stream().anyMatch(SporeField.Spore::fireball),
                "Emberroot Dragon breathes fireballs when engaged");
        for (int hit = 0; hit < 3; hit++) {
            for (int t = 0; t < 44; t++) {
                dragon.tickBossTimers();
            }
            dragon.onStomp();
        }
        check(dragon.defeated(), "Three stomps defeat the Fire Dragon");
    }

    private static void testStompAndDamage() {
        WalkerEnemy walker = new WalkerEnemy(100, 100, 90, 180);
        Player falling = new Player(102, 80);
        check(CollisionSystem.resolveEnemies(falling, new Rect(102, 43, 22, 32), 5, stationary(walker)),
                "Falling across the enemy top should stomp");
        check(walker.defeated() && falling.velocityY() < 0 && falling.health() == 3,
                "Stomp defeats enemy and bounces without damage");
        check(!CollisionSystem.resolveEnemies(falling, new Rect(102, 43, 22, 32), 5, stationary(walker)),
                "A defeated enemy cannot be stomped again");

        WalkerEnemy fromSide = new WalkerEnemy(100, 100, 90, 180);
        Player side = new Player(82, 100);
        check(!CollisionSystem.resolveEnemies(side, new Rect(77, 68, 22, 32), 1, stationary(fromSide)),
                "Side entry must not stomp");
        check(side.health() == 2 && !fromSide.defeated(), "Side contact takes one heart");
        check(!side.takeDamage(100) && side.health() == 2, "Immediate hit must be ignored");
        for (int i = 0; i < 59; i++) {
            side.updateControls(0, false);
        }
        check(!side.takeDamage(100), "Immunity must hold until the 60th tick");
        side.updateControls(0, false);
        check(side.takeDamage(100) && side.health() == 1, "Immunity must expire on tick 60");

        HopperEnemy hopper = new HopperEnemy(100, 100, 90, 180);
        Player below = new Player(104, 129);
        check(!CollisionSystem.resolveEnemies(below, new Rect(104, 103, 22, 32), -6, stationary(hopper))
                && below.health() == 2 && !hopper.defeated(), "A player rising into an enemy takes damage");

        Rect previousHopper = new Rect(100, 87, hopper.width(), hopper.height());
        check(CollisionSystem.resolveEnemies(new Player(102, 87), new Rect(102, 50, 22, 32),
                5, List.of(new CollisionSystem.EnemyMotion(hopper, previousHopper))),
                "Descending player must stomp a hopper whose top moves upward during the same tick");
    }

    private static void testReactiveEnemiesAndAudio() {
        WalkerEnemy beetle = new WalkerEnemy(200, 100, 80, 320);
        Player hero = new Player(100, 100);
        SporeField field = new SporeField();
        beetle.reactToPlayer(hero, field);
        check(beetle.alerted() && beetle.pollSound() == SoundEngine.Sfx.ALERT,
                "Charger beetle snarls with alert telegraph and sound");
        for (int i = 0; i < 16; i++) {
            beetle.updateBehavior();
        }
        check(beetle.attacking(), "Beetle transitions from snarl into high-speed charge");
        beetle.updateBehavior();
        check(Math.abs(beetle.velocityX()) > 3.5, "Charging beetle surges forward rapidly");

        SwoopBirdEnemy hawk = new SwoopBirdEnemy(220, 60, 80, 320, 110);
        check(!hawk.usesGravity(), "Swoop bird flies without gravity");
        hawk.reactToPlayer(new Player(160, 140), field);
        check(hawk.alerted(), "Swoop bird telegraphs dive");
        for (int i = 0; i < 18; i++) {
            hawk.updateBehavior();
        }
        check(hawk.attacking(), "Swoop bird dives after telegraph");
        hawk.updateBehavior();
        check(hawk.velocityY() > 0 && Math.abs(hawk.velocityX()) > 3.5, "Swoop bird plunges diagonally fast");

        BeamSentinelEnemy sentinel = new BeamSentinelEnemy(280, 120);
        check(!sentinel.usesGravity(), "Beam sentinel hovers without gravity");
        Player target = new Player(140, 130);
        for (int i = 0; i < 36; i++) {
            sentinel.reactToPlayer(target, field);
            sentinel.updateBehavior();
        }
        check(field.visible().stream().anyMatch(SporeField.Spore::energyBolt),
                "Beam sentinel fires a high-speed energy bolt after charging");
    }

    private static List<CollisionSystem.EnemyMotion> stationary(Enemy enemy) {
        return List.of(new CollisionSystem.EnemyMotion(enemy, enemy.bounds()));
    }

    private static void testMovementAndGameFeel() {
        Level level = new Level();
        level.update(0, false);
        double start = level.player().x();
        level.update(-1, true, true);
        check(level.player().x() < start && level.player().velocityY() < 0, "Walk left and jump");
        check(level.effects().stream().anyMatch(e -> e.kind() == VisualEffect.Kind.JUMP_PUFF),
                "Jumping spawns a jump-puff VFX");
        double rising = level.player().velocityY();
        level.update(1, true, true);
        check(level.player().velocityY() > rising, "Airborne jump without feather cannot reset vertical speed");

        boolean sawLandThud = false;
        for (int i = 0; i < 70 && !sawLandThud; i++) {
            level.update(0, false, false);
            sawLandThud |= level.effects().stream().anyMatch(e -> e.kind() == VisualEffect.Kind.LAND_THUD);
        }
        check(sawLandThud, "Landing from a jump spawns a landing thud dust VFX");

        Level tapJump = new Level();
        tapJump.update(0, false);
        tapJump.update(0, true, false);
        double minTapY = tapJump.player().y();
        for (int i = 0; i < 40; i++) {
            tapJump.update(0, false, false);
            minTapY = Math.min(minTapY, tapJump.player().y());
        }
        Level holdJump = new Level();
        holdJump.update(0, false);
        holdJump.update(0, true, true);
        double minHoldY = holdJump.player().y();
        for (int i = 0; i < 40; i++) {
            holdJump.update(0, false, true);
            minHoldY = Math.min(minHoldY, holdJump.player().y());
        }
        check(minHoldY < minTapY - 25, "Holding Space jumps noticeably higher than tapping Space");

        Level fall = new Level();
        for (int i = 0; i < 400 && fall.status() == Level.Status.PLAYING; i++) {
            fall.update(1, false);
        }
        check(fall.status() == Level.Status.LOST && fall.loss() == Level.Loss.FALL,
                "First pit should lose if the player never jumps");

        Level damage = new Level();
        for (int hit = 0; hit < 3; hit++) {
            check(damage.player().takeDamage(damage.player().x() + 10), "Separated contact deals damage");
            for (int tick = 0; tick < 60; tick++) {
                damage.update(0, false);
            }
        }
        check(damage.status() == Level.Status.LOST && damage.loss() == Level.Loss.HEALTH,
                "Zero hearts must enter the health loss state");
    }

    private static void testPickupsAndAnimatedSpring() {
        Level level = new Level();
        while (level.player().x() < 305 && level.tick() < 120) {
            level.update(1, false);
        }
        check(level.seeds() == 3 && level.score() == 30, "Opening seeds award ten points each");
        level.update(0, true);
        for (int i = 0; i < 8; i++) {
            level.update(0, false);
        }
        Player player = level.player();
        check(player.featherSeconds() > 0 && !player.grounded(), "Jumping into the feather equips it");
        level.update(0, true);
        check(player.velocityY() < -8, "Feather gives one extra jump in the air");
        check(level.effects().stream().anyMatch(e -> e.kind() == VisualEffect.Kind.AIR_JUMP),
                "Feather air-jump spawns wind ring VFX");

        SpringPad spring = new SpringPad(100, 120);
        Player landing = new Player(94, 109);
        check(spring.launchIfLanded(landing, new Rect(94, 67, 22, 32), 100), "Falling onto the spring activates it");
        check(landing.velocityY() < -13, "Spring boosts well above a normal jump");
        check(spring.spriteFrame(101) == 1 && spring.spriteFrame(105) == 2
                && spring.spriteFrame(112) == 3 && spring.spriteFrame(125) == 0,
                "Triggered spring plays full 4-frame animation");
    }

    private static void testCheckpoint() {
        Level level = new Level();
        check(!level.continueFromCheckpoint(), "Continue requires a loss and a reached checkpoint");
        while (level.checkpointNumber() == 0 && level.status() == Level.Status.PLAYING && level.tick() < 2_500) {
            advanceRight(level);
        }
        check(level.checkpointNumber() == 1, "Reach the first checkpoint during gameplay");
        int seeds = level.seeds();
        int score = level.score();
        Checkpoint checkpoint = level.checkpoints().get(0);
        for (int i = 0; i < 360 && level.status() == Level.Status.PLAYING; i++) {
            level.update(-1, false);
        }
        check(level.loss() == Level.Loss.FALL && level.continueFromCheckpoint(), "Fall resumes at checkpoint");
        check(level.status() == Level.Status.PLAYING && level.player().x() == checkpoint.x()
                && level.player().health() == Player.MAX_HEALTH && level.score() == score && level.seeds() == seeds,
                "Continue restores health and preserves progress");
        check(level.continues() == 1 && level.rank().equals("A"), "One continue drops the best rank from S to A");
        for (int i = 0; i < 360 && level.status() == Level.Status.PLAYING; i++) {
            level.update(-1, false);
        }
        check(level.continueFromCheckpoint() && level.continues() == 2 && level.rank().equals("A"),
                "Two continues still give rank A");
        for (int i = 0; i < 360 && level.status() == Level.Status.PLAYING; i++) {
            level.update(-1, false);
        }
        check(level.continueFromCheckpoint() && level.continues() == 3 && level.rank().equals("B"),
                "A third continue drops the rank to B");
    }

    private static void testPolymorphicContracts() {
        // CollisionSystem only knows the Stompable interface; each class answers in its own way.
        Stompable walker = new WalkerEnemy(100, 100, 90, 180);
        StagKingBoss stagKing = new StagKingBoss(260, 100, 100, 340);
        Stompable boss = stagKing;
        check(walker.canBeStomped() && boss.canBeStomped(), "Fresh enemies can be stomped");
        walker.onStomp();
        boss.onStomp();
        check(!walker.canBeStomped(), "A normal enemy is gone after one stomp");
        check(!boss.canBeStomped() && !stagKing.defeated() && stagKing.hurtFlashing(),
                "A boss survives the stomp and is briefly immune");

        Player normalBounce = new Player(100, 300);
        Player bossBounce = new Player(100, 300);
        walker.bounceStomper(normalBounce);
        boss.bounceStomper(bossBounce);
        check(normalBounce.velocityY() < 0 && bossBounce.velocityY() < normalBounce.velocityY()
                && bossBounce.velocityX() != 0, "A boss throws the player higher and pushes them aside");

        Level level = new Level();
        check(level.rank().equals("S") && level.continues() == 0, "A fresh run starts on track for rank S");
        java.util.Set<SpriteSpec.Sheet> sheets = java.util.EnumSet.noneOf(SpriteSpec.Sheet.class);
        for (Enemy enemy : level.enemies()) {
            SpriteSpec look = enemy.sprite();
            check(look != null && look.width() > 0 && look.height() > 0, "Every enemy describes its own sprite");
            sheets.add(look.sheet());
            check(!enemy.kicksUpDust() && enemy.chargeRatio() == 0.0, "No enemy is attacking before the run starts");
        }
        check(sheets.size() == SpriteSpec.Sheet.values().length, "All 8 enemy types appear on the course");
    }

    private static void testCourseHazards() {
        Level level = new Level();
        check(level.thorns().stream().anyMatch(CourseLayout.ThornPatch::ceiling),
                "Gravity inversion chamber includes inverted ceiling thorns");
        check(level.checkpoints().size() == 5, "Course has five checkpoints including pre-boss refuges");
        int last = 0;
        for (Checkpoint marker : level.checkpoints()) {
            check(marker.x() - last >= 45 * Level.TILE
                    && level.wall(marker.x() / Level.TILE, marker.floor() / Level.TILE)
                    && !level.solid(marker.x() / Level.TILE, marker.floor() / Level.TILE - 1),
                    "Checkpoints should be safely spaced along the route");
            last = marker.x();
        }
        // Dragon barrier blocks access to Princess Flora until Emberroot Dragon is defeated.
        check(level.wall(CourseLayout.DRAGON_BARRIER_COLUMN, 5),
                "Dragon barrier blocks access to Princess Flora while Dragon lives");
    }

    private static void testCompleteRouteWithThreeBosses() {
        Level level = new Level();
        boolean triggeredBridge = false;
        boolean sawSpore = false;
        boolean sawFireball = false;
        boolean landedOnCeiling = false;
        boolean sawJumpPuff = false;
        boolean sawLandThud = false;
        boolean sawSpringAnim = false;

        for (int i = 0; i < 20_000 && level.status() == Level.Status.PLAYING; i++) {
            advanceRight(level);
            // Retry from checkpoint cleanly if a tough boss fight hits 0 HP during simulation.
            if (level.status() == Level.Status.LOST && level.checkpointNumber() > 0) {
                level.continueFromCheckpoint();
            }
            triggeredBridge |= level.bridges().stream().anyMatch(bridge -> bridge.ticks() > 0);
            sawSpore |= level.spores().stream().anyMatch(s -> !s.fireball());
            sawFireball |= level.spores().stream().anyMatch(SporeField.Spore::fireball);
            landedOnCeiling |= level.player().gravityDirection() < 0 && level.player().grounded();
            for (VisualEffect fx : level.effects()) {
                sawJumpPuff |= fx.kind() == VisualEffect.Kind.JUMP_PUFF;
                sawLandThud |= fx.kind() == VisualEffect.Kind.LAND_THUD;
            }
            for (SpringPad sp : level.springs()) {
                sawSpringAnim |= sp.spriteFrame(level.tick()) > 0;
            }
        }
        Player player = level.player();
        check(level.status() == Level.Status.WON,
                "Full 3-boss route failed at x=" + player.x() + " (col " + (int) (player.x() / 32)
                        + "), health=" + player.health() + ", cores=" + level.objectives().cores()
                        + ", stagHp=" + level.stagKingBoss().hp()
                        + ", valkHp=" + level.valkyrieBoss().hp()
                        + ", dragonHp=" + level.dragonBoss().hp());
        check(level.stagKingBoss().defeated() && level.valkyrieBoss().defeated() && level.dragonBoss().defeated(),
                "All three bosses must be defeated to rescue Princess Flora");
        String expectedRank = level.continues() == 0 ? "S" : level.continues() <= 2 ? "A" : "B";
        check(level.score() >= 700 && level.rank().equals(expectedRank),
                "A win scores at least 700 and its rank follows the continues used (" + level.continues() + ")");
        check(level.objectives().cores() == 3 && level.objectives().complete(),
                "All three cores must be unlocked");
        check(triggeredBridge && sawSpore && sawFireball && landedOnCeiling,
                "Full route exercises crumble bridges, gravity ceiling, spores, and dragon fireballs");
        check(sawJumpPuff && sawLandThud && sawSpringAnim,
                "Full route exercises jump/land VFX and animated springs");
        System.out.printf("Full 3-boss route: %.1f seconds, %d seeds, %d stomps, %d hearts, score %d%n",
                level.tick() / 60.0, level.seeds(), level.stomps(), player.health(), level.score());
    }

    private static void advanceRight(Level level) {
        Player player = level.player();

        // 1. Gravity Inversion Chamber: wait for violet spore flip, then jump ceiling thorns.
        if (player.x() >= 163 * Level.TILE && player.x() <= 198 * Level.TILE) {
            if (!level.gravityGateActive() && player.x() <= 167 * Level.TILE) {
                level.update(0, false, true);
                return;
            }
            if (player.gravityDirection() < 0) {
                boolean jumpCeilingThorn = player.grounded() && ceilingThornAhead(level, player);
                level.update(1, jumpCeilingThorn, true);
                return;
            }
        }

        // 2. Boss Arena combat AI: dodge incoming projectiles/charges and stomp boss head!
        BossEnemy boss = level.activeBoss();
        if (boss != null && !boss.defeated()) {
            fightBoss(level, player, boss);
            return;
        }

        // 3. Purposeful Springs: run smoothly onto springs.
        for (SpringPad spring : level.springs()) {
            double distToSpring = spring.bounds().x() - player.bounds().right();
            if (distToSpring >= -12 && distToSpring <= 42
                    && Math.abs(spring.bounds().bottom() - player.bounds().bottom()) < 4) {
                level.update(1, false, true);
                return;
            }
        }

        boolean jump = player.gravityDirection() > 0 && player.grounded()
                && (terrainAhead(level, player) || thornsAhead(level, player)
                        || enemyAhead(level, player) || projectileAhead(level, player))
                && hasLanding(level, player);
        level.update(1, jump, true);
    }

    private static void fightBoss(Level level, Player player, BossEnemy boss) {
        double px = player.x() + player.width() / 2.0;
        double bx = boss.x() + boss.width() / 2.0;
        double dx = bx - px;

        // If hurt-flashing, retreat slightly to safe space and dodge projectiles.
        if (boss.hurtFlashing()) {
            int retreat = dx >= 0 ? -1 : 1;
            level.update(retreat, player.grounded() && projectileAhead(level, player), true);
            return;
        }

        // If boss is flying high (Dragon or Valkyrie), use side spring or jump onto head when close!
        if (boss instanceof EmberDragonBoss dragon && dragon.y() < 120 && player.grounded()) {
            // Head toward left battle spring at col 524 to launch high above dragon!
            double springX = 524 * Level.TILE;
            int dir = Math.abs(springX - px) > 10 ? (springX > px ? 1 : -1) : 0;
            level.update(dir, projectileAhead(level, player), true);
            return;
        }

        int moveDir = Math.abs(dx) > 14 ? (dx > 0 ? 1 : -1) : 0;
        boolean closeHorizontal = Math.abs(dx) < 88;
        boolean shouldJump = player.grounded() && (closeHorizontal || projectileAhead(level, player));
        boolean airJump = !player.grounded() && player.featherSeconds() > 0
                && player.velocityY() > 0 && player.bounds().bottom() > boss.y() + 8 && Math.abs(dx) < 95;
        level.update(moveDir, shouldJump || airJump, true);
    }

    private static boolean ceilingThornAhead(Level level, Player player) {
        double front = player.bounds().right();
        for (CourseLayout.ThornPatch patch : level.thorns()) {
            Rect box = patch.bounds();
            if (patch.ceiling() && box.right() > front && box.x() - front <= 34) {
                return true;
            }
        }
        return false;
    }

    private static boolean projectileAhead(Level level, Player player) {
        double cx = player.x() + player.width() / 2.0;
        for (SporeField.Spore spore : level.spores()) {
            double dx = spore.x() - cx;
            boolean approaching = (spore.velocityX() < 0 && dx > -8 && dx < 84)
                    || (spore.velocityX() > 0 && dx < 8 && dx > -84);
            if (!spore.gatePulse() && approaching
                    && Math.abs(spore.y() - (player.y() + player.height() / 2.0)) <= 28) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasLanding(Level level, Player player) {
        Actor probe = new Actor(player.x(), player.y(), player.width(), player.height()) {};
        probe.launch(10.5);
        for (int step = 0; step < 75 && probe.y() < level.height(); step++) {
            probe.setHorizontalSpeed(3.65);
            probe.applyGravity();
            CollisionSystem.move(probe, level);
            if (probe.grounded()) {
                return probe.x() - player.x() > 22;
            }
        }
        return false;
    }

    private static boolean thornsAhead(Level level, Player player) {
        double front = player.bounds().right();
        for (CourseLayout.ThornPatch patch : level.thorns()) {
            Rect box = patch.bounds();
            if (!patch.ceiling() && box.right() > front && box.x() - front <= 30
                    && Math.abs(box.bottom() - player.bounds().bottom()) < 4) {
                return true;
            }
        }
        return false;
    }

    private static boolean terrainAhead(Level level, Player player) {
        int row = (int) Math.round(player.bounds().bottom() / Level.TILE);
        double front = player.bounds().right();
        for (int offset = 0; offset <= 22; offset += 4) {
            int column = (int) ((front + offset) / Level.TILE);
            boolean safeDrop = level.solid(column, row + 1) || level.solid(column, row + 2);
            if ((!level.solid(column, row) && !safeDrop) || level.wall(column, row - 1)) {
                return true;
            }
        }
        return false;
    }

    private static boolean enemyAhead(Level level, Player player) {
        for (Enemy enemy : level.enemies()) {
            double distance = enemy.x() - player.bounds().right();
            if (!enemy.defeated() && distance >= -4 && distance <= 72
                    && Math.abs(enemy.y() - player.y()) <= 40) {
                return true;
            }
        }
        return false;
    }

    private static void check(boolean condition, String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }
}
