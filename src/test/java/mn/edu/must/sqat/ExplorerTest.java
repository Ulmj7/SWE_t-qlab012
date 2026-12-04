package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private record Event(String name, Consumer<GumballMachine> apply) {}

    private static final List<Event> EVENTS = List.of(
            new Event("insertCoin", GumballMachine::insertCoin),
            new Event("ejectCoin", GumballMachine::ejectCoin),
            new Event("turnCrank", GumballMachine::turnCrank),
            new Event("refill(2)", machine -> machine.refill(2))
    );

    @Test
    void invariantsHoldForEverySequenceThroughDepthFive() {
        int checked = 0;
        int violations = 0;
        String shortest = null;
        int eventCount = EVENTS.size();

        for (int depth = 0, combinations = 1; depth <= 5; depth++, combinations *= eventCount) {
            for (int initial : new int[] {0, 1, 3}) {
                for (int encoded = 0; encoded < combinations; encoded++) {
                    GumballMachine machine = new GumballMachine(initial);
                    List<String> sequence = new ArrayList<>();

                    // Read the base-4 event indices from left to right, preserving leading zeroes.
                    for (int divisor = combinations / eventCount; divisor > 0; divisor /= eventCount) {
                        Event event = EVENTS.get(encoded / divisor % eventCount);
                        sequence.add(event.name());
                        event.apply().accept(machine);
                    }

                    checked++;
                    List<String> broken = brokenInvariants(machine);
                    if (!broken.isEmpty()) {
                        violations++;
                        if (shortest == null) {
                            shortest = "initial=" + initial + ", events=" + sequence + ", invariants=" + broken;
                        }
                    }
                }
            }
        }

        System.out.printf("Checked sequences: %d%nViolating sequences: %d%n", checked, violations);
        if (shortest != null) {
            System.out.println("Shortest counterexample: " + shortest);
        }
        assertEquals(4095, checked, "Expected all sequences through depth 5");
        assertEquals(0, violations, shortest);
    }

    private static List<String> brokenInvariants(GumballMachine machine) {
        List<String> broken = new ArrayList<>();
        int gumballs = machine.getGumballs();
        GumballMachine.State state = machine.getState();

        if (gumballs < 0) {
            broken.add("I1");
        }
        if ((state == SOLD_OUT) != (gumballs == 0)) {
            broken.add("I2");
        }
        if (machine.hasCoin() != (state == READY)) {
            broken.add("I3");
        }
        return broken;
    }
}
