package skygarden;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Stroke;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * View: draws the game world (terrain, enemies, player, effects) and the intro cutscene.
 * Split out of GamePanel so that GamePanel only handles input, the game loop and page flow (SRP).
 * It only reads the model; it never changes it.
 */
final class SceneRenderer {
    private static final int VIEW_WIDTH = GameUi.WIDTH;
    private static final int VIEW_HEIGHT = GameUi.HEIGHT;

    private static final Color INK = new Color(29, 28, 42);
    private static final Color DEEP_TEAL = new Color(17, 39, 45, 232);
    private static final Color BRASS = new Color(243, 193, 113);
    private static final Color MINT = new Color(163, 236, 190);
    private static final Color CREAM = new Color(255, 239, 206);
    private static final Color GOLD = new Color(255, 214, 130);
    private static final Color CORAL_ALERT = new Color(255, 112, 92);
    private static final Font BOLD = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font SMALL = new Font("Segoe UI", Font.BOLD, 10);

    private final GameImages images;
    private final GameUi ui;
    private Level level;     // the level being drawn this frame
    private int playerFrame; // the player's animation frame this frame

    SceneRenderer(GameImages images, GameUi ui) {
        this.images = images;
        this.ui = ui;
    }

    /** Draws one frame of the running game: sky, biome atmosphere, then the world with screen shake. */
    void drawRun(Graphics2D canvas, Level level, int playerFrame) {
        this.level = level;
        this.playerFrame = playerFrame;
        int camera = (int) Math.max(0, Math.min(level.width() - VIEW_WIDTH, level.player().x() - 250));
        int parallax = (int) (level.progress() * 156);
        canvas.drawImage(images.background, -parallax, 0, VIEW_WIDTH + 156, VIEW_HEIGHT, null);
        drawBiomeAtmosphere(canvas, camera);
        int sx = level.shakeOffsetX();
        int sy = level.shakeOffsetY();
        canvas.translate(sx, sy);
        drawWorld(canvas, camera);
        canvas.translate(-sx, -sy);
    }

