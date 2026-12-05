package skygarden;

import java.util.EnumMap;
import java.util.Map;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * Zero-dependency procedural audio synthesizer delivering an atmospheric looping
 * 16-bit botanical chiptune soundtrack (BGM) and crisp, low-latency PCM sound effects.
 * Fails gracefully in headless or audio-less test environments.
 */
final class SoundEngine {
    private static final float SAMPLE_RATE = 22050f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);

    enum Sfx {
        JUMP,
        AIR_JUMP,
        LAND,
        SPRING,
        STOMP,
        STOMP_COMBO,
        SEED,
        POWERUP,
        CORE,
        CHECKPOINT,
        ALERT,
        SWOOP,
        BEAM,
        SPORE,
        CRUMBLE,
        HURT,
        SHIELD_BLOCK,
        UI_MOVE,
        UI_SELECT,
        VICTORY,
        DEFEAT
    }

    private final Map<Sfx, byte[]> samples = new EnumMap<>(Sfx.class);
    private final boolean audioAvailable;
    private volatile boolean muted;
    private volatile boolean musicPlaying;
    private volatile boolean musicDucked;
    private Thread musicThread;

    SoundEngine() {
        boolean available = !java.awt.GraphicsEnvironment.isHeadless();
        if (available) {
            try {
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, FORMAT);
                available = AudioSystem.isLineSupported(info);
            } catch (RuntimeException | LinkageError noAudio) {
                // Sound is optional: a missing or broken audio stack must never stop the game from starting.
                available = false;
            }
        }
        this.audioAvailable = available;
        if (audioAvailable) {
            synthesizeAllSfx();
            startMusicLoop();
        }
    }

    void setMusicActive(boolean active, boolean ducked) {
        this.musicPlaying = active;
        this.musicDucked = ducked;
    }

    void toggleMute() {
        muted = !muted;
    }

    boolean muted() {
        return muted;
    }

    void play(Sfx sfx) {
        if (!audioAvailable || muted) {
            return;
        }
        byte[] data = samples.get(sfx);
        if (data == null) {
            return;
        }
        // Lightweight non-blocking playback via Clip; short SFX complete in < 0.4s.
        Clip clip;
        try {
            clip = AudioSystem.getClip();
        } catch (LineUnavailableException | RuntimeException | LinkageError busyMixer) {
            return; // a busy or broken mixer just skips this sound effect
        }
        try {
            clip.open(FORMAT, data, 0, data.length);
            clip.addLineListener(event -> {
                if (event.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (LineUnavailableException | RuntimeException | LinkageError busyMixer) {
            clip.close(); // release the native line instead of leaking one per failed sound
        }
    }

    private void startMusicLoop() {
        musicThread = new Thread(this::runMusicLoop, "skygarden-bgm");
        musicThread.setDaemon(true);
        musicThread.start();
    }

    /**
     * Generates a lively, heroic 16-bit botanical sky-adventure chiptune loop
     * (D-major / B-minor soaring melody + warm triangle bass + sparkling harp arpeggio + light hi-hat).
     */
    private void runMusicLoop() {
        // 64 sixteenth-note steps (4 bars at ~128 BPM -> ~0.117s per step)
        // MIDI note numbers (0 = rest)
        final int[] melody = {
            74, 0, 78, 0, 81, 0, 78, 76,   74, 0, 71, 0, 74, 0, 0, 0,
            76, 0, 79, 0, 83, 0, 81, 79,   78, 0, 76, 0, 74, 0, 0, 0,
            81, 0, 83, 0, 86, 0, 83, 81,   78, 0, 81, 0, 79, 78, 76, 0,
            79, 0, 78, 0, 76, 0, 74, 73,   74, 0, 0, 0,  81, 0, 0, 0
        };
        final int[] bass = {
            50, 0, 50, 0, 57, 0, 50, 0,    47, 0, 47, 0, 54, 0, 47, 0,
            43, 0, 43, 0, 50, 0, 43, 0,    45, 0, 45, 0, 52, 0, 45, 0,
            50, 0, 57, 0, 50, 0, 57, 0,    47, 0, 54, 0, 47, 0, 54, 0,
            43, 0, 50, 0, 45, 0, 52, 0,    50, 0, 57, 0, 50, 0, 57, 0
        };
        final int[] arp = {
            62, 66, 69, 74, 62, 66, 69, 74,  59, 62, 66, 71, 59, 62, 66, 71,
            55, 59, 62, 67, 55, 59, 62, 67,  57, 61, 64, 69, 57, 61, 64, 69,
            62, 66, 69, 74, 62, 66, 69, 74,  59, 62, 66, 71, 59, 62, 66, 71,
            55, 59, 62, 67, 57, 61, 64, 69,  62, 66, 69, 74, 69, 66, 62, 57
        };

        int stepSamples = (int) (SAMPLE_RATE * 0.125);
        byte[] buffer = new byte[stepSamples * 2];
        double leadPhase = 0;
        double bassPhase = 0;
        double arpPhase = 0;
        int noiseSeed = 1337;
        int step = 0;

        try (SourceDataLine line = AudioSystem.getSourceDataLine(FORMAT)) {
            line.open(FORMAT, stepSamples * 4);
            line.start();
            while (!Thread.currentThread().isInterrupted()) {
                if (muted || !musicPlaying) {
                    java.util.Arrays.fill(buffer, (byte) 0);
                    line.write(buffer, 0, buffer.length);
                    step = 0;
                    continue;
                }
                double master = musicDucked ? 0.08 : 0.20;
                double leadFreq = midiToFreq(melody[step]);
                double bassFreq = midiToFreq(bass[step]);
                double arpFreq = midiToFreq(arp[step]);
                boolean kick = (step % 8 == 0);
                boolean hat = (step % 2 == 1);

                for (int i = 0; i < stepSamples; i++) {
                    double t = (double) i / stepSamples;
                    double mix = 0.0;

                    if (leadFreq > 0) {
                        leadPhase += leadFreq / SAMPLE_RATE;
                        double env = Math.min(1.0, t * 18.0) * Math.pow(1.0 - t, 0.55);
                        // Warm 25% pulse wave for crisp 16-bit lead
                        double frac = leadPhase - Math.floor(leadPhase);
                        double wave = frac < 0.28 ? 1.0 : -1.0;
                        mix += wave * env * 0.34;
                    }
                    if (bassFreq > 0) {
                        bassPhase += bassFreq / SAMPLE_RATE;
                        double env = Math.min(1.0, t * 24.0) * (1.0 - t * 0.55);
                        double frac = bassPhase - Math.floor(bassPhase);
                        double tri = 4.0 * Math.abs(frac - 0.5) - 1.0;
                        mix += tri * env * 0.42;
                    }
                    if (arpFreq > 0) {
                        arpPhase += arpFreq / SAMPLE_RATE;
                        double env = Math.pow(1.0 - t, 1.6);
                        mix += Math.sin(arpPhase * 2.0 * Math.PI) * env * 0.24;
                    }
                    if (kick && t < 0.35) {
                        double kt = t / 0.35;
                        double kf = 135.0 * (1.0 - kt * 0.72);
                        mix += Math.sin(2.0 * Math.PI * kf * (i / SAMPLE_RATE)) * (1.0 - kt) * 0.30;
                    }
                    if (hat && t < 0.14) {
                        noiseSeed = noiseSeed * 1664525 + 1013904223;
                        double n = ((noiseSeed >> 16) & 0xFFFF) / 32768.0 - 1.0;
                        mix += n * (1.0 - t / 0.14) * 0.08;
                    }

                    short sample = clampSample(mix * master);
                    buffer[i * 2] = (byte) (sample & 0xFF);
                    buffer[i * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
                }
                line.write(buffer, 0, buffer.length);
                step = (step + 1) % melody.length;
            }
        } catch (LineUnavailableException | RuntimeException | LinkageError lineClosed) {
            // Audio line unavailable or closed on exit.
        }
    }

    private void synthesizeAllSfx() {
        samples.put(Sfx.JUMP, sweep(0.11, 240, 590, 0.34, Wave.SQUARE));
        samples.put(Sfx.AIR_JUMP, chordSweep(0.15, new double[] {520, 780}, new double[] {940, 1320}, 0.28));
        samples.put(Sfx.LAND, noiseThud(0.085, 115, 42, 0.40));
        samples.put(Sfx.SPRING, springBoing(0.24, 210, 880, 0.38));
        samples.put(Sfx.STOMP, comboPop(0.14, 180, 620, 0.44));
        samples.put(Sfx.STOMP_COMBO, comboPop(0.18, 280, 960, 0.46));
        samples.put(Sfx.SEED, arpeggio(new double[] {987.77, 1318.5}, 0.055, 0.25, Wave.SINE));
        samples.put(Sfx.POWERUP, arpeggio(new double[] {523.25, 659.25, 783.99, 1046.5}, 0.065, 0.30, Wave.TRIANGLE));
        samples.put(Sfx.CORE, arpeggio(new double[] {587.33, 739.99, 880.0, 1174.66, 1479.98}, 0.085, 0.36, Wave.SQUARE));
        samples.put(Sfx.CHECKPOINT, arpeggio(new double[] {659.25, 880.0, 1174.66}, 0.075, 0.30, Wave.SINE));
        samples.put(Sfx.ALERT, arpeggio(new double[] {880.0, 1240.0}, 0.045, 0.26, Wave.SQUARE));
        samples.put(Sfx.SWOOP, windSwoosh(0.20, 720, 210, 0.32));
        samples.put(Sfx.BEAM, laserZap(0.22, 1180, 240, 0.36));
        samples.put(Sfx.SPORE, sweep(0.09, 360, 190, 0.26, Wave.TRIANGLE));
        samples.put(Sfx.CRUMBLE, noiseThud(0.13, 180, 70, 0.32));
        samples.put(Sfx.HURT, sweep(0.20, 260, 78, 0.42, Wave.SAW));
        samples.put(Sfx.SHIELD_BLOCK, arpeggio(new double[] {1046.5, 1396.9}, 0.05, 0.34, Wave.TRIANGLE));
        samples.put(Sfx.UI_MOVE, sweep(0.035, 520, 660, 0.16, Wave.SINE));
        samples.put(Sfx.UI_SELECT, arpeggio(new double[] {587.33, 880.0}, 0.05, 0.24, Wave.TRIANGLE));
        samples.put(Sfx.VICTORY, arpeggio(new double[] {587.33, 739.99, 880.0, 1174.66, 987.77, 1174.66, 1479.98}, 0.10, 0.34, Wave.SQUARE));
        samples.put(Sfx.DEFEAT, arpeggio(new double[] {392.0, 349.23, 311.13, 246.94}, 0.13, 0.32, Wave.SAW));
    }

    private enum Wave { SINE, SQUARE, TRIANGLE, SAW }

    private static double osc(double phase, Wave wave) {
        double f = phase - Math.floor(phase);
        return switch (wave) {
            case SINE -> Math.sin(phase * 2.0 * Math.PI);
            case SQUARE -> f < 0.35 ? 1.0 : -1.0;
            case TRIANGLE -> 4.0 * Math.abs(f - 0.5) - 1.0;
            case SAW -> 2.0 * f - 1.0;
        };
    }

    private static byte[] sweep(double seconds, double f0, double f1, double vol, Wave wave) {
        int n = (int) (SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double freq = f0 + (f1 - f0) * t;
            phase += freq / SAMPLE_RATE;
            double env = Math.min(1.0, t * 22.0) * (1.0 - t);
            writeSample(out, i, osc(phase, wave) * env * vol);
        }
        return out;
    }

    private static byte[] chordSweep(double seconds, double[] start, double[] end, double vol) {
        int n = (int) (SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        double[] phase = new double[start.length];
        int seed = 91;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double sum = 0;
            for (int k = 0; k < start.length; k++) {
                phase[k] += (start[k] + (end[k] - start[k]) * t) / SAMPLE_RATE;
                sum += Math.sin(phase[k] * 2.0 * Math.PI);
            }
            seed = seed * 1664525 + 1013904223;
            double air = (((seed >> 16) & 0xFFFF) / 32768.0 - 1.0) * 0.35;
            double env = Math.min(1.0, t * 18.0) * Math.pow(1.0 - t, 1.1);
            writeSample(out, i, (sum / start.length + air) * env * vol);
        }
        return out;
    }

    private static byte[] noiseThud(double seconds, double f0, double f1, double vol) {
        int n = (int) (SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        double phase = 0;
        int seed = 4242;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            phase += (f0 + (f1 - f0) * t) / SAMPLE_RATE;
            seed = seed * 1664525 + 1013904223;
            double noise = ((seed >> 16) & 0xFFFF) / 32768.0 - 1.0;
            double env = Math.pow(1.0 - t, 1.8);
            double mix = Math.sin(phase * 2.0 * Math.PI) * 0.72 + noise * 0.28;
            writeSample(out, i, mix * env * vol);
        }
        return out;
    }

    private static byte[] springBoing(double seconds, double f0, double f1, double vol) {
        int n = (int) (SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double wobble = Math.sin(t * 26.0 * Math.PI) * 90.0 * (1.0 - t);
            double freq = f0 + (f1 - f0) * Math.pow(t, 0.7) + wobble;
            phase += Math.max(60, freq) / SAMPLE_RATE;
            double env = Math.min(1.0, t * 25.0) * Math.pow(1.0 - t, 0.75);
            writeSample(out, i, (osc(phase, Wave.TRIANGLE) * 0.65 + osc(phase, Wave.SQUARE) * 0.35) * env * vol);
        }
        return out;
    }

    private static byte[] comboPop(double seconds, double f0, double f1, double vol) {
        int n = (int) (SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double freq = t < 0.28 ? f0 + 260 * (t / 0.28) : f1;
            phase += freq / SAMPLE_RATE;
            double env = Math.pow(1.0 - t, 0.9);
            writeSample(out, i, (osc(phase, Wave.SQUARE) * 0.5 + Math.sin(phase * 2.0 * Math.PI) * 0.5) * env * vol);
        }
        return out;
    }

    private static byte[] windSwoosh(double seconds, double f0, double f1, double vol) {
        int n = (int) (SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        double phase = 0;
        int seed = 777;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            phase += (f0 + (f1 - f0) * t) / SAMPLE_RATE;
            seed = seed * 1664525 + 1013904223;
            double noise = ((seed >> 16) & 0xFFFF) / 32768.0 - 1.0;
            double env = Math.sin(t * Math.PI);
            writeSample(out, i, (noise * 0.55 + Math.sin(phase * 2.0 * Math.PI) * 0.45) * env * vol);
        }
        return out;
    }

    private static byte[] laserZap(double seconds, double f0, double f1, double vol) {
        int n = (int) (SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double t = (double) i / n;
            double freq = f0 * Math.pow(f1 / f0, Math.pow(t, 0.55));
            phase += freq / SAMPLE_RATE;
            double env = Math.min(1.0, t * 30.0) * Math.pow(1.0 - t, 0.8);
            writeSample(out, i, (osc(phase, Wave.SAW) * 0.65 + osc(phase * 0.5, Wave.SQUARE) * 0.35) * env * vol);
        }
        return out;
    }

    private static byte[] arpeggio(double[] freqs, double noteSeconds, double vol, Wave wave) {
        int perNote = (int) (SAMPLE_RATE * noteSeconds);
        byte[] out = new byte[freqs.length * perNote * 2];
        for (int k = 0; k < freqs.length; k++) {
            double phase = 0;
            for (int i = 0; i < perNote; i++) {
                double t = (double) i / perNote;
                phase += freqs[k] / SAMPLE_RATE;
                double env = Math.min(1.0, t * 25.0) * Math.pow(1.0 - t, 0.65);
                writeSample(out, k * perNote + i, osc(phase, wave) * env * vol);
            }
        }
        return out;
    }

    private static void writeSample(byte[] out, int index, double value) {
        short s = clampSample(value);
        out[index * 2] = (byte) (s & 0xFF);
        out[index * 2 + 1] = (byte) ((s >> 8) & 0xFF);
    }

    private static short clampSample(double value) {
        double clamped = Math.max(-0.98, Math.min(0.98, value));
        return (short) Math.round(clamped * 32767.0);
    }

    private static double midiToFreq(int midi) {
        return midi <= 0 ? 0.0 : 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
    }
}
