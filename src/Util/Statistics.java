package Util;

public class Statistics {
    private int processID;
    private int turnaroundTime;
    private int waitingTime;
    private int respondTime;
    private int totalBurstTime;


    public Statistics(int processID) {
        this.processID = processID;
        this.turnaroundTime = 0;
        this.waitingTime = 0;
        this.respondTime = -1;
    }

    public int getProcessID() {
        return processID;
    }

    public void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }
    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public int getWaitingTime() {
        this.waitingTime = turnaroundTime - totalBurstTime;
        return waitingTime;
    }
    public void setRespondTime(int respondTime) {
        if (this.respondTime == -1) {
            this.respondTime = respondTime;
        }
    }

    public int getRespondTime() {
        return respondTime;
    }
    public void addTotalBurstTime(int totalBurstTime) {
        this.totalBurstTime += totalBurstTime;
    }

}