    /**
     * Renders the 10-second 3-beat animated Intro Cutscene explaining the quest:
     * Beat 1 (0–3.3s): Elder Keeper pleads with the little gardener robot.
     * Beat 2 (3.3–6.7s): Emberroot Fire Dragon hovers menacingly over caged Princess Flora!
     * Beat 3 (6.7–10s): Gardener Robot leaps heroically to accept the rescue mission!
     */
    void drawIntroCutscene(Graphics2D canvas, Level level, int cutsceneTick) {
        this.level = level;
        int beat = cutsceneTick < 200 ? 0 : (cutsceneTick < 400 ? 1 : 2);
        int local = cutsceneTick - beat * 200;

        // Atmospheric sky backdrop with gentle drift.
        int parallax = beat == 1 ? 120 : (int) (cutsceneTick * 0.08);
        canvas.drawImage(images.background, -parallax, 0, VIEW_WIDTH + 156, VIEW_HEIGHT, null);
        if (beat == 1) {
            canvas.setColor(new Color(88, 36, 92, 62));
            canvas.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
        }

        // Ground meadow stage for the cutscene actors.
        int floorY = 278;
        for (int col = 0; col <= VIEW_WIDTH / Level.TILE; col++) {
            canvas.drawImage(images.grass, col * Level.TILE, floorY, null);
            for (int r = 1; r <= 5; r++) {
                canvas.drawImage(images.soil, col * Level.TILE, floorY + r * Level.TILE, null);
            }
        }

        if (beat == 0 || beat == 2) {
            // Distant greenhouse portal silhouette on the far right.
            canvas.drawImage(images.portal, 628, floorY - 75, 60, 75, null);

            // Elder Keeper bobbing urgently on the left.
            int elderBob = (int) Math.round(Math.abs(Math.sin(cutsceneTick / 7.0)) * 3);
            canvas.drawImage(images.elder, 210, floorY - 46 - elderBob, 44, 46, null);
            if (beat == 0) {
                drawAlertBadge(canvas, 232, floorY - 58);
            }

            // Little Gardener Robot on the right — idle in Beat 1, heroic jump in Beat 3!
            int robotX = 345;
            int robotY = floorY - 38;
            int robotFrame = (cutsceneTick / 18) % 2;
            if (beat == 2) {
                if (local >= 30 && local < 72) {
                    double t = (local - 30) / 42.0;
                    robotY = floorY - 38 - (int) Math.round(Math.sin(t * Math.PI) * 58);
                    robotFrame = t < 0.5 ? 6 : 7;
                    if (local < 42) {
                        int jf = (local - 30) / 3;
                        canvas.drawImage(images.effectFrame(VisualEffect.Kind.JUMP_PUFF, jf),
                                robotX - 4, floorY - 26, 44, 28, null);
                    }
                } else if (local >= 72 && local < 84) {
                    int lf = (local - 72) / 3;
                    canvas.drawImage(images.effectFrame(VisualEffect.Kind.LAND_THUD, lf),
                            robotX - 10, floorY - 24, 56, 26, null);
                } else if (local >= 95) {
                    robotX += (int) ((local - 95) * 2.2);
                    robotFrame = 2 + (cutsceneTick / 5) % 4;
                }
            }
            // Robot faces Elder in Beat 1, then turns RIGHT toward Greenhouse in Beat 3!
            boolean faceRight = beat == 2;
            drawFlipped(canvas, images.frame(robotFrame), robotX, robotY, 38, 38, faceRight);
        } else {
            // Beat 2: Dramatic shot of Emberroot Fire Dragon & Caged Princess Flora calling "HELP!!"
            int floorY2 = floorY;
            for (int col = 0; col <= VIEW_WIDTH / Level.TILE; col++) {
                canvas.drawImage(images.grassVolcanic, col * Level.TILE, floorY2, null);
                for (int r = 1; r <= 5; r++) {
                    canvas.drawImage(images.soilVolcanic, col * Level.TILE, floorY2 + r * Level.TILE, null);
                }
            }
            canvas.drawImage(images.portal, 566, floorY - 75, 60, 75, null);
            int pBob = (int) Math.round(Math.sin(cutsceneTick / 10.0) * 1.5);
            canvas.drawImage(images.princessFrame(0), 498, floorY - 49 + pBob, 36, 48, null);
            canvas.drawImage(images.cage, 492, floorY - 58, 48, 58, null);
            // Expressive "HELP!!" speech bubble above caged Princess Flora!
            int bBob = (int) Math.round(Math.sin(cutsceneTick / 5.0) * 2.5);
            int bx = 516, by = floorY - 82 + bBob;
            canvas.setColor(INK);
            canvas.fillRoundRect(bx - 28, by - 13, 56, 20, 6, 6);
            canvas.setColor(CREAM);
            canvas.fillRoundRect(bx - 26, by - 11, 52, 16, 5, 5);
            canvas.setColor(CORAL_ALERT);
            canvas.setFont(BOLD);
            centered(canvas, "HELP!!", bx, by + 1);

            int dragonY = 120 + (int) Math.round(Math.sin(cutsceneTick / 8.0) * 12);
            int dFrame = (local % 64 < 28) ? 2 : ((cutsceneTick / 9) % 2);
            canvas.drawImage(images.dragonFrame(dFrame), 336, dragonY, 84, 70, null);
            if (local % 64 >= 10 && local % 64 < 58) {
                int fx = 330 - ((local % 64) - 10) * 5;
                int fy = dragonY + 28 + (int) Math.round(Math.sin(local / 4.0) * 4);
                canvas.drawImage(images.fireballFrame((cutsceneTick / 4) % 2), fx, fy, 30, 20, null);
            }
        }

        // Cinematic letterbox bars + Art Nouveau dialogue box!
        ui.drawCutsceneOverlay(canvas, beat, cutsceneTick, GamePanel.CUTSCENE_DURATION_TICKS);
    }

