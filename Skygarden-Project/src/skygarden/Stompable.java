package skygarden;

/** Anything the player can defeat by landing on it from above. The stomp step in CollisionSystem goes through this interface only. */
interface Stompable {
    /** False while the target cannot take a stomp (already defeated, or a boss in its hurt frames). */
    boolean canBeStomped();

    /** Applies the hit: a normal enemy is defeated, a boss loses one HP. */
    void onStomp();

    /** Pushes the player back up after a successful stomp. */
    void bounceStomper(Player player);
}
