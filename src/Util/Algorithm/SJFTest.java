package Util.Algorithm;

import Util.Process;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SJFTest {

    private SJF sjf;

    @BeforeEach
    void setUp() {
        List<Process> processes = Arrays.asList(
                new Process(1, Arrays.asList(5, 2, 3)),
                new Process(2, Arrays.asList(4, 3, 5)),
                new Process(3, Arrays.asList(8, 4, 1))
        );

        sjf = new SJF(processes, true, true, true, true, true);
    }

    @Test
    public void testAddProcessToQueue() {
        sjf.addProcessToQueue();
        assertFalse(sjf.readyQ.isEmpty());
    }

    @Test

    public void testProcessScheduling() {
        sjf.algorithm();
        assertTrue(sjf.completedProcesses.containsAll(Arrays.asList("P1", "P2", "P3")));
    }

}
