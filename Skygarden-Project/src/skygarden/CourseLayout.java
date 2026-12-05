package skygarden;

import java.util.ArrayList;
import java.util.List;

/**
 * Handcrafted 4-Act course ("Cloudroot Run", 576 columns) featuring 3 dedicated
 * Multi-Phase Boss Arenas (Goliath Stag King, Solar Valkyrie, and Final Fire-Breathing
 * Emberroot Dragon) culminating in the rescue of Princess Flora at the Greenhouse Summit.
 */
final class CourseLayout {
    static final int COLUMNS = 576;
    static final int DRAGON_BARRIER_COLUMN = 559;
    static final int PRINCESS_COLUMN = 565;
    static final int EXIT_COLUMN = 570;
    static final int EXIT_FLOOR_ROW = 7;

    record Sign(int x, int floor, String text) {}
    record ThornPatch(Rect bounds, boolean ceiling) {}

    private final boolean[][] tiles = new boolean[Level.ROWS][COLUMNS];
    private final boolean[][] platforms = new boolean[Level.ROWS][COLUMNS];
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Pickup> pickups = new ArrayList<>();
    private final List<SpringPad> springs = new ArrayList<>();
    private final List<Checkpoint> checkpoints = new ArrayList<>();
    private final List<ThornPatch> thorns = new ArrayList<>();
    private final List<CrumbleBridge> bridges = new ArrayList<>();
    private final List<Sign> signs = new ArrayList<>();

    private final StagKingBoss stagKingBoss;
    private final SolarValkyrieBoss valkyrieBoss;
    private final EmberDragonBoss dragonBoss;

    private int origin;

    CourseLayout() {
        act1NurseryCliffside();
        stagKingBoss = act2CanopyAndStagBoss();
        valkyrieBoss = act3ThornAndValkyrieBoss();
        dragonBoss = act4WindbridgeAndDragonSummit();
    }

    // Read-only views: the layout is built once here and nobody else can change it.
    boolean tile(int row, int column) { return tiles[row][column]; }
    boolean platform(int row, int column) { return platforms[row][column]; }
    List<Enemy> enemies() { return List.copyOf(enemies); }
    List<Pickup> pickups() { return List.copyOf(pickups); }
    List<SpringPad> springs() { return List.copyOf(springs); }
    List<Checkpoint> checkpoints() { return List.copyOf(checkpoints); }
    List<ThornPatch> thorns() { return List.copyOf(thorns); }
    List<CrumbleBridge> bridges() { return List.copyOf(bridges); }
    List<Sign> signs() { return List.copyOf(signs); }
    StagKingBoss stagKingBoss() { return stagKingBoss; }
    SolarValkyrieBoss valkyrieBoss() { return valkyrieBoss; }
    EmberDragonBoss dragonBoss() { return dragonBoss; }
    List<BossEnemy> bosses() { return List.of(stagKingBoss, valkyrieBoss, dragonBoss); }

    /**
     * Act 1 (Cols 0..107): Teaches run/jump, Charger Beetle stomp, mandatory 5-tile
     * Spring Cliff, Fanged Chomper lunge, swooping Sky-Shrike, and PuffPlant.
     */
    private void act1NurseryCliffside() {
        origin = Biome.MEADOW.startColumn();
        ground(0, 16, 10);
        sign(5, 10, "JUMP");
        seeds(10, 24, 128, 176, 224);
        item(Pickup.Kind.FEATHER, 10, 10, 60);

        ground(18, 34, 10);
        walker(25, 10, 20, 32);
        seeds(10, 62, 16 * 32, 17 * 32, 18 * 32, 24 * 32, 25 * 32);

        ground(37, 50, 11);
        sign(41, 11, "SPRING CLIFF");
        spring(46, 11);
        seeds(11, 56, 35 * 32, 36 * 32);
        seeds(9, 16, 46 * 32);
        seeds(7, 16, 47 * 32);
        seeds(6, 32, 49 * 32, 51 * 32);

        ground(50, 68, 6);
        hopper(58, 6, 53, 64);
        item(Pickup.Kind.FEATHER, 66, 6, 34);
        seedTrail(54, 62, 6, 48);

        platform(70, 74, 5);
        item(Pickup.Kind.SHIELD, 72, 5, 28);
        seeds(5, 56, 70 * 32, 71 * 32, 73 * 32);
        hawk(74, 2.5, 67, 81, 105);

        ground(75, 106, 10);
        walker(83, 10, 78, 88);
        plant(93, 10, 54);
        ledge(98, 102, 9);
        seedTrail(80, 90, 10, 58);
        seeds(9, 32, 99 * 32, 100 * 32, 101 * 32);
    }

