package src.Algorithm;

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

    int getProcessID() {
        return processID;
    }

    void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }
    int getTurnaroundTime() {
        return turnaroundTime;
    }

    int getWaitingTime() {
        this.waitingTime = turnaroundTime - totalBurstTime;
        return waitingTime;
    }
    void setRespondTime(int respondTime) {
        if (this.respondTime == -1) {
            this.respondTime = respondTime;
        }
    }

    int getRespondTime() {
        return respondTime;
    }
    void addTotalBurstTime(int totalBurstTime) {
        this.totalBurstTime += totalBurstTime;
    }

}
