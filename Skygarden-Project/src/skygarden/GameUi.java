package skygarden;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.util.List;

final class GameUi {
    static final int WIDTH = 768;
    static final int HEIGHT = 432;

    private static final Color INK = new Color(17, 39, 45);
    private static final Color PLATE = new Color(16, 41, 47, 240);
    private static final Color PLATE_HIGHLIGHT = new Color(34, 72, 76, 230);
    private static final Color LIGHT_PLATE = new Color(56, 98, 96);
    private static final Color GOLD = new Color(243, 193, 113);
    private static final Color BRASS_DARK = new Color(166, 122, 62);
    private static final Color PALE = new Color(255, 239, 204);
    private static final Color MUTED = new Color(188, 214, 202);
    private static final Color MINT = new Color(163, 236, 190);
    private static final Color SKY_BLUE = new Color(124, 209, 255);
    private static final Color CORAL_WARN = new Color(255, 118, 102);

    private static final Font LOGO = new Font("Georgia", Font.BOLD, 57);
    private static final Font HEADING = new Font("Georgia", Font.BOLD, 28);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font LABEL = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font MICRO = new Font("Segoe UI", Font.BOLD, 9);
    private static final Font VALUE = new Font("Segoe UI", Font.BOLD, 18);

    enum Page { TITLE, CUTSCENE, BOSS_INTRO, RUN, PAUSE, CONTROLS, LOST, WON }

    enum Action {
        PLAY("Start run"),
        CONTROLS("How to play"),
        RESUME("Resume run"),
        SOUND("Sound"),
        RESTART("Start over"),
        REPLAY("Play again"),
        TITLE("Title screen"),
        CHECKPOINT("Continue from flag"),
        BACK("Back");

        final String label;
        Action(String label) { this.label = label; }
    }

    record Button(Action action, int x, int y, int width, String shortcut) {
        boolean contains(double col, double row) {
            return col >= x && col < x + width && row >= y && row < y + 34;
        }
    }

    private final GameImages images;

    GameUi(GameImages images) { this.images = images; }

    List<Button> buttons(Page page, Level level) {
        return switch (page) {
            case TITLE -> List.of(
                    new Button(Action.PLAY, 46, 238, 224, "Enter"),
                    new Button(Action.CONTROLS, 46, 282, 224, "F1"));
            case PAUSE -> List.of(
                    new Button(Action.RESUME, 248, 126, 272, "Esc"),
                    new Button(Action.SOUND, 248, 168, 272, "M"),
                    new Button(Action.CONTROLS, 248, 210, 272, "F1"),
                    new Button(Action.RESTART, 248, 252, 272, "R"),
                    new Button(Action.TITLE, 248, 294, 272, ""));
            case CONTROLS -> List.of(
                    new Button(Action.BACK, 279, 326, 210, "Esc"));
            case LOST -> level.checkpointNumber() > 0
                    ? List.of(
                        new Button(Action.CHECKPOINT, 242, 258, 284, "Enter"),
                        new Button(Action.RESTART, 242, 298, 284, "R"),
                        new Button(Action.TITLE, 242, 338, 284, ""))
                    : List.of(
                        new Button(Action.RESTART, 242, 274, 284, "R"),
                        new Button(Action.TITLE, 242, 316, 284, ""));
            case WON -> List.of(
                    new Button(Action.REPLAY, 242, 274, 284, "Enter"),
                    new Button(Action.TITLE, 242, 316, 284, ""));
            case RUN, CUTSCENE, BOSS_INTRO -> List.of();
        };
    }

    void draw(Graphics2D canvas, Page page, Level level, int selected, boolean titleArtwork, boolean muted) {
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        canvas.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (titleArtwork) {
            canvas.drawImage(images.title, 0, 0, WIDTH, HEIGHT, null);
        } else {
            drawHud(canvas, level, page, muted);
        }
        switch (page) {
            case TITLE -> drawTitle(canvas, muted);
            case PAUSE -> drawPause(canvas);
            case CONTROLS -> drawControls(canvas);
            case WON, LOST -> drawResult(canvas, page, level);
            case RUN, CUTSCENE, BOSS_INTRO -> { }
        }
        List<Button> actions = buttons(page, level);
        for (int index = 0; index < actions.size(); index++) {
            drawButton(canvas, actions.get(index), index == selected, muted);
        }
    }