    /**
     * Act 2 (Cols 108..239): Canopy High Route, Gravity Inversion Chamber with ceiling thorns,
     * and BOSS ARENA 1: Goliath Stag King (2 HP -> unlocks Core 1 & Barrier 1 at col 234).
     */
    private StagKingBoss act2CanopyAndStagBoss() {
        origin = Biome.CANOPY.startColumn();
        ground(0, 18, 10);
        checkpoint(4, 10, "Canopy Gate");

        sign(10, 10, "HIGH ROUTE");
        spring(14, 10);
        platform(18, 29, 5);
        platform(32, 41, 6);
        item(Pickup.Kind.SHIELD, 36, 6, 28);
        seedTrail(19, 28, 5, 28);
        seedTrail(33, 40, 6, 28);
        hawk(28, 2.2, 20, 42, 95);

        ground(21, 35, 10);
        thorns(26, 2, 10);
        seeds(10, 64, 25 * 32, 26 * 32, 27 * 32, 28 * 32);
        ground(38, 51, 10);
        hopper(43, 10, 40, 48);
        sentinel(49, 6.4);

        // Gravity Inversion Chamber (local cols 52..92 = global 160..200)
        ground(52, 70, 10);
        ledge(52, 92, 3);
        sign(54, 10, "SPORE SWITCH");
        enemies.add(new PuffPlant(x(62), y(10), 54, true));

        ceilingThorns(70, 2, 4);
        ceilingThorns(80, 2, 4);
        seeds(5, -6, 60 * 32, 63 * 32, 66 * 32);
        seeds(6, -18, 70 * 32, 71 * 32);
        seeds(5, -6, 75 * 32, 77 * 32);
        seeds(6, -18, 80 * 32, 81 * 32);
        seeds(5, -6, 84 * 32, 86 * 32);

        // BOSS ARENA 1 (local cols 86..131 = global 194..239)
        ground(86, 131, 10);
        sign(96, 10, "BOSS 1: STAG KING");
        item(Pickup.Kind.SHIELD, 98, 10, 28);
        platform(104, 109, 7);
        platform(116, 121, 7);
        StagKingBoss boss = new StagKingBoss(x(118), y(10), x(100), x(125));
        enemies.add(boss);
        return boss;
    }

    /**
     * Act 3 (Cols 240..389): Thorn & Spore Gauntlet, Spring Cliff #3, Beam Sentinel fortress,
     * and BOSS ARENA 2: Solar Valkyrie (3 HP -> unlocks Core 2 & Barrier 2 at col 384).
     */
    private SolarValkyrieBoss act3ThornAndValkyrieBoss() {
        origin = Biome.TERRACE.startColumn();
        ground(0, 16, 10);
        checkpoint(4, 10, "Thorn Terrace");
        item(Pickup.Kind.SHIELD, 11, 10, 28);

        ground(19, 36, 9);
        sign(21, 9, "THORNS");
        thorns(24, 2, 9);
        hopper(30, 9, 27, 34);
        seeds(9, 64, 23 * 32, 24 * 32, 25 * 32, 26 * 32);

        ground(39, 54, 11);
        spring(50, 11);
        thorns(51, 3, 11);
        seeds(9, 16, 50 * 32);
        seeds(7, 16, 52 * 32);

        ground(54, 72, 6);
        item(Pickup.Kind.FEATHER, 60, 6, 32);
        walker(65, 6, 60, 70);
        sentinel(71, 3.6);
        seedTrail(55, 68, 6, 44);

        ground(76, 97, 9);
        thorns(82, 2, 9);
        plant(91, 9, 54);
        hawk(84, 3.3, 77, 94, 115);
        seeds(9, 66, 81 * 32, 82 * 32, 83 * 32, 84 * 32);

        // BOSS ARENA 2 (local cols 100..149 = global 340..389)
        ground(100, 149, 10);
        checkpoint(104, 10, "Valkyrie Arena");
        item(Pickup.Kind.SHIELD, 108, 10, 28);
        platform(114, 119, 7);
        platform(127, 132, 7);
        SolarValkyrieBoss boss = new SolarValkyrieBoss(x(132), 4.0 * Level.TILE, 7.6 * Level.TILE, x(111), x(142));
        enemies.add(boss);
        return boss;
    }

