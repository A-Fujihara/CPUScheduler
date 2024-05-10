package src;

import java.util.List;
import java.util.Stack;

public class Process {
    int processID;
    List<Integer> burstTime;
    List<Integer> ioTime;
    Stack<ProcessModule> process;

    public Process (int processID, List<Integer> burstTime, List<Integer> ioTime) {
        this.processID = processID;
        this.burstTime = burstTime;
        this.ioTime = ioTime;
        process = new Stack<>();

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
