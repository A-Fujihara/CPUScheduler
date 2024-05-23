package Util.Algorithm;

import Util.Process;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoundRobinTest {

    private RoundRobin rr;

    @BeforeEach
    void setUp() {
        List<Process> processes = Arrays.asList(
                new Process(1, Arrays.asList(5, 2, 3)),
                new Process(2, Arrays.asList(4, 3, 5)),
                new Process(3, Arrays.asList(8, 4, 1))
        );

        rr = new RoundRobin(processes, 4, true, true, true, true, true);
    }

    @Test
    public void testAddProcessToQueue() {
        rr.addProcessToQueue();
        assertFalse(rr.readyQ.isEmpty());
    }

    @Test

    public void testProcessScheduling() {
        rr.algorithm();
        assertTrue(rr.completedProcesses.containsAll(Arrays.asList("P1", "P2", "P3")));
    }

}