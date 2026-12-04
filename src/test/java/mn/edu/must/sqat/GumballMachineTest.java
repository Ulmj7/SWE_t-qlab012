package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.IDLE;
import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTest {

    @Test
    void startsIdleWithStock() {
        assertMachine(new GumballMachine(3), IDLE, 3, 0);
    }

    @Test
    void startsSoldOutWithNoStock() {
        assertMachine(new GumballMachine(0), SOLD_OUT, 0, 0);
    }

    @Test
    void idleInsertCoinMakesReady() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(3);

        assertFalse(machine.turnCrank());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void idleRefillAddsStock() {
        GumballMachine machine = new GumballMachine(3);

        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 5, 0);
    }

    @Test
    void readyInsertCoinIsRejected() {
        GumballMachine machine = readyMachine(3);

        assertFalse(machine.insertCoin());
        assertMachine(machine, READY, 3, 0);
    }

    @Test
    void readyEjectCoinReturnsToIdle() {
        GumballMachine machine = readyMachine(3);

        assertTrue(machine.ejectCoin());
        assertMachine(machine, IDLE, 3, 0);
    }

    @Test
    void readyTurnCrankWithStockReturnsToIdle() {
        GumballMachine machine = readyMachine(3);

        assertTrue(machine.turnCrank());
        assertMachine(machine, IDLE, 2, 1);
    }

    @Test
    void readyTurnCrankOnLastGumballMakesSoldOut() {
        GumballMachine machine = readyMachine(1);

        assertTrue(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 1);
    }

    @Test
    void dispensingLastGumballConsumesCoin() {
        GumballMachine machine = new GumballMachine(1);

        assertTrue(machine.insertCoin());
        assertTrue(machine.turnCrank());
        assertEquals(SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin(), "A sold-out machine must not retain the coin");
    }

    @Test
    void readyRefillAddsStockAndStaysReady() {
        GumballMachine machine = readyMachine(3);

        assertTrue(machine.refill(2));
        assertMachine(machine, READY, 5, 0);
    }

    @Test
    void soldOutInsertCoinIsRejected() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());
        assertMachine(machine, SOLD_OUT, 0, 0);
    }

    @Test
    void soldOutRefillRestoresIdle() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(2));
        assertMachine(machine, IDLE, 2, 0);
    }

    @Test
    void nonPositiveRefillLeavesEveryStateUnchanged() {
        for (GumballMachine machine : new GumballMachine[] {
                new GumballMachine(3), readyMachine(3), new GumballMachine(0)
        }) {
            GumballMachine.State state = machine.getState();
            int gumballs = machine.getGumballs();

            for (int amount : new int[] {0, -1}) {
                assertFalse(machine.refill(amount));
                assertMachine(machine, state, gumballs, 0);
                assertEquals(state == READY, machine.hasCoin());
            }
        }
    }

    private static GumballMachine readyMachine(int gumballs) {
        GumballMachine machine = new GumballMachine(gumballs);
        assertTrue(machine.insertCoin());
        return machine;
    }

    private static void assertMachine(GumballMachine machine, GumballMachine.State state,
                                      int gumballs, int dispensed) {
        assertEquals(state, machine.getState());
        assertEquals(gumballs, machine.getGumballs());
        assertEquals(dispensed, machine.getDispensed());
    }
}
