package Util.Algorithm;

import Util.PriorityProcess;
import Util.Process;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static Util.Algorithm.Algorithm.processes;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MLFQTest {
    private MLFQ mlfq;

    @BeforeEach
    void setUp() {
        List<Process> processes = Arrays.asList(

                new Process(1, Arrays.asList(5, 2, 3)),
                new Process(2, Arrays.asList(4, 3, 5)),
                new Process(3, Arrays.asList(8, 4, 1))
        );
        ArrayList<Integer> queueTimes = new ArrayList<>();
        queueTimes.add(5);
        queueTimes.add(10);
        mlfq = new MLFQ(3, queueTimes, processes, true, true, true, true, true);
    }


    @Test

    public void testProcessScheduling() {
        mlfq.algorithm();
        assertTrue(mlfq.completedProcesses.containsAll(Arrays.asList("P1", "P2", "P3")));
    }
}
