package Util;

/**
 * Represents a module within a process.
 * Modules can have different characteristics such as burst time and I/O operations.
 */
public class ProcessModule {//implements Comparable {
    private Integer burstTime;
    private final boolean ioModule;
    private final int processID;
    private final int processIndex;
    private int initiatedTime;
    private int ioTime;
    private int priority;

    /**
     * Constructs a new process module with the given burst time, process ID, process index, and I/O module indicator.
     *
     * @param burst        The burst time of this module.
     * @param processID    The ID of the process to which this module belongs.
     * @param processIndex The index of this process in the system.
     * @param ioModule     Indicates whether this module involves I/O operations.
     */
    public ProcessModule(Integer burst, Integer processID, int processIndex, boolean ioModule) {
        this.burstTime = burst;
        this.ioModule = ioModule;
        this.processID = processID;
        this.processIndex = processIndex;
        this.ioTime = burst;
    }

    /**
     *Overloaded Constructor to accomodate Priority Scheduling
     * @param burst        The burst time of this module.
     * @param processID    The ID of the process to which this module belongs.
     * @param processIndex The index of this process in the system.
     * @param ioModule     Indicates whether this module involves I/O operations.
     * @param priority     This determines the fixed priority of each queue.
     */
     public ProcessModule(Integer burst, Integer processID, int processIndex, boolean ioModule, int priority) {
            this.burstTime = burst;
            this.ioModule = ioModule;
            this.processID = processID;
            this.processIndex = processIndex;
            this.ioTime = burst;
            this.priority = priority;
     }

    /**
     * Returns the burst time for this module.
     *
     * @return the burst time
     */
    public Integer getBurstTime() {
        return burstTime;
    }

    /**
     * Checks if this module is an I/O module.
     *
     * @return true if this module is an I/O module, false otherwise
     */
    public boolean ioModule() {
        return ioModule;
    }

    /**
     * Returns the priority of the process module.
     *
     * @return the priority of the process module.
     */
    public int getPriority() {return priority;}

    /**
     * Returns the unique identifier for the process to which this module belongs.
     *
     * @return the process ID
     */
    public Integer getProcessID() {
        return processID;
    }

    /**
     * Returns the index of the process to which this module belongs.
     *
     * @return the process index
     */
    public int getProcessIndex() {
        return processIndex;
    }

    /**
     * Sets the initiated time for this module.
     *
     * @param initiatedTime the time this module was initiated
     */
    public void setInitiatedTime(int initiatedTime) {
        this.initiatedTime = initiatedTime;
    }

    /**
     * Returns the I/O completion time for this module.
     *
     * @return the I/O completion time if this is an I/O module, otherwise 0
     */
    public int getIoCompletionTime() {
        if (ioModule) {
            return initiatedTime + burstTime;
        }
        return 0;
    }

    /**
     * Checks if the burst time of this module is not zero.
     *
     * @return true if the burst time is not zero, false otherwise
     */
    public boolean notZero() {
        return burstTime != 0;
    }


    /**
     * Processes a single unit of burst time.
     *
     * @return 1 if burst time was decremented, otherwise 0
     */
    public int processBurst() {
        if (this.burstTime != 0) {
            burstTime--;
            return 1;
        } else {
            System.out.println("Error: processModule is finished");
            return 0;
        }
    }

    /**
     * Processes I/O time for this module by decreasing the burst time by the specified amount.
     *
     * @param burstTime the amount to decrease the I/O time
     */
    public void ioTimeProcess(int burstTime) {
        ioTime = ioTime - burstTime;
    }

    /**
     * Returns the remaining I/O time for this module.
     *
     * @return the remaining I/O time
     */
    public int getIoTime() {
        return ioTime;
    }

    /**
     * Sets the burst time for this module.
     *
     * @param remainingBurstTime the remaining burst time
     */
    public void setBurstTime(int remainingBurstTime) {
        this.burstTime = remainingBurstTime;
    }
}