    void drawCutsceneOverlay(Graphics2D canvas, int beat, int tick, int totalTicks) {
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        canvas.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Top cinematic letterbox bar + progress indicator.
        canvas.setColor(new Color(12, 28, 33, 238));
        canvas.fillRect(0, 0, WIDTH, 34);
        canvas.setColor(GOLD);
        canvas.drawLine(0, 34, WIDTH, 34);
        canvas.setFont(MICRO);
        canvas.setColor(MUTED);
        canvas.drawString("PROLOGUE   •   CLOUDROOT RUN", 20, 21);
        canvas.setColor(PALE);
        right(canvas, "Space: Next   •   Esc: Skip", WIDTH - 20, 21);

        // Bottom letterbox backdrop + ornate Art Nouveau dialogue frame.
        canvas.setColor(new Color(12, 28, 33, 238));
        canvas.fillRect(0, 310, WIDTH, HEIGHT - 310);
        canvas.setColor(GOLD);
        canvas.drawLine(0, 310, WIDTH, 310);

        ornatePlate(canvas, 56, 326, WIDTH - 112, 76, 10, GOLD);
        String speaker = beat == 1 ? "VOLCANIC SUMMIT" : "ELDER KEEPER";
        String line = switch (beat) {
            case 0 -> "\"Little gardener! The Emberroot Fire Dragon has invaded the Skygarden!\"";
            case 1 -> "\"It locked Princess Flora in a crystal cage behind 3 mighty bosses!\"";
            default -> "\"Please — defeat the 3 bosses, slay the Dragon, and save Princess Flora!\"";
        };

        int beatLocal = tick - beat * 200;
        int reveal = Math.min(line.length(), beatLocal * 2);

        canvas.setFont(LABEL);
        canvas.setColor(beat == 1 ? CORAL_WARN : GOLD);
        canvas.drawString(speaker, 82, 349);
        canvas.setFont(BODY.deriveFont(Font.BOLD, 15f));
        canvas.setColor(PALE);
        canvas.drawString(line.substring(0, reveal), 82, 378);

        int barW = (int) Math.round((double) tick / totalTicks * WIDTH);
        canvas.setColor(GOLD);
        canvas.fillRect(0, HEIGHT - 4, barW, 4);
    }

