package skygarden;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import javax.imageio.ImageIO;

final class GameImages {
    final BufferedImage background = load("sky.png");
    final BufferedImage title = load("title.png");
    final BufferedImage grass = load("grass.png");
    final BufferedImage soil = load("soil.png");
    final BufferedImage grassCanopy = load("grass-canopy.png");
    final BufferedImage soilCanopy = load("soil-canopy.png");
    final BufferedImage grassTerrace = load("grass-terrace.png");
    final BufferedImage soilTerrace = load("soil-terrace.png");
    final BufferedImage grassVolcanic = load("grass-volcanic.png");
    final BufferedImage soilVolcanic = load("soil-volcanic.png");
    final BufferedImage vines = load("vines.png");
    final BufferedImage portal = load("portal.png");
    final BufferedImage spring = load("spring.png");
    final BufferedImage thorns = load("thorns.png");
    final BufferedImage bridgeIntact = load("bridge-intact.png");
    final BufferedImage bridgeCrack = load("bridge-crack.png");
    final BufferedImage bridgeDebris = load("bridge-debris.png");
    final BufferedImage sporeGreen = load("spore-green.png");
    final BufferedImage sporeViolet = load("spore-violet.png");
    final BufferedImage energyBolt = load("energy-bolt.png");
    final BufferedImage switchOff = load("switch-off.png");
    final BufferedImage switchOn = load("switch-on.png");
    final BufferedImage heartFull = load("heart-full.png");
    final BufferedImage heartEmpty = load("heart-empty.png");
    final BufferedImage coreIconFull = load("core-icon-full.png");
    final BufferedImage coreIconEmpty = load("core-icon-empty.png");
    final BufferedImage cage = load("cage.png");
    final BufferedImage elder = load("elder.png");
    final BufferedImage signPost = load("sign-post.png");
    final BufferedImage alertIcon = load("alert-icon.png");
    final BufferedImage uiCorner = load("ui-corner.png");

    private final BufferedImage seed = load("seed.png");
    private final BufferedImage feather = load("feather.png");
    private final BufferedImage shield = load("shield.png");
    private final BufferedImage[] frames = new BufferedImage[13];
    private final BufferedImage[] puffFrames = frames("puff-frames.png", 48, 72, 4, 8);
    private final BufferedImage[] stompFrames = frames("stomp-frames.png", 96, 64, 2, 4);
    private final BufferedImage[] jumpVfx = frames("vfx-jump.png", 44, 28, 4, 4);
    private final BufferedImage[] landVfx = frames("vfx-land.png", 56, 26, 4, 4);
    private final BufferedImage[] airJumpVfx = frames("vfx-airjump.png", 52, 28, 4, 4);
    private final BufferedImage[] sparkleVfx = frames("vfx-sparkle.png", 36, 36, 4, 4);
    private final BufferedImage[] springFrames = frames("spring-frames.png", 36, 32, 4, 4);
    private final BufferedImage[] coreFrames = frames("core-frames.png", 32, 36, 4, 4);
    private final BufferedImage[] flagFrames = frames("flag-frames.png", 48, 64, 4, 4);
    private final BufferedImage[] beetleFrames = frames("beetle-frames.png", 40, 32, 4, 4);
    private final BufferedImage[] chomperFrames = frames("chomper-frames.png", 38, 34, 4, 4);
    private final BufferedImage[] hawkFrames = frames("hawk-frames.png", 44, 38, 4, 4);
    private final BufferedImage[] sentinelFrames = frames("sentinel-frames.png", 38, 38, 3, 3);
    private final BufferedImage[] stagBossFrames = frames("boss-stag-frames.png", 56, 46, 2, 2);
    private final BufferedImage[] valkyrieBossFrames = frames("boss-valkyrie-frames.png", 60, 50, 2, 2);
    private final BufferedImage[] dragonFrames = frames("dragon-frames.png", 68, 56, 4, 4);
    private final BufferedImage[] princessFrames = frames("princess-frames.png", 36, 48, 3, 3);
    private final BufferedImage[] fireballFrames = frames("fireball-frames.png", 26, 18, 2, 2);
    private final BufferedImage[] lavaFrames = frames("lava-frames.png", 32, 32, 4, 4);

    GameImages() {
        BufferedImage sheet = load("sprites.png");
        for (int index = 0; index < frames.length; index++) {
            frames[index] = sheet.getSubimage(index % 4 * 32, index / 4 * 32, 32, 32);
        }
    }

    BufferedImage frame(int index) { return frames[index]; }
    BufferedImage stompFrame(int index) { return stompFrames[index]; }
    BufferedImage springFrame(int index) { return springFrames[index]; }
    BufferedImage coreFrame(int index) { return coreFrames[index]; }
    BufferedImage flagFrame(int index) { return flagFrames[index]; }
    BufferedImage stagBossFrame(int index) { return stagBossFrames[index]; }
    BufferedImage valkyrieBossFrame(int index) { return valkyrieBossFrames[index]; }
    BufferedImage dragonFrame(int index) { return dragonFrames[index]; }
    BufferedImage princessFrame(int index) { return princessFrames[index]; }
    BufferedImage fireballFrame(int index) { return fireballFrames[index]; }
    BufferedImage lavaFrame(int index) { return lavaFrames[index]; }

    BufferedImage enemyFrame(SpriteSpec.Sheet sheet, int index) {
        BufferedImage[] sheetFrames = switch (sheet) {
            case BEETLE -> beetleFrames;
            case CHOMPER -> chomperFrames;
            case HAWK -> hawkFrames;
            case SENTINEL -> sentinelFrames;
            case PUFF -> puffFrames;
            case STAG_KING -> stagBossFrames;
            case VALKYRIE -> valkyrieBossFrames;
            case DRAGON -> dragonFrames;
        };
        return sheetFrames[index];
    }

    BufferedImage effectFrame(VisualEffect.Kind kind, int index) {
        return switch (kind) {
            case JUMP_PUFF -> jumpVfx[index];
            case LAND_THUD -> landVfx[index];
            case AIR_JUMP -> airJumpVfx[index];
            case PICKUP_SPARKLE -> sparkleVfx[index];
            case STOMP_IMPACT -> stompFrames[index];
        };
    }

    private static BufferedImage[] frames(String name, int width, int height, int columns, int count) {
        BufferedImage atlas = load(name);
        BufferedImage[] result = new BufferedImage[count];
        for (int index = 0; index < count; index++) {
            result[index] = atlas.getSubimage(index % columns * width, index / columns * height, width, height);
        }
        return result;
    }

    BufferedImage pickup(Pickup.Kind kind) {
        return switch (kind) {
            case SEED -> seed;
            case FEATHER -> feather;
            case SHIELD -> shield;
        };
    }

    private static BufferedImage load(String name) {
        try (InputStream stream = GameImages.class.getResourceAsStream("/assets/" + name)) {
            if (stream == null) {
                throw new IOException("Missing game asset " + name);
            }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IOException("Invalid PNG " + name);
            }
            return image;
        } catch (IOException failure) {
            throw new UncheckedIOException(failure);
        }
    }
}
