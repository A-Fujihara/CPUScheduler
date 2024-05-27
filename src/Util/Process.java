package Util;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

/**
 * Represents a process in a computer system.
 * Each process consists of one or more modules that can be executed.
 */
public class Process {
    private final int processID;
    private final int processIndex;
    private final Deque<ProcessModule> process;
    private int ioTime;

    /**
     * Constructs a new process with the given process ID and burst time for each module.
     *
     * @param processID The unique identifier for this process.
     * @param burstTime The burst time for each module in the process.
     */
    public Process(int processID, List<Integer> burstTime) {
        this.processID = processID;
        this.processIndex = processID - 1;
        process = new ArrayDeque<>();

        for (int i = 0; i < burstTime.size(); i++) {//NOTE This assigns each process module(integer of a single index) a boolean iomodule flag. T(is IO) or F(not IO)


            ProcessModule burstModule;
            if (i % 2 == 0) {
                burstModule = new ProcessModule(burstTime.get(i), processID, processIndex, false);
            } else {
                burstModule = new ProcessModule(burstTime.get(i), processID, processIndex, true);
            }
            process.offer(burstModule);
        }
    }

    /**
     * Returns the unique identifier for this process.
     *
     * @return the process ID
     */
    public int getProcessID() {
        return processID;
    }

    /**
     * Returns the index of this process.
     *
     * @return the process index
     */
    public int getProcessIndex() {
        return processIndex;
    }

    /**
     * Retrieves and removes the next module of this process.
     *
     * @return the next module of this process
     */
    public ProcessModule addModule() {
        return process.poll();
    }

    /**
     * Checks if this process has no more modules.
     *
     * @return true if this process has no more modules, false otherwise
     */
    public boolean emptyModule() {
        return !process.iterator().hasNext();
    }

    /**
     * Checks if the next module of this process is an I/O module.
     *
     * @return true if the next module is an I/O module, false otherwise
     */
    public boolean isIoModule() {
        return Objects.requireNonNull(process.peek()).ioModule();
    }

    /**
     * Checks if this process has no more modules.
     *
     * @return true if this process has no more modules, false otherwise
     */
    public boolean isEmptyProcessModule() {
        return !process.iterator().hasNext();
    }

    /**
     * Retrieves, but does not remove, the next module of this process.
     *
     * @return the next module of this process
     */
    public ProcessModule peekModule() {
        return process.peek();
    }

    /**
     * Retrieves the burst time of the next module of this process.
     *
     * @return the burst time of the next module
     */
    public Integer checkBurstTimeModule() {
        return Objects.requireNonNull(process.peek()).getBurstTime();
    }

    /**
     * Decreases the I/O time of this process by the specified burst time.
     *
     * @param burst the amount of time to decrease
     */
    public void decreaseIoTime(int burst) {
        this.ioTime = this.ioTime - burst;
    }
}
