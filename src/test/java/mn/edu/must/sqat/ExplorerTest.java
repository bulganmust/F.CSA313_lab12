package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static mn.edu.must.sqat.GumballMachine.State.*;

class ExplorerTest {

    private enum Event {
        insertCoin, ejectCoin, turnCrank, refill2
    }

    private int checked;
    private int violations;
    private String firstCounterexample;

    private void apply(GumballMachine m, Event event) {
        switch (event) {
            case insertCoin -> m.insertCoin();
            case ejectCoin -> m.ejectCoin();
            case turnCrank -> m.turnCrank();
            case refill2 -> m.refill(2);
        }
    }

    private List<String> checkInvariants(GumballMachine m) {
        List<String> broken = new ArrayList<>();

        if (m.getGumballs() < 0) {
            broken.add("I1");
        }

        if ((m.getState() == SOLD_OUT)
                != (m.getGumballs() == 0)) {
            broken.add("I2");
        }

        if (m.hasCoin() != (m.getState() == READY)) {
            broken.add("I3");
        }

        return broken;
    }

    private void explore(int initial, int remaining,
                         List<Event> sequence) {

        if (remaining == 0) {
            GumballMachine m = new GumballMachine(initial);

            for (Event event : sequence) {
                apply(m, event);
            }

            checked++;

            List<String> broken = checkInvariants(m);

            if (!broken.isEmpty()) {
                violations++;

                if (firstCounterexample == null) {
                    firstCounterexample =
                            "Initial gumballs: " + initial
                            + "\nSequence: " + sequence
                            + "\nDepth: " + sequence.size()
                            + "\nViolated invariants: " + broken
                            + "\nFinal state: " + m.getState()
                            + "\nGumballs: " + m.getGumballs()
                            + "\nHas coin: " + m.hasCoin()
                            + "\nDispensed: " + m.getDispensed();
                }
            }

            return;
        }

        for (Event event : Event.values()) {
            sequence.add(event);
            explore(initial, remaining - 1, sequence);
            sequence.remove(sequence.size() - 1);
        }
    }

    @Test
    void boundedModelChecking() {
        checked = 0;
        violations = 0;
        firstCounterexample = null;

        int[] initialValues = {0, 1, 3};

        for (int depth = 0; depth <= 5; depth++) {
            for (int initial : initialValues) {
                explore(initial, depth, new ArrayList<>());
            }
        }

        System.out.println("=== BOUNDED MODEL CHECKER ===");
        System.out.println("Maximum depth: 5");
        System.out.println("Checked sequences: " + checked);
        System.out.println("Violating sequences: " + violations);

        if (firstCounterexample != null) {
            System.out.println("Shortest counterexample:");
            System.out.println(firstCounterexample);
        } else {
            System.out.println("No counterexample found.");
        }

        assertEquals(4095, checked,
                "All sequences must be explored");

        assertEquals(0, violations,
                "Invariant violations detected");
    }
}