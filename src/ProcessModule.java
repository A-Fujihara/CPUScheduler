package src;

public class ProcessModule {
    Integer burst;
    boolean ioType;

    public ProcessModule(Integer burst, boolean ioType) {
        this.burst = burst;
        this.ioType = ioType;
    }
    public Integer getBurst() {
        return burst;
    }
    public boolean getIoType() {
        return ioType;
    }
    public void setBurst(Integer burst) {
        this.burst = burst;
    }
}
