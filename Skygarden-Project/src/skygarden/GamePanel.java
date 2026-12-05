package skygarden;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;
import skygarden.GameUi.Action;
import skygarden.GameUi.Button;
import skygarden.GameUi.Page;

// Swing panels are Serializable, but this game never serializes its window, so the [serial] lint does not apply.
@SuppressWarnings("serial")
final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int VIEW_WIDTH = GameUi.WIDTH;
    private static final int VIEW_HEIGHT = GameUi.HEIGHT;
    private static final long STEP_NANOS = 1_000_000_000L / 60;
    static final int CUTSCENE_DURATION_TICKS = 600; // ~10 seconds at 60 FPS
    static final int BOSS_INTRO_TICKS = 125;        // ~2.1 seconds Anime Cut-In

    private static final Color INK = new Color(29, 28, 42);

    private final GameImages images = new GameImages();
    private final GameUi ui = new GameUi(images);
    private final SceneRenderer scenes = new SceneRenderer(images, ui);
    private final SoundEngine sound = new SoundEngine();
    private final Set<Integer> keys = new HashSet<>();
    private final Timer timer = new Timer(8, event -> pulse());
    private Level level = new Level();
    private SpriteAnimator animator = new SpriteAnimator();
    private Page page = Page.TITLE;
    private Page controlsFrom = Page.TITLE;
    private int selection;
    private int playerFrame;
    private int cutsceneTick;
    private BossEnemy introBoss;
    private int bossIntroTick;
    private long lastTime;
    private long accumulated;
    private boolean jumpQueued;
    private boolean windowFocused;

    GamePanel() {
        setPreferredSize(new Dimension(960, 540));
        setBackground(INK);
        for (int key : new int[] {KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_A,
                KeyEvent.VK_D, KeyEvent.VK_SPACE, KeyEvent.VK_R, KeyEvent.VK_ENTER,
                KeyEvent.VK_ESCAPE, KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_F1, KeyEvent.VK_M}) {
            bind(key, false);
            bind(key, true);
        }
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                int hit = buttonAt(event);
                setCursor(Cursor.getPredefinedCursor(hit < 0 ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
                if (hit >= 0 && hit != selection) {
                    selection = hit;
                    sound.play(SoundEngine.Sfx.UI_MOVE);
                    repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent event) {
                if (page == Page.BOSS_INTRO && event.getButton() == MouseEvent.BUTTON1) {
                    introBoss = null;
                    show(Page.RUN);
                    return;
                }
                if (page == Page.CUTSCENE && event.getButton() == MouseEvent.BUTTON1) {
                    advanceCutsceneBeat();
                    return;
                }
                int hit = buttonAt(event);
                if (event.getButton() == MouseEvent.BUTTON1 && hit >= 0) {
                    sound.play(SoundEngine.Sfx.UI_SELECT);
                    perform(ui.buttons(page, level).get(hit).action());
                }
            }
        };
        addMouseMotionListener(mouse);
        addMouseListener(mouse);
    }

    private void bind(int code, boolean release) {
        String action = code + (release ? "-released" : "-pressed");
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(code, 0, release), action);
        getActionMap().put(action, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                if (release) {
                    keys.remove(code);
                } else if (keys.add(code)) {
                    handleKey(code);
                }
            }
        });
    }

    private void handleKey(int code) {
        if (code == KeyEvent.VK_M) {
            sound.toggleMute();
            repaint();
            return;
        }
        if (page == Page.BOSS_INTRO) {
            if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ENTER || code == KeyEvent.VK_ESCAPE) {
                sound.play(SoundEngine.Sfx.UI_SELECT);
                introBoss = null;
                show(Page.RUN);
            }
            return;
        }
        if (page == Page.CUTSCENE) {
            if (code == KeyEvent.VK_ESCAPE) {
                sound.play(SoundEngine.Sfx.UI_SELECT);
                show(Page.RUN);
            } else if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_ENTER) {
                advanceCutsceneBeat();
            }
            return;
        }
        if (code == KeyEvent.VK_ESCAPE) {
            switch (page) {
                case RUN -> show(Page.PAUSE);
                case PAUSE -> show(Page.RUN);
                case CONTROLS -> show(controlsFrom);
                case LOST, WON -> show(Page.TITLE);
                case TITLE, CUTSCENE, BOSS_INTRO -> { }
            }
            return;
        }
        if (code == KeyEvent.VK_F1 && (page == Page.TITLE || page == Page.PAUSE || page == Page.RUN)) {
            if (page == Page.RUN) {
                show(Page.PAUSE);
            }
            perform(Action.CONTROLS);
            return;
        }
        if (code == KeyEvent.VK_R && (page == Page.RUN || page == Page.PAUSE
                || page == Page.LOST || page == Page.WON)) {
            restartImmediate();
            return;
        }
        if (page == Page.RUN) {
            if (code == KeyEvent.VK_SPACE) {
                jumpQueued = true;
            }
            return;
        }

        List<Button> buttons = ui.buttons(page, level);
        switch (code) {
            case KeyEvent.VK_UP, KeyEvent.VK_DOWN -> {
                selection = Math.floorMod(selection + (code == KeyEvent.VK_UP ? -1 : 1), buttons.size());
                sound.play(SoundEngine.Sfx.UI_MOVE);
                repaint();
            }
            case KeyEvent.VK_ENTER, KeyEvent.VK_SPACE -> {
                sound.play(SoundEngine.Sfx.UI_SELECT);
                perform(buttons.get(selection).action());
            }
            default -> { }
        }
    }

    private void advanceCutsceneBeat() {
        sound.play(SoundEngine.Sfx.UI_MOVE);
        if (cutsceneTick < 200) {
            cutsceneTick = 200;
            sound.play(SoundEngine.Sfx.ALERT);
        } else if (cutsceneTick < 400) {
            cutsceneTick = 400;
            sound.play(SoundEngine.Sfx.JUMP);
        } else {
            show(Page.RUN);
        }
        repaint();
    }

    private int buttonAt(MouseEvent event) {
        double scale = scale();
        if (scale <= 0) {
            return -1;
        }
        double x = (event.getX() - offsetX(scale)) / scale;
        double y = (event.getY() - offsetY(scale)) / scale;
        List<Button> buttons = ui.buttons(page, level);
        for (int index = 0; index < buttons.size(); index++) {
            if (buttons.get(index).contains(x, y)) {
                return index;
            }
        }
        return -1;
    }

    private void perform(Action action) {
        switch (action) {
            case PLAY -> startWithCutscene();
            case RESTART, REPLAY -> restartImmediate();
            case TITLE -> show(Page.TITLE);
            case CONTROLS -> {
                controlsFrom = page;
                show(Page.CONTROLS);
            }
            case BACK -> show(controlsFrom);
            case RESUME -> show(Page.RUN);
            case SOUND -> {
                sound.toggleMute();
                repaint();
            }
            case CHECKPOINT -> {
                if (level.continueFromCheckpoint()) {
                    resetAnimation();
                    show(Page.RUN);
                }
            }
        }
    }

    void pause() {
        windowFocused = false;
        timer.stop();
        keys.clear();
        jumpQueued = false;
        sound.setMusicActive(false, false);
        if (page == Page.RUN) {
            show(Page.PAUSE);
        }
    }

    void resume() {
        windowFocused = true;
        if (page == Page.RUN || page == Page.CUTSCENE || page == Page.BOSS_INTRO) {
            startClock();
            sound.setMusicActive(true, page != Page.RUN);
        }
    }

    private void startClock() {
        accumulated = 0;
        lastTime = System.nanoTime();
        timer.start();
    }

    private void startWithCutscene() {
        level = new Level();
        resetAnimation();
        cutsceneTick = 0;
        sound.play(SoundEngine.Sfx.ALERT);
        show(Page.CUTSCENE);
    }

    private void restartImmediate() {
        level = new Level();
        resetAnimation();
        show(Page.RUN);
    }

    private void show(Page next) {
        page = next;
        selection = 0;
        jumpQueued = false;
        setCursor(Cursor.getDefaultCursor());
        if ((page == Page.RUN || page == Page.CUTSCENE || page == Page.BOSS_INTRO) && windowFocused) {
            startClock();
            sound.setMusicActive(true, page != Page.RUN);
        } else {
            timer.stop();
            boolean ducked = page == Page.PAUSE || (page == Page.CONTROLS && controlsFrom == Page.PAUSE);
            sound.setMusicActive(ducked && windowFocused, true);
        }
        repaint();
    }

    private void resetAnimation() {
        animator = new SpriteAnimator();
        playerFrame = 0;
        jumpQueued = false;
        repaint();
    }

    private void pulse() {
        if (page != Page.RUN && page != Page.CUTSCENE && page != Page.BOSS_INTRO) {
            return;
        }
        long now = System.nanoTime();
        accumulated += Math.min(now - lastTime, 5 * STEP_NANOS);
        lastTime = now;

        boolean updated = false;
        while (accumulated >= STEP_NANOS) {
            if (page == Page.BOSS_INTRO) {
                bossIntroTick++;
                updated = true;
                if (bossIntroTick >= BOSS_INTRO_TICKS) {
                    introBoss = null;
                    show(Page.RUN);
                    return;
                }
                accumulated -= STEP_NANOS;
                continue;
            }
            if (page == Page.CUTSCENE) {
                cutsceneTick++;
                if (cutsceneTick == 200) {
                    sound.play(SoundEngine.Sfx.BEAM);
                } else if (cutsceneTick == 430) {
                    sound.play(SoundEngine.Sfx.JUMP);
                } else if (cutsceneTick == 472) {
                    sound.play(SoundEngine.Sfx.LAND);
                }
                updated = true;
                if (cutsceneTick >= CUTSCENE_DURATION_TICKS) {
                    show(Page.RUN);
                    return;
                }
                accumulated -= STEP_NANOS;
                continue;
            }

            int left = keys.contains(KeyEvent.VK_LEFT) || keys.contains(KeyEvent.VK_A) ? 1 : 0;
            int right = keys.contains(KeyEvent.VK_RIGHT) || keys.contains(KeyEvent.VK_D) ? 1 : 0;
            boolean jumpHeld = keys.contains(KeyEvent.VK_SPACE);
            level.update(right - left, jumpQueued, jumpHeld);
            for (SoundEngine.Sfx sfx : level.drainSounds()) {
                sound.play(sfx);
            }
            playerFrame = animator.playerFrame(level.player());
            updated = true;

            // Trigger one-time Japanese Anime Boss Intro Cut-In when first engaging each Boss!
            BossEnemy boss = level.activeBoss();
            if (boss != null && boss.consumeIntroCutIn()) {
                introBoss = boss;
                bossIntroTick = 0;
                sound.play(SoundEngine.Sfx.ALERT);
                sound.play(SoundEngine.Sfx.BEAM);
                show(Page.BOSS_INTRO);
                return;
            }

            if (level.status() != Level.Status.PLAYING) {
                show(level.status() == Level.Status.WON ? Page.WON : Page.LOST);
                return;
            }
            jumpQueued = false;
            accumulated -= STEP_NANOS;
        }
        if (updated) {
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D canvas = (Graphics2D) graphics.create();
        try {
            double scale = scale();
            canvas.translate(offsetX(scale), offsetY(scale));
            canvas.scale(scale, scale);
            canvas.clipRect(0, 0, VIEW_WIDTH, VIEW_HEIGHT);
            canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            boolean titleArtwork = page == Page.TITLE || (page == Page.CONTROLS && controlsFrom == Page.TITLE);
            if (page == Page.CUTSCENE) {
                scenes.drawIntroCutscene(canvas, level, cutsceneTick);
            } else if (!titleArtwork) {
                scenes.drawRun(canvas, level, playerFrame);
            }
            if (page == Page.BOSS_INTRO && introBoss != null) {
                ui.drawBossIntroCutIn(canvas, introBoss, bossIntroTick, BOSS_INTRO_TICKS);
            } else if (page != Page.CUTSCENE) {
                ui.draw(canvas, page, level, selection, titleArtwork, sound.muted());
            }
        } finally {
            canvas.dispose();
        }
    }

    private double scale() {
        return Math.min((double) getWidth() / VIEW_WIDTH, (double) getHeight() / VIEW_HEIGHT);
    }

    private double offsetX(double scale) { return (getWidth() - VIEW_WIDTH * scale) / 2; }
    private double offsetY(double scale) { return (getHeight() - VIEW_HEIGHT * scale) / 2; }
}
