package com.mystipixel.royalhunger;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EatingWindowTest {

    private static final UUID A = UUID.randomUUID();
    private static final UUID B = UUID.randomUUID();

    @Test
    void closedUntilAPlayerTriesToEat() {
        // a food merely carried never opens the window, so the bar stays at 20
        assertFalse(new EatingWindow().isOpen(A, 100));
    }

    @Test
    void staysOpenForTheWindowAfterATry() {
        EatingWindow w = new EatingWindow();
        w.open(A, 100);
        assertTrue(w.isOpen(A, 100));
        assertTrue(w.isOpen(A, 100 + EatingWindow.OPEN_TICKS));
        assertFalse(w.isOpen(A, 101 + EatingWindow.OPEN_TICKS));
        assertFalse(w.isOpen(B, 100));
    }

    // the client repeats the use packet every 4 ticks while right-click is held
    @Test
    void heldRightClickKeepsItOpenEvenIfARepeatIsLost() {
        EatingWindow w = new EatingWindow();
        w.open(A, 0);
        w.open(A, 4);
        // the packet for tick 8 never arrives
        assertTrue(w.isOpen(A, 12));
        w.open(A, 12);
        assertTrue(w.isOpen(A, 20));
        assertTrue(EatingWindow.OPEN_TICKS > 2 * HungerListener.REFRESH_TICKS - 1);
    }

    @Test
    void pruneDropsOnlyClosedEntries() {
        EatingWindow w = new EatingWindow();
        w.open(A, 0);
        w.open(B, 50);
        w.prune(55);
        assertEquals(1, w.size());
        assertTrue(w.isOpen(B, 55));
        w.close(B);
        assertEquals(0, w.size());
    }

    @Test
    void clearClosesEveryone() {
        EatingWindow w = new EatingWindow();
        w.open(A, 0);
        w.clear();
        assertFalse(w.isOpen(A, 0));
    }
}
