package com.mystipixel.royalhunger;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks, per player, the last server tick they tried to eat (or ate) a food the client won't start at
 * a full bar. The bar sits at 19 only while that try is recent, so a food merely carried in a hand
 * never costs fast regen. Bukkit-free so the timing can be tested.
 */
final class EatingWindow {

    /**
     * How long a try keeps the bar at 19. The client repeats its use packet every 4 ticks while
     * right-click is held, so 10 ticks survives a lost or late repeat and closes about half a second
     * after the player lets go or finishes a bite.
     */
    static final long OPEN_TICKS = 10L;

    private final Map<UUID, Long> lastTry = new HashMap<>();

    void open(UUID player, long tick) {
        lastTry.put(player, tick);
    }

    boolean isOpen(UUID player, long now) {
        Long last = lastTry.get(player);
        return last != null && now - last <= OPEN_TICKS;
    }

    void close(UUID player) {
        lastTry.remove(player);
    }

    // drops closed entries so players who tried once don't pile up
    void prune(long now) {
        lastTry.values().removeIf(last -> now - last > OPEN_TICKS);
    }

    void clear() {
        lastTry.clear();
    }

    int size() {
        return lastTry.size();
    }
}
