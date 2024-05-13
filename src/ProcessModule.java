package src;

public class ProcessModule {
    private Integer burstTime;
    private final boolean ioModule;
    private final int processID;
    private final int processIndex;
    private int ioCompletionTime;

    public ProcessModule(Integer burst, boolean ioModule, Integer processID,int processIndex) {
        this.burstTime = burst;
        this.ioModule = ioModule;
        this.processID = processID;
        this.processIndex = processIndex;
    }
    public Integer getBurstTime() {
        return burstTime;
    }
    public boolean ioModule() {
        return ioModule;
    }
    public void setBurstTime(Integer burstTime) {
        if (burstTime >= 0) {
            this.burstTime = burstTime;
        } else {
            System.out.println("error: negative burst");
        }
    }

    public boolean canBurst() {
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

    public Integer getProcessID() {
        return processID;
    }

    public int getProcessIndex() {
        return processIndex;
    }

    public void setIoCompletionTime(int ioCompletionTime) {
        this.ioCompletionTime = ioCompletionTime;
    }

    public int getIoCompletionTime() {
        return ioCompletionTime;
    }
}
