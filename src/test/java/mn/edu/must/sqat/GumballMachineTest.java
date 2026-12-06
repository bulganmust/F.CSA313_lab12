package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class GumballMachineTest {

    private GumballMachine ready(int n) {
        GumballMachine m = new GumballMachine(n);
        assertTrue(m.insertCoin());
        return m;
    }

    private void assertMachine(
            GumballMachine m,
            GumballMachine.State state,
            int gumballs,
            int dispensed) {

        assertEquals(state, m.getState());
        assertEquals(gumballs, m.getGumballs());
        assertEquals(dispensed, m.getDispensed());
    }

    // Initial transitions

    @Test
    void initialPositiveToIdle() {
        GumballMachine m = new GumballMachine(3);
        assertMachine(m, IDLE, 3, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void initialZeroToSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertMachine(m, SOLD_OUT, 0, 0);
        assertFalse(m.hasCoin());
    }

    // IDLE: 4 transitions

    @Test
    void idleInsertCoinToReady() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.insertCoin());
        assertMachine(m, READY, 3, 0);
        assertTrue(m.hasCoin());
    }

    @Test
    void idleEjectCoinStaysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.ejectCoin());
        assertMachine(m, IDLE, 3, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void idleTurnCrankStaysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.turnCrank());
        assertMachine(m, IDLE, 3, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void idleRefillStaysIdle() {
        GumballMachine m = new GumballMachine(3);
        assertTrue(m.refill(2));
        assertMachine(m, IDLE, 5, 0);
        assertFalse(m.hasCoin());
    }

    // READY: 5 transitions

    @Test
    void readyInsertCoinStaysReady() {
        GumballMachine m = ready(3);
        assertFalse(m.insertCoin());
        assertMachine(m, READY, 3, 0);
        assertTrue(m.hasCoin());
    }

    @Test
    void readyEjectCoinToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.ejectCoin());
        assertMachine(m, IDLE, 3, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void readyTurnCrankToIdle() {
        GumballMachine m = ready(3);
        assertTrue(m.turnCrank());
        assertMachine(m, IDLE, 2, 1);
        assertFalse(m.hasCoin());
    }

    @Test
    void readyTurnCrankToSoldOut() {
        GumballMachine m = ready(1);
        assertTrue(m.turnCrank());
        assertMachine(m, SOLD_OUT, 0, 1);
        assertFalse(m.hasCoin());
    }

    @Test
    void readyRefillStaysReady() {
        GumballMachine m = ready(3);
        assertTrue(m.refill(2));
        assertMachine(m, READY, 5, 0);
        assertTrue(m.hasCoin());
    }

    // SOLD_OUT: 4 transitions

    @Test
    void soldOutInsertCoinStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.insertCoin());
        assertMachine(m, SOLD_OUT, 0, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOutEjectCoinStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.ejectCoin());
        assertMachine(m, SOLD_OUT, 0, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOutTurnCrankStaysSoldOut() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.turnCrank());
        assertMachine(m, SOLD_OUT, 0, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void soldOutRefillToIdle() {
        GumballMachine m = new GumballMachine(0);
        assertTrue(m.refill(2));
        assertMachine(m, IDLE, 2, 0);
        assertFalse(m.hasCoin());
    }

    // Invalid refill guards

    @Test
    void idleInvalidRefill() {
        GumballMachine m = new GumballMachine(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertMachine(m, IDLE, 3, 0);
        assertFalse(m.hasCoin());
    }

    @Test
    void readyInvalidRefill() {
        GumballMachine m = ready(3);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertMachine(m, READY, 3, 0);
        assertTrue(m.hasCoin());
    }

    @Test
    void soldOutInvalidRefill() {
        GumballMachine m = new GumballMachine(0);
        assertFalse(m.refill(0));
        assertFalse(m.refill(-1));
        assertMachine(m, SOLD_OUT, 0, 0);
        assertFalse(m.hasCoin());
    }
    @Test
    void regressionLastGumballClearsCoin() {
        GumballMachine m = new GumballMachine(1);

        assertTrue(m.insertCoin());
        assertEquals(READY, m.getState());
        assertTrue(m.hasCoin());

        assertTrue(m.turnCrank());
        assertEquals(SOLD_OUT, m.getState());
        assertEquals(0, m.getGumballs());
        assertEquals(1, m.getDispensed());

        assertFalse(m.hasCoin(),
                "I3: SOLD_OUT must not retain a coin");
    }
}