    /**
     * Japanese Anime / Mega Man-style 2-second Boss Intro Cut-In banner with diagonal
     * speed-lines, zoomed boss portrait, epithet, battle taunt, and HP preview.
     */
    void drawBossIntroCutIn(Graphics2D canvas, BossEnemy boss, int introTick, int totalTicks) {
        canvas.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        canvas.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        double enter = Math.min(1.0, introTick / 12.0);
        double exit = introTick > totalTicks - 14 ? Math.max(0.0, (totalTicks - introTick) / 14.0) : 1.0;
        double ease = Math.min(enter, exit);

        // Dark dramatic scrim behind cut-in.
        canvas.setColor(new Color(10, 20, 26, (int) (155 * ease)));
        canvas.fillRect(0, 0, WIDTH, HEIGHT);

        // Sliding cinematic letterbox bars top & bottom.
        int barH = (int) Math.round(38 * ease);
        canvas.setColor(new Color(14, 24, 30, 245));
        canvas.fillRect(0, 0, WIDTH, barH);
        canvas.fillRect(0, HEIGHT - barH, WIDTH, barH);
        if (barH >= 24) {
            canvas.setColor(CORAL_WARN);
            canvas.drawLine(0, barH, WIDTH, barH);
            canvas.drawLine(0, HEIGHT - barH, WIDTH, HEIGHT - barH);
            canvas.setFont(LABEL);
            canvas.drawString("WARNING  •  BOSS ENCOUNTER", 20, barH - 13);
            canvas.setColor(MUTED);
            right(canvas, "Space: Fight!", WIDTH - 20, barH - 13);
        }

        // Theme color per Boss biome!
        Color bandColor = boss instanceof EmberDragonBoss
                ? new Color(116, 26, 44, 238)
                : boss instanceof SolarValkyrieBoss
                    ? new Color(104, 58, 26, 238)
                    : new Color(22, 68, 58, 238);
        Color accent = boss instanceof EmberDragonBoss ? CORAL_WARN : GOLD;

        // Slanted anime Cut-In diagonal banner slicing across screen center!
        int bandH = (int) Math.round(146 * ease);
        int cy = HEIGHT / 2;
        int topY = cy - bandH / 2;
        int botY = cy + bandH / 2;
        Polygon slash = new Polygon(
                new int[] {0, WIDTH, WIDTH, 0},
                new int[] {topY + 14, topY - 14, botY - 14, botY + 14}, 4);
        canvas.setColor(bandColor);
        canvas.fillPolygon(slash);

        // Animated anime speed-lines streaming horizontally across the banner!
        canvas.setColor(new Color(255, 239, 204, (int) (55 * ease)));
        for (int i = 0; i < 14; i++) {
            int ly = topY + 10 + (i * 11) % Math.max(12, bandH - 16);
            int lx = WIDTH - ((introTick * (14 + (i % 4) * 5) + i * 97) % (WIDTH + 220));
            int lw = 80 + (i % 3) * 55;
            canvas.fillRect(lx, ly, lw, i % 3 == 0 ? 3 : 2);
        }

        // Crisp double gold border lines framing the slanted slash.
        canvas.setColor(accent);
        canvas.drawLine(0, topY + 14, WIDTH, topY - 14);
        canvas.drawLine(0, botY + 14, WIDTH, botY - 14);
        canvas.setColor(PALE);
        canvas.drawLine(0, topY + 17, WIDTH, topY - 11);
        canvas.drawLine(0, botY + 11, WIDTH, botY - 17);

        // Zoomed crisp pixel-art Boss Portrait sliding in from the left!
        int slideX = (int) Math.round((1.0 - ease) * -140);
        canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        if (boss instanceof EmberDragonBoss) {
            int pw = 160, ph = 132;
            canvas.drawImage(images.dragonFrame((introTick / 10) % 2 == 0 ? 2 : 0),
                    72 + slideX + pw, cy - ph / 2, -pw, ph, null);
        } else if (boss instanceof SolarValkyrieBoss) {
            int pw = 144, ph = 120;
            canvas.drawImage(images.valkyrieBossFrame((introTick / 16) % 2),
                    78 + slideX, cy - ph / 2, pw, ph, null);
        } else {
            int pw = 136, ph = 112;
            canvas.drawImage(images.stagBossFrame(0),
                    84 + slideX, cy - ph / 2, pw, ph, null);
        }

        // Boss Epithet, Bold Anime Title, Taunt Line, and HP Hit Badges sliding in from right!
        int textX = 278 - slideX;
        canvas.setFont(LABEL);
        canvas.setColor(accent);
        canvas.drawString(boss.epithet(), textX, cy - 34);

        canvas.setFont(HEADING.deriveFont(33f));
        canvas.setColor(INK);
        canvas.drawString(boss.title(), textX + 2, cy + 4);
        canvas.setColor(PALE);
        canvas.drawString(boss.title(), textX, cy + 2);

        canvas.setFont(BODY.deriveFont(Font.ITALIC, 14f));
        canvas.setColor(MUTED);
        canvas.drawString(boss.taunt(), textX, cy + 28);

        // Boss HP Hit preview pips.
        canvas.setFont(MICRO);
        canvas.setColor(GOLD);
        canvas.drawString("STOMP TO DEFEAT  •  " + boss.maxHp() + " HITS", textX, cy + 49);
        for (int i = 0; i < boss.maxHp(); i++) {
            int gx = textX + 148 + i * 24;
            canvas.setColor(INK);
            diamond(canvas, gx, cy + 45, 7);
            canvas.setColor(accent);
            diamond(canvas, gx, cy + 45, 5);
            canvas.setColor(PALE);
            diamond(canvas, gx, cy + 45, 2);
        }
    }

    private void drawTitle(Graphics2D canvas, boolean muted) {
        canvas.setPaint(new GradientPaint(0, 0, new Color(15, 35, 40, 148),
                405, 0, new Color(15, 35, 40, 0)));
        canvas.fillRect(0, 0, 405, HEIGHT);
        canvas.setColor(new Color(10, 24, 28, 180));
        canvas.setFont(LOGO);
        canvas.drawString("Skygarden", 45, 174);
        canvas.setColor(PALE);
        canvas.drawString("Skygarden", 43, 172);
        canvas.setColor(GOLD);
        canvas.drawLine(46, 190, 128, 190);
        diamond(canvas, 134, 190, 3);
        canvas.setFont(BODY.deriveFont(15.5f));
        canvas.setColor(PALE);
        canvas.drawString("Rescue Princess Flora from the Fire Dragon", 46, 214);
        canvas.setFont(LABEL);
        String hint = "A D / Arrows  Move     Space  Jump     M  " + (muted ? "Muted" : "Sound");
        canvas.setColor(new Color(10, 24, 28, 215));
        canvas.drawString(hint, 47, 370);
        canvas.setColor(PALE);
        canvas.drawString(hint, 46, 369);
    }

