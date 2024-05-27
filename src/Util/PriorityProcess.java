package Util;

import java.util.List;

public class PriorityProcess extends Process implements Comparable<PriorityProcess>{
    private int priority;
    /**
     * Constructs a new process with the given process ID and burst time for each module.
     *
     * @param processID The unique identifier for this process.
     * @param burstTime The burst time for each module in the process.
     */
    public PriorityProcess(int processID, List<Integer> burstTime, int priority) {
        super(processID, burstTime);
    }
    @Override
    public int compareTo(PriorityProcess otherProcess) {
        // Compare priority of this process with the other process
        // If this process's priority is smaller, return -1 (it has higher priority)
        if (this.priority < otherProcess.priority) {
            return -1;
        }
        // If this process's priority is larger, return 1 (it has lower priority)
        else if (this.priority > otherProcess.priority) {
            return 1;
        }
        // If both processes have the same priority, return 0
        else {
            return 0;
        }
    }
}
