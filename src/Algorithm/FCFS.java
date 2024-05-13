package src.Algorithm;

import src.Process;
import src.ProcessModule;

import java.util.*;

public class FCFS {
    Queue<ProcessModule> readyQ = new ArrayDeque<>();
    Queue<ProcessModule> ioQ = new ArrayDeque<>();
    Queue<Process> processes = new ArrayDeque<>();
    List<Statistics> stats = new ArrayList<>();
    Queue<String> completedProcesses = new ArrayDeque<>();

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
            printProcess();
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
                completedProcesses.add("P" + current.getProcessID());
                iterator.remove();
            }
        }
    }



    private void printProcess() {
        if (readyQ.isEmpty()) {
            System.out.println("Current Time: "+ currentTime);
            System.out.println("Next process on the CPU: [idle]");
            System.out.println("..................................................");
            System.out.println("List of processes in the ready queue: ");
            System.out.println("Process\tBurst");
            System.out.println("\t[empty]");
            System.out.println("..................................................");

        } else {
            Queue<ProcessModule> print = new ArrayDeque<>(readyQ);
            System.out.println("Current Time: " + currentTime);
            System.out.println("Next process on the CPU: P" + Objects.requireNonNull(print.poll()).getProcessID());
            System.out.println("..................................................");
            System.out.println("List of processes in the ready queue: ");
            System.out.println("Process\tBurst");
            for (ProcessModule current : print) {
                System.out.print("P" + current.getProcessID());
                System.out.println("\t\t" + current.getBurstTime());
            }
            System.out.println("..................................................");
        }
        if (ioQ.isEmpty()) {
            System.out.println("List of processes in I/O: ");
            System.out.println("Process\tBurst");
            System.out.println("\t[empty]");
            System.out.println("..................................................");
        } else {
            System.out.println("List of processes in I/O: ");
            System.out.println("Process\tBurst");
            for (ProcessModule current : ioQ) {
                System.out.print("P" + current.getProcessID());
                System.out.println("\t\t" + current.getBurstTime());
            }
            System.out.println("..................................................");
        }
        if (!completedProcesses.isEmpty()) {
            System.out.println("Completed: " + Arrays.toString(completedProcesses.toArray()));
            System.out.println("::::::::::::::::::::::::::::::::::::::::::::::::::");
        }
    }

}