    private void drawHud(Graphics2D canvas, Level level, Page page, boolean muted) {
        canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        int health = level.player().health();
        boolean lowHealth = health == 1 && page == Page.RUN;
        Color heartRim = lowHealth && (level.tick() / 12) % 2 == 0 ? CORAL_WARN : BRASS_DARK;
        ornatePlate(canvas, 16, 12, 108, 38, 7, heartRim);
        for (int index = 0; index < Player.MAX_HEALTH; index++) {
            int hx = 28 + 29 * index;
            int hy = 20;
            boolean filled = index < health;
            int size = (lowHealth && index == 0)
                    ? 22 + (int) Math.round(2.5 * Math.abs(Math.sin(level.tick() / 6.0)))
                    : 22;
            int offset = (22 - size) / 2;
            canvas.drawImage(filled ? images.heartFull : images.heartEmpty,
                    hx + offset, hy + offset, size, size, null);
        }

        ornatePlate(canvas, 130, 12, 148, 38, 7, BRASS_DARK);
        canvas.drawImage(images.pickup(Pickup.Kind.SEED), 138, 21, 18, 18, null);
        canvas.setFont(MICRO);
        canvas.setColor(MUTED);
        canvas.drawString("SEEDS", 159, 24);
        canvas.drawString("SCORE", 209, 24);
        canvas.setFont(LABEL);
        canvas.setColor(PALE);
        canvas.drawString(Integer.toString(level.seeds()), 160, 39);
        canvas.setColor(LIGHT_PLATE);
        canvas.drawLine(199, 19, 199, 43);
        canvas.setColor(GOLD);
        canvas.drawString(Integer.toString(level.score()), 210, 39);

        drawObjectiveAndProgress(canvas, level, page == Page.RUN);

        if (page == Page.RUN) {
            int x = 16;
            if (level.player().featherSeconds() > 0) {
                featherBadge(canvas, x, 56, level.player().featherSeconds(),
                        level.player().featherRatio(), level.tick());
                x += 148;
            }
            if (level.player().shielded()) {
                badge(canvas, x, 56, 86, Pickup.Kind.SHIELD, "Shield", MINT);
                x += 92;
            }
            if (level.stompCombo() >= 2) {
                ornatePlate(canvas, x, 56, 88, 28, 6, GOLD);
                canvas.setFont(LABEL);
                canvas.setColor(GOLD);
                centered(canvas, "COMBO x" + level.stompCombo(), x + 44, 74);
            }

            BossEnemy activeBoss = level.activeBoss();
            if (activeBoss != null) {
                drawBossHealthBar(canvas, activeBoss, level.tick());
            } else if (level.tick() < 420) {
                ornatePlate(canvas, 16, 394, 392, 24, 5, BRASS_DARK);
                canvas.setColor(MUTED);
                canvas.setFont(LABEL);
                canvas.drawString("A D / Arrows  Move   Space  Jump   M  " + (muted ? "Muted" : "Audio") + "   Esc  Pause", 28, 410);
            } else if (muted) {
                ornatePlate(canvas, 676, 396, 76, 22, 5, BRASS_DARK);
                canvas.setColor(MUTED);
                canvas.setFont(LABEL);
                centered(canvas, "M: Muted", 714, 411);
            }
        }
    }

