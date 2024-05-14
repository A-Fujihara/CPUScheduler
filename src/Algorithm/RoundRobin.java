package src.Algorithm;

import src.Process;
import src.ProcessModule;

import java.util.*;

public class RoundRobin implements Algorithm {
    private final Queue<ProcessModule> readyQ;
    private final Queue<ProcessModule> ioQ;
    private final Queue<Process> processes;
    private final ArrayList<String> completedProcesses;
    private final List<Statistics> stats;
    private int currentTime;
    private final int quantum;

    public RoundRobin(List<Process> processes, int quantum) {
        this.readyQ = new ArrayDeque<>();
        this.ioQ = new ArrayDeque<>();
        this.processes = new ArrayDeque<>();
        this.stats = new ArrayList<>();
        this.completedProcesses = new ArrayList<>();
        this.currentTime = 0;
        this.quantum = quantum;

        for (Process process : processes) {
            this.processes.add(process);
            this.stats.add(new Statistics(process.getProcessID()));
        }
    }

    @Override
    public void algorithm() {
        while (!this.processes.isEmpty()) {
            addProcessToQueue();
            checkEmptyProcess();
            if (readyQ.isEmpty()) {
                printProcess();
            }
            removeProcessFromIoQ();


            for (ProcessModule current : readyQ) {
                if (current.getBurstTime() > quantum) {
                    printProcess();
                    for (int q = quantum; q > 0; q--) {
                        stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                        checkEmptyProcess();
                        removeProcessFromIoQ();
                        currentTime += current.processBurst();
                        processIoQ(1);
                    }
                    readyQ.add(readyQ.poll());
                } else if (current.getBurstTime() <= quantum) {
                    printProcess();
                    while (current.notZero()) {
                        stats.get(current.getProcessIndex()).setRespondTime(currentTime);
                        checkEmptyProcess();
                        removeProcessFromIoQ();
                        currentTime += current.processBurst();
                        processIoQ(1);
                    }
                    if (!current.notZero()) {
                        readyQ.remove(current);
                        addProcessToQueue();
                    }
                }
            }
        }
    }

    @Override
    public void addProcessToQueue() {
        for (Process process : processes) {
            if (!process.isEmptyProcessModule()) {
                if (!isInIoQueue(process.getProcessID()) && !process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    readyQ.add(current);
                } else if (!isInReadyQ(process.getProcessID()) && process.isIoModule()) {
                    ProcessModule current = process.addModule();
                    stats.get(current.getProcessIndex()).addTotalBurstTime(current.getBurstTime());
                    current.setInitiatedTime(currentTime);
                    ioQ.add(current);
                }
            }
        }
    }

    @Override
    public void processIoQ(int burst) {
        if (!ioQ.isEmpty()) {
            for (ProcessModule io : ioQ) {
                io.ioTimeProcess(burst);
            }
        }
    }

    @Override
    public void removeProcessFromIoQ() {
        if (!ioQ.isEmpty()) {
            Iterator<ProcessModule> ioIterator = ioQ.iterator();
            while (ioIterator.hasNext()) {
                ProcessModule currentIO = ioIterator.next();
                if (currentTime == currentIO.getIoCompletionTime()) {
                    ioIterator.remove();
                    addProcessToQueue();
                }
            }
            if (readyQ.isEmpty()) {
                int io = currentTime;
                currentTime = idleTime();
                processIoQ(currentTime - io);
                removeProcessFromIoQ();
            }
        }
    }

    @Override
    public void checkEmptyProcess() {
        Iterator<Process> iterator = processes.iterator();
        while (iterator.hasNext()) {
            Process current = iterator.next();
            List<Integer> processInReadyQ = new ArrayList<>();
            for (ProcessModule inQ : readyQ) {
                processInReadyQ.add(inQ.getProcessID());
            }
            if (current.emptyModule() && !processInReadyQ.contains(current.getProcessID())) {
                stats.get(current.getProcessIndex()).setTurnaroundTime(currentTime);
                completedProcesses.add("P" + current.getProcessID());
                iterator.remove();
            }
        }
    }

    @Override
    public int idleTime() {
        int idle = Objects.requireNonNull(ioQ.peek()).getIoCompletionTime();
        if (readyQ.isEmpty()) {
            for (ProcessModule current : ioQ) {
                if (idle > current.getIoCompletionTime()) {
                    idle = current.getIoCompletionTime();
                }
            }
        }
        return idle;
    }

    @Override
    public boolean isInIoQueue(int processID) {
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


    public boolean isInReadyQ(int processID) {
        for (ProcessModule current : readyQ) {
            if (current.getProcessID() == processID) {
                return true;
            }
        }
        return false;
    }
    private void printProcess() {
        if (readyQ.isEmpty()) {
            System.out.println("Current Time: " + currentTime);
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
    public void getStatistic() {
        double wait = 0;
        double turnaround = 0;
        double respond = 0;
        int totalProcess = 0;

        System.out.print("Waiting Times \t\t");
        for (Statistics current : stats) {
            System.out.print("P" + current.getProcessID() + "\t");
        }
        System.out.println();
        System.out.print("\t\t\t\t\t");
        for (Statistics current : stats) {
            System.out.print(current.getWaitingTime() + "\t");
            wait += current.getWaitingTime();
            totalProcess++;
        }
        System.out.println();
        System.out.println("Average Wait: \t\t" + wait / totalProcess);

        System.out.print("Turnaround Times \t");
        for (Statistics current : stats) {
            System.out.print("P" + current.getProcessID() + "\t");
        }
        System.out.println();
        System.out.print("\t\t\t\t\t");
        for (Statistics current : stats) {
            System.out.print(current.getTurnaroundTime() + "\t");
            turnaround += current.getTurnaroundTime();
        }
        System.out.println();
        System.out.println("Average Wait: \t\t" + turnaround / totalProcess);

        System.out.print("Response Times \t\t");
        for (Statistics current : stats) {
            System.out.print("P" + current.getProcessID() + "\t");
        }
        System.out.println();
        System.out.print("\t\t\t\t\t");
        for (Statistics current : stats) {
            System.out.print(current.getRespondTime() + "\t");
            respond += current.getRespondTime();
        }
        System.out.println();
        System.out.println("Average Wait: \t\t" + respond / totalProcess);
    }
}
