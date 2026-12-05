package skygarden;

/**
 * How an enemy should look on screen, as plain data (no Swing types), so the model
 * stays independent of the view. Each Enemy subclass returns its own spec from sprite().
 *
 * @param sheet       which sprite sheet the frames come from
 * @param width       drawn width in pixels
 * @param height      drawn height in pixels
 * @param onGround    true: feet sit on the hitbox bottom; false: centred on the hitbox
 * @param facing      which way the art faces, or FIXED if it is never mirrored
 * @param trailBack   ghost trail drawn this many pixels behind while attacking (0 = none)
 * @param trailLag    ghost trail drawn velocity * trailLag behind while attacking (0 = none)
 * @param offsetX     extra horizontal nudge in pixels
 */
record SpriteSpec(Sheet sheet, int width, int height, boolean onGround, Facing facing,
                  int trailBack, double trailLag, int offsetX) {

    enum Sheet { BEETLE, CHOMPER, HAWK, SENTINEL, PUFF, STAG_KING, VALKYRIE, DRAGON }

    enum Facing { RIGHT, LEFT, FIXED }

    static SpriteSpec grounded(Sheet sheet, int width, int height) {
        return new SpriteSpec(sheet, width, height, true, Facing.RIGHT, 0, 0, 0);
    }

    static SpriteSpec airborne(Sheet sheet, int width, int height) {
        return new SpriteSpec(sheet, width, height, false, Facing.RIGHT, 0, 0, 0);
    }

    SpriteSpec withFacing(Facing newFacing) {
        return new SpriteSpec(sheet, width, height, onGround, newFacing, trailBack, trailLag, offsetX);
    }

    SpriteSpec withTrailBack(int pixels) {
        return new SpriteSpec(sheet, width, height, onGround, facing, pixels, trailLag, offsetX);
    }

    SpriteSpec withTrailLag(double factor) {
        return new SpriteSpec(sheet, width, height, onGround, facing, trailBack, factor, offsetX);
    }

    SpriteSpec withOffsetX(int pixels) {
        return new SpriteSpec(sheet, width, height, onGround, facing, trailBack, trailLag, pixels);
    }
}
