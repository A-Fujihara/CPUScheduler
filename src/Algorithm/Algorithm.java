package src.Algorithm;

import src.ProcessModule;

import java.util.Queue;

public interface Algorithm {
    Queue<ProcessModule> readyQ = null;
    Queue<ProcessModule> ioQ = null;
    int currentTime = 0;

    // add constructor

    void algorithm();

    void addProcessToQueue();

    void processIoQ(int burst);

    void removeProcessFromIoQ();

    void checkEmptyProcess();

    int idleTime();

    boolean isInIoQueue(int processID);

    boolean isInReadyQ(int processID);



}