    private void drawBossHealthBar(Graphics2D canvas, BossEnemy boss, long tick) {
        int w = 340;
        int x = (WIDTH - w) / 2;
        int y = 382;
        Color rim = boss.enraged() && (tick / 8) % 2 == 0 ? CORAL_WARN : GOLD;
        ornatePlate(canvas, x, y, w, 38, 8, rim);
        canvas.setFont(LABEL);
        canvas.setColor(boss.enraged() ? CORAL_WARN : GOLD);
        String title = boss.title() + (boss.enraged() ? "  •  ENRAGED!" : "");
        centered(canvas, title, WIDTH / 2, y + 16);

        // Segmented Boss HP Bar (clearly shows 2 or 3 stomp hits needed!)
        int totalW = 240;
        int segGap = 6;
        int segW = (totalW - segGap * (boss.maxHp() - 1)) / boss.maxHp();
        int startX = (WIDTH - totalW) / 2;
        int barY = y + 23;
        for (int i = 0; i < boss.maxHp(); i++) {
            int sx = startX + i * (segW + segGap);
            canvas.setColor(new Color(34, 56, 62));
            canvas.fillRoundRect(sx, barY, segW, 8, 4, 4);
            if (i < boss.hp()) {
                canvas.setColor(boss.enraged() ? CORAL_WARN : GOLD);
                canvas.fillRoundRect(sx + 1, barY + 1, segW - 2, 6, 3, 3);
                canvas.setColor(PALE);
                canvas.fillRect(sx + 3, barY + 2, segW - 6, 2);
            }
        }
    }

    private void drawObjectiveAndProgress(Graphics2D canvas, Level level, boolean showTrack) {
        CourseGoals goals = level.objectives();
        ornatePlate(canvas, 424, 12, 328, 38, 7, BRASS_DARK);
        canvas.setFont(BODY.deriveFont(Font.BOLD, 13f));
        canvas.setColor(PALE);
        canvas.drawString(goals.hint(level.player().x(), level.dragonDefeated()), 438, 35);
        canvas.setColor(LIGHT_PLATE);
        canvas.drawLine(650, 19, 650, 43);
        for (int index = 0; index < goals.total(); index++) {
            int cx = 661 + index * 27;
            canvas.drawImage(index < goals.cores() ? images.coreIconFull : images.coreIconEmpty,
                    cx, 20, 22, 22, null);
        }
        if (!showTrack) {
            return;
        }

        int trackX = 434;
        int trackY = 58;
        int trackW = 308;
        canvas.setColor(new Color(16, 41, 47, 195));
        canvas.fillRoundRect(trackX - 6, trackY - 5, trackW + 12, 11, 5, 5);
        canvas.setColor(new Color(62, 102, 98));
        canvas.fillRect(trackX, trackY, trackW, 2);
        int fillW = (int) Math.round(trackW * level.progress());
        canvas.setColor(GOLD);
        canvas.fillRect(trackX, trackY, fillW, 2);

        for (Checkpoint cp : level.checkpoints()) {
            int mx = trackX + (int) Math.round(trackW * level.progressAt(cp.x()));
            boolean reached = cp.number() <= level.checkpointNumber();
            canvas.setColor(reached ? MINT : LIGHT_PLATE);
            diamond(canvas, mx, trackY + 1, 3);
        }
        canvas.setColor(level.dragonDefeated() ? MINT : CORAL_WARN);
        diamond(canvas, trackX + trackW, trackY + 1, 4);
        int px = trackX + fillW;
        canvas.setColor(INK);
        canvas.fillOval(px - 4, trackY - 3, 8, 8);
        canvas.setColor(PALE);
        canvas.fillOval(px - 3, trackY - 2, 6, 6);
    }

    private void featherBadge(Graphics2D canvas, int x, int y, int seconds, double ratio, long tick) {
        boolean urgent = seconds <= 3;
        Color rim = urgent && (tick / 8) % 2 == 0 ? CORAL_WARN : BRASS_DARK;
        ornatePlate(canvas, x, y, 142, 30, 6, rim);
        canvas.drawImage(images.pickup(Pickup.Kind.FEATHER), x + 7, y + 5, 18, 18, null);
        canvas.setColor(urgent ? CORAL_WARN : SKY_BLUE);
        canvas.setFont(LABEL);
        canvas.drawString("Air jump " + seconds + "s", x + 29, y + 17);
        int barX = x + 29;
        int barY = y + 22;
        int barW = 102;
        canvas.setColor(new Color(34, 62, 68));
        canvas.fillRect(barX, barY, barW, 3);
        canvas.setColor(urgent ? CORAL_WARN : SKY_BLUE);
        canvas.fillRect(barX, barY, (int) Math.round(barW * ratio), 3);
    }

    private void badge(Graphics2D canvas, int x, int y, int width, Pickup.Kind kind, String label, Color accent) {
        ornatePlate(canvas, x, y, width, 28, 6, BRASS_DARK);
        canvas.drawImage(images.pickup(kind), x + 7, y + 5, 18, 18, null);
        canvas.setColor(accent);
        canvas.setFont(LABEL);
        canvas.drawString(label, x + 29, y + 18);
    }

