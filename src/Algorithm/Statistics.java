package src.Algorithm;

public class Statistics {
    int processID;
    int turnaroundTime;
    int waitingTime;
    int respondTime;
    int totalBurstTime;


    public Statistics(int processID) {
        this.processID = processID;
        this.turnaroundTime = 0;
        this.waitingTime = 0;
        this.respondTime = -1;
    }

    public void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }

    public void setRespondTime(int respondTime) {
        if (this.respondTime == -1) {
            this.respondTime = respondTime;
        }
    }
    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public int getWaitingTime() {
        this.waitingTime = turnaroundTime - totalBurstTime;
        return waitingTime;
    }

    public int getRespondTime() {
        return respondTime;
    }

    public void addTotalBurstTime(int totalBurstTime) {
        this.totalBurstTime += totalBurstTime;
    }
    public int getProcessID() {
        return processID;
    }

}
