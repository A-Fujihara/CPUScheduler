package Util.Algorithm;

import Util.PriorityProcess;
import Util.Process;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrioritySchedulingTest {
    private PriorityScheduling ps;

    @BeforeEach
    void setUp() {
        List<PriorityProcess> priorityProcesses = Arrays.asList(
                new PriorityProcess(1, Arrays.asList(5, 2, 3), 4),
                new PriorityProcess(2, Arrays.asList(4, 3, 5), 8),
                new PriorityProcess(3, Arrays.asList(8, 4, 1), 2)
        );

        ps = new PriorityScheduling(priorityProcesses, true, true, true, true, true);
    }

    @Test
    public void testAddProcessToQueue() {
        ps.addProcessToQueue();
        assertFalse(ps.readyQ.isEmpty());
    }

    @Test

    public void testProcessScheduling() {
        ps.algorithm();
        assertTrue(ps.completedProcesses.containsAll(Arrays.asList("P1", "P2", "P3")));
    }
}