    /**
     * Act 4 (Cols 390..576): Windbridge Collapse -> Core 3 -> Final Spring Ascent to
     * Grand Greenhouse Summit -> FINAL BOSS: Emberroot Fire Dragon (3 HP) -> Rescue Princess Flora!
     */
    private EmberDragonBoss act4WindbridgeAndDragonSummit() {
        origin = Biome.VOLCANIC.startColumn();
        ground(0, 16, 10);
        checkpoint(4, 10, "Windbridge");
        sign(11, 10, "KEEP MOVING");
        item(Pickup.Kind.FEATHER, 13, 10, 52);

        // Crumble Sequence A hunted by Sky-Shrike
        bridge(18, 22, 10);
        bridge(24, 28, 9);
        hawk(24, 3.4, 17, 34, 115);
        seedTrail(18, 28, 9, 48);

        ground(30, 40, 10);
        walker(35, 10, 31, 39);

        // Crumble Sequence B + Spring Islet #4 across abyss
        bridge(42, 46, 10);
        ground(48, 55, 11);
        spring(53, 11);
        seeds(9, 20, 54 * 32);
        seeds(7, 28, 55 * 32, 56 * 32);
        bridge(57, 63, 7);
        bridge(66, 70, 8);
        seedTrail(57, 70, 7, 36);

        // Summit Sanctuary Shore: claims Core 3 (Windbridge Core at global 466 = local 76)!
        ground(72, 92, 9);
        sentinel(80, 6.0);

        // Approach to Dragon Summit + Final Cliff Spring #5
        ground(95, 116, 10);
        thorns(99, 2, 10);
        hopper(105, 10, 102, 109);
        spring(113, 10);
        seeds(8, 20, 114 * 32);
        seeds(7, 34, 116 * 32, 118 * 32);

        // FINAL BOSS ARENA: Grand Greenhouse Summit (local cols 118..186 = global 508..576, row 7!)
        ground(118, 186, EXIT_FLOOR_ROW);
        checkpoint(121, EXIT_FLOOR_ROW, "Dragon Summit");
        item(Pickup.Kind.SHIELD, 125, EXIT_FLOOR_ROW, 28);
        item(Pickup.Kind.FEATHER, 128, EXIT_FLOOR_ROW, 56);

        // Tactical Battle Springs & High Platforms inside the Dragon Arena for dodging & head-stomps!
        spring(134, EXIT_FLOOR_ROW);
        spring(162, EXIT_FLOOR_ROW);
        platform(139, 145, 4);
        platform(152, 158, 4);
        seedTrail(140, 156, 4, 24);

        EmberDragonBoss dragon = new EmberDragonBoss(
                x(156), 1.8 * Level.TILE, 4.7 * Level.TILE, x(131), x(167));
        enemies.add(dragon);
        return dragon;
    }

    private void ground(int from, int to, int row) {
        for (int surface = row; surface < Level.ROWS; surface++) {
            ledge(from, to, surface);
        }
    }

    private void ledge(int from, int to, int row) {
        for (int column = origin + from; column < origin + to; column++) {
            tiles[row][column] = true;
        }
    }

    private void platform(int from, int to, int row) {
        for (int column = origin + from; column < origin + to; column++) {
            platforms[row][column] = true;
        }
    }

    private void seeds(int floor, int rise, int... centers) {
        for (int center : centers) {
            pickups.add(new Pickup(Pickup.Kind.SEED, x(0) + center, y(floor) - rise));
        }
    }

    private void seedTrail(int from, int to, int floor, int rise) {
        for (int column = from; column <= to; column += 2) {
            seeds(floor, rise, column * Level.TILE);
        }
    }

    private void item(Pickup.Kind kind, int column, int floor, int rise) {
        pickups.add(new Pickup(kind, x(column), y(floor) - rise));
    }

    private void walker(int column, int floor, int left, int right) {
        enemies.add(new WalkerEnemy(x(column), y(floor), x(left), x(right)));
    }

    private void hopper(int column, int floor, int left, int right) {
        enemies.add(new HopperEnemy(x(column), y(floor), x(left), x(right)));
    }

    private void hawk(int column, double skyRow, int left, int right, double diveDepth) {
        enemies.add(new SwoopBirdEnemy(x(column), skyRow * Level.TILE, x(left), x(right), diveDepth));
    }

    private void sentinel(int column, double skyRow) {
        enemies.add(new BeamSentinelEnemy(x(column), skyRow * Level.TILE));
    }

    private void plant(int column, int floor, int height) {
        enemies.add(new PuffPlant(x(column), y(floor), height, false));
    }

    private void spring(int column, int floor) {
        springs.add(new SpringPad(x(column), y(floor)));
    }

    private void thorns(int column, int width, int floor) {
        thorns.add(new ThornPatch(new Rect(x(column) + 3, y(floor) - 13, width * Level.TILE - 6, 13), false));
    }

    private void ceilingThorns(int column, int width, int ceilingRow) {
        thorns.add(new ThornPatch(new Rect(x(column) + 3, y(ceilingRow), width * Level.TILE - 6, 13), true));
    }

    private void bridge(int from, int to, int row) {
        bridges.add(new CrumbleBridge(origin + from, origin + to, row));
    }

    private void checkpoint(int column, int floor, String name) {
        checkpoints.add(new Checkpoint(checkpoints.size() + 1, x(column), y(floor)));
        sign(column + 3, floor, name);
    }

    private void sign(int column, int floor, String label) {
        signs.add(new Sign(x(column), y(floor), label));
    }

    private int x(int column) { return (origin + column) * Level.TILE; }
    private int y(int row) { return row * Level.TILE; }
}
