package Util;

/**
 * Represents the statistical data of a process, including turnaround time,
 * waiting time, response time, and total burst time.
 */
public class Statistics {
    private int processID;
    private int turnaroundTime;
    private int waitingTime;
    private int respondTime;
    private int totalBurstTime;

    /**
     * Constructs a new Statistics object for a process with the given process ID.
     *
     * @param processID The unique identifier for the process.
     */
    public Statistics(int processID) {
        this.processID = processID;
        this.turnaroundTime = 0;
        this.waitingTime = 0;
        this.respondTime = -1;
    }


    /**
     * Returns the unique identifier for the process.
     *
     * @return the process ID.
     */
    public int getProcessID() {
        return processID;
    }

    /**
     * Sets the turnaround time for the process.
     *
     * @param turnaroundTime The turnaround time to set.
     */
    public void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }

    /**
     * Returns the turnaround time for the process.
     *
     * @return the turnaround time.
     */
    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    /**
     * Calculates and returns the waiting time for the process.
     * The waiting time is computed as turnaround time minus total burst time.
     *
     * @return the waiting time.
     */
    public int getWaitingTime() {
        this.waitingTime = turnaroundTime - totalBurstTime;
        return waitingTime;
    }

    /**
     * Sets the response time for the process. The response time is only set once.
     *
     * @param respondTime The response time to set.
     */
    public void setRespondTime(int respondTime) {
        if (this.respondTime == -1) {
            this.respondTime = respondTime;
        }
    }

    /**
     * Returns the response time for the process.
     *
     * @return the response time.
     */
    public int getRespondTime() {
        return respondTime;
    }

    /**
     * Adds the given burst time to the total burst time of the process.
     *
     * @param totalBurstTime The burst time to add.
     */
    public void addTotalBurstTime(int totalBurstTime) {
        this.totalBurstTime += totalBurstTime;
    }

}
