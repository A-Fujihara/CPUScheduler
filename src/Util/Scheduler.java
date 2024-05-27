package Util;


import Util.Algorithm.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The Scheduler class is responsible for initializing and executing different scheduling algorithms
 * for a set of processes.
 */
public class Scheduler {
    //    private final List<Uilt.Process> processes;
    boolean printCurrenTime;
    boolean printCurrentProcess;
    boolean printReadyQueue;
    boolean printIoProcess;
    boolean printCompleted;
    int priority;


    /**
     * Constructs a Scheduler with the given settings for printing details during the execution.
     *
     * @param printCurrenTime     Whether to print the current execution time.
     * @param printCurrentProcess Whether to print the currently running process.
     * @param printReadyQueue     Whether to print the contents of the ready queue.
     * @param printIoProcess      Whether to print the processes currently in I/O.
     * @param printCompleted      Whether to print the completed processes.
     */
    public Scheduler(boolean printCurrenTime, boolean printCurrentProcess, boolean printReadyQueue, boolean printIoProcess, boolean printCompleted) {
        this.printCurrenTime = printCurrenTime;
        this.printCurrentProcess = printCurrentProcess;
        this.printReadyQueue = printReadyQueue;
        this.printIoProcess = printIoProcess;
        this.printCompleted = printCompleted;
    }

    /**
     * Creates and returns a copy of the predefined list of processes.
     *
     * @return a list of processes
     */
    public List<Process> copyProcesses() {
        List<Process> processes = new ArrayList<>();
        processes.add(new Process(1, Arrays.asList(5, 27, 3, 31, 5, 43, 4, 18, 6, 22, 4, 26, 3, 24, 4)));
        processes.add(new Process(2, Arrays.asList(4, 48, 5, 44, 7, 42, 12, 37, 9, 76, 4, 41, 9, 31, 7, 43, 8)));
        processes.add(new Process(3, Arrays.asList(8, 33, 12, 41, 18, 65, 14, 21, 4, 61, 15, 18, 14, 26, 5, 31, 6)));
        processes.add(new Process(4, Arrays.asList(3, 35, 4, 41, 5, 45, 3, 51, 4, 61, 5, 54, 6, 82, 5, 77, 3)));
        processes.add(new Process(5, Arrays.asList(16, 24, 17, 21, 5, 36, 16, 26, 7, 31, 13, 28, 11, 21, 6, 13, 3, 11, 4)));
        processes.add(new Process(6, Arrays.asList(11, 22, 4, 8, 5, 10, 6, 12, 7, 14, 9, 18, 12, 24, 15, 30, 8)));
        processes.add(new Process(7, Arrays.asList(14, 46, 17, 41, 11, 42, 15, 21, 4, 32, 7, 19, 16, 33, 10)));
        processes.add(new Process(8, Arrays.asList(4, 14, 5, 33, 6, 51, 14, 73, 16, 87, 6)));
        return processes;
    }
    public List<PriorityProcess> copyPriorityProcesses() {
        List<PriorityProcess> priorityProcesses = new ArrayList<>();
        priorityProcesses.add(new PriorityProcess(1, Arrays.asList(5, 27, 3, 31, 5, 43, 4, 18, 6, 22, 4, 26, 3, 24, 4), 3));
        priorityProcesses.add(new PriorityProcess(2, Arrays.asList(4, 48, 5, 44, 7, 42, 12, 37, 9, 76, 4, 41, 9, 31, 7, 43, 8), 6));
        priorityProcesses.add(new PriorityProcess(3, Arrays.asList(8, 33, 12, 41, 18, 65, 14, 21, 4, 61, 15, 18, 14, 26, 5, 31, 6), 5));
        priorityProcesses.add(new PriorityProcess(4, Arrays.asList(3, 35, 4, 41, 5, 45, 3, 51, 4, 61, 5, 54, 6, 82, 5, 77, 3), 4));
        priorityProcesses.add(new PriorityProcess(5, Arrays.asList(16, 24, 17, 21, 5, 36, 16, 26, 7, 31, 13, 28, 11, 21, 6, 13, 3, 11, 4), 1));
        priorityProcesses.add(new PriorityProcess(6, Arrays.asList(11, 22, 4, 8, 5, 10, 6, 12, 7, 14, 9, 18, 12, 24, 15, 30, 8), 2));
        priorityProcesses.add(new PriorityProcess(7, Arrays.asList(14, 46, 17, 41, 11, 42, 15, 21, 4, 32, 7, 19, 16, 33, 10), 8));
        priorityProcesses.add(new PriorityProcess(8, Arrays.asList(4, 14, 5, 33, 6, 51, 14, 73, 16, 87, 6), 7));
        return priorityProcesses;
    }

    /**
     * Executes the First-Come, First-Served (FCFS) scheduling algorithm.
     */
    public void FCFS() {
        Algorithm fcfs = new FCFS(copyProcesses(), printCurrenTime, printCurrentProcess, printReadyQueue, printIoProcess, printCompleted);
        fcfs.algorithm();
    }

    public void SJF() {
        Algorithm sjf = new SJF(copyProcesses(), printCurrenTime, printCurrentProcess, printReadyQueue, printIoProcess, printCompleted);
        sjf.algorithm();
    }

    /**
     * Executes the Round Robin (RR) scheduling algorithm with the given time quantum.
     *
     * @param quantum the time quantum for the Round Robin scheduling
     */
    public void RR(int quantum) {
        Algorithm roundRobin = new RoundRobin(copyProcesses(), quantum, printCurrenTime, printCurrentProcess, printReadyQueue, printIoProcess, printCompleted);
        roundRobin.algorithm();
    }

    public void MLQ(int quantum1, int quantum2) {
        Algorithm mlq = new MLQ(copyProcesses(), quantum1, quantum2, printCurrenTime, printCurrentProcess, printReadyQueue,
                printIoProcess, printCompleted);
        mlq.algorithm();
    }

    public void MLFQ(int numQueue, ArrayList<Integer> queueTimeQuantum) {
        Algorithm mlfq = new MLFQ(numQueue, queueTimeQuantum, copyProcesses(), printCurrenTime, printCurrentProcess, printReadyQueue,
                printIoProcess, printCompleted);
        mlfq.algorithm();
    }
    public void PrioritySheduling() {
        Algorithm priority = new PriorityScheduling(copyPriorityProcesses(), printCurrenTime, printCurrentProcess, printReadyQueue, printIoProcess, printCompleted);
        priority.algorithm();
    }

}
