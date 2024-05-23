package Util.Algorithm;

import Util.Process;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FCFSTest {
    private FCFS fcfs;

    @BeforeEach
    void setUp() {
        List<Process> processes = Arrays.asList(
                new Process(1, Arrays.asList(5, 2, 3)),
                new Process(2, Arrays.asList(4, 3, 5)),
                new Process(3, Arrays.asList(8, 4, 1))
        );

        fcfs = new FCFS(processes, true, true, true, true, true);
    }

    @Test
    public void testAddProcessToQueue() {
        fcfs.addProcessToQueue();
        assertFalse(fcfs.readyQ.isEmpty());
    }

    @Test

    public void testProcessScheduling() {
        fcfs.algorithm();
        assertTrue(fcfs.completedProcesses.containsAll(Arrays.asList("P1", "P2", "P3")));
    }
}