    /**
     * Lush multi-layered 4-Biome atmospheric lighting & particles:
     * Act 1 Meadow (sunbeams + golden pollen) -> Act 2 Overgrown Canopy (emerald mist + dual-glow fireflies) ->
     * Act 3 Sunset Terrace (apricot gradient + warm beams + autumn petals) -> Act 4 Volcanic Summit (magma heat glow + glowing embers!).
     */
    private void drawBiomeAtmosphere(Graphics2D canvas, int camera) {
        Biome biome = Biome.at((camera + VIEW_WIDTH / 2) / Level.TILE);
        long t = level.tick();
        if (biome == Biome.VOLCANIC) {
            // Act 4: Volcanic sky dusk + smooth magma heat-glow gradient rising from lava + multi-layer glowing embers!
            canvas.setPaint(new java.awt.GradientPaint(0, 0, new Color(56, 18, 44, 88),
                    0, VIEW_HEIGHT, new Color(224, 72, 34, 68)));
            canvas.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
            // Subtle distant volcanic ash smoke drifts
            canvas.setColor(new Color(44, 20, 32, 34));
            for (int i = 0; i < 4; i++) {
                int sx = (int) ((i * 230 + t * 0.4) % (VIEW_WIDTH + 180)) - 90;
                int sy = 70 + i * 52;
                canvas.fillOval(sx, sy, 140, 26);
            }
            for (int i = 0; i < 24; i++) {
                int ex = (int) ((i * 73 + t * (1 + i % 2) + Math.sin(t / 14.0 + i) * 10 + VIEW_WIDTH) % VIEW_WIDTH);
                int ey = VIEW_HEIGHT - (int) ((t * (2 + i % 3) + i * 47) % (VIEW_HEIGHT + 24));
                canvas.setColor(new Color(255, 118, 52, 85));
                canvas.fillOval(ex - 2, ey - 2, 7, 7);
                canvas.setColor(i % 3 == 0 ? CREAM : GOLD);
                canvas.fillRect(ex, ey, 3, 3);
            }
        } else if (biome == Biome.TERRACE) {
            // Act 3: Golden-apricot sunset gradient wash + slanted warm sunbeams + fluttering petals!
            canvas.setPaint(new java.awt.GradientPaint(0, 0, new Color(168, 72, 62, 48),
                    0, VIEW_HEIGHT, new Color(243, 168, 86, 44)));
            canvas.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
            drawSunbeams(canvas, new Color(255, 224, 150, 22), 3);
            for (int i = 0; i < 18; i++) {
                int px = VIEW_WIDTH - (int) ((t * (2.6 + i % 2) + i * 89) % (VIEW_WIDTH + 40));
                int py = (int) ((i * 53 + t * 0.9 + Math.sin(t / 11.0 + i) * 18) % VIEW_HEIGHT);
                canvas.setColor(i % 2 == 0 ? CORAL_ALERT : GOLD);
                canvas.fillOval(px, py, 5, 3);
                canvas.setColor(CREAM);
                canvas.fillRect(px + 1, py, 2, 1);
            }
        } else if (biome == Biome.CANOPY) {
            // Act 2: Overgrown Canopy mystical emerald gradient + drifting forest mist + dual-glow fireflies!
            canvas.setPaint(new java.awt.GradientPaint(0, 0, new Color(14, 52, 54, 58),
                    0, VIEW_HEIGHT, new Color(34, 96, 82, 34)));
            canvas.fillRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
            canvas.setColor(new Color(163, 236, 190, 20));
            for (int i = 0; i < 4; i++) {
                int mx = (int) ((i * 240 - t * 0.35 + VIEW_WIDTH * 2) % (VIEW_WIDTH + 200)) - 100;
                canvas.fillOval(mx, 140 + i * 56, 190, 24);
            }
            for (int i = 0; i < 16; i++) {
                int fx = (int) ((i * 83 + Math.sin(t / 22.0 + i) * 26 + VIEW_WIDTH) % VIEW_WIDTH);
                int fy = (int) ((i * 61 + Math.cos(t / 18.0 + i) * 18 + VIEW_HEIGHT) % (VIEW_HEIGHT - 80));
                double glow = 0.45 + 0.55 * Math.abs(Math.sin(t / 15.0 + i));
                canvas.setColor(new Color(163, 236, 190, (int) (75 * glow)));
                canvas.fillOval(fx - 3, fy - 3, 9, 9);
                canvas.setColor(new Color(255, 242, 206, (int) (220 * glow)));
                canvas.fillRect(fx, fy, 3, 3);
            }
        } else {
            // Act 1: Sunlit Floating Meadow soft diagonal god-rays + glowing golden pollen motes!
            drawSunbeams(canvas, new Color(255, 242, 206, 22), 3);
            for (int i = 0; i < 12; i++) {
                int mx = (int) ((i * 107 + t * 0.55) % VIEW_WIDTH);
                int my = (int) ((i * 67 + Math.sin(t / 24.0 + i) * 14 + VIEW_HEIGHT) % (VIEW_HEIGHT - 90));
                canvas.setColor(new Color(255, 232, 162, 55));
                canvas.fillOval(mx - 2, my - 2, 6, 6);
                canvas.setColor(new Color(255, 245, 215, 175));
                canvas.fillRect(mx, my, 2, 2);
            }
        }
    }

    private static void drawSunbeams(Graphics2D canvas, Color color, int count) {
        canvas.setColor(color);
        for (int i = 0; i < count; i++) {
            int bx = 80 + i * 250;
            canvas.fillPolygon(new int[] {bx, bx + 54, bx + 168, bx + 114},
                    new int[] {0, 0, VIEW_HEIGHT, VIEW_HEIGHT}, 4);
        }
    }

    private BufferedImage biomeTile(int column, boolean isSoil) {
        return switch (Biome.at(column)) {
            case VOLCANIC -> isSoil ? images.soilVolcanic : images.grassVolcanic;
            case TERRACE -> isSoil ? images.soilTerrace : images.grassTerrace;
            case CANOPY -> isSoil ? images.soilCanopy : images.grassCanopy;
            case MEADOW -> isSoil ? images.soil : images.grass;
        };
    }