    private void drawPause(Graphics2D canvas) {
        scrim(canvas);
        panel(canvas, 215, 68, 338, 286);
        canvas.setFont(HEADING);
        canvas.setColor(PALE);
        centered(canvas, "Run paused", 384, 110);
    }

    private void drawControls(Graphics2D canvas) {
        scrim(canvas);
        panel(canvas, 132, 60, 504, 318);
        canvas.setFont(HEADING);
        canvas.setColor(PALE);
        canvas.drawString("How to play", 162, 102);
        controlRow(canvas, 120, "Goal", "Defeat 3 bosses & rescue Princess Flora");
        controlRow(canvas, 152, "A / D  or  Arrows", "Move across islands & dodge fireballs");
        controlRow(canvas, 184, "Space (tap / hold)", "Jump low or high, or feather air-jump");
        controlRow(canvas, 216, "Land from above", "Stomp enemies & bosses 2–3 times!");
        controlRow(canvas, 248, "Enter", "Continue from your latest flag");
        controlRow(canvas, 280, "Esc / R / M", "Pause / start over / mute music & SFX");
    }

    private static void controlRow(Graphics2D canvas, int y, String keys, String description) {
        canvas.setFont(LABEL);
        canvas.setColor(GOLD);
        canvas.drawString(keys, 162, y + 14);
        canvas.setFont(BODY);
        canvas.setColor(PALE);
        canvas.drawString(description, 326, y + 14);
        canvas.setColor(LIGHT_PLATE);
        canvas.drawLine(162, y + 22, 606, y + 22);
    }

    private void drawResult(Graphics2D canvas, Page page, Level level) {
        scrim(canvas);
        panel(canvas, 196, 56, 376, 334);
        boolean won = page == Page.WON;
        canvas.setFont(won ? HEADING.deriveFont(25f) : HEADING);
        canvas.setColor(won ? MINT : PALE);
        centered(canvas, won ? "Princess Flora Rescued!" : "Run ended", 384, 98);

        if (won) {
            String rank = level.rank();
            ornatePlate(canvas, 224, 114, 104, 34, 7, GOLD);
            canvas.setFont(LABEL);
            canvas.setColor(GOLD);
            centered(canvas, "RANK  " + rank, 276, 135);
            drawResultCores(canvas, 350, 119, level.objectives().cores(), level.objectives().total());
            canvas.drawImage(images.princessFrame(2), 458, 104, 36, 48, null);
        } else {
            canvas.setFont(BODY);
            canvas.setColor(MUTED);
            String detail = level.loss() == Level.Loss.FALL
                    ? "You fell below the islands." : "You ran out of hearts.";
            centered(canvas, detail, 384, 122);
            drawResultCores(canvas, 343, 134, level.objectives().cores(), level.objectives().total());
        }

        canvas.setColor(LIGHT_PLATE);
        canvas.drawLine(224, 174, 544, 174);
        canvas.drawLine(224, 234, 544, 234);
        stat(canvas, 260, "Time", elapsed(level));
        stat(canvas, 342, "Seeds", level.seeds() + "/" + level.totalSeeds());
        stat(canvas, 424, "Stomps", Integer.toString(level.stomps()));
        stat(canvas, 506, "Score", Integer.toString(level.score()));
    }

    private void drawResultCores(Graphics2D canvas, int x, int y, int collected, int total) {
        canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (int i = 0; i < total; i++) {
            canvas.drawImage(i < collected ? images.coreIconFull : images.coreIconEmpty,
                    x + i * 30, y, 24, 24, null);
        }
    }

    private static void stat(Graphics2D canvas, int x, String label, String value) {
        canvas.setColor(MUTED);
        canvas.setFont(LABEL);
        centered(canvas, label, x, 195);
        canvas.setColor(PALE);
        canvas.setFont(VALUE);
        centered(canvas, value, x, 220);
    }

