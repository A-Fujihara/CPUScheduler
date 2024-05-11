package src;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class Process {
    int processID;
    List<Integer> burstTime;
    List<Integer> ioTime;
    Deque<ProcessModule> process;
    int waitingTimes = 0;

    int turnaroundTime = 0;
    int respondTime = 0;

    public Process (int processID, List<Integer> burstTime, List<Integer> ioTime) {
        this.processID = processID;
        this.burstTime = burstTime;
        this.ioTime = ioTime;
        process = new ArrayDeque<>();

        for (int i = ioTime.size(); i >= 0; i--) {
            ProcessModule burstModule = new ProcessModule(burstTime.get(i), true);
            process.push(burstModule);
            if (i != 0) {
                ProcessModule ioModule = new ProcessModule(ioTime.get(i-1), false);
                process.push(ioModule);
            }
        }
    }

}