    private void drawWorld(Graphics2D canvas, int camera) {
        int first = Math.max(0, camera / Level.TILE);
        int last = Math.min(level.columns() - 1, (camera + VIEW_WIDTH) / Level.TILE + 1);

        // Act 4 Volcanic Bubbling Lava & Erupting Sparks along the bottom of volcanic chasms!
        int volcanicStart = Biome.VOLCANIC.startColumn();
        if (last >= volcanicStart) {
            int lavaStart = Math.max(volcanicStart, first);
            int lavaY = VIEW_HEIGHT - 30;
            for (int column = lavaStart; column <= last; column++) {
                int lx = column * Level.TILE - camera;
                int lf = (int) ((level.tick() / 8 + column) % 4);
                canvas.drawImage(images.lavaFrame(lf), lx, lavaY, Level.TILE, 32, null);
                // Periodic erupting lava spark bursts shooting upward from the magma!
                if (column % 5 == 0) {
                    int cycle = (int) ((level.tick() + column * 17) % 58);
                    if (cycle < 28) {
                        double t = cycle / 28.0;
                        int sy = lavaY - (int) Math.round(Math.sin(t * Math.PI) * 52);
                        canvas.setColor(t < 0.5 ? GOLD : CORAL_ALERT);
                        canvas.fillRect(lx + 14, sy, 4, 4);
                        canvas.fillRect(lx + 10, sy + 6, 3, 3);
                    }
                }
            }
        }

        for (int column = first; column <= last; column++) {
            for (int row = 0; row < Level.ROWS; row++) {
                if (level.terrainWall(column, row) || level.oneWay(column, row)) {
                    if (isBridgeTile(column, row)) {
                        continue;
                    }
                    BufferedImage tile = biomeTile(column, level.terrainWall(column, row - 1));
                    int left = column * Level.TILE - camera;
                    int top = row * Level.TILE;
                    if (level.oneWay(column, row)) {
                        canvas.drawImage(tile, left, top, left + Level.TILE, top + 13,
                                0, 0, Level.TILE, 13, null);
                        // Drape lush hanging vines under Overgrown Canopy platforms!
                        if (Biome.at(column) == Biome.CANOPY && column % 3 == 0) {
                            canvas.drawImage(images.vines, left, top + 12, Level.TILE, 44, null);
                        }
                    } else if ((column + row) % 2 == 0) {
                        canvas.drawImage(tile, left, top, null);
                    } else {
                        canvas.drawImage(tile, left + Level.TILE, top, -Level.TILE, Level.TILE, null);
                    }
                    // Hanging vines draping from the Gravity Chamber ceiling in Overgrown Canopy!
                    if (Biome.at(column) == Biome.CANOPY && row == 3 && column % 4 == 1
                            && !level.terrainWall(column, row + 1)) {
                        canvas.drawImage(images.vines, left, top + Level.TILE, Level.TILE, 36, null);
                    }
                }
            }
        }

        drawGravityChamberGlow(canvas, camera);
        drawCourseObjective(canvas, camera);
        drawDragonBarrier(canvas, camera);
        drawExitAndPrincess(canvas, camera);

        for (CourseLayout.Sign sign : level.signs()) {
            int x = sign.x() - camera;
            if (x > -145 && x < VIEW_WIDTH + 145) {
                drawSign(canvas, x, sign.floor(), sign.text());
            }
        }

        drawFeatures(canvas, camera);

        for (Enemy enemy : level.enemies()) {
            if (!enemy.defeated() && enemy.x() + 90 >= camera && enemy.x() < camera + VIEW_WIDTH + 64) {
                drawEnemy(canvas, enemy, camera);
            }
        }

        Player player = level.player();
        if (player.visible()) {
            if (player.shielded()) {
                drawShieldAura(canvas, player, camera);
            }
            drawPlayer(canvas, player, images.frame(playerFrame), camera, player.facingRight());
        }

        drawVisualEffects(canvas, camera);
        drawFloatingCue(canvas, player, camera);
    }

    private void drawDragonBarrier(Graphics2D canvas, int camera) {
        if (level.dragonDefeated()) {
            return;
        }
        int barrier = CourseLayout.DRAGON_BARRIER_COLUMN * Level.TILE - camera;
        if (barrier > -Level.TILE && barrier < VIEW_WIDTH) {
            drawMagicBarrier(canvas, barrier, new Color(255, 96, 58, 64), CORAL_ALERT, GOLD);
        }
    }

    private void drawMagicBarrier(Graphics2D canvas, int barrierX, Color fill, Color rim, Color rune) {
        int pulse = (int) Math.round(18 * Math.sin(level.tick() / 6.0));
        canvas.setColor(new Color(fill.getRed(), fill.getGreen(), fill.getBlue(), Math.max(25, fill.getAlpha() + pulse)));
        canvas.fillRect(barrierX + 5, 0, Level.TILE - 10, VIEW_HEIGHT);
        canvas.setColor(new Color(255, 242, 206, 55));
        canvas.fillRect(barrierX + 12, 0, 8, VIEW_HEIGHT);
        canvas.setColor(rim);
        canvas.drawLine(barrierX + 5, 0, barrierX + 5, VIEW_HEIGHT);
        canvas.drawLine(barrierX + Level.TILE - 6, 0, barrierX + Level.TILE - 6, VIEW_HEIGHT);
        int drift = (int) ((level.tick() * 2) % 34);
        canvas.setColor(rune);
        for (int y = -34 + drift; y < VIEW_HEIGHT; y += 34) {
            int cx = barrierX + Level.TILE / 2;
            canvas.fillPolygon(new int[] {cx, cx + 5, cx, cx - 5}, new int[] {y - 5, y, y + 5, y}, 4);
        }
    }