    private static void drawButton(Graphics2D canvas, Button button, boolean selected, boolean muted) {
        int x = button.x();
        int y = button.y();
        int w = button.width();
        Polygon shape = cutShape(x, y, w, 34, 8);
        canvas.setColor(selected ? GOLD : PLATE);
        canvas.fillPolygon(shape);
        canvas.setColor(selected ? PALE : BRASS_DARK);
        canvas.drawPolygon(shape);
        if (selected) {
            diamond(canvas, x + 7, y + 17, 3);
        } else {
            canvas.setColor(PLATE_HIGHLIGHT);
            canvas.drawLine(x + 9, y + 2, x + w - 9, y + 2);
        }
        String label = button.action() == Action.SOUND
                ? "Sound: " + (muted ? "OFF" : "ON")
                : button.action().label;
        canvas.setFont(BODY.deriveFont(Font.BOLD));
        canvas.setColor(selected ? INK : PALE);
        canvas.drawString(label, x + (selected ? 18 : 15), y + 22);
        if (!button.shortcut().isEmpty()) {
            keyHint(canvas, button.shortcut(), x + w - 10, y + 23, selected);
        }
    }

    private static void keyHint(Graphics2D canvas, String hint, int edge, int baseline, boolean selected) {
        canvas.setFont(LABEL);
        int text = canvas.getFontMetrics().stringWidth(hint);
        canvas.setColor(selected ? INK : MUTED);
        canvas.drawRoundRect(edge - text - 12, baseline - 15, text + 12, 18, 5, 5);
        canvas.drawString(hint, edge - text - 6, baseline - 2);
    }

    private void panel(Graphics2D canvas, int x, int y, int width, int height) {
        ornatePlate(canvas, x, y, width, height, 12, BRASS_DARK);
        canvas.setColor(GOLD);
        canvas.drawLine(x + 16, y + 3, x + width - 16, y + 3);
        canvas.drawLine(x + 16, y + height - 4, x + width - 16, y + height - 4);
        diamond(canvas, x + width / 2, y + 3, 5);
        diamond(canvas, x + width / 2, y + height - 4, 4);
        drawCornerFiligree(canvas, x, y, width, height);
    }

    private void ornatePlate(Graphics2D canvas, int x, int y, int w, int h, int cut, Color border) {
        Polygon outer = cutShape(x, y, w, h, cut);
        canvas.setColor(PLATE);
        canvas.fillPolygon(outer);
        canvas.setColor(border);
        canvas.drawPolygon(outer);
        canvas.setColor(border == CORAL_WARN ? CORAL_WARN : GOLD);
        canvas.drawLine(x + cut, y + 1, x + w - cut, y + 1);
        if (w >= 100 && h >= 34 && border != CORAL_WARN) {
            drawCornerFiligree(canvas, x, y, w, h);
        }
    }

    /** Stamps pixel-art antique brass & emerald leaf filigree onto all 4 corners of HUD plates & modals. */
    private void drawCornerFiligree(Graphics2D canvas, int x, int y, int w, int h) {
        canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        int s = 13;
        // Top-left
        canvas.drawImage(images.uiCorner, x + 1, y + 1, s, s, null);
        // Top-right (mirrored horizontally)
        canvas.drawImage(images.uiCorner, x + w - 1, y + 1, -s, s, null);
        // Bottom-left (mirrored vertically)
        canvas.drawImage(images.uiCorner, x + 1, y + h - 1, s, -s, null);
        // Bottom-right (mirrored both)
        canvas.drawImage(images.uiCorner, x + w - 1, y + h - 1, -s, -s, null);
    }

    private static Polygon cutShape(int x, int y, int w, int h, int cut) {
        return new Polygon(
                new int[] {x + cut, x + w - cut, x + w, x + w, x + w - cut, x + cut, x, x},
                new int[] {y, y, y + cut, y + h - cut, y + h, y + h, y + h - cut, y + cut}, 8);
    }

    private static void diamond(Graphics2D canvas, int x, int y, int size) {
        canvas.fillPolygon(new int[] {x, x + size, x, x - size},
                new int[] {y - size, y, y + size, y}, 4);
    }

    private static void scrim(Graphics2D canvas) {
        canvas.setColor(new Color(11, 28, 32, 174));
        canvas.fillRect(0, 0, WIDTH, HEIGHT);
    }

    private static String elapsed(Level level) {
        long seconds = level.tick() / 60;
        return (seconds / 60) + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }

    private static void centered(Graphics2D canvas, String text, int x, int baseline) {
        canvas.drawString(text, x - canvas.getFontMetrics().stringWidth(text) / 2, baseline);
    }

    private static void right(Graphics2D canvas, String text, int x, int baseline) {
        canvas.drawString(text, x - canvas.getFontMetrics().stringWidth(text), baseline);
    }
}
