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
     * @param burst      The burst time of this module.
     * @param processID  The ID of the process to which this module belongs.
     * @param processIndex The index of this process in the system.
     * @param ioModule   Indicates whether this module involves I/O operations.
     */
    public ProcessModule(Integer burst, Integer processID,int processIndex, boolean ioModule) {
        this.burstTime = burst;
        this.ioModule = ioModule;
        this.processID = processID;
        this.processIndex = processIndex;
        this.ioTime = burst;
    }
    public ProcessModule(Integer burst, Integer processID,int processIndex, boolean ioModule, int priority) {
        this.burstTime = burst;
        this.ioModule = ioModule;
        this.processID = processID;
        this.processIndex = processIndex;
        this.ioTime = burst;
        this.priority = priority;
    }
    public Integer getBurstTime() {
        return burstTime;
    }
    public boolean ioModule() {
        return ioModule;
    }
    public int getPriority() {

        return priority;
    }
    public Integer getProcessID() {
        return processID;
    }
    public int getProcessIndex() {
        return processIndex;
    }
    public void setInitiatedTime(int initiatedTime) {
        this.initiatedTime = initiatedTime;
    }
    public int getIoCompletionTime() {
        if (ioModule) {
            return initiatedTime + burstTime;
        }
        return 0;
    }
    public boolean notZero() {
        return burstTime != 0;
    }
    public int processBurst() {
        if (this.burstTime != 0) {
            burstTime--;
            return 1;
        } else {
            System.out.println("Error: processModule is finished");
            return 0;
        }
    }
    public void ioTimeProcess(int burstTime) {
        ioTime = ioTime - burstTime;
    }
    public int getIoTime() {
        return ioTime;
    }

    public void setBurstTime(int remainingBurstTime) {
        this.burstTime = remainingBurstTime;
    }
}