    private void drawExitAndPrincess(Graphics2D canvas, int camera) {
        Rect exit = level.exit();
        int px = (int) exit.x() - camera - 13;
        int py = (int) exit.y() - 11;
        if (px + 120 >= 0 && px - 90 <= VIEW_WIDTH) {
            if (level.dragonDefeated()) {
                int pulse = (int) Math.round(4 * Math.sin(level.tick() / 8.0));
                canvas.setColor(new Color(163, 236, 190, 56));
                canvas.fillOval(px - 6 - pulse / 2, py - 4 - pulse / 2, 72 + pulse, 84 + pulse);
            }
            canvas.drawImage(images.portal, px, py, null);
        }

        Rect princess = level.princess();
        int prX = (int) princess.x() - camera;
        int prBottom = (int) princess.bottom();
        if (prX + 64 >= 0 && prX - 64 <= VIEW_WIDTH) {
            boolean free = level.dragonDefeated();
            int frame = free ? (1 + (int) ((level.tick() / 16) % 2)) : 0;
            int bob = free ? (int) Math.round(Math.abs(Math.sin(level.tick() / 9.0)) * -3) : 0;
            canvas.drawImage(images.princessFrame(frame), prX - 2, prBottom - 48 + bob, 36, 48, null);
            if (!free) {
                canvas.drawImage(images.cage, prX - 8, prBottom - 58, 48, 58, null);
            } else {
                drawPlaque(canvas, prX + 16, prBottom - 70, "PRINCESS FLORA");
            }
        }
    }

