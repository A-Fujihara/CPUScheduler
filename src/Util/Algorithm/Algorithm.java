package Util.Algorithm;


import Util.Process;
import Util.ProcessModule;
import Util.Statistics;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Represents an algorithm for scheduling processes in a computer system.
 * Different algorithms implement various strategies for process scheduling.
 */
public interface Algorithm {
    Queue<ProcessModule> ioQ = null;
    Queue<Process> processes = null;
    ArrayList<String> completedProcesses = null;
    List<Statistics> stats = null;
    int currentTime = 0;
    double idleTime = 0;
    boolean printCurrenTime = false;
    boolean printCurrentProcess = false;
    boolean printReadyQueue = false;
    boolean printIoProcess = false;
    boolean printCompleted = false;

    // add constructor

    /**
     * Executes the scheduling algorithm.
     * This method defines the main logic for scheduling processes.
     */
    void algorithm();

    /**
     * Adds processes to the appropriate queues based on their state and characteristics.
     * Processes are added to the ready queue if they are ready to execute or to the I/O queue if they are waiting for I/O operations.
     */
    void addProcessToQueue();

    /**
     * Updates the remaining I/O time for processes in the I/O queue.
     *
     * @param burst The time taken for I/O operations.
     */
    void processIoQ(int burst);

    /**
     * Removes printCompleted processes from the I/O queue and adds them back to the ready queue.
     */
    void removeProcessFromIoQ();

    /**
     * Checks for processes that have printCompleted execution and removes them from the list of processes.
     * Also updates the turnaround time for printCompleted processes.
     */
    void checkEmptyProcess();

    /**
     * Calculates the idle time until the next process arrives in the system.
     *
     * @return The idle time until the next process arrives.
     */
    int idleTime();

    /**
     * Checks if a process with the given ID is present in the I/O queue.
     *
     * @param processID The ID of the process to check.
     * @return True if the process is in the I/O queue, otherwise false.
     */
    boolean isInIoQueue(int processID);

    /**
     * Checks if a process with the given ID is present in the ready queue.
     *
     * @param processID The ID of the process to check.
     * @return True if the process is in the ready queue, otherwise false.
     */
    boolean isInReadyQ(int processID);

    /**
     * Generates a formatted string representing the current state of the CPU and queues.
     *
     * @return A formatted string representing the current state of the CPU and queues.
     */
    String printProcess();

    /**
     * Generates a formatted string representing the completion of the algorithm and statistics.
     *
     * @return A formatted string representing the completion of the algorithm and statistics.
     */
    String printCompleted();

    /**
     * Generates statistics including waiting time, turnaround time, and response time for the executed processes.
     *
     * @return A formatted string representing the statistics for the executed processes.
     */
    String getStatistic();

}
