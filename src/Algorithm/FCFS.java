package src.Algorithm;

import src.Process;
import src.ProcessModule;

import java.util.*;

public class FCFS {
    Queue<ProcessModule> readyQ = new ArrayDeque<>();
    Queue<ProcessModule> ioQ = new ArrayDeque<>();
    Queue<Process> processes = new ArrayDeque<>();
    List<Statistics> stats = new ArrayList<>();
    int currentTime = 0;

    public FCFS(List<Process> processes) {
        for (Process process : processes) {
            this.processes.add(process);
            this.stats.add(new Statistics(process.getProcessID()));
        }

    }



    public void algorithm() {
        while (!this.processes.isEmpty()) {
            checkEmptyProcess();
            addProcessToQueue();
            removeProcessFromIoQ();

            for (ProcessModule current : readyQ) {
                while (current.canBurst()) {
                    stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                    currentTime += current.processBurst();
                    removeProcessFromIoQ();
                }
                if (!current.canBurst()) {
                    readyQ.remove(current);
                    addProcessToQueue();
                }
            }
        }
    }

    private void removeProcessFromIoQ() {
        if (!ioQ.isEmpty()) {
            Iterator<ProcessModule> ioIterator = ioQ.iterator();
            while (ioIterator.hasNext()) {
                ProcessModule currentIO = ioIterator.next();
                if (currentTime == currentIO.getIoCompletionTime()) {
                    ioIterator.remove();
                    addProcessToQueue();
                }
            }
        }
        if (readyQ.isEmpty() && !processes.isEmpty()) {
            currentTime++;
        }
    }

    private void addProcessToQueue() {
        for (Process process : processes) {
            if (!process.isEmptyProcessModule()) {
                if (!isInIoQueue(process.getProcessID()) && !process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    readyQ.add(current);
                } else if (!isInReadyQ(process.getProcessID()) && process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    current.setIoCompletionTime(currentTime + current.getBurstTime());
                    ioQ.add(current);
                }
            }
        }
    }

    private void printReadyQ() {
        if (readyQ.isEmpty()) {
            System.out.println("Ready Queue is empty");

        } else {
            System.out.println("Ready Queue:");
            for (ProcessModule current : readyQ) {
                System.out.println("P" + current.getProcessID());
                System.out.println(current.getBurstTime());
            }
        }
    }

    private void printIoQ() {
        if (ioQ.isEmpty()) {
            System.out.println("IO Queue is empty");
        } else {
            System.out.println("IO Queue:");
            for (ProcessModule current : ioQ) {
                System.out.println("P" + current.getProcessID());
                System.out.println(current.getBurstTime());
            }
        }
    }


    private boolean isInIoQueue(int processID) {
        if (ioQ.isEmpty()) {
            return false;
        }
        for (ProcessModule current : ioQ) {
            if (current.getProcessID() == processID) {
                return true;
            }
        }
        return false;
    }

    private boolean isInReadyQ(int processID) {
        for (ProcessModule current : readyQ) {
            if (current.getProcessID() == processID) {
                return true;
            }
        }
        return false;
    }

    private void checkEmptyProcess() {
        Iterator<Process> iterator = processes.iterator();
        while (iterator.hasNext()) {
            Process current = iterator.next();
            if (current.emptyModule()) {
                stats.get(current.getProcessIndex()).setTurnaroundTime(currentTime);
                System.out.println(current.getProcessID());
                System.out.println(currentTime);
                iterator.remove();
                System.out.println(processes);
            }
        }
    }


}