    /** One method for every enemy: the enemy's own sprite() says what to draw (polymorphism, no type checks). */
    private void drawEnemy(Graphics2D canvas, Enemy enemy, int camera) {
        SpriteSpec look = enemy.sprite();
        int frame = enemy.spriteFrame(level.tick());
        boolean right = enemy.direction() > 0;
        boolean blink = enemy.hurtFlashing() && (level.tick() / 3) % 2 == 0;
        Composite oldComp = canvas.getComposite();
        if (blink) {
            canvas.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.48f));
        }
        if (enemy.chargeRatio() > 0) {
            drawAimLine(canvas, enemy, camera);
        }

        BufferedImage img = images.enemyFrame(look.sheet(), frame);
        int w = look.width();
        int h = look.height();
        int left = (int) Math.round(enemy.x() + enemy.width() / 2.0 - w / 2.0) - camera + look.offsetX();
        int top = look.onGround()
                ? (int) Math.round(enemy.bounds().bottom()) - h
                : (int) Math.round(enemy.y() + enemy.height() / 2.0 - h / 2.0);
        boolean drawFacingRight = switch (look.facing()) {
            case RIGHT -> right;
            case LEFT -> !right;
            case FIXED -> true;
        };
        if (enemy.attacking() && look.trailBack() > 0) {
            drawGhostTrail(canvas, img, left - (right ? look.trailBack() : -look.trailBack()), top, w, h, drawFacingRight);
        } else if (enemy.attacking() && look.trailLag() > 0) {
            drawGhostTrail(canvas, img, left - (int) Math.round(enemy.velocityX() * look.trailLag()),
                    top - (int) Math.round(enemy.velocityY() * look.trailLag()), w, h, drawFacingRight);
        }
        drawFlipped(canvas, img, left, top, w, h, drawFacingRight);

        if (blink) {
            canvas.setComposite(oldComp);
        }

        if (enemy.alerted()) {
            drawAlertBadge(canvas, (int) Math.round(enemy.x() + enemy.width() / 2.0) - camera,
                    (int) Math.round(enemy.y()) - 14);
        }
    }

    /** Dashed aim line shown while an enemy charges a shot. */
    private void drawAimLine(Graphics2D canvas, Enemy sentinel, int camera) {
        double charge = sentinel.chargeRatio();
        int sx = (int) Math.round(sentinel.x() + sentinel.width() / 2.0) - camera;
        int sy = (int) Math.round(sentinel.y() + sentinel.height() / 2.0);
        int dir = sentinel.direction() > 0 ? 1 : -1;
        int endX = sx + dir * 240;
        int alpha = (int) (75 + 150 * charge);
        Stroke oldStroke = canvas.getStroke();
        float[] dash = {6f, 5f};
        canvas.setStroke(new BasicStroke((float) (1.2 + charge * 1.8), BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_MITER, 10f, dash, (float) (level.tick() * 2)));
        canvas.setColor(new Color(255, 138, 92, Math.min(255, alpha)));
        canvas.drawLine(sx + dir * 14, sy, endX, sy);
        canvas.setStroke(oldStroke);
        int r = (int) (6 + 10 * charge);
        canvas.setColor(new Color(255, 224, 150, Math.min(220, alpha)));
        canvas.fillOval(sx - r / 2, sy - r / 2, r, r);
    }

    private void drawAlertBadge(Graphics2D canvas, int cx, int cy) {
        int bob = (int) Math.round(2.2 * Math.sin(level.tick() / 3.0));
        canvas.drawImage(images.alertIcon, cx - 9, cy - 10 + bob, 18, 20, null);
    }

    private static void drawGhostTrail(Graphics2D canvas, BufferedImage img, int left, int top,
                                       int w, int h, boolean right) {
        Composite old = canvas.getComposite();
        canvas.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.36f));
        drawFlipped(canvas, img, left, top, w, h, right);
        canvas.setComposite(old);
    }

    private static void drawFlipped(Graphics2D canvas, BufferedImage img, int left, int top,
                                    int w, int h, boolean right) {
        canvas.drawImage(img, right ? left : left + w, top, right ? w : -w, h, null);
    }

    private boolean isBridgeTile(int column, int row) {
        for (CrumbleBridge bridge : level.bridges()) {
            if (bridge.containsTile(column, row)) {
                return true;
            }
        }
        return false;
    }

    private void drawGravityChamberGlow(Graphics2D canvas, int camera) {
        if (!level.gravityGateActive()) {
            return;
        }
        int start = GravityGate.START - camera;
        int width = GravityGate.END - GravityGate.START;
        if (start + width < 0 || start > VIEW_WIDTH) {
            return;
        }
        canvas.setColor(new Color(142, 236, 198, 22));
        canvas.fillRect(start, 4 * Level.TILE, width, 6 * Level.TILE);
        canvas.setColor(new Color(163, 236, 190, 95));
        for (int i = 0; i < 12; i++) {
            int mx = start + 24 + (i * 97) % Math.max(1, width - 48);
            int my = 10 * Level.TILE - (int) ((level.tick() * 2 + i * 37) % (6 * Level.TILE));
            canvas.fillRect(mx, my, 2, 7);
        }
    }

    private void drawShieldAura(Graphics2D canvas, Player player, int camera) {
        int cx = (int) Math.round(player.x() + player.width() / 2.0) - camera;
        int cy = (int) Math.round(player.y() + player.height() / 2.0);
        int pulse = (int) Math.round(2 * Math.sin(level.tick() / 7.0));
        int rx = 20 + pulse;
        int ry = 23 + pulse;
        canvas.setColor(new Color(141, 231, 191, 46));
        canvas.fillOval(cx - rx, cy - ry, rx * 2, ry * 2);
        Stroke oldStroke = canvas.getStroke();
        canvas.setStroke(new BasicStroke(1.6f));
        canvas.setColor(new Color(163, 236, 190, 190));
        canvas.drawOval(cx - rx, cy - ry, rx * 2, ry * 2);
        canvas.setStroke(oldStroke);
        double angle = level.tick() * 0.11;
        for (int i = 0; i < 2; i++) {
            double a = angle + i * Math.PI;
            int ox = cx + (int) Math.round(Math.cos(a) * rx);
            int oy = cy + (int) Math.round(Math.sin(a) * ry);
            canvas.setColor(BRASS);
            canvas.fillRect(ox - 2, oy - 2, 4, 4);
            canvas.setColor(CREAM);
            canvas.fillRect(ox - 1, oy - 1, 2, 2);
        }
    }

    private void drawCourseObjective(Graphics2D canvas, int camera) {
        CourseGoals.Goal goal = level.objectives().next();
        if (goal == null) {
            return;
        }
        int barrier = goal.barrierColumn() * Level.TILE - camera;
        if (barrier > -Level.TILE && barrier < VIEW_WIDTH) {
            drawMagicBarrier(canvas, barrier, new Color(243, 181, 95, 58), GOLD, CREAM);
        }
        if (goal == CourseGoals.Goal.WINDBRIDGE) {
            int cx = goal.x() + 12 - camera;
            if (cx >= -24 && cx < VIEW_WIDTH + 24) {
                int cy = goal.y() - 18;
                int bob = (int) Math.round(3 * Math.sin(level.tick() / 10.0));
                int glow = 26 + (int) Math.round(4 * Math.sin(level.tick() / 6.0));
                canvas.setColor(new Color(243, 193, 113, 55));
                canvas.fillOval(cx - glow / 2, cy + bob - glow / 2, glow, glow);
                BufferedImage coreSprite = images.coreFrame((int) ((level.tick() / 9) % 4));
                canvas.drawImage(coreSprite, cx - 16, cy + bob - 18, 32, 36, null);
            }
        }
    }

    private void drawFeatures(Graphics2D canvas, int camera) {
        drawHazards(canvas, camera);
        drawSporesAndSwitch(canvas, camera);

        for (SpringPad spring : level.springs()) {
            Rect box = spring.bounds();
            int x = (int) box.x() - camera - 2;
            if (x + 36 >= 0 && x < VIEW_WIDTH) {
                BufferedImage frame = images.springFrame(spring.spriteFrame(level.tick()));
                canvas.drawImage(frame, x, (int) box.bottom() - 32, 36, 32, null);
            }
        }

        for (Pickup pickup : level.pickups()) {
            Rect box = pickup.bounds();
            int x = (int) box.x() - camera;
            if (!pickup.collected() && x + box.width() >= 0 && x < VIEW_WIDTH) {
                int bob = (int) Math.round(2.5 * Math.sin((level.tick() + box.x()) / 10.0));
                if (pickup.kind() != Pickup.Kind.SEED) {
                    canvas.setColor(pickup.kind() == Pickup.Kind.FEATHER
                            ? new Color(124, 201, 255, 55) : new Color(163, 236, 190, 55));
                    canvas.fillOval(x - 4, (int) box.y() + bob - 2, 28, 28);
                }
                canvas.drawImage(images.pickup(pickup.kind()), x - 2, (int) box.y() + bob, 24, 24, null);
            }
        }

        for (Checkpoint marker : level.checkpoints()) {
            int x = marker.x() - camera;
            if (x < -48 || x > VIEW_WIDTH + 16) {
                continue;
            }
            boolean active = marker.number() <= level.checkpointNumber();
            int frameIndex = active ? 1 + (int) ((level.tick() / 10 + marker.number()) % 3) : 0;
            BufferedImage flag = images.flagFrame(frameIndex);
            canvas.drawImage(flag, x - 4, marker.floor() - 64, 48, 64, null);
        }
    }

    private void drawVisualEffects(Graphics2D canvas, int camera) {
        for (VisualEffect effect : level.effects()) {
            int frame = effect.frameAt(level.tick());
            if (frame < 0) {
                continue;
            }
            VisualEffect.Kind kind = effect.kind();
            BufferedImage image = images.effectFrame(kind, frame);
            int drawW = kind.drawWidth;
            int drawH = kind.drawHeight;
            int left = (int) Math.round(effect.x()) - camera - kind.anchorX;
            int top = effect.inverted()
                    ? (int) Math.round(effect.y()) + kind.anchorY
                    : (int) Math.round(effect.y()) - kind.anchorY;
            int dx = effect.facingRight() ? left : left + drawW;
            int dw = effect.facingRight() ? drawW : -drawW;
            int dh = effect.inverted() ? -drawH : drawH;
            canvas.drawImage(image, dx, top, dw, dh, null);
        }
    }

    private void drawSporesAndSwitch(Graphics2D canvas, int camera) {
        int switchX = GravityGate.SWITCH_X - camera;
        if (switchX > -24 && switchX < VIEW_WIDTH + 24) {
            int y = GravityGate.SWITCH_Y;
            BufferedImage sw = level.gravityGateActive() ? images.switchOn : images.switchOff;
            int bob = (int) Math.round(2 * Math.sin(level.tick() / 9.0));
            canvas.drawImage(sw, switchX - 11, y - 15 + bob, 22, 30, null);
        }
        for (SporeField.Spore spore : level.spores()) {
            int x = (int) spore.x() - camera;
            int y = (int) spore.y();
            if (x < -40 || x > VIEW_WIDTH + 40) {
                continue;
            }
            if (spore.fireball()) {
                boolean leftDir = spore.velocityX() <= 0;
                canvas.setColor(new Color(255, 118, 52, 72));
                canvas.fillOval(x - 15, y - 11, 30, 22);
                BufferedImage fb = images.fireballFrame((int) ((level.tick() / 4) % 2));
                drawFlipped(canvas, fb, x - 14, y - 10, 28, 20, leftDir);
            } else if (spore.energyBolt()) {
                boolean right = spore.velocityX() >= 0;
                canvas.setColor(new Color(255, 165, 92, 65));
                canvas.fillOval(x - 16, y - 9, 32, 18);
                drawFlipped(canvas, images.energyBolt, x - 16, y - 7, 32, 14, right);
            } else {
                BufferedImage img = spore.gatePulse() ? images.sporeViolet : images.sporeGreen;
                AffineTransform old = canvas.getTransform();
                canvas.rotate(level.tick() * 0.25, x, y);
                canvas.drawImage(img, x - 8, y - 8, 16, 16, null);
                canvas.setTransform(old);
            }
        }
    }

    private void drawHazards(Graphics2D canvas, int camera) {
        for (CourseLayout.ThornPatch patch : level.thorns()) {
            Rect box = patch.bounds();
            int x = (int) box.x() - camera - 3;
            int y = (int) box.y();
            int span = (int) box.width() + 6;
            if (x + span < 0 || x >= VIEW_WIDTH) {
                continue;
            }
            for (int offset = 0; offset < span; offset += Level.TILE) {
                int tileW = Math.min(Level.TILE, span - offset);
                if (patch.ceiling()) {
                    canvas.drawImage(images.thorns, x + offset, y + 16, tileW, -16, null);
                } else {
                    canvas.drawImage(images.thorns, x + offset, y - 3, tileW, 16, null);
                }
            }
        }
        for (CrumbleBridge bridge : level.bridges()) {
            Rect box = bridge.bounds();
            int x = (int) box.x() - camera;
            int y = (int) box.y();
            if (x + box.width() < 0 || x >= VIEW_WIDTH) {
                continue;
            }
            for (int offset = 0; offset < box.width(); offset += Level.TILE) {
                drawBridgeBrick(canvas, bridge, x + offset, y);
            }
        }
    }

    private void drawBridgeBrick(Graphics2D canvas, CrumbleBridge bridge, int x, int y) {
        int ticks = bridge.ticks();
        if (bridge.solid()) {
            boolean warning = ticks > 0;
            int jitterX = warning ? ((ticks % 4 < 2) ? -1 : 1) : 0;
            int jitterY = warning && ticks > 12 ? ((ticks % 2 == 0) ? 1 : 0) : 0;
            BufferedImage tile = ticks > 8 ? images.bridgeCrack : images.bridgeIntact;
            canvas.drawImage(tile, x + jitterX, y + jitterY, Level.TILE, Level.TILE, null);
            return;
        }
        canvas.setColor(new Color(243, 193, 113, 65));
        canvas.drawRect(x + 2, y + 2, Level.TILE - 5, 10);
        int falling = bridge.fallTicks();
        if (falling < 34) {
            float alpha = Math.max(0f, 1f - falling / 34f);
            Composite old = canvas.getComposite();
            canvas.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            canvas.drawImage(images.bridgeDebris, x - 2, y + falling * 3, 36, 36, null);
            canvas.setComposite(old);
        }
    }

    private void drawFloatingCue(Graphics2D canvas, Player player, int camera) {
        String cue = level.cue();
        if (cue.isEmpty()) {
            return;
        }
        double p = level.cueProgress();
        float alpha = p > 0.68 ? (float) Math.max(0.0, (1.0 - p) / 0.32) : 1.0f;
        int drift = (int) Math.round(p * 20);
        int x = (int) player.x() - camera + player.width() / 2;
        int y = player.y() < 108
                ? (int) Math.round(player.bounds().bottom()) + 18 + drift / 2
                : (int) Math.round(player.y()) - 14 - drift;
        canvas.setFont(BOLD);
        int halfW = canvas.getFontMetrics().stringWidth(cue) / 2;
        x = Math.max(halfW + 10, Math.min(VIEW_WIDTH - halfW - 10, x));
        Composite old = canvas.getComposite();
        canvas.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        canvas.setColor(INK);
        for (int ox = -1; ox <= 1; ox++) {
            for (int oy = -1; oy <= 1; oy++) {
                if (ox != 0 || oy != 0) {
                    centered(canvas, cue, x + ox, y + oy);
                }
            }
        }
        canvas.setColor(cue.contains("CORE") || cue.contains("COMBO") || cue.contains("SPRING") || cue.contains("DRAGON")
                ? GOLD : cue.contains("THORNS") ? CORAL_ALERT : MINT);
        centered(canvas, cue, x, y);
        canvas.setComposite(old);
    }

    private static void drawPlayer(Graphics2D canvas, Player player, BufferedImage sprite, int camera, boolean right) {
        int size = 38;
        int left = (int) Math.round(player.x() + player.width() / 2.0 - size / 2.0) - camera;
        boolean inverted = player.gravityDirection() < 0;
        int anchor = inverted ? (int) Math.round(player.y()) + size
                : (int) Math.round(player.y() + player.height()) - size;
        canvas.drawImage(sprite, right ? left : left + size, anchor,
                right ? size : -size, inverted ? -size : size, null);
    }

    private void drawSign(Graphics2D canvas, int x, int floor, String label) {
        // Authentic pixel-art brass & timber signpost + chamfered Art Nouveau botanical plaque.
        canvas.drawImage(images.signPost, x - 7, floor - 30, 14, 30, null);
        drawPlaque(canvas, x, floor - 41, label);
    }

    private void drawPlaque(Graphics2D canvas, int x, int top, String label) {
        canvas.setFont(SMALL);
        int width = Math.max(54, canvas.getFontMetrics().stringWidth(label) + 22);
        int left = x - width / 2;
        int h = 19;
        int cut = 4;
        java.awt.Polygon plaque = new java.awt.Polygon(
                new int[] {left + cut, left + width - cut, left + width, left + width,
                           left + width - cut, left + cut, left, left},
                new int[] {top, top, top + cut, top + h - cut, top + h, top + h, top + h - cut, top + cut}, 8);
        canvas.setColor(DEEP_TEAL);
        canvas.fillPolygon(plaque);
        canvas.setColor(new Color(158, 106, 48));
        canvas.drawPolygon(plaque);
        canvas.setColor(BRASS);
        canvas.drawLine(left + cut, top + 1, left + width - cut, top + 1);
        canvas.setColor(MINT);
        canvas.fillRect(left + 4, top + h / 2 - 1, 2, 2);
        canvas.fillRect(left + width - 6, top + h / 2 - 1, 2, 2);
        canvas.setColor(CREAM);
        centered(canvas, label, x, top + 13);
    }

    private static void centered(Graphics2D canvas, String text, int x, int baseline) {
        canvas.drawString(text, x - canvas.getFontMetrics().stringWidth(text) / 2, baseline);
    }
}